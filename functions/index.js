const { onDocumentUpdated, onDocumentCreated } = require("firebase-functions/v2/firestore");
const { onRequest } = require("firebase-functions/v2/https");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore, FieldValue } = require("firebase-admin/firestore");
const { getMessaging } = require("firebase-admin/messaging");
const crypto = require("crypto");

initializeApp();

const DATABASE_ID = "ai-studio-android-esportst-e38a83c4-6b70-448a-9c3c-00af29442c43";
const SUPER_ADMIN_EMAIL = "puranrawat77907@gmail.com";

function getDb() {
  return getFirestore(DATABASE_ID);
}

/**
 * Automatically sends FCM push notifications to all registered players
 * whenever an admin updates Room ID, Room Password, or match details.
 */
exports.onTournamentRoomUpdated = onDocumentUpdated(
  {
    document: "tournaments/{tournamentId}",
    database: DATABASE_ID,
  },
  async (event) => {
    const before = event.data.before.data();
    const after = event.data.after.data();
    if (!before || !after) return;

    const detailsChanged =
      before.roomId !== after.roomId ||
      before.roomPassword !== after.roomPassword ||
      before.matchTime !== after.matchTime ||
      before.title !== after.title ||
      before.rulesSummary !== after.rulesSummary ||
      before.status !== after.status;

    if (!detailsChanged) return;
    const hasCredentials = Boolean(after.roomId && after.roomPassword);
    if (!hasCredentials && before.matchTime === after.matchTime && before.title === after.title && before.status === after.status) {
      return;
    }

    const db = getDb();
    const tournamentId = event.params.tournamentId;
    const regsSnap = await db
      .collection("registrations")
      .where("tournamentId", "==", tournamentId)
      .get();

    const userIds = [...new Set(regsSnap.docs.map((d) => d.data().userId).filter(Boolean))];
    if (userIds.length === 0) return;

    const title = hasCredentials ? "TOURNAMENT ROOM UPDATED!" : "MATCH DETAILS UPDATED!";
    const body = hasCredentials
      ? `Tournament: ${after.gameName} (${after.title})\nRoom ID: ${after.roomId}\nPassword: ${after.roomPassword}\nTime: ${after.matchTime}\nJOIN NOW!`
      : `Tournament: ${after.title}\nSchedule: ${after.matchTime}\nStatus: ${after.status}`;

    const tokens = [];
    for (const uid of userIds) {
      const userDoc = await db.collection("users").doc(uid).get();
      const token = userDoc.data()?.fcmToken;
      if (token) tokens.push(token);
    }

    if (tokens.length > 0) {
      await getMessaging().sendEachForMulticast({
        tokens,
        notification: { title, body },
        data: {
          category: "ROOM_UPDATE",
          tournamentId,
          title,
          body,
        },
        android: {
          priority: "high",
          notification: { channelId: "tournament_rooms" },
        },
      });
    } else {
      const safeTopic = `tournament_${tournamentId.replace(/[^a-zA-Z0-9_-]/g, "_")}`;
      await getMessaging().send({
        topic: safeTopic,
        notification: { title, body },
        data: { category: "ROOM_UPDATE", tournamentId, title, body },
      });
    }
  }
);

/**
 * Dispatches FCM push notifications whenever an admin publishes an entry in /notifications.
 */
exports.onNotificationCreated = onDocumentCreated(
  {
    document: "notifications/{notificationId}",
    database: DATABASE_ID,
  },
  async (event) => {
    const data = event.data.data();
    if (!data) return;

    const db = getDb();
    if (data.createdBy) {
      const adminDoc = await db.collection("admins").doc(data.createdBy).get();
      const creatorDoc = await db.collection("users").doc(data.createdBy).get();
      const isAuthorized =
        (adminDoc.exists && adminDoc.data().active === true) ||
        creatorDoc.data()?.email === SUPER_ADMIN_EMAIL;
      if (!isAuthorized) return;
    }

    const payload = {
      notification: { title: data.title, body: data.body },
      data: {
        category: data.category || "ANNOUNCEMENT",
        tournamentId: data.tournamentId || "",
        title: data.title,
        body: data.body,
      },
    };

    if (data.targetUserId === "ALL") {
      await getMessaging().send({ ...payload, topic: "all_players" });
    } else {
      const userDoc = await db.collection("users").doc(data.targetUserId).get();
      const token = userDoc.data()?.fcmToken;
      if (token) {
        await getMessaging().send({ ...payload, token });
      }
    }
  }
);

/**
 * Authorized Game-Data API Webhook for Automatic Kill Count & Winner Detection.
 * IMPORTANT: Never auto-credits HKR FF Coins; writes results with status PENDING_APPROVAL
 * so Admin must explicitly verify and press APPROVE in the Live Result Dashboard.
 */
