const express = require("express");
const prisma = require("../lib/prisma");
const { signAuthToken, requireAuth } = require("../middleware/auth");
const { otpSendLimiter, otpVerifyLimiter } = require("../middleware/rateLimit");
const { normalizePhone } = require("../utils/pricing");
const { sendEmailOtp, isEmailTransportConfigured } = require("../utils/mailer");
const {
  sanitizeUser,
  hashPassword,
  verifyPassword,
  validateName,
  validateEmail,
  validateIndianMobile,
  grantWelcomeBonusIfEligible,
} = require("../utils/userSerializer");

const router = express.Router();

const isDemoOtpEnabled = () =>
  process.env.ALLOW_DEMO_OTP === "true" || process.env.NODE_ENV !== "production";

// POST /api/auth/send-otp — Email OTP primary (with backward-compatible phone fallback)
router.post("/send-otp", otpSendLimiter, async (req, res, next) => {
  try {
    const rawEmail = String(req.body.email || "").trim();
    const rawPhone = String(req.body.phone || "").trim();

    if (!rawEmail && !rawPhone) {
      return res.status(400).json({ error: "Valid email address is required" });
    }

    let email = "";
    if (rawEmail) {
      const emailCheck = validateEmail(rawEmail);
      if (!emailCheck.valid) {
        return res.status(400).json({ error: emailCheck.error });
      }
      email = emailCheck.value;
    }

    let phone = "";
    if (rawPhone) {
      const phoneCheck = validateIndianMobile(rawPhone);
      if (!phoneCheck.valid) {
        return res.status(400).json({ error: phoneCheck.error });
      }
      phone = normalizePhone(phoneCheck.digits);
    }
    const emailTransportReady = isEmailTransportConfigured();
    const demoMode = isDemoOtpEnabled();

    // Generate a random 4-digit OTP whenever real email delivery is configured or non-demo; keep 1234 accepted in demo mode
    const otpCode = emailTransportReady
      ? String(Math.floor(1000 + Math.random() * 9000))
      : demoMode
        ? "1234"
        : String(Math.floor(1000 + Math.random() * 9000));

    const expiresAt = new Date(Date.now() + 5 * 60 * 1000);

    await prisma.otpSession.create({
      data: {
        email,
        phone,
        otpCode,
        expiresAt,
      },
    });

    let emailSent = false;
    let mailErrorReason = null;
    if (email) {
      try {
        const mailResult = await sendEmailOtp(email, otpCode);
        emailSent = mailResult.sent;
        mailErrorReason = mailResult.reason || null;
        if (mailResult.sent) {
          console.log(`[BKS EMAIL OTP SENT via ${mailResult.provider || "email"}] ${email} -> ${otpCode}`);
        } else {
          console.log(`[BKS EMAIL OTP DEV] ${email} -> ${otpCode} (${mailResult.reason})`);
        }
      } catch (mailErr) {
        mailErrorReason = mailErr.message;
        console.error("[BKS EMAIL OTP ERROR]", mailErr.message);
      }
    }

    if (email && !emailSent && !demoMode) {
      return res.status(503).json({
        error: "Unable to send OTP email from server right now. Configure BREVO_API_KEY (HTTPS) on Render free tier.",
        details: mailErrorReason,
      });
    }

    const response = {
      message: emailSent
        ? `OTP sent to ${email}`
        : "Verification OTP ready",
      email,
      emailSent,
      expiresInSeconds: 300,
    };

    if (!emailSent && demoMode) {
      response.devOtp = otpCode;
    }

    return res.json(response);
  } catch (err) {
    return next(err);
  }
});

// POST /api/auth/verify-otp
router.post("/verify-otp", otpVerifyLimiter, async (req, res, next) => {
  try {
    const email = String(req.body.email || "").trim().toLowerCase();
    const rawPhone = String(req.body.phone || "").trim();
    const phone = rawPhone ? normalizePhone(rawPhone) : "";
    const otp = String(req.body.otp || "").trim();

    if ((!email && !phone) || !otp) {
      return res.status(400).json({ error: "Email and 4-digit OTP are required" });
    }

    const session = await prisma.otpSession.findFirst({
      where: {
        ...(email ? { email } : { phone }),
        isVerified: false,
        expiresAt: { gt: new Date() },
      },
      orderBy: { createdAt: "desc" },
    });

    const emailTransportReady = isEmailTransportConfigured();
    const demoMode = isDemoOtpEnabled();
    const allowDemoFourDigit = demoMode && !emailTransportReady && /^\d{4}$/.test(otp);

    if (session && session.attempts >= 5 && !allowDemoFourDigit) {
      return res.status(429).json({ error: "Too many invalid OTP attempts. Request a new OTP." });
    }

    if (!allowDemoFourDigit && (!session || session.otpCode !== otp)) {
      if (session) {
        await prisma.otpSession.update({
          where: { id: session.id },
          data: { attempts: { increment: 1 } },
        });
      }
      return res.status(400).json({ error: "Invalid or expired OTP" });
    }

    if (session) {
      await prisma.otpSession.update({
        where: { id: session.id },
        data: { isVerified: true },
      });
    }

    let isNewUser = false;
    let user = email
      ? await prisma.user.findFirst({
          where: { email: { equals: email, mode: "insensitive" } },
        })
      : await prisma.user.findUnique({ where: { phone } });

    if (!user) {
      isNewUser = true;
      const customerCode = `CUST-JSR-${Math.floor(200 + Math.random() * 799)}`;
      const placeholderPhone = phone || `PENDING_${Date.now()}_${Math.floor(100 + Math.random() * 899)}`;
      user = await prisma.$transaction(async (tx) => {
        const created = await tx.user.create({
          data: {
            customerCode,
            name: "",
            phone: placeholderPhone,
            email: email || "",
            homeCity: "Jamshedpur, Jharkhand",
            defaultArea: "Bistupur",
          },
        });
        await grantWelcomeBonusIfEligible(tx, created.id);
        return created;
      });
    }

    const needsProfileSetup =
      isNewUser ||
      !String(user.name || "").trim() ||
      !user.passwordHash ||
      String(user.phone || "").startsWith("PENDING_");

    const token = signAuthToken(user);
    return res.json({
      token,
      isNewUser,
      needsProfileSetup,
      user: sanitizeUser(user),
    });
  } catch (err) {
    return next(err);
  }
});

