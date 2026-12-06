const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails
} = require("@firebase/rules-unit-testing");

const {
  doc,
  setDoc,
  updateDoc,
  runTransaction,
  serverTimestamp,
  deleteField,
  getDoc
} = require("firebase/firestore");

const fs = require("fs");

(async () => {
  const env = await initializeTestEnvironment({
    projectId: "shandilya-test-pandit-rejection",
    firestore: {
      rules: fs.readFileSync("../firestore.rules", "utf8"),
      host: "127.0.0.1",
      port: 8080
    }
  });

  try {
    await env.withSecurityRulesDisabled(async context => {
      const db = context.firestore();

      await setDoc(doc(db, "users/pandit1"), {
        role: "pandit",
        approvalStatus: "approved"
      });

      await setDoc(doc(db, "availability/slot1"), {
        panditUid: "pandit1",
        date: "2026-12-10",
        time: "10:00",
        status: "booked",
        timezone: "Asia/Kolkata",
        createdAt: new Date(),
        bookingId: "booking1",
        bookedBy: "customer1",
        bookedAt: new Date()
      });

      await setDoc(doc(db, "bookings/booking1"), {
        customerUid: "customer1",
        customerName: "Test Customer",
        phone: "9999999999",
        address: "Test Address",
        puja: "Griha Puja",
        date: "2026-12-10",
        time: "10:00",
        preferredPanditUid: "pandit1",
        assignedPanditUid: "pandit1",
        availabilitySlotId: "slot1",
        timezone: "Asia/Kolkata",
        notes: "",
        status: "पंडित को भेजी गई",
        createdAt: new Date()
      });
    });

    const db = env.authenticatedContext("pandit1").firestore();
    const bookingRef = doc(db, "bookings/booking1");
    const slotRef = doc(db, "availability/slot1");

    await assertFails(updateDoc(bookingRef, {
      status: "पंडित ने अस्वीकार किया",
      statusUpdatedAt: serverTimestamp()
    }));
    console.log("PASS: Pandit cannot reject without releasing the slot");

    await assertSucceeds(runTransaction(db, async transaction => {
      const booking = await transaction.get(bookingRef);
      const slot = await transaction.get(slotRef);

      if (!booking.exists() || !slot.exists()) {
        throw new Error("Booking or slot missing");
      }

      if (
        booking.data().status !== "पंडित को भेजी गई" ||
        slot.data().status !== "booked" ||
        slot.data().bookingId !== "booking1"
      ) {
        throw new Error("Booking and slot are not linked correctly");
      }

      transaction.update(bookingRef, {
        status: "पंडित ने अस्वीकार किया",
        statusUpdatedAt: serverTimestamp()
      });

      transaction.update(slotRef, {
        status: "open",
        bookingId: deleteField(),
        bookedBy: deleteField(),
        bookedAt: deleteField()
      });
    }));
    console.log("PASS: Pandit can reject and reopen the slot atomically");

    const reopenedSlot = await getDoc(slotRef);
    if (
      reopenedSlot.data().status !== "open" ||
      reopenedSlot.data().bookingId !== undefined
    ) {
      throw new Error("Rejected booking slot was not properly reopened");
    }
    console.log("PASS: Rejected slot is open and booking link is cleared");
  } finally {
    await env.cleanup();
  }
})().catch(error => {
  console.error("TEST ERROR:", error);
  process.exit(1);
});
