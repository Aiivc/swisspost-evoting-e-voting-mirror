/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */

/**
 * @property {string} derivedVoterIdentifier - credentialID_id, The derived voter identifier.
 * @property {string} derivedAuthenticationChallenge - hhAuth_id, The derived authentication challenge.
 * @property {string} authenticationNonce - nonce, The authentication nonce.
 */
export interface AuthenticationChallenge {
  derivedVoterIdentifier: string;
  derivedAuthenticationChallenge:  string;
  authenticationNonce: string;
}

/**
 * @property {string} electionEventId - ee, the election event id.
 * @property {string} authenticationStep - authStep, the corresponding authentication step.
 */
export interface AuthenticationChallengeContext {
  electionEventId: string;
  authenticationStep:  string;
}