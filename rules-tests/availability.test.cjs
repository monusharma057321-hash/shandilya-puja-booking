const { initializeTestEnvironment, assertSucceeds, assertFails } =
  require("@firebase/rules-unit-testing");
const {
  doc, setDoc, getDoc, getDocs, collection, query, where, updateDoc, deleteDoc, serverTimestamp
} = require("firebase/firestore");
const fs = require("fs");

(async () => {
  const env = await initializeTestEnvironment({
    projectId: "shandilya-test-availability",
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

      await setDoc(doc(db, "users/pandit2"), {
        role: "pandit",
        approvalStatus: "approved"
      });

      await setDoc(doc(db, "users/pending1"), {
        role: "pandit",
        approvalStatus: "pending"
      });

      await setDoc(doc(db, "users/customer1"), {
        role: "customer",
        approvalStatus: "approved"
      });

      await setDoc(doc(db, "admins/admin1"), { active: true });

      await setDoc(doc(db, "panditProfiles/pandit2"), {
        uid: "pandit2",
        name: "Approved Pandit",
        experience: "10 years"
      });
      await setDoc(doc(db, "panditProfiles/pending1"), {
        uid: "pending1",
        name: "Pending Pandit"
      });
      await setDoc(doc(db, "publicPanditProfiles/pandit2"), {
        uid: "pandit2",
        name: "Approved Pandit",
        experience: "10 years",
        updatedAt: new Date()
      });
      await setDoc(doc(db, "publicPanditProfiles/pending1"), {
        uid: "pending1",
        name: "Pending Pandit",
        updatedAt: new Date()
      });

      await setDoc(doc(db, "availability/other_slot"), {
        panditUid: "pandit2",
        date: "2026-12-10",
        time: "10:00",
        status: "open",
        timezone: "Asia/Kolkata",
        createdAt: new Date()
      });

      await setDoc(doc(db, "availability/closed_slot"), {
        panditUid: "pandit2",
        date: "2026-12-12",
        time: "12:00",
        status: "booked",
        timezone: "Asia/Kolkata",
        createdAt: new Date()
      });
    });

    const pandit1 = env.authenticatedContext("pandit1").firestore();
    const pandit2 = env.authenticatedContext("pandit2").firestore();
    const pending = env.authenticatedContext("pending1").firestore();
    const admin = env.authenticatedContext("admin1").firestore();
    const customer = env.authenticatedContext("customer1").firestore();
    const unauth = env.unauthenticatedContext().firestore();

    const slot = {
      panditUid: "pandit1",
      date: "2026-12-11",
      time: "11:00",
      status: "open",
      timezone: "Asia/Kolkata",
      createdAt: serverTimestamp()
    };

    await assertSucceeds(
      setDoc(doc(pandit1, "availability/pandit1_slot"), slot)
    );
    console.log("PASS: Approved pandit can create own availability");

    await assertFails(
      setDoc(doc(pandit2, "availability/fake_slot"), slot)
    );
    console.log("PASS: Pandit cannot create availability for another pandit");

    await assertFails(
      setDoc(doc(pending, "availability/pending_slot"), {
        ...slot,
        panditUid: "pending1"
      })
    );
    console.log("PASS: Pending pandit cannot create availability");

    await assertFails(
      setDoc(doc(unauth, "availability/guest_slot"), slot)
    );
    console.log("PASS: Unauthenticated user cannot create availability");

    await assertSucceeds(
      getDoc(doc(pandit1, "availability/pandit1_slot"))
    );
    await assertSucceeds(
      getDoc(doc(pandit1, "availability/pandit1_new_slot"))
    );
    console.log("PASS: Pandit can check a slot that does not exist yet");
    console.log("PASS: Pandit can read own availability");

    await assertFails(
      getDoc(doc(pandit1, "availability/other_slot"))
    );
    console.log("PASS: Pandit cannot read another pandit's availability");

    await assertSucceeds(
      getDoc(doc(admin, "availability/other_slot"))
    );
    console.log("PASS: Admin can read availability");

    await assertSucceeds(
      getDoc(doc(customer, "availability/other_slot"))
    );
    console.log("PASS: Customer can read an open slot");

    await assertSucceeds(
      getDoc(doc(customer, "publicPanditProfiles/pandit2"))
    );
    console.log("PASS: Customer can read approved public pandit profile");

    await assertFails(
      getDoc(doc(customer, "panditProfiles/pandit2"))
    );
    console.log("PASS: Customer cannot read private pandit profile");

    await assertFails(
      getDoc(doc(customer, "publicPanditProfiles/pending1"))
    );
    console.log("PASS: Customer cannot read pending pandit profile");

    await assertFails(
      getDoc(doc(customer, "availability/closed_slot"))
    );
    console.log("PASS: Customer cannot read a non-open slot");

    const openSlots = await getDocs(
      query(collection(customer, "availability"), where("status", "==", "open"))
    );
    if (openSlots.empty) throw new Error("Expected open slots for customer");
    console.log("PASS: Customer can query only open availability slots");

    await assertFails(
      updateDoc(doc(pandit1, "availability/pandit1_slot"), {
        time: "12:00"
      })
    );
    console.log("PASS: Availability cannot be edited");

    await assertFails(
      deleteDoc(doc(pandit1, "availability/pandit1_slot"))
    );
    console.log("PASS: Availability cannot be deleted");

  } finally {
    await env.cleanup();
  }
})().catch(error => {
  console.error("TEST ERROR:", error);
  process.exit(1);
});
