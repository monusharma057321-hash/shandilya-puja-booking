const { initializeTestEnvironment, assertSucceeds, assertFails } =
  require("@firebase/rules-unit-testing");
const { doc, setDoc, updateDoc, serverTimestamp } =
  require("firebase/firestore");
const fs = require("fs");

(async () => {
  const env = await initializeTestEnvironment({
    projectId: "shandilya-test-admin",
    firestore: {
      rules: fs.readFileSync("../firestore.rules", "utf8"),
      host: "127.0.0.1",
      port: 8080
    }
  });

  try {
    await env.withSecurityRulesDisabled(async context => {
      const db = context.firestore();

      await setDoc(doc(db, "admins/admin1"), { active: true });

      await setDoc(doc(db, "users/pandit1"), {
        role: "pandit",
        approvalStatus: "approved"
      });
      await setDoc(doc(db, "users/pandit2"), {
        role: "pandit",
        approvalStatus: "pending"
      });

      await setDoc(doc(db, "bookings/test-booking"), {
        customerUid: "customer1",
        status: "नई बुकिंग"
      });
      await setDoc(doc(db, "bookings/pending-pandit-booking"), {
        customerUid: "customer1",
        status: "नई बुकिंग"
      });

      await setDoc(doc(db, "bookings/completed-booking"), {
        customerUid: "customer1",
        assignedPanditUid: "pandit1",
        status: "कार्य पूर्ण",
        panditDakshina: 1000,
        commissionPercent: 20,
        companyCommission: 200,
        panditNet: 800
      });

      await setDoc(doc(db, "panditAccounts/pandit1"), {
        uid: "pandit1",
        employmentType: "commission",
        panditNetEarnedTotal: 800,
        companyCommissionTotal: 200
      });
    });

    const adminDb = env.authenticatedContext("admin1").firestore();
    const customerDb = env.authenticatedContext("customer1").firestore();

    await assertSucceeds(updateDoc(doc(adminDb, "bookings/test-booking"), {
      assignedPanditUid: "pandit1",
      assignedPanditPhone: "9999999999",
      status: "पंडित को भेजी गई",
      assignedAt: serverTimestamp(),
      assignedBy: "admin1"
    }));
    console.log("PASS: Admin can assign booking to approved pandit");

    await assertFails(updateDoc(doc(adminDb, "bookings/pending-pandit-booking"), {
      assignedPanditUid: "pandit2",
      assignedPanditPhone: "8888888888",
      status: "पंडित को भेजी गई",
      assignedAt: serverTimestamp(),
      assignedBy: "admin1"
    }));
    console.log("PASS: Admin cannot assign booking to pending pandit");

    await assertFails(updateDoc(doc(customerDb, "bookings/test-booking"), {
      status: "स्वीकृत"
    }));
    console.log("PASS: Customer cannot assign or change booking status");

    await assertFails(updateDoc(doc(adminDb, "bookings/completed-booking"), {
      panditDakshina: 2000,
      commissionPercent: 25,
      companyCommission: 500,
      panditNet: 1500,
      financeUpdatedAt: serverTimestamp(),
      financeUpdatedBy: "admin1"
    }));
    console.log("PASS: Admin cannot directly change booking finance");

    await assertFails(updateDoc(doc(adminDb, "panditAccounts/pandit1"), {
      panditNetEarnedTotal: 1500,
      companyCommissionTotal: 500
    }));
    console.log("PASS: Admin cannot directly change pandit finance totals");

  } finally {
    await env.cleanup();
  }
})().catch(error => {
  console.error("TEST ERROR:", error);
  process.exit(1);
});
