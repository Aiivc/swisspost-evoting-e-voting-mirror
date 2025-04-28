/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {NgModule} from '@angular/core';
import {PreloadAllModules, RouterModule, Routes} from '@angular/router';
import {PageNotFoundComponent} from './page-not-found/page-not-found.component';
import {FinalizationPageComponent} from "./finalization-page/finalization-page.component";
import {InitializationPageComponent} from "./intialization-page/initialization-page.component";
import {BackAction, RouteData, VotingStep} from "@vp/util-types";
import {areLegalTermsAccepted, confirmDeactivationIfNeeded, isConfigLoaded, isElectionEventIdValid} from "@vp/ui-guards";
import {ChooseComponent} from "@vp/step-choose";
import {ConfirmComponent} from "@vp/step-confirm";
import {LegalTermsComponent} from "@vp/step-legal-terms";
import {ReviewComponent} from "@vp/step-review";
import {StartVotingComponent} from "@vp/step-start-voting";
import {VerifyComponent} from "@vp/step-verify";
import {CastComponent} from "../../libs/step-cast/src/lib/cast/cast.component";

export const routes: Routes = [
	{
		path: '',
		pathMatch: 'full',
		component: PageNotFoundComponent,
		data: {headerOnly: true}
	},
	{
		path: `init/:electionEventId`,
		data: {
			reachableSteps: [VotingStep.LegalTerms],
			noHeader: true
		} as RouteData,
		canActivate: [isElectionEventIdValid],
		canDeactivate: [confirmDeactivationIfNeeded],
		component: InitializationPageComponent,
	},
	{
		path: VotingStep.LegalTerms,
		data: {
			reachableSteps: [VotingStep.StartVoting],
		} as RouteData,
		canActivate: [isConfigLoaded],
		canDeactivate: [confirmDeactivationIfNeeded],
		component: LegalTermsComponent,
	},
	{
		path: '',
		canActivateChild: [areLegalTermsAccepted],
		canDeactivate: [confirmDeactivationIfNeeded],
		children: [
			{
				path: VotingStep.StartVoting,
				data: {
					reachableSteps: [VotingStep.LegalTerms],
					backAction: BackAction.GoToLegalTermsPage,
				} as RouteData,
				component: StartVotingComponent,
			},
			{
				path: VotingStep.Choose,
				data: {
					reachableSteps: [VotingStep.Review],
					backAction: BackAction.ShowCancelVoteDialog,
				} as RouteData,
				component: ChooseComponent,
			},
			{
				path: VotingStep.Review,
				data: {
					reachableSteps: [VotingStep.Choose],
				} as RouteData,
				component: ReviewComponent,
			},
			{
				path: VotingStep.Verify,
				data: {
					reachableSteps: [VotingStep.Cast],
					backAction: BackAction.ShowLeaveProcessDialog,
				} as RouteData,
				component: VerifyComponent,
			},
			{
				path: VotingStep.Cast,
				data: {
					reachableSteps: [VotingStep.Verify],
					backAction: BackAction.ShowLeaveProcessDialog,
				} as RouteData,
				component: CastComponent,
			},
			{
				path: VotingStep.Confirm,
				data: {
					reachableSteps: [],
					backAction: BackAction.GoToStartVotingPage,
				} as RouteData,
				component: ConfirmComponent,
			},
		]
	},
	{
		path: 'end',
		canActivate: [areLegalTermsAccepted],
		component: FinalizationPageComponent,
		data: {headerOnly: true}
	},
	{path: '**', redirectTo: ''},
];

@NgModule({
	imports: [
		RouterModule.forRoot(routes, {
			preloadingStrategy: PreloadAllModules,
			useHash: true,
			anchorScrolling: 'enabled',
			scrollPositionRestoration: 'top',
			onSameUrlNavigation: 'reload',
		}),
	],
	exports: [RouterModule],
})
export class AppRoutingModule {
}
