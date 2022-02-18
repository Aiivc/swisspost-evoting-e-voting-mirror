/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
/* global OV */

const jsrsasign = require('jsrsasign');
const codec = require('cryptolib-js/src/codec');
const {byteArrayToInteger} = require("crypto-primitives-ts/lib/cjs/conversions");
const {ElGamalMultiRecipientPublicKey} = require("crypto-primitives-ts/lib/cjs/elgamal/elgamal_multi_recipient_public_key");
const {GqElement} = require("crypto-primitives-ts/lib/cjs/math/gq_element");
const {GqGroup} = require("crypto-primitives-ts/lib/cjs/math/gq_group");
const {ImmutableBigInteger} = require("crypto-primitives-ts/lib/cjs/immutable_big_integer");
const {ImmutableUint8Array} = require("crypto-primitives-ts/lib/cjs/immutable_uint8Array");
const {ZqElement} = require("crypto-primitives-ts/lib/cjs/math/zq_element");
const {ZqGroup} = require("crypto-primitives-ts/lib/cjs/math/zq_group");

module.exports = (function () {
	'use strict';

	/**
	 * Computes the primitives parameters.
	 *
	 * @param {string} tokenResponse, the JSON containing the serialized parameters.
	 * @param {string} keystoreSymmetricEncryptionKey, the password to load the Extended key store.
	 * @returns {PrimitivesParams}, the primitives params object.
	 */
	function parsePrimitivesParams(tokenResponse, keystoreSymmetricEncryptionKey) {
		// Encryption group, we assume the signature has been checked and verified
		const ballotBox = jsrsasign.jws.JWS.parse(tokenResponse.ballotBox.signature).payloadObj.objectToSign;

		const p = ImmutableBigInteger.fromString(ballotBox.encryptionParameters.p);
		const q = ImmutableBigInteger.fromString(ballotBox.encryptionParameters.q);
		const g = ImmutableBigInteger.fromString(ballotBox.encryptionParameters.g);
		const encryptionParameters = new GqGroup(p, q, g);

		// Election public key
		const electionPublicKeyFromSignature = jsrsasign.jws.JWS.parse(tokenResponse.ballotBox.electionPublicKey.signature).payloadObj.objectToSign;
		const serializedElectionEncryptionKey = codec.utf8Decode(codec.base64Decode(electionPublicKeyFromSignature.publicKey));
		const electionElGamalMultiRecipientPublicKey = jsonToElGamalMultiRecipientPublicKey(serializedElectionEncryptionKey, encryptionParameters);

		// Choice Return Codes encryption public key
		const verificationCardSet = tokenResponse.verificationCardSet.data
			? tokenResponse.verificationCardSet.data
			: tokenResponse.verificationCardSet;

		const serializedChoiceReturnCodesEncryptionKey = codec.utf8Decode(codec.base64Decode(verificationCardSet.choicesCodesEncryptionPublicKey));
		const choiceReturnCodesElGamalMultiRecipientPublicKey = jsonToElGamalMultiRecipientPublicKey(serializedChoiceReturnCodesEncryptionKey,
			encryptionParameters);

		// Verification card public key
		const verificationCardKeyFromSignature = JSON.parse(
			codec.utf8Decode(codec.base64Decode(tokenResponse.verificationCard.signedVerificationPublicKey))
		);
		const serializedVerificationCardKey = codec.utf8Decode(codec.base64Decode(verificationCardKeyFromSignature.publicKey));
		const verificationCardElGamalMultiRecipientPublicKey = jsonToElGamalMultiRecipientPublicKey(serializedVerificationCardKey,
			encryptionParameters);

		// Verification card secret key
		const parsedVerificationCard = OV.parseVerificationCard(
			tokenResponse.verificationCard.verificationCardKeystore,
			keystoreSymmetricEncryptionKey
		);
		const verificationCardSecretKey = ZqElement.create(
			ImmutableBigInteger.fromString(parsedVerificationCard.toString()),
			ZqGroup.sameOrderAs(encryptionParameters)
		);

		/**
		 * @typedef {object} PrimitivesParams
		 * @property {ElGamalMultiRecipientPublicKey} electionPublicKey, the election public key
		 * @property {ElGamalMultiRecipientPublicKey} choiceReturnCodesEncryptionPublicKey, the choice return codes encryption public key
		 * @property {GqElement} verificationCardPublicKey, the verification card public key
		 * @property {ZqElement} verificationCardSecretKey, the verification card secret key
		 * @property {GqGroup} encryptionGroup, the encryption group
		 */
		return {
			electionPublicKey: electionElGamalMultiRecipientPublicKey,
			choiceReturnCodesEncryptionPublicKey: choiceReturnCodesElGamalMultiRecipientPublicKey,
			verificationCardPublicKey: verificationCardElGamalMultiRecipientPublicKey.get(0),
			verificationCardSecretKey: verificationCardSecretKey,
			encryptionGroup: encryptionParameters
		};
	}

	function jsonToElGamalMultiRecipientPublicKey(json, group) {
		const parsed = JSON.parse(json).publicKey;

		const elements = parsed.elements.map(value => {
			const immutableValue = byteArrayToInteger(ImmutableUint8Array.from(codec.base64Decode(value)));
			return GqElement.fromValue(immutableValue, group);
		});

		return new ElGamalMultiRecipientPublicKey(elements);
	}

	return parsePrimitivesParams;
})();
