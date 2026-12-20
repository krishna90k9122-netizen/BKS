const jwt = require("jsonwebtoken");
const prisma = require("../lib/prisma");

const JWT_SECRET = process.env.JWT_SECRET || "bks-jamshedpur-dev-secret";

function signAuthToken(user) {
  return jwt.sign(
    {
      sub: user.id,
      phone: user.phone,
      customerCode: user.customerCode,
      role: "USER",
    },
    JWT_SECRET,
    { expiresIn: "30d" }
  );
}

function signRiderToken(rider) {
  return jwt.sign(
    {
      sub: rider.id,
      phone: rider.phone,
      riderCode: rider.riderCode || null,
      serviceType: rider.serviceType,
      role: "RIDER",
    },
    JWT_SECRET,
    { expiresIn: "30d" }
  );
}

function extractBearerToken(req) {
  const header = req.headers.authorization || "";
  if (!header.startsWith("Bearer ")) return null;
  return header.slice(7).trim() || null;
}

function requireAuth(req, res, next) {
  const token = extractBearerToken(req);
  if (!token) {
    return res.status(401).json({ error: "Authorization token required" });
  }

  try {
    const payload = jwt.verify(token, JWT_SECRET);
    if (payload.role === "RIDER") {
      return res.status(403).json({ error: "Rider tokens cannot access customer endpoints" });
    }
    req.auth = payload;
    return next();
  } catch (err) {
    return res.status(401).json({ error: "Invalid or expired token" });
  }
}

async function requireRiderAuth(req, res, next) {
  const token = extractBearerToken(req);
  if (!token) {
    return res.status(401).json({ error: "Rider authorization token required" });
  }

  try {
    const payload = jwt.verify(token, JWT_SECRET);
    if (payload.role !== "RIDER") {
      return res.status(403).json({ error: "Rider access required" });
    }

    const rider = await prisma.rider.findUnique({ where: { id: payload.sub } });
    if (!rider) {
      return res.status(401).json({ error: "Rider account not found" });
    }

    req.auth = payload;
    req.rider = rider;
    return next();
  } catch (_err) {
    return res.status(401).json({ error: "Invalid or expired rider token" });
  }
}

function optionalAuth(req, _res, next) {
  const token = extractBearerToken(req);
  if (token) {
    try {
      const payload = jwt.verify(token, JWT_SECRET);
      req.auth = payload.role === "RIDER" ? null : payload;
    } catch (_err) {
      req.auth = null;
    }
  }
  return next();
}

module.exports = {
  signAuthToken,
  signRiderToken,
  requireAuth,
  requireRiderAuth,
  optionalAuth,
};
