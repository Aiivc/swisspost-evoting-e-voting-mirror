/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */

import { getKey } from "./get-key.algorithm";
import { ZqElement } from "crypto-primitives-ts/lib/esm/math/zq_element";
import { parseBallot } from "../../../model/ballot-parser-api";
import { SessionService } from "../../../services/session.service";
import { EndpointService } from "../../../services/endpoint.service";
import { PrimitivesParams } from "../../../services/primitives-params.types";
import { parsePrimitivesParams } from "../../../services/primitives-params-parser";
import { VoterPortalInputError } from "../../../services/voter-portal-input-error";
import { AuthenticationChallenge } from "./get-authentication-challenge.types";
import { VotingServerResponseError } from "../../../services/voting-server-response-error";
import { getAuthenticationChallenge } from "./get-authentication-challenge.algorithm";
import { validateBase32StringWithoutPadding, validateUUID } from "../../../services/format-validator";
import { CHARACTER_LENGTH_OF_START_VOTING_KEY, START_VOTING_KEY_INVALID_ERROR_CODE } from "../../voter-authentication/constants";
import {
  AuthenticateVoterRequestPayload,
  AuthenticateVoterResponse,
  AuthenticateVoterResponsePayload,
  ParsedVerificationCard
} from "./authenticate-voter.types";

export class AuthenticateVoterPhase {
  private sessionService: SessionService;
  private endpointService: EndpointService;

  constructor() {
    this.sessionService = SessionService.getInstance();
    this.endpointService = new EndpointService();
  }

