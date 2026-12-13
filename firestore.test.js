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
const ADMIN_EMAIL = "priyojitchowdhury2001@gmail.com";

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

test("Unauthenticated user: cannot read or write any user or subcollection docs", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      fullName: "Alice",
      role: "user",
      activePlanId: "free",
      favoriteTeams: ["India"],
      favoritePlayers: ["Virat Kohli"],
      reminderMatchIds: [],
      customAlertWickets: false,
      customAlertMilestones: false,
      customAlertPowerplay: false,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("subscriptions").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("local_matches").get()
  );
  await assertFails(unauthDb.collection("players").doc("WX-ALICE1").get());
  await assertFails(
    unauthDb.collection("players").doc("WX-ALICE1").set({
      playerUniqueId: "WX-ALICE1",
      ownerUserId: ALICE_UID,
      displayName: "Alice",
      roleLabel: "All-Rounder",
      matchesPlayed: 0,
      totalRuns: 0,
      totalBalls: 0,
      fours: 0,
      sixes: 0,
      wickets: 0,
      highScore: 0,
      lastTournamentName: "",
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("UserAccount: owner create, partial update, role escalation prevention, and cross-user isolation", async () => {
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true })
    .firestore();
  const bobDb = testEnv
    .authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true })
    .firestore();
  const created = new Date(Date.now() - 10000);

  // Reject self-assigned admin role on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      fullName: "Alice",
      role: "admin",
      activePlanId: "free",
      favoriteTeams: ["India"],
      favoritePlayers: [],
      reminderMatchIds: [],
      customAlertWickets: false,
      customAlertMilestones: false,
      customAlertPowerplay: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid create matching Kotlin UserAccount payload (no @DocumentId field), including phoneNumber
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "",
      phoneNumber: "+919876543210",
      fullName: "Alice",
      role: "user",
      activePlanId: "free",
      favoriteTeams: ["India", "RCB"],
      favoritePlayers: ["Virat Kohli"],
      reminderMatchIds: [],
      customAlertWickets: true,
      customAlertMilestones: false,
      customAlertPowerplay: false,
      playerUniqueId: "WX-ALICE1",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid partial update of favoriteTeams, pinnedMatchId & activePlanId
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      favoriteTeams: ["India", "RCB", "Australia"],
      activePlanId: "pro_yearly",
      pinnedMatchId: "ind_vs_aus_3rd_t20",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject changing playerUniqueId once assigned
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      playerUniqueId: "WX-HIJACK",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isVerified: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject role escalation on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject cross-user read and list
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
});

