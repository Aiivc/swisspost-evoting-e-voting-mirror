/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */

import { GqGroup } from "crypto-primitives-ts/lib/esm/math/gq_group";
import { GroupVector } from "crypto-primitives-ts/lib/esm/group_vector";
import { PrimeGqElement } from "crypto-primitives-ts/lib/esm/math/prime_gq_element";
import { ElGamalMultiRecipientPublicKey } from "crypto-primitives-ts/lib/esm/elgamal/elgamal_multi_recipient_public_key";

/**
 * @property {GqGroup} encryptionGroup - the encryption parameters p, q and g.
 * @property {string} electionEventId - ee, the identifier of the election event.
 * @property {string} verificationCardSetId - vcs, the identifier of the verification card set.
 * @property {ElGamalMultiRecipientPublicKey} electionPublicKey - EL_pk, the election public key.
 * @property {ElGamalMultiRecipientPublicKey} choiceReturnCodesEncryptionPublicKey - pk_CCR, the Choice Return Codes encryption public key.
 * @property {GroupVector<PrimeGqElement - GqGroup>} encodedVotingOptions - p_tilde, the encoded voting options.
 * @property {string[]} actualVotingOptions - v_tilde, the actual voting options.
 * @property {string[]} semanticInformation - sigma, the semantic information.
 * @property {string[]} ciSelections - ciSelections, the correctness information for selections.
 * @property {string[]} ciVotingOptions - ciVotingOptions, the correctness information for voting options.
 * @property {number} characterLengthOfTheStartVotingKey - l_SVK, the length of the Start Voting Key.
 */
export interface GetKeyContext {
  encryptionGroup: GqGroup;
  electionEventId: string;
  verificationCardSetId: string;
  electionPublicKey: ElGamalMultiRecipientPublicKey;
  choiceReturnCodesEncryptionPublicKey: ElGamalMultiRecipientPublicKey;
  encodedVotingOptions: GroupVector<PrimeGqElement, GqGroup>;
  actualVotingOptions: string[];
  semanticInformation: string [];
  ciSelections: string[];
  ciVotingOptions: string [];
  characterLengthOfTheStartVotingKey: number;
}