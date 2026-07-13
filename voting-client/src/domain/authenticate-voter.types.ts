/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {PresentationGroup} from "e-voting-libraries-ui-kit";
import {ShortChoiceReturnCode} from "./short-choice-return-code.types";
import {AbstentionChoiceReturnCode} from "./abstention-choice-return-codes.types";
import {ElectoralModelContext} from "./election/electoral-model-context";

/**
 * @property {VerificationCardState} verificationCardState - the verification card state.
 * @property {PresentationGroup[]} [presentationGroups] - the presentation groups containing the texts for the voter.
 * @property {string} [writeInAlphabet] - the write-in alphabet.
 * @property {ShortChoiceReturnCode[]} [shortChoiceReturnCodes] - the short choice return codes.
 * @property {string} [voteCastReturnCode] - the short vote cast return code.
 * @property {AbstentionChoiceReturnCode[]} [abstentionChoiceReturnCodes] - ACC_i, the Abstention Choice Return Codes for each abstaining presentation group.
 */
export interface AuthenticateVoterResponse {
	verificationCardState: VerificationCardState;
	presentationGroups?: PresentationGroup[];
	writeInAlphabet?: string;
	shortChoiceReturnCodes?: ShortChoiceReturnCode[];
	abstentionChoiceReturnCodes?: AbstentionChoiceReturnCode[];
	voteCastReturnCode?: string;
}

/**
 * @property {string} electionEventId - the election event id.
 * @property {AuthenticationChallenge} authenticationChallenge - the authentication challenge.
 */
export interface AuthenticateVoterRequestPayload {
	electionEventId: string;
	authenticationChallenge: AuthenticationChallenge;
}

/**
 * @property {string} derivedVoterIdentifier - credentialID_id, The derived voter identifier.
 * @property {string} derivedAuthenticationChallenge - hhAuth_id, The derived authentication challenge.
 * @property {string} authenticationNonce - nonce, The authentication nonce.
 */
export interface AuthenticationChallenge {
	derivedVoterIdentifier: string;
	derivedAuthenticationChallenge: string;
	authenticationNonce: string;
}

/**
 * @property {string} electionEventId - the election event id.
 * @property {string} verificationCardSetId - the verification card set id.
 * @property {string} ballotBoxId - the ballot box id.
 * @property {string} verificationCardId - the verification card id.
 * @property {string} ballotBoxId - the voting card id.
 * @property {string} credentialId - the credential id.
 */
export interface VoterAuthenticationData {
	electionEventId: string;
	verificationCardSetId: string;
	ballotBoxId: string;
	verificationCardId: string;
	votingCardId: string;
	credentialId: string;
}

/**
 * @property {string} verificationCardId - the verification card id.
 * @property {string} verificationCardKeystore - the verification card keystore representation.
 */
export interface VerificationCardKeystore {
	verificationCardId: string;
	verificationCardKeystore: string;
}

/**
 * @property {string} p - the serialized p.
 * @property {string} q - the serialized q.
 * @property {string} g - the serialized g.
 */
export interface EncryptionParameters {
	p: string;
	q: string;
	g: string;
}

/**
 * @property {EncryptionParameters} encryptionParameters - the serialized encryption parameters.
 * @property {string[]} electionPublicKey - the serialized election public key.
 * @property {string[]} choiceReturnCodesEncryptionPublicKey - the serialized choice return codes encryption public key.
 */
export interface VotingClientPublicKeys {
	encryptionParameters: EncryptionParameters;
	electionPublicKey: string[];
	choiceReturnCodesEncryptionPublicKey: string[];
}

/**
 * @property {PresentationGroup[]} presentationGroups - the presentation groups containing texts for the voter.
 * @property {string[]} [shortChoiceReturnCodes] - the short choice return codes.
 * @property {string} [encryptedAbstentionVector] - the encrypted abstention vector.
 * @property {string} [shortVoteCastReturnCode] - the short vote cast return code.
 */
export interface VoterMaterial {
	presentationGroups: PresentationGroup[];
	shortChoiceReturnCodes?: string[];
	encryptedAbstentionVector?: string;
	shortVoteCastReturnCode?: string;
}

/**
 * @property {string} actualVotingOption - the actual voting option entry.
 * @property {number} encodedVotingOption - the encoded voting option entry (prime number).
 * @property {string} semanticInformation - the semantic information entry.
 */
export interface PrimesMappingTableEntryRaw {
	actualVotingOption: string;
	encodedVotingOption: number;
	semanticInformation: string;
	correctnessInformation: string;
}

/**
 * @property {PrimesMappingTableEntryRaw[]} pTable - the prime mapping table entries.
 */
export interface PrimesMappingTableRaw {
	pTable: PrimesMappingTableEntryRaw[];
}

/**
 * @property {number[]} numberOfSelectionsVector - the number of selections vector entries.
 * @property {string[]} domainsOfInfluence - the domains of influence entries.
 * @property {number[]} presentationGroupsVector - the presentation groups vector entries.
 * @property {string[]} abstentionGroupsVector - the abstention groups vector entries.
 */
export interface ElectoralModelContextRaw {
	numberOfSelectionsVector: number[];
	domainsOfInfluence: string[];
	presentationGroupsVector: number[];
	abstentionGroupsVector: string[];
}

/**
 * @property {VerificationCardState} verificationCardState - the verification card state.
 * @property {VoterMaterial} voterMaterial - the voter material.
 * @property {VoterAuthenticationData} voterAuthenticationData - the voter context ids.
 * @property {VerificationCardKeystore} verificationCardKeystore - the verification card keystore.
 * @property {VotingClientPublicKeys} votingClientPublicKeys - contains the public keys.
 * @property {PrimesMappingTableRaw} primesMappingTable - contains the raw primes mapping table.
 * @property {ElectoralModelContextRaw} electoralModelContext - contains the raw electoral model context.
 */
export interface AuthenticateVoterResponsePayload {
	verificationCardState: VerificationCardState;
	voterMaterial: VoterMaterial;
	voterAuthenticationData: VoterAuthenticationData;
	verificationCardKeystore: VerificationCardKeystore;
	votingClientPublicKeys: VotingClientPublicKeys;
	primesMappingTable: PrimesMappingTableRaw;
	electoralModelContext: ElectoralModelContextRaw;
}

export enum VerificationCardState {
	INITIAL = 'INITIAL',
	SENT = 'SENT',
	CONFIRMED = 'CONFIRMED',
}