  /**
   * Implements the authenticateVoter phase of the protocol.
   *
   * @param {string} startVotingKey - the voter start voting key.
   * @param {string} extendedAuthenticationFactor - the voter extended authentication factor (i.e. birthdate).
   * @param {string} electionEventId - the election event id.
   * @param {string} lang - the supported language code.
   * @returns {Promise<AuthenticateVoterResponse>}, the authenticateVoter response expected by the Voter-Portal.
   */
  public async authenticateVoter(
    startVotingKey: string,
    extendedAuthenticationFactor: string,
    electionEventId: string,
    lang: string
  ): Promise<AuthenticateVoterResponse> {

    this.validateStartVotingKeyInput(startVotingKey);

    // Call GetAuthenticationChallenge algorithm.
    const authenticationChallenge: AuthenticationChallenge = await getAuthenticationChallenge(
      {
        electionEventId: electionEventId,
        authenticationStep: "authenticateVoter"
      },
      startVotingKey,
      extendedAuthenticationFactor
    );

    // Store authentication challenge inputs in session.
    this.sessionService.startVotingKey(startVotingKey);
    this.sessionService.extendedAuthenticationFactor(extendedAuthenticationFactor);

    // Prepare and post payload to the Voting Server.
    const authenticateVoterResponsePayload: AuthenticateVoterResponsePayload = await this.authenticateVoterToVotingServer(electionEventId, authenticationChallenge);

    // If the verification card is already CONFIRMED (happens in a re-login), there is nothing left to calculate.
    const verificationCardState: string = authenticateVoterResponsePayload.verificationCardState;

    // Prepare the response
    const authenticateVoterResponse: AuthenticateVoterResponse = {
      votingCardState: verificationCardState
    };

    if (verificationCardState === "INITIAL" || verificationCardState === "SENT") {
      // The verificationCard in the payload is escaped as string, we must convert it before returning its value.
      const parsedVerificationCard: ParsedVerificationCard = JSON.parse(authenticateVoterResponsePayload.verificationCard);

      // Store ids in session.
      this.sessionService.voterAuthenticationData(authenticateVoterResponsePayload.voterAuthenticationData);

      // Parse the primitives params.
      const primitivesParams: PrimitivesParams = parsePrimitivesParams(authenticateVoterResponsePayload.votingClientPublicKeys, parsedVerificationCard, authenticateVoterResponsePayload.primesMappingTable);
      this.sessionService.primitivesParams(primitivesParams);

      // Call GetKey algorithm.
      const verificationCardSecretKey: ZqElement = await getKey(
        {
          encryptionGroup: primitivesParams.encryptionGroup,
          electionEventId: validateUUID(authenticateVoterResponsePayload.voterAuthenticationData.electionEventId),
          verificationCardSetId: authenticateVoterResponsePayload.voterAuthenticationData.verificationCardSetId,
          electionPublicKey: primitivesParams.electionPublicKey,
          choiceReturnCodesEncryptionPublicKey: primitivesParams.choiceReturnCodesEncryptionPublicKey,
          encodedVotingOptions: primitivesParams.encodedVotingOptions,
          actualVotingOptions: primitivesParams.actualVotingOptions,
          semanticInformation: primitivesParams.semanticInformation,
          ciSelections: primitivesParams.correctnessInformationSelections,
          ciVotingOptions: primitivesParams.correctnessInformationVotingOptions,
          characterLengthOfTheStartVotingKey: CHARACTER_LENGTH_OF_START_VOTING_KEY
        },
        startVotingKey,
        parsedVerificationCard.verificationCardKeystore,
        parsedVerificationCard.id
      );

      // Store the verification card secret key in session.
      this.sessionService.verificationCardSecretKey(verificationCardSecretKey);

      // The ballotTexts in the payload is escaped as string, we must convert it before returning its value.
      const parsedBallotTexts = JSON.parse(authenticateVoterResponsePayload.voterMaterial.ballotTexts);
      // The ballot must be parsed to integrate the ballotTexts and prepare a specific ballot for the Voter-Portal.
      authenticateVoterResponse.ballot = await parseBallot(authenticateVoterResponsePayload.voterMaterial.ballot, parsedBallotTexts, lang);

      // In the SENT state, we also have the Choice Return Codes to return.
      if (verificationCardState === "SENT") {
        authenticateVoterResponse.choiceReturnCodes = authenticateVoterResponsePayload.voterMaterial.shortChoiceReturnCodes;
      }
    }

    // In the CONFIRMED state, we do not need to perform getKey algorithm. Only the Cast Return Code is needed.
    if (verificationCardState === "CONFIRMED") {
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
      validateBase32StringWithoutPadding(startVotingKey, CHARACTER_LENGTH_OF_START_VOTING_KEY);
    } catch (_error) {
      throw new VoterPortalInputError(START_VOTING_KEY_INVALID_ERROR_CODE, _error.message);
    }
  }

  /**
   * Authenticates the voter to the Voting-Server.
   *
   * @param {string} electionEventId - the election event id.
   * @param {AuthenticationChallenge} authenticationChallenge - the authentication challenge.
   * @returns {AuthenticateVoterResponsePayload} - the authenticateVoter response payload produced by the Voting-Server.
   */
  private async authenticateVoterToVotingServer(electionEventId: string, authenticationChallenge: AuthenticationChallenge): Promise<AuthenticateVoterResponsePayload> {

    const authenticateVoterRequestPayload: AuthenticateVoterRequestPayload = {
      electionEventId: electionEventId,
      authenticationChallenge: authenticationChallenge
    };

    // Prepare endpoint
    const authenticateVoterEndpoint: string = this.endpointService.getAuthenticateVoterEndpoint(
      electionEventId,
      authenticationChallenge.derivedVoterIdentifier
    );

    // Post the payload
    const response: Response = await fetch(authenticateVoterEndpoint,
      {
        method: "POST",
        headers: {
          "Accept": "application/json",
          "Content-Type": "application/json;charset=UTF-8"
        },
        body: JSON.stringify(authenticateVoterRequestPayload)
      }
    );

    // Check if errors
    if (!response.ok) {
      const errorJson = await response.json();
      throw new VotingServerResponseError(response.status, errorJson);
    }

    return response.json();
  }
}



