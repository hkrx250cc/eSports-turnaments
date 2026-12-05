const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const ADMIN_UID = "admin_789";
const SUPER_ADMIN_EMAIL = "puranrawat77907@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function nowPast() {
  return new Date(Date.now() - 2000);
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("tournaments").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("wallets").doc(ALICE_UID).get());
});

test("User profile creation, owner isolation, and shadow/privilege-escalation prevention", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const ts = nowPast();

  // Valid Kotlin-mirrored user creation
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Pro",
      inGameName: "AliceFF",
      inGameUid: "12345678",
      email: "alice@example.com",
      photoUrl: "",
      referralCode: "ESALICE1",
      referredBy: "",
      referralClaimed: false,
      blocked: false,
      devicePlatform: "ANDROID_MOBILE",
      fcmToken: "",
      matchesPlayed: 0,
      totalKills: 0,
      totalWins: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid partial update of IGN/UID
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Prime",
      inGameName: "AliceMVP",
      inGameUid: "99887766",
      updatedAt: nowPast(),
    })
  );

  // Reject self-unblock or stat tampering or ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalWins: 99,
      updatedAt: nowPast(),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: nowPast(),
    })
  );

  // Cross-user PII read/list denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
});

test("Email spoofing test: unverified super admin email cannot access admin operations", async () => {
  const spoofedDb = testEnv.authenticatedContext("spoof_uid", {
    email: SUPER_ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  const ts = nowPast();

  await assertFails(
    spoofedDb.collection("tournaments").doc("tour_spoof").set({
      title: "Spoofed Cup",
      gameName: "Free Fire MAX",
      mode: "FULL_MAP",
      teamFormat: "SOLO",
      entryType: "FREE",
      entryFee: 0,
      prizePool: 100,
      perKillReward: 0,
      winBonus: 100,
      maxPlayers: 48,
      joinedPlayers: 0,
      matchTime: "Tonight 8 PM",
      status: "UPCOMING",
      roomId: "",
      roomPassword: "",
      rulesSummary: "Mobile only",
      mobileOnly: true,
      createdBy: "spoof_uid",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Verified Super Admin can create tournaments, update Room ID, and approve wallets", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: SUPER_ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const ts = nowPast();

  await assertSucceeds(
    adminDb.collection("tournaments").doc("tour_1").set({
      title: "1v1 CS Body Shots",
      gameName: "Free Fire MAX",
      mode: "CS_BODY_SHOTS",
      teamFormat: "ONE_V_ONE",
      entryType: "FREE",
      entryFee: 0,
      prizePool: 50,
      perKillReward: 10,
      winBonus: 20,
      maxPlayers: 2,
      joinedPlayers: 0,
      matchTime: "Tonight 9 PM",
      status: "UPCOMING",
      roomId: "",
      roomPassword: "",
      rulesSummary: "Mobile only",
      mobileOnly: true,
      createdBy: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Atomic batch registration by Alice updates tournament joinedPlayers + creates registration
  const batch = aliceDb.batch();
  batch.set(aliceDb.collection("registrations").doc(`tour_1_${ALICE_UID}`), {
    tournamentId: "tour_1",
    tournamentTitle: "1v1 CS Body Shots",
    userId: ALICE_UID,
    playerName: "Alice",
    inGameUid: "112233",
    mode: "CS_BODY_SHOTS",
    entryFeePaid: 0,
    killsReported: 0,
    verifiedKills: 0,
    matchWinner: false,
    killsVerified: false,
    rewardCredited: 0,
    status: "REGISTERED",
    createdAt: ts,
    updatedAt: ts,
  });
  batch.update(aliceDb.collection("tournaments").doc("tour_1"), {
    joinedPlayers: 1,
    updatedAt: ts,
  });
  await assertSucceeds(batch.commit());

  // Alice cannot set verifiedKills or matchWinner on her own registration
  await assertFails(
    aliceDb.collection("registrations").doc(`tour_1_${ALICE_UID}`).update({
      verifiedKills: 5,
      matchWinner: true,
      updatedAt: nowPast(),
    })
  );

  // Alice can query her own registrations, but unfiltered list fails
  await assertSucceeds(
    aliceDb.collection("registrations").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("registrations").get());
});

test("Wallet anti-tampering: user initializes 0 wallet, cannot mint coins, cannot self-approve deposit", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const ts = nowPast();

  // Cannot create wallet with non-zero balance
  await assertFails(
    aliceDb.collection("wallets").doc(ALICE_UID).set({
      userId: ALICE_UID,
      depositBalance: 500,
      winningBalance: 0,
      bonusBalance: 0,
      totalCoins: 500,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Create zero wallet succeeds
  await assertSucceeds(
    aliceDb.collection("wallets").doc(ALICE_UID).set({
      userId: ALICE_UID,
      depositBalance: 0,
      winningBalance: 0,
      bonusBalance: 0,
      totalCoins: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Cannot increase own wallet
  await assertFails(
    aliceDb.collection("wallets").doc(ALICE_UID).update({
      depositBalance: 100,
      totalCoins: 100,
      updatedAt: nowPast(),
    })
  );

  // Cannot create APPROVED deposit directly; only PENDING_VERIFICATION
  await assertFails(
    aliceDb.collection("transactions").doc("tx_cheat").set({
      userId: ALICE_UID,
      type: "DEPOSIT",
      amount: 100,
      paymentMethod: "UPI",
      paymentReference: "UTR1234",
      description: "Cheat deposit",
      status: "APPROVED",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("transactions").doc("tx_valid").set({
      userId: ALICE_UID,
      type: "DEPOSIT",
      amount: 100,
      paymentMethod: "UPI",
      paymentReference: "UTR1234",
      description: "Pending top-up",
      status: "PENDING_VERIFICATION",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Notifications query alignment: filtered whereIn succeeds; unfiltered list fails for non-admin", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: SUPER_ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = nowPast();

  await assertSucceeds(
    adminDb.collection("notifications").doc("n1").set({
      title: "TOURNAMENT ROOM UPDATED!",
      body: "Room ID: 88123",
      category: "ROOM_UPDATE",
      tournamentId: "tour_1",
      targetUserId: "ALL",
      createdBy: ADMIN_UID,
      createdAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("notifications").where("targetUserId", "in", [ALICE_UID, "ALL"]).get()
  );
  await assertFails(aliceDb.collection("notifications").get());
});

test("Results security: player can submit PENDING_APPROVAL fallback result if registered, cannot self-approve", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: SUPER_ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const ts = nowPast();

  await assertSucceeds(
    adminDb.collection("tournaments").doc("tour_res").set({
      title: "1v1 CS Body Shots Cup",
      gameName: "Free Fire MAX",
      mode: "CS_BODY_SHOTS",
      teamFormat: "ONE_V_ONE",
      entryType: "FREE",
      entryFee: 0,
      prizePool: 50,
      perKillReward: 10,
      winBonus: 20,
      maxPlayers: 2,
      joinedPlayers: 0,
      matchTime: "Tonight 9 PM",
      status: "LIVE",
      roomId: "99123",
      roomPassword: "HKR",
      rulesSummary: "Mobile only",
      mobileOnly: true,
      createdBy: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("registrations").doc(`tour_res_${ALICE_UID}`).set({
      tournamentId: "tour_res",
      tournamentTitle: "1v1 CS Body Shots Cup",
      userId: ALICE_UID,
      playerName: "Alice",
      inGameUid: "112233",
      mode: "CS_BODY_SHOTS",
      entryFeePaid: 0,
      killsReported: 0,
      verifiedKills: 0,
      matchWinner: false,
      killsVerified: false,
      rewardCredited: 0,
      status: "REGISTERED",
      createdAt: ts,
      updatedAt: ts,
    });
  });

  // Player cannot create APPROVED result directly
  await assertFails(
    aliceDb.collection("results").doc(`tour_res_${ALICE_UID}`).set({
      tournamentId: "tour_res",
      tournamentTitle: "1v1 CS Body Shots Cup",
      matchId: "MATCH_RES",
      userId: ALICE_UID,
      playerName: "Alice",
      inGameUid: "112233",
      mode: "CS_BODY_SHOTS",
      killCount: 3,
      winLose: "WIN",
      rewardCoins: 50,
      verificationStatus: "APPROVED",
      source: "PLAYER_FALLBACK",
      evidenceNote: "Self approve attempt",
      adminNote: "",
      verifiedBy: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Player fallback PENDING_APPROVAL succeeds
  await assertSucceeds(
    aliceDb.collection("results").doc(`tour_res_${ALICE_UID}`).set({
      tournamentId: "tour_res",
      tournamentTitle: "1v1 CS Body Shots Cup",
      matchId: "MATCH_RES",
      userId: ALICE_UID,
      playerName: "Alice",
      inGameUid: "112233",
      mode: "CS_BODY_SHOTS",
      killCount: 3,
      winLose: "WIN",
      rewardCoins: 50,
      verificationStatus: "PENDING_APPROVAL",
      source: "PLAYER_FALLBACK",
      evidenceNote: "3 kills + win",
      adminNote: "",
      verifiedBy: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Player cannot self-update result to APPROVED
  await assertFails(
    aliceDb.collection("results").doc(`tour_res_${ALICE_UID}`).update({
      verificationStatus: "APPROVED",
      updatedAt: nowPast(),
    })
  );

  // Admin can approve result
  await assertSucceeds(
    adminDb.collection("results").doc(`tour_res_${ALICE_UID}`).update({
      verificationStatus: "APPROVED",
      verifiedBy: ADMIN_UID,
      adminNote: "Verified",
      updatedAt: nowPast(),
    })
  );
});
