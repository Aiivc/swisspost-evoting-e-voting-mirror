/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {getKey} from "../protocol/voting-phase/authenticate-voter/get-key.algorithm";
import {ZqElement} from "crypto-primitives-ts/lib/esm/math/zq_element";
import {SessionService} from "../session.service";
import {PrimitivesParams} from "../domain/primitives-params.types";
import {VotingServerService} from "./voting-server.service";
import {parsePrimitivesParams} from "../domain/primitives-params-parser";
import {VoterPortalInputError} from "../domain/voter-portal-input-error";
import {AuthenticationChallengeOutput} from "../protocol/voting-phase/authenticate-voter/get-authentication-challenge.types";
import {getAuthenticationChallenge} from "../protocol/voting-phase/authenticate-voter/get-authentication-challenge.algorithm";
import {
	AuthenticateVoterRequestPayload,
	AuthenticateVoterResponse,
	AuthenticateVoterResponsePayload,
	VerificationCardState
} from "../domain/authenticate-voter.types";
import {validateSVK} from "../domain/validations/start-voting-key-validation";
import {validateUUID} from "../domain/validations/validations";
import {LATIN_ALPHABET} from "../domain/latin-alphabet";
import {getShortChoiceReturnCodes} from "../domain/short-choice-return-code-builder";
import {ImmutableArray} from "crypto-primitives-ts/lib/esm/immutable_array";
import {validateAuthenticateVoterResponsePayload} from "../domain/validations/authenticate-voter-response-validation";
import {serializeImmutableBigInteger} from "../domain/request-payload-serializer";
import {ExtendedAuthenticationFactor} from "../domain/extended-authentication-factor";
import {checkArgument} from "../../vendor/crypto-primitives-ts/src/validation/preconditions";
import {ExtendedAuthenticationFactorType} from "../domain/extended-authentication-factor-type";
import {parseElectoralModelContext} from "../domain/election/electoral-model-context-parser";
import { ElectoralModelContext } from "../domain/election/electoral-model-context";
import {GenEncryptedAbstentionVectorContext} from "../protocol/preliminaries/abstention/gen-encrypted-abstention-vector.types";
import {GetDecryptedAbstentionVectorContext} from "../protocol/preliminaries/abstention/get-decrypted-abstention-vector.types";
import {getAbstentionChoiceReturnCodes} from "../domain/abstention-choice-return-codes-builder";
import {getDecryptedAbstentionVector} from "../protocol/preliminaries/abstention/get-decrypted-abstention-vector.algorithm";
import { ZqGroup } from "crypto-primitives-ts/lib/esm/math/zq_group";
import { GroupVector } from "crypto-primitives-ts/lib/esm/group_vector";
import { PresentationGroup } from "e-voting-libraries-ui-kit";

export class AuthenticateVoterProcess {

	private static readonly START_VOTING_KEY_INVALID_ERROR_CODE: string = "START_VOTING_KEY_INVALID";

	private readonly sessionService: SessionService;
	private readonly votingServerService: VotingServerService;

	constructor() {
		this.sessionService = SessionService.getInstance();
		this.votingServerService = new VotingServerService();
	}