exports.ingestMatchResultWebhook = onRequest(async (req, res) => {
  if (req.method !== "POST") {
    res.status(405).send("Method Not Allowed");
    return;
  }

  const secret = process.env.GAME_DATA_WEBHOOK_SECRET;
  if (!secret) {
    res.status(503).send("Authorized game-data webhook secret not configured");
    return;
  }

  const signature = req.headers["x-esports-signature"] || "";
  const expected = crypto
    .createHmac("sha256", secret)
    .update(JSON.stringify(req.body))
    .digest("hex");

  if (!signature || !crypto.timingSafeEqual(Buffer.from(signature), Buffer.from(expected))) {
    res.status(401).send("Invalid game-data signature");
    return;
  }

  const { tournamentId, matchId, entries } = req.body || {};
  if (!tournamentId || !Array.isArray(entries)) {
    res.status(400).send("Invalid payload");
    return;
  }

  const db = getDb();
  const tourSnap = await db.collection("tournaments").doc(tournamentId).get();
  if (!tourSnap.exists) {
    res.status(404).send("Tournament not found");
    return;
  }

  const tour = tourSnap.data();
  const perKill = tour.mode === "CS_BODY_SHOTS" && !tour.perKillReward ? 10 : (tour.perKillReward || 0);
  const winBonus = tour.mode === "CS_BODY_SHOTS" && !tour.winBonus ? 20 : (tour.winBonus || 0);

  const batch = db.batch();
  for (const item of entries) {
    if (!item.userId) continue;
    const kills = Math.max(0, Math.min(100, Number(item.killCount) || 0));
    const winLose = item.winLose === "WIN" ? "WIN" : "LOSE";
    const suggestedReward = (kills * perKill) + (winLose === "WIN" ? winBonus : 0);
    const resultId = `${tournamentId}_${item.userId}`;
    batch.set(
      db.collection("results").doc(resultId),
      {
        tournamentId,
        tournamentTitle: tour.title || "Tournament",
        matchId: matchId || `MATCH_${tournamentId.slice(-6).toUpperCase()}`,
        userId: item.userId,
        playerName: item.playerName || "Player",
        inGameUid: item.inGameUid || "",
        mode: tour.mode || "FULL_MAP",
        killCount: kills,
        winLose,
        rewardCoins: suggestedReward,
        verificationStatus: "PENDING_APPROVAL",
        source: "OFFICIAL_API",
        evidenceNote: "Synced from authorized game-data webhook. Awaiting Admin approval.",
        adminNote: "",
        verifiedBy: "",
        createdAt: FieldValue.serverTimestamp(),
        updatedAt: FieldValue.serverTimestamp(),
      },
      { merge: true }
    );
  }
  await batch.commit();
  res.status(200).json({ ingested: entries.length, verificationStatus: "PENDING_APPROVAL" });
});

/**
 * Verified Payment Gateway Webhook (e.g., Razorpay / Cashfree).
 * Never credits coins based on client screenshots; strictly verifies HMAC-SHA256 signature.
 */
exports.paymentGatewayWebhook = onRequest(async (req, res) => {
  if (req.method !== "POST") {
    res.status(405).send("Method Not Allowed");
    return;
  }

  const webhookSecret = process.env.PAYMENT_WEBHOOK_SECRET;
  if (!webhookSecret) {
    res.status(503).send("Payment webhook secret not configured");
    return;
  }

  const signature = req.headers["x-gateway-signature"] || "";
  const expected = crypto
    .createHmac("sha256", webhookSecret)
    .update(JSON.stringify(req.body))
    .digest("hex");

  if (!signature || !crypto.timingSafeEqual(Buffer.from(signature), Buffer.from(expected))) {
    res.status(401).send("Invalid webhook signature");
    return;
  }

  const { transactionId, status, gatewayOrderId } = req.body || {};
  if (!transactionId || status !== "CAPTURED") {
    res.status(400).send("Ignored event");
    return;
  }

  const db = getDb();
  await db.runTransaction(async (tx) => {
    const txRef = db.collection("transactions").doc(transactionId);
    const txSnap = await tx.get(txRef);
    if (!txSnap.exists || txSnap.data().status !== "PENDING_VERIFICATION") return;

    const { userId, amount } = txSnap.data();
    const walletRef = db.collection("wallets").doc(userId);
    const walletSnap = await tx.get(walletRef);
    const dep = (walletSnap.data()?.depositBalance || 0) + amount;
    const win = walletSnap.data()?.winningBalance || 0;
    const bon = walletSnap.data()?.bonusBalance || 0;

    tx.update(txRef, {
      status: "APPROVED",
      paymentReference: gatewayOrderId || txSnap.data().paymentReference || "",
      updatedAt: FieldValue.serverTimestamp(),
    });
    tx.update(walletRef, {
      depositBalance: dep,
      totalCoins: dep + win + bon,
      updatedAt: FieldValue.serverTimestamp(),
    });
  });

  res.status(200).json({ verified: true });
});
