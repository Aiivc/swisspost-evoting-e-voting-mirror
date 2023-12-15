/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */


import {getPsi} from "../../preliminaries/voting-options/encoding/get-psi.algorithm";
import {GqGroup} from "crypto-primitives-ts/lib/esm/math/gq_group";
import {ZqGroup} from "crypto-primitives-ts/lib/esm/math/zq_group";
import {GqElement} from "crypto-primitives-ts/lib/esm/math/gq_element";
import {ZqElement} from "crypto-primitives-ts/lib/esm/math/zq_element";
import {getDeltaHat} from "../../preliminaries/voting-options/encoding/get-delta-hat.algorithm";
import {GroupVector} from "crypto-primitives-ts/lib/esm/group_vector";
import {RandomService} from "crypto-primitives-ts/lib/esm/math/random_service";
import {EncodeWriteIns} from "../../preliminaries/write-ins/encode-write-ins.algorithm";
import {getHashContext} from "../../preliminaries/voting-options/encoding/get-hash-context.algorithm";
import {PrimeGqElement} from "crypto-primitives-ts/lib/esm/math/prime_gq_element";
import {integerToString} from "crypto-primitives-ts/lib/esm/conversions";
import {PrimesMappingTable} from "../../../domain/election/primes-mapping-table";
import {ExponentiationProof} from "crypto-primitives-ts/lib/esm/zeroknowledgeproofs/exponentiation_proof";
import {ImmutableBigInteger} from "crypto-primitives-ts/lib/esm/immutable_big_integer";
import {PlaintextEqualityProof} from "crypto-primitives-ts/lib/esm/zeroknowledgeproofs/plaintext_equality_proof";
import {CreateVoteContext, Vote} from "./create-vote.types";
import {getEncodedVotingOptions} from "../../preliminaries/voting-options/encoding/get-encoded-voting-options.algorithm";
import {getCorrectnessInformation} from "../../preliminaries/voting-options/encoding/get-correctness-information.algorithm";
import {ZeroKnowledgeProofService} from "crypto-primitives-ts/lib/esm/zeroknowledgeproofs/zero_knowledge_proof_service";
import {checkArgument, checkNotNull} from "crypto-primitives-ts/lib/esm/validation/preconditions";
import {ElGamalMultiRecipientMessage} from "crypto-primitives-ts/lib/esm/elgamal/elgamal_multi_recipient_message";
import {getBlankCorrectnessInformation} from "../../preliminaries/voting-options/encoding/get-blank-correctness-information.algorithm";
import {ElGamalMultiRecipientPublicKey} from "crypto-primitives-ts/lib/esm/elgamal/elgamal_multi_recipient_public_key";
import {ElGamalMultiRecipientCiphertext} from "crypto-primitives-ts/lib/esm/elgamal/elgamal_multi_recipient_ciphertext";
import {validateActualVotingOption, validateUUID} from "../../../domain/validations/validations";
import {MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS} from "../../../domain/voting-options-constants";

const phi: number = MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS;

/**
 * Implements the CreateVote algorithm described in the cryptographic protocol.
 *
 * @param {CreateVoteContext} context - the createVote context.
 * @param {string} verificationCardId - vc_id, the verification card id.
 * @param {string[]} selectedActualVotingOptions - v_id_hat, the vector of selected actual voting options.
 * @param {string[]} selectedWriteIns - s_id_hat, the vector of selected write-ins.
 * @param {ElGamalMultiRecipientPublicKey} electionPublicKey - EL_pk, the election public key.
 * @param {ElGamalMultiRecipientPublicKey} choiceReturnCodesEncryptionPublicKey - pk_CCR, the choice return codes encryption public key.
 * @param {ZqElement} verificationCardSecretKey - k_id, the verification card secret key.
 * @returns {Vote} - the vote object.
 */
