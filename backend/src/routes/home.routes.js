const express = require("express");
const prisma = require("../lib/prisma");
const { optionalAuth, requireAuth } = require("../middleware/auth");
const { sanitizeUser } = require("../utils/userSerializer");

const router = express.Router();

// GET /api/home — Combined bootstrap feed for BKS Customer Home Screen
router.get("/home", optionalAuth, async (req, res, next) => {
  try {
    const [services, promoBanners, coupons, cityHubs] = await Promise.all([
      prisma.service.findMany({ orderBy: { sortOrder: "asc" } }),
      prisma.promoBanner.findMany({ where: { isActive: true } }),
      prisma.coupon.findMany({ where: { isActive: true } }),
      prisma.address.findMany({ where: { isCityHub: true } }),
    ]);

    let customer = null;
    let savedAddresses = cityHubs;
    let activeOrder = null;
    let recentOrders = [];
    let notifications = [];

    if (req.auth?.sub) {
      const [user, userAddresses, orders, userNotifs] = await Promise.all([
        prisma.user.findUnique({ where: { id: req.auth.sub } }),
        prisma.address.findMany({
          where: { OR: [{ userId: req.auth.sub }, { isCityHub: true }] },
          orderBy: { createdAt: "asc" },
        }),
        prisma.order.findMany({
          where: { userId: req.auth.sub },
          include: { rider: true },
          orderBy: { createdAt: "desc" },
          take: 10,
        }),
        prisma.notification.findMany({
          where: { userId: req.auth.sub },
          orderBy: { createdAt: "desc" },
          take: 20,
        }),
      ]);

      customer = sanitizeUser(user);
      savedAddresses = userAddresses;
      activeOrder =
        orders.find((o) => o.status !== "DELIVERED" && o.status !== "CANCELLED") || null;
      recentOrders = orders.slice(0, 5);
      notifications = userNotifs;
    }

    const visibleServices = services.filter((s) => s.type !== "EXPRESS_DELIVERY");
    const visibleBanners = promoBanners.filter(
      (b) => b.targetService !== "EXPRESS_DELIVERY"
    );
    const visibleOffers = coupons.filter((c) => c.code !== "BKS50");

    return res.json({
      customer,
      services: visibleServices,
      promoBanners: visibleBanners,
      offers: visibleOffers,
      savedAddresses,
      activeOrder,
      recentOrders,
      notifications,
    });
  } catch (err) {
    return next(err);
  }
});

// GET /api/services
router.get("/services", async (_req, res, next) => {
  try {
    const services = await prisma.service.findMany({
      where: { type: { not: "EXPRESS_DELIVERY" } },
      orderBy: { sortOrder: "asc" },
    });
    return res.json({ services });
  } catch (err) {
    return next(err);
  }
});

// GET /api/offers
router.get("/offers", async (_req, res, next) => {
  try {
    const [offers, promoBanners] = await Promise.all([
      prisma.coupon.findMany({ where: { isActive: true, code: { not: "BKS50" } } }),
      prisma.promoBanner.findMany({
        where: { isActive: true, targetService: { not: "EXPRESS_DELIVERY" } },
      }),
    ]);
    return res.json({ offers, promoBanners });
  } catch (err) {
    return next(err);
  }
});

// GET /api/locations?q=bistupur
router.get("/locations", optionalAuth, async (req, res, next) => {
  try {
    const q = String(req.query.q || "").trim();
    const ownerFilter = req.auth?.sub
      ? [{ userId: req.auth.sub }, { isCityHub: true }]
      : [{ isCityHub: true }];

    const locations = await prisma.address.findMany({
      where: {
        AND: [
          { OR: ownerFilter },
          ...(q
            ? [
                {
                  OR: [
                    { areaName: { contains: q, mode: "insensitive" } },
                    { fullAddress: { contains: q, mode: "insensitive" } },
                    { label: { contains: q, mode: "insensitive" } },
                  ],
                },
              ]
            : []),
        ],
      },
      orderBy: { createdAt: "asc" },
    });

    return res.json({ locations });
  } catch (err) {
    return next(err);
  }
});

// POST /api/locations
router.post("/locations", requireAuth, async (req, res, next) => {
  try {
    const areaName = String(req.body.areaName || "").trim();
    const fullAddress = String(req.body.fullAddress || "").trim();
    const label = String(req.body.label || "Saved").trim();
    const landmark = String(req.body.landmark || "").trim();
    const lat = typeof req.body.lat === "number" ? req.body.lat : null;
    const lng = typeof req.body.lng === "number" ? req.body.lng : null;

    if (!areaName || !fullAddress) {
      return res.status(400).json({ error: "areaName and fullAddress are required" });
    }

    const address = await prisma.address.create({
      data: {
        userId: req.auth.sub,
        label,
        areaName,
        fullAddress,
        landmark,
        lat,
        lng,
        city: req.body.city || "Jamshedpur, Jharkhand",
        isCityHub: false,
      },
    });

    return res.status(201).json({ address });
  } catch (err) {
    return next(err);
  }
});

module.exports = router;
