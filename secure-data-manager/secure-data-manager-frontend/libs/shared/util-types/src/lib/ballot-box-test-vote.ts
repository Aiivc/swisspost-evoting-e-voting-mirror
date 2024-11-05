/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
export interface BallotBoxTestVote {
	id: string;
	name: string;
	writeIns: [string[]];
	testVotes: [string[]];
}
