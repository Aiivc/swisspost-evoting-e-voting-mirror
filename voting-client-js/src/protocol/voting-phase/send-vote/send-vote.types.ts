/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */

import { ExponentiationProof } from "crypto-primitives-ts/lib/esm/zeroknowledgeproofs/exponentiation_proof";
import { PlaintextEqualityProof } from "crypto-primitives-ts/lib/esm/zeroknowledgeproofs/plaintext_equality_proof";
import { AuthenticationChallenge } from "../authenticate-voter/get-authentication-challenge.types";
import { ElGamalMultiRecipientCiphertext } from "crypto-primitives-ts/lib/esm/elgamal/elgamal_multi_recipient_ciphertext";

/**
 * @property {string[]} choiceReturnCodes - the short choice return codes.
 */
export interface SendVoteResponse {
  choiceReturnCodes: string[];
}

/**
 * @property {ElGamalMultiRecipientCiphertext} encryptedVote - E1, the encrypted vote.
 * @property {ElGamalMultiRecipientCiphertext} encryptedPartialChoiceReturnCodes - E2, the encrypted partial Choice Return Codes.
 * @property {ElGamalMultiRecipientCiphertext} exponentiatedEncryptedVote - E1_tilde, the exponentiated encrypted vote.
 * @property {ExponentiationProof} exponentiationProof - pi_Exp, the exponentiation proof.
 * @property {PlaintextEqualityProof} plaintextEqualityProof - pi_EqEnc, the plaintext equality proof.
 */
export interface Vote {
  encryptedVote: ElGamalMultiRecipientCiphertext;
  encryptedPartialChoiceReturnCodes:ElGamalMultiRecipientCiphertext;
  exponentiatedEncryptedVote: ElGamalMultiRecipientCiphertext;
  exponentiationProof: ExponentiationProof;
  plaintextEqualityProof: PlaintextEqualityProof;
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
 * @property {ContextIds} contextIds - the context identifiers.
 * @property {string} encryptionGroup - the serialized encryption group.
 * @property {EncryptedVerifiableVote} encryptedVerifiableVote - the encrypted verifiable vote.
 * @property {AuthenticationChallenge} authenticationChallenge - the authentication challenge.
 */
export interface SendVoteRequestPayload {
  contextIds: ContextIds;
  encryptionGroup: string;
  encryptedVerifiableVote: EncryptedVerifiableVote;
  authenticationChallenge: AuthenticationChallenge;
}
