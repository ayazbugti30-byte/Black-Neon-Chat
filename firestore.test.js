const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";
const OWNER_UID = "owner_uid_789";
const OWNER_EMAIL = "ayazbugti100@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastTime(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

function makePrivateUser(uid, email, username, name, isOwner = false) {
  const ts = pastTime(10000);
  return {
    uid,
    name,
    username,
    email,
    dob: "2000-01-01",
    bio: "Hello Neon Chat",
    photoURL: "",
    bannerURL: "",
    isVerified: isOwner,
    isBanned: false,
    banReason: "",
    profileViews: 0,
    isOnline: true,
    lastSeen: ts,
    createdAt: ts,
    updatedAt: ts,
  };
}

function makePublicProfile(uid, username, name, isOwner = false) {
  const ts = pastTime(10000);
  return {
    uid,
    name,
    username,
    bio: "Hello Neon Chat",
    photoURL: "",
    bannerURL: "",
    isVerified: isOwner,
    isBanned: false,
    isOwnerAccount: isOwner,
    profileViews: 0,
    isOnline: true,
    discoverable: true,
    lastSeen: ts,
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

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("public_profiles").where("discoverable", "==", true).get());
  await assertFails(db.collection("chats").where("participantUids", "array-contains", ALICE_UID).get());
  await assertFails(db.collection("updates").where("visibility", "==", "public").get());
  await assertFails(db.collection("moderation_alerts").get());
  await assertFails(
    db.collection("users").doc(ALICE_UID).set(makePrivateUser(ALICE_UID, "alice@example.com", "alice_1", "Alice"))
  );
});

test("User onboarding: valid profile creation succeeds, self-verification & duplicate username fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  const ts = pastTime();
  await assertSucceeds(
    aliceDb.collection("usernames").doc("alice_1").set({
      uid: ALICE_UID,
      username: "alice_1",
      createdAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(
      makePrivateUser(ALICE_UID, "alice@example.com", "alice_1", "Alice")
    )
  );
  await assertSucceeds(
    aliceDb.collection("public_profiles").doc(ALICE_UID).set(
      makePublicProfile(ALICE_UID, "alice_1", "Alice")
    )
  );

  // Regular user cannot self-verify
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set(
      makePrivateUser(BOB_UID, "bob@example.com", "bob_1", "Bob", true)
    )
  );
  // Bob cannot claim Alice's username
  await assertFails(
    bobDb.collection("usernames").doc("alice_1").set({
      uid: BOB_UID,
      username: "alice_1",
      createdAt: ts,
    })
  );
});

test("PII isolation & public directory query alignment", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(makePrivateUser(ALICE_UID, "alice@example.com", "alice_1", "Alice"));
    await db.collection("users").doc(BOB_UID).set(makePrivateUser(BOB_UID, "bob@example.com", "bob_1", "Bob"));
    await db.collection("public_profiles").doc(ALICE_UID).set(makePublicProfile(ALICE_UID, "alice_1", "Alice"));
    await db.collection("public_profiles").doc(BOB_UID).set(makePublicProfile(BOB_UID, "bob_1", "Bob"));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  // Alice can read her own PII record, cannot read Bob's PII record
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").get());

  // Aligned query on public_profiles succeeds; unfiltered fails
  await assertSucceeds(aliceDb.collection("public_profiles").where("discoverable", "==", true).get());
  await assertFails(aliceDb.collection("public_profiles").get());

  // Alice can increment Bob's profileViews by +1, cannot mutate Bob's name
  await assertSucceeds(
    aliceDb.collection("public_profiles").doc(BOB_UID).update({
      profileViews: 1,
      updatedAt: pastTime(1000),
    })
  );
  await assertFails(
    aliceDb.collection("public_profiles").doc(BOB_UID).update({
      name: "Hacked Bob",
      updatedAt: pastTime(1000),
    })
  );
});

test("Email spoofing with unverified email cannot access admin privileges", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).set(
      makePrivateUser(ALICE_UID, "alice@example.com", "alice_1", "Alice")
    );
  });

  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: OWNER_EMAIL,
    email_verified: false,
  }).firestore();

  await assertFails(spoofDb.collection("users").get());
  await assertFails(spoofDb.collection("moderation_alerts").get());
  await assertFails(
    spoofDb.collection("users").doc(ALICE_UID).update({
      isBanned: true,
      banReason: "Spoofed",
      updatedAt: pastTime(1000),
    })
  );
});

