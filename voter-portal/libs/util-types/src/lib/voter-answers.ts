/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
export interface VoterAnswers {
	voteAnswers?: VoteAnswers[];
	electionAnswers?: ElectionAnswers[];
}

export interface VoteAnswers {
	voteIdentification: string;
	chosenAnswers: ChosenAnswer[];
}

export interface ChosenAnswer {
	ballotIdentification: string;
	questionIdentification: string;
	answerIdentification: string;
}

export interface ElectionAnswers {
	electionGroupIdentification: string;
	electionsInformation: ElectionInformationAnswers[];
}

export interface ElectionInformationAnswers {
	electionIdentification: string;
	chosenCandidates: ChosenCandidate[];
	chosenList?: ChosenList;
	emptyListIds: EmptyListIds;
	chosenWriteInCandidates?: ChosenWriteInCandidate[];
}

export interface ChosenCandidate {
	candidateIdentification: string | null;
	candidateListIdentification?: string | null;
}

export interface ChosenList {
	listIdentification: string;
}

export interface EmptyListIds {
	listIdentification: string;
	emptyPositionIds: EmptyPositionId[];
}

export interface EmptyPositionId {
	emptyPositionIdentification: string;
}

export interface ChosenWriteInCandidate {
	writeInCandidateIdentification: string;
	writeIn: string | null;
}
