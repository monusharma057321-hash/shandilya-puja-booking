const { initializeTestEnvironment, assertSucceeds, assertFails } =
  require("@firebase/rules-unit-testing");
const {
  doc, setDoc, updateDoc, serverTimestamp,
  increment, runTransaction, getDoc
} = require("firebase/firestore");
const fs = require("fs");

(async () => {
  const env = await initializeTestEnvironment({
    projectId: "shandilya-test-salary-advance",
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

      await setDoc(doc(db, "panditAccounts/pandit1"), {
        uid: "pandit1",
        phone: "9999999999",
        employmentType: "salary",
        monthlySalary: 15000,
        commissionPercent: 0,
        salaryPaidTotal: 0,
        advanceOutstanding: 0,
        advanceReturnedTotal: 0,
        salaryAdvanceDeductedTotal: 0
      });
    });

    const adminDb = env.authenticatedContext("admin1").firestore();
    const customerDb = env.authenticatedContext("customer1").firestore();
    const accountRef = doc(adminDb, "panditAccounts/pandit1");

    const transactionData = (type, amount) => ({
      uid: "pandit1",
      phone: "9999999999",
      type,
      amount,
      month: "December 2026",
      note: "Automated rules test",
      createdAt: serverTimestamp(),
      createdBy: "admin1"
    });

    // 1. Salary payment
    const salaryBatch = require("firebase/firestore").writeBatch(adminDb);
    salaryBatch.set(
      doc(adminDb, "panditAccounts/pandit1/transactions/salary1"),
      transactionData("salary", 15000)
    );
    salaryBatch.update(accountRef, {
      salaryPaidTotal: increment(15000),
      updatedAt: serverTimestamp(),
      updatedBy: "admin1"
    });
    await assertSucceeds(salaryBatch.commit());
    console.log("PASS: Admin can record salary payment");

    // 2. Advance payment
    const advanceBatch = require("firebase/firestore").writeBatch(adminDb);
    advanceBatch.set(
      doc(adminDb, "panditAccounts/pandit1/transactions/advance1"),
      transactionData("advance", 2000)
    );
    advanceBatch.update(accountRef, {
      advanceOutstanding: increment(2000),
      updatedAt: serverTimestamp(),
      updatedBy: "admin1"
    });
    await assertSucceeds(advanceBatch.commit());
    console.log("PASS: Admin can record advance payment");

    // 3. Advance return
    await assertSucceeds(runTransaction(adminDb, async tx => {
      const snapshot = await tx.get(accountRef);
      const outstanding = snapshot.data().advanceOutstanding;

      tx.set(
        doc(adminDb, "panditAccounts/pandit1/transactions/return1"),
        transactionData("advance_return", 500)
      );
      tx.update(accountRef, {
        advanceOutstanding: outstanding - 500,
        advanceReturnedTotal: increment(500),
        updatedAt: serverTimestamp(),
        updatedBy: "admin1"
      });
    }));
    console.log("PASS: Admin can record advance return");

    // 4. Salary deduction against advance
    await assertSucceeds(runTransaction(adminDb, async tx => {
      const snapshot = await tx.get(accountRef);
      const outstanding = snapshot.data().advanceOutstanding;

      tx.set(
        doc(adminDb, "panditAccounts/pandit1/transactions/deduction1"),
        transactionData("advance_deduction", 300)
      );
      tx.update(accountRef, {
        advanceOutstanding: outstanding - 300,
        salaryAdvanceDeductedTotal: increment(300),
        updatedAt: serverTimestamp(),
        updatedBy: "admin1"
      });
    }));
    console.log("PASS: Admin can record advance deduction");

    // 5. Invalid zero amount must fail
    await assertFails(setDoc(
      doc(adminDb, "panditAccounts/pandit1/transactions/invalid1"),
      transactionData("salary", 0)
    ));
    console.log("PASS: Zero amount transaction is rejected");

    // 6. Non-admin cannot create a transaction
    await assertFails(setDoc(
      doc(customerDb, "panditAccounts/pandit1/transactions/unauthorized1"),
      {
        ...transactionData("salary", 1000),
        createdBy: "customer1"
      }
    ));
    console.log("PASS: Non-admin cannot create finance transaction");

    // 7. Transaction records cannot be edited
    await assertFails(updateDoc(
      doc(adminDb, "panditAccounts/pandit1/transactions/salary1"),
      { amount: 20000 }
    ));
    console.log("PASS: Finance transaction cannot be edited");

    // 8. Negative finance totals must be rejected
    for (const field of [
      "salaryPaidTotal",
      "advanceOutstanding",
      "advanceReturnedTotal",
      "salaryAdvanceDeductedTotal"
    ]) {
      await assertFails(updateDoc(accountRef, {
        [field]: -1,
        updatedAt: serverTimestamp(),
        updatedBy: "admin1"
      }));
      console.log(`PASS: Negative ${field} is rejected`);
    }

    // 9. Verify final account totals
    const finalAccount = await getDoc(accountRef);
    const totals = finalAccount.data();

    if (
      totals.salaryPaidTotal !== 15000 ||
      totals.advanceOutstanding !== 1200 ||
      totals.advanceReturnedTotal !== 500 ||
      totals.salaryAdvanceDeductedTotal !== 300
    ) {
      throw new Error("Finance totals do not match expected values");
    }

    console.log("PASS: All salary and advance totals are correct");
  } finally {
    await env.cleanup();
  }
})().catch(error => {
  console.error("TEST ERROR:", error);
  process.exit(1);
});
