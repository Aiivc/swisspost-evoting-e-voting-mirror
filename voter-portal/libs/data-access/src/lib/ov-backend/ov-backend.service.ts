/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Injectable} from '@angular/core';
import {AuthenticateVoterResponse, BackendConfig, BackendError, OvApi, ShortChoiceReturnCode, Voter, VoterAnswers,} from '@vp/util-types';
import {BackendService} from '@vp/data-access';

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
		return window.OvApi;
	}

	async authenticateVoter(
		voter: Voter,
		config: BackendConfig
	): Promise<AuthenticateVoterResponse> {
		let authenticateVoterResponse: AuthenticateVoterResponse;
		try {
			authenticateVoterResponse = await this.ovApi.authenticateVoter(
				voter.startVotingKey.toLowerCase(),
				voter.extendedFactor,
				config.electionEventId,
				config.identification
			);
		} catch (error) {
			throw new BackendError(error);
		}

		return authenticateVoterResponse;
	}

	async sendVote(
		answers: VoterAnswers
	): Promise<ShortChoiceReturnCode[]> {
		try {
			const {shortChoiceReturnCodes} = await this.ovApi.sendVote(answers);
			return shortChoiceReturnCodes;
		} catch (error) {
			throw new BackendError(error);
		}
	}

	async confirmVote(confirmationKey: string): Promise<string> {
		try {
			const {voteCastReturnCode} = await this.ovApi.confirmVote(
				confirmationKey
			);
			return voteCastReturnCode;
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
}
