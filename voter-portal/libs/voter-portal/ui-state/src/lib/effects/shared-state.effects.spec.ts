/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { TestBed } from '@angular/core/testing';
import { provideMockActions } from '@ngrx/effects/testing';
import { Action } from '@ngrx/store';
import { provideMockStore } from '@ngrx/store/testing';
import { BackendService } from '@vp/voter-portal-data-access';
import {
    AuthenticateVoterResponse,
    BackendError,
    ExtendedAuthenticationFactorType,
    VerificationCardState,
    Voter,
    VoterPortalConfig,
} from '@vp/voter-portal-util-types';
import { cold, hot } from 'jest-marbles';
import { Observable, Subject } from 'rxjs';
import { ChooseActions, ReviewActions, StartVotingActions } from '@vp/voter-portal-ui-state';

import { SharedStateEffects } from './shared-state.effects';
import { MockProvider } from 'ng-mocks';
import { ConfigurationService } from '@vp/voter-portal-ui-services';
import { RandomElectionEventId } from '@vp/shared-util-testing';
import { VoterAnswers } from 'e-voting-libraries-ui-kit';

describe('SharedStateEffects', () => {
    let actions$: Observable<Action>;
    let actionsSubject: Subject<Action>;
    let effects: SharedStateEffects;
    let backendService: BackendService;
    let voterPortalConfig: VoterPortalConfig;
    let voterAnswers: VoterAnswers;

    beforeEach(() => {
        actionsSubject = new Subject<Action>();
        actions$ = actionsSubject;
        voterAnswers = {
            presentationGroupAnswers: [],
        } as VoterAnswers;

        voterPortalConfig = {
            extendedAuthenticationFactorType: ExtendedAuthenticationFactorType.BirthYear,
            contestsCapabilities: {
                writeIns: true,
            },
            requestTimeout: {
                authenticateVoter: 30000,
                sendVote: 120000,
                confirmVote: 120000,
            },
            header: {
                logo: '',
                logoHeight: { desktop: 0, mobile: 0 },
            },
            electionEventId: RandomElectionEventId(),
            favicon: '',
        };

        TestBed.configureTestingModule({
            providers: [
                SharedStateEffects,
                provideMockActions(() => actions$),
                provideMockStore(),
                BackendService,
                MockProvider(ConfigurationService, voterPortalConfig),
            ],
        });

        effects = TestBed.inject(SharedStateEffects);
        backendService = TestBed.inject(BackendService);
        backendService.prepareVote = jest.fn();
        backendService.cancelPreparedVote = jest.fn();
    });

    describe('authenticateVoter$', () => {
        let authenticateVoter: jest.Mock;

        beforeEach(() => {
            backendService.authenticateVoter = authenticateVoter = jest.fn();
            backendService.cleanSessionService = jest.fn();

            // stream to simulate user clicking "Start" after entering authentication data
            actions$ = hot('-a', {
                a: StartVotingActions.startClicked({ voter: {} as Voter }),
            });
        });

        it('should load the texts when the voting card is in its initial state', () => {
            const mockAuthenticateVoterResponse: AuthenticateVoterResponse = {
                verificationCardState: VerificationCardState.INITIAL,
                presentationGroups: [],
                writeInAlphabet: '',
            };

            authenticateVoter.mockReturnValueOnce(
                cold('--a|', { a: mockAuthenticateVoterResponse }),
            );

            const expected = hot('---a', {
                a: StartVotingActions.textsLoaded({
                    presentationGroups: [],
                    writeInAlphabet: '',
                }),
            });

            expect(effects.authenticateVoter$).toBeObservable(expected);
        });

        it('should load the texts and the short choice return codes when the vote is sent', () => {
            const mockShortChoiceReturnCodes = [
                {
                    questionIdentification: 'mockQuestionIdentification',
                    shortChoiceReturnCode: 'mockChoiceReturnCode',
                },
            ];
            const mockAbstentionChoiceReturnCodes = [
                {
                    presentationGroupIdentification: 'mockPresentationGroupIdentification',
                    abstentionChoiceReturnCode: 'mockAbstentionChoiceReturnCode',
                },
            ];
            const mockAuthenticateVoterResponse: AuthenticateVoterResponse = {
                verificationCardState: VerificationCardState.SENT,
                presentationGroups: [],
                writeInAlphabet: '',
                shortChoiceReturnCodes: mockShortChoiceReturnCodes,
                abstentionChoiceReturnCodes: mockAbstentionChoiceReturnCodes,
            };

            authenticateVoter.mockReturnValueOnce(
                cold('--a|', { a: mockAuthenticateVoterResponse }),
            );

            const expected = hot('---a', {
                a: StartVotingActions.choiceReturnCodesLoaded({
                    presentationGroups: [],
                    writeInAlphabet: '',
                    abstentionChoiceReturnCodes: mockAbstentionChoiceReturnCodes,
                    shortChoiceReturnCodes: mockShortChoiceReturnCodes,
                }),
            });

            expect(effects.authenticateVoter$).toBeObservable(expected);
        });

        it('should load the vote cast return code when the vote is confirmed', () => {
            const mockVoteCastReturnCode = 'mockVoteCastReturnCode';
            const mockAuthenticateVoterResponse: AuthenticateVoterResponse = {
                verificationCardState: VerificationCardState.CONFIRMED,
                voteCastReturnCode: mockVoteCastReturnCode,
            };

            authenticateVoter.mockReturnValueOnce(
                cold('--a|', { a: mockAuthenticateVoterResponse }),
            );

            const expected = hot('---a', {
                a: StartVotingActions.voteCastReturnCodeLoaded({
                    voteCastReturnCode: mockVoteCastReturnCode,
                }),
            });

            expect(effects.authenticateVoter$).toBeObservable(expected);
        });

        it('should error', () => {
            const mockBackendError = new BackendError();

            authenticateVoter.mockReturnValueOnce(cold('--a|', { a: mockBackendError }));

            const expected = hot('---a', {
                a: StartVotingActions.authenticationFailed({
                    error: mockBackendError,
                }),
            });

            expect(effects.authenticateVoter$).toBeObservable(expected);
        });
    });

    describe('prepareVote$', () => {
        it('should emit success when the vote preparation succeeds', async () => {
            backendService.prepareVote = jest.fn().mockResolvedValue(undefined);
            const emittedActions: Action[] = [];
            const subscription = effects.prepareVote$.subscribe(action => {
                emittedActions.push(action);
            });

            actionsSubject.next(ChooseActions.reviewClicked({ voterAnswers }));
            await Promise.resolve();
            await Promise.resolve();

            expect(emittedActions).toEqual([ReviewActions.prepareVoteSucceeded()]);

            subscription.unsubscribe();
        });

        it('should emit failure when the vote preparation fails', async () => {
            const backendError = new BackendError();
            backendService.prepareVote = jest.fn().mockRejectedValue(backendError);
            const emittedActions: Action[] = [];
            const subscription = effects.prepareVote$.subscribe(action => {
                emittedActions.push(action);
            });

            actionsSubject.next(ChooseActions.reviewClicked({ voterAnswers }));
            await Promise.resolve();
            await Promise.resolve();

            expect(emittedActions).toEqual([
                ReviewActions.prepareVoteFailed({ error: backendError }),
            ]);

            subscription.unsubscribe();
        });

        it('should ignore a stale preparation result after the voter cancels', async () => {
            let resolvePrepareVote!: () => void;
            backendService.prepareVote = jest.fn().mockReturnValue(
                new Promise<void>(resolve => {
                    resolvePrepareVote = resolve;
                }),
            );
            const emittedActions: Action[] = [];
            const subscription = effects.prepareVote$.subscribe(action => {
                emittedActions.push(action);
            });

            actionsSubject.next(ChooseActions.reviewClicked({ voterAnswers }));
            actionsSubject.next(ReviewActions.sealVoteCanceled());
            resolvePrepareVote();
            await Promise.resolve();
            await Promise.resolve();

            expect(emittedActions).toEqual([]);

            subscription.unsubscribe();
        });
    });

    describe('cancelPreparedVote$', () => {
        it('should cancel the prepared vote when the user leaves the review page', async () => {
            backendService.cancelPreparedVote = jest.fn().mockResolvedValue(undefined);
            const subscription = effects.cancelPreparedVote$.subscribe();

            actionsSubject.next(ReviewActions.sealVoteCanceled());
            await Promise.resolve();
            await Promise.resolve();

            expect(backendService.cancelPreparedVote).toHaveBeenCalledTimes(1);

            subscription.unsubscribe();
        });
    });
});
