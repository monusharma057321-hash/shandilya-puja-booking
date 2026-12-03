const { initializeTestEnvironment, assertSucceeds, assertFails } =
  require("@firebase/rules-unit-testing");
const { doc, setDoc, updateDoc, serverTimestamp } =
  require("firebase/firestore");
const fs = require("fs");

(async () => {
  const env = await initializeTestEnvironment({
    projectId: "shandilya-test-pandit",
    firestore: {
      rules: fs.readFileSync("../firestore.rules", "utf8"),
      host: "127.0.0.1",
      port: 8080
    }
  });

  try {
    await env.withSecurityRulesDisabled(async context => {
      const db = context.firestore();
      await setDoc(doc(db, "bookings/assigned1"), {
        customerUid: "customer1",
        assignedPanditUid: "pandit1",
        status: "पंडित को भेजी गई"
      });
    });

    const panditDb = env.authenticatedContext("pandit1").firestore();
    const otherDb = env.authenticatedContext("pandit2").firestore();

    await assertFails(updateDoc(doc(otherDb, "bookings/assigned1"), {
      status: "स्वीकृत",
      statusUpdatedAt: serverTimestamp()
    }));
    console.log("PASS: Other pandit cannot update this booking");

    await assertSucceeds(updateDoc(doc(panditDb, "bookings/assigned1"), {
      status: "स्वीकृत",
      statusUpdatedAt: serverTimestamp()
    }));
    console.log("PASS: Assigned pandit can accept booking");

    await assertSucceeds(updateDoc(doc(panditDb, "bookings/assigned1"), {
      status: "कार्य पूर्ण",
      statusUpdatedAt: serverTimestamp(),
      completedAt: serverTimestamp()
    }));
    console.log("PASS: Assigned pandit can complete accepted booking");
  } finally {
    await env.cleanup();
  }
})().catch(error => {
  console.error("TEST ERROR:", error);
  process.exit(1);
});
