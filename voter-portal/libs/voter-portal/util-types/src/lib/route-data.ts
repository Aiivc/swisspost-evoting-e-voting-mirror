/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { VotingRoutePath } from './voting-route-path';

export interface RouteData {
    reachablePaths?: VotingRoutePath[];
    navigateAwayAction?: NavigateAwayAction;
    showHeader?: boolean;
    showStepper?: boolean;
}

export enum NavigateAwayAction {
    ShowCancelVoteDialog,
    ShowLeaveProcessDialog,
    ShowQuitProcessDialog,
    LogOut,
}
