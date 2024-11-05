/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {BackendConfig} from "./backend-config";
import {BackendError} from "./backend-error";
import {ElectionTexts, VoteTexts} from "./texts";
import {ElectionAnswers, VoteAnswers} from "./voter-answers";
import {ShortChoiceReturnCode} from "./short-choice-return-code";

export const SHARED_FEATURE_KEY = 'sharedState';

export interface SharedState {
	isAuthenticated: boolean;
	config: BackendConfig;
	error?: BackendError | null; // last known error (if any)
	startVotingKey?: string;
	votesTexts?: VoteTexts[] | null;
	electionsTexts?: ElectionTexts[] | null;
	writeInAlphabet?: string | null;
	voteAnswers?: VoteAnswers[] | null;
	electionAnswers?: ElectionAnswers[] | null;
	shortChoiceReturnCodes?: ShortChoiceReturnCode[] | null;
	confirmationKey?: string | null;
	voteCastReturnCode?: string | null;
	loading: boolean;
	sentButNotCast: boolean; //User sent vote in last session.
	cast: boolean; //User casted vote in last session
}
