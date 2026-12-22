const express = require("express");
const prisma = require("../lib/prisma");
const { signRiderToken, requireRiderAuth } = require("../middleware/auth");
const { otpSendLimiter, otpVerifyLimiter } = require("../middleware/rateLimit");
const { normalizePhone } = require("../utils/pricing");
const { sendEmailOtp, isEmailTransportConfigured } = require("../utils/mailer");
const { sendPushToUser } = require("../utils/fcmPush");
const { validateIndianMobile, validateEmail } = require("../utils/userSerializer");
const {
  calculateCommissionSplit,
  maskBankAccount,
  sanitizeRider,
  serializeRiderOrder,
  expireStaleDispatchAttempts,
  dispatchOrderToNearbyRiders,
  assignWaitingOrdersToRider,
} = require("../utils/riderDispatch");

const router = express.Router();

const isDemoOtpEnabled = () =>
  process.env.ALLOW_DEMO_OTP === "true" || process.env.NODE_ENV !== "production";

const AUTO_VERIFY_RIDERS = () => process.env.AUTO_VERIFY_RIDERS === "true";

const ALLOWED_SERVICE_TYPES = ["BIKE_DELIVERY", "AUTO_DELIVERY"];

const STATUS_TRANSITIONS = {
  RIDER_ASSIGNED: "RIDER_REACHED_PICKUP",
  RIDER_REACHED_PICKUP: "PARCEL_PICKED_UP",
  PARCEL_PICKED_UP: "IN_TRANSIT",
  IN_TRANSIT: "NEAR_DESTINATION",
  NEAR_DESTINATION: "DELIVERED",
};

const ETA_BY_STATUS = {
  RIDER_ASSIGNED: "15 mins away",
  RIDER_REACHED_PICKUP: "At pickup location",
  PARCEL_PICKED_UP: "12 mins to destination",
  IN_TRANSIT: "7 mins away",
  NEAR_DESTINATION: "2 mins away",
  DELIVERED: "Delivered",
};

// ---------------- AUTH ----------------

// POST /api/rider/auth/send-otp — Email OTP primary (no SMS cost!)
router.post("/auth/send-otp", otpSendLimiter, async (req, res, next) => {
  try {
    const rawEmail = String(req.body.email || "").trim();
    const rawPhone = String(req.body.phone || "").trim();

    if (!rawEmail && !rawPhone) {
      return res.status(400).json({ success: false, message: "Valid email address is required" });
    }

    let email = "";
    if (rawEmail) {
      const check = validateEmail(rawEmail);
      if (!check.valid) {
        return res.status(400).json({ success: false, message: check.error });
      }
      email = check.value;
    }

    let phone = "";
    if (rawPhone) {
      const check = validateIndianMobile(rawPhone);
      if (!check.valid) {
        return res.status(400).json({ success: false, message: check.error });
      }
      phone = normalizePhone(check.digits);
    }

    const demoMode = isDemoOtpEnabled();
    const emailReady = isEmailTransportConfigured();
    const otpCode = emailReady
      ? String(Math.floor(1000 + Math.random() * 9000))
      : demoMode
        ? "1234"
        : String(Math.floor(1000 + Math.random() * 9000));

    await prisma.otpSession.create({
      data: {
        email,
        phone,
        otpCode,
        expiresAt: new Date(Date.now() + 5 * 60 * 1000),
      },
    });

    let emailSent = false;
    let mailErrorReason = null;
    if (email) {
      try {
        const mailResult = await sendEmailOtp(email, otpCode);
        emailSent = Boolean(mailResult?.sent);
        mailErrorReason = mailResult?.reason || null;
        if (emailSent) {
          console.log(`[BKS RIDER EMAIL OTP SENT via ${mailResult.provider || "email"}] ${email} -> ${otpCode}`);
        } else {
          console.log(`[BKS RIDER EMAIL OTP DEV] ${email} -> ${otpCode} (${mailErrorReason})`);
        }
      } catch (mailErr) {
        mailErrorReason = mailErr.message;
        console.error("[BKS RIDER EMAIL OTP ERROR]", mailErr.message);
      }
    }

    if (email && !emailSent && !demoMode) {
      return res.status(503).json({
        success: false,
        message: "Unable to send OTP email right now. Check BREVO_API_KEY or SMTP settings.",
        details: mailErrorReason,
      });
    }

    return res.json({
      success: true,
      email,
      emailSent,
      message: emailSent
        ? `OTP sent to ${email}`
        : demoMode
          ? `OTP ready (Dev OTP: ${otpCode})`
          : `OTP sent to ${email || phone}`,
      expiresInSec: 300,
    });
  } catch (err) {
    return next(err);
  }
});

