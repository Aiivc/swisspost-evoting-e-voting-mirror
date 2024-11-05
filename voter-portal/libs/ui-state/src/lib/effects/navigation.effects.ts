/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {inject, Injectable} from '@angular/core';
import {Router} from '@angular/router';
import {Actions, createEffect, ofType} from '@ngrx/effects';
import {tap} from 'rxjs/operators';
import {ChooseActions, ConfirmActions, LegalTermsActions, ReviewActions, SharedActions, StartVotingActions, VerifyActions,} from '@vp/ui-state';

@Injectable()
export class NavigationEffects {
	private readonly actions$ = inject(Actions);
	private readonly router = inject(Router);

	navigateToStartVoting$ = createEffect(
		() =>
			this.actions$.pipe(
				ofType(SharedActions.loggedOut, LegalTermsActions.agreeClicked),
				tap(() => {
					void this.router.navigate(['/start-voting'])
				})
			),
		{dispatch: false}
	);

	navigateToChoose$ = createEffect(
		() =>
			this.actions$.pipe(
				ofType(StartVotingActions.textsLoaded, ReviewActions.sealVoteCanceled),
				tap(() => {
					void this.router.navigate(['/choose'])
				})
			),
		{dispatch: false}
	);

	navigateToReview$ = createEffect(
		() =>
			this.actions$.pipe(
				ofType(ChooseActions.reviewClicked),
				tap(() => {
					void this.router.navigate(['/review'])
				})
			),
		{dispatch: false}
	);

	navigateToVerify$ = createEffect(
		() =>
			this.actions$.pipe(
				ofType(
					ReviewActions.sealedVoteLoaded,
					StartVotingActions.shortChoiceReturnCodesLoaded
				),
				tap(() => {
					void this.router.navigate(['/verify'])
				})
			),
		{dispatch: false}
	);

	navigateToConfirm$ = createEffect(
		() =>
			this.actions$.pipe(
				ofType(
					VerifyActions.castVoteLoaded,
					StartVotingActions.voteCastReturnCodeLoaded
				),
				tap(() => {
					void this.router.navigate(['/confirm'])
				})
			),
		{dispatch: false}
	);

	navigateToFinalization$ = createEffect(
		() =>
			this.actions$.pipe(
				ofType(ConfirmActions.endClicked),
				tap(() => {
					void this.router.navigate(['/end']);
				})
			),
		{dispatch: false}
	);
}
