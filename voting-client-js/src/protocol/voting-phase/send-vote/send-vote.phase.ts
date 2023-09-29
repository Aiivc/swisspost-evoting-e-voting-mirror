/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */

import { GqGroup } from "crypto-primitives-ts/lib/esm/math/gq_group";
import { createVote } from "./create-vote.algorithm";
import { GroupVector } from "crypto-primitives-ts/lib/esm/group_vector";
import { validateUUID } from "../../../services/format-validator";
import { PrimeGqElement } from "crypto-primitives-ts/lib/esm/math/prime_gq_element";
import { SessionService } from "../../../services/session.service";
import { EndpointService } from "../../../services/endpoint.service";
import { PrimitivesParams } from "../../../services/primitives-params.types";
import { getActualVotingOptions } from "../../preliminaries/voting-options/encoding/get-actual-voting-options.algorithm";
import { AuthenticationChallenge } from "../authenticate-voter/get-authentication-challenge.types";
import { VoterAuthenticationData } from "../authenticate-voter/authenticate-voter.types";
import { VotingServerResponseError } from "../../../services/voting-server-response-error";
import { getAuthenticationChallenge } from "../authenticate-voter/get-authentication-challenge.algorithm";
import { SendVoteRequestPayload, SendVoteResponse, SendVoteResponsePayload, Vote } from "./send-vote.types";
import {
  serializeElGamalCiphertext,
  serializeExponentiationProof,
  serializeGqGroup,
  serializePlaintextEqualityProof
} from "../../../services/primitives-serializer";

export class SendVotePhase {
  private sessionService: SessionService;
  private endpointService: EndpointService;

  constructor() {
    this.sessionService = SessionService.getInstance();
    this.endpointService = new EndpointService();
  }

  /**
   * Implements the sendVote phase of the protocol.
   *
   * @param {string[]} selectedEncodedVotingOptions - the voter's selected encoded voting options.
   * @param {string[]} selectedWriteIns - the voter's selected write-ins.
   *
   * @returns {Promise<SendVoteResponse>}, the sendVote response expected by the Voter-Portal.
   */
  public async sendVote(selectedEncodedVotingOptions: string[], selectedWriteIns: string[]): Promise<SendVoteResponse> {
    const primitivesParams: PrimitivesParams = this.sessionService.primitivesParams();
    const voterAuthenticationData: VoterAuthenticationData = this.sessionService.voterAuthenticationData();

    const selectedVotingOptions: string [] = this.convertToActualVotingOptions(selectedEncodedVotingOptions);

    // Call CreateVote algorithm
    const createVoteOutput: Vote = createVote(
      {
        encryptionGroup: primitivesParams.encryptionGroup,
        electionEventId: validateUUID(voterAuthenticationData.electionEventId),
        numberOfSelectableVotingOptions: primitivesParams.correctnessInformationSelections.length,
        primesMappingTable: primitivesParams.primesMappingTable,
        numberOfAllowedWriteInsPlusOne: primitivesParams.totalNumberOfWriteIns + 1
      },
      validateUUID(voterAuthenticationData.verificationCardId),
      selectedVotingOptions,
      selectedWriteIns,
      primitivesParams.electionPublicKey,
      primitivesParams.choiceReturnCodesEncryptionPublicKey,
      this.sessionService.verificationCardSecretKey()
    );

    // Call GetAuthenticationChallenge algorithm
    const authenticationChallenge: AuthenticationChallenge = await getAuthenticationChallenge(
      {
        electionEventId: voterAuthenticationData.electionEventId,
        authenticationStep: "sendVote"
      },
      this.sessionService.startVotingKey(),
      this.sessionService.extendedAuthenticationFactor()
    );

    // Prepare and post payload to the Voting Server
    const sendVoteResponsePayload: SendVoteResponsePayload = await this.sendVoteToVotingServer(createVoteOutput, authenticationChallenge);

    return {
      choiceReturnCodes: sendVoteResponsePayload.shortChoiceReturnCodes
    };
  }

  /**
   * Converts the selected encoded voting options to the corresponding actual voting options.
   *
   * @param {string[]} selectedEncodedVotingOptions - the voter selected encoded voting options.
   *
   * @returns {string[]} - the list of actual voting options.
   */
  private convertToActualVotingOptions(selectedEncodedVotingOptions: string[]): string[] {
    const primitivesParams: PrimitivesParams = this.sessionService.primitivesParams();

    const selectedEncodedVotingOptionList: PrimeGqElement[] = selectedEncodedVotingOptions.map(function(o) {
      // Avoid type coercion in the voter's selections
      const votersSelection: number = parseInt(o, 10);
      return PrimeGqElement.fromValue(votersSelection, primitivesParams.encryptionGroup);
    });

    const p_vector: GroupVector<PrimeGqElement, GqGroup> = GroupVector.from(selectedEncodedVotingOptionList);

    return getActualVotingOptions(primitivesParams.primesMappingTable, p_vector);
  }

