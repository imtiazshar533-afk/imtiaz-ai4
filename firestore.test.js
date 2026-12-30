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

function validGamePayload(userId, now = new Date(Date.now() - 1000)) {
  return {
    userId,
    worldTitle: "Imtiaz World",
    location: "KARACHI_CLIFTON",
    weather: "RAIN",
    carCount: 4,
    truckCount: 2,
    policeCount: 1,
    busCount: 1,
    bikeCount: 2,
    treeDensity: 3,
    buildingDensity: 3,
    speedMultiplier: 1.0,
    nightMode: false,
    headlightsEnabled: true,
    playerLane: 0.0,
    distanceMeters: 120.5,
    saveCount: 1,
    lastPrompt: "Karachi Clifton rain truck",
    createdAt: now,
    updatedAt: now,
  };
}

function validMeetingMessage(userId, speakerId = "jarvis", now = new Date(Date.now() - 1000)) {
  return {
    userId,
    speakerId,
    speakerName: "Jarvis",
    role: "Personal Assistant",
    message: "Assalam o alaikum Imtiaz sahib, aap ka kaam note kar liya hai.",
    meetingTitle: "Monthly Team Meeting",
    createdAt: now,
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Geems: unauthenticated access is denied", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("Geems").where("userId", "==", ALICE_UID).get());
  await assertFails(unauthDb.collection("Geems").doc(`world_${ALICE_UID}`).set(validGamePayload(ALICE_UID)));
});

test("Geems: owner can create, read, filtered list, update, and CANNOT delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const docRef = aliceDb.collection("Geems").doc(`world_${ALICE_UID}`);

  await assertSucceeds(docRef.set(validGamePayload(ALICE_UID, created)));
  await assertSucceeds(docRef.get());
  await assertSucceeds(aliceDb.collection("Geems").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("Geems").get()); // unfiltered list denied
  await assertSucceeds(
    docRef.update({
      weather: "CLEAR",
      truckCount: 4,
      saveCount: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Reject deletion permanently
  await assertFails(docRef.delete());
});

test("Geems: cross-user read and write are denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("Geems").doc(`world_${BOB_UID}`)
      .set(validGamePayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("Geems").doc(`world_${BOB_UID}`).get());
  await assertFails(aliceDb.collection("Geems").doc(`world_${BOB_UID}`).update({
    truckCount: 5,
    updatedAt: new Date(Date.now() - 1000),
  }));
});

test("Team Meeting chats: owner can save and read, cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const chatRef = aliceDb.collection("users").doc(ALICE_UID).collection("team_meeting_chats").doc("msg_1");

  await assertSucceeds(chatRef.set(validMeetingMessage(ALICE_UID, "jarvis")));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("team_meeting_chats").get());
  await assertFails(chatRef.update({ message: "tampered" }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("team_meeting_chats").get());
});
