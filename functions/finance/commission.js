const DEFAULT_COMMISSION_PERCENT = 20;

function calculateCommission(
  amount,
  commissionPercent = DEFAULT_COMMISSION_PERCENT
) {
  if (!Number.isSafeInteger(amount) || amount <= 0) {
    throw new Error('Invalid booking amount');
  }

  if (
    typeof commissionPercent !== 'number' ||
    !Number.isInteger(commissionPercent) ||
    commissionPercent < 0 ||
    commissionPercent > 100
  ) {
    throw new Error('Invalid commission percentage');
  }

  const companyShare = Number(
    (BigInt(amount) * BigInt(commissionPercent)) / 100n
  );

  const panditShare = amount - companyShare;

  return {
    total: amount,
    commissionPercent,
    companyShare,
    panditShare
  };
}

module.exports = {
  calculateCommission,
  DEFAULT_COMMISSION_PERCENT
};
