const express = require("express");
const prisma = require("../lib/prisma");
const { requireAuth, optionalAuth } = require("../middleware/auth");
const { calculateFareBreakdown, generateOrderCode } = require("../utils/pricing");
const { sendPushToUser } = require("../utils/fcmPush");
const {
  calculateCommissionSplit,
  dispatchOrderToNearbyRiders,
} = require("../utils/riderDispatch");

const router = express.Router();

const ALLOWED_BOOKABLE_SERVICES = ["BIKE_DELIVERY", "AUTO_DELIVERY"];
const TERMINAL_STATUSES = ["DELIVERED", "CANCELLED"];
const isAutoAssignDemoEnabled = () => process.env.AUTO_ASSIGN_DEMO_RIDER === "true";

async function validateCouponForUser(couponCode, userId, baseFare) {
  if (!couponCode) return { coupon: null, error: null };
  const normalized = String(couponCode).trim().toUpperCase();
  const coupon =
    normalized === "BKS50"
      ? null
      : await prisma.coupon.findFirst({
          where: {
            code: normalized,
            isActive: true,
            OR: [{ expiresAt: null }, { expiresAt: { gt: new Date() } }],
          },
        });

  if (!coupon) {
    return { coupon: null, error: "Invalid or expired coupon code" };
  }
  if (baseFare < coupon.minOrderAmount) {
    return {
      coupon: null,
      error: `Minimum order ₹${coupon.minOrderAmount} required for ${coupon.code}`,
    };
  }
  if (userId) {
    const usedCount = await prisma.couponRedemption.count({
      where: { couponId: coupon.id, userId },
    });
    if (usedCount >= coupon.maxUsesPerUser) {
      return { coupon: null, error: `Coupon ${coupon.code} usage limit reached` };
    }
  }
  return { coupon, error: null };
}

// POST /api/orders/estimate
router.post("/estimate", optionalAuth, async (req, res, next) => {
  try {
    const { serviceType, weightKg, distanceKm, couponCode } = req.body;
    if (!ALLOWED_BOOKABLE_SERVICES.includes(serviceType)) {
      return res.status(400).json({ error: "Invalid or unavailable serviceType" });
    }

    const baseEstimate = await calculateFareBreakdown({
      serviceType,
      weightKg,
      distanceKm,
      discountAmount: 0,
    });

    const { coupon, error: couponError } = await validateCouponForUser(
      couponCode,
      req.auth?.sub || null,
      baseEstimate.baseFare
    );

    const finalEstimate = await calculateFareBreakdown({
      serviceType,
      weightKg,
      distanceKm,
      discountAmount: coupon?.discountAmount || 0,
    });

    return res.json({
      ...finalEstimate,
      appliedCoupon: coupon ? coupon.code : null,
      couponError,
    });
  } catch (err) {
    return next(err);
  }
});

// GET /api/orders?filter=ALL|ONGOING|COMPLETED|CANCELLED
router.get("/", requireAuth, async (req, res, next) => {
  try {
    const filter = String(req.query.filter || "ALL").toUpperCase();
    const where = { userId: req.auth.sub };

    if (filter === "COMPLETED") {
      where.status = "DELIVERED";
    } else if (filter === "CANCELLED") {
      where.status = "CANCELLED";
    } else if (filter === "ONGOING") {
      where.status = { notIn: ["DELIVERED", "CANCELLED"] };
    }

    const orders = await prisma.order.findMany({
      where,
      include: { rider: true, coupon: true },
      orderBy: { createdAt: "desc" },
    });

    return res.json({ orders });
  } catch (err) {
    return next(err);
  }
});

