/*
 * (c) Copyright 2023 Swiss Post Ltd
 */

const {HashService} = require("crypto-primitives-ts/lib/cjs/hashing/hash_service");
const {stringToByteArray} = require("crypto-primitives-ts/lib/cjs/conversions");
const {Argon2Service} = require("crypto-primitives-ts/lib/cjs/hashing/argon2_service");
const {Argon2Profile} = require("crypto-primitives-ts/lib/cjs/hashing/argon2_profile");
const {validateUUID, validateBase32StringWithoutPadding} = require("../validations/validations");
const {Base16Service} = require("crypto-primitives-ts/lib/cjs/math/base16_service");
const {cutToBitLength} = require("crypto-primitives-ts/lib/cjs/arrays");

module.exports = (function () {
	'use strict';

	const CHARACTER_LENGTH_OF_START_VOTING_KEY = 24;

	/**
	 * Derives a voter's identifier credentialId from the Start Voting Key SVK_id.
	 *
	 * @param {string} electionEventId, ee the election event id.
	 * @param {string} startVotingKey, SVK_id the start voting key.
	 * @return {Promise<string>} credentialId, the derived credentialId.
	 */
	async function deriveCredentialId(
		electionEventId,
		startVotingKey
	) {
		const l_SVK = CHARACTER_LENGTH_OF_START_VOTING_KEY;
		const SVK_id = validateBase32StringWithoutPadding(startVotingKey, l_SVK);
		const ee = validateUUID(electionEventId);

		const hashService = new HashService();
		const base16Service = new Base16Service();
		const argon2Service = new Argon2Service(Argon2Profile.LESS_MEMORY);

		const securityLevel = 128;
		const salt = cutToBitLength(hashService.recursiveHash(ee, 'credentialId'), securityLevel);

		const bCredentialId = await argon2Service.getArgon2id(stringToByteArray(SVK_id), salt);

		return base16Service.base16Encode(cutToBitLength(bCredentialId, securityLevel).value());
	}

	return {
		deriveCredentialId: deriveCredentialId
	}
})();
