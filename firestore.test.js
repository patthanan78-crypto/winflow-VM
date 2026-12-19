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

test("Unauthenticated users cannot read or write mc_servers or roblig_games", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("mc_servers").where("publicServer", "==", true).get());
  await assertFails(unauthDb.collection("roblig_games").where("published", "==", true).get());
  await assertFails(
    unauthDb.collection("mc_servers").doc("srv_1").set({
      joinCode: "ABC123",
      ownerId: ALICE_UID,
      ownerName: "Alice",
      name: "Unauth Server",
      mode: "CREATIVE",
      seed: 42,
      maxPlayers: 10,
      publicServer: true,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("BlockCraft server create, list query alignment, blocks, players, and chat succeed; invalid writes fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("mc_servers").doc("srv_1").set({
      joinCode: "BC9X2A",
      ownerId: ALICE_UID,
      ownerName: "Alice",
      name: "Alice Free SMP",
      mode: "CREATIVE",
      seed: 1337,
      maxPlayers: 12,
      publicServer: true,
      motd: "Welcome builders!",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject future timestamp & shadow field
  await assertFails(
    aliceDb.collection("mc_servers").doc("srv_bad").set({
      joinCode: "BAD123",
      ownerId: ALICE_UID,
      ownerName: "Alice",
      name: "Bad",
      mode: "CREATIVE",
      seed: 1,
      maxPlayers: 10,
      publicServer: true,
      isAdmin: true,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Bob can list public servers with aligned filter, NOT unfiltered
  await assertSucceeds(bobDb.collection("mc_servers").where("publicServer", "==", true).get());
  await assertFails(bobDb.collection("mc_servers").get());

  // Bob cannot delete Alice's server
  await assertFails(bobDb.collection("mc_servers").doc("srv_1").delete());

  // Bob can place a block and update his own player presence & chat
  await assertSucceeds(
    bobDb.collection("mc_servers").doc("srv_1").collection("blocks").doc("5_4_6").set({
      x: 5,
      y: 4,
      z: 6,
      blockId: "DIAMOND",
      publicServer: true,
      updatedBy: BOB_UID,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("mc_servers").doc("srv_1").collection("blocks").where("publicServer", "==", true).get()
  );
  await assertSucceeds(
    bobDb.collection("mc_servers").doc("srv_1").collection("players").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      x: 4.5,
      y: 5.0,
      z: 4.5,
      yaw: 0.4,
      colorHex: 0xff22d3ee,
      publicServer: true,
      updatedAt: now,
    })
  );
  // Alice cannot spoof Bob's player doc
  await assertFails(
    aliceDb.collection("mc_servers").doc("srv_1").collection("players").doc(BOB_UID).update({
      x: 9.0,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("mc_servers").doc("srv_1").collection("messages").doc("msg_1").set({
      senderId: BOB_UID,
      senderName: "Bob",
      text: "Hello world!",
      publicServer: true,
      createdAt: now,
    })
  );
});

test("Roblig Studio game publishing, discovery, playCount increment, and online player presence work securely", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("roblig_games").doc("game_1").set({
      creatorId: ALICE_UID,
      creatorName: "Alice",
      title: "Sky Tower Obby",
      description: "Jump to the top!",
      skyTheme: "CYBER",
      published: true,
      parts: [
        { type: "PLATFORM", x: 0.0, y: 0.0, z: 0.0, w: 4.0, h: 0.6, d: 4.0, colorHex: 0xff38bdf8 },
      ],
      playCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob discovers published games with aligned query
  await assertSucceeds(bobDb.collection("roblig_games").where("published", "==", true).get());
  await assertFails(bobDb.collection("roblig_games").get());

  // Bob can increment playCount by 1 only
  await assertSucceeds(
    bobDb.collection("roblig_games").doc("game_1").update({
      playCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Bob cannot edit Alice's game title
  await assertFails(
    bobDb.collection("roblig_games").doc("game_1").update({
      title: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob syncs his avatar inside the experience
  await assertSucceeds(
    bobDb.collection("roblig_games").doc("game_1").collection("players").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      x: 1.0,
      y: 2.0,
      z: 3.0,
      yaw: 0.0,
      colorHex: 0xfffbbf24,
      score: 100,
      active: true,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("roblig_games").doc("game_1").collection("players").where("active", "==", true).get()
  );
});
