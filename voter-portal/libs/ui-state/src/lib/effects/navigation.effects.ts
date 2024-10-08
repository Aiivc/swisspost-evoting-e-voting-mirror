/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Injectable, inject} from '@angular/core';
import {Router} from '@angular/router';
import {Actions, createEffect, ofType} from '@ngrx/effects';
import {tap} from 'rxjs/operators';
import {ChooseActions, LegalTermsActions, ReviewActions, SharedActions, StartVotingActions, VerifyActions,} from '@vp/ui-state';

@Injectable()
export class NavigationEffects {
	private readonly actions$ = inject(Actions);
	private readonly router = inject(Router);

	navigateToStartVoting$ = createEffect(
		() =>
			this.actions$.pipe(
				ofType(SharedActions.loggedOut, LegalTermsActions.agreeClicked),
				tap(() => {
					this.router.navigate(['/start-voting']).then((_) => {
					});
				})
			),
		{dispatch: false}
	);

	navigateToChoose$ = createEffect(
		() =>
			this.actions$.pipe(
				ofType(StartVotingActions.textsLoaded, ReviewActions.sealVoteCanceled),
				tap(() => {
					this.router.navigate(['/choose']).then((_) => {
					});
				})
			),
		{dispatch: false}
	);

	navigateToReview$ = createEffect(
		() =>
			this.actions$.pipe(
				ofType(ChooseActions.reviewClicked),
				tap(() => {
					this.router.navigate(['/review']).then((_) => {
					});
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
					this.router.navigate(['/verify']).then((_) => {
					});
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
					this.router.navigate(['/confirm']).then((_) => {
					});
				})
			),
		{dispatch: false}
	);
}
