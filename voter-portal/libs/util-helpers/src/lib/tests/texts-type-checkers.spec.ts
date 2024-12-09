/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {ElectionTexts, VoteTexts} from 'electoral-model';
import {isElectionTexts, isVoteTexts} from '@vp/util-helpers';

const voteTexts = {
	voteIdentification: 'test-vote-id'
} as VoteTexts;

const electionTexts = {
	electionGroupIdentification: 'test-election-group-id',
} as ElectionTexts;

describe('isVoteTexts', () => {
	it('should identify vote texts correctly', () => {
		expect(isVoteTexts(voteTexts)).toBe(true);
		expect(isVoteTexts(electionTexts)).toBe(false);
	});
});

describe('isElectionTexts', () => {
	it('should identify election texts correctly', () => {
		expect(isElectionTexts(voteTexts)).toBe(false);
		expect(isElectionTexts(electionTexts)).toBe(true);
	});
});