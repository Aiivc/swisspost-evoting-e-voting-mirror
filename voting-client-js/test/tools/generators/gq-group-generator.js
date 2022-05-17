/*
 * Copyright 2022 by Swiss Post, Information Technology
 */

/* jshint node:true */
'use strict';

const {ImmutableBigInteger} = require("crypto-primitives-ts/lib/cjs/immutable_big_integer");
const {checkArgument} = require("crypto-primitives-ts/lib/cjs/validation/preconditions");
const {RandomService} = require("crypto-primitives-ts/lib/cjs/math/random_service");
const {GqElement} = require("crypto-primitives-ts/lib/cjs/math/gq_element");

module.exports = function (gqGroup) {
    const MAX_GROUP_SIZE = ImmutableBigInteger.fromNumber(1000);
    const random = new RandomService();
    const groupMembers = getMembers();

    function genRandomMembers(count) {
        checkArgument(count <= groupMembers.length, "It would take too much time to generate as many members.");

        const randomIndexes = new Set();

        while (randomIndexes.size < count) {
            randomIndexes.add(random.nextInt(groupMembers.length));
        }

        return Array.from(randomIndexes).map(index => groupMembers[index]);
    }

    function genRandomGqElements(count) {
        return genRandomMembers(count).map(groupMember => GqElement.fromValue(groupMember, gqGroup));
    }

    function getMembers() {
        const members = new Map(integersModP().map(bigInteger => {
            const member = bigInteger.modPow(ImmutableBigInteger.fromNumber(2), gqGroup.p);
            return [member.intValue(), member];
        }));

        return Array.from(members.values()).filter(bigInteger => !bigInteger.equals(ImmutableBigInteger.ZERO));
    }

    function integersModP() {
        const length = Math.min(gqGroup.p.intValue(), MAX_GROUP_SIZE.intValue());
        return Array.from({length}, (_, i) => ImmutableBigInteger.fromNumber(i + 1));
    }

    return {
        genRandomMembers,
        genRandomGqElements,
    };

};
