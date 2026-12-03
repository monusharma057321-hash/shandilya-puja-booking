const { initializeTestEnvironment, assertSucceeds, assertFails } =
  require("@firebase/rules-unit-testing");
const { doc, setDoc, serverTimestamp } = require("firebase/firestore");
const fs = require("fs");

(async () => {
  const testEnv = await initializeTestEnvironment({
    projectId: "shandilya-test-booking",
    firestore: {
      rules: fs.readFileSync("../firestore.rules", "utf8"),
      host: "127.0.0.1",
      port: 8080
    }
  });

  try {
    const customer = testEnv.authenticatedContext("customer1", {
      phone_number: "9999999999"
    }).firestore();

    const booking = {
      customerUid: "customer1",
      customerName: "Test Customer",
      phone: "9999999999",
      address: "Test Address",
      puja: "Griha Puja",
      date: "2026-12-10",
      time: "10:00",
      notes: "",
      status: "नई बुकिंग",
      createdAt: serverTimestamp()
    };

    await assertSucceeds(
      setDoc(doc(customer, "bookings/booking-own"), booking)
    );
    console.log("PASS: Customer can create own booking");

    await assertFails(
      setDoc(doc(customer, "bookings/booking-other"), {
        ...booking,
        customerUid: "another-user"
      })
    );
    console.log("PASS: Customer cannot create booking for another user");
  } finally {
    await testEnv.cleanup();
  }
})().catch(error => {
  console.error("TEST ERROR:", error);
  process.exit(1);
});
