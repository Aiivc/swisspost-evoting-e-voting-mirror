/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Injectable } from '@angular/core';
import {
    AuthenticateVoterResponse,
    BackendError,
    ConfirmVoteResponse,
    OvApi,
    SendVoteResponse,
    Voter,
    VoterPortalConfig,
} from '@vp/voter-portal-util-types';
import { BackendService } from '@vp/voter-portal-data-access';
import { PresentationGroupAnswers } from 'e-voting-libraries-ui-kit';

declare global {
    const OvApi: () => OvApi;

    interface Window {
        OvApi: OvApi;
    }
}

@Injectable({
    providedIn: 'root',
})
export class OvBackendService implements BackendService {
    private get ovApi(): OvApi {
        return globalThis.window.OvApi;
    }

    async authenticateVoter(
        voter: Voter,
        config: VoterPortalConfig,
    ): Promise<AuthenticateVoterResponse> {
        try {
            return await this.ovApi.authenticateVoter(
                config.electionEventId,
                voter.startVotingKey.toLowerCase(),
                voter.extendedFactor ?? undefined,
            );
        } catch (error) {
            throw new BackendError(error);
        }
    }

    async prepareVote(presentationGroupsAnswers: PresentationGroupAnswers[]): Promise<void> {
        try {
            return await this.ovApi.prepareVote(presentationGroupsAnswers);
        } catch (error) {
            throw new BackendError(error);
        }
    }

    async cancelPreparedVote(): Promise<void> {
        try {
            return await this.ovApi.cancelPreparedVote();
        } catch (error) {
            throw new BackendError(error);
        }
    }

    async sendVote(
        presentationGroupsAnswers: PresentationGroupAnswers[],
    ): Promise<SendVoteResponse> {
        try {
            return await this.ovApi.sendVote(presentationGroupsAnswers);
        } catch (error) {
            throw new BackendError(error);
        }
    }

    async confirmVote(confirmationKey: string): Promise<ConfirmVoteResponse> {
        try {
            return await this.ovApi.confirmVote(confirmationKey);
        } catch (error) {
            throw new BackendError(error);
        }
    }

    async isBrowserCompatible(): Promise<boolean> {
        try {
            return await this.ovApi.isBrowserCompatible();
        } catch (error) {
            throw new BackendError(error);
        }
    }

    async configureVoterPortal(
        electionEventId: string,
        requestId?: string,
        eGovToken?: string,
    ): Promise<VoterPortalConfig> {
        try {
            return await this.ovApi.configureVoterPortal(electionEventId, requestId, eGovToken);
        } catch (error) {
            throw new BackendError(error);
        }
    }

    cleanSessionService(): void {
        this.ovApi.cleanSessionService();
    }
}
