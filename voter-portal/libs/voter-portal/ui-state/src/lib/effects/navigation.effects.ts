/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { inject, Injectable } from '@angular/core';
import { Router } from '@angular/router';
import { Actions, createEffect, ofType } from '@ngrx/effects';
import { VotingRoutePath } from '@vp/voter-portal-util-types';
import { tap } from 'rxjs/operators';
import {
    CastActions,
    ChooseActions,
    ConfirmActions,
    InitializationActions,
    LegalTermsActions,
    ReviewActions,
    SharedActions,
    StartVotingActions,
    VerifyActions,
} from '../actions/shared-state.actions';

@Injectable()
export class NavigationEffects {
    private readonly actions$ = inject(Actions);
    private readonly router = inject(Router);

    navigateToError$ = createEffect(
        () =>
            this.actions$.pipe(
                ofType(InitializationActions.initializationFailed),
                tap(() => {
                    this.navigate(VotingRoutePath.Error);
                }),
            ),
        { dispatch: false },
    );

    navigateToLegalTerms$ = createEffect(
        () =>
            this.actions$.pipe(
                ofType(InitializationActions.initializationLoaded),
                tap(() => {
                    this.navigate(VotingRoutePath.LegalTerms);
                }),
            ),
        { dispatch: false },
    );

    navigateToStartVoting$ = createEffect(
        () =>
            this.actions$.pipe(
                ofType(SharedActions.loggedOut, LegalTermsActions.agreeClicked),
                tap(() => {
                    this.navigate(VotingRoutePath.StartVoting);
                }),
            ),
        { dispatch: false },
    );

    navigateToChoose$ = createEffect(
        () =>
            this.actions$.pipe(
                ofType(StartVotingActions.textsLoaded, ReviewActions.sealVoteCanceled),
                tap(() => {
                    this.navigate(VotingRoutePath.Choose);
                }),
            ),
        { dispatch: false },
    );

    navigateToReview$ = createEffect(
        () =>
            this.actions$.pipe(
                ofType(ChooseActions.reviewClicked),
                tap(() => {
                    this.navigate(VotingRoutePath.Review);
                }),
            ),
        { dispatch: false },
    );

    navigateToVerify$ = createEffect(
        () =>
            this.actions$.pipe(
                ofType(ReviewActions.sealedVoteLoaded, StartVotingActions.choiceReturnCodesLoaded),
                tap(() => {
                    this.navigate(VotingRoutePath.Verify);
                }),
            ),
        { dispatch: false },
    );

    navigateToCast$ = createEffect(
        () =>
            this.actions$.pipe(
                ofType(VerifyActions.codesVerified),
                tap(() => {
                    this.navigate(VotingRoutePath.Cast);
                }),
            ),
        { dispatch: false },
    );

    navigateToConfirm$ = createEffect(
        () =>
            this.actions$.pipe(
                ofType(CastActions.castVoteLoaded),
                tap(() => {
                    this.navigate(VotingRoutePath.Confirm);
                }),
            ),
        { dispatch: false },
    );

    navigateToFinalization$ = createEffect(
        () =>
            this.actions$.pipe(
                ofType(ConfirmActions.endClicked, StartVotingActions.voteCastReturnCodeLoaded),
                tap(() => {
                    this.navigate(VotingRoutePath.End);
                }),
            ),
        { dispatch: false },
    );

    private navigate(path: VotingRoutePath) {
        this.router.navigate([`/${path}`]);
    }
}
