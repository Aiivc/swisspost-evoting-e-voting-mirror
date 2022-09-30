/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

const {ElGamalMultiRecipientCiphertext} = require("crypto-primitives-ts/lib/cjs/elgamal/elgamal_multi_recipient_ciphertext");
const {ElGamalMultiRecipientMessage} = require("crypto-primitives-ts/lib/cjs/elgamal/elgamal_multi_recipient_message");
const {ElGamalMultiRecipientPublicKey} = require("crypto-primitives-ts/lib/cjs/elgamal/elgamal_multi_recipient_public_key");
const {GroupVector} = require("crypto-primitives-ts/lib/cjs/group_vector");
const {GqElement} = require("crypto-primitives-ts/lib/cjs/math/gq_element");
const {RandomService} = require("crypto-primitives-ts/lib/cjs/math/random_service");
const {ZeroKnowledgeProofService} = require("crypto-primitives-ts/lib/cjs/zeroknowledgeproofs/zero_knowledge_proof_service");
const {ZqElement} = require("crypto-primitives-ts/lib/cjs/math/zq_element");
const {ZqGroup} = require("crypto-primitives-ts/lib/cjs/math/zq_group");
const {checkArgument, checkNotNull} = require("crypto-primitives-ts/lib/cjs/validation/preconditions");
const {integerToString} = require("crypto-primitives-ts/lib/cjs/conversions");
const {validateActualVotingOptions} = require("../parsers/primitives-params")

