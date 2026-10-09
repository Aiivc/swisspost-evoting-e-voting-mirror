/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { RandomBetween, RandomInt } from '@vp/shared-util-testing';
import { BackendService } from '@vp/voter-portal-data-access';
import {
    AbstentionChoiceReturnCode,
    AuthenticateVoterResponse,
    BackendError,
    ConfirmVoteResponse,
    ErrorStatus,
    SendVoteResponse,
    ShortChoiceReturnCode,
    VerificationCardState,
    Voter,
    VoterPortalConfig,
} from '@vp/voter-portal-util-types';
import {
    ElectionTexts,
    isVariantBallot,
    isVoteTexts,
    PresentationGroup,
    PresentationGroupAnswers,
    VoteTexts,
} from 'e-voting-libraries-ui-kit';
import { firstValueFrom, map, of } from 'rxjs';
import { delay } from 'rxjs/operators';
import * as mockElectionTexts from './mock-election-texts.json';
import * as mockPresentationGroups from './mock-presentation-groups.json';
import * as mockVoteTexts from './mock-vote-texts.json';
import * as mockVoterPortalConfig from './mock-voter-portal-configuration.json';

function generateId(length: number) {
    return Array.from({ length }, () => RandomInt(10)).join('');
}

function throwBackendError(errorProperties: object) {
    const backendError = new BackendError();
    Object.assign(backendError, errorProperties);
    throw backendError;
}

class MockOvBackendService implements BackendService {
    get presentationGroups(): PresentationGroup[] {
        const presentationGroups = Array.from(mockPresentationGroups).map(pg => ({
            ...pg,
        })) as PresentationGroup[];
        presentationGroups[0].votesTexts = Array.from(mockVoteTexts) as VoteTexts[];
        const [first, ...others] = Array.from(mockElectionTexts) as ElectionTexts[];
        presentationGroups[1].electionsTexts = [first];
        presentationGroups[2].electionsTexts = others;
        return presentationGroups;
    }

    get shortChoiceReturnCodes(): ShortChoiceReturnCode[] {
        const shortChoiceReturnCodes: ShortChoiceReturnCode[] = [];
        const presentationGroups = this.presentationGroups;

        const texts: (VoteTexts | ElectionTexts)[] = [
            ...presentationGroups.flatMap(presentationGroup => presentationGroup.votesTexts),
            ...presentationGroups.flatMap(presentationGroup => presentationGroup.electionsTexts),
        ];
        texts.forEach(text => {
            if (isVoteTexts(text)) {
                text.ballots.forEach(ballot => {
                    if (isVariantBallot(ballot)) {
                        ballot.standardQuestions.forEach(question =>
                            shortChoiceReturnCodes.push({
                                questionIdentification: question.questionIdentification,
                                shortChoiceReturnCode: generateId(4),
                            }),
                        );
                        ballot.tieBreakQuestions?.forEach(question =>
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
                text.electionsInformation.forEach(electionInformation => {
                    if (electionInformation.lists.length > 0) {
                        shortChoiceReturnCodes.push({
                            electionIdentification:
                                electionInformation.election.electionIdentification,
                            shortChoiceReturnCode: generateId(4),
                        });
                    }
                    electionInformation.emptyList.emptyPositions.forEach(emptyPosition =>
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

    private getAbstentionChoiceReturnCodes(
        presentationGroupAnswers?: PresentationGroupAnswers[],
    ): AbstentionChoiceReturnCode[] {
        const abstentionByGroup = presentationGroupAnswers?.reduce((map, answer) => {
            return map.set(answer.presentationGroupIdentification, answer.abstention);
        }, new Map<string, boolean>());

        return this.presentationGroups
            .map(presentationGroup => presentationGroup.presentationGroupIdentification)
            .filter(presentationGroupIdentification =>
                abstentionByGroup
                    ? abstentionByGroup.get(presentationGroupIdentification)
                    : RandomBetween(true, false),
            )
            .map(presentationGroupIdentification => ({
                presentationGroupIdentification,
                abstentionChoiceReturnCode: generateId(6),
            }));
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
                abstentionChoiceReturnCodes: this.getAbstentionChoiceReturnCodes(),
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
            map(ballot => {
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

    async prepareVote(
        // eslint-disable-next-line @typescript-eslint/no-unused-vars
        presentationGroupsAnswers: PresentationGroupAnswers[],
    ): Promise<void> {
        return;
    }

    async cancelPreparedVote(): Promise<void> {
        return;
    }

    async sendVote(
        presentationGroupsAnswers: PresentationGroupAnswers[],
    ): Promise<SendVoteResponse> {
        return firstValueFrom(
            of({
                shortChoiceReturnCodes: this.shortChoiceReturnCodes,
                abstentionChoiceReturnCodes:
                    this.getAbstentionChoiceReturnCodes(presentationGroupsAnswers),
                idempotentResponse: false,
            }).pipe(delay(3000)),
        );
    }

    confirmVote(confirmationKey: string): Promise<ConfirmVoteResponse> {
        const confirmationCode$ = of(generateId(8)).pipe(
            delay(500),
            map(voteCastReturnCode => {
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
                return {
                    voteCastReturnCode,
                    idempotentResponse: false,
                };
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
            map(voterPortalConfig => {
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

export { MockOvBackendService as OvBackendService };
