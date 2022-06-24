/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
/* global OV */

const {ElGamalMultiRecipientPublicKey} = require("crypto-primitives-ts/lib/cjs/elgamal/elgamal_multi_recipient_public_key");
const {GqGroup} = require("crypto-primitives-ts/lib/cjs/math/gq_group");
const {ImmutableBigInteger} = require("crypto-primitives-ts/lib/cjs/immutable_big_integer");
const {deserializeElGamalMultiRecipientPublicKey, deserializeGqGroup} = require("../model/primitives-deserializer");
const {GqElement} = require("crypto-primitives-ts/lib/cjs/math/gq_element");
const {GroupVector} = require("crypto-primitives-ts/lib/cjs/group_vector");

module.exports = (function () {
	'use strict';

	/**
	 * Computes the primitives parameters.
	 *
	 * @param {string} tokenResponse, the JSON containing the serialized parameters.
	 * @returns {PrimitivesParams}, the primitives params object.
	 */
	function parsePrimitivesParams(tokenResponse) {
		const votingClientPublicKeys = tokenResponse.votingClientPublicKeys;

		// Encryption group, we assume the signature has been checked and verified
		const encryptionParameters = deserializeGqGroup(votingClientPublicKeys.encryptionParameters);

		// Election public key
		const electionPublicKey = deserializeElGamalMultiRecipientPublicKey(
			votingClientPublicKeys.electionPublicKey,
			encryptionParameters
		);

		// Choice return codes encryption public key
		const choiceReturnCodesEncryptionPublicKey = deserializeElGamalMultiRecipientPublicKey(
			votingClientPublicKeys.choiceReturnCodesEncryptionPublicKey,
			encryptionParameters
		);

		// Encoded voting options
		const encodedVotingOptionsList = tokenResponse.verificationCard.encodedVotingOptions
			.map(encodedVotingOptionString => {
				const encodedVotingOption = ImmutableBigInteger.fromNumber(parseInt(encodedVotingOptionString, 10));
				return GqElement.fromValue(encodedVotingOption, encryptionParameters);
			});
		const encodedVotingOptions = GroupVector.from(encodedVotingOptionsList);


		/**
		 * @typedef {object} PrimitivesParams
		 * @property {ElGamalMultiRecipientPublicKey} electionPublicKey electionPublicKey, the election public key.
		 * @property {ElGamalMultiRecipientPublicKey} choiceReturnCodesEncryptionPublicKey choiceReturnCodesEncryptionPublicKey, the CCR encryption public key.
		 * @property {GqGroup} encryptionGroup encryptionGroup, the encryption group.
		 * @property {GroupVector<GqElement>} encodedVotingOptions encodedVotingOptions, the ballot encoded voting options.
		 * @property {string[]} actualVotingOptions actualVotingOptions, the ballot actual voting options.
		 * @property {string[]} correctnessInformationSelections ciSelections, the correctness information for selections.
		 * @property {string[]} correctnessInformationVotingOptions ciVotingOptions, the correctness information for voting options.
		 */
		return {
			electionPublicKey: electionPublicKey,
			choiceReturnCodesEncryptionPublicKey: choiceReturnCodesEncryptionPublicKey,
			encryptionGroup: encryptionParameters,
			encodedVotingOptions: encodedVotingOptions,
			actualVotingOptions: tokenResponse.verificationCard.actualVotingOptions,
			correctnessInformationSelections: tokenResponse.verificationCard.ciSelections,
			correctnessInformationVotingOptions: tokenResponse.verificationCard.ciVotingOptions
		};
	}

	return {
		parsePrimitivesParams: parsePrimitivesParams
	}
})();