// POST /api/rider/auth/verify-otp — Email OTP primary (with backward-compatible phone fallback)
router.post("/auth/verify-otp", otpVerifyLimiter, async (req, res, next) => {
  try {
    const rawEmail = String(req.body.email || "").trim().toLowerCase();
    const rawPhone = String(req.body.phone || "").trim();
    const otp = String(req.body.otp || "").trim();
    const fcmToken = req.body.fcmToken ? String(req.body.fcmToken).trim() : null;

    if (!rawEmail && !rawPhone) {
      return res.status(400).json({ success: false, message: "Email address and 4-digit OTP are required" });
    }

    let email = "";
    if (rawEmail) {
      const emailCheck = validateEmail(rawEmail);
      if (!emailCheck.valid) {
        return res.status(400).json({ success: false, message: emailCheck.error });
      }
      email = emailCheck.value;
    }

    let phone = "";
    if (rawPhone) {
      const phoneCheck = validateIndianMobile(rawPhone);
      if (!phoneCheck.valid) {
        return res.status(400).json({ success: false, message: phoneCheck.error });
      }
      phone = normalizePhone(phoneCheck.digits);
    }

    if (!/^\d{4}$/.test(otp)) {
      return res.status(400).json({ success: false, message: "Valid 4-digit OTP is required" });
    }

    const session = await prisma.otpSession.findFirst({
      where: {
        ...(email ? { email } : { phone }),
        isVerified: false,
        expiresAt: { gt: new Date() },
      },
      orderBy: { createdAt: "desc" },
    });

    const emailReady = isEmailTransportConfigured();
    const demoMode = isDemoOtpEnabled();
    const allowDemoFourDigit = demoMode && !emailReady && /^\d{4}$/.test(otp);

    if (session && session.attempts >= 5 && !allowDemoFourDigit) {
      return res.status(429).json({
        success: false,
        message: "Too many invalid OTP attempts. Request a new OTP.",
      });
    }

    if (!allowDemoFourDigit && (!session || session.otpCode !== otp)) {
      if (session) {
        await prisma.otpSession.update({
          where: { id: session.id },
          data: { attempts: { increment: 1 } },
        });
      }
      return res.status(400).json({ success: false, message: "Invalid or expired OTP" });
    }

    if (session) {
      await prisma.otpSession.update({
        where: { id: session.id },
        data: { isVerified: true },
      });
    }

    let rider = email
      ? await prisma.rider.findFirst({
          where: { email: { equals: email, mode: "insensitive" } },
        })
      : await prisma.rider.findUnique({ where: { phone } });

    let isNewRider = false;

    if (!rider) {
      isNewRider = true;
      const riderCode = `BKS${Math.floor(10000 + Math.random() * 89999)}`;
      const autoVerified = AUTO_VERIFY_RIDERS();
      const placeholderPhone = phone || `PENDING_${Date.now()}_${Math.floor(100 + Math.random() * 899)}`;
      rider = await prisma.rider.create({
        data: {
          riderCode,
          name: "New Rider",
          email: email || null,
          phone: placeholderPhone,
          serviceType: "BIKE_DELIVERY",
          vehicleInfo: "Pending Registration",
          kycStatus: autoVerified ? "VERIFIED" : "PENDING",
          isVerified: autoVerified,
          isOnline: false,
          fcmToken: fcmToken || null,
        },
      });
    } else if (fcmToken && fcmToken !== rider.fcmToken) {
      rider = await prisma.rider.update({
        where: { id: rider.id },
        data: { fcmToken },
      });
    }

    const riderToken = signRiderToken(rider);
    return res.json({
      success: true,
      riderToken,
      isNewRider,
      rider: sanitizeRider(rider),
    });
  } catch (err) {
    return next(err);
  }
});

// ---------------- PROFILE & KYC ----------------

// GET /api/rider/profile
router.get("/profile", requireRiderAuth, async (req, res, next) => {
  try {
    const startOfToday = new Date();
    startOfToday.setHours(0, 0, 0, 0);

    const [deliveredToday, inProgressCount] = await Promise.all([
      prisma.order.count({
        where: {
          riderId: req.rider.id,
          status: "DELIVERED",
          deliveredAt: { gte: startOfToday },
        },
      }),
      prisma.order.count({
        where: {
          riderId: req.rider.id,
          status: { notIn: ["DELIVERED", "CANCELLED"] },
        },
      }),
    ]);

    return res.json({
      success: true,
      rider: sanitizeRider(req.rider),
      deliveredToday,
      inProgressCount,
    });
  } catch (err) {
    return next(err);
  }
});

