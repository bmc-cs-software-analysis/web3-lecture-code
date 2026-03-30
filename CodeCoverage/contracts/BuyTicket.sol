// SPDX-License-Identifier: UNLICENSED
pragma solidity ^0.8.28;

contract BuyTicket {

    event MembershipChange(address member, bool status);

    uint256 public maxDiscount;
    mapping(address => bool) public isMember;

    constructor(uint256 _maxDiscount) payable {
        maxDiscount = _maxDiscount;
    }

    function setMembership(bool status) public {
        isMember[msg.sender] = status;
        emit MembershipChange(msg.sender, status);
    }

    /**
     * Calculates discount based on customer age and number of days until event
     * @param basePrice Base price of the ticket in wei without any discount
     * @param daysUntilEvent Number of days remaining until the event day
     * @param customerAge Age of the customer
     * @return ticket price in wei discounted based on number of days remaining and potential age and membership discount
     */

    function calculatePrice(uint256 basePrice, uint8 daysUntilEvent, uint8 customerAge) public view returns (uint256) {

        uint256 discount = basePrice * uint256(daysUntilEvent) / maxDiscount; // BUG 1: potential divide-by-zero

        if (isMember[msg.sender]) discount += basePrice / 10;

        if (customerAge >= 65 || customerAge < 18) {
            discount += basePrice * uint256(customerAge - 65) / maxDiscount; // BUG 2: customerAge < 18 causes underflow
        }

        return basePrice - discount;
    }

}
