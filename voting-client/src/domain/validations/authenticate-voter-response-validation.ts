/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
	AuthenticateVoterResponsePayload,
	VerificationCardKeystore,
	VerificationCardState,
	VoterAuthenticationData,
	VoterMaterial,
	VotingClientPublicKeys
} from "../authenticate-voter.types";
import {checkArgument, checkNotNull} from "crypto-primitives-ts/lib/esm/validation/preconditions";
import {validateBase64String, validateTranslatableText, validateUUID, validateXsToken} from "./validations";
import {validateShortChoiceReturnCodes} from "./short-choice-return-code-validation";
import {validateShortVoteCastReturnCodes} from "./short-vote-cast-return-code-validation";
import {validateVoteTexts} from "./vote-texts-validation";
import {validateElectionTexts} from "./election-texts-validation";
import {PresentationGroup} from "e-voting-libraries-ui-kit";

/**
 * Validates the authenticate voter response payload.
 *
 * @param {AuthenticateVoterResponsePayload} toValidate - the authenticate voter response payload to validate.
 */
export function validateAuthenticateVoterResponsePayload(toValidate: AuthenticateVoterResponsePayload): void {
	checkNotNull(toValidate);
	checkNotNull(toValidate.verificationCardState);
	validateVoterMaterial(toValidate.voterMaterial, toValidate.verificationCardState);

	if (toValidate.verificationCardState === VerificationCardState.INITIAL || toValidate.verificationCardState === VerificationCardState.SENT) {
		validateVoterAuthenticationData(toValidate.voterAuthenticationData);
		validateVerificationCardKeystore(toValidate.verificationCardKeystore);
		validateVotingClientPublicKeys(toValidate.votingClientPublicKeys);
		// In order to further validate the primes mapping table, the primitives parameters must be parsed. This is done in primitives-params-parser.ts.
		checkNotNull(toValidate.primesMappingTable);
		checkNotNull(toValidate.electoralModelContext);
	}
}

/**
 * Validates the voter material.
 * <p>
 * The presence of fields depends on if it is (and when) a re-login.
 * <p>
 * <ul>
 *     <li>first authentication: only {@code votesTexts} and/or {@code electionsTexts} are present.</li>
 *     <li>authentication after vote has been sent, before confirmed: {@code votesTexts}, {@code electionsTexts} and {@code shortChoiceReturnCodes} are present.</li>
 *     <li>authentication after vote has been confirmed: only {@code shortVoteCastReturnCode} is present.</li>
 * </ul>
 *
 * @param voterMaterial the voter material to validate.
 * @param verificationCardState the verification card state.
 */
function validateVoterMaterial(voterMaterial: VoterMaterial, verificationCardState: VerificationCardState): void {
	checkNotNull(voterMaterial);
	switch (verificationCardState) {
		case VerificationCardState.INITIAL:
			validatePresentationGroup(voterMaterial.presentationGroups);
			checkArgument(voterMaterial.shortChoiceReturnCodes === undefined);
			checkArgument(voterMaterial.encryptedAbstentionVector === undefined);
			checkArgument(voterMaterial.shortVoteCastReturnCode === undefined);
			break;
		case VerificationCardState.SENT:
			validatePresentationGroup(voterMaterial.presentationGroups);
			validateShortChoiceReturnCodes(voterMaterial.shortChoiceReturnCodes);
			validateEncryptedAbstentionVector(voterMaterial.encryptedAbstentionVector);
			checkArgument(voterMaterial.shortVoteCastReturnCode === undefined);
			break;
		case VerificationCardState.CONFIRMED:
			checkArgument(voterMaterial.presentationGroups.length === 0, "There must be no presentationGroup.");
			checkArgument(voterMaterial.shortChoiceReturnCodes === undefined);
			checkArgument(voterMaterial.encryptedAbstentionVector === undefined);
			validateShortVoteCastReturnCodes(voterMaterial.shortVoteCastReturnCode);
			break;
		default:
	}
}

function validatePresentationGroup(presentationGroups: PresentationGroup[]): void {
	checkNotNull(presentationGroups);
	checkArgument(presentationGroups.length !== 0, "There must be at least one presentationGroup.");

	presentationGroups.forEach(presentationGroup => {
		validateXsToken(presentationGroup.presentationGroupIdentification)
		checkArgument(presentationGroup.position > 0, "The presentation group position must be strictly positive.");
		validateTranslatableText(presentationGroup.presentationGroupDescriptions);
		presentationGroup.votesTexts.forEach(votesTexts => validateVoteTexts(votesTexts));
		presentationGroup.electionsTexts.forEach(electionTexts => validateElectionTexts(electionTexts));
	})
}

function validateEncryptedAbstentionVector(encryptedAbstentionVector: string): void {
	checkNotNull(encryptedAbstentionVector);
}

function validateVoterAuthenticationData(voterAuthenticationData: VoterAuthenticationData): void {
	checkNotNull(voterAuthenticationData);
	validateUUID(voterAuthenticationData.electionEventId);
	validateUUID(voterAuthenticationData.verificationCardSetId);
	validateUUID(voterAuthenticationData.ballotBoxId);
	validateUUID(voterAuthenticationData.verificationCardId);
	validateUUID(voterAuthenticationData.votingCardId);
	validateUUID(voterAuthenticationData.credentialId);
}

function validateVerificationCardKeystore(verificationCardKeystore: VerificationCardKeystore): void {
	checkNotNull(verificationCardKeystore);
	validateUUID(verificationCardKeystore.verificationCardId);
	validateBase64String(verificationCardKeystore.verificationCardKeystore);
}

function validateVotingClientPublicKeys(votingClientPublicKeys: VotingClientPublicKeys): void {
	checkNotNull(votingClientPublicKeys);
	checkNotNull(votingClientPublicKeys.encryptionParameters);
	checkNotNull(votingClientPublicKeys.electionPublicKey).forEach(element => checkNotNull(element));
	checkArgument(votingClientPublicKeys.electionPublicKey.length > 0, "The election public key must not be empty.");
	checkNotNull(votingClientPublicKeys.choiceReturnCodesEncryptionPublicKey).forEach(element => checkNotNull(element));
	checkArgument(votingClientPublicKeys.choiceReturnCodesEncryptionPublicKey.length > 0, "The choice return codes encryption public key must not be empty.");
}
