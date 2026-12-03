const assert = require('node:assert/strict');
const { calculateCommission } = require('../commission');

const test1 = calculateCommission(1000);
assert.equal(test1.companyShare, 200);
assert.equal(test1.panditShare, 800);

const test2 = calculateCommission(500);
assert.equal(test2.companyShare, 100);
assert.equal(test2.panditShare, 400);

const test3 = calculateCommission(103, 20);
assert.equal(test3.companyShare, 20);
assert.equal(test3.panditShare, 83);

assert.throws(() => calculateCommission(0));
assert.throws(() => calculateCommission(1000, 101));
assert.throws(() => calculateCommission(1000, 20.5));

console.log('All 6 commission tests passed!');