	/**
	 * This process implements the authenticateVoter phase of the protocol:
	 *  - Receives the StartVotingKey and ExtendedAuthenticationFactor from the Voter Portal.
	 *  - Calls the GetAuthenticationChallenge algorithm.
	 *  - Sends an AuthenticationChallenge to the Voting Server.
	 *  - Parses the AuthenticateVoterResponsePayload received from the Voting Server.
	 *  - Calls the GetKey algorithm if the verification card state is "INITIAL" or "SENT".
	 *  - Returns an AuthenticateVoterResponse to the Voter Portal.
	 *
	 * @param {string} electionEventId - the election event id.
	 * @param {string} startVotingKey - the voter start voting key.
	 * @param {string} [extendedAuthenticationFactorValue] - the voter extended authentication factor, i.e. birthdate (optional).
	 * @returns {Promise<AuthenticateVoterResponse>}, the authenticateVoter response expected by the Voter-Portal.
	 */
	public async authenticateVoter(
		electionEventId: string,
		startVotingKey: string,
		extendedAuthenticationFactorValue?: string
	): Promise<AuthenticateVoterResponse> {

		this.validateStartVotingKeyInput(startVotingKey);

		// For eGov token mode, retrieve the validated token from the session service
		if (!extendedAuthenticationFactorValue) {
			const storedExtendedAuthenticationFactor = this.sessionService.extendedAuthenticationFactor();
			if (!storedExtendedAuthenticationFactor) {
				throw new Error('No extended authentication factor found in session.');
			}
			extendedAuthenticationFactorValue = storedExtendedAuthenticationFactor.value;
		}

		const extendedAuthenticationFactor = this.validateAndConvertExtendedAuthenticationFactor(extendedAuthenticationFactorValue);

		// Store authentication challenge inputs in session.
		this.sessionService.startVotingKey(startVotingKey);
		this.sessionService.extendedAuthenticationFactor(extendedAuthenticationFactor);

		// Call GetAuthenticationChallenge algorithm.
		const authenticationChallengeOutput: AuthenticationChallengeOutput = await getAuthenticationChallenge(
			{
				electionEventId: electionEventId,
			},
			"authenticateVoter",
			startVotingKey,
			extendedAuthenticationFactor
		);

		// Prepare and post payload to the Voting-Server.
		const authenticateVoterRequestPayload: AuthenticateVoterRequestPayload = this.prepareAuthenticateVoterRequestPayload(electionEventId, authenticationChallengeOutput);
		const authenticateVoterResponsePayload: AuthenticateVoterResponsePayload = await this.votingServerService.authenticateVoter(authenticateVoterRequestPayload);

		validateAuthenticateVoterResponsePayload(authenticateVoterResponsePayload);

		// If the verification card is already CONFIRMED (happens in a re-login), there is nothing left to calculate.
		const verificationCardState: VerificationCardState = authenticateVoterResponsePayload.verificationCardState;

		// Prepare the response
		const authenticateVoterResponse: AuthenticateVoterResponse = {
			verificationCardState: verificationCardState
		};

		if (verificationCardState === VerificationCardState.INITIAL || verificationCardState === VerificationCardState.SENT) {
			// Store ids in session.
			this.sessionService.voterAuthenticationData(authenticateVoterResponsePayload.voterAuthenticationData);

			// Parse the primitives params.
			const primitivesParams: PrimitivesParams = parsePrimitivesParams(authenticateVoterResponsePayload.votingClientPublicKeys, authenticateVoterResponsePayload.primesMappingTable);
			this.sessionService.primitivesParams(primitivesParams);

			// Parse the electoral model context.
			const electoralModelContext: ElectoralModelContext = parseElectoralModelContext(authenticateVoterResponsePayload.electoralModelContext);
			this.sessionService.electoralModelContext(electoralModelContext);

			// Call GetKey algorithm.
			const verificationCardSecretKey: ZqElement = await getKey(
				{
					encryptionGroup: primitivesParams.encryptionGroup,
					electionEventId: validateUUID(authenticateVoterResponsePayload.voterAuthenticationData.electionEventId),
					verificationCardSetId: authenticateVoterResponsePayload.voterAuthenticationData.verificationCardSetId,
					verificationCardId: authenticateVoterResponsePayload.verificationCardKeystore.verificationCardId,
					primesMappingTable: primitivesParams.primesMappingTable,
					electoralModelContext,
					electionPublicKey: primitivesParams.electionPublicKey,
					choiceReturnCodesEncryptionPublicKey: primitivesParams.choiceReturnCodesEncryptionPublicKey
				},
				startVotingKey,
				authenticateVoterResponsePayload.verificationCardKeystore.verificationCardKeystore
			);

			// Store the verification card secret key in session.
			this.sessionService.verificationCardSecretKey(verificationCardSecretKey);

			// Add the presentation groups and the write-ins alphabet.
			const sortedPresentationGroups: PresentationGroup[] = [...authenticateVoterResponsePayload.voterMaterial.presentationGroups]
				.sort((a, b) => Number(a.position) - Number(b.position));
			authenticateVoterResponse.presentationGroups = sortedPresentationGroups;
			authenticateVoterResponse.writeInAlphabet = LATIN_ALPHABET.join("");

			// In the SENT state, we also have the Choice Return Codes to return.
			if (verificationCardState === VerificationCardState.SENT) {
				const shortChoiceReturnCodes: ImmutableArray<string> = ImmutableArray.from(authenticateVoterResponsePayload.voterMaterial.shortChoiceReturnCodes);
				authenticateVoterResponse.shortChoiceReturnCodes = getShortChoiceReturnCodes(primitivesParams.primesMappingTable, shortChoiceReturnCodes);

				const abstentionContext: GenEncryptedAbstentionVectorContext | GetDecryptedAbstentionVectorContext = {
					encryptionGroup: primitivesParams.encryptionGroup,
					electionEventId: validateUUID(authenticateVoterResponsePayload.voterAuthenticationData.electionEventId),
					verificationCardSetId: authenticateVoterResponsePayload.voterAuthenticationData.verificationCardSetId,
					verificationCardId: authenticateVoterResponsePayload.verificationCardKeystore.verificationCardId,
					primesMappingTable: primitivesParams.primesMappingTable,
					electoralModelContext: electoralModelContext,
					electionPublicKey: primitivesParams.electionPublicKey,
					choiceReturnCodesEncryptionPublicKey: primitivesParams.choiceReturnCodesEncryptionPublicKey
				};

				const encryptedAbstentionVector: string = authenticateVoterResponsePayload.voterMaterial.encryptedAbstentionVector;
				const decryptedAbstentionVector: GroupVector<ZqElement, ZqGroup> = await getDecryptedAbstentionVector(
					abstentionContext,
					encryptedAbstentionVector,
					verificationCardSecretKey
				);

				authenticateVoterResponse.abstentionChoiceReturnCodes = getAbstentionChoiceReturnCodes(
					sortedPresentationGroups,
					electoralModelContext,
					shortChoiceReturnCodes,
					decryptedAbstentionVector
				);
			}
		}

		// In the CONFIRMED state, we do not need to perform getKey algorithm. Only the Cast Return Code is needed.
		if (verificationCardState === VerificationCardState.CONFIRMED) {
			authenticateVoterResponse.voteCastReturnCode = authenticateVoterResponsePayload.voterMaterial.shortVoteCastReturnCode;
		}

		return authenticateVoterResponse;
	}