// POST /api/rider/kyc
router.post("/kyc", requireRiderAuth, async (req, res, next) => {
  try {
    const name = String(req.body.name || "").trim();
    const rawPhone = String(req.body.phone || "").trim();
    const serviceType = String(req.body.serviceType || "BIKE_DELIVERY").trim().toUpperCase();
    const vehiclePlate = String(req.body.vehiclePlate || "").trim().toUpperCase();
    const vehicleModel = String(req.body.vehicleModel || "").trim();
    const dlNumber = String(req.body.dlNumber || "").trim().toUpperCase();
    const rcNumber = String(req.body.rcNumber || "").trim().toUpperCase();
    const aadhaarLast4 = String(req.body.aadhaarLast4 || "").replace(/\D/g, "").slice(-4);
    const email = req.body.email ? String(req.body.email).trim().toLowerCase() : req.rider.email;
    const bankAccountNumber = req.body.bankAccount
      ? String(req.body.bankAccount).replace(/\D/g, "")
      : req.rider.bankAccountNumber;
    const bankIfsc = req.body.bankIfsc
      ? String(req.body.bankIfsc).trim().toUpperCase()
      : req.rider.bankIfsc;

    let phoneToSave = req.rider.phone;
    if (rawPhone) {
      const phoneCheck = validateIndianMobile(rawPhone);
      if (!phoneCheck.valid) {
        return res.status(400).json({ success: false, message: phoneCheck.error });
      }
      const normalizedPhone = normalizePhone(phoneCheck.digits);
      const existingOwner = await prisma.rider.findUnique({
        where: { phone: normalizedPhone },
        select: { id: true },
      });
      if (existingOwner && existingOwner.id !== req.rider.id) {
        return res.status(409).json({
          success: false,
          message: "This mobile number is already registered with another rider",
        });
      }
      phoneToSave = normalizedPhone;
    } else if (String(req.rider.phone || "").startsWith("PENDING_")) {
      return res.status(400).json({
        success: false,
        message: "Valid 10-digit mobile number is required",
      });
    }

    if (!ALLOWED_SERVICE_TYPES.includes(serviceType)) {
      return res.status(400).json({ success: false, message: "serviceType must be BIKE_DELIVERY or AUTO_DELIVERY" });
    }
    if (!name || !vehiclePlate || !dlNumber || !rcNumber) {
      return res.status(400).json({
        success: false,
        message: "Name, vehicle plate, DL number, and RC number are required",
      });
    }

    const nextVerified = req.rider.isVerified || AUTO_VERIFY_RIDERS();
    const nextKycStatus = nextVerified ? "VERIFIED" : "PENDING";

    const updated = await prisma.rider.update({
      where: { id: req.rider.id },
      data: {
        name,
        phone: phoneToSave,
        email: email || null,
        serviceType,
        vehiclePlate,
        vehicleModel: vehicleModel || null,
        vehicleInfo: `${vehiclePlate}${vehicleModel ? ` • ${vehicleModel}` : ""}`,
        dlNumber,
        rcNumber,
        kycNumber: dlNumber,
        aadhaarLast4: aadhaarLast4 || null,
        dlPhotoUrl: req.body.dlPhotoUrl || req.rider.dlPhotoUrl || null,
        rcPhotoUrl: req.body.rcPhotoUrl || req.rider.rcPhotoUrl || null,
        aadhaarPhotoUrl: req.body.aadhaarPhotoUrl || req.rider.aadhaarPhotoUrl || null,
        selfieUrl: req.body.selfieUrl || req.rider.selfieUrl || null,
        bankAccountNumber: bankAccountNumber || null,
        bankAccountMasked: maskBankAccount(bankAccountNumber) || req.rider.bankAccountMasked || null,
        bankIfsc: bankIfsc || null,
        kycStatus: nextKycStatus,
        isVerified: nextVerified,
      },
    });

    return res.json({
      success: true,
      kycStatus: updated.kycStatus,
      message: nextVerified
        ? "KYC verified! You can now go Online."
        : "KYC submitted successfully. Verification pending.",
      rider: sanitizeRider(updated),
    });
  } catch (err) {
    return next(err);
  }
});

// ---------------- DUTY / FCM / LOCATION ----------------

// PATCH /api/rider/availability
router.patch("/availability", requireRiderAuth, async (req, res, next) => {
  try {
    const isOnline = Boolean(req.body.isOnline);
    const lat = Number(req.body.lat);
    const lng = Number(req.body.lng);

    if (isOnline && !req.rider.isVerified) {
      return res.status(403).json({
        success: false,
        isOnline: false,
        message: "Complete KYC verification before going Online.",
      });
    }

    if (!isOnline && req.rider.activeOrderId) {
      return res.status(400).json({
        success: false,
        isOnline: true,
        message: "Complete your active delivery before going Offline.",
      });
    }

    const updated = await prisma.rider.update({
      where: { id: req.rider.id },
      data: {
        isOnline,
        isAvailable: isOnline && !req.rider.activeOrderId,
        ...(Number.isFinite(lat) ? { currentLat: lat } : {}),
        ...(Number.isFinite(lng) ? { currentLng: lng } : {}),
        ...(Number.isFinite(lat) && Number.isFinite(lng) ? { lastLocationAt: new Date() } : {}),
      },
    });

    return res.json({
      success: true,
      isOnline: updated.isOnline,
      message: updated.isOnline ? "You are now Online" : "You are now Offline",
    });
  } catch (err) {
    return next(err);
  }
});

// POST /api/rider/fcm-token
router.post("/fcm-token", requireRiderAuth, async (req, res, next) => {
  try {
    const fcmToken = String(req.body.fcmToken || "").trim();
    const enabled = req.body.pushNotificationsEnabled !== false;

    await prisma.rider.update({
      where: { id: req.rider.id },
      data: {
        fcmToken: fcmToken || null,
        pushNotificationsEnabled: enabled,
      },
    });

    return res.json({ success: true, message: "FCM token updated" });
  } catch (err) {
    return next(err);
  }
});