test("Subscriptions, Transactions, and History: valid demo lifecycle and terminal locking", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const nowMs = Date.now();

  // Create demo subscription
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("subscriptions").doc("sub_1").set({
      userId: ALICE_UID,
      planId: "pro_yearly",
      status: "demo_active",
      provider: "demo",
      startedAtMs: nowMs,
      expiresAtMs: nowMs + 365 * 86400000,
      cancelAtPeriodEnd: false,
      demoMode: true,
      couponCode: "WICKET20",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Create demo invoice transaction
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").set({
      userId: ALICE_UID,
      subscriptionId: "sub_1",
      planId: "pro_yearly",
      couponCode: "WICKET20",
      amountInr: 79,
      discountInr: 20,
      currency: "INR",
      provider: "demo",
      idempotencyKey: "idem_12345678",
      status: "demo_success",
      invoiceNumber: "DEMO-INV-20261212-1001",
      demoMode: true,
      createdAt: created,
    })
  );

  // Create subscription history log
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("subscription_history").doc("hist_1").set({
      userId: ALICE_UID,
      subscriptionId: "sub_1",
      action: "activated",
      fromPlanId: "free",
      toPlanId: "pro_yearly",
      notes: "Activated Demo Pro Yearly with coupon WICKET20",
      createdAt: created,
    })
  );

  // Transactions and history are immutable for users
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").update({
      amountInr: 0,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("subscription_history").doc("hist_1").delete()
  );

  // Cancel at period end succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("subscriptions").doc("sub_1").update({
      status: "cancelled",
      cancelAtPeriodEnd: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Expire subscription succeeds, then locks terminal state
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("subscriptions").doc("sub_1").update({
      status: "expired",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("subscriptions").doc("sub_1").update({
      status: "demo_active",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Cross-user subcollection list fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("subscriptions").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("transactions").get());
});

test("LocalMatchRecord: score match create with tournament roster, ball-by-ball update, and terminal state lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("local_matches").doc("match_1").set({
      userId: ALICE_UID,
      matchTitle: "Metro Titans vs Strikers",
      tournamentName: "WicketX Premier Cup",
      venue: "Oval Ground 2",
      totalOvers: 20,
      teamAName: "Metro Titans",
      teamBName: "Strikers",
      battingTeamIndex: 1,
      inningsNumber: 1,
      teamARuns: 0,
      teamAWickets: 0,
      teamABalls: 0,
      teamBRuns: 0,
      teamBWickets: 0,
      teamBBalls: 0,
      recentBalls: [],
      rosterPlayers: [
        {
          slotId: "s1",
          playerName: "Alice",
          playerUniqueId: "WX-ALICE1",
          linkedById: true,
          teamSide: 1,
          runs: 0,
          balls: 0,
          fours: 0,
          sixes: 0,
          wickets: 0,
        },
        {
          slotId: "s2",
          playerName: "Guest Striker",
          playerUniqueId: "",
          linkedById: false,
          teamSide: 1,
          runs: 0,
          balls: 0,
          fours: 0,
          sixes: 0,
          wickets: 0,
        },
      ],
      statsSynced: false,
      status: "live",
      resultText: "Match in progress",
      createdAt: created,
      updatedAt: created,
    })
  );

  // List matches succeeds for owner
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("local_matches").get()
  );

  // Update score & player roster stats
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("local_matches").doc("match_1").update({
      teamARuns: 6,
      teamABalls: 1,
      recentBalls: ["6"],
      rosterPlayers: [
        {
          slotId: "s1",
          playerName: "Alice",
          playerUniqueId: "WX-ALICE1",
          linkedById: true,
          teamSide: 1,
          runs: 6,
          balls: 1,
          fours: 0,
          sixes: 1,
          wickets: 0,
        },
        {
          slotId: "s2",
          playerName: "Guest Striker",
          playerUniqueId: "",
          linkedById: false,
          teamSide: 1,
          runs: 0,
          balls: 0,
          fours: 0,
          sixes: 0,
          wickets: 0,
        },
      ],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Complete match and mark statsSynced
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("local_matches").doc("match_1").update({
      status: "completed",
      statsSynced: true,
      resultText: "Metro Titans won by 12 runs",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Terminal lock rejects updates once completed
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("local_matches").doc("match_1").update({
      teamARuns: 100,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("PlayerProfileRecord (/players/{playerUniqueId}): create, lookup by ID, monotonic tournament sync, and anti-tamper", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Owner creates player profile
  await assertSucceeds(
    aliceDb.collection("players").doc("WX-ALICE1").set({
      playerUniqueId: "WX-ALICE1",
      ownerUserId: ALICE_UID,
      displayName: "Alice Sharma",
      roleLabel: "All-Rounder",
      matchesPlayed: 0,
      totalRuns: 0,
      totalBalls: 0,
      fours: 0,
      sixes: 0,
      wickets: 0,
      highScore: 0,
      lastTournamentName: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Spoofing ownerUserId fails
  await assertFails(
    bobDb.collection("players").doc("WX-FAKE1").set({
      playerUniqueId: "WX-FAKE1",
      ownerUserId: ALICE_UID,
      displayName: "Spoof",
      roleLabel: "Batter",
      matchesPlayed: 0,
      totalRuns: 0,
      totalBalls: 0,
      fours: 0,
      sixes: 0,
      wickets: 0,
      highScore: 0,
      lastTournamentName: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Signed-in organizer (Bob) can look up player by Unique ID
  await assertSucceeds(bobDb.collection("players").doc("WX-ALICE1").get());

  // Unfiltered collection listing fails for non-admin; owner-scoped query succeeds
  await assertFails(bobDb.collection("players").get());
  await assertSucceeds(aliceDb.collection("players").where("ownerUserId", "==", ALICE_UID).get());

  // Signed-in organizer (Bob) can monotonically add tournament stats to Alice's linked profile
  await assertSucceeds(
    bobDb.collection("players").doc("WX-ALICE1").update({
      matchesPlayed: 1,
      totalRuns: 48,
      totalBalls: 26,
      fours: 5,
      sixes: 3,
      wickets: 2,
      highScore: 48,
      lastTournamentName: "WicketX Premier Cup",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Non-owner cannot decrease stats or tamper with displayName/ownerUserId
  await assertFails(
    bobDb.collection("players").doc("WX-ALICE1").update({
      totalRuns: 10,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("players").doc("WX-ALICE1").update({
      displayName: "Hacked Name",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("players").doc("WX-ALICE1").delete());
});

test("Admin security: verified admin email works; unverified spoof fails", async () => {
  const spoofAdminDb = testEnv
    .authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  const verifiedAdminDb = testEnv
    .authenticatedContext("admin_uid", { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  await assertFails(spoofAdminDb.collection("users").get());
  await assertSucceeds(verifiedAdminDb.collection("users").get());
  await assertSucceeds(verifiedAdminDb.collection("players").get());
});