test("Owner ayazbugti100@gmail.com can moderate users and is protected from bans", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(OWNER_UID).set(
      makePrivateUser(OWNER_UID, OWNER_EMAIL, "ayazbugti100", "Ayaz Bugti", true)
    );
    await db.collection("public_profiles").doc(OWNER_UID).set(
      makePublicProfile(OWNER_UID, "ayazbugti100", "Ayaz Bugti", true)
    );
    await db.collection("users").doc(ALICE_UID).set(
      makePrivateUser(ALICE_UID, "alice@example.com", "alice_1", "Alice", false)
    );
    await db.collection("public_profiles").doc(ALICE_UID).set(
      makePublicProfile(ALICE_UID, "alice_1", "Alice", false)
    );
  });

  const ownerDb = testEnv.authenticatedContext(OWNER_UID, {
    email: OWNER_EMAIL,
    email_verified: true,
  }).firestore();

  // Owner can list all users and moderation_alerts
  await assertSucceeds(ownerDb.collection("users").get());
  await assertSucceeds(ownerDb.collection("moderation_alerts").get());

  // Owner can ban Alice and verify Alice
  await assertSucceeds(
    ownerDb.collection("users").doc(ALICE_UID).update({
      isBanned: true,
      banReason: "Spam",
      updatedAt: pastTime(1000),
    })
  );
  await assertSucceeds(
    ownerDb.collection("public_profiles").doc(ALICE_UID).update({
      isBanned: true,
      updatedAt: pastTime(1000),
    })
  );

  // Owner account cannot be banned or unverified even by owner token
  await assertFails(
    ownerDb.collection("users").doc(OWNER_UID).update({
      isBanned: true,
      banReason: "Test",
      updatedAt: pastTime(1000),
    })
  );
  await assertFails(
    ownerDb.collection("users").doc(OWNER_UID).update({
      isVerified: false,
      updatedAt: pastTime(1000),
    })
  );
});

test("Real-time chats & messages: atomic batch works for participants, fails for banned or non-participants", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(makePrivateUser(ALICE_UID, "alice@example.com", "alice_1", "Alice"));
    await db.collection("users").doc(BOB_UID).set(makePrivateUser(BOB_UID, "bob@example.com", "bob_1", "Bob"));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const chatId = `${ALICE_UID}_${BOB_UID}`;
  const ts = pastTime(1000);

  const batch = aliceDb.batch();
  batch.set(aliceDb.collection("chats").doc(chatId), {
    participantUids: [ALICE_UID, BOB_UID],
    participantNames: { [ALICE_UID]: "Alice", [BOB_UID]: "Bob" },
    participantUsernames: { [ALICE_UID]: "alice_1", [BOB_UID]: "bob_1" },
    participantPhotos: { [ALICE_UID]: "", [BOB_UID]: "" },
    participantVerified: { [ALICE_UID]: false, [BOB_UID]: false },
    lastMessage: "Hi Bob!",
    lastMessageSenderId: ALICE_UID,
    lastMessageType: "text",
    lastMessageRead: false,
    createdAt: ts,
    updatedAt: ts,
  });
  batch.set(aliceDb.collection("chats").doc(chatId).collection("messages").doc("msg_1"), {
    senderId: ALICE_UID,
    participantUids: [ALICE_UID, BOB_UID],
    text: "Hi Bob!",
    type: "text",
    readBy: [ALICE_UID],
    createdAt: ts,
  });
  await assertSucceeds(batch.commit());

  // Aligned participant query succeeds
  await assertSucceeds(
    aliceDb.collection("chats").where("participantUids", "array-contains", ALICE_UID).get()
  );
  await assertSucceeds(
    aliceDb.collection("chats").doc(chatId).collection("messages").where("participantUids", "array-contains", ALICE_UID).get()
  );

  // Outsider cannot read chat or messages
  const outsiderDb = testEnv.authenticatedContext("charlie_999", {
    email: "charlie@example.com",
    email_verified: true,
  }).firestore();
  await assertFails(outsiderDb.collection("chats").doc(chatId).get());
  await assertFails(outsiderDb.collection("chats").doc(chatId).collection("messages").doc("msg_1").get());
});

