const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails
} = require("@firebase/rules-unit-testing");

const {
  doc,
  getDoc,
  setDoc,
  serverTimestamp
} = require("firebase/firestore");

const fs = require("fs");

(async () => {
  const env = await initializeTestEnvironment({
    projectId: "demo-pandit-profile",
    firestore: {
      rules: fs.readFileSync("../firestore.rules", "utf8"),
      host: "127.0.0.1",
      port: 8080
    }
  });

  try {
    await env.withSecurityRulesDisabled(async context => {
      const db = context.firestore();

      await setDoc(doc(db, "users/customer1"), {
        role: "customer",
        approvalStatus: "approved"
      });

      await setDoc(doc(db, "users/pandit1"), {
        role: "pandit",
        approvalStatus: "approved"
      });

      await setDoc(doc(db, "users/pandit2"), {
        role: "pandit",
        approvalStatus: "rejected"
      });

      await setDoc(doc(db, "panditProfiles/pandit1"), {
        uid: "pandit1",
        name: "Pandit Test",
        email: "private@example.com"
      });

      await setDoc(doc(db, "publicPanditProfiles/pandit1"), {
        uid: "pandit1",
        name: "Pandit Test",
        experience: "10",
        city: "Delhi",
        photoUrl: "https://example.com/photo.jpg"
      });

      await setDoc(doc(db, "publicPanditProfiles/pandit2"), {
        uid: "pandit2",
        name: "Rejected Pandit"
      });
    });

    const customerDb = env.authenticatedContext("customer1").firestore();
    const panditDb = env.authenticatedContext("pandit1").firestore();
    const otherPanditDb = env.authenticatedContext("pandit2").firestore();

    await assertSucceeds(
      getDoc(doc(customerDb, "publicPanditProfiles/pandit1"))
    );
    console.log("PASS: Customer can read approved Pandit public profile");

    await assertFails(
      getDoc(doc(customerDb, "publicPanditProfiles/pandit2"))
    );
    console.log("PASS: Customer cannot read rejected Pandit profile");

    await assertFails(
      getDoc(doc(customerDb, "panditProfiles/pandit1"))
    );
    console.log("PASS: Customer cannot read private Pandit profile");

    await assertSucceeds(
      getDoc(doc(panditDb, "panditProfiles/pandit1"))
    );
    console.log("PASS: Pandit can read own private profile");

    await assertFails(
      getDoc(doc(otherPanditDb, "panditProfiles/pandit1"))
    );
    console.log("PASS: Other Pandit cannot read another Pandit's private profile");

    await assertSucceeds(
      setDoc(doc(panditDb, "publicPanditProfiles/pandit1"), {
        uid: "pandit1",
        name: "Updated Pandit",
        updatedAt: serverTimestamp()
      }, { merge: true })
    );
    console.log("PASS: Pandit can update own public profile");

  } finally {
    await env.cleanup();
  }
})().catch(error => {
  console.error("PANDIT PROFILE TEST ERROR:", error);
  process.exit(1);
});
