/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import { VotingStep } from './voting-step';

export interface RouteData {
	reachableSteps?: VotingStep[];
	backAction?: BackAction;
}

export enum BackAction {
	ShowCancelVoteDialog = 'ShowCancelDialog',
	ShowLeaveProcessDialog = 'ShowLeaveDialog',
	GoToStartVotingPage = 'GoToStartVotingPage',
	GoToLegalTermsPage = 'GoToLegalTermsPage',
}
