/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { PresentationGroup, } from 'e-voting-libraries-ui-kit';
import { RandomArray, } from "./random";
import { MockVoteTexts, } from "./vote-texts";
import { MockElectionTexts, } from "./election-texts";

let presentationGroupPosition = 0;

export const MockPresentationGroups = (
	{
		abstentionAllowed = false,
		hasVotes = true,
		hasElections = true,
	}: {
		abstentionAllowed?: boolean;
		hasVotes?: boolean;
		hasElections?: boolean;
	} = {},
): PresentationGroup => {
	presentationGroupPosition++;
	return {
		presentationGroupIdentification: `presentationGroupIdentification-${presentationGroupPosition}`,
		position: presentationGroupPosition,
		presentationGroupDescriptions: {
			DE: `presentationGroupDescription-DE-${presentationGroupPosition}`,
			FR: `presentationGroupDescription-FR-${presentationGroupPosition}`,
			IT: `presentationGroupDescription-IT-${presentationGroupPosition}`,
			RM: `presentationGroupDescription-RM-${presentationGroupPosition}`,
		},
		votesTexts: hasVotes ? RandomArray(MockVoteTexts) : [],
		electionsTexts: hasElections ? RandomArray(MockElectionTexts) : [],
		abstentionAllowed: abstentionAllowed
	};
};
