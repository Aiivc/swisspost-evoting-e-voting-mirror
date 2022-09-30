/*
 * (c) Copyright 2022 Swiss Post Ltd
 */

const {ImmutableArray} = require("crypto-primitives-ts/lib/cjs/immutable_array");
const {checkNotNull, checkArgument} = require("crypto-primitives-ts/lib/cjs/validation/preconditions");
const {HashService} = require("crypto-primitives-ts/lib/cjs/hashing/hash_service");
const {SymmetricEncryptionAlgorithm} = require("crypto-primitives-ts/lib/cjs/symmetric/symmetric_encryption_algorithm");
const {SymmetricService} = require("crypto-primitives-ts/lib/cjs/symmetric/symmetric_service");
const {ImmutableUint8Array} = require("crypto-primitives-ts/lib/cjs/immutable_uint8Array");
const {byteArrayToInteger, stringToByteArray} = require("crypto-primitives-ts/lib/cjs/conversions");
const {ZqElement} = require("crypto-primitives-ts/lib/cjs/math/zq_element");
const {ZqGroup} = require("crypto-primitives-ts/lib/cjs/math/zq_group");
const {Argon2Service} = require("crypto-primitives-ts/lib/cjs/hashing/argon2_service");
const {validateActualVotingOptions} = require("../parsers/primitives-params")


module.exports = (function () {
	'use strict';

	const l_SVK = 24;

	/**
	 * @typedef {object} GetKeyContext
	 * @property {string} electionEventId ee, the identifier of the election event.
	 * @property {string} verificationCardSetId vcs, the identifier of the verification card set.
	 * @property {ElGamalMultiRecipientPublicKey} electionPublicKey EL_pk, the election public key.
	 * @property {ElGamalMultiRecipientPublicKey} choiceReturnCodesEncryptionPublicKey pk_CCR, the Choice Return Codes encryption public key.
	 * @property {GroupVector<GqElement>} encodedVotingOptions p_tilde, the encoded voting options.
	 * @property {string[]} actualVotingOptions v_tilde, the actual voting options.
	 * @property {string[]} correctnessInformationSelections ciSelections, the correctness information for selections.
	 * @property {string[]} correctnessInformationVotingOptions ciVotingOptions, the correctness information for voting options.
	 * @property {GqGroup} encryptionGroup, the encryption parameters context.
	 */

	/**
	 * Retrieves the verification card secret key from the verification card keystore.
	 *
	 * @param {string} startVotingKey SVK_id, the start voting key.
	 * @param {string} verificationCardKeystore VCks_id, the verification card keystore.
	 * @param {string} verificationCardId vc_id, the identifier of the verification card.
	 * @param {GetKeyContext} context, the getKey context.
	 * @return {ZqElement} k_id, the verification card secret key.
	 */
	async function getKey(
		startVotingKey,
		verificationCardKeystore,
		verificationCardId,
		context
	) {
		checkNotNull(context);
		const encryptionGroup = checkNotNull(context.encryptionGroup);
		const p = encryptionGroup.p;
		const q = encryptionGroup.q;
		const g = encryptionGroup.generator.value;
		const ee = checkNotNull(context.electionEventId);
		const vcs = checkNotNull(context.verificationCardSetId);
		const EL_pk = checkNotNull(context.electionPublicKey);
		const pk_CCR = checkNotNull(context.choiceReturnCodesEncryptionPublicKey);
		const p_tilde = checkNotNull(context.encodedVotingOptions);
		const v_tilde = checkNotNull(context.actualVotingOptions);
		const ciSelections = checkNotNull(context.correctnessInformationSelections);
		const ciVotingOptions = checkNotNull(context.correctnessInformationVotingOptions);

		const SVK_id = checkNotNull(startVotingKey);
		const VCks_id = checkNotNull(verificationCardKeystore);
		const vc_id = checkNotNull(verificationCardId);

		// Checks.
		checkArgument(EL_pk.group.hasSameOrderAs(pk_CCR.group), "The election public key and the choice return codes encryption public key" +
			" must have the same group order.");
		checkArgument(EL_pk.group.hasSameOrderAs(p_tilde.group), "The election public key and the encoded voting options" +
			" must have the same group order.");
		checkArgument(p_tilde.size === v_tilde.length, "The encoded voting options and the actual voting options must have the same size.");
		validateActualVotingOptions(v_tilde);
		checkArgument(ciVotingOptions.length === v_tilde.length, "The correctness information voting options and the actual voting options" +
			" must have the same size.");
		checkArgument(SVK_id.length === l_SVK, "The start voting key must have exactly l_SVK characters. [l_SVK: %s]", l_SVK);

		const hashService = new HashService();
		const symmetricService = new SymmetricService();
		const nonceLength = SymmetricEncryptionAlgorithm.AES256_GCM_NOPADDING().nonceLength;
		const argon2Service = new Argon2Service({m: 14, p: 1, i: 2});
		const saltLength = 16;

		const h_aux = ImmutableArray.of(
			"Context", p, q, g, ee, vcs, "ELpk", ...EL_pk.stream().map(e => e.value),
			"pkCCR", ...pk_CCR.stream().map(e => e.value), "EncodedVotingOptions", ...p_tilde.elements.map(e => e.value),
			"VotingOptions", ...v_tilde,
			"ciSelections", ...ciSelections,
			"ciVotingOptions", ...ciVotingOptions);
		const i_aux = Buffer.from(hashService.recursiveHash(h_aux).value()).toString('base64');

		const VCks_id_combined = Uint8Array.from(Buffer.from(VCks_id, 'base64'));

		const length = VCks_id_combined.byteLength;
		const split_ciphertext = length - (nonceLength + saltLength);
		const split_nonce = split_ciphertext + nonceLength;
		const VCks_id_ciphertext = ImmutableUint8Array.from(VCks_id_combined.subarray(0, split_ciphertext));
		const VCks_id_nonce = ImmutableUint8Array.from(VCks_id_combined.subarray(split_ciphertext, split_nonce));
		const VCks_id_salt = ImmutableUint8Array.from(VCks_id_combined.subarray(split_nonce, length));

		const dSVK_id = await argon2Service.getArgon2id(stringToByteArray(SVK_id), VCks_id_salt);

		const KSkey_id = hashService.recursiveHash("VerificationCardKeystore", ee, vcs, vc_id, dSVK_id);

		const k_id_bytes = await symmetricService.getPlaintextSymmetric(KSkey_id, VCks_id_ciphertext, VCks_id_nonce, [i_aux]);

		const k_id = byteArrayToInteger(k_id_bytes);

		return ZqElement.create(k_id, ZqGroup.sameOrderAs(encryptionGroup));
	}

	return {
		getKey: getKey
	}
})();