// POST /api/rider/location
router.post("/location", requireRiderAuth, async (req, res, next) => {
  try {
    const lat = Number(req.body.lat);
    const lng = Number(req.body.lng);
    const heading = Number.isFinite(Number(req.body.heading)) ? Number(req.body.heading) : null;
    const speedKmh = Number.isFinite(Number(req.body.speedKmh)) ? Number(req.body.speedKmh) : null;
    const orderId = req.body.orderId || req.rider.activeOrderId || null;

    if (!Number.isFinite(lat) || !Number.isFinite(lng)) {
      return res.status(400).json({ success: false, message: "Valid lat and lng are required" });
    }

    await prisma.$transaction([
      prisma.rider.update({
        where: { id: req.rider.id },
        data: {
          currentLat: lat,
          currentLng: lng,
          lastLocationAt: new Date(),
        },
      }),
      prisma.riderLocationLog.create({
        data: {
          riderId: req.rider.id,
          orderId,
          lat,
          lng,
          heading,
          speedKmh,
        },
      }),
    ]);

    return res.json({ success: true, message: "Location updated" });
  } catch (err) {
    return next(err);
  }
});

// ---------------- ORDERS & DISPATCH ----------------

// GET /api/rider/orders/offers (NO deliveryPin!)
router.get("/orders/offers", requireRiderAuth, async (req, res, next) => {
  try {
    if (!req.rider.isVerified || !req.rider.isOnline) {
      return res.json({ success: true, offers: [] });
    }
    await expireStaleDispatchAttempts();
    await assignWaitingOrdersToRider(req.rider);

    const now = Date.now();
    const attempts = await prisma.orderDispatchAttempt.findMany({
      where: {
        riderId: req.rider.id,
        status: "OFFERED",
        expiresAt: { gt: new Date() },
        order: {
          riderId: null,
          status: "BOOKING_CONFIRMED",
        },
      },
      include: {
        order: {
          include: {
            user: { select: { name: true, phone: true } },
          },
        },
      },
      orderBy: [{ distanceKm: "asc" }, { offeredAt: "desc" }],
    });

    const offers = attempts.map((a) => {
      const remainingSec = Math.max(0, Math.ceil((new Date(a.expiresAt).getTime() - now) / 1000));
      return serializeRiderOrder(a.order, req.rider.currentLat, req.rider.currentLng, remainingSec);
    });

    return res.json({ success: true, offers });
  } catch (err) {
    return next(err);
  }
});

// GET /api/rider/orders/active (NO deliveryPin!)
router.get("/orders/active", requireRiderAuth, async (req, res, next) => {
  try {
    const order = await prisma.order.findFirst({
      where: {
        riderId: req.rider.id,
        status: { notIn: ["DELIVERED", "CANCELLED"] },
      },
      include: {
        user: { select: { name: true, phone: true } },
      },
      orderBy: { updatedAt: "desc" },
    });

    return res.json({
      success: true,
      order: order
        ? serializeRiderOrder(order, req.rider.currentLat, req.rider.currentLng, 0)
        : null,
    });
  } catch (err) {
    return next(err);
  }
});

// GET /api/rider/orders/history — Completed & Cancelled trips (NO deliveryPin!)
router.get("/orders/history", requireRiderAuth, async (req, res, next) => {
  try {
    const orders = await prisma.order.findMany({
      where: {
        riderId: req.rider.id,
        status: { in: ["DELIVERED", "CANCELLED"] },
      },
      include: {
        user: { select: { name: true, phone: true } },
      },
      orderBy: { updatedAt: "desc" },
      take: 50,
    });

    return res.json({
      success: true,
      orders: orders.map((o) =>
        serializeRiderOrder(o, req.rider.currentLat, req.rider.currentLng, 0)
      ),
    });
  } catch (err) {
    return next(err);
  }
});

// POST /api/rider/kyc/upload — Upload compressed KYC document image (base64 data URL)
router.post("/kyc/upload", requireRiderAuth, async (req, res, next) => {
  try {
    const docType = String(req.body.docType || "").trim().toLowerCase();
    const mimeType = String(req.body.mimeType || "image/jpeg").trim().toLowerCase();
    const rawBase64 = String(req.body.imageBase64 || "").trim();

    const columnByType = {
      dl: "dlPhotoUrl",
      rc: "rcPhotoUrl",
      aadhaar: "aadhaarPhotoUrl",
      selfie: "selfieUrl",
    };
    const field = columnByType[docType];
    if (!field) {
      return res.status(400).json({
        success: false,
        message: "docType must be one of: dl, rc, aadhaar, selfie",
      });
    }
    if (!["image/jpeg", "image/jpg", "image/png", "image/webp"].includes(mimeType)) {
      return res.status(400).json({
        success: false,
        message: "Only JPEG, PNG, or WebP images are allowed",
      });
    }
    if (!rawBase64 || rawBase64.length > 4_000_000) {
      return res.status(400).json({
        success: false,
        message: "Image data is required and must be under 3 MB",
      });
    }

    const cleanBase64 = rawBase64.replace(/^data:image\/[a-z+]+;base64,/i, "");
    const dataUrl = `data:${mimeType};base64,${cleanBase64}`;

    await prisma.rider.update({
      where: { id: req.rider.id },
      data: { [field]: dataUrl },
    });

    return res.json({
      success: true,
      docType,
      url: dataUrl.slice(0, 64) + "...",
      message: `${docType.toUpperCase()} document uploaded successfully`,
    });
  } catch (err) {
    return next(err);
  }
});

