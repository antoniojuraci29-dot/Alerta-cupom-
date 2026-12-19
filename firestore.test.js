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

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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

// --- UNAUTHENTICATED DENIAL ---

test("Unauthenticated user: cannot read or write profiles, alerts, savedCoupons, or notifications", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("alerts").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("savedCoupons").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("notifications").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("alerts").doc("alert_1").set({
      userId: ALICE_UID,
      title: "Mercado Livre",
      store: "Mercado Livre",
      category: "Eletrônicos",
      minDiscountValue: 30,
      discountType: "FIXED_BRL",
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );
});

// --- USER PROFILE TESTS ---

test("UserProfile: owner create, partial updates, and immutability/shadow-field checks", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Antonio Silva",
      email: "antonio@example.com",
      pushEnabled: true,
      urgentOnly: false,
      totalCopiedCount: 0,
      estimatedSavingsBrl: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Owner can read own profile; Bob cannot read or modify it (PII isolation)
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").get());

  // Action 1: Update preferences
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      pushEnabled: false,
      urgentOnly: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action 2: Increment stats
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalCopiedCount: 1,
      estimatedSavingsBrl: 50,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost/shadow field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      pushEnabled: true,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

// --- ALERT RULES SUBCOLLECTION TESTS ---

test("CouponAlertRule: owner CRUD, toggle update, list query, and cross-user/validation denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Kotlin create payload without @DocumentId `id`
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("alerts").doc("alert_meli").set({
      userId: ALICE_UID,
      title: "Mercado Livre",
      store: "Mercado Livre",
      category: "Eletrônicos",
      minDiscountValue: 30,
      discountType: "FIXED_BRL",
      active: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Mirror Kotlin list query on subcollection
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("alerts").get()
  );

  // Action: Toggle active switch
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("alerts").doc("alert_meli").update({
      active: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action: Edit rule fields
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("alerts").doc("alert_meli").update({
      title: "Mercado Livre Tech",
      keyword: "RTX 4060",
      minDiscountValue: 50,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject unexpected @DocumentId `id` key on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("alerts").doc("alert_bad_id").set({
      id: "alert_bad_id",
      userId: ALICE_UID,
      title: "Shopee",
      store: "Shopee",
      category: "Geral",
      minDiscountValue: 10,
      discountType: "PERCENT",
      active: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject invalid discountType enum
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("alerts").doc("alert_bad_enum").set({
      userId: ALICE_UID,
      title: "Shopee",
      store: "Shopee",
      category: "Geral",
      minDiscountValue: 10,
      discountType: "INVALID_TYPE",
      active: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Cross-user denial
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("alerts").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("alerts").doc("alert_meli").update({
      active: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Owner delete succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("alerts").doc("alert_meli").delete()
  );
});

// --- SAVED COUPONS SUBCOLLECTION TESTS ---

test("SavedCoupon: owner bookmark create/list/delete and denial of updates or cross-user access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedCoupons").doc("cpn_meli50").set({
      userId: ALICE_UID,
      couponId: "cpn_meli50",
      store: "Mercado Livre",
      code: "MELI50",
      discountLabel: "R$ 50 OFF",
      title: "R$ 50 OFF (acima de R$ 250)",
      subtitle: "Eletrônicos & Geral",
      category: "Eletrônicos",
      storeUrl: "https://www.mercadolivre.com.br",
      expiresLabel: "Expira hoje",
      successRate: 98,
      createdAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedCoupons").get()
  );

  // Updates forbidden on savedCoupons (immutable bookmarks; create/delete only)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedCoupons").doc("cpn_meli50").update({
      successRate: 100,
    })
  );

  // Cross-user read/delete denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("savedCoupons").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("savedCoupons").doc("cpn_meli50").delete()
  );

  // Owner delete succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedCoupons").doc("cpn_meli50").delete()
  );
});

// --- NOTIFICATIONS SUBCOLLECTION TESTS ---

test("AlertNotification: owner create, mark-as-read update, list, delete, and immutability checks", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1").set({
      userId: ALICE_UID,
      couponId: "cpn_meli50",
      alertRuleTitle: "Mercado Livre",
      store: "Mercado Livre",
      code: "MELI50",
      headline: "R$ 50 OFF acima de R$ 250 em Eletrônicos",
      read: false,
      urgent: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").get()
  );

  // Mark as read
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1").update({
      read: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject mutating headline or urgent flag
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1").update({
      headline: "Tampered",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user access denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notifications").get());

  // Delete succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1").delete()
  );
});
