/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {AuthenticateVoterResponse, BackendConfig, ShortChoiceReturnCode, Voter, VoterAnswers} from '@vp/util-types';

export abstract class BackendService {
	/**
	 * @throws BackendError
	 */
	abstract authenticateVoter(
		voter: Voter,
		config: BackendConfig
	): Promise<AuthenticateVoterResponse>;

	abstract sendVote(
		answers: VoterAnswers,
	): Promise<ShortChoiceReturnCode[]>;

	abstract confirmVote(confirmationKey: string): Promise<string>;

	abstract isBrowserCompatible(): Promise<boolean>;
}
