/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { ShortChoiceReturnCode } from './short-choice-return-code.types';
import { AuthenticationChallenge } from './authenticate-voter.types';
import { AbstentionChoiceReturnCode } from './abstention-choice-return-codes.types';

/**
 * @property {ShortChoiceReturnCode[]} shortChoiceReturnCodes - the short choice return codes.
 * @property {AbstentionChoiceReturnCode[]} abstentionChoiceReturnCodes - the abstention choice return codes.
 * @property {boolean} idempotentResponse - if the response was from a replay.
 */
export interface SendVoteResponse {
    shortChoiceReturnCodes: ShortChoiceReturnCode[];
    abstentionChoiceReturnCodes: AbstentionChoiceReturnCode[];
    idempotentResponse: boolean;
}

/**
 * @property {string[]} shortChoiceReturnCodes - the short choice return codes
 */
export interface SendVoteResponsePayload {
    shortChoiceReturnCodes: string[];
}

/**
 * @property {string} electionEventId - the election event id.
 * @property {string} verificationCardSetId - the verification card set id.
 * @property {string} verificationCardId - the verification card id.
 */
export interface ContextIds {
    electionEventId: string;
    verificationCardSetId: string;
    verificationCardId: string;
}

/**
 * @property {ContextIds} contextIds - the context identifiers.
 * @property {string} encryptedVote - the serialized encrypted vote.
 * @property {string} exponentiatedEncryptedVote - the serialized exponentiated encrypted vote.
 * @property {string} encryptedPartialChoiceReturnCodes - the serialized encrypted partial choice return codes.
 * @property {string} exponentiationProof - the serialized exponentiation proof.
 * @property {string} plaintextEqualityProof - the serialized plaintext equality proof.
 */
export interface EncryptedVerifiableVote {
    contextIds: ContextIds;
    encryptedVote: string;
    exponentiatedEncryptedVote: string;
    encryptedPartialChoiceReturnCodes: string;
    exponentiationProof: string;
    plaintextEqualityProof: string;
}

/**
 * @property {string} encryptionGroup - the serialized encryption group.
 * @property {EncryptedVerifiableVote} encryptedVerifiableVote - the encrypted verifiable vote.
 * @property {string} encryptedAbstentionVector - the encrypted abstention vector.
 * @property {AuthenticationChallenge} authenticationChallenge - the authentication challenge.
 */
export interface SendVoteRequestPayload {
    encryptionGroup: string;
    encryptedVerifiableVote: EncryptedVerifiableVote;
    encryptedAbstentionVector: string;
    authenticationChallenge: AuthenticationChallenge;
}