export function createVote(
	context: CreateVoteContext,
	verificationCardId: string,
	selectedActualVotingOptions: string[],
	selectedWriteIns: string[],
	electionPublicKey: ElGamalMultiRecipientPublicKey,
	choiceReturnCodesEncryptionPublicKey: ElGamalMultiRecipientPublicKey,
	verificationCardSecretKey: ZqElement
): Vote {
	// Context
	checkNotNull(context);
	const p_q_g: GqGroup = checkNotNull(context.encryptionGroup);
	const ee: string = validateUUID(context.electionEventId);
	const vcs: string = validateUUID(context.verificationCardSetId);
	const pTable: PrimesMappingTable = checkNotNull(context.primesMappingTable);
	const psi: number = getPsi(pTable);
	const delta_hat: number = getDeltaHat(pTable);

	// Input
	const vc_id: string = validateUUID(verificationCardId);
	const v_id_hat = checkNotNull(selectedActualVotingOptions);
	v_id_hat.forEach(v_i_hat => validateActualVotingOption(v_i_hat));
	const s_id_hat = checkNotNull(selectedWriteIns);
	const EL_pk: ElGamalMultiRecipientPublicKey = checkNotNull(electionPublicKey);
	const pk_CCR: ElGamalMultiRecipientPublicKey = checkNotNull(choiceReturnCodesEncryptionPublicKey);
	const k_id: ZqElement = checkNotNull(verificationCardSecretKey);

	const randomService: RandomService = new RandomService();
	const zeroKnowledgeProofService: ZeroKnowledgeProofService = new ZeroKnowledgeProofService();
	const q: ImmutableBigInteger = p_q_g.q;
	const delta: number = EL_pk.size;

	// Cross-checks.
	const pTable_v_vector: string[] = pTable.pTable.elements.map(entry => entry.actualVotingOption);
	checkArgument(v_id_hat.every(elem => pTable_v_vector.includes(elem)),
		"The primes mapping table's actual voting options must contains all the selected actual voting options.");
	checkArgument(p_q_g.equals(EL_pk.group),
		"The encryption group of the context must equal the encryption group of the election public key.");
	checkArgument(p_q_g.equals(pk_CCR.group),
		"The encryption group of the context must equal the encryption group of the choice return codes encryption public key.");
	checkArgument(p_q_g.hasSameOrderAs(k_id.group),
		"The encryption group of the context must equal the order of the verification card secret key.");
	checkArgument(v_id_hat.length === psi, "The number of selected actual voting options must be equal to psi.")

	// Requires.
	checkArgument(psi <= phi,
		"The number of selectable voting options must be less than or equal to the maximum value of voting options.");
	checkArgument(delta_hat <= delta,
		"The number of encoded write-ins + 1 must be smaller than or equal to the number of election public key elements.");
	checkArgument(JSON.stringify(getBlankCorrectnessInformation(pTable)) === JSON.stringify(getCorrectnessInformation(pTable, v_id_hat)),
		"A decrypted vote contains an invalid combination of voting options.");

	// Operation.
	const p_id_hat: GroupVector<PrimeGqElement, GqGroup> = getEncodedVotingOptions(pTable, v_id_hat);

	const w_id: GroupVector<GqElement, GqGroup> = EncodeWriteIns({encryptionGroup: p_q_g}, s_id_hat, delta_hat);

	const identity: GqElement = p_q_g.identity;
	const reducer = (product: GqElement, currentValue: PrimeGqElement | GqElement) => product.multiply(currentValue);
	const rho: GqElement = p_id_hat.elements.reduce(reducer, identity);

	const r_value: ImmutableBigInteger = randomService.genRandomInteger(q);
	const r: ZqElement = ZqElement.create(r_value, ZqGroup.sameOrderAs(p_q_g));

	const E1: ElGamalMultiRecipientCiphertext = ElGamalMultiRecipientCiphertext.getCiphertext(new ElGamalMultiRecipientMessage([rho, ...w_id.elements]), r, EL_pk);

	const pCC_id_vector: GqElement[] = [];
	for (let i = 0; i < psi; i++) {
		pCC_id_vector[i] = p_id_hat.elements[i].exponentiate(k_id);
	}

	const pCC_id: ElGamalMultiRecipientMessage = new ElGamalMultiRecipientMessage(pCC_id_vector);

	const r_prime_value: ImmutableBigInteger = randomService.genRandomInteger(q);
	const r_prime: ZqElement = ZqElement.create(r_prime_value, ZqGroup.sameOrderAs(p_q_g));

	const E2: ElGamalMultiRecipientCiphertext = ElGamalMultiRecipientCiphertext.getCiphertext(pCC_id, r_prime, pk_CCR);

	const E1_tilde: ElGamalMultiRecipientCiphertext = ElGamalMultiRecipientCiphertext.create(E1.gamma, [E1.get(0)]).getCiphertextExponentiation(k_id);

	const E2_tilde_phis_product: GqElement = E2.phis.elements.reduce(reducer, identity);
	const E2_tilde: ElGamalMultiRecipientCiphertext = ElGamalMultiRecipientCiphertext.create(E2.gamma, [E2_tilde_phis_product]);

	const K_id: GqElement = p_q_g.generator.exponentiate(k_id);

	const i_aux: string[] = ["CreateVote", vc_id, getHashContext(p_q_g, ee, vcs, pTable, EL_pk, pk_CCR),
		integerToString(E1.gamma.value), ...E1.phis.elements.map(phi_1_i => integerToString(phi_1_i.value)),
		integerToString(E2.gamma.value), ...E2.phis.elements.map(phi_2_i => integerToString(phi_2_i.value))];

	const bases: GroupVector<GqElement, GqGroup> = GroupVector.of(p_q_g.generator, E1.gamma, E1.get(0));
	const gamma_1_k_id: GqElement = E1_tilde.gamma;
	const phi_1_0_k_id: GqElement = E1_tilde.get(0);
	const exponentiations: GroupVector<GqElement, GqGroup> = GroupVector.of(K_id, gamma_1_k_id, phi_1_0_k_id);
	const pi_Exp: ExponentiationProof = zeroKnowledgeProofService.genExponentiationProof(bases, k_id, exponentiations, i_aux);

	const pk_CCR_tilde: GqElement = pk_CCR.stream().slice(0, psi).reduce(reducer, identity);

	const randomness: GroupVector<ZqElement, ZqGroup> = GroupVector.of(r.multiply(k_id), r_prime);
	const pi_EqEnc: PlaintextEqualityProof = zeroKnowledgeProofService.genPlaintextEqualityProof(E1_tilde, E2_tilde, EL_pk.get(0), pk_CCR_tilde, randomness, i_aux);

	return {
		encryptedVote: E1,
		encryptedPartialChoiceReturnCodes: E2,
		exponentiatedEncryptedVote: E1_tilde,
		exponentiationProof: pi_Exp,
		plaintextEqualityProof: pi_EqEnc
	};
}
