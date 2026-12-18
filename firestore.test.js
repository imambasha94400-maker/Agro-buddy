const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "farmer_alice_123";
const BOB_UID = "farmer_bob_456";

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

test("Unauthenticated user: denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/cropPlans`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/khataEntries`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/journalEntries`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/livestock`).get());
  await assertFails(
    unauthDb
      .collection("communityPosts")
      .where("visibility", "==", "DISTRICT")
      .where("status", "==", "ACTIVE")
      .get()
  );
  await assertFails(
    unauthDb.collection(`users/${ALICE_UID}/khataEntries`).doc("k1").set({
      userId: ALICE_UID,
      entryType: "EXPENSE",
      category: "Seeds",
      cropName: "Paddy",
      amountInr: 1200,
      entryDateEpochMs: Date.now() - 5000,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("CropPlans: owner create, partial stage toggle, cross-user & ghost-field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/cropPlans`).doc("plan_1").set({
      userId: ALICE_UID,
      cropId: "paddy",
      cropName: "Paddy",
      plotName: "North Plot",
      acres: 2.5,
      sowingDateEpochMs: Date.now() - 86400000,
      completedStages: [],
      createdAt: created,
      updatedAt: created,
    })
  );

  // List own subcollection
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/cropPlans`).get());

  // Toggle stage completion (action 1)
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/cropPlans`).doc("plan_1").update({
      completedStages: ["0", "1"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field & id field
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/cropPlans`).doc("plan_2").set({
      id: "plan_2",
      userId: ALICE_UID,
      cropId: "paddy",
      cropName: "Paddy",
      plotName: "South Plot",
      acres: 1.0,
      sowingDateEpochMs: Date.now() - 86400000,
      completedStages: [],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/cropPlans`).doc("plan_3").set({
      userId: ALICE_UID,
      cropId: "paddy",
      cropName: "Paddy",
      plotName: "East Plot",
      acres: 1.0,
      sowingDateEpochMs: Date.now() - 86400000,
      completedStages: [],
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user isolation
  await assertFails(bobDb.collection(`users/${ALICE_UID}/cropPlans`).doc("plan_1").get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/cropPlans`).get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/cropPlans`).doc("plan_1").delete());
});

test("KhataEntries: valid expense/income create, update, invalid amount/enum rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/khataEntries`).doc("entry_1").set({
      userId: ALICE_UID,
      entryType: "EXPENSE",
      category: "Fertilizer",
      cropName: "Chilli",
      amountInr: 4500.5,
      entryDateEpochMs: Date.now() - 10000,
      note: "3 bags DAP",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/khataEntries`).get());

  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/khataEntries`).doc("entry_bad").set({
      userId: ALICE_UID,
      entryType: "GIFT",
      category: "Other",
      cropName: "Chilli",
      amountInr: -50,
      entryDateEpochMs: Date.now() - 10000,
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("JournalEntries: diagnosis save & recovery status transition", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/journalEntries`).doc("j_1").set({
      userId: ALICE_UID,
      entryKind: "DIAGNOSIS",
      plotName: "Main Chilli Field",
      cropName: "Chilli",
      title: "Leaf Curl Virus",
      severity: "Moderate",
      summary: "Upward leaf curling observed on young shoots.",
      treatmentPlan: "Neem oil 3ml/L spray",
      recoveryStatus: "MONITORING",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/journalEntries`).doc("j_1").update({
      recoveryStatus: "RECOVERED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt check
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/journalEntries`).doc("j_1").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Livestock: create, vaccination update, cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/livestock`).doc("herd_1").set({
      userId: ALICE_UID,
      animalType: "BUFFALO",
      tagName: "Murrah Dairy Pair",
      count: 2,
      avgWeightKg: 480,
      dailyMilkLiters: 18.5,
      lastVaccineName: "FMD Booster",
      nextVaccineDueEpochMs: Date.now() + 86400000 * 30,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/livestock`).doc("herd_1").update({
      lastVaccineName: "HS + BQ",
      nextVaccineDueEpochMs: Date.now() + 86400000 * 90,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(bobDb.collection(`users/${ALICE_UID}/livestock`).doc("herd_1").get());
});

test("CommunityPosts: district query alignment, owner close lock, non-owner write denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("communityPosts").doc("post_1").set({
      userId: ALICE_UID,
      authorName: "Ramesh K",
      postType: "EQUIPMENT_RENTAL",
      district: "Guntur",
      state: "Andhra Pradesh",
      title: "Rotavator Tractor Available",
      details: "50 HP tractor with rotavator available for rent near Tenali.",
      priceOrRate: "₹900 / hour",
      locationNote: "Tenali Mandal",
      visibility: "DISTRICT",
      status: "ACTIVE",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Filtered query matching Kotlin repository succeeds for any signed-in farmer
  await assertSucceeds(
    bobDb
      .collection("communityPosts")
      .where("visibility", "==", "DISTRICT")
      .where("status", "==", "ACTIVE")
      .where("district", "==", "Guntur")
      .get()
  );

  await assertSucceeds(
    bobDb
      .collection("communityPosts")
      .where("visibility", "==", "DISTRICT")
      .where("status", "==", "ACTIVE")
      .get()
  );

  // Unfiltered query MUST fail
  await assertFails(bobDb.collection("communityPosts").get());

  // Non-owner cannot edit or delete Alice's post
  await assertFails(
    bobDb.collection("communityPosts").doc("post_1").update({
      title: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("communityPosts").doc("post_1").delete());

  // Owner closes post (terminal state)
  await assertSucceeds(
    aliceDb.collection("communityPosts").doc("post_1").update({
      status: "CLOSED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal state lock: closed post cannot be updated again
  await assertFails(
    aliceDb.collection("communityPosts").doc("post_1").update({
      title: "Reopen attempt",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
