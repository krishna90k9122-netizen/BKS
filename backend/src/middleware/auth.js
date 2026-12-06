const jwt = require("jsonwebtoken");

const JWT_SECRET = process.env.JWT_SECRET || "bks-jamshedpur-dev-secret";

function signAuthToken(user) {
  return jwt.sign(
    {
      sub: user.id,
      phone: user.phone,
      customerCode: user.customerCode,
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
    req.auth = payload;
    return next();
  } catch (err) {
    return res.status(401).json({ error: "Invalid or expired token" });
  }
}

function optionalAuth(req, _res, next) {
  const token = extractBearerToken(req);
  if (token) {
    try {
      req.auth = jwt.verify(token, JWT_SECRET);
    } catch (_err) {
      req.auth = null;
    }
  }
  return next();
}

module.exports = {
  signAuthToken,
  requireAuth,
  optionalAuth,
};
