/**
 * Lightweight sliding-window in-memory rate limiter (zero external dependencies).
 * Protects OTP endpoints from email spam & brute-force guessing.
 */
function createRateLimiter({
  windowMs = 10 * 60 * 1000,
  max = 10,
  message = "Too many requests. Please try again later.",
  keyPrefix = "rl",
} = {}) {
  const hits = new Map();

  // Periodic cleanup to prevent memory growth
  const cleanup = setInterval(() => {
    const now = Date.now();
    for (const [key, timestamps] of hits.entries()) {
      const fresh = timestamps.filter((t) => now - t < windowMs);
      if (fresh.length === 0) hits.delete(key);
      else hits.set(key, fresh);
    }
  }, Math.min(windowMs, 5 * 60 * 1000));
  if (cleanup.unref) cleanup.unref();

  return function rateLimitMiddleware(req, res, next) {
    const forwarded = String(req.headers["x-forwarded-for"] || "").split(",")[0].trim();
    const ip = forwarded || req.socket?.remoteAddress || "unknown";
    const identifier = String(req.body?.email || req.body?.phone || "")
      .trim()
      .toLowerCase();
    const key = `${keyPrefix}:${ip}:${identifier || "anon"}`;

    const now = Date.now();
    const recent = (hits.get(key) || []).filter((t) => now - t < windowMs);

    if (recent.length >= max) {
      const retryAfterSec = Math.ceil((windowMs - (now - recent[0])) / 1000);
      res.setHeader("Retry-After", String(Math.max(1, retryAfterSec)));
      return res.status(429).json({
        success: false,
        error: message,
        message,
        retryAfterSec,
      });
    }

    recent.push(now);
    hits.set(key, recent);
    return next();
  };
}

const otpSendLimiter = createRateLimiter({
  windowMs: 10 * 60 * 1000,
  max: 5,
  keyPrefix: "otp_send",
  message: "Too many OTP requests. Please wait a few minutes before retrying.",
});

const otpVerifyLimiter = createRateLimiter({
  windowMs: 10 * 60 * 1000,
  max: 12,
  keyPrefix: "otp_verify",
  message: "Too many verification attempts. Please wait a few minutes before retrying.",
});

module.exports = {
  createRateLimiter,
  otpSendLimiter,
  otpVerifyLimiter,
};
