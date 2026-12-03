const { initializeTestEnvironment, assertFails } =
  require("@firebase/rules-unit-testing");
const { doc, setDoc, serverTimestamp } = require("firebase/firestore");
const fs = require("fs");

(async () => {
  const env = await initializeTestEnvironment({
    projectId: "shandilya-test-unauth",
    firestore: {
      rules: fs.readFileSync("../firestore.rules", "utf8"),
      host: "127.0.0.1",
      port: 8080
    }
  });

  try {
    const db = env.unauthenticatedContext().firestore();

    await assertFails(setDoc(doc(db, "bookings/guest-booking"), {
      customerUid: "guest",
      customerName: "Guest",
      phone: "9999999999",
      address: "Test Address",
      puja: "Griha Puja",
      date: "2026-12-10",
      time: "10:00",
      notes: "",
      status: "नई बुकिंग",
      createdAt: serverTimestamp()
    }));

    console.log("PASS: Unauthenticated user cannot create booking");
  } finally {
    await env.cleanup();
  }
})().catch(error => {
  console.error("TEST ERROR:", error);
  process.exit(1);
});
