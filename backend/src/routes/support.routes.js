const express = require("express");
const prisma = require("../lib/prisma");
const { requireAuth } = require("../middleware/auth");

const router = express.Router();

// GET /api/support — List customer's support tickets
router.get("/", requireAuth, async (req, res, next) => {
  try {
    const tickets = await prisma.supportTicket.findMany({
      where: { userId: req.auth.sub },
      orderBy: { createdAt: "desc" },
    });
    return res.json({ tickets });
  } catch (err) {
    return next(err);
  }
});

// POST /api/support — Create a support ticket
router.post("/", requireAuth, async (req, res, next) => {
  try {
    const subject = String(req.body.subject || "").trim();
    const message = String(req.body.message || "").trim();
    const orderCode = String(req.body.orderCode || "").trim();

    if (!subject || !message) {
      return res.status(400).json({ error: "Subject and message are required" });
    }

    let orderId = null;
    if (orderCode) {
      const order = await prisma.order.findFirst({
        where: { orderCode, userId: req.auth.sub },
        select: { id: true },
      });
      orderId = order?.id || null;
    }

    const ticket = await prisma.supportTicket.create({
      data: {
        userId: req.auth.sub,
        orderId,
        subject,
        message,
      },
    });

    return res.status(201).json({ ticket });
  } catch (err) {
    return next(err);
  }
});

module.exports = router;
