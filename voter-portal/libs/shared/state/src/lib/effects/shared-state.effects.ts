/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
import { Injectable } from '@angular/core';
import { Router } from '@angular/router';
import { Actions, concatLatestFrom, createEffect, ofType } from '@ngrx/effects';
import { Store } from '@ngrx/store';
import { BackendService } from '@swiss-post/backend';
import {
  AuthenticateVoterResponseForCastVote,
  AuthenticateVoterResponseForSentVote,
  AuthenticateVoterResponseForUnsentVote,
  BackendError,
  Ballot,
  VotingCardState,
} from '@swiss-post/types';
import { from, merge, of } from 'rxjs';
import { catchError, exhaustMap, filter, map, share, tap } from 'rxjs/operators';
import {
  ChooseActions,
  LanguageSelectorActions,
  LegalTermsActions,
  ReviewActions,
  SharedActions,
  StartVotingActions,
  VerifyActions,
} from '../actions/shared-state.actions';

import * as SharedOperators from '../operators/shared-state.operators';
import * as SharedReducers from '../reducer/shared-state.reducer';
import * as SharedSelectors from '../selectors/shared-state.selectors';

@Injectable()
export class SharedStateEffects {
  clearBackendError$ = createEffect(() =>
    this.actions$.pipe(
      ofType(LegalTermsActions.agreeClicked),
      map(() => SharedActions.serverErrorCleared()),
    ),
  );

  translateBallot$ = createEffect(() =>
    this.actions$.pipe(
      ofType(LanguageSelectorActions.languageClicked),
      concatLatestFrom(() => [
        this.store.pipe(SharedOperators.getDefinedBallot),
        this.store.pipe(SharedOperators.getDefinedConfig),
      ]),
      exhaustMap(([ _action, ballot, config ]) =>
        from(this.backendService.translateBallot(ballot, config.lang)).pipe(
          map((ballot: Ballot) =>
            LanguageSelectorActions.ballotTranslated({ ballot }),
          ),
          catchError((error) =>
            of(LanguageSelectorActions.ballotTranslationFailed({ error })),
          ),
        ),
      ),
    ),
  );

  authenticateVoter$ = createEffect(() => {
    const authenticateVoter$ = this.actions$.pipe(
      ofType(StartVotingActions.startClicked),
      concatLatestFrom(() => this.store.select(SharedSelectors.getConfig)),
      exhaustMap(([ action, config ]) =>
        from(this.backendService.authenticateVoter(action.voter, config)).pipe(
          catchError(error => of(error)),
        ),
      ),
      share(),
    );

    const authenticationFailed$ = authenticateVoter$.pipe(
      filter(response => response instanceof BackendError),
      map((error) => StartVotingActions.authenticationFailed({ error })),
    );

    const ballotLoaded$ = authenticateVoter$.pipe(
      filter((response): response is AuthenticateVoterResponseForUnsentVote => {
        return response.votingCardState === VotingCardState.Initial;
      }),
      map(({ ballot }) => StartVotingActions.ballotLoaded({ ballot })),
    );

    const choiceReturnCodesLoaded$ = authenticateVoter$.pipe(
      filter((response): response is AuthenticateVoterResponseForSentVote => {
        return response.votingCardState === VotingCardState.Sent;
      }),
      map(({ choiceReturnCodes, ballot }) => {
        return StartVotingActions.choiceReturnCodesLoaded({ choiceReturnCodes, ballot });
      }),
    );

    const voteCastReturnCodeLoaded$ = authenticateVoter$.pipe(
      filter((response): response is AuthenticateVoterResponseForCastVote => {
        return response.votingCardState === VotingCardState.Confirmed;
      }),
      map(({ voteCastReturnCode }) => {
        return StartVotingActions.voteCastReturnCodeLoaded({ voteCastReturnCode });
      }),
    );

    return merge(ballotLoaded$, choiceReturnCodesLoaded$, voteCastReturnCodeLoaded$, authenticationFailed$);
  });

  sendVote$ = createEffect(() =>
    this.actions$.pipe(
      ofType(ReviewActions.sealVoteClicked),
      concatLatestFrom(() => [
        this.store.pipe(SharedOperators.getDefinedBallot),
        this.store.pipe(SharedOperators.getDefinedBallotUserData),
      ]),
      exhaustMap(([ _action, ballot, ballotUserData ]) =>
        from(this.backendService.sendVote(ballot, ballotUserData)).pipe(
          map((choiceReturnCodes) =>
            ReviewActions.sealedVoteLoaded({ choiceReturnCodes }),
          ),
          catchError((error) =>
            of(ReviewActions.sealedVoteLoadFailed({ error })),
          ),
        ),
      ),
    ),
  );

  confirmVote$ = createEffect(() =>
    this.actions$.pipe(
      ofType(VerifyActions.castVoteClicked),
      exhaustMap((action) =>
        from(this.backendService.confirmVote(action.confirmationKey)).pipe(
          map((voteCastReturnCode) =>
            VerifyActions.castVoteLoaded({ voteCastReturnCode }),
          ),
          catchError((error) =>
            of(VerifyActions.castVoteLoadFailed({ error })),
          ),
        ),
      ),
    ),
  );

  navigateToChoose$ = createEffect(
    () =>
      this.actions$.pipe(
        ofType(StartVotingActions.ballotLoaded),
        tap(() => this.router.navigate([ '/choose' ])),
      ),
    { dispatch: false },
  );

  navigateToReview$ = createEffect(
    () =>
      this.actions$.pipe(
        ofType(ChooseActions.reviewClicked),
        tap(() => this.router.navigate([ '/review' ])),
      ),
    { dispatch: false },
  );

  navigateToVerify$ = createEffect(
    () =>
      this.actions$.pipe(
        ofType(
          ReviewActions.sealedVoteLoaded,
          StartVotingActions.choiceReturnCodesLoaded,
        ),
        tap(() => this.router.navigate([ '/verify' ])),
      ),
    { dispatch: false },
  );

  navigateToConfirm$ = createEffect(
    () =>
      this.actions$.pipe(
        ofType(
          VerifyActions.castVoteLoaded,
          StartVotingActions.voteCastReturnCodeLoaded,
        ),
        tap(() => this.router.navigate([ '/confirm' ])),
      ),
    { dispatch: false },
  );

  constructor(
    private readonly actions$: Actions,
    private readonly store: Store<SharedReducers.SharedState>,
    private readonly backendService: BackendService,
    private readonly router: Router,
  ) {
  }
}
