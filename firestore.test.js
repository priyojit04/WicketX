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

test("Guest (unauthenticated): can read public tournaments, teams, and players, but cannot write or read private user/report data", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  // Seed public tournament, team, and player via security-rules-disabled helper
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("tournaments").doc("tourney_1").set({
      name: "Premier League",
      formatTag: "T20",
      organizerUid: ALICE_UID,
      organizerName: "Alice",
      venue: "MCG",
      seasonSummary: "Community T20 championship",
      maxTeams: 8,
      registeredTeamIds: [],
      registeredTeamNames: [],
      status: "open",
      moderated: false,
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("teams").doc("team_1").set({
      name: "Metro Titans",
      shortCode: "MT",
      city: "Mumbai",
      captainName: "Alice",
      ownerUserId: ALICE_UID,
      rosterPlayerIds: ["WX-ALICE1"],
      tournamentIds: ["tourney_1"],
      moderated: false,
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("players").doc("WX-ALICE1").set({
      playerUniqueId: "WX-ALICE1",
      ownerUserId: ALICE_UID,
      claimed: true,
      displayName: "Alice",
      roleLabel: "All-Rounder",
      matchesPlayed: 3,
      totalRuns: 120,
      totalBalls: 80,
      fours: 12,
      sixes: 4,
      wickets: 2,
      highScore: 68,
      bowlingBalls: 36,
      runsConceded: 42,
      lastTournamentName: "Premier League",
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("moderation_reports").doc("rep_1").set({
      reporterUid: ALICE_UID,
      targetType: "team",
      targetId: "team_1",
      targetName: "Metro Titans",
      reason: "Duplicate club listing",
      status: "open",
      createdAt: past,
    });
  });

  // Guest reads on public entities succeed
  await assertSucceeds(unauthDb.collection("tournaments").get());
  await assertSucceeds(unauthDb.collection("tournaments").doc("tourney_1").get());
  await assertSucceeds(unauthDb.collection("teams").get());
  await assertSucceeds(unauthDb.collection("players").get());
  await assertSucceeds(unauthDb.collection("players").doc("WX-ALICE1").get());

  // Guest writes on public entities fail
  await assertFails(
    unauthDb.collection("tournaments").doc("tourney_2").set({
      name: "Guest Hack Cup",
      formatTag: "T20",
      organizerUid: "guest",
      organizerName: "Guest",
      venue: "Oval",
      seasonSummary: "Test",
      maxTeams: 8,
      registeredTeamIds: [],
      registeredTeamNames: [],
      status: "open",
      moderated: false,
      createdAt: past,
    })
  );
  await assertFails(
    unauthDb.collection("teams").doc("team_2").set({
      name: "Guest Team",
      shortCode: "GT",
      city: "Delhi",
      captainName: "Guest",
      ownerUserId: "guest",
      rosterPlayerIds: [],
      tournamentIds: [],
      moderated: false,
      createdAt: past,
    })
  );
  await assertFails(
    unauthDb.collection("players").doc("WX-GUEST").set({
      playerUniqueId: "WX-GUEST",
      ownerUserId: "guest",
      displayName: "Guest",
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
    })
  );

  // Guest reads/writes on private user & moderation docs fail
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("subscriptions").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("local_matches").get());
  await assertFails(unauthDb.collection("moderation_reports").get());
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

  // Valid create matching Kotlin UserAccount payload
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

  // Reject changing playerUniqueId to an unowned/non-existent ID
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

test("Tournaments & Teams: authenticated create, ownership enforcement, team registration, and non-owner isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Alice creates a tournament
  await assertSucceeds(
    aliceDb.collection("tournaments").doc("t_cup_1").set({
      name: "WicketX Summer T20",
      formatTag: "T20",
      organizerUid: ALICE_UID,
      organizerName: "Alice",
      venue: "Wankhede",
      seasonSummary: "8 local clubs compete under lights",
      maxTeams: 8,
      registeredTeamIds: [],
      registeredTeamNames: [],
      status: "open",
      moderated: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Bob creates his own team
  await assertSucceeds(
    bobDb.collection("teams").doc("team_bob").set({
      name: "Bob Blasters",
      shortCode: "BB",
      city: "Pune",
      captainName: "Bob",
      ownerUserId: BOB_UID,
      rosterPlayerIds: [],
      tournamentIds: [],
      moderated: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Bob can register his team into Alice's open tournament
  await assertSucceeds(
    bobDb.collection("tournaments").doc("t_cup_1").update({
      registeredTeamIds: ["team_bob"],
      registeredTeamNames: ["Bob Blasters"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob CANNOT edit tournament details or delete Alice's tournament
  await assertFails(
    bobDb.collection("tournaments").doc("t_cup_1").update({
      name: "Hijacked Cup",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("tournaments").doc("t_cup_1").delete());

  // Alice CANNOT edit or delete Bob's team
  await assertFails(
    aliceDb.collection("teams").doc("team_bob").update({
      name: "Stolen Team",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(aliceDb.collection("teams").doc("team_bob").delete());
});

test("PlayerProfileRecord (/players/{playerUniqueId}): create, claim unclaimed profile, monotonic stats sync, and anti-hijack", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Alice creates a claimed personal profile and an unclaimed teammate profile
  await assertSucceeds(
    aliceDb.collection("players").doc("WX-ALICE1").set({
      playerUniqueId: "WX-ALICE1",
      ownerUserId: ALICE_UID,
      claimed: true,
      displayName: "Alice Sharma",
      roleLabel: "All-Rounder",
      matchesPlayed: 0,
      totalRuns: 0,
      totalBalls: 0,
      fours: 0,
      sixes: 0,
      wickets: 0,
      highScore: 0,
      bowlingBalls: 0,
      runsConceded: 0,
      lastTournamentName: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("players").doc("WX-BOBNEW").set({
      playerUniqueId: "WX-BOBNEW",
      ownerUserId: ALICE_UID,
      claimed: false,
      displayName: "Bob Verma",
      roleLabel: "Bowler",
      matchesPlayed: 1,
      totalRuns: 14,
      totalBalls: 10,
      fours: 1,
      sixes: 1,
      wickets: 3,
      highScore: 14,
      bowlingBalls: 24,
      runsConceded: 22,
      lastTournamentName: "WicketX Summer T20",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Bob can claim the unclaimed WX-BOBNEW profile
  await assertSucceeds(
    bobDb.collection("players").doc("WX-BOBNEW").update({
      ownerUserId: BOB_UID,
      claimed: true,
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Alice or anyone else CANNOT hijack an already claimed profile
  await assertFails(
    aliceDb.collection("players").doc("WX-BOBNEW").update({
      ownerUserId: ALICE_UID,
      claimed: true,
      updatedAt: new Date(Date.now() - 1500),
    })
  );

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

  // Owner (Alice) can update bio fields (nationality, battingStyle, bowlingStyle, photoUrl, catches) without changing playerUniqueId
  await assertSucceeds(
    aliceDb.collection("players").doc("WX-ALICE1").update({
      nationality: "India",
      battingStyle: "Right-Hand Bat",
      bowlingStyle: "Right-Arm Medium",
      photoUrl: "https://example.com/alice.jpg",
      catches: 4,
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Non-owner cannot decrease stats or tamper with displayName or bio fields
  await assertFails(
    bobDb.collection("players").doc("WX-ALICE1").update({
      totalRuns: 10,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("players").doc("WX-ALICE1").update({
      nationality: "Mars",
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

test("Moderation Reports & Admin Security: verified admin moderates tournaments/reports; regular user/spoof blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const spoofAdminDb = testEnv
    .authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  const verifiedAdminDb = testEnv
    .authenticatedContext("admin_uid", { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("moderation_reports").doc("rep_alice").set({
      reporterUid: ALICE_UID,
      targetType: "tournament",
      targetId: "t_cup_1",
      targetName: "Spam Cup",
      reason: "Inappropriate title",
      status: "open",
      createdAt: created,
    })
  );

  // Regular user & spoof admin CANNOT read/resolve reports
  await assertFails(aliceDb.collection("moderation_reports").get());
  await assertFails(spoofAdminDb.collection("moderation_reports").get());
  await assertFails(spoofAdminDb.collection("users").get());

  // Verified admin succeeds
  await assertSucceeds(verifiedAdminDb.collection("users").get());
  await assertSucceeds(verifiedAdminDb.collection("moderation_reports").get());
  await assertSucceeds(
    verifiedAdminDb.collection("moderation_reports").doc("rep_alice").update({
      status: "resolved",
      adminNote: "Reviewed and actioned",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Subscriptions, Transactions, History, and LocalMatchRecord remain strictly owner/admin scoped", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const nowMs = Date.now();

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
      statsSynced: false,
      status: "live",
      resultText: "Match in progress",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("subscriptions").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("local_matches").get());
});

test("Global Feed (/matches & /tournaments): zero-data state and multi-user shared match visibility with creator-only mutations", async () => {
  const assert = require("node:assert");
  const priyojitDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const akashDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ramDb = testEnv.authenticatedContext("ram_789").firestore();
  const guestDb = testEnv.unauthenticatedContext().firestore();
  const created = new Date(Date.now() - 10000);

  // 1. Zero-data state: everyone sees 0 matches and 0 tournaments
  for (const db of [priyojitDb, akashDb, ramDb, guestDb]) {
    const emptyMatches = await assertSucceeds(db.collection("matches").get());
    const emptyTournaments = await assertSucceeds(db.collection("tournaments").get());
    assert.strictEqual(emptyMatches.size, 0);
    assert.strictEqual(emptyTournaments.size, 0);
  }

  const baseMatchPayload = (uid, creatorName, title, teamA, teamB) => ({
    userId: uid,
    creatorName,
    matchTitle: title,
    tournamentName: "WicketX Global Cup",
    tournamentId: "",
    venue: "Eden Gardens",
    totalOvers: 20,
    teamAName: teamA,
    teamBName: teamB,
    battingTeamIndex: 1,
    inningsNumber: 1,
    teamARuns: 0,
    teamAWickets: 0,
    teamABalls: 0,
    teamBRuns: 0,
    teamBWickets: 0,
    teamBBalls: 0,
    recentBalls: [],
    rosterPlayers: [],
    statsSynced: false,
    status: "live",
    resultText: "1st innings in progress",
    createdAt: created,
    updatedAt: created,
  });

  // 2. Priyojit creates 1 match, Akash creates 2 matches; Ram creates nothing
  await assertSucceeds(
    priyojitDb.collection("matches").doc("m_priyojit_1").set(
      baseMatchPayload(ALICE_UID, "Priyojit", "Kolkata XI vs Tigers", "Kolkata XI", "Tigers")
    )
  );
  await assertSucceeds(
    akashDb.collection("matches").doc("m_akash_1").set(
      baseMatchPayload(BOB_UID, "Akash", "Mumbai Strikers vs Warriors", "Mumbai Strikers", "Warriors")
    )
  );
  await assertSucceeds(
    akashDb.collection("matches").doc("m_akash_2").set(
      baseMatchPayload(BOB_UID, "Akash", "Delhi Royals vs Knights", "Delhi Royals", "Knights")
    )
  );

  // 3. Priyojit, Akash, Ram (0 created), and Guest all read all 3 matches
  for (const db of [priyojitDb, akashDb, ramDb, guestDb]) {
    const snap = await assertSucceeds(db.collection("matches").get());
    assert.strictEqual(snap.size, 3);
  }

  // 4. Creator can update score; non-creator (Ram) & Guest cannot mutate or delete Priyojit's match
  await assertSucceeds(
    priyojitDb.collection("matches").doc("m_priyojit_1").update({
      teamARuns: 14,
      teamABalls: 6,
      recentBalls: ["4", "6", "4"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    ramDb.collection("matches").doc("m_priyojit_1").update({
      teamARuns: 99,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(ramDb.collection("matches").doc("m_priyojit_1").delete());
  await assertFails(
    guestDb.collection("matches").doc("m_guest_bad").set(
      baseMatchPayload("guest", "Guest", "Invalid", "A", "B")
    )
  );
  // Reject spoofed userId on create
  await assertFails(
    ramDb.collection("matches").doc("m_spoof").set(
      baseMatchPayload(ALICE_UID, "Spoof", "Fake Match", "A", "B")
    )
  );
});

test("Match Status Transitions: supports upcoming -> live -> completed and live -> abandoned, blocks invalid statuses", async () => {
  const assert = require("node:assert");
  const priyojitDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const guestDb = testEnv.unauthenticatedContext().firestore();
  const created = new Date(Date.now() - 10000);

  const makePayload = (status, resultText) => ({
    userId: ALICE_UID,
    creatorName: "Priyojit",
    matchTitle: "Bengal XI vs Titans",
    tournamentName: "WicketX Cup",
    tournamentId: "",
    venue: "Eden Gardens",
    totalOvers: 20,
    teamAName: "Bengal XI",
    teamBName: "Titans",
    battingTeamIndex: 1,
    inningsNumber: 1,
    teamARuns: 0,
    teamAWickets: 0,
    teamABalls: 0,
    teamBRuns: 0,
    teamBWickets: 0,
    teamBBalls: 0,
    recentBalls: [],
    rosterPlayers: [],
    statsSynced: false,
    status,
    resultText,
    createdAt: created,
    updatedAt: created,
  });

  // Invalid status must be rejected
  await assertFails(
    priyojitDb.collection("matches").doc("m_invalid").set(makePayload("paused_hacked", "Bad status"))
  );

  // Upcoming -> Live -> Completed transition
  await assertSucceeds(
    priyojitDb.collection("matches").doc("m_flow_1").set(makePayload("upcoming", "Scheduled"))
  );
  await assertSucceeds(
    priyojitDb.collection("matches").doc("m_flow_1").update({
      status: "live",
      resultText: "1st innings in progress",
      updatedAt: new Date(Date.now() - 3000),
    })
  );
  await assertSucceeds(
    priyojitDb.collection("matches").doc("m_flow_1").update({
      status: "completed",
      teamARuns: 150,
      resultText: "Bengal XI won",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Live -> Abandoned transition
  await assertSucceeds(
    priyojitDb.collection("matches").doc("m_flow_2").set(makePayload("live", "1st innings in progress"))
  );
  await assertSucceeds(
    priyojitDb.collection("matches").doc("m_flow_2").update({
      status: "abandoned",
      resultText: "Match abandoned due to rain",
      updatedAt: new Date(Date.now() - 1500),
    })
  );

  // Completed & abandoned matches cannot be reverted back to live by non-admin creator
  await assertFails(
    priyojitDb.collection("matches").doc("m_flow_1").update({
      status: "live",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    priyojitDb.collection("matches").doc("m_flow_2").update({
      status: "live",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Query where("status", "==", "live") returns 0 matches now that m_flow_1 is completed & m_flow_2 is abandoned
  const liveSnap = await assertSucceeds(
    guestDb.collection("matches").where("status", "==", "live").get()
  );
  assert.strictEqual(liveSnap.size, 0);
});

test("Clubs (/clubs) & Following (followedClubIds): registration, ownership, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const guestDb = testEnv.unauthenticatedContext().firestore();
  const created = new Date(Date.now() - 10000);

  // Guest cannot register a club
  await assertFails(
    guestDb.collection("clubs").doc("club_guest").set({
      name: "Guest Club",
      shortCode: "GC",
      city: "Delhi",
      homeGround: "Central Oval",
      category: "Community Club",
      description: "Test",
      ownerUserId: "guest",
      ownerName: "Guest",
      memberUserIds: ["guest"],
      status: "active",
      moderated: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Alice registers a club
  await assertSucceeds(
    aliceDb.collection("clubs").doc("club_alice").set({
      name: "Bengal Cricket Club",
      shortCode: "BCC",
      city: "Kolkata",
      homeGround: "Maidan Ground",
      category: "Community Club",
      description: "Weekend league club",
      ownerUserId: ALICE_UID,
      ownerName: "Alice",
      memberUserIds: [ALICE_UID],
      status: "active",
      moderated: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Guest and Bob can read public clubs
  await assertSucceeds(guestDb.collection("clubs").get());
  await assertSucceeds(bobDb.collection("clubs").doc("club_alice").get());

  // Bob cannot modify or delete Alice's club
  await assertFails(
    bobDb.collection("clubs").doc("club_alice").update({
      name: "Hijacked Club",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("clubs").doc("club_alice").delete());

  // Alice can update her own club
  await assertSucceeds(
    aliceDb.collection("clubs").doc("club_alice").update({
      city: "Howrah",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob can follow Alice's club in his own UserAccount.followedClubIds
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      email: "bob@example.com",
      fullName: "Bob",
      role: "user",
      activePlanId: "free",
      favoriteTeams: ["India"],
      favoritePlayers: [],
      followedClubIds: [],
      reminderMatchIds: [],
      customAlertWickets: false,
      customAlertMilestones: false,
      customAlertPowerplay: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).update({
      followedClubIds: ["club_alice"],
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Support Tickets (/support_tickets): owner-scoped creation & query, admin resolution, and guest/cross-user block", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const guestDb = testEnv.unauthenticatedContext().firestore();
  const verifiedAdminDb = testEnv
    .authenticatedContext("admin_uid", { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const created = new Date(Date.now() - 10000);

  // Guest cannot read or write support tickets
  await assertFails(guestDb.collection("support_tickets").get());
  await assertFails(
    guestDb.collection("support_tickets").doc("t_guest").set({
      userId: "guest",
      userName: "Guest",
      category: "General Help",
      subject: "Need help",
      message: "Cannot open profile",
      status: "open",
      adminReply: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Alice submits a support ticket
  await assertSucceeds(
    aliceDb.collection("support_tickets").doc("t_alice_1").set({
      userId: ALICE_UID,
      userName: "Alice",
      category: "Scoring & Matches",
      subject: "Question about match export",
      message: "How do I share my tournament scorecard?",
      status: "open",
      adminReply: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Alice can query her own tickets; unfiltered query fails
  await assertSucceeds(
    aliceDb.collection("support_tickets").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("support_tickets").get());

  // Bob cannot read or delete Alice's ticket
  await assertFails(bobDb.collection("support_tickets").doc("t_alice_1").get());
  await assertFails(
    bobDb.collection("support_tickets").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(bobDb.collection("support_tickets").doc("t_alice_1").delete());

  // Admin can resolve Alice's ticket
  await assertSucceeds(
    verifiedAdminDb.collection("support_tickets").doc("t_alice_1").update({
      status: "resolved",
      adminReply: "You can open Match Centre and tap Share Scorecard.",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});


