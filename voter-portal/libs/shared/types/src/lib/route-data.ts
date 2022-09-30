/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
export interface RouteData {
  stepName: string;
  allowedBackPaths?: string[];
  backAction?: BackAction;
}

export enum BackAction {
  ShowCancelVoteDialog = 'ShowCancelDialog',
  ShowLeaveProcessDialog = 'ShowLeaveDialog',
  GoToStartVotingPage = 'GoToStartVotingPage',
  GoToLegalTermsPage = 'GoToLegalTermsPage',
}
