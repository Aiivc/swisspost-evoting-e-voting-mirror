/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {AuthenticateVoterResponse} from './authenticate-voter-response';
import {PresentationGroupAnswers} from 'e-voting-libraries-ui-kit';
import {ShortChoiceReturnCode} from './short-choice-return-code';
import {VoterPortalConfig} from './voter-portal-config';

export interface OvApi {
	authenticateVoter(
		electionEventId: string,
		svk: string,
		extendedFactor?: string,
	): Promise<AuthenticateVoterResponse>;

	sendVote(
		presentationGroupsAnswers: PresentationGroupAnswers[],
	): Promise<{ shortChoiceReturnCodes: ShortChoiceReturnCode[] }>;

	confirmVote(confirmationKey: string): Promise<{ voteCastReturnCode: string }>;

	isBrowserCompatible(): Promise<boolean>;

	configureVoterPortal(electionEventId: string, requestId?: string, eGovToken?: string): Promise<VoterPortalConfig>;

	cleanSessionService(): void;
}
