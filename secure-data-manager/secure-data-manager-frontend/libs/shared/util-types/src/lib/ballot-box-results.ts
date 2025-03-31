/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */

import {ElectionTexts, VoteTexts} from "./electoral-model";

export interface BallotBoxResults {
	ballotBoxId: string;
	description: string;
	numberOfEligibleVoters: number;
	numberOfVotes: number;
	voteTexts: VoteTexts[];
	votesResults: Record<string, number>;
	electionTexts: ElectionTexts[];
	electionsResults: Record<string, number>;
	writeInsResults: Record<string, string[]>;
}