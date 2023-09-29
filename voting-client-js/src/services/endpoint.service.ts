/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */

export class EndpointService {
  private static readonly host: string = "/vs-ws-rest/api/v1/processor/voting";

  /**
   * Provides the 'authenticateVoter' rest endpoint.
   * @param {string} electionEventId - the election event id.
   * @param {string} credentialId - the credential id.
   * @returns {string} - the 'authenticateVoter' endpoint.
   */
  public getAuthenticateVoterEndpoint(electionEventId: string, credentialId: string): string {
    const endpoint: string = `authenticatevoter/electionevent/${electionEventId}/credentialId/${credentialId}/authenticate`;
    return `${EndpointService.host}/${endpoint}`;
  }

  /**
   * Provides the 'sendVote' rest endpoint.
   * @param {string} electionEventId - the election event id.
   * @param {string} verificationCardSetId - the verification card set id.
   * @param {string} credentialId - the credential id.
   * @param {string} verificationCardId - the verification card id.
   * @returns {string} - the 'sendVote' endpoint.
   */
  public getSendVoteEndpoint(electionEventId: string, verificationCardSetId: string, credentialId: string, verificationCardId: string): string {
    const endpoint: string = `sendvote/electionevent/${electionEventId}/verificationcardset/${verificationCardSetId}/credentialId/${credentialId}/verificationcard/${verificationCardId}`;
    return `${EndpointService.host}/${endpoint}`;
  }

  /**
   * Provides the 'confirmVote' rest endpoint.
   * @param {string} electionEventId - the election event id.
   * @param {string} verificationCardSetId - the verification card set id.
   * @param {string} credentialId - the credential id.
   * @param {string} verificationCardId - the verification card id.
   * @returns {string} - the 'confirmVote' endpoint.
   */
  public getConfirmVoteEndpoint(electionEventId: string, verificationCardSetId: string, credentialId: string, verificationCardId: string): string {
    const endpoint: string = `confirmvote/electionevent/${electionEventId}/verificationcardset/${verificationCardSetId}/credentialId/${credentialId}/verificationcard/${verificationCardId}`;
    return `${EndpointService.host}/${endpoint}`;
  }
}