// POST /api/orders — Create order, payment record, coupon redemption, and rider match
router.post("/", requireAuth, async (req, res, next) => {
  try {
    const {
      serviceType,
      pickupArea,
      pickupFullAddress,
      pickupLat,
      pickupLng,
      dropArea,
      dropFullAddress,
      dropLat,
      dropLng,
      parcelSummary,
      parcelPhotoLabels,
      weightKg,
      distanceKm,
      useWalletBonus = true,
      couponCode,
    } = req.body;

    if (!ALLOWED_BOOKABLE_SERVICES.includes(serviceType)) {
      return res.status(400).json({ error: "Service is not currently bookable" });
    }
    if (!pickupArea || !pickupFullAddress || !dropArea || !dropFullAddress || !parcelSummary) {
      return res.status(400).json({ error: "Pickup, drop, and parcel summary are required" });
    }

    const baseEstimate = await calculateFareBreakdown({
      serviceType,
      weightKg,
      distanceKm,
      discountAmount: 0,
    });

    const { coupon, error: couponError } = await validateCouponForUser(
      couponCode,
      req.auth.sub,
      baseEstimate.baseFare
    );
    if (couponCode && couponError) {
      return res.status(400).json({ error: couponError });
    }

    const shouldAutoAssign = isAutoAssignDemoEnabled();
    const [service, availableRider] = await Promise.all([
      prisma.service.findUnique({ where: { type: serviceType } }),
      shouldAutoAssign
        ? prisma.rider.findFirst({
            where: { serviceType, isAvailable: true, isVerified: true, activeOrderId: null },
            orderBy: { rating: "desc" },
          })
        : Promise.resolve(null),
    ]);

    const fare = await calculateFareBreakdown({
      serviceType,
      weightKg,
      distanceKm,
      discountAmount: coupon?.discountAmount || 0,
    });
    const commissionSplit = calculateCommissionSplit(fare.fareAmount);

    const initialStatus = availableRider ? "RIDER_ASSIGNED" : "BOOKING_CONFIRMED";
    const orderCode = generateOrderCode();
    const deliveryPin = String(Math.floor(1000 + Math.random() * 9000));
    const parsedParcelPhotos = Array.isArray(parcelPhotoLabels)
      ? JSON.stringify(parcelPhotoLabels.map((item) => String(item).trim()).filter(Boolean).slice(0, 5))
      : typeof parcelPhotoLabels === "string" && parcelPhotoLabels.trim()
        ? parcelPhotoLabels.trim()
        : null;
    const toFiniteFloat = (val) => {
      const n = Number(val);
      return Number.isFinite(n) ? n : null;
    };
    const shouldUseWallet = useWalletBonus !== false;

    const order = await prisma.$transaction(async (tx) => {
      let walletUsed = 0;
      if (shouldUseWallet) {
        const wallet = await tx.wallet.findUnique({ where: { userId: req.auth.sub } });
        if (wallet && wallet.balance > 0) {
          walletUsed = Math.min(wallet.balance, fare.fareAmount);
          if (walletUsed > 0) {
            const nextBalance = wallet.balance - walletUsed;
            await tx.wallet.update({
              where: { id: wallet.id },
              data: {
                balance: nextBalance,
                transactions: {
                  create: {
                    type: "DEBIT",
                    amount: walletUsed,
                    balanceAfter: nextBalance,
                    description: `Applied ₹${walletUsed} Wallet balance on #${orderCode}`,
                  },
                },
              },
            });
          }
        }
      }

      const riderPayableAmount = Math.max(0, fare.fareAmount - walletUsed);
      const effectivePaymentMethod = riderPayableAmount === 0 ? "WALLET" : "CASH";
      const isFullyPaidByWallet = riderPayableAmount === 0;

      const created = await tx.order.create({
        data: {
          orderCode,
          userId: req.auth.sub,
          riderId: availableRider?.id || null,
          couponId: coupon?.id || null,
          serviceType,
          serviceTitle: service?.title || serviceType,
          pickupArea,
          pickupFullAddress,
          pickupLat: toFiniteFloat(pickupLat),
          pickupLng: toFiniteFloat(pickupLng),
          dropArea,
          dropFullAddress,
          dropLat: toFiniteFloat(dropLat),
          dropLng: toFiniteFloat(dropLng),
          parcelSummary,
          parcelPhotos: parsedParcelPhotos,
          deliveryPin,
          weightKg: Number(weightKg) || 1,
          distanceKm: Number(distanceKm) || 1,
          ratePerKm: fare.ratePerKm,
          discountAmount: fare.discountAmount,
          fareAmount: fare.fareAmount,
          platformCommission: commissionSplit.platformCommission,
          riderEarning: commissionSplit.riderEarning,
          walletUsed,
          riderPayableAmount,
          paymentMethod: effectivePaymentMethod,
          paymentStatus: isFullyPaidByWallet ? "PAID" : "PENDING",
          status: initialStatus,
          assignedAt: availableRider ? new Date() : null,
          etaLabel: fare.etaLabel,
          statusLogs: {
            create: [
              { status: "BOOKING_CONFIRMED", note: `Order #${orderCode} booked` },
              ...(availableRider
                ? [
                    {
                      status: "RIDER_ASSIGNED",
                      note: `${availableRider.name} assigned for pickup`,
                    },
                  ]
                : []),
            ],
          },
          payments: {
            create: {
              paymentMethod: effectivePaymentMethod,
              status: isFullyPaidByWallet ? "PAID" : "PENDING",
              amount: isFullyPaidByWallet ? fare.fareAmount : riderPayableAmount,
              paidAt: isFullyPaidByWallet ? new Date() : null,
            },
          },
        },
        include: { rider: true, statusLogs: true, payments: true },
      });

      if (coupon) {
        await tx.couponRedemption.create({
          data: {
            couponId: coupon.id,
            userId: req.auth.sub,
            orderId: created.id,
            discountApplied: fare.discountAmount,
          },
        });
      }

      const billSummaryNote =
        walletUsed > 0
          ? `Bill ₹${fare.fareAmount} • Wallet -₹${walletUsed} • Payable to Rider: ₹${riderPayableAmount}`
          : `Bill ₹${fare.fareAmount} • Payable in Rider App: ₹${riderPayableAmount}`;

      await tx.notification.create({
        data: {
          userId: req.auth.sub,
          title: `Booking Confirmed — #${orderCode}`,
          message: availableRider
            ? `${availableRider.name} assigned. ${billSummaryNote}`
            : `Your ${created.serviceTitle} booking is confirmed. ${billSummaryNote}`,
          isUnread: true,
        },
      });

      return created;
    });

    sendPushToUser(req.auth.sub, {
      title: `Booking Confirmed — #${order.orderCode}`,
      body: `Delivery PIN: ${order.deliveryPin}. Payable to Rider: ₹${order.riderPayableAmount}`,
      data: { orderCode: order.orderCode, status: order.status },
    }).catch(() => {});

    // Trigger real nearby-rider dispatch when demo auto-assign is disabled
    if (!order.riderId && order.status === "BOOKING_CONFIRMED") {
      dispatchOrderToNearbyRiders(order).catch((err) =>
        console.warn("[BKS DISPATCH TRIGGER]", err.message)
      );
    }

    return res.status(201).json({ order });
  } catch (err) {
    if (err.statusCode) {
      return res.status(err.statusCode).json({ error: err.message });
    }
    return next(err);
  }
});

