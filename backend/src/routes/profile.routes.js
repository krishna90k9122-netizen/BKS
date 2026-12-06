const express = require("express");
const prisma = require("../lib/prisma");
const { requireAuth } = require("../middleware/auth");
const { normalizePhone } = require("../utils/pricing");
const {
  sanitizeUser,
  validateName,
  validateEmail,
  validateIndianMobile,
} = require("../utils/userSerializer");

const router = express.Router();

// GET /api/profile
router.get("/", requireAuth, async (req, res, next) => {
  try {
    const user = await prisma.user.findUnique({ where: { id: req.auth.sub } });
    if (!user) {
      return res.status(404).json({ error: "Customer not found" });
    }
    return res.json({ user: sanitizeUser(user) });
  } catch (err) {
    return next(err);
  }
});

// PATCH /api/profile
router.patch("/", requireAuth, async (req, res, next) => {
  try {
    const data = {};
    if (req.body.name !== undefined) {
      const nameCheck = validateName(req.body.name);
      if (!nameCheck.valid) {
        return res.status(400).json({ error: nameCheck.error });
      }
      data.name = nameCheck.value;
    }
    if (req.body.email !== undefined) {
      const emailCheck = validateEmail(req.body.email);
      if (!emailCheck.valid) {
        return res.status(400).json({ error: emailCheck.error });
      }
      const existingEmailOwner = await prisma.user.findFirst({
        where: {
          email: { equals: emailCheck.value, mode: "insensitive" },
          id: { not: req.auth.sub },
        },
        select: { id: true },
      });
      if (existingEmailOwner) {
        return res.status(409).json({ error: "This email is already linked to another account" });
      }
      data.email = emailCheck.value;
    }
    if (req.body.phone !== undefined) {
      const phoneCheck = validateIndianMobile(req.body.phone);
      if (!phoneCheck.valid) {
        return res.status(400).json({ error: phoneCheck.error });
      }
      const normalizedPhone = normalizePhone(phoneCheck.digits);
      const existingPhoneOwner = await prisma.user.findUnique({
        where: { phone: normalizedPhone },
        select: { id: true },
      });
      if (existingPhoneOwner && existingPhoneOwner.id !== req.auth.sub) {
        return res.status(409).json({ error: "This mobile number is already linked to another account" });
      }
      data.phone = normalizedPhone;
    }
    if (typeof req.body.defaultArea === "string" && req.body.defaultArea.trim()) {
      data.defaultArea = req.body.defaultArea.trim();
    }
    if (typeof req.body.pushNotificationsEnabled === "boolean") {
      data.pushNotificationsEnabled = req.body.pushNotificationsEnabled;
    }

    const user = await prisma.user.update({
      where: { id: req.auth.sub },
      data,
    });

    return res.json({ user: sanitizeUser(user) });
  } catch (err) {
    return next(err);
  }
});

// PATCH /api/profile/notifications/read-all
router.patch("/notifications/read-all", requireAuth, async (req, res, next) => {
  try {
    await prisma.notification.updateMany({
      where: { userId: req.auth.sub, isUnread: true },
      data: { isUnread: false },
    });
    return res.json({ success: true });
  } catch (err) {
    return next(err);
  }
});

// POST /api/profile/fcm-token — Save Android Firebase Cloud Messaging device token
router.post("/fcm-token", requireAuth, async (req, res, next) => {
  try {
    const token = String(req.body.fcmToken || "").trim();
    if (!token) {
      return res.status(400).json({ error: "fcmToken is required" });
    }
    await prisma.user.update({
      where: { id: req.auth.sub },
      data: { fcmToken: token },
    });
    return res.json({ success: true });
  } catch (err) {
    return next(err);
  }
});

module.exports = router;
