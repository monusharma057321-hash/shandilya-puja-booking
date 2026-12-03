const assert = require('node:assert/strict');

function calculateCommission(amount, commissionPercent) {
  const companyShare = (amount * commissionPercent) / 100;
  const panditShare = amount - companyShare;

  return {
    total: amount,
    companyShare,
    panditShare
  };
}

const result = calculateCommission(1000, 10);

assert.equal(result.total, 1000);
assert.equal(result.companyShare, 100);
assert.equal(result.panditShare, 900);

console.log('Commission tests passed!');
console.log(result);
