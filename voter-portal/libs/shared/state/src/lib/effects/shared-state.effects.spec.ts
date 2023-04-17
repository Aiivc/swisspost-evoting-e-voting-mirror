/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { provideMockActions } from '@ngrx/effects/testing';
import { Action } from '@ngrx/store';
import { provideMockStore } from '@ngrx/store/testing';
import { BackendService } from '@swiss-post/backend';
import { AuthenticateVoterResponse, BackendError, Ballot, Voter, VotingCardState } from '@swiss-post/types';
import { cold, hot } from 'jasmine-marbles';
import { Observable, of } from 'rxjs';
import { StartVotingActions } from '../actions/shared-state.actions';

import { SharedStateEffects } from './shared-state.effects';

describe('SharedStateEffects', () => {
  let actions$: Observable<Action>;
  let effects: SharedStateEffects;
  let backendService: BackendService;
  let router: Router;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [
        RouterTestingModule,
      ],
      providers: [
        SharedStateEffects,
        provideMockActions(() => actions$),
        provideMockStore(),
        BackendService,
      ],
    });

    effects = TestBed.inject(SharedStateEffects);
    backendService = TestBed.inject(BackendService);
    router = TestBed.inject(Router);
    router.navigate = jest.fn();
  });

  describe('authenticateVoter$', () => {
    let authenticateVoter: jest.Mock;

    beforeEach(() => {
      backendService.authenticateVoter = authenticateVoter = jest.fn();

      // stream to simulate user clicking "Start" after entering authentification data
      actions$ = hot('-a', {
        a: StartVotingActions.startClicked({ voter: {} as Voter }),
      });
    });

    it('should load the ballot when the voting card is in its initial state', () => {
      const mockBallot = { id: 'mockBallot' } as Ballot;
      const mockAuthenticateVoterResponse: AuthenticateVoterResponse = {
        votingCardState: VotingCardState.Initial,
        ballot: mockBallot,
      };

      authenticateVoter.mockReturnValueOnce(cold('--a|', { a: mockAuthenticateVoterResponse }));

      const expected = hot('---a', {
        a: StartVotingActions.ballotLoaded({ ballot: mockBallot }),
      });

      expect(effects.authenticateVoter$).toBeObservable(expected);
    });

    it('should load the ballot and the choice return codes when the vote is sent', () => {
      const mockBallot = { id: 'mockBallot' } as Ballot;
      const mockChoiceReturnCodes = [ 'mockChoiceReturnCode' ];
      const mockAuthenticateVoterResponse: AuthenticateVoterResponse = {
        votingCardState: VotingCardState.Sent,
        ballot: mockBallot,
        choiceReturnCodes: mockChoiceReturnCodes,
      };

      authenticateVoter.mockReturnValueOnce(cold('--a|', { a: mockAuthenticateVoterResponse }));

      const expected = hot('---a', {
        a: StartVotingActions.choiceReturnCodesLoaded({
          ballot: mockBallot,
          choiceReturnCodes: mockChoiceReturnCodes,
        }),
      });

      expect(effects.authenticateVoter$).toBeObservable(expected);
    });

    it('should load the vote cast return code when the vote is confirmed', () => {
      const mockVoteCastReturnCode = 'mockVoteCastReturnCode';
      const mockAuthenticateVoterResponse: AuthenticateVoterResponse = {
        votingCardState: VotingCardState.Confirmed,
        voteCastReturnCode: mockVoteCastReturnCode,
      };

      authenticateVoter.mockReturnValueOnce(cold('--a|', { a: mockAuthenticateVoterResponse }));

      const expected = hot('---a', {
        a: StartVotingActions.voteCastReturnCodeLoaded({ voteCastReturnCode: mockVoteCastReturnCode }),
      });

      expect(effects.authenticateVoter$).toBeObservable(expected);
    });

    it('should error', () => {
      const mockBackendError = new BackendError();

      authenticateVoter.mockReturnValueOnce(cold('--a|', { a: mockBackendError }));

      const expected = hot('---a', {
        a: StartVotingActions.authenticationFailed({ error: mockBackendError }),
      });

      expect(effects.authenticateVoter$).toBeObservable(expected);
    });
  });

  describe('navigateToChoose$', () => {
    it('should navigate to the choose page after the ballot has been loaded', () => {
      actions$ = of(StartVotingActions.ballotLoaded({ ballot: {} as Ballot }));

      effects.navigateToChoose$.subscribe();

      expect(router.navigate).toHaveBeenNthCalledWith(1, [ '/choose' ]);
    });
  });

  describe('navigateToVerify$', () => {
    it('should navigate to the verify page after the choice return codes have been loaded', () => {
      actions$ = of(StartVotingActions.choiceReturnCodesLoaded({ ballot: {} as Ballot, choiceReturnCodes: [] }));

      effects.navigateToVerify$.subscribe();

      expect(router.navigate).toHaveBeenNthCalledWith(1, [ '/verify' ]);
    });
  });

  describe('navigateToConfirm$', () => {
    it('should navigate to the confirm page after the vote cast return code has been loaded', () => {
      actions$ = of(StartVotingActions.voteCastReturnCodeLoaded({ voteCastReturnCode: '' }));

      effects.navigateToConfirm$.subscribe();

      expect(router.navigate).toHaveBeenNthCalledWith(1, [ '/confirm' ]);
    });
  });
});