  /**
   * Sends the vote to the Voting-Server.
   *
   * @param {Vote} createVoteOutput - the output of the createVote algorithm.
   * @param {AuthenticationChallenge} authenticationChallenge - the authentication challenge.
   *
   * @returns {Promise<SendVoteResponsePayload>} - the sendVote response payload produced by the Voting-Server.
   */
  private async sendVoteToVotingServer(createVoteOutput: Vote, authenticationChallenge: AuthenticationChallenge): Promise<SendVoteResponsePayload> {
    const voterAuthenticationData = this.sessionService.voterAuthenticationData();

    // Prepare the sendVotePayload
    const sendVoteRequestPayload: SendVoteRequestPayload = this.prepareSendVotePayload(createVoteOutput, authenticationChallenge);

    // Prepare endpoint
    const sendVoteEndpoint: string = this.endpointService.getSendVoteEndpoint(
      voterAuthenticationData.electionEventId,
      voterAuthenticationData.verificationCardSetId,
      voterAuthenticationData.credentialId,
      voterAuthenticationData.verificationCardId
    );

    // Post the payload
    const response: Response = await fetch(sendVoteEndpoint,
      {
        method: "POST",
        headers: {
          "Accept": "application/json",
          "Content-Type": "application/json;charset=UTF-8"
        },
        body: JSON.stringify(sendVoteRequestPayload)
      }
    );

    // Check if errors
    if (!response.ok) {
      const errorJson = await response.json();
      throw new VotingServerResponseError(response.status, errorJson);
    }

    return response.json();
  }

  /**
   * Prepares the sendVote payload expected by the Voting-Server.
   *
   * @param {Vote} createVoteOutput - the output of the createVote algorithm.
   * @param {AuthenticationChallenge} authenticationChallenge - the authentication challenge.
   *
   * @returns {SendVoteRequestPayload} - the sendVote request payload expected by the Voting-Server.
   */
  private prepareSendVotePayload(createVoteOutput: Vote, authenticationChallenge: AuthenticationChallenge): SendVoteRequestPayload {
    // Serialize vote elements for payload
    const serializedEncryptedVote: string = serializeElGamalCiphertext(createVoteOutput.encryptedVote);
    const serializedExponentiatedEncryptedVote: string = serializeElGamalCiphertext(createVoteOutput.exponentiatedEncryptedVote);
    const serializedEncryptedPartialChoiceReturnCodes: string = serializeElGamalCiphertext(createVoteOutput.encryptedPartialChoiceReturnCodes);
    const serializedExponentiationProof: string = serializeExponentiationProof(createVoteOutput.exponentiationProof);
    const serializedPlaintextEqualityProof: string = serializePlaintextEqualityProof(createVoteOutput.plaintextEqualityProof);

    const primitivesParams: PrimitivesParams = this.sessionService.primitivesParams();
    const serializedEncryptionGroup: string = serializeGqGroup(primitivesParams.encryptionGroup);
    const voterAuthenticationData: VoterAuthenticationData = this.sessionService.voterAuthenticationData();

    return {
      contextIds: {
        electionEventId: voterAuthenticationData.electionEventId,
        verificationCardSetId: voterAuthenticationData.verificationCardSetId,
        verificationCardId: voterAuthenticationData.verificationCardId
      },
      encryptionGroup: JSON.parse(serializedEncryptionGroup),
      encryptedVerifiableVote: {
        contextIds: {
          electionEventId: voterAuthenticationData.electionEventId,
          verificationCardSetId: voterAuthenticationData.verificationCardSetId,
          verificationCardId: voterAuthenticationData.verificationCardId
        },
        encryptedVote: JSON.parse(serializedEncryptedVote),
        exponentiatedEncryptedVote: JSON.parse(serializedExponentiatedEncryptedVote),
        encryptedPartialChoiceReturnCodes: JSON.parse(serializedEncryptedPartialChoiceReturnCodes),
        exponentiationProof: JSON.parse(serializedExponentiationProof),
        plaintextEqualityProof: JSON.parse(serializedPlaintextEqualityProof)
      },
      authenticationChallenge: authenticationChallenge
    };
  }
}
