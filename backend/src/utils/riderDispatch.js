const prisma = require("../lib/prisma");
const { sendPushToRider } = require("./fcmPush");

const DEFAULT_COMMISSION_PERCENT = Number(process.env.PLATFORM_COMMISSION_PERCENT || 15);
const DEFAULT_MAX_RADIUS_KM = Number(process.env.DISPATCH_RADIUS_KM || 25);
const DEFAULT_OFFER_TTL_SEC = Number(process.env.DISPATCH_OFFER_TTL_SEC || 45);

function toRad(deg) {
  return (deg * Math.PI) / 180;
}

function haversineKm(lat1, lng1, lat2, lng2) {
  const nums = [lat1, lng1, lat2, lng2].map(Number);
  if (nums.some((n) => !Number.isFinite(n))) return null;

  const [aLat, aLng, bLat, bLng] = nums;
  const R = 6371;
  const dLat = toRad(bLat - aLat);
  const dLng = toRad(bLng - aLng);
  const a =
    Math.sin(dLat / 2) * Math.sin(dLat / 2) +
    Math.cos(toRad(aLat)) *
      Math.cos(toRad(bLat)) *
      Math.sin(dLng / 2) *
      Math.sin(dLng / 2);
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
  return Number((R * c).toFixed(2));
}

function calculateCommissionSplit(fareAmount) {
  const fare = Math.max(0, Math.round(Number(fareAmount) || 0));
  const pct = Math.min(50, Math.max(0, DEFAULT_COMMISSION_PERCENT));
  const platformCommission = Math.round((fare * pct) / 100);
  const riderEarning = Math.max(0, fare - platformCommission);
  return { platformCommission, riderEarning, commissionPercent: pct };
}

function maskBankAccount(rawAccount) {
  const digits = String(rawAccount || "").replace(/\D/g, "");
  if (digits.length < 4) return null;
  return `BANK •••• ${digits.slice(-4)}`;
}

function sanitizeRider(rider) {
  if (!rider) return null;
  return {
    id: rider.id,
    riderCode: rider.riderCode || `BKS${String(rider.id).slice(-5).toUpperCase()}`,
    name: rider.name,
    phone: String(rider.phone || "").startsWith("PENDING_") ? "" : rider.phone,
    email: rider.email || null,
    serviceType: rider.serviceType,
    vehicleInfo: rider.vehicleInfo,
    vehiclePlate: rider.vehiclePlate || null,
    vehicleModel: rider.vehicleModel || null,
    dlNumber: rider.dlNumber || null,
    rcNumber: rider.rcNumber || null,
    aadhaarLast4: rider.aadhaarLast4 || null,
    kycStatus: rider.kycStatus || (rider.isVerified ? "VERIFIED" : "PENDING"),
    isVerified: Boolean(rider.isVerified),
    isOnline: Boolean(rider.isOnline),
    activeOrderId: rider.activeOrderId || null,
    rating: Number(rider.rating || 4.9),
    totalTrips: Number(rider.totalTrips || 0),
    walletBalance: Number(rider.walletBalance || 0),
    cashInHand: Number(rider.cashInHand || 0),
    bankAccountMasked: rider.bankAccountMasked || maskBankAccount(rider.bankAccountNumber),
    bankIfsc: rider.bankIfsc || null,
  };
}

/**
 * Serializes an Order for the Rider App DTO contract.
 * SECURITY: deliveryPin is NEVER included in any Rider response!
 */