// GET /api/orders/:orderCode — Order details + timeline + messages + rider GPS
router.get("/:orderCode", requireAuth, async (req, res, next) => {
  try {
    const order = await prisma.order.findFirst({
      where: {
        orderCode: req.params.orderCode,
        userId: req.auth.sub,
      },
      include: {
        rider: true,
        coupon: true,
        payments: true,
        statusLogs: { orderBy: { recordedAt: "asc" } },
        messages: { orderBy: { createdAt: "asc" } },
      },
    });

    if (!order) {
      return res.status(404).json({ error: "Order not found" });
    }

    return res.json({ order });
  } catch (err) {
    return next(err);
  }
});

// PATCH /api/orders/:orderCode/status — Customer can ONLY cancel; delivery states belong to Rider API
router.patch("/:orderCode/status", requireAuth, async (req, res, next) => {
  try {
    const { status, note } = req.body;
    const normalizedStatus = String(status || "").trim().toUpperCase();
    if (normalizedStatus !== "CANCELLED") {
      return res.status(403).json({
        error: "Customers can only cancel orders. Delivery statuses are updated by the assigned Rider.",
      });
    }

    const existing = await prisma.order.findFirst({
      where: { orderCode: req.params.orderCode, userId: req.auth.sub },
    });

    if (!existing) {
      return res.status(404).json({ error: "Order not found" });
    }
    if (TERMINAL_STATUSES.includes(existing.status)) {
      return res.status(400).json({ error: `Cannot update order already in ${existing.status} state` });
    }

    const etaByStatus = {
      CANCELLED: "Cancelled",
    };

    const updated = await prisma.$transaction(async (tx) => {
      const nextOrder = await tx.order.update({
        where: { id: existing.id },
        data: {
          status: "CANCELLED",
          etaLabel: "Cancelled",
          cancellationNote: note || "Cancelled by user",
          statusLogs: {
            create: {
              status: "CANCELLED",
              note: note || "Cancelled by user",
            },
          },
        },
        include: { rider: true, statusLogs: { orderBy: { recordedAt: "asc" } } },
      });

      if (existing.riderId) {
        const assignedRider = await tx.rider.findUnique({ where: { id: existing.riderId } });
        if (assignedRider && assignedRider.activeOrderId === existing.id) {
          await tx.rider.update({
            where: { id: assignedRider.id },
            data: {
              activeOrderId: null,
              isAvailable: Boolean(assignedRider.isOnline),
            },
          });
        }
      }

      if (existing.walletUsed > 0) {
        const wallet = await tx.wallet.findUnique({ where: { userId: req.auth.sub } });
        if (wallet) {
          const refundedBalance = wallet.balance + existing.walletUsed;
          await tx.wallet.update({
            where: { id: wallet.id },
            data: {
              balance: refundedBalance,
              transactions: {
                create: {
                  type: "REFUND",
                  amount: existing.walletUsed,
                  balanceAfter: refundedBalance,
                  description: `Refunded Wallet balance from cancelled #${existing.orderCode}`,
                },
              },
            },
          });
        }
      }

      await tx.notification.create({
        data: {
          userId: req.auth.sub,
          title: `Order #${existing.orderCode} Cancelled`,
          message: "Your order has been cancelled.",
          isUnread: true,
        },
      });

      return nextOrder;
    });

    sendPushToUser(req.auth.sub, {
      title: `Order #${existing.orderCode} Update`,
      body: etaByStatus.CANCELLED,
      data: { orderCode: existing.orderCode, status: "CANCELLED" },
    }).catch(() => {});

    return res.json({ order: updated });
  } catch (err) {
    return next(err);
  }
});

