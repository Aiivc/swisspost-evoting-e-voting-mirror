/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { ZqElement } from 'crypto-primitives-ts/lib/esm/math/zq_element';
import { PrimitivesParams } from './domain/primitives-params.types';
import { ElectoralModelContext } from './domain/election/electoral-model-context';
import { VoterAuthenticationData } from './domain/authenticate-voter.types';
import { ExtendedAuthenticationFactor } from './domain/extended-authentication-factor';
import { ExtendedAuthenticationFactorType } from './domain/extended-authentication-factor-type';
import {
    CachedBaseAuthenticationChallenge,
    CachedDerivedVoterIdentifier,
} from './domain/cached-derivation.types';

export class SessionService {
    private static instance: SessionService;
    private sessionState = {};

    private constructor() {}

    public static getInstance(): SessionService {
        if (!SessionService.instance) {
            SessionService.instance = new SessionService();
        }
        return SessionService.instance;
    }

    /**
     * Clears all data from the session.
     */
    public clean(): void {
        this.sessionState = {};
    }

    /**
     * Get / Set the electoral model context.
     * @param {ElectoralModelContext} [value] - the electoral model context.
     *
     * @returns {ElectoralModelContext} - the electoral model context.
     */
    public electoralModelContext(value?: ElectoralModelContext): ElectoralModelContext {
        return this.session('electoralModelContext', value);
    }

    /**
     * Get / Set the extended authentication factor.
     * @param {ExtendedAuthenticationFactor} [value] - the extended authentication factor.
     *
     * @returns {ExtendedAuthenticationFactor} - the extended authentication factor.
     */
    public extendedAuthenticationFactor(
        value?: ExtendedAuthenticationFactor,
    ): ExtendedAuthenticationFactor {
        return this.session('extendedAuthenticationFactor', value);
    }

    /**
     * Get / Set the extended authentication factor type.
     * @param {ExtendedAuthenticationFactorType} [value] - the extended authentication factor type.
     *
     * @returns {ExtendedAuthenticationFactorType} - the extended authentication factor.
     */
    public extendedAuthenticationFactorType(
        value?: ExtendedAuthenticationFactorType,
    ): ExtendedAuthenticationFactorType {
        return this.session('extendedAuthenticationFactorType', value);
    }

    /**
     * Get / Set the primitives params.
     * @param {PrimitivesParams} [value] - the primitives params object.
     *
     * @returns {PrimitivesParams} - the primitives params object.
     */
    public primitivesParams(value?: PrimitivesParams): PrimitivesParams {
        return this.session('primitivesParams', value);
    }

    /**
     * Get / Set the StartVotingKey
     * @param {string} [value] - the start voting key.
     *
     * @returns {string} - the start voting key.
     */
    public startVotingKey(value?: string): string {
        return this.session('startVotingKey', value);
    }

    /**
     * Get / Set the verification card secret key.
     * @param {ZqElement} [value] - the verification card secret key.
     *
     * @returns {ZqElement} - the verification card secret key.
     */
    public verificationCardSecretKey(value?: ZqElement): ZqElement {
        return this.session('verificationCardSecretKey', value);
    }

    /**
     * Get / Set the voter authentication data.
     * @param {VoterAuthenticationData} [value] - the voter authentication data object.
     * @returns {VoterAuthenticationData} the voter authentication data object.
     */
    public voterAuthenticationData(value?: VoterAuthenticationData): VoterAuthenticationData {
        return this.session('voterAuthenticationData', value);
    }

    /**
     * Get / Set the cached credentialID_id, together with the inputs it was derived from.
     * @param {CachedDerivedVoterIdentifier} [value] - credentialID_id and the inputs it was derived from.
     * @returns {CachedDerivedVoterIdentifier} credentialID_id and the inputs it was derived from.
     */
    public cachedDerivedVoterIdentifier(
        value?: CachedDerivedVoterIdentifier,
    ): CachedDerivedVoterIdentifier {
        return this.session('cachedDerivedVoterIdentifier', value);
    }

    /**
     * Get / Set the cached hAuth_id, together with the inputs it was derived from.
     * @param {CachedBaseAuthenticationChallenge} [value] - hAuth_id and the inputs it was derived from.
     * @returns {CachedBaseAuthenticationChallenge} hAuth_id and the inputs it was derived from.
     */
    public cachedBaseAuthenticationChallenge(
        value?: CachedBaseAuthenticationChallenge,
    ): CachedBaseAuthenticationChallenge {
        return this.session('cachedBaseAuthenticationChallenge', value);
    }

    private session(name: string, value?: any) {
        if (value) {
            // @ts-ignore
            this.sessionState[name] = value;
        }
        // @ts-ignore
        return this.sessionState[name];
    }
}
