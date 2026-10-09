/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { AuthenticateVoterResponse } from './authenticate-voter-response';
import { PresentationGroupAnswers } from 'e-voting-libraries-ui-kit';
import { SendVoteResponse } from './send-vote-response';
import { VoterPortalConfig } from './voter-portal-config';
import { ConfirmVoteResponse } from './confirm-vote-response';

export interface OvApi {
    authenticateVoter(
        electionEventId: string,
        svk: string,
        extendedFactor?: string,
    ): Promise<AuthenticateVoterResponse>;

    prepareVote(presentationGroupsAnswers: PresentationGroupAnswers[]): Promise<void>;

    cancelPreparedVote(): Promise<void>;

    sendVote(presentationGroupsAnswers: PresentationGroupAnswers[]): Promise<SendVoteResponse>;

    confirmVote(confirmationKey: string): Promise<ConfirmVoteResponse>;

    isBrowserCompatible(): Promise<boolean>;

    configureVoterPortal(
        electionEventId: string,
        requestId?: string,
        eGovToken?: string,
    ): Promise<VoterPortalConfig>;

    cleanSessionService(): void;
}