function serializeRiderOrder(order, riderLat = null, riderLng = null, offerExpiresInSec = 30) {
  if (!order) return null;

  const split =
    Number(order.riderEarning) > 0 || Number(order.platformCommission) > 0
      ? {
          platformCommission: Number(order.platformCommission || 0),
          riderEarning: Number(order.riderEarning || 0),
        }
      : calculateCommissionSplit(order.fareAmount);

  const distToPickup =
    haversineKm(riderLat, riderLng, order.pickupLat, order.pickupLng) ?? 1.5;

  const etaNum = parseInt(String(order.etaLabel || "").replace(/\D/g, ""), 10);

  return {
    id: order.id,
    orderCode: order.orderCode,
    status: order.status,
    serviceType: order.serviceType,
    pickupArea: order.pickupArea,
    pickupAddress: order.pickupFullAddress,
    pickupLat: Number.isFinite(Number(order.pickupLat)) ? Number(order.pickupLat) : 22.8046,
    pickupLng: Number.isFinite(Number(order.pickupLng)) ? Number(order.pickupLng) : 86.2029,
    dropArea: order.dropArea,
    dropAddress: order.dropFullAddress,
    dropLat: Number.isFinite(Number(order.dropLat)) ? Number(order.dropLat) : 22.7925,
    dropLng: Number.isFinite(Number(order.dropLng)) ? Number(order.dropLng) : 86.1842,
    distanceToPickupKm: distToPickup,
    tripDistanceKm: Number(order.distanceKm || 0),
    etaMinutes: Number.isFinite(etaNum) && etaNum > 0 ? etaNum : 12,
    parcelWeightKg: Number(order.weightKg || 1),
    parcelNote: order.parcelSummary || "Standard parcel",
    fareAmount: Number(order.fareAmount || 0),
    platformCommission: split.platformCommission,
    riderEarning: split.riderEarning,
    paymentMethod: order.paymentMethod || "CASH",
    riderPayableAmount: Number(order.riderPayableAmount || 0),
    customerName: order.user?.name || "Customer",
    customerPhone: order.user?.phone || "",
    offerExpiresInSec: Math.max(0, Math.round(Number(offerExpiresInSec) || 0)),
    createdAt: order.createdAt ? new Date(order.createdAt).toISOString() : null,
  };
}

async function expireStaleDispatchAttempts() {
  return prisma.orderDispatchAttempt.updateMany({
    where: {
      status: "OFFERED",
      expiresAt: { lt: new Date() },
    },
    data: {
      status: "EXPIRED",
      respondedAt: new Date(),
    },
  });
}

/**
 * Finds the nearest eligible verified, online, idle rider who has NOT already
 * been offered/rejected this order, creates a 30s OrderDispatchAttempt, and
 * sends a high-priority FCM ringing alert.
 */
async function dispatchOrderToNearbyRiders(
  order,
  {
    maxDistanceKm = DEFAULT_MAX_RADIUS_KM,
    offerTtlSec = DEFAULT_OFFER_TTL_SEC,
  } = {}
) {
  if (!order || order.riderId || order.status !== "BOOKING_CONFIRMED") {
    return { offered: false, reason: "Order is not eligible for dispatch" };
  }

  await expireStaleDispatchAttempts();

  const existingAttempts = await prisma.orderDispatchAttempt.findMany({
    where: { orderId: order.id },
    select: { riderId: true },
  });
  const excludedIds = existingAttempts.map((a) => a.riderId);

  const candidates = await prisma.rider.findMany({
    where: {
      serviceType: order.serviceType,
      isVerified: true,
      isOnline: true,
      activeOrderId: null,
      ...(excludedIds.length > 0 ? { id: { notIn: excludedIds } } : {}),
    },
  });

  if (!candidates.length) {
    return { offered: false, reason: "No eligible online riders available" };
  }

  const scored = candidates
    .map((rider) => ({
      rider,
      distanceKm: haversineKm(
        rider.currentLat,
        rider.currentLng,
        order.pickupLat,
        order.pickupLng
      ),
    }))
    .filter((entry) => entry.distanceKm === null || entry.distanceKm <= maxDistanceKm)
    .sort((a, b) => {
      const da = a.distanceKm ?? 9999;
      const db = b.distanceKm ?? 9999;
      return da - db;
    });

  if (!scored.length) {
    return { offered: false, reason: `No online rider within ${maxDistanceKm} km` };
  }

  const winner = scored[0];
  const expiresAt = new Date(Date.now() + offerTtlSec * 1000);
  const split =
    Number(order.riderEarning) > 0
      ? { riderEarning: order.riderEarning, platformCommission: order.platformCommission }
      : calculateCommissionSplit(order.fareAmount);

  const attempt = await prisma.orderDispatchAttempt.create({
    data: {
      orderId: order.id,
      riderId: winner.rider.id,
      status: "OFFERED",
      distanceKm: winner.distanceKm ?? 1.5,
      expiresAt,
    },
  });

  await prisma.riderNotification.create({
    data: {
      riderId: winner.rider.id,
      title: `New Delivery Offer • ₹${split.riderEarning}`,
      message: `${order.pickupArea} → ${order.dropArea} (${order.distanceKm} km)`,
      type: "NEW_ORDER_OFFER",
      isUnread: true,
    },
  });

  sendPushToRider(winner.rider.id, {
    title: `New Order • ₹${split.riderEarning}`,
    body: `${order.pickupArea} → ${order.dropArea}`,
    channelId: "bks_rider_incoming_order",
    highPriority: true,
    data: {
      type: "NEW_ORDER_OFFER",
      orderCode: order.orderCode,
      attemptId: attempt.id,
      riderEarning: split.riderEarning,
      pickupArea: order.pickupArea,
      dropArea: order.dropArea,
      expiresAt: expiresAt.toISOString(),
    },
  }).catch(() => {});

  return {
    offered: true,
    riderId: winner.rider.id,
    attemptId: attempt.id,
    distanceKm: winner.distanceKm,
    expiresAt,
  };
}

