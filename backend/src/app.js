const express = require("express");
const cors = require("cors");
const prisma = require("./lib/prisma");

const authRoutes = require("./routes/auth.routes");
const homeRoutes = require("./routes/home.routes");
const ordersRoutes = require("./routes/orders.routes");
const profileRoutes = require("./routes/profile.routes");
const walletRoutes = require("./routes/wallet.routes");
const supportRoutes = require("./routes/support.routes");
const riderRoutes = require("./routes/rider.routes");

const app = express();

app.use(cors());
app.use(express.json({ limit: "6mb" }));

app.get("/health", async (_req, res) => {
  try {
    await prisma.$queryRaw`SELECT 1`;
    res.json({ status: "ok", database: "connected", service: "bks-backend" });
  } catch (err) {
    res.status(500).json({ status: "error", database: "disconnected", message: err.message });
  }
});

app.use("/api/auth", authRoutes);
app.use("/api", homeRoutes);
app.use("/api/orders", ordersRoutes);
app.use("/api/profile", profileRoutes);
app.use("/api/wallet", walletRoutes);
app.use("/api/support", supportRoutes);
app.use("/api/rider", riderRoutes);

app.use((_req, res) => {
  res.status(404).json({ error: "Route not found" });
});

app.use((err, _req, res, _next) => {
  console.error("Unhandled API error:", err);
  res.status(500).json({ error: "Internal server error" });
});

module.exports = app;
