/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {RandomInt} from '@vp/shared-util-testing';
import {
	AuthenticateVoterResponse,
	BackendError,
	ErrorStatus,
	ShortChoiceReturnCode,
	VerificationCardState,
	Voter,
	VoterPortalConfig,
} from '@vp/voter-portal-util-types';
import {firstValueFrom, of} from 'rxjs';
import {delay, map} from 'rxjs/operators';
import {BackendService} from '@vp/voter-portal-data-access';
import * as mockPresentationGroups from './mock-presentation-groups.json';
import * as mockVoteTexts from './mock-vote-texts.json';
import * as mockElectionTexts from './mock-election-texts.json';
import * as mockVoterPortalConfig from './mock-voter-portal-configuration.json';
import {
	ElectionTexts,
	isVariantBallot,
	isVoteTexts,
	PresentationGroup,
	PresentationGroupAnswers,
	VoteTexts,
} from 'e-voting-libraries-ui-kit';

function generateId(length: number) {
	return Array.from({length}, () => RandomInt(10)).join('');
}

function throwBackendError(errorProperties: object) {
	const backendError = new BackendError();
	Object.assign(backendError, errorProperties);
	throw backendError;
}

class MockOvBackendService implements BackendService {
	get presentationGroups(): PresentationGroup[] {
		const presentationGroups = Array.from(mockPresentationGroups).map(pg => ({...pg})) as PresentationGroup[];
		presentationGroups[0].votesTexts = Array.from(mockVoteTexts) as VoteTexts[];
		presentationGroups[1].electionsTexts = Array.from(mockElectionTexts) as ElectionTexts[];
		return presentationGroups as PresentationGroup[];
	}

	get shortChoiceReturnCodes(): ShortChoiceReturnCode[] {
		const shortChoiceReturnCodes: ShortChoiceReturnCode[] = [];

		const texts: (VoteTexts | ElectionTexts)[] = [
			...(this.presentationGroups?.flatMap(presentationGroup => presentationGroup.votesTexts) ?? []),
			...(this.presentationGroups?.flatMap(presentationGroup => presentationGroup.electionsTexts) ?? []),
		];
		texts.forEach((text) => {
			if (isVoteTexts(text)) {
				text.ballots.forEach((ballot) => {
					if (isVariantBallot(ballot)) {
						ballot.standardQuestions.forEach((question) =>
							shortChoiceReturnCodes.push({
								questionIdentification: question.questionIdentification,
								shortChoiceReturnCode: generateId(4),
							}),
						);
						ballot.tieBreakQuestions?.forEach((question) =>
							shortChoiceReturnCodes.push({
								questionIdentification: question.questionIdentification,
								shortChoiceReturnCode: generateId(4),
							}),
						);
					} else {
						shortChoiceReturnCodes.push({
							questionIdentification: ballot.questionIdentification,
							shortChoiceReturnCode: generateId(4),
						});
					}
				});
			} else {
				text.electionsInformation.forEach((electionInformation) => {
					if (electionInformation.lists.length > 0) {
						shortChoiceReturnCodes.push({
							electionIdentification:
							electionInformation.election.electionIdentification,
							shortChoiceReturnCode: generateId(4),
						});
					}
					electionInformation.emptyList.emptyPositions.forEach(
						(emptyPosition) =>
							shortChoiceReturnCodes.push({
								electionIdentification:
								electionInformation.election.electionIdentification,
								position: emptyPosition.positionOnList,
								shortChoiceReturnCode: generateId(4),
							}),
					);
				});
			}
		});

		return shortChoiceReturnCodes;
	}

	get writeInAlphabet(): string {
		return "# '(),-./0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz ¢ŠšŽžŒœŸÀÁÂÃÄÅÆÇÈÉÊËÌÍÎÏÐÑÒÓÔÕÖØÙÚÛÜÝÞßàáâãäåæçèéêëìíîïðñòóôõöøùúûüýþÿ";
	}