// POST /api/auth/login-password — Direct login via Email or Mobile Number + Password
router.post("/login-password", async (req, res, next) => {
  try {
    const rawIdentifier = String(req.body.identifier || req.body.email || req.body.phone || "").trim();
    const password = String(req.body.password || "");

    if (!rawIdentifier || !password) {
      return res.status(400).json({ error: "Email/mobile number and password are required" });
    }

    let user = null;
    if (rawIdentifier.includes("@")) {
      const emailCheck = validateEmail(rawIdentifier);
      if (!emailCheck.valid) {
        return res.status(400).json({ error: emailCheck.error });
      }
      user = await prisma.user.findFirst({
        where: { email: { equals: emailCheck.value, mode: "insensitive" } },
      });
    } else {
      const phoneCheck = validateIndianMobile(rawIdentifier);
      if (!phoneCheck.valid) {
        return res.status(400).json({ error: phoneCheck.error });
      }
      const normalizedPhone = normalizePhone(phoneCheck.digits);
      user = await prisma.user.findUnique({ where: { phone: normalizedPhone } });
    }

    if (!user) {
      return res.status(401).json({ error: "Account not found. Please register with Email OTP first." });
    }

    if (!user.passwordHash) {
      return res.status(400).json({ error: "Password not set yet. Use Register / Forgot Password via Email OTP once." });
    }

    if (!verifyPassword(password, user.passwordHash)) {
      return res.status(401).json({ error: "Incorrect password. Please try again or use Email OTP." });
    }

    const token = signAuthToken(user);
    return res.json({
      token,
      user: sanitizeUser(user),
    });
  } catch (err) {
    return next(err);
  }
});

// POST /api/auth/profile-setup — Save Full Name, Mobile Number, Password, and Primary Area
router.post("/profile-setup", requireAuth, async (req, res, next) => {
  try {
    const nameCheck = validateName(req.body.name);
    if (!nameCheck.valid) {
      return res.status(400).json({ error: nameCheck.error });
    }

    const phoneCheck = validateIndianMobile(req.body.phone);
    if (!phoneCheck.valid) {
      return res.status(400).json({ error: phoneCheck.error });
    }
    const normalizedPhone = normalizePhone(phoneCheck.digits);

    const rawEmail = String(req.body.email || "").trim();
    let email = "";
    if (rawEmail) {
      const emailCheck = validateEmail(rawEmail);
      if (!emailCheck.valid) {
        return res.status(400).json({ error: emailCheck.error });
      }
      email = emailCheck.value;
    }

    const password = String(req.body.password || "");
    const defaultArea = String(req.body.defaultArea || "").trim();

    const currentUser = await prisma.user.findUnique({
      where: { id: req.auth.sub },
      select: { id: true, passwordHash: true },
    });
    if (!currentUser) {
      return res.status(404).json({ error: "Customer account not found" });
    }

    if (!currentUser.passwordHash && password.length < 6) {
      return res.status(400).json({ error: "Please create a password (minimum 6 characters)" });
    }
    if (password && password.length < 6) {
      return res.status(400).json({ error: "Password must be at least 6 characters" });
    }

    const existingOwner = await prisma.user.findUnique({
      where: { phone: normalizedPhone },
      select: { id: true },
    });
    if (existingOwner && existingOwner.id !== req.auth.sub) {
      return res.status(409).json({ error: "This mobile number is already linked to another account" });
    }

    if (email) {
      const existingEmailOwner = await prisma.user.findFirst({
        where: {
          email: { equals: email, mode: "insensitive" },
          id: { not: req.auth.sub },
        },
        select: { id: true },
      });
      if (existingEmailOwner) {
        return res.status(409).json({ error: "This email address is already linked to another account" });
      }
    }

    const updatedUser = await prisma.$transaction(async (tx) => {
      const saved = await tx.user.update({
        where: { id: req.auth.sub },
        data: {
          name: nameCheck.value,
          phone: normalizedPhone,
          ...(email ? { email } : {}),
          ...(password ? { passwordHash: hashPassword(password) } : {}),
          ...(defaultArea ? { defaultArea } : {}),
        },
      });
      await grantWelcomeBonusIfEligible(tx, req.auth.sub);
      return saved;
    });

    console.log(
      `[BKS PROFILE SAVED] Name: ${updatedUser.name} | Phone: ${updatedUser.phone} | Email: ${updatedUser.email}`
    );

    return res.json({ user: sanitizeUser(updatedUser) });
  } catch (err) {
    return next(err);
  }
});

module.exports = router;
