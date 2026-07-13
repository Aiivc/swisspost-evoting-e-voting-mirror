/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {GqGroup} from "crypto-primitives-ts/lib/esm/math/gq_group";
import {ZqGroup} from "crypto-primitives-ts/lib/esm/math/zq_group";
import {GroupVector} from "crypto-primitives-ts/lib/esm/group_vector";
import {ZqElement} from "crypto-primitives-ts/lib/esm/math/zq_element";
import {HashService} from "crypto-primitives-ts/lib/esm/hashing/hash_service";
import {Base64Service} from "crypto-primitives-ts/lib/esm/math/base64_service";
import {ImmutableArray} from "crypto-primitives-ts/lib/esm/immutable_array";
import {SymmetricService} from "crypto-primitives-ts/lib/esm/symmetric/symmetric_service";
import {ImmutableUint8Array} from "crypto-primitives-ts/lib/esm/immutable_uint8Array";
import {RandomService} from "crypto-primitives-ts/lib/esm/math/random_service";
import {checkArgument, checkNotNull} from "crypto-primitives-ts/lib/esm/validation/preconditions";
import {ElGamalMultiRecipientPublicKey} from "crypto-primitives-ts/lib/esm/elgamal/elgamal_multi_recipient_public_key";
import {integerToFixedLengthByteArray} from "crypto-primitives-ts/lib/esm/conversions";
import {ImmutableBigInteger} from "crypto-primitives-ts/lib/esm/immutable_big_integer";
import {concat} from "crypto-primitives-ts/lib/esm/arrays";
import {GenEncryptedAbstentionVectorContext} from "./gen-encrypted-abstention-vector.types";
import {getHashContext} from "../agreement-algorithms/get-hash-context.algorithm";
import {PrimesMappingTable} from "../../../domain/election/primes-mapping-table";
import {validateUUID} from "../../../domain/validations/validations";
import {AbstentionGroupsVector} from "../../../domain/election/abstention-groups-vector";
import { ElectoralModelContext } from "../../../domain/election/electoral-model-context";

const SALT_LENGTH_BYTES: number = 16;

/**
 * Implements the GenEncryptedAbstentionVector algorithm described in the specification.
 *
 * Encrypts the voter's abstention vector using symmetric encryption (AES-256-GCM)
 * so it can be stored by the server and recovered upon re-login.
 *
 * @param {GenEncryptedAbstentionVectorContext} context - the algorithm context.
 * @param {AbstentionGroupsVector} selectedAbstentions - a&#770;_id = (a&#770;_{id,0}, ..., a&#770;_{id,&eta;-1}) &isin; &Zopf;_2^&eta;, the selected abstentions. Must be not null and non-empty.
 * @param {ZqElement} verificationCardSecretKey - k_id, the verification card secret key. Must be not null.
 * @returns {Promise<string>} - ct_a_id, the encrypted abstention vector as a base64-encoded string.
 */
export async function genEncryptedAbstentionVector(
	context: GenEncryptedAbstentionVectorContext,
	selectedAbstentions: GroupVector<ZqElement, ZqGroup>,
	verificationCardSecretKey: ZqElement
): Promise<string> {
	// Context.
	checkNotNull(context);
	const p_q_g: GqGroup = checkNotNull(context.encryptionGroup);
	const ee: string = validateUUID(context.electionEventId);
	const vcs: string = validateUUID(context.verificationCardSetId);
	const vc_id: string = validateUUID(context.verificationCardId);
	const pTable: PrimesMappingTable = checkNotNull(context.primesMappingTable);
	const Lambda: ElectoralModelContext = checkNotNull(context.electoralModelContext);
	const ag: AbstentionGroupsVector = Lambda.abstentionGroupsVector;
	const EL_pk: ElGamalMultiRecipientPublicKey = checkNotNull(context.electionPublicKey);
	const pk_CCR: ElGamalMultiRecipientPublicKey = checkNotNull(context.choiceReturnCodesEncryptionPublicKey);

	// Input.
	const a_id_hat: GroupVector<ZqElement, ZqGroup> = checkNotNull(selectedAbstentions);
	checkArgument(a_id_hat.size > 0, "The abstention vector must not be empty.");
	const Z_2: ZqGroup = new ZqGroup(ImmutableBigInteger.TWO);
	checkArgument(a_id_hat.group.hasSameOrderAs(Z_2), "The abstention vector's elements must be in Z_2.");
	const k_id: ZqElement = checkNotNull(verificationCardSecretKey);

	const hashService: HashService = new HashService();
	const base64Service: Base64Service = new Base64Service();
	const symmetricService: SymmetricService = new SymmetricService();
	const randomService: RandomService = new RandomService();

	// Cross-checks.
	checkArgument(p_q_g.hasSameOrderAs(pTable.pTable.group), "The primes mapping table group must equal the context encryption group.");
	checkArgument(p_q_g.hasSameOrderAs(EL_pk.group), "The election public key group must equal the context encryption group.");
	checkArgument(p_q_g.hasSameOrderAs(pk_CCR.group), "The choice return codes encryption public key group must equal the context encryption group.");
	checkArgument(p_q_g.hasSameOrderAs(k_id.group), "The order of the verification card secret key must equal the context encryption group.");
	checkArgument(ag.size === a_id_hat.size, "The size of the abstention groups must equal the size of the abstention vector.");

	// Require.
	checkArgument(a_id_hat.elements.every((a_i, i) => a_i.value.compareTo(ag.values.get(i).value) <= 0), "For all i in [0, eta), a_i must be smaller than or equal to ag_i.");

	// Operation.
	// @ts-ignore
	const i_aux: ImmutableArray<string> = ImmutableArray.of("AbstentionVector", getHashContext(p_q_g, ee, vcs, pTable, Lambda, EL_pk, pk_CCR));
	const ct_a_id_salt: ImmutableUint8Array = randomService.randomBytes(SALT_LENGTH_BYTES);

	const sk: ImmutableUint8Array = hashService.recursiveHash("AbstentionVector", ee, vcs, vc_id, ct_a_id_salt, k_id.value);

	const b: ImmutableUint8Array = concat(...a_id_hat.elements.map(
		a_i => integerToFixedLengthByteArray(a_i.value, 1)
	));

	const symmetricCiphertext = await symmetricService.genCiphertextSymmetric(sk, b, i_aux);
	const ct_a_id_ciphertext = symmetricCiphertext.ciphertext;
	const ct_a_id_nonce = symmetricCiphertext.nonce;
	const combined: ImmutableUint8Array = concat(ct_a_id_ciphertext, ct_a_id_nonce, ct_a_id_salt);

	// Output.
	return base64Service.base64Encode(combined.value());
}
