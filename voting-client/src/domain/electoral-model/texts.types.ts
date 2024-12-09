/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */

export interface Texts {
	votesTexts: VoteTexts[];
	electionsTexts: ElectionTexts[];
}

export interface VoteTexts {
	voteIdentification: string;
	domainOfInfluence: string;
	votePosition: number;
	voteDescription: TranslatableText;
	ballots: Ballot[];
}

export type Ballot = StandardBallot | VariantBallot;

export type StandardBallot = BallotBase & QuestionBase<StandardAnswer>;

export interface BallotQuestion {
	question: TranslatableText;
}

export interface StandardAnswer extends AnswerBase {
	answerType: AnswerType;
}

export interface VariantBallot extends BallotBase {
	standardQuestions: StandardQuestion[];
	tieBreakQuestions?: TieBreakQuestion[];
}

export interface StandardQuestion extends QuestionBase<StandardAnswer> {
	questionPosition: number;
}

export interface TieBreakQuestion extends QuestionBase<TieBreakAnswer> {
	questionPosition: number;
}

export interface TieBreakAnswer extends AnswerBase {
	hiddenAnswer?: boolean;
}

export interface BallotBase {
	ballotIdentification: string;
	ballotPosition: number;
}

export interface QuestionBase<TAnswer extends AnswerBase> {
	questionIdentification: string;
	questionNumber: string;
	ballotQuestion: BallotQuestion;
	answers: TAnswer[];
}

export interface AnswerBase {
	answerIdentification: string;
	answerPosition: number;
	answerInformation: TranslatableText;
}

export interface ElectionTexts {
	electionGroupIdentification: string;
	domainOfInfluence: string;
	electionGroupPosition: number;
	electionsInformation: ElectionInformation[];
}

export interface ElectionInformation {
	election: Election;
	candidates: Candidate[];
	lists: List[];
	emptyList: EmptyList;
	writeInCandidates: WriteInCandidate[];
	implicitWriteInCandidates: string[] | null;
}

export interface Election {
	electionIdentification: string;
	electionDescription: TranslatableText;
	electionRulesExplanation?: TranslatableText;
	electionPosition: number;
	numberOfMandates: number;
	writeInsAllowed: boolean;
	candidateAccumulation: number;
	minimalCandidateSelectionInList: number;
	referencedElectionsInformation?: ReferencedElectionInformation[];
}

export interface ReferencedElectionInformation {
	referencedElection: string;
	electionRelation: ElectionRelation;
}

export interface Candidate {
	candidateIdentification: string;
	position?: number;
	eligibility: Eligibility;
	displayCandidateLine1: TranslatableText;
	displayCandidateLine2: TranslatableText;
	displayCandidateLine3?: TranslatableText;
	displayCandidateLine4?: TranslatableText;
	displayCandidateLine5?: TranslatableText;
}

export interface List {
	listIdentification: string;
	listDescription: TranslatableText;
	listOrderOfPrecedence: number;
	candidatePositions: CandidatePosition[];
	displayListLine1: TranslatableText;
	displayListLine2?: TranslatableText;
	displayListLine3?: TranslatableText;
	displayListLine4?: TranslatableText;
	displayListLine5?: TranslatableText;
}

export interface CandidatePosition {
	candidateListIdentification: string;
	positionOnList: number;
	candidateIdentification: string;
}

export interface EmptyList {
	listIdentification: string;
	listDescription: TranslatableText;
	emptyPositions: EmptyPosition[];
}

export interface EmptyPosition {
	emptyPositionIdentification: string;
	positionOnList: number;
	emptyPositionText: TranslatableText;
}

export interface WriteInCandidate {
	writeInCandidateIdentification: string;
	position: number;
	returnCodeWriteInDescription: TranslatableText;
}

export interface TranslatableText {
	DE: string,
	FR: string,
	IT: string,
	RM: string
}

export const enum ElectionRelation {
	PRIMARY = 1,
	SECONDARY = 2,
}

export const enum Eligibility {
	EXPLICIT = 'EXPLICIT',
	IMPLICIT = 'IMPLICIT'
}

export const enum AnswerType {
	YES = 'YES',
	NO = 'NO',
	EMPTY = 'EMPTY'
}