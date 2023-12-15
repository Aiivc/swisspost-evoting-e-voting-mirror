/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */

import {GqGroup} from "crypto-primitives-ts/lib/esm/math/gq_group";
import {PrimesMappingTable} from "../../../domain/election/primes-mapping-table";
import {ElGamalMultiRecipientPublicKey} from "crypto-primitives-ts/lib/esm/elgamal/elgamal_multi_recipient_public_key";

/**
 * @property {GqGroup} encryptionGroup - the encryption parameters p, q and g.
 * @property {string} electionEventId - ee, the identifier of the election event.
 * @property {string} verificationCardSetId - vcs, the identifier of the verification card set.
 * @property {ElGamalMultiRecipientPublicKey} electionPublicKey - EL_pk, the election public key.
 * @property {ElGamalMultiRecipientPublicKey} choiceReturnCodesEncryptionPublicKey - pk_CCR, the Choice Return Codes encryption public key.
 * @property {PrimesMappingTable} primesMappingTable - pTable, the primes mapping table.
 * @property {number} characterLengthOfTheStartVotingKey - l_SVK, the length of the Start Voting Key.
 */
export interface GetKeyContext {
	encryptionGroup: GqGroup;
	electionEventId: string;
	verificationCardSetId: string;
	electionPublicKey: ElGamalMultiRecipientPublicKey;
	choiceReturnCodesEncryptionPublicKey: ElGamalMultiRecipientPublicKey;
	primesMappingTable: PrimesMappingTable;
	characterLengthOfTheStartVotingKey: number;
}
