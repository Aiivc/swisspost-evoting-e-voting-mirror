/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */

export interface TextsTypes {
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

export interface StandardBallot extends BallotBase {
	questionIdentification: string;
	questionNumber: string;
	ballotQuestion: BallotQuestion;
	answers: StandardAnswer[];
}

export interface BallotQuestion {
	question: TranslatableText;
}

export interface StandardAnswer {
	answerIdentification: string;
	answerPosition: number;
	answerType: string;
	answerInformation: TranslatableText;
}

export interface VariantBallot extends BallotBase {
	standardQuestions: StandardQuestion[];
	tieBreakQuestions?: TieBreakQuestion[];
}

export interface StandardQuestion {
	questionIdentification: string;
	questionPosition: number;
	questionNumber: string;
	ballotQuestion: BallotQuestion;
	answers: StandardAnswer[];
}

export interface TieBreakQuestion {
	questionIdentification: string;
	questionPosition: number;
	questionNumber: string;
	ballotQuestion: BallotQuestion;
	answers: TieBreakAnswer[];
}

export interface TieBreakAnswer {
	answerIdentification: string;
	answerPosition: number;
	hiddenAnswer?: boolean;
	answerInformation: TranslatableText;
}

export interface BallotBase {
	ballotIdentification: string;
	ballotPosition: number;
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

export enum ElectionRelation {
	PRIMARY = 1,
	SECONDARY = 2,
}

export enum Eligibility {
	EXPLICIT = 'EXPLICIT',
	IMPLICIT = 'IMPLICIT',
	IMPLICIT_DISCREET = 'IMPLICIT_DISCREET'
}

export enum AnswerType {
	YES = 'YES',
	NO = 'NO',
	EMPTY = 'EMPTY'
}

export function isStandardBallot(ballot: Ballot): ballot is StandardBallot {
	return !!(ballot as StandardBallot).questionIdentification;
}

export function isVariantBallot(ballot: Ballot): ballot is VariantBallot {
	return !!(ballot as VariantBallot).standardQuestions;
}