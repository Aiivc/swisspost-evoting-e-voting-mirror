/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
    AuthenticateVoterResponse,
    ConfirmVoteResponse,
    SendVoteResponse,
    Voter,
    VoterPortalConfig,
} from '@vp/voter-portal-util-types';
import { PresentationGroupAnswers } from 'e-voting-libraries-ui-kit';

export abstract class BackendService {
    /**
     * @throws BackendError
     */
    abstract authenticateVoter(
        voter: Voter,
        config: VoterPortalConfig,
    ): Promise<AuthenticateVoterResponse>;

    abstract prepareVote(presentationGroupAnswers: PresentationGroupAnswers[]): Promise<void>;

    abstract cancelPreparedVote(): Promise<void>;

    abstract sendVote(
        presentationGroupAnswers: PresentationGroupAnswers[],
    ): Promise<SendVoteResponse>;

    abstract confirmVote(confirmationKey: string): Promise<ConfirmVoteResponse>;

    abstract isBrowserCompatible(): Promise<boolean>;

    abstract configureVoterPortal(
        electionEventId: string,
        requestId?: string,
        eGovToken?: string,
    ): Promise<VoterPortalConfig>;

    abstract cleanSessionService(): void;
}
