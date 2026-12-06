const prisma = require("../lib/prisma");

const FALLBACK_RULES = {
  BIKE_DELIVERY: [
    { minWeightKg: 0, maxWeightKg: 20, baseFare: 0, ratePerKm: 14, minFare: 20 },
    { minWeightKg: 20.01, maxWeightKg: 40, baseFare: 0, ratePerKm: 50, minFare: 50 },
    { minWeightKg: 40.01, maxWeightKg: 60, baseFare: 0, ratePerKm: 58, minFare: 58 },
  ],
  AUTO_DELIVERY: [{ minWeightKg: 0, maxWeightKg: 300, baseFare: 60, ratePerKm: 32, minFare: 120 }],
  EXPRESS_DELIVERY: [{ minWeightKg: 0, maxWeightKg: 40, baseFare: 45, ratePerKm: 24, minFare: 95 }],
};

async function findApplicablePricingRule(serviceType, safeWeight) {
  const dbRule = await prisma.pricingRule.findFirst({
    where: {
      serviceType,
      isActive: true,
      minWeightKg: { lte: safeWeight },
      maxWeightKg: { gte: safeWeight },
    },
    orderBy: { minWeightKg: "asc" },
  });

  if (dbRule) return dbRule;

  const fallbackList = FALLBACK_RULES[serviceType] || [];
  return (
    fallbackList.find((r) => safeWeight >= r.minWeightKg && safeWeight <= r.maxWeightKg) ||
    fallbackList[fallbackList.length - 1] || {
      baseFare: 0,
      ratePerKm: 20,
      minFare: 30,
    }
  );
}

async function calculateFareBreakdown({
  serviceType,
  weightKg = 5,
  distanceKm = 5,
  discountAmount = 0,
}) {
  const safeWeight = Math.max(0.5, Number(weightKg) || 1);
  const safeDistance = Math.max(1, Number(distanceKm) || 1);

  const rule = await findApplicablePricingRule(serviceType, safeWeight);
  const rawFare = Math.round(rule.baseFare + safeDistance * rule.ratePerKm);
  const baseFare = Math.max(rule.minFare, rawFare);

  const appliedDiscount = Math.min(
    Math.max(0, Number(discountAmount) || 0),
    Math.max(0, baseFare - 20)
  );
  const fareAmount = Math.max(20, baseFare - appliedDiscount);

  const etaLabel =
    serviceType === "EXPRESS_DELIVERY"
      ? "12–20 mins"
      : serviceType === "AUTO_DELIVERY"
        ? "20–35 mins"
        : "15–25 mins";

  return {
    ratePerKm: rule.ratePerKm,
    baseFare,
    discountAmount: appliedDiscount,
    fareAmount,
    etaLabel,
  };
}

function normalizePhone(rawPhone) {
  const digits = String(rawPhone || "").replace(/\D/g, "");
  if (digits.length === 10) return `+91 ${digits.slice(0, 5)} ${digits.slice(5)}`;
  if (digits.length === 12 && digits.startsWith("91")) {
    const local = digits.slice(2);
    return `+91 ${local.slice(0, 5)} ${local.slice(5)}`;
  }
  return String(rawPhone || "").trim();
}

function generateOrderCode() {
  const randomDigits = Math.floor(10000 + Math.random() * 89999);
  return `BKS${randomDigits}`;
}

module.exports = {
  calculateFareBreakdown,
  normalizePhone,
  generateOrderCode,
};