// GET & POST /api/orders/:orderCode/messages — Persistent rider/customer chat
router.get("/:orderCode/messages", requireAuth, async (req, res, next) => {
  try {
    const order = await prisma.order.findFirst({
      where: { orderCode: req.params.orderCode, userId: req.auth.sub },
      select: { id: true },
    });
    if (!order) {
      return res.status(404).json({ error: "Order not found" });
    }
    const messages = await prisma.orderMessage.findMany({
      where: { orderId: order.id },
      orderBy: { createdAt: "asc" },
    });
    return res.json({ messages });
  } catch (err) {
    return next(err);
  }
});

router.post("/:orderCode/messages", requireAuth, async (req, res, next) => {
  try {
    const messageText = String(req.body.message || "").trim();
    if (!messageText) {
      return res.status(400).json({ error: "Message text is required" });
    }
    const order = await prisma.order.findFirst({
      where: { orderCode: req.params.orderCode, userId: req.auth.sub },
      select: { id: true },
    });
    if (!order) {
      return res.status(404).json({ error: "Order not found" });
    }

    const msg = await prisma.orderMessage.create({
      data: {
        orderId: order.id,
        senderRole: "CUSTOMER",
        message: messageText,
      },
    });
    return res.status(201).json({ message: msg });
  } catch (err) {
    return next(err);
  }
});

// POST /api/orders/:orderCode/rating — Submit 1-5 star rating & review
router.post("/:orderCode/rating", requireAuth, async (req, res, next) => {
  try {
    const rating = Number(req.body.rating);
    const review = String(req.body.review || "").trim();

    if (!Number.isInteger(rating) || rating < 1 || rating > 5) {
      return res.status(400).json({ error: "Rating must be an integer between 1 and 5" });
    }

    const existing = await prisma.order.findFirst({
      where: { orderCode: req.params.orderCode, userId: req.auth.sub },
    });
    if (!existing) {
      return res.status(404).json({ error: "Order not found" });
    }
    if (existing.status !== "DELIVERED") {
      return res.status(400).json({ error: "Rating can only be submitted after delivery" });
    }

    const updated = await prisma.order.update({
      where: { id: existing.id },
      data: {
        customerRating: rating,
        customerReview: review || null,
      },
      include: { rider: true },
    });

    return res.json({ order: updated });
  } catch (err) {
    return next(err);
  }
});

module.exports = router;
