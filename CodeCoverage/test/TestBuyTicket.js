const {
    time,
    loadFixture,
} = require("@nomicfoundation/hardhat-toolbox/network-helpers");
const { anyValue } = require("@nomicfoundation/hardhat-chai-matchers/withArgs");
const { expect } = require("chai");

describe("BuyTicket", function () {
    // We define a fixture to reuse the same setup in every test.
    // We use loadFixture to run this setup once, snapshot that state,
    // and reset Hardhat Network to that snapshot in every test.
    async function deploy(maxDiscount = 50n) {
        const [owner, otherAccount] = await ethers.getSigners();

        const B = await ethers.getContractFactory("BuyTicket");
        const b = await B.deploy(maxDiscount);

        return { b, owner, otherAccount };
    }

    describe("Basic", function () {
        it("Should calculate the correct price one week in advance", async function () {
            const { b } = await loadFixture(deploy);

            const basePrice = ethers.parseEther("0.05");
            const daysUntilEvent = 7n;
            const customerAge = 28n;

            await b.setMembership(true);

            const expectedDiscount = basePrice * daysUntilEvent / 50n  // 7 days discount 
                                    + basePrice / 10n;              // 10% member discount

            const expectedPrice = basePrice - expectedDiscount;

            expect(await b.calculatePrice(basePrice, daysUntilEvent, customerAge)).to.equal(expectedPrice);
        }),
        it("Should calculate the correct price on the day of", async function () {
            const { b } = await loadFixture(deploy);

            const basePrice = ethers.parseEther("0.05");
            const daysUntilEvent = 0n;
            const customerAge = 31n;
            await b.setMembership(true);

            const expectedDiscount = basePrice * 1000n / 10000n; // 1000 basis points (10%) for member
            const expectedPrice = basePrice - expectedDiscount;

            expect(await b.calculatePrice(basePrice, daysUntilEvent, customerAge)).to.equal(expectedPrice);
        });
    });
});
