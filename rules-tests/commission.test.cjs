const assert = require('node:assert/strict');
const {
  calculateCommission,
  DEFAULT_COMMISSION_PERCENT
} = require('../functions/finance/commission');

assert.equal(DEFAULT_COMMISSION_PERCENT, 20);

const result = calculateCommission(1000);
assert.equal(result.total, 1000);
assert.equal(result.commissionPercent, 20);
assert.equal(result.companyShare, 200);
assert.equal(result.panditShare, 800);

const custom = calculateCommission(1000, 10);
assert.equal(custom.companyShare, 100);
assert.equal(custom.panditShare, 900);

assert.throws(() => calculateCommission(0));
assert.throws(() => calculateCommission(1000, 101));

console.log('PASS: Default commission is 20%');
console.log('PASS: ₹1000 = Company ₹200 + Pandit ₹800');
console.log('PASS: Custom 10% calculation works');