test("Voice messages and real-time call signaling enforce participant ownership", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(makePrivateUser(ALICE_UID, "alice@example.com", "alice_1", "Alice"));
    await db.collection("users").doc(BOB_UID).set(makePrivateUser(BOB_UID, "bob@example.com", "bob_1", "Bob"));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();

  const ts = pastTime(1000);
  await assertSucceeds(
    aliceDb.collection("calls").doc("call_1").set({
      callerUid: ALICE_UID,
      calleeUid: BOB_UID,
      callerName: "Alice",
      calleeName: "Bob",
      participantUids: [ALICE_UID, BOB_UID],
      status: "ringing",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    bobDb.collection("calls").doc("call_1").update({
      status: "active",
      updatedAt: pastTime(500),
    })
  );
  await assertSucceeds(
    aliceDb.collection("calls").where("participantUids", "array-contains", ALICE_UID).get()
  );

  const outsiderDb = testEnv.authenticatedContext("outsider_1", {
    email: "outsider@example.com",
    email_verified: true,
  }).firestore();
  await assertFails(outsiderDb.collection("calls").doc("call_1").get());
});

test("One Seen consumption, busy/blocked user settings, and permanent message deletion work cleanly", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(makePrivateUser(ALICE_UID, "alice@example.com", "alice_1", "Alice"));
    await db.collection("users").doc(BOB_UID).set(makePrivateUser(BOB_UID, "bob@example.com", "bob_1", "Bob"));
    await db.collection("public_profiles").doc(ALICE_UID).set(makePublicProfile(ALICE_UID, "alice_1", "Alice"));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();

  // Busy status, translation preference, and blockedUids updates
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isBusy: true,
      blockedUids: [BOB_UID],
      preferredTranslationLang: "Urdu",
      updatedAt: pastTime(500),
    })
  );
  await assertSucceeds(
    aliceDb.collection("public_profiles").doc(ALICE_UID).update({
      isBusy: true,
      updatedAt: pastTime(500),
    })
  );

  // One Seen audio message creation, recipient consumption, and permanent deletion
  const chatId = `${ALICE_UID}_${BOB_UID}`;
  const ts = pastTime(1000);
  const batch = aliceDb.batch();
  batch.set(aliceDb.collection("chats").doc(chatId), {
    participantUids: [ALICE_UID, BOB_UID],
    participantNames: { [ALICE_UID]: "Alice", [BOB_UID]: "Bob" },
    participantUsernames: { [ALICE_UID]: "alice_1", [BOB_UID]: "bob_1" },
    participantPhotos: { [ALICE_UID]: "", [BOB_UID]: "" },
    participantVerified: { [ALICE_UID]: false, [BOB_UID]: false },
    lastMessage: "One Seen Voice Note",
    lastMessageSenderId: ALICE_UID,
    lastMessageType: "audio",
    lastMessageRead: false,
    createdAt: ts,
    updatedAt: ts,
  });
  batch.set(aliceDb.collection("chats").doc(chatId).collection("messages").doc("msg_oneseen"), {
    senderId: ALICE_UID,
    participantUids: [ALICE_UID, BOB_UID],
    text: "Voice message (3s)",
    type: "audio",
    mediaUrl: "data:audio/mp4;base64,AAAA",
    readBy: [ALICE_UID],
    oneSeen: true,
    oneSeenConsumedBy: [],
    createdAt: ts,
  });
  await assertSucceeds(batch.commit());

  await assertSucceeds(
    bobDb.collection("chats").doc(chatId).collection("messages").doc("msg_oneseen").update({
      readBy: [ALICE_UID, BOB_UID],
      oneSeenConsumedBy: [BOB_UID],
    })
  );
  await assertSucceeds(
    bobDb.collection("chats").doc(chatId).collection("messages").doc("msg_oneseen").delete()
  );
});