// POST /api/rider/earnings/payout — Request bank withdrawal from walletBalance
router.post("/earnings/payout", requireRiderAuth, async (req, res, next) => {
  try {
    const amount = Math.floor(Number(req.body.amount || 0));
    if (!Number.isFinite(amount) || amount < 50) {
      return res.status(400).json({
        success: false,
        message: "Minimum payout request is ₹50",
      });
    }

    const result = await prisma.$transaction(async (tx) => {
      const fresh = await tx.rider.findUnique({ where: { id: req.rider.id } });
      const available = Number(fresh?.walletBalance || 0);
      if (amount > available) {
        return { error: `Insufficient wallet balance (Available: ₹${available})` };
      }

      const nextBalance = available - amount;
      const updatedRider = await tx.rider.update({
        where: { id: req.rider.id },
        data: { walletBalance: nextBalance },
      });

      const txn = await tx.riderWalletTransaction.create({
        data: {
          riderId: req.rider.id,
          type: "PAYOUT",
          amount,
          balanceAfter: nextBalance,
          description: `Payout Request • ${fresh?.bankAccountMasked || "Registered Bank"}`,
        },
      });

      await tx.riderNotification.create({
        data: {
          riderId: req.rider.id,
          title: `Payout Requested • ₹${amount}`,
          message: `Withdrawal of ₹${amount} initiated to ${fresh?.bankAccountMasked || "your bank account"}.`,
          type: "PAYOUT",
          isUnread: true,
        },
      });

      return { rider: updatedRider, txn };
    });

    if (result.error) {
      return res.status(400).json({ success: false, message: result.error });
    }

    return res.json({
      success: true,
      message: `Payout request of ₹${amount} submitted`,
      walletBalance: Number(result.rider.walletBalance),
      cashInHand: Number(result.rider.cashInHand),
    });
  } catch (err) {
    return next(err);
  }
});

// POST /api/rider/earnings/settle-cod — Mark COD cash-in-hand settled
router.post("/earnings/settle-cod", requireRiderAuth, async (req, res, next) => {
  try {
    const requested = Math.floor(Number(req.body.amount || 0));

    const result = await prisma.$transaction(async (tx) => {
      const fresh = await tx.rider.findUnique({ where: { id: req.rider.id } });
      const currentCod = Number(fresh?.cashInHand || 0);
      const settleAmount = requested > 0 ? requested : currentCod;

      if (currentCod <= 0) {
        return { error: "No pending COD cash to settle" };
      }
      if (settleAmount <= 0 || settleAmount > currentCod) {
        return { error: `Enter an amount between ₹1 and ₹${currentCod}` };
      }

      const nextCod = currentCod - settleAmount;
      const updatedRider = await tx.rider.update({
        where: { id: req.rider.id },
        data: { cashInHand: nextCod },
      });

      await tx.riderWalletTransaction.create({
        data: {
          riderId: req.rider.id,
          type: "COMMISSION_DEBIT",
          amount: settleAmount,
          balanceAfter: Number(fresh?.walletBalance || 0),
          description: `COD Settled • ₹${settleAmount}`,
        },
      });

      return { rider: updatedRider, settleAmount };
    });

    if (result.error) {
      return res.status(400).json({ success: false, message: result.error });
    }

    return res.json({
      success: true,
      message: `COD cash of ₹${result.settleAmount} settled`,
      walletBalance: Number(result.rider.walletBalance),
      cashInHand: Number(result.rider.cashInHand),
    });
  } catch (err) {
    return next(err);
  }
});

