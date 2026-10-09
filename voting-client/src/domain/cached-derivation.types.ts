/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { ExtendedAuthenticationFactor } from './extended-authentication-factor';

/**
 * credentialID_id together with the inputs (ee, SVK_id) it was derived from.
 */
export interface CachedDerivedVoterIdentifier {
    electionEventId: string;
    startVotingKey: string;
    derivedVoterIdentifier: string;
}

/**
 * hAuth_id together with the inputs (ee, SVK_id, EA_id) it was derived from.
 */
export interface CachedBaseAuthenticationChallenge {
    electionEventId: string;
    startVotingKey: string;
    extendedAuthenticationFactor: ExtendedAuthenticationFactor;
    baseAuthenticationChallenge: string;
}