test("Stories creation with overlay/video metadata, live view counts, reactions, and replies sync securely", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(makePrivateUser(ALICE_UID, "alice@example.com", "alice_1", "Alice"));
    await db.collection("users").doc(BOB_UID).set(makePrivateUser(BOB_UID, "bob@example.com", "bob_1", "Bob"));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();

  const ts = pastTime(1000);
  await assertSucceeds(
    aliceDb.collection("updates").doc("story_1").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      authorUsername: "alice_1",
      authorPhoto: "",
      authorVerified: false,
      caption: "",
      mediaUrl: "data:image/jpeg;base64,AAAA",
      mediaType: "image",
      overlayText: "خوش آمدید • Neon Chat",
      overlayFont: "urdu_nastaliq",
      overlayColor: "#FFFFFF",
      overlayBg: true,
      trimStartMs: 0,
      trimEndMs: 0,
      durationMs: 0,
      isMuted: false,
      viewedBy: [],
      viewsCount: 0,
      reactions: {},
      visibility: "public",
      createdAt: ts,
    })
  );

  // Bob views and reacts to story_1
  await assertSucceeds(
    bobDb.collection("updates").doc("story_1").update({
      viewedBy: [BOB_UID],
      viewsCount: 1,
      reactions: { [BOB_UID]: "😍" },
    })
  );

  // Bob cannot tamper with authorId or caption on update
  await assertFails(
    bobDb.collection("updates").doc("story_1").update({
      caption: "Hacked",
    })
  );

  // Bob posts a real-time story reply
  await assertSucceeds(
    bobDb.collection("updates").doc("story_1").collection("replies").doc("rep_1").set({
      senderId: BOB_UID,
      senderName: "Bob",
      senderUsername: "bob_1",
      senderPhoto: "",
      text: "Great story!",
      createdAt: pastTime(500),
    })
  );
});

test("Privacy settings update and validate enum audiences on users and public_profiles", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(makePrivateUser(ALICE_UID, "alice@example.com", "alice_1", "Alice"));
    await db.collection("public_profiles").doc(ALICE_UID).set(makePublicProfile(ALICE_UID, "alice_1", "Alice"));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  const ts = pastTime(500);
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      lastSeenPrivacy: "contacts",
      profilePhotoPrivacy: "contacts",
      aboutPrivacy: "nobody",
      readReceiptsEnabled: false,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("public_profiles").doc(ALICE_UID).update({
      lastSeenPrivacy: "contacts",
      profilePhotoPrivacy: "contacts",
      aboutPrivacy: "nobody",
      readReceiptsEnabled: false,
      updatedAt: ts,
    })
  );

  // Invalid privacy audience value must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      profilePhotoPrivacy: "invalid_scope",
      updatedAt: ts,
    })
  );
  await assertFails(
    aliceDb.collection("public_profiles").doc(ALICE_UID).update({
      aboutPrivacy: "public_all",
      updatedAt: ts,
    })
  );
});