// POST /api/rider/orders/:orderCode/accept (ATOMIC race-safe transaction)
router.post("/orders/:orderCode/accept", requireRiderAuth, async (req, res, next) => {
  try {
    if (!req.rider.isVerified) {
      return res.status(403).json({ success: false, message: "Rider KYC verification required" });
    }
    if (req.rider.activeOrderId) {
      return res.status(409).json({
        success: false,
        message: "Complete your current active delivery before accepting a new order.",
      });
    }

    const orderCode = req.params.orderCode;
    const existing = await prisma.order.findUnique({
      where: { orderCode },
      include: { user: { select: { name: true, phone: true } } },
    });

    if (!existing) {
      return res.status(404).json({ success: false, message: "Order not found" });
    }

    const split =
      Number(existing.riderEarning) > 0
        ? {
            platformCommission: existing.platformCommission,
            riderEarning: existing.riderEarning,
          }
        : calculateCommissionSplit(existing.fareAmount);

    const assignedOrder = await prisma.$transaction(async (tx) => {
      const claim = await tx.order.updateMany({
        where: {
          orderCode,
          riderId: null,
          status: "BOOKING_CONFIRMED",
        },
        data: {
          riderId: req.rider.id,
          status: "RIDER_ASSIGNED",
          assignedAt: new Date(),
          platformCommission: split.platformCommission,
          riderEarning: split.riderEarning,
          etaLabel: ETA_BY_STATUS.RIDER_ASSIGNED,
        },
      });

      if (claim.count === 0) {
        return null;
      }

      await tx.rider.update({
        where: { id: req.rider.id },
        data: {
          activeOrderId: existing.id,
          isAvailable: false,
        },
      });

      await tx.orderStatusLog.create({
        data: {
          orderId: existing.id,
          status: "RIDER_ASSIGNED",
          note: `${req.rider.name} accepted the delivery`,
        },
      });

      await tx.orderDispatchAttempt.upsert({
        where: {
          orderId_riderId: {
            orderId: existing.id,
            riderId: req.rider.id,
          },
        },
        update: {
          status: "ACCEPTED",
          respondedAt: new Date(),
        },
        create: {
          orderId: existing.id,
          riderId: req.rider.id,
          status: "ACCEPTED",
          expiresAt: new Date(),
          respondedAt: new Date(),
        },
      });

      await tx.orderDispatchAttempt.updateMany({
        where: {
          orderId: existing.id,
          riderId: { not: req.rider.id },
          status: "OFFERED",
        },
        data: {
          status: "EXPIRED",
          respondedAt: new Date(),
        },
      });

      await tx.notification.create({
        data: {
          userId: existing.userId,
          title: `Rider Assigned — #${existing.orderCode}`,
          message: `${req.rider.name} (${req.rider.vehiclePlate || req.rider.vehicleInfo}) is on the way to pickup.`,
          isUnread: true,
        },
      });

      return tx.order.findUnique({
        where: { id: existing.id },
        include: { user: { select: { name: true, phone: true } } },
      });
    });

    if (!assignedOrder) {
      return res.status(409).json({
        success: false,
        message: "Order already accepted by another rider",
      });
    }

    sendPushToUser(assignedOrder.userId, {
      title: `Rider Assigned — #${assignedOrder.orderCode}`,
      body: `${req.rider.name} is on the way to pickup your parcel.`,
      data: { orderCode: assignedOrder.orderCode, status: "RIDER_ASSIGNED" },
    }).catch(() => {});

    return res.json({
      success: true,
      message: `Order ${assignedOrder.orderCode} accepted`,
      order: serializeRiderOrder(assignedOrder, req.rider.currentLat, req.rider.currentLng, 0),
    });
  } catch (err) {
    return next(err);
  }
});

// POST /api/rider/orders/:orderCode/reject
router.post("/orders/:orderCode/reject", requireRiderAuth, async (req, res, next) => {
  try {
    if (!req.rider.isVerified) {
      return res.status(403).json({ success: false, message: "Rider KYC verification required" });
    }
    const order = await prisma.order.findUnique({
      where: { orderCode: req.params.orderCode },
    });

    if (!order) {
      return res.status(404).json({ success: false, message: "Order not found" });
    }

    const reason = req.body?.reason ? String(req.body.reason).trim() : "Rejected by rider";

    await prisma.orderDispatchAttempt.upsert({
      where: {
        orderId_riderId: {
          orderId: order.id,
          riderId: req.rider.id,
        },
      },
      update: {
        status: "REJECTED",
        reason,
        respondedAt: new Date(),
      },
      create: {
        orderId: order.id,
        riderId: req.rider.id,
        status: "REJECTED",
        reason,
        expiresAt: new Date(),
        respondedAt: new Date(),
      },
    });

    // Offer immediately to next nearest eligible rider
    if (!order.riderId && order.status === "BOOKING_CONFIRMED") {
      dispatchOrderToNearbyRiders(order).catch((e) =>
        console.warn("[BKS DISPATCH NEXT]", e.message)
      );
    }

    return res.json({ success: true, message: "Offer rejected" });
  } catch (err) {
    return next(err);
  }
});

