const {setGlobalOptions} = require("firebase-functions");
const {onCall, HttpsError} = require("firebase-functions/v2/https");
const {initializeApp} = require("firebase-admin/app");
const {getFirestore, FieldValue} = require("firebase-admin/firestore");
const {
  calculateCommission,
  DEFAULT_COMMISSION_PERCENT
} = require("./finance/commission");

initializeApp();

const db = getFirestore();

setGlobalOptions({maxInstances: 10});

exports.saveBookingFinance = onCall(async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Admin login required.");
  }

  const adminUid = request.auth.uid;
  const adminDoc = await db.collection("admins").doc(adminUid).get();

  if (!adminDoc.exists) {
    throw new HttpsError("permission-denied", "Only admin can save finance.");
  }

  const data = request.data || {};
  const bookingId = data.bookingId;
  const panditUid = data.panditUid;
  const dakshina = data.dakshina;
  const percent = data.commissionPercent === undefined
    ? DEFAULT_COMMISSION_PERCENT
    : data.commissionPercent;

  if (
    typeof bookingId !== "string" || !bookingId.trim() ||
    typeof panditUid !== "string" || !panditUid.trim()
  ) {
    throw new HttpsError("invalid-argument", "Invalid booking or pandit.");
  }

  let calculation;

  try {
    calculation = calculateCommission(dakshina, percent);
  } catch (error) {
    throw new HttpsError("invalid-argument", error.message);
  }

  const bookingRef = db.collection("bookings").doc(bookingId);
  const accountRef = db.collection("panditAccounts").doc(panditUid);

  try {
    await db.runTransaction(async (transaction) => {
      const booking = await transaction.get(bookingRef);
      const account = await transaction.get(accountRef);

      if (!booking.exists || !account.exists) {
        throw new HttpsError("not-found", "Booking or pandit account not found.");
      }

      const bookingData = booking.data();
      const accountData = account.data();

      if (bookingData.assignedPanditUid !== panditUid) {
        throw new HttpsError("failed-precondition", "Pandit is not assigned to this booking.");
      }

      if (bookingData.status !== "कार्य पूर्ण") {
        throw new HttpsError("failed-precondition", "Booking is not completed.");
      }

      if (accountData.employmentType !== "commission") {
        throw new HttpsError("failed-precondition", "Pandit is not on commission model.");
      }

      const oldNet = bookingData.panditNet || 0;
      const oldCommission = bookingData.companyCommission || 0;
      const totalNet = accountData.panditNetEarnedTotal || 0;
      const totalCommission = accountData.companyCommissionTotal || 0;

      for (const value of [oldNet, oldCommission, totalNet, totalCommission]) {
        if (!Number.isSafeInteger(value) || value < 0) {
          throw new HttpsError("data-loss", "Existing finance data is invalid.");
        }
      }

      if (totalNet < oldNet || totalCommission < oldCommission) {
        throw new HttpsError("data-loss", "Account totals do not match booking history.");
      }

      const newNetTotal = totalNet - oldNet + calculation.panditShare;
      const newCommissionTotal =
        totalCommission - oldCommission + calculation.companyShare;

      if (
        !Number.isSafeInteger(newNetTotal) ||
        !Number.isSafeInteger(newCommissionTotal)
      ) {
        throw new HttpsError("out-of-range", "Finance total is too large.");
      }

      transaction.update(bookingRef, {
        panditDakshina: calculation.total,
        commissionPercent: calculation.commissionPercent,
        companyCommission: calculation.companyShare,
        panditNet: calculation.panditShare,
        financeUpdatedAt: FieldValue.serverTimestamp(),
        financeUpdatedBy: adminUid
      });

      transaction.update(accountRef, {
        panditNetEarnedTotal: newNetTotal,
        companyCommissionTotal: newCommissionTotal,
        updatedAt: FieldValue.serverTimestamp()
      });
    });

    return {
      success: true,
      total: calculation.total,
      companyCommission: calculation.companyShare,
      panditNet: calculation.panditShare
    };
  } catch (error) {
    if (error instanceof HttpsError) throw error;

    console.error("saveBookingFinance failed:", error);
    throw new HttpsError("internal", "Could not save booking finance.");
  }
});