test("Message reactions, chat archive flags, security notifications, and account_security enforce strict ownership", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(makePrivateUser(ALICE_UID, "alice@example.com", "alice_1", "Alice"));
    await db.collection("users").doc(BOB_UID).set(makePrivateUser(BOB_UID, "bob@example.com", "bob_1", "Bob"));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const outsiderDb = testEnv.authenticatedContext("charlie_999", {
    email: "charlie@example.com",
    email_verified: true,
  }).firestore();

  const chatId = `${ALICE_UID}_${BOB_UID}`;
  const ts = pastTime(1000);
  const batch = aliceDb.batch();
  batch.set(aliceDb.collection("chats").doc(chatId), {
    participantUids: [ALICE_UID, BOB_UID],
    participantNames: { [ALICE_UID]: "Alice", [BOB_UID]: "Bob" },
    participantUsernames: { [ALICE_UID]: "alice_1", [BOB_UID]: "bob_1" },
    participantPhotos: { [ALICE_UID]: "", [BOB_UID]: "" },
    participantVerified: { [ALICE_UID]: false, [BOB_UID]: false },
    lastMessage: "Hey!",
    lastMessageSenderId: ALICE_UID,
    lastMessageType: "text",
    lastMessageRead: false,
    lastMessageNonce: "msg_react_1",
    archivedBy: [],
    archivedNonce: {},
    createdAt: ts,
    updatedAt: ts,
  });
  batch.set(aliceDb.collection("chats").doc(chatId).collection("messages").doc("msg_react_1"), {
    senderId: ALICE_UID,
    participantUids: [ALICE_UID, BOB_UID],
    text: "Hey!",
    type: "text",
    readBy: [ALICE_UID],
    reactions: {},
    createdAt: ts,
  });
  await assertSucceeds(batch.commit());

  // Bob can react to message and archive chat for himself; outsider cannot
  await assertSucceeds(
    bobDb.collection("chats").doc(chatId).collection("messages").doc("msg_react_1").update({
      reactions: { [BOB_UID]: "❤️" },
    })
  );
  await assertSucceeds(
    bobDb.collection("chats").doc(chatId).update({
      archivedBy: [BOB_UID],
      archivedNonce: { [BOB_UID]: "msg_react_1" },
      updatedAt: pastTime(500),
    })
  );
  await assertFails(
    outsiderDb.collection("chats").doc(chatId).update({
      archivedBy: ["charlie_999"],
      updatedAt: pastTime(500),
    })
  );

  // Alice can create, list, and delete her own security_notifications; cannot tamper update; Bob cannot access
  const notifRef = aliceDb.collection("users").doc(ALICE_UID).collection("security_notifications").doc("n1");
  await assertSucceeds(
    notifRef.set({
      uid: ALICE_UID,
      title: "Password updated",
      detail: "Password changed on Android Device",
      category: "password",
      deviceInfo: "Pixel 8",
      createdAt: ts,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("security_notifications").get());
  await assertFails(notifRef.update({ title: "Edited alert" }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("security_notifications").get());
  await assertSucceeds(notifRef.delete());

  // Account security credentials & passkey doc is strictly owner-only
  const secRef = aliceDb.collection("users").doc(ALICE_UID).collection("account_security").doc("credentials");
  await assertSucceeds(
    secRef.set({
      uid: ALICE_UID,
      hasPassword: true,
      passkeysEnabled: true,
      passwordSalt: "abcd1234",
      passwordHash: "deadbeef",
      updatedAt: ts,
    })
  );
  await assertSucceeds(secRef.get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("account_security").doc("credentials").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("account_security").doc("credentials").set({
      uid: ALICE_UID,
      hasPassword: false,
      passkeysEnabled: false,
      updatedAt: ts,
    })
  );
});

test("Multi-message star, reply quotes, pinned chat banner, reporter-scoped moderation queries, and repeat-reporter ban lock", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(makePrivateUser(ALICE_UID, "alice@example.com", "alice_1", "Alice"));
    await db.collection("users").doc(BOB_UID).set(makePrivateUser(BOB_UID, "bob@example.com", "bob_1", "Bob"));
    await db.collection("public_profiles").doc(ALICE_UID).set(makePublicProfile(ALICE_UID, "alice_1", "Alice"));
    await db.collection("public_profiles").doc(BOB_UID).set(makePublicProfile(BOB_UID, "bob_1", "Bob"));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();

  const chatId = `${ALICE_UID}_${BOB_UID}`;
  const ts = pastTime(1000);
  const batch = aliceDb.batch();
  batch.set(aliceDb.collection("chats").doc(chatId), {
    participantUids: [ALICE_UID, BOB_UID],
    participantNames: { [ALICE_UID]: "Alice", [BOB_UID]: "Bob" },
    participantUsernames: { [ALICE_UID]: "alice_1", [BOB_UID]: "bob_1" },
    participantPhotos: { [ALICE_UID]: "", [BOB_UID]: "" },
    participantVerified: { [ALICE_UID]: false, [BOB_UID]: false },
    lastMessage: "Reply target",
    lastMessageSenderId: ALICE_UID,
    lastMessageType: "text",
    lastMessageRead: false,
    createdAt: ts,
    updatedAt: ts,
  });
  batch.set(aliceDb.collection("chats").doc(chatId).collection("messages").doc("msg_reply_1"), {
    senderId: ALICE_UID,
    participantUids: [ALICE_UID, BOB_UID],
    text: "Reply target",
    type: "text",
    readBy: [ALICE_UID],
    replyToMessageId: "msg_orig",
    replyToText: "Original message",
    replyToSenderName: "Bob",
    createdAt: ts,
  });
  await assertSucceeds(batch.commit());

  // Star message & pin message on chat thread
  await assertSucceeds(
    bobDb.collection("chats").doc(chatId).collection("messages").doc("msg_reply_1").update({
      starredBy: [BOB_UID],
    })
  );
  await assertSucceeds(
    bobDb.collection("chats").doc(chatId).update({
      pinnedMessageId: "msg_reply_1",
      pinnedMessageText: "Reply target",
      pinnedBy: BOB_UID,
      updatedAt: pastTime(500),
    })
  );

  // Alice can submit moderation alert and query her own moderation_alerts via reporterUid
  await assertSucceeds(
    aliceDb.collection("moderation_alerts").doc("alert_1").set({
      reporterUid: ALICE_UID,
      reporterName: "Alice",
      targetUid: BOB_UID,
      targetName: "Bob",
      targetUsername: "bob_1",
      reason: "Harassment",
      status: "pending",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("moderation_alerts").where("reporterUid", "==", ALICE_UID).get()
  );
  await assertFails(
    bobDb.collection("moderation_alerts").where("reporterUid", "==", ALICE_UID).get()
  );

  // Repeat-reporter self-ban lock (false -> true allowed, self-unban true -> false denied)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isBanned: true,
      banReason: "Repeat-reporter ban check: Auto-banned after repeated reports.",
      updatedAt: pastTime(300),
    })
  );
  await assertSucceeds(
    aliceDb.collection("public_profiles").doc(ALICE_UID).update({
      isBanned: true,
      updatedAt: pastTime(300),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isBanned: false,
      banReason: "",
      updatedAt: pastTime(100),
    })
  );
});