	/**
	 * Throws a Voter Portal input error if the start voting key is not valid.
	 * @param {string} startVotingKey - the voter start voting key.
	 */
	private validateStartVotingKeyInput(startVotingKey: string): void {
		try {
			validateSVK(startVotingKey);
		} catch (_error) {
			throw new VoterPortalInputError(AuthenticateVoterProcess.START_VOTING_KEY_INVALID_ERROR_CODE, _error.message);
		}
	}

	private validateAndConvertExtendedAuthenticationFactor(extendedAuthenticationFactorValue: string): ExtendedAuthenticationFactor {
		const extendedAuthenticationFactorType: ExtendedAuthenticationFactorType = this.sessionService.extendedAuthenticationFactorType();

		let eaf: string;
		if (ExtendedAuthenticationFactorType.BIRTH_DATE.equals(extendedAuthenticationFactorType)) {
			// Convert from ddmmyyyy to yyyy-mm-dd.
			const day: string = extendedAuthenticationFactorValue.substring(0, 2);
			const month: string = extendedAuthenticationFactorValue.substring(2, 4);
			const year: string = extendedAuthenticationFactorValue.substring(4, 8);
			eaf = `${year}-${month}-${day}`;
		} else {
			eaf = extendedAuthenticationFactorValue;
		}
		const extendedAuthenticationFactor: ExtendedAuthenticationFactor = new ExtendedAuthenticationFactor(eaf, extendedAuthenticationFactorType);

		checkArgument(extendedAuthenticationFactorType.equals(extendedAuthenticationFactor.type),
            () => `The extended authentication factor type does not match the expected type. [expected: ${extendedAuthenticationFactorType.toString()}, received: ${extendedAuthenticationFactor.type.toString()}]`);

		return extendedAuthenticationFactor;
	}

	/**
	 * Prepares the authenticateVoter request payload expected by the Voting-Server.
	 *
	 * @param {string} electionEventId - the election event id.
	 * @param {AuthenticationChallengeOutput} authenticationChallengeOutput - the output of the authentication challenge algorithm.
	 *
	 * @returns {AuthenticateVoterRequestPayload} - the authenticateVoter request payload expected by the Voting-Server.
	 */
	private prepareAuthenticateVoterRequestPayload(electionEventId: string, authenticationChallengeOutput: AuthenticationChallengeOutput): AuthenticateVoterRequestPayload {
		return {
			electionEventId: electionEventId,
			authenticationChallenge: {
				derivedVoterIdentifier: authenticationChallengeOutput.derivedVoterIdentifier,
				derivedAuthenticationChallenge: authenticationChallengeOutput.derivedAuthenticationChallenge,
				authenticationNonce: serializeImmutableBigInteger(authenticationChallengeOutput.authenticationNonce)
			}
		};
	}
}



