/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {ElectionTexts, VoteTexts} from "@sdm/shared-util-types";

export function isVoteTexts(texts: VoteTexts | ElectionTexts): texts is VoteTexts {
	return 'voteIdentification' in texts;
}

export function isElectionTexts(texts: VoteTexts | ElectionTexts): texts is ElectionTexts {
	return 'electionGroupIdentification' in texts;
}