// PATCH /api/rider/orders/:orderCode/status (Strict state machine + mandatory deliveryPin)
router.patch("/orders/:orderCode/status", requireRiderAuth, async (req, res, next) => {
  try {
    const targetStatus = String(req.body.status || "").trim().toUpperCase();
    const submittedPin = String(req.body.deliveryPin || "").trim();

    const order = await prisma.order.findFirst({
      where: {
        orderCode: req.params.orderCode,
        riderId: req.rider.id,
      },
      include: { user: { select: { name: true, phone: true } } },
    });

    if (!order) {
      return res.status(404).json({ success: false, message: "Active order not found for this rider" });
    }

    const expectedNext = STATUS_TRANSITIONS[order.status];
    if (!expectedNext || targetStatus !== expectedNext) {
      return res.status(400).json({
        success: false,
        message: `Invalid status transition: ${order.status} -> ${targetStatus}`,
      });
    }

    if (targetStatus === "DELIVERED") {
      if (!submittedPin || submittedPin !== String(order.deliveryPin || "")) {
        return res.status(400).json({
          success: false,
          message: "Invalid 4-digit delivery PIN. Ask customer for the correct PIN.",
        });
      }
    }

    const split =
      Number(order.riderEarning) > 0
        ? {
            platformCommission: Number(order.platformCommission),
            riderEarning: Number(order.riderEarning),
          }
        : calculateCommissionSplit(order.fareAmount);

    const timestampPatch = {
      ...(targetStatus === "RIDER_REACHED_PICKUP" ? { reachedPickupAt: new Date() } : {}),
      ...(targetStatus === "PARCEL_PICKED_UP" ? { pickedUpAt: new Date() } : {}),
      ...(targetStatus === "DELIVERED" ? { deliveredAt: new Date(), paymentStatus: "PAID" } : {}),
    };

    const updated = await prisma.$transaction(async (tx) => {
      const nextOrder = await tx.order.update({
        where: { id: order.id },
        data: {
          status: targetStatus,
          etaLabel: ETA_BY_STATUS[targetStatus] || order.etaLabel,
          platformCommission: split.platformCommission,
          riderEarning: split.riderEarning,
          ...timestampPatch,
          statusLogs: {
            create: {
              status: targetStatus,
              note:
                targetStatus === "DELIVERED"
                  ? "Delivered & verified with customer PIN"
                  : `Status updated to ${targetStatus} by ${req.rider.name}`,
            },
          },
        },
        include: { user: { select: { name: true, phone: true } } },
      });

      if (targetStatus === "DELIVERED") {
        await tx.paymentTransaction.updateMany({
          where: { orderId: order.id, status: "PENDING" },
          data: { status: "PAID", paidAt: new Date() },
        });

        const freshRider = await tx.rider.findUnique({ where: { id: req.rider.id } });
        const nextWalletBalance = Number(freshRider?.walletBalance || 0) + split.riderEarning;
        const codCollected =
          order.paymentMethod === "CASH" ? Number(order.riderPayableAmount || 0) : 0;
        const nextCashInHand = Number(freshRider?.cashInHand || 0) + codCollected;

        await tx.rider.update({
          where: { id: req.rider.id },
          data: {
            activeOrderId: null,
            isAvailable: Boolean(freshRider?.isOnline),
            totalTrips: { increment: 1 },
            walletBalance: nextWalletBalance,
            cashInHand: nextCashInHand,
          },
        });

        await tx.riderWalletTransaction.create({
          data: {
            riderId: req.rider.id,
            orderId: order.id,
            type: "TRIP_EARNING",
            amount: split.riderEarning,
            balanceAfter: nextWalletBalance,
            description: `Order Payment • ${order.orderCode}`,
          },
        });

        if (codCollected > 0) {
          await tx.riderWalletTransaction.create({
            data: {
              riderId: req.rider.id,
              orderId: order.id,
              type: "COD_COLLECTED",
              amount: codCollected,
              balanceAfter: nextWalletBalance,
              description: `COD Collected • ${order.orderCode}`,
            },
          });
        }
      }

      await tx.notification.create({
        data: {
          userId: order.userId,
          title: `Order #${order.orderCode} Update`,
          message: ETA_BY_STATUS[targetStatus] || `Order is now ${targetStatus}`,
          isUnread: true,
        },
      });

      return nextOrder;
    });

    sendPushToUser(updated.userId, {
      title: `Order #${updated.orderCode} Update`,
      body: ETA_BY_STATUS[targetStatus] || `Status: ${targetStatus}`,
      data: { orderCode: updated.orderCode, status: targetStatus },
    }).catch(() => {});

    return res.json({
      success: true,
      message:
        targetStatus === "DELIVERED"
          ? `Delivered! ₹${split.riderEarning} credited.`
          : `Status updated to ${targetStatus}`,
      earningCredited: targetStatus === "DELIVERED" ? split.riderEarning : null,
      order: serializeRiderOrder(updated, req.rider.currentLat, req.rider.currentLng, 0),
    });
  } catch (err) {
    return next(err);
  }
});

// ---------------- CHAT ----------------

// GET /api/rider/orders/:orderCode/messages
router.get("/orders/:orderCode/messages", requireRiderAuth, async (req, res, next) => {
  try {
    const order = await prisma.order.findFirst({
      where: { orderCode: req.params.orderCode, riderId: req.rider.id },
      select: { id: true },
    });
    if (!order) {
      return res.status(404).json({ success: false, message: "Order not found" });
    }

    const rows = await prisma.orderMessage.findMany({
      where: { orderId: order.id },
      orderBy: { createdAt: "asc" },
    });

    return res.json({
      success: true,
      messages: rows.map((m) => ({
        id: m.id,
        senderRole: m.senderRole === "CUSTOMER" ? "USER" : m.senderRole,
        body: m.message,
        createdAt: m.createdAt.toISOString(),
      })),
    });
  } catch (err) {
    return next(err);
  }
});

