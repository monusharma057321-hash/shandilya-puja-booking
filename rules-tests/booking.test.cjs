const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails
} = require("@firebase/rules-unit-testing");

const {
  doc,
  setDoc,
  serverTimestamp,
  runTransaction
} = require("firebase/firestore");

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
    await testEnv.withSecurityRulesDisabled(async context => {
      const db = context.firestore();

      await setDoc(doc(db, "users/pandit1"), {
        role: "pandit",
        approvalStatus: "approved"
      });

      await setDoc(doc(db, "users/pandit2"), {
        role: "pandit",
        approvalStatus: "approved"
      });

      await setDoc(doc(db, "users/customer1"), {
        role: "customer",
        approvalStatus: "approved"
      });

      await setDoc(doc(db, "availability/slot1"), {
        panditUid: "pandit1",
        date: "2026-12-10",
        time: "10:00",
        status: "open",
        timezone: "Asia/Kolkata",
        createdAt: new Date()
      });

      await setDoc(doc(db, "availability/slot2"), {
        panditUid: "pandit1",
        date: "2026-12-11",
        time: "11:00",
        status: "open",
        timezone: "Asia/Kolkata",
        createdAt: new Date()
      });
    });

    const customer = testEnv
      .authenticatedContext("customer1", {
        phone_number: "9999999999"
      })
      .firestore();

    const booking = {
      customerUid: "customer1",
      customerName: "Test Customer",
      phone: "9999999999",
      address: "Test Address",
      puja: "Griha Puja",
      date: "2026-12-10",
      time: "10:00",
      preferredPanditUid: "pandit1",
      availabilitySlotId: "slot1",
      timezone: "Asia/Kolkata",
      notes: "",
      status: "नई बुकिंग",
      createdAt: serverTimestamp()
    };

    async function reserveBooking(db, bookingId, bookingData) {
      const slotRef = doc(
        db,
        "availability",
        bookingData.availabilitySlotId
      );

      const bookingRef = doc(db, "bookings", bookingId);

      return runTransaction(db, async transaction => {
        const slotSnapshot = await transaction.get(slotRef);

        if (
          !slotSnapshot.exists() ||
          slotSnapshot.data().status !== "open"
        ) {
          throw new Error("Slot is not available");
        }

        transaction.update(slotRef, {
          status: "booked",
          bookingId,
          bookedBy: bookingData.customerUid,
          bookedAt: serverTimestamp()
        });

        transaction.set(bookingRef, bookingData);
      });
    }

    await assertSucceeds(
      reserveBooking(customer, "booking-own", booking)
    );
    console.log("PASS: Customer can book an open slot");

    await assertFails(
      reserveBooking(customer, "booking-second", booking)
    );
    console.log("PASS: Same slot cannot be booked twice");

    await assertFails(
      reserveBooking(customer, "booking-other", {
        ...booking,
        customerUid: "another-user"
      })
    );
    console.log("PASS: Customer cannot create booking for another user");

    await assertFails(
      setDoc(doc(customer, "bookings/booking-missing-slot"), {
        ...booking,
        availabilitySlotId: "missing_slot"
      })
    );
    console.log("PASS: Booking requires an existing open slot");

    await assertFails(
      reserveBooking(customer, "booking-wrong-pandit", {
        ...booking,
        date: "2026-12-11",
        time: "11:00",
        availabilitySlotId: "slot2",
        preferredPanditUid: "pandit2"
      })
    );
    console.log("PASS: Preferred pandit must own the selected slot");

    await assertFails(
      setDoc(doc(customer, "bookings/booking-without-lock"), {
        ...booking,
        availabilitySlotId: "slot1"
      })
    );
    console.log("PASS: Booking cannot be created without locking its slot");

  } finally {
    await testEnv.cleanup();
  }
})().catch(error => {
  console.error("TEST ERROR:", error);
  process.exit(1);
});
