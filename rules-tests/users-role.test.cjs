const { test } = require("node:test");
const { initializeTestEnvironment, assertSucceeds, assertFails } =
  require("@firebase/rules-unit-testing");
const { doc, setDoc, updateDoc, serverTimestamp } =
  require("firebase/firestore");
const fs = require("fs");

test("User roles and pandit approval are protected", async () => {
  const env = await initializeTestEnvironment({
    projectId: "shandilya-test-user-roles",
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

      await setDoc(doc(db, "users/customer1"), {
        uid: "customer1",
        role: "customer",
        approvalStatus: "approved"
      });

      await setDoc(doc(db, "users/pandit1"), {
        uid: "pandit1",
        role: "pandit",
        approvalStatus: "pending"
      });
    });

    const customerDb = env.authenticatedContext("customer1", {
      phone_number: "+919999999999"
    }).firestore();

    const panditDb = env.authenticatedContext("pandit1", {
      phone_number: "+918888888888"
    }).firestore();

    const adminDb = env.authenticatedContext("admin1").firestore();

    await assertFails(setDoc(doc(customerDb, "users/customer1"), {
      uid: "customer1",
      phone: "+919999999999",
      role: "admin",
      approvalStatus: "approved",
      createdAt: serverTimestamp(),
      lastLoginAt: serverTimestamp()
    }));
    console.log("PASS: Customer cannot create an Admin account");

    await assertFails(updateDoc(doc(customerDb, "users/customer1"), {
      role: "admin"
    }));
    console.log("PASS: Customer cannot change own role to Admin");

    await assertFails(updateDoc(doc(panditDb, "users/pandit1"), {
      approvalStatus: "approved"
    }));
    console.log("PASS: Pandit cannot approve own account");

    await assertFails(setDoc(doc(panditDb, "admins/pandit1"), {
      active: true
    }));
    console.log("PASS: Pandit cannot create an Admin record");

    await assertFails(setDoc(doc(customerDb, "users/newadmin"), {
      uid: "newadmin",
      phone: "+919999999999",
      role: "admin",
      approvalStatus: "approved",
      createdAt: serverTimestamp(),
      lastLoginAt: serverTimestamp()
    }));
    console.log("PASS: New user cannot register with Admin role");

    await assertFails(setDoc(doc(customerDb, "users/newpandit"), {
      uid: "newpandit",
      phone: "+919999999999",
      role: "pandit",
      approvalStatus: "approved",
      createdAt: serverTimestamp(),
      lastLoginAt: serverTimestamp()
    }));
    console.log("PASS: New Pandit cannot self-register as approved");

    await assertSucceeds(updateDoc(doc(adminDb, "users/pandit1"), {
      approvalStatus: "approved",
      reviewedAt: serverTimestamp(),
      reviewedBy: "admin1"
    }));
    console.log("PASS: Admin can approve a Pandit");
  } finally {
    await env.cleanup();
  }
});
