/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {ElectionTexts, VoteTexts} from 'electoral-model';

export function isVoteTexts(texts: VoteTexts | ElectionTexts): texts is VoteTexts {
	return 'voteIdentification' in texts;
}

export function isElectionTexts(texts: VoteTexts | ElectionTexts): texts is ElectionTexts {
	return 'electionGroupIdentification' in texts;
}