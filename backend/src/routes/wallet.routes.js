const express = require("express");
const prisma = require("../lib/prisma");
const { requireAuth } = require("../middleware/auth");

const router = express.Router();

// GET /api/wallet — Get BKS Wallet balance and ledger transactions
router.get("/", requireAuth, async (req, res, next) => {
  try {
    let wallet = await prisma.wallet.findUnique({
      where: { userId: req.auth.sub },
      include: {
        transactions: {
          orderBy: { createdAt: "desc" },
          take: 30,
        },
      },
    });

    if (!wallet) {
      wallet = await prisma.wallet.create({
        data: { userId: req.auth.sub, balance: 0 },
        include: { transactions: true },
      });
    }

    return res.json({ wallet });
  } catch (err) {
    return next(err);
  }
});

// POST /api/wallet/topup — Disabled (BKS Wallet holds ₹50 Welcome Bonus only; remaining bill is collected via Rider App)
router.post("/topup", requireAuth, async (_req, res) => {
  return res.status(400).json({
    error: "Online wallet top-up is disabled. BKS Wallet credits ₹50 Welcome Bonus on registration; remaining delivery bills are settled in the Rider App.",
  });
});

module.exports = router;
