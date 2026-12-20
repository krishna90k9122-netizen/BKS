const fs = require("fs");
const path = require("path");
const prisma = require("../lib/prisma");

let firebaseAppInitialized = false;
let firebaseUnavailableReason = null;

function getFirebaseMessaging() {
  if (firebaseAppInitialized) {
    const admin = require("firebase-admin");
    return admin.messaging();
  }
  if (firebaseUnavailableReason) {
    return null;
  }

  try {
    const admin = require("firebase-admin");
    let serviceAccount = null;

    if (process.env.FIREBASE_SERVICE_ACCOUNT_JSON) {
      serviceAccount = JSON.parse(process.env.FIREBASE_SERVICE_ACCOUNT_JSON);
    } else {
      const configuredPath =
        process.env.FIREBASE_SERVICE_ACCOUNT_PATH ||
        path.resolve(__dirname, "../../firebase-service-account.json");
      const absPath = path.isAbsolute(configuredPath)
        ? configuredPath
        : path.resolve(__dirname, "../../", configuredPath);
      if (fs.existsSync(absPath)) {
        serviceAccount = JSON.parse(fs.readFileSync(absPath, "utf8"));
      }
    }

    if (!serviceAccount) {
      firebaseUnavailableReason = "firebase-service-account.json not added yet";
      return null;
    }

    if (!admin.apps.length) {
      admin.initializeApp({
        credential: admin.credential.cert(serviceAccount),
      });
    }
    firebaseAppInitialized = true;
    return admin.messaging();
  } catch (err) {
    firebaseUnavailableReason = err.message;
    console.warn("[BKS FCM INIT]", err.message);
    return null;
  }
}

async function sendPushToUser(userId, { title, body, data = {} }) {
  try {
    const user = await prisma.user.findUnique({
      where: { id: userId },
      select: { fcmToken: true, pushNotificationsEnabled: true },
    });

    if (!user || !user.pushNotificationsEnabled || !user.fcmToken) {
      return { sent: false, reason: "User has no active FCM token or disabled alerts" };
    }

    const messaging = getFirebaseMessaging();
    if (!messaging) {
      console.log(`[BKS FCM SKIPPED] (${firebaseUnavailableReason}) -> ${title}`);
      return { sent: false, reason: firebaseUnavailableReason };
    }

    const stringData = Object.fromEntries(
      Object.entries(data).map(([k, v]) => [String(k), String(v ?? "")])
    );

    const messageId = await messaging.send({
      token: user.fcmToken,
      notification: {
        title: String(title || "BKS Delivery"),
        body: String(body || ""),
      },
      data: stringData,
      android: {
        priority: "high",
        notification: {
          channelId: "bks_orders",
        },
      },
    });

    console.log(`[BKS FCM SENT] ${title} -> ${messageId}`);
    return { sent: true, messageId };
  } catch (err) {
    console.error("[BKS FCM ERROR]", err.message);
    if (err.code === "messaging/registration-token-not-registered") {
      await prisma.user
        .update({ where: { id: userId }, data: { fcmToken: null } })
        .catch(() => {});
    }
    return { sent: false, reason: err.message };
  }
}

async function sendPushToRider(
  riderId,
  { title, body, data = {}, channelId = "bks_rider_general", highPriority = true }
) {
  try {
    const rider = await prisma.rider.findUnique({
      where: { id: riderId },
      select: { fcmToken: true, pushNotificationsEnabled: true },
    });

    if (!rider || !rider.pushNotificationsEnabled || !rider.fcmToken) {
      return { sent: false, reason: "Rider has no active FCM token or disabled alerts" };
    }

    const messaging = getFirebaseMessaging();
    if (!messaging) {
      console.log(`[BKS RIDER FCM SKIPPED] (${firebaseUnavailableReason}) -> ${title}`);
      return { sent: false, reason: firebaseUnavailableReason };
    }

    const stringData = Object.fromEntries(
      Object.entries(data).map(([k, v]) => [String(k), String(v ?? "")])
    );

    const messageId = await messaging.send({
      token: rider.fcmToken,
      notification: {
        title: String(title || "BKS Rider"),
        body: String(body || ""),
      },
      data: stringData,
      android: {
        priority: highPriority ? "high" : "normal",
        notification: {
          channelId,
        },
      },
    });

    console.log(`[BKS RIDER FCM SENT] ${title} -> ${messageId}`);
    return { sent: true, messageId };
  } catch (err) {
    console.error("[BKS RIDER FCM ERROR]", err.message);
    if (err.code === "messaging/registration-token-not-registered") {
      await prisma.rider
        .update({ where: { id: riderId }, data: { fcmToken: null } })
        .catch(() => {});
    }
    return { sent: false, reason: err.message };
  }
}

module.exports = { sendPushToUser, sendPushToRider };