module.exports = (function () {
	'use strict';

	// Maximum value of selectable voting options
	const phi = 120;

	/**
	 * @typedef {object} CreateVoteContext
	 * @property {string} electionEventId, ee the election event id.
	 * @property {GroupVector<GqElement>} encodedVotingOptions, p_tilde the encoded voting options.
	 * @property {string[]} actualVotingOptions, v_tilde the actual voting options.
	 */

	/**
	 * Implements the CreateVote algorithm described in the cryptographic protocol.
	 *
	 * @param {CreateVoteContext} context, the createVote context.
	 * @param {string} verificationCardId, vc_id the verification card id.
	 * @param {GqElement[]} selectedEncodedVotingOptions, p_hat_id the voter's selected encoded voting options.
	 * @param {GroupVector<GqElement>} encodedWriteIns, w_id the vector of encoded write-ins.
	 * @param {ElGamalMultiRecipientPublicKey} electionPublicKey, EL_pk the election public key.
	 * @param {ElGamalMultiRecipientPublicKey} choiceReturnCodesEncryptionPublicKey, pk_CCR the choice return codes encryption public key.
	 * @param {ZqElement} verificationCardSecretKey, k_id the verification card secret key.
	 * @returns {Vote}, the vote object.
	 */
	function createVote(
		context,
		verificationCardId,
		selectedEncodedVotingOptions,
		encodedWriteIns,
		electionPublicKey,
		choiceReturnCodesEncryptionPublicKey,
		verificationCardSecretKey,
	) {
		checkNotNull(context);
		const ee = checkNotNull(context.electionEventId);
		const p_tilde = checkNotNull(context.encodedVotingOptions);
		const v_tilde = checkNotNull(context.actualVotingOptions);
		const vc_id = checkNotNull(verificationCardId);
		const p_hat_id = checkNotNull(selectedEncodedVotingOptions);
		const w_id = checkNotNull(encodedWriteIns);
		const EL_pk = checkNotNull(electionPublicKey);
		const pk_CCR = checkNotNull(choiceReturnCodesEncryptionPublicKey);
		const k_id = checkNotNull(verificationCardSecretKey);

		const randomService = new RandomService();
		const zeroKnowledgeProofService = new ZeroKnowledgeProofService();
		const encryptionGroup = EL_pk.group;
		const q = encryptionGroup.q;
		const psi = p_hat_id.length;
		const delta_hat = encodedWriteIns.size + 1;
		const delta = EL_pk.size;

		// Checks.
		checkArgument(p_tilde.size === v_tilde.length, "The encoded voting options and the actual voting options must have the same size.");
		validateActualVotingOptions(v_tilde);
		p_hat_id.forEach(p_hat_id_i => checkArgument(EL_pk.group.hasSameOrderAs(p_hat_id_i.group),
			"The election public key and the selected encoded voting options must have the same group order."));
		checkArgument(EL_pk.group.hasSameOrderAs(pk_CCR.group), "The election public key and the choice return codes" +
			" encryption public key must have the same group.");
		checkArgument(EL_pk.group.hasSameOrderAs(k_id.group), "The election public key and the verification card secret key" +
			" must have the same group order.");
		checkArgument(EL_pk.group.hasSameOrderAs(p_tilde.group), "The election public key and the encoded voting options" +
			" must have the same group order.");

		// Requires.
		checkArgument(new Set(p_hat_id).size === p_hat_id.length, "The voter cannot select the same option twice.");
		checkArgument(0 < psi && psi <= phi, "The number of selectable voting options must be greater than" +
			" zero and less than or equal to the maximum value of voting options.");
		checkArgument(0 < delta_hat && delta_hat <= delta, "The number of encoded write-ins must be smaller than" +
			" the number of election public key elements.");

		// Operation.
		const identity = encryptionGroup.identity;
		const reducer = (product, currentValue) => product.multiply(currentValue);
		const rho = p_hat_id.reduce(reducer, identity);

		const r_value = randomService.genRandomInteger(q);
		const r = ZqElement.create(r_value, ZqGroup.sameOrderAs(encryptionGroup));

		const E1 = ElGamalMultiRecipientCiphertext.getCiphertext(new ElGamalMultiRecipientMessage([rho, ...w_id.elements]), r, EL_pk);

		const pCC_id_vector = [];
		for (let i = 0; i < psi; i++) {
			pCC_id_vector[i] = p_hat_id[i].exponentiate(k_id);
		}

		const pCC_id = new ElGamalMultiRecipientMessage(pCC_id_vector);

		const r_prime_value = randomService.genRandomInteger(q);
		const r_prime = ZqElement.create(r_prime_value, ZqGroup.sameOrderAs(encryptionGroup));

		const E2 = ElGamalMultiRecipientCiphertext.getCiphertext(pCC_id, r_prime, pk_CCR);

		const E1_tilde = ElGamalMultiRecipientCiphertext.create(E1.gamma, [E1.get(0)]).getCiphertextExponentiation(k_id);

		const E2_tilde_phis = E2.phis.elements.reduce(reducer, identity);
		const E2_tilde = ElGamalMultiRecipientCiphertext.create(E2.gamma, [E2_tilde_phis]);

		const K_id = encryptionGroup.generator.exponentiate(k_id);

		const EL_pk_toString = EL_pk.stream().map(EL_pk_i => integerToString(EL_pk_i.value));
		const phi_1_toString = E1.stream().slice(1, E1.size + 1).map(phi_1_i => integerToString(phi_1_i.value));
		const p_tilde_toString = p_tilde.elements.map(p_tilde_i => integerToString(p_tilde_i.value));
		const i_aux = ["CreateVote", ee, vc_id, ...EL_pk_toString, ...phi_1_toString,
			"EncodedVotingOptions", ...p_tilde_toString,
			"VotingOptions", ...v_tilde];

		const bases = GroupVector.of(encryptionGroup.generator, E1.gamma, E1.get(0));
		const gamma_1_k_id = E1_tilde.gamma;
		const phi_1_0_k_id = E1_tilde.get(0);
		const exponentiations = GroupVector.of(K_id, gamma_1_k_id, phi_1_0_k_id);
		const pi_Exp = zeroKnowledgeProofService.genExponentiationProof(bases, k_id, exponentiations, i_aux);

		const pk_CCR_tilde = pk_CCR.stream().slice(0, psi).reduce(reducer, identity);

		const randomness = GroupVector.of(r.multiply(k_id), r_prime);
		const pi_EqEnc = zeroKnowledgeProofService.genPlaintextEqualityProof(E1_tilde, E2_tilde, EL_pk.get(0), pk_CCR_tilde, randomness, i_aux);

		/**
		 * @typedef {object} Vote.
		 * @property {ElGamalMultiRecipientCiphertext} encryptedVote, E1 The encrypted vote.
		 * @property {ElGamalMultiRecipientCiphertext} encryptedPartialChoiceReturnCodes, E2 The encrypted partial Choice Return Codes.
		 * @property {ElGamalMultiRecipientCiphertext} exponentiatedEncryptedVote, E1_tilde The exponentiated encrypted vote.
		 * @property {ExponentiationProof} exponentiationProof, pi_Exp The exponentiation proof.
		 * @property {PlaintextEqualityProof} plaintextEqualityProof, pi_EqEnc The plaintext equality proof.
		 */
		return {
			encryptedVote: E1,
			encryptedPartialChoiceReturnCodes: E2,
			exponentiatedEncryptedVote: E1_tilde,
			exponentiationProof: pi_Exp,
			plaintextEqualityProof: pi_EqEnc
		};
	}

	return {
		createVote: createVote
	}
})();
