/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {Routes} from '@angular/router';
import {PageNotFoundComponent} from './page-not-found/page-not-found.component';
import {FinalizationPageComponent} from "./finalization-page/finalization-page.component";
import {InitializationPageComponent} from "./intialization-page/initialization-page.component";
import {NavigateAwayAction, RouteData, VotingRoutePath} from "@vp/voter-portal-util-types";
import {
	areLegalTermsAccepted,
	confirmDeactivationIfNeeded,
	isConfigLoaded,
	isEGovParamsValid,
	isElectionEventIdValid,
	isNotBrowserRefresh
} from "@vp/voter-portal-ui-guards";
import {ChooseComponent} from "@vp/voter-portal-step-choose";
import {ConfirmComponent} from "@vp/voter-portal-step-confirm";
import {LegalTermsComponent} from "@vp/voter-portal-step-legal-terms";
import {ReviewComponent} from "@vp/voter-portal-step-review";
import {StartVotingComponent} from "@vp/voter-portal-step-start-voting";
import {VerifyComponent} from "@vp/voter-portal-step-verify";
import {CastComponent} from "@vp/voter-portal-step-cast";

export const routes: Routes = [
	{
		path: '',
		pathMatch: 'full',
		component: PageNotFoundComponent,
		data: {
			headerOnly: true
		} as RouteData
	},
	{
		path: `${VotingRoutePath.Init}/:electionEventId/:requestId/:eGovToken`,
		data: {
			noHeader: true
		} as RouteData,
		canActivate: [isNotBrowserRefresh, isElectionEventIdValid, isEGovParamsValid],
		component: InitializationPageComponent,
	},
	{
		path: `${VotingRoutePath.Init}/:electionEventId`,
		data: {
			noHeader: true
		} as RouteData,
		canActivate: [isNotBrowserRefresh, isElectionEventIdValid],
		component: InitializationPageComponent,
	},
	{
		path: VotingRoutePath.LegalTerms,
		data: {
			reachablePaths: [VotingRoutePath.Init],
		} as RouteData,
		canActivate: [isNotBrowserRefresh, isConfigLoaded],
		canDeactivate: [confirmDeactivationIfNeeded],
		component: LegalTermsComponent,
	},
	{
		path: '',
		canActivate: [isNotBrowserRefresh],
		canActivateChild: [areLegalTermsAccepted],
		children: [
			{
				path: VotingRoutePath.StartVoting,
				data: {
					reachablePaths: [VotingRoutePath.Init, VotingRoutePath.LegalTerms]
				} as RouteData,
				canDeactivate: [confirmDeactivationIfNeeded],
				component: StartVotingComponent,
			},
			{
				path: VotingRoutePath.Choose,
				data: {
					navigateAwayAction: NavigateAwayAction.ShowCancelVoteDialog,
				} as RouteData,
				canDeactivate: [confirmDeactivationIfNeeded],
				component: ChooseComponent,
			},
			{
				path: VotingRoutePath.Review,
				data: {
					reachablePaths: [VotingRoutePath.Choose],
					navigateAwayAction: NavigateAwayAction.ShowCancelVoteDialog,
				} as RouteData,
				canDeactivate: [confirmDeactivationIfNeeded],
				component: ReviewComponent,
			},
			{
				path: VotingRoutePath.Verify,
				data: {
					navigateAwayAction: NavigateAwayAction.ShowLeaveProcessDialog,
				} as RouteData,
				canDeactivate: [confirmDeactivationIfNeeded],
				component: VerifyComponent,
			},
			{
				path: VotingRoutePath.Cast,
				data: {
					reachablePaths: [VotingRoutePath.Verify],
					navigateAwayAction: NavigateAwayAction.ShowLeaveProcessDialog,
				} as RouteData,
				canDeactivate: [confirmDeactivationIfNeeded],
				component: CastComponent,
			},
			{
				path: VotingRoutePath.Confirm,
				data: {
					navigateAwayAction:  NavigateAwayAction.ShowQuitProcessDialog,
				} as RouteData,
				canDeactivate: [confirmDeactivationIfNeeded],
				component: ConfirmComponent,
			},
		]
	},
	{
		path: VotingRoutePath.End,
		data: {
			headerOnly: true,
			reachablePaths: [VotingRoutePath.Init],
			navigateAwayAction:  NavigateAwayAction.GoToStartVotingPage,
		} as RouteData,
		canActivate: [isNotBrowserRefresh, areLegalTermsAccepted],
		canDeactivate: [confirmDeactivationIfNeeded],
		component: FinalizationPageComponent
	},
	{path: '**', redirectTo: ''},
];