/**
 * If a customer placed a BOOKING_CONFIRMED order before this rider went Online
 * (or after previous offers expired), offer the oldest eligible unassigned order
 * to this rider so no order is ever orphaned.
 */
async function assignWaitingOrdersToRider(rider, { offerTtlSec = DEFAULT_OFFER_TTL_SEC } = {}) {
  if (!rider || !rider.isVerified || !rider.isOnline || rider.activeOrderId) {
    return 0;
  }

  await expireStaleDispatchAttempts();

  const waitingOrders = await prisma.order.findMany({
    where: {
      riderId: null,
      status: "BOOKING_CONFIRMED",
      serviceType: rider.serviceType,
      dispatchAttempts: {
        none: { riderId: rider.id },
      },
    },
    orderBy: { createdAt: "desc" },
    take: 5,
  });

  if (!waitingOrders.length) return 0;

  let created = 0;
  for (const order of waitingOrders) {
    const dist = haversineKm(
      rider.currentLat,
      rider.currentLng,
      order.pickupLat,
      order.pickupLng
    );
    if (dist !== null && dist > DEFAULT_MAX_RADIUS_KM) {
      continue;
    }

    const expiresAt = new Date(Date.now() + offerTtlSec * 1000);
    const split =
      Number(order.riderEarning) > 0
        ? { riderEarning: order.riderEarning, platformCommission: order.platformCommission }
        : calculateCommissionSplit(order.fareAmount);

    try {
      await prisma.orderDispatchAttempt.create({
        data: {
          orderId: order.id,
          riderId: rider.id,
          status: "OFFERED",
          distanceKm: dist ?? 1.5,
          expiresAt,
        },
      });
      await prisma.riderNotification.create({
        data: {
          riderId: rider.id,
          title: `New Delivery Offer • ₹${split.riderEarning}`,
          message: `${order.pickupArea} → ${order.dropArea} (${order.distanceKm} km)`,
          type: "NEW_ORDER_OFFER",
          isUnread: true,
        },
      });
      sendPushToRider(rider.id, {
        title: `New Order • ₹${split.riderEarning}`,
        body: `${order.pickupArea} → ${order.dropArea}`,
        channelId: "bks_rider_incoming_order",
        highPriority: true,
        data: {
          type: "NEW_ORDER_OFFER",
          orderCode: order.orderCode,
          riderEarning: split.riderEarning,
          pickupArea: order.pickupArea,
          dropArea: order.dropArea,
          expiresAt: expiresAt.toISOString(),
        },
      }).catch(() => {});
      created++;
    } catch (_err) {
      // Ignore unique conflict if already offered concurrently
    }
  }

  return created;
}

/**
 * Periodic sweep: expires timed-out 45s offers and immediately re-offers any
 * still-unassigned BOOKING_CONFIRMED orders to the next nearest eligible rider.
 */
async function redispatchExpiredOrders() {
  const expired = await expireStaleDispatchAttempts();
  const unassigned = await prisma.order.findMany({
    where: {
      riderId: null,
      status: "BOOKING_CONFIRMED",
    },
    orderBy: { createdAt: "asc" },
    take: 15,
  });

  let redispatched = 0;
  for (const order of unassigned) {
    const activeOfferCount = await prisma.orderDispatchAttempt.count({
      where: {
        orderId: order.id,
        status: "OFFERED",
        expiresAt: { gt: new Date() },
      },
    });
    if (activeOfferCount > 0) continue;

    const result = await dispatchOrderToNearbyRiders(order);
    if (result.offered) redispatched++;
  }

  return { expiredCount: expired.count || 0, redispatched };
}

module.exports = {
  haversineKm,
  calculateCommissionSplit,
  maskBankAccount,
  sanitizeRider,
  serializeRiderOrder,
  expireStaleDispatchAttempts,
  dispatchOrderToNearbyRiders,
  assignWaitingOrdersToRider,
  redispatchExpiredOrders,
};
