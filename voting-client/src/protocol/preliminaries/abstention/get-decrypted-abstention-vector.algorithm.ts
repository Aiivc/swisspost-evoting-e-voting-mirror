/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { GqGroup } from 'crypto-primitives-ts/lib/esm/math/gq_group';
import { ZqElement } from 'crypto-primitives-ts/lib/esm/math/zq_element';
import { ZqGroup } from 'crypto-primitives-ts/lib/esm/math/zq_group';
import { HashService } from 'crypto-primitives-ts/lib/esm/hashing/hash_service';
import { ImmutableArray } from 'crypto-primitives-ts/lib/esm/immutable_array';
import { GroupVector } from 'crypto-primitives-ts/lib/esm/group_vector';
import { SymmetricService } from 'crypto-primitives-ts/lib/esm/symmetric/symmetric_service';
import { ImmutableUint8Array } from 'crypto-primitives-ts/lib/esm/immutable_uint8Array';
import { checkArgument, checkNotNull } from 'crypto-primitives-ts/lib/esm/validation/preconditions';
import { ElGamalMultiRecipientPublicKey } from 'crypto-primitives-ts/lib/esm/elgamal/elgamal_multi_recipient_public_key';
import { byteArrayToInteger } from 'crypto-primitives-ts/lib/esm/conversions';
import { ImmutableBigInteger } from 'crypto-primitives-ts/lib/esm/immutable_big_integer';
import { GetDecryptedAbstentionVectorContext } from './get-decrypted-abstention-vector.types';
import { getHashContext } from '../agreement-algorithms/get-hash-context.algorithm';
import { PrimesMappingTable } from '../../../domain/election/primes-mapping-table';
import { validateBase64String, validateUUID } from '../../../domain/validations/validations';
import { AbstentionGroupsVector } from '../../../domain/election/abstention-groups-vector';
import { ElectoralModelContext } from '../../../domain/election/electoral-model-context';

/**
 * Implements the GetDecryptedAbstentionVector algorithm described in the specification.
 *
 * Decrypts a previously encrypted abstention vector, used when a voter re-logs in on a
 * different device and needs to recover the abstention vector for correct return-code display.
 *
 * @param {GetDecryptedAbstentionVectorContext} context - the algorithm context.
 * @param {string} encryptedAbstentionVector - ct_a_id, the encrypted abstention vector as a base64-encoded string. Must be not null and a valid base64 string.
 * @param {ZqElement} verificationCardSecretKey - k_id, the verification card secret key. Must be not null.
 * @returns {Promise<GroupVector<ZqElement, ZqGroup>>} - a = (a_0, ..., a_{&eta;-1}) &isin; &Zopf;_2^&eta;, the abstention vector.
 */
export async function getDecryptedAbstentionVector(
    context: GetDecryptedAbstentionVectorContext,
    encryptedAbstentionVector: string,
    verificationCardSecretKey: ZqElement,
): Promise<GroupVector<ZqElement, ZqGroup>> {
    // Context.
    checkNotNull(context);
    const p_q_g: GqGroup = checkNotNull(context.encryptionGroup);
    const ee: string = validateUUID(context.electionEventId);
    const vcs: string = validateUUID(context.verificationCardSetId);
    const vc_id: string = validateUUID(context.verificationCardId);
    const pTable: PrimesMappingTable = checkNotNull(context.primesMappingTable);
    const Lambda: ElectoralModelContext = checkNotNull(context.electoralModelContext);
    const ag: AbstentionGroupsVector = Lambda.abstentionGroupsVector;
    const eta: number = ag.size;
    const EL_pk: ElGamalMultiRecipientPublicKey = checkNotNull(context.electionPublicKey);
    const pk_CCR: ElGamalMultiRecipientPublicKey = checkNotNull(
        context.choiceReturnCodesEncryptionPublicKey,
    );
    const Z_2: ZqGroup = new ZqGroup(ImmutableBigInteger.TWO);

    // Input.
    const ct_a_id: string = validateBase64String(checkNotNull(encryptedAbstentionVector));
    const k_id: ZqElement = checkNotNull(verificationCardSecretKey);

    const hashService: HashService = new HashService();
    const symmetricService: SymmetricService = new SymmetricService();

    // Cross-checks.
    checkArgument(
        p_q_g.equals(pTable.pTable.group),
        'The primes mapping table group must equal the context encryption group.',
    );
    checkArgument(
        p_q_g.equals(EL_pk.group),
        'The election public key group must equal the context encryption group.',
    );
    checkArgument(
        p_q_g.equals(pk_CCR.group),
        'The choice return codes encryption public key group must equal the context encryption group.',
    );
    checkArgument(
        p_q_g.hasSameOrderAs(k_id.group),
        'The order of the verification card secret key must equal the context encryption group.',
    );

    // Operation.
    // @ts-ignore
    const i_aux: ImmutableArray<string> = ImmutableArray.of(
        'AbstentionVector',
        getHashContext(p_q_g, ee, vcs, pTable, Lambda, EL_pk, pk_CCR),
    );

    const {
        ciphertext: ct_a_id_ciphertext,
        nonce: ct_a_id_nonce,
        salt: ct_a_id_salt,
    } = symmetricService.getSymmetricCiphertextParts(ct_a_id);

    const sk: ImmutableUint8Array = hashService.recursiveHash(
        'AbstentionVector',
        ee,
        vcs,
        vc_id,
        ct_a_id_salt,
        k_id.value,
    );

    const pt: ImmutableUint8Array = await symmetricService.getPlaintextSymmetric(
        sk,
        ct_a_id_ciphertext,
        ct_a_id_nonce,
        i_aux,
    );

    const a: ZqElement[] = [];
    for (let i = 0; i < eta; i++) {
        a[i] = ZqElement.create(byteArrayToInteger(ImmutableUint8Array.from([pt.get(i)])), Z_2);
    }

    // Output.
    return GroupVector.from(a);
}
