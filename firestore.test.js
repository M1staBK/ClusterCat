const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_cat_123";
const BOB_UID = "bob_cat_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid) {
  const ts = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "Cat Keeper",
    whiskers: 120,
    catnipBills: 3,
    nestCapacity: 12,
    totalHatched: 0,
    totalSacrificed: 0,
    dailyStreak: 0,
    lastDailyClaimDay: 0,
    charmMutationLevel: 0,
    charmSpeedLevel: 0,
    charmCapacityLevel: 0,
    charmWhiskersLevel: 0,
    discoveredPartIds: ["head_classic", "body_loaf", "wing_fluffy_tail"],
    claimedCheevoIds: [],
    createdAt: ts,
    updatedAt: ts,
  };
}

function validCatPayload(uid) {
  const ts = new Date(Date.now() - 2000);
  return {
    userId: uid,
    name: "Sir Biscuit",
    headId: "head_classic",
    bodyId: "body_loaf",
    wingId: "wing_fluffy_tail",
    rarity: "COMMON",
    generation: 1,
    pinned: false,
    posX: 0.34,
    posY: 0.48,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validEggPayload(uid) {
  const ts = new Date(Date.now() - 2000);
  return {
    userId: uid,
    slotIndex: 0,
    rarity: "RARE",
    headId: "head_wizard",
    bodyId: "body_wizard_robe",
    wingId: "wing_bat",
    durationSeconds: 10,
    readyAtEpochMs: Date.now() + 10000,
    soupBoosted: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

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

test("Unauthenticated users cannot read or write any Clustercat collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("cats").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("eggs").get());
});

test("Authenticated owner can create and partially update PlayerProfile, Cat, and Egg", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cats").doc("cat_1").set(validCatPayload(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("eggs").doc("egg_1").set(validEggPayload(ALICE_UID))
  );

  // List subcollections (matches Kotlin repository observeCats & observeEggs)
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("cats").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("eggs").get());

  // Partial updates preserving immutable createdAt & userId
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      whiskers: 180,
      catnipBills: 5,
      totalHatched: 1,
      discoveredPartIds: ["head_classic", "body_loaf", "wing_fluffy_tail", "head_wizard"],
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cats").doc("cat_1").update({
      pinned: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("eggs").doc("egg_1").update({
      readyAtEpochMs: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Rejects @DocumentId id field injection, immutable createdAt changes, and invalid enums", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));

  // Reject extra @DocumentId 'id' field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cats").doc("cat_bad").set({
      id: "cat_bad",
      ...validCatPayload(ALICE_UID),
    })
  );

  // Reject invalid rarity enum
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cats").doc("cat_bad2").set({
      ...validCatPayload(ALICE_UID),
      rarity: "MYTHIC_INVALID",
    })
  );

  // Reject tampering createdAt on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("eggs").doc("egg_future").set({
      ...validEggPayload(ALICE_UID),
      createdAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user access is strictly denied across profile, cats, and eggs", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cats").doc("cat_1").set(validCatPayload(ALICE_UID))
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cats").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cats").doc("cat_1").delete());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ whiskers: 99999 }));
});
