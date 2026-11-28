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

test("Unauthenticated users are denied across profiles, savedNotices, and savedApplications", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("savedNotices").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("savedApplications")
      .get()
  );
});

test("UserProfile: owner can create and partially update profile; listing /users and cross-user reads fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .set({
        userId: ALICE_UID,
        fullName: "Ayesha Khan",
        email: "ayesha@example.com",
        mobileNumber: "03001234567",
        preferredLanguage: "en",
        notifyResults: true,
        notifyAdmissions: true,
        notifyDateSheets: true,
        notifyRollSlips: true,
        notifyPressReleases: true,
        notifyTenders: false,
        createdAt: now,
        updatedAt: now,
      })
  );

  // Partial update preserving createdAt and userId
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({
        fullName: "Ayesha Tariq",
        notifyTenders: true,
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Reject ghost field
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({
        isAdmin: true,
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Reject listing /users or reading Alice's profile as Bob
  await assertFails(aliceDb.collection("users").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
});

test("SavedNotice & SavedApplicationRef: owner CRUD works; cross-user and extra 'id' field rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("savedNotices")
      .doc("notice_2026_01")
      .set({
        userId: ALICE_UID,
        noticeId: "notice_2026_01",
        title: "HSSC Annual Date Sheet",
        category: "Date Sheets",
        publishedDate: "2026-04-12",
        pdfUrl: "https://www.bisesargodha.edu.pk/",
        createdAt: now,
        updatedAt: now,
      })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedNotices").get()
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("savedApplications")
      .doc("app_90123")
      .set({
        userId: ALICE_UID,
        applicationNumber: "APP-90123",
        serviceType: "Document Verification (IBCC)",
        candidateName: "Bilal Ahmed",
        createdAt: now,
        updatedAt: now,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("savedApplications")
      .get()
  );

  // Reject @DocumentId 'id' field in payload
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("savedNotices")
      .doc("notice_bad")
      .set({
        id: "notice_bad",
        userId: ALICE_UID,
        noticeId: "notice_bad",
        title: "Bad payload",
        category: "Results",
        publishedDate: "2026-04-12",
        createdAt: now,
        updatedAt: now,
      })
  );

  // Reject cross-user list/write
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("savedNotices").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("savedApplications")
      .doc("app_hack")
      .set({
        userId: BOB_UID,
        applicationNumber: "HACK-1",
        serviceType: "Verification",
        createdAt: now,
        updatedAt: now,
      })
  );
});