test("Two-way user_blocks enforcement stops messages & calls when blocked, resumes after unblock, and supports permanent chat deletion", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(makePrivateUser(ALICE_UID, "alice@example.com", "alice_1", "Alice"));
    await db.collection("users").doc(BOB_UID).set(makePrivateUser(BOB_UID, "bob@example.com", "bob_1", "Bob"));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const outsiderDb = testEnv.authenticatedContext("charlie_999", {
    email: "charlie@example.com",
    email_verified: true,
  }).firestore();

  const chatId = `${ALICE_UID}_${BOB_UID}`;
  const ts = pastTime(1000);
  const blockDocId = `${ALICE_UID}__${BOB_UID}`;

  // Non-existent user_blocks get allowed for participants (reverse block pre-check) and fails for outsiders
  await assertSucceeds(bobDb.collection("user_blocks").doc(blockDocId).get());
  await assertFails(outsiderDb.collection("user_blocks").doc(blockDocId).get());

  // 1. Before blocking: chat, message, and call succeed
  const initBatch = aliceDb.batch();
  initBatch.set(aliceDb.collection("chats").doc(chatId), {
    participantUids: [ALICE_UID, BOB_UID],
    participantNames: { [ALICE_UID]: "Alice", [BOB_UID]: "Bob" },
    participantUsernames: { [ALICE_UID]: "alice_1", [BOB_UID]: "bob_1" },
    participantPhotos: { [ALICE_UID]: "", [BOB_UID]: "" },
    participantVerified: { [ALICE_UID]: false, [BOB_UID]: false },
    lastMessage: "Hello",
    lastMessageSenderId: ALICE_UID,
    lastMessageType: "text",
    lastMessageRead: false,
    blockedBy: [],
    createdAt: ts,
    updatedAt: ts,
  });
  initBatch.set(aliceDb.collection("chats").doc(chatId).collection("messages").doc("msg_pre"), {
    senderId: ALICE_UID,
    participantUids: [ALICE_UID, BOB_UID],
    text: "Hello",
    type: "text",
    readBy: [ALICE_UID],
    createdAt: ts,
  });
  await assertSucceeds(initBatch.commit());

  await assertSucceeds(
    bobDb.collection("calls").doc("call_pre").set({
      callerUid: BOB_UID,
      calleeUid: ALICE_UID,
      callerName: "Bob",
      calleeName: "Alice",
      participantUids: [ALICE_UID, BOB_UID],
      status: "ringing",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 2. Alice blocks Bob via /user_blocks/{ALICE_UID}__{BOB_UID} + chat blockedBy sync
  await assertSucceeds(
    aliceDb.collection("user_blocks").doc(blockDocId).set({
      blockerUid: ALICE_UID,
      blockedUid: BOB_UID,
      createdAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("chats").doc(chatId).update({
      blockedBy: [ALICE_UID],
      updatedAt: pastTime(500),
    })
  );

  // Aligned query used by NeonChatRepository.observeBlockedByPeers(uid)
  await assertSucceeds(bobDb.collection("user_blocks").where("blockedUid", "==", BOB_UID).get());
  await assertSucceeds(aliceDb.collection("user_blocks").doc(blockDocId).get());

  // Bob cannot tamper/delete Alice's block record, nor create a block pretending to be Alice
  await assertFails(bobDb.collection("user_blocks").doc(blockDocId).delete());
  await assertFails(
    bobDb.collection("user_blocks").doc(`${ALICE_UID}__charlie_999`).set({
      blockerUid: ALICE_UID,
      blockedUid: "charlie_999",
      createdAt: ts,
    })
  );

  // While blocked: neither Bob nor Alice can send messages or initiate calls in either direction
  await assertFails(
    bobDb.collection("chats").doc(chatId).collection("messages").doc("msg_blocked").set({
      senderId: BOB_UID,
      participantUids: [ALICE_UID, BOB_UID],
      text: "Blocked attempt",
      type: "text",
      readBy: [BOB_UID],
      createdAt: pastTime(400),
    })
  );
  await assertFails(
    aliceDb.collection("chats").doc(chatId).collection("messages").doc("msg_blocker_send").set({
      senderId: ALICE_UID,
      participantUids: [ALICE_UID, BOB_UID],
      text: "Also blocked",
      type: "text",
      readBy: [ALICE_UID],
      createdAt: pastTime(400),
    })
  );
  await assertFails(
    bobDb.collection("calls").doc("call_blocked").set({
      callerUid: BOB_UID,
      calleeUid: ALICE_UID,
      callerName: "Bob",
      calleeName: "Alice",
      participantUids: [ALICE_UID, BOB_UID],
      status: "ringing",
      createdAt: pastTime(400),
      updatedAt: pastTime(400),
    })
  );

  // 3. Alice unblocks Bob: messaging and calls resume immediately
  await assertSucceeds(aliceDb.collection("user_blocks").doc(blockDocId).delete());
  await assertSucceeds(
    aliceDb.collection("chats").doc(chatId).update({
      blockedBy: [],
      updatedAt: pastTime(300),
    })
  );
  await assertSucceeds(
    bobDb.collection("chats").doc(chatId).collection("messages").doc("msg_resumed").set({
      senderId: BOB_UID,
      participantUids: [ALICE_UID, BOB_UID],
      text: "Back after unblock",
      type: "text",
      readBy: [BOB_UID],
      createdAt: pastTime(200),
    })
  );
  await assertSucceeds(
    bobDb.collection("calls").doc("call_resumed").set({
      callerUid: BOB_UID,
      calleeUid: ALICE_UID,
      callerName: "Bob",
      calleeName: "Alice",
      participantUids: [ALICE_UID, BOB_UID],
      status: "ringing",
      createdAt: pastTime(200),
      updatedAt: pastTime(200),
    })
  );

  // 4. Permanent message deletion syncs notice & permanent chat deletion succeeds for participants only
  await assertSucceeds(
    aliceDb.collection("chats").doc(chatId).collection("messages").doc("msg_resumed").delete()
  );
  await assertSucceeds(
    aliceDb.collection("chats").doc(chatId).update({
      lastDeletedNotice: "Message permanently deleted",
      lastDeletedNonce: "nonce_123",
      lastMessage: "Hello",
      updatedAt: pastTime(100),
    })
  );

  await assertFails(outsiderDb.collection("chats").doc(chatId).delete());
  await assertSucceeds(bobDb.collection("chats").doc(chatId).delete());
});





