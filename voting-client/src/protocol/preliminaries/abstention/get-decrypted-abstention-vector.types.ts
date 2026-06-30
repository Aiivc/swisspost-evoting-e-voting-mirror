/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {GqGroup} from "crypto-primitives-ts/lib/esm/math/gq_group";
import {GroupVector} from "crypto-primitives-ts/lib/esm/group_vector";
import {ZqGroup} from "crypto-primitives-ts/lib/esm/math/zq_group";
import {ZqElement} from "crypto-primitives-ts/lib/esm/math/zq_element";
import {PrimesMappingTable} from "../../../domain/election/primes-mapping-table";
import {ElGamalMultiRecipientPublicKey} from "crypto-primitives-ts/lib/esm/elgamal/elgamal_multi_recipient_public_key";

/**
 * @property {GqGroup} encryptionGroup - (p, q, g), the encryption group.
 * @property {string} electionEventId - ee, the election event id.
 * @property {string} verificationCardSetId - vcs, the verification card set id.
 * @property {string} verificationCardId - vc_id, the verification card id.
 * @property {PrimesMappingTable} primesMappingTable - pTable, the primes mapping table.
 * @property {GroupVector<ZqElement, ZqGroup>} abstentionGroups - ag, the abstention groups.
 * @property {ElGamalMultiRecipientPublicKey} electionPublicKey - EL_pk, the election public key.
 * @property {ElGamalMultiRecipientPublicKey} choiceReturnCodesEncryptionPublicKey - pk_CCR, the Choice Return Codes encryption public key.
 */
export interface GetDecryptedAbstentionVectorContext {
	encryptionGroup: GqGroup;
	electionEventId: string;
	verificationCardSetId: string;
	verificationCardId: string;
	primesMappingTable: PrimesMappingTable;
	abstentionGroups: GroupVector<ZqElement, ZqGroup>;
	electionPublicKey: ElGamalMultiRecipientPublicKey;
	choiceReturnCodesEncryptionPublicKey: ElGamalMultiRecipientPublicKey;
}
