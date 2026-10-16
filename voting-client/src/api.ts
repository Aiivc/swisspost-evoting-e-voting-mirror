/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { WorkerWrapper } from './worker-wrapper';
import { SendVoteResponse } from './domain/send-vote.types';
import { ConfirmVoteResponse } from './domain/confirm-vote.types';
import { AuthenticateVoterResponse } from './domain/authenticate-voter.types';
import { VoterPortalConfig } from './domain/configure-voter-portal.types';
import { PresentationGroupAnswers } from 'e-voting-libraries-ui-kit';
import { MessageDigest } from 'crypto-primitives-ts/lib/esm/hashing/message_digest';
import { ImmutableUint8Array } from 'crypto-primitives-ts/lib/esm/immutable_uint8Array';
import { Base64Service } from 'crypto-primitives-ts/lib/esm/math/base64_service';

/**
 * Provides an API to the Voter-Portal to communicate with the Voting-Server for all the voting phases described in the protocol.
 */

// Expose the OvApi object on the global window object
export class OnlineVotingApi {
    private static readonly workerWrapper: WorkerWrapper = WorkerWrapper.getInstance();

    /**
     * Authenticates the voter to the Voting-Server.
     *
     * @param {string} electionEventId - the related election event identifier.
     * @param {string} startVotingKey - the start voting key of a voter.
     * @param {string} [extendedAuthenticationFactorValue] - the extended authentication factor, such as a year of birth OR date of birth (optional).
     * @returns {Promise<AuthenticateVoterResponse>} the authenticateVoter response.
     */
    static authenticateVoter(
        electionEventId: string,
        startVotingKey: string,
        extendedAuthenticationFactorValue?: string,
    ): Promise<AuthenticateVoterResponse> {
        // @ts-ignore
        return this.workerWrapper.invoke(
            'authenticateVoter',
            electionEventId,
            startVotingKey,
            extendedAuthenticationFactorValue,
        );
    }

    /**
     * Sends the vote to the Voting-Server.
     *
     * @param {PresentationGroupAnswers[]} presentationGroupAnswers - the voter's answers.
     * @returns {Promise<SendVoteResponse>} - the sendVote response.
     */
    static sendVote(
        presentationGroupAnswers: PresentationGroupAnswers[],
    ): Promise<SendVoteResponse> {
        // @ts-ignore
        return this.workerWrapper.invoke<SendVoteResponse>('sendVote', presentationGroupAnswers);
    }

    /**
     * Prepares the vote inside the worker before it is submitted.
     *
     * @param {PresentationGroupAnswers[]} presentationGroupAnswers - the voter's answers.
     * @returns {Promise<void>} - resolves when the vote has been prepared.
     */
    static prepareVote(presentationGroupAnswers: PresentationGroupAnswers[]): Promise<void> {
        // @ts-ignore
        return this.workerWrapper.invoke<void>('prepareVote', presentationGroupAnswers);
    }

    /**
     * Cancels the currently prepared vote in the worker.
     *
     * @returns {Promise<void>} - resolves when the cache has been cleared.
     */
    static cancelPreparedVote(): Promise<void> {
        // @ts-ignore
        return this.workerWrapper.invoke<void>('cancelPreparedVote');
    }

    /**
     * Confirms the vote to the Voting-Server.
     *
     * @param {string} ballotCastingKey - the 'ballot casting key'.
     * @returns {Promise<ConfirmVoteResponse>} - the confirmVote response.
     */
    static confirmVote(ballotCastingKey: string): Promise<ConfirmVoteResponse> {
        // @ts-ignore
        return this.workerWrapper.invoke<ConfirmVoteResponse>('confirmVote', ballotCastingKey);
    }

    /**
     * Checks the browser compatibility	with the voting system.
     *
     * @returns {Promise<boolean>} - the compatibility flag.
     */
    static isBrowserCompatible(): Promise<boolean> {
        // @ts-ignore
        return this.workerWrapper.invoke<boolean>('isBrowserCompatible');
    }

    /**
     * Gets the Voter Portal configuration.
     * Handles the eGov token redirect flow:
     * - On first access (no token): fetches config, generates requestId, stores plain in localStorage, redirects to eGov portal with hashed requestId.
     * - On return from eGov portal (token+requestId present): validates requestId against hashed localStorage value, fetches config normally.
     *
     * @param {string} electionEventId - the election event id.
     * @param {string} [requestId] - the hashed request ID extracted from the return URL (optional).
     * @param {string} [eGovToken] - the eGov token received from the eGov portal (optional).
     * @returns {Promise<VoterPortalConfig>} - the configuration.
     */
    static async configureVoterPortal(
        electionEventId: string,
        requestId?: string,
        eGovToken?: string,
    ): Promise<VoterPortalConfig> {
        // Return from eGov Portal: validate the requestId against localStorage
        if (eGovToken && requestId) {
            this.validateRequestId(requestId);
            // @ts-ignore
            return await this.workerWrapper.invoke<VoterPortalConfig>(
                'configureVoterPortal',
                electionEventId,
                eGovToken,
            );
        }

        // Get config from server via worker
        // @ts-ignore
        const config: VoterPortalConfig = await this.workerWrapper.invoke<VoterPortalConfig>(
            'configureVoterPortal',
            electionEventId,
        );

        // First access with eGovToken authentication factor type: generate requestId and redirect to eGov portal.
        if (
            config.extendedAuthenticationFactorType === 'eGovToken' &&
            !eGovToken &&
            config.eGovTokenRedirectUrl
        ) {
            const requestId = crypto.randomUUID();
            localStorage.setItem('eGovPendingRequestId', requestId);

            const hashedId = this.digest(requestId);
            const encodedHashedId = encodeURIComponent(hashedId);

            const baseUrl = globalThis.location.href.split('#')[0];
            const returnUrl = `${baseUrl}#/init/${electionEventId}/${encodedHashedId}/`;

            const redirectUrl = new URL(config.eGovTokenRedirectUrl);
            redirectUrl.searchParams.set('eeId', electionEventId);
            redirectUrl.searchParams.set('requestId', encodedHashedId);
            redirectUrl.searchParams.set('returnUrl', encodeURIComponent(returnUrl));
            globalThis.location.href = redirectUrl.toString();

            // Return a never-resolving promise since the page is redirecting
            return new Promise(() => {});
        }

        return config;
    }

    /**
     * Clears all data from the session service.
     */
    static cleanSessionService(): void {
        // @ts-ignore
        this.workerWrapper.invoke<void>('cleanSessionService');
    }

    /**
     * Validates the hashed request ID against the plain request ID stored in localStorage.
     * Hashes the stored plain value and compares it with the received hash.
     * On success, removes the pending request ID from localStorage.
     */
    private static validateRequestId(requestId: string): void {
        const storedRequestId = localStorage.getItem('eGovPendingRequestId');
        if (!storedRequestId) {
            throw new Error('No pending requestId found.');
        }

        const storedHash = this.digest(storedRequestId);
        if (storedHash !== requestId) {
            throw new Error('requestId does not match the pending authentication.');
        }

        localStorage.removeItem('eGovPendingRequestId');
    }

    /**
     * Computes digest of the given string and returns the base64-encoded result.
     */
    private static digest(value: string): string {
        const data = ImmutableUint8Array.from(new TextEncoder().encode(value));
        const hash = new MessageDigest().digest(data);
        return new Base64Service().base64Encode(hash.value());
    }
}

(globalThis as any).OvApi = OnlineVotingApi;