	async authenticateVoter(
		// eslint-disable-next-line @typescript-eslint/no-unused-vars
		voter: Voter,
		config: VoterPortalConfig,
	): Promise<AuthenticateVoterResponse> {
		if (voter.startVotingKey.startsWith('sent')) {
			const verifyResponse$ = of({
				verificationCardState: VerificationCardState.SENT,
				presentationGroups: this.presentationGroups,
				writeInAlphabet: this.writeInAlphabet,
				shortChoiceReturnCodes: this.shortChoiceReturnCodes,
			}).pipe(delay(500));

			return firstValueFrom(verifyResponse$);
		}

		if (voter.startVotingKey.startsWith('confirmed')) {
			const confirmResponse$ = of({
				verificationCardState: VerificationCardState.CONFIRMED,
				voteCastReturnCode: generateId(8),
			}).pipe(delay(500));

			return firstValueFrom(confirmResponse$);
		}

		const chooseResponse$ = of({
			verificationCardState: VerificationCardState.INITIAL,
			presentationGroups: this.presentationGroups,
			writeInAlphabet: this.writeInAlphabet,
		}).pipe(
			map((ballot) => {
				if (voter.startVotingKey.startsWith('ea')) {
					throwBackendError({
						numberOfRemainingAttempts: 3,
						errorStatus: ErrorStatus.ExtendedFactorInvalid,
					});
				} else if (voter.startVotingKey.startsWith('max')) {
					throwBackendError({
						errorStatus: ErrorStatus.AuthenticationAttemptsExceeded,
					});
				} else if (voter.startVotingKey.startsWith('svk')) {
					throwBackendError({
						errorStatus: ErrorStatus.StartVotingKeyInvalid,
					});
				} else if (voter.startVotingKey.startsWith('blocked')) {
					throwBackendError({
						errorStatus: ErrorStatus.VotingCardBlocked,
					});
				}

				return ballot;
			}),
			delay(500),
		);

		return firstValueFrom(chooseResponse$);
	}

	async sendVote(presentationGroupsAnswers: PresentationGroupAnswers[]): Promise<ShortChoiceReturnCode[]> {
		console.log(presentationGroupsAnswers);
		const shortChoiceReturnCodes$ = of(this.shortChoiceReturnCodes).pipe(
			delay(3000),
			map((sendVoteResponse) => {
				return sendVoteResponse;
			}),
		);

		return firstValueFrom(shortChoiceReturnCodes$);
	}

	confirmVote(confirmationKey: string): Promise<string> {
		const confirmationCode$ = of(generateId(8)).pipe(
			delay(500),
			map((voteCastReturnCode) => {
				if (confirmationKey.startsWith('9')) {
					throwBackendError({
						errorStatus: ErrorStatus.ConnectionError,
					});
				} else if (confirmationKey.startsWith('8')) {
					throwBackendError({
						numberOfRemainingAttempts: 3,
						errorStatus: ErrorStatus.ConfirmationKeyInvalid,
					});
				} else if (confirmationKey.startsWith('7')) {
					throwBackendError({
						errorStatus: ErrorStatus.ConfirmationAttemptsExceeded,
					});
				}
				return voteCastReturnCode;
			}),
		);

		return firstValueFrom(confirmationCode$);
	}

	isBrowserCompatible(): Promise<boolean> {
		return Promise.resolve(false);
	}

	configureVoterPortal(electionEventId: string): Promise<VoterPortalConfig> {
		const voterPortalConfig$ = of(
			Object.assign({}, mockVoterPortalConfig as VoterPortalConfig, {
				electionEventId: electionEventId,
			}),
		).pipe(
			delay(1500),
			map((voterPortalConfig) => {
				if (electionEventId.startsWith('9')) {
					throwBackendError({
						errorStatus: ErrorStatus.ConnectionError,
					});
				}
				if (electionEventId.startsWith('8')) {
					throwBackendError({
						errorStatus: ErrorStatus.VotingClientTimeError,
					});
				}
				return voterPortalConfig;
			}),
		);

		return firstValueFrom(voterPortalConfig$);
	}

	cleanSessionService(): void {
		/* do nothing */
	}
}

export {MockOvBackendService as OvBackendService};