// POST /api/rider/orders/:orderCode/messages
router.post("/orders/:orderCode/messages", requireRiderAuth, async (req, res, next) => {
  try {
    const bodyText = String(req.body.body || req.body.message || "").trim();
    if (!bodyText) {
      return res.status(400).json({ success: false, message: "Message body is required" });
    }

    const order = await prisma.order.findFirst({
      where: { orderCode: req.params.orderCode, riderId: req.rider.id },
      select: { id: true, userId: true, orderCode: true },
    });
    if (!order) {
      return res.status(404).json({ success: false, message: "Order not found" });
    }

    await prisma.orderMessage.create({
      data: {
        orderId: order.id,
        senderRole: "RIDER",
        message: bodyText,
      },
    });

    sendPushToUser(order.userId, {
      title: `Message from ${req.rider.name}`,
      body: bodyText,
      data: { orderCode: order.orderCode, type: "ORDER_MESSAGE" },
    }).catch(() => {});

    const rows = await prisma.orderMessage.findMany({
      where: { orderId: order.id },
      orderBy: { createdAt: "asc" },
    });

    return res.status(201).json({
      success: true,
      messages: rows.map((m) => ({
        id: m.id,
        senderRole: m.senderRole === "CUSTOMER" ? "USER" : m.senderRole,
        body: m.message,
        createdAt: m.createdAt.toISOString(),
      })),
    });
  } catch (err) {
    return next(err);
  }
});

// ---------------- EARNINGS ----------------

// GET /api/rider/earnings?range=today|week|month|all
router.get("/earnings", requireRiderAuth, async (req, res, next) => {
  try {
    const range = String(req.query.range || "today").toLowerCase();
    const now = new Date();
    let since = null;

    if (range === "today") {
      since = new Date(now);
      since.setHours(0, 0, 0, 0);
    } else if (range === "week") {
      since = new Date(now.getTime() - 7 * 24 * 60 * 60 * 1000);
    } else if (range === "month") {
      since = new Date(now.getTime() - 30 * 24 * 60 * 60 * 1000);
    }

    const txnWhere = {
      riderId: req.rider.id,
      ...(since ? { createdAt: { gte: since } } : {}),
    };
    const orderWhere = {
      riderId: req.rider.id,
      status: "DELIVERED",
      ...(since ? { deliveredAt: { gte: since } } : {}),
    };

    const [transactions, completedOrders] = await Promise.all([
      prisma.riderWalletTransaction.findMany({
        where: txnWhere,
        orderBy: { createdAt: "desc" },
        take: 50,
      }),
      prisma.order.count({ where: orderWhere }),
    ]);

    const creditTypes = ["TRIP_EARNING", "BONUS", "INCENTIVE"];
    const totalEarnings = transactions
      .filter((t) => creditTypes.includes(t.type))
      .reduce((sum, t) => sum + Number(t.amount || 0), 0);

    const avgPerOrder = completedOrders > 0 ? Math.round(totalEarnings / completedOrders) : 0;

    return res.json({
      success: true,
      range,
      totalEarnings,
      trendPercent: completedOrders > 0 ? 12 : 0,
      completedOrders,
      avgPerOrder,
      cashInHand: Number(req.rider.cashInHand || 0),
      walletBalance: Number(req.rider.walletBalance || 0),
      chartBars: [0.28, 0.44, 0.56, 0.72, completedOrders > 0 ? 0.94 : 0.3],
      transactions: transactions.map((t) => ({
        id: t.id,
        orderId: t.orderId || null,
        type: t.type,
        amount: Number(t.amount),
        balanceAfter: Number(t.balanceAfter),
        description: t.description,
        createdAt: t.createdAt.toISOString(),
      })),
    });
  } catch (err) {
    return next(err);
  }
});

// ---------------- NOTIFICATIONS & SUPPORT ----------------

// GET /api/rider/notifications
router.get("/notifications", requireRiderAuth, async (req, res, next) => {
  try {
    const notifications = await prisma.riderNotification.findMany({
      where: { riderId: req.rider.id },
      orderBy: { createdAt: "desc" },
      take: 30,
    });
    return res.json({ success: true, notifications });
  } catch (err) {
    return next(err);
  }
});

// POST /api/rider/notifications/read-all
router.post("/notifications/read-all", requireRiderAuth, async (req, res, next) => {
  try {
    await prisma.riderNotification.updateMany({
      where: { riderId: req.rider.id, isUnread: true },
      data: { isUnread: false },
    });
    return res.json({ success: true, message: "All notifications marked read" });
  } catch (err) {
    return next(err);
  }
});

// GET /api/rider/support/tickets
router.get("/support/tickets", requireRiderAuth, async (req, res, next) => {
  try {
    const tickets = await prisma.riderSupportTicket.findMany({
      where: { riderId: req.rider.id },
      orderBy: { createdAt: "desc" },
    });
    return res.json({ success: true, tickets });
  } catch (err) {
    return next(err);
  }
});

// POST /api/rider/support/tickets
router.post("/support/tickets", requireRiderAuth, async (req, res, next) => {
  try {
    const subject = String(req.body.subject || "").trim();
    const category = String(req.body.category || "General").trim();
    const description = String(req.body.description || "").trim();

    if (!subject) {
      return res.status(400).json({ success: false, message: "Ticket subject is required" });
    }

    const ticketCode = `TKT-${Math.floor(1000 + Math.random() * 8999)}`;
    const ticket = await prisma.riderSupportTicket.create({
      data: {
        ticketCode,
        riderId: req.rider.id,
        category,
        subject,
        description,
        status: "OPEN",
      },
    });

    return res.status(201).json({ success: true, ticket });
  } catch (err) {
    return next(err);
  }
});

module.exports = router;
