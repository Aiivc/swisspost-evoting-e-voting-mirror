/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {ImmutableBigInteger} from "crypto-primitives-ts/lib/esm/immutable_big_integer";

/**
 * @property {string} electionEventId - ee, the election event id.
 */
export interface AuthenticationChallengeContext {
	electionEventId: string;
}

/**
 * @property {string} derivedVoterIdentifier - credentialID_id, The derived voter identifier.
 * @property {string} derivedAuthenticationChallenge - hhAuth_id, The derived authentication challenge.
 * @property {ImmutableBigInteger} authenticationNonce - nonce, The authentication nonce.
 */
export interface AuthenticationChallengeOutput {
	derivedVoterIdentifier: string;
	derivedAuthenticationChallenge: string;
	authenticationNonce: ImmutableBigInteger;
}
