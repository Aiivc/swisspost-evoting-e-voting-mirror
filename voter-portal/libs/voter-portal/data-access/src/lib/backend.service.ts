/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
	AuthenticateVoterResponse,
	ShortChoiceReturnCode,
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

	abstract sendVote(answers: PresentationGroupAnswers[]): Promise<ShortChoiceReturnCode[]>;

	abstract confirmVote(confirmationKey: string): Promise<string>;

	abstract isBrowserCompatible(): Promise<boolean>;

	abstract configureVoterPortal(
		electionEventId: string,
		requestId?: string,
		eGovToken?: string,
	): Promise<VoterPortalConfig>;

	abstract cleanSessionService(): void;
}
