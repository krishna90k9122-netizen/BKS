const crypto = require("crypto");

const WELCOME_BONUS_AMOUNT = 50;

function sanitizeUser(user) {
  if (!user) return null;
  const { passwordHash, ...rest } = user;
  return {
    ...rest,
    hasPassword: Boolean(passwordHash),
    phone: String(user.phone || "").startsWith("PENDING_") ? "" : user.phone,
  };
}

function hashPassword(plainPassword) {
  const password = String(plainPassword || "");
  const salt = crypto.randomBytes(16).toString("hex");
  const derivedKey = crypto.scryptSync(password, salt, 64).toString("hex");
  return `${salt}:${derivedKey}`;
}

function verifyPassword(plainPassword, storedHash) {
  if (!storedHash || !String(storedHash).includes(":")) {
    return false;
  }
  const [salt, originalHex] = String(storedHash).split(":");
  if (!salt || !originalHex) return false;

  const derivedBuffer = crypto.scryptSync(String(plainPassword || ""), salt, 64);
  const originalBuffer = Buffer.from(originalHex, "hex");
  if (derivedBuffer.length !== originalBuffer.length) {
    return false;
  }
  return crypto.timingSafeEqual(derivedBuffer, originalBuffer);
}

function validateName(rawName) {
  const cleaned = String(rawName || "").trim().replace(/\s+/g, " ");
  if (cleaned.length < 2 || cleaned.length > 60) {
    return { valid: false, value: cleaned, error: "Full name must be between 2 and 60 characters" };
  }
  if (!/^[A-Za-z][A-Za-z .'-]{1,59}$/.test(cleaned)) {
    return { valid: false, value: cleaned, error: "Name must contain only valid letters (no numbers or symbols)" };
  }
  const letterCount = (cleaned.match(/[A-Za-z]/g) || []).length;
  if (letterCount < 2) {
    return { valid: false, value: cleaned, error: "Enter a valid full name (at least 2 letters)" };
  }
  return { valid: true, value: cleaned, error: null };
}

function validateEmail(rawEmail) {
  const cleaned = String(rawEmail || "").trim().toLowerCase();
  if (!cleaned) {
    return { valid: false, value: cleaned, error: "Email address is required" };
  }
  if (cleaned.includes("..") || cleaned.startsWith(".") || cleaned.endsWith(".")) {
    return { valid: false, value: cleaned, error: "Please enter a valid email address" };
  }
  if (!/^[a-z0-9._%+-]+@[a-z0-9.-]+\.[a-z]{2,}$/.test(cleaned)) {
    return { valid: false, value: cleaned, error: "Please enter a valid email address (e.g. name@gmail.com)" };
  }
  return { valid: true, value: cleaned, error: null };
}

function validateIndianMobile(rawPhone) {
  let digits = String(rawPhone || "").replace(/\D/g, "");
  if (digits.length === 12 && digits.startsWith("91")) {
    digits = digits.slice(2);
  }
  if (!/^[6-9]\d{9}$/.test(digits)) {
    return {
      valid: false,
      digits,
      error: "Enter a valid 10-digit Indian mobile number starting with 6, 7, 8, or 9",
    };
  }
  if (/^(\d)\1{9}$/.test(digits)) {
    return {
      valid: false,
      digits,
      error: "Please enter a genuine mobile number (repeated digits are not allowed)",
    };
  }
  return { valid: true, digits, error: null };
}

async function grantWelcomeBonusIfEligible(tx, userId) {
  const wallet = await tx.wallet.upsert({
    where: { userId },
    update: {},
    create: { userId, balance: 0 },
  });

  const existingBonus = await tx.walletTransaction.findFirst({
    where: {
      walletId: wallet.id,
      description: { startsWith: "Welcome Bonus" },
    },
    select: { id: true },
  });

  if (existingBonus) {
    return { granted: false, wallet };
  }

  const nextBalance = wallet.balance + WELCOME_BONUS_AMOUNT;
  const updatedWallet = await tx.wallet.update({
    where: { id: wallet.id },
    data: {
      balance: nextBalance,
      transactions: {
        create: {
          type: "CREDIT",
          amount: WELCOME_BONUS_AMOUNT,
          balanceAfter: nextBalance,
          description: `Welcome Bonus • Register & Earn ₹${WELCOME_BONUS_AMOUNT}`,
        },
      },
    },
  });

  await tx.notification.create({
    data: {
      userId,
      title: `₹${WELCOME_BONUS_AMOUNT} Welcome Bonus Credited!`,
      message: `₹${WELCOME_BONUS_AMOUNT} has been added to your BKS Wallet. It will be deducted automatically from your delivery bill.`,
      isUnread: true,
    },
  });

  return { granted: true, wallet: updatedWallet };
}

module.exports = {
  WELCOME_BONUS_AMOUNT,
  sanitizeUser,
  hashPassword,
  verifyPassword,
  validateName,
  validateEmail,
  validateIndianMobile,
  grantWelcomeBonusIfEligible,
};
