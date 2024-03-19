/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */

export interface ContestSummary {
  contestId: string;
  contest: string;
  contestDate: Date;
  evotingFromDate: Date;
  evotingToDate: Date;
  voterTotal: number;
  extendedAuhenticationType: string[];
  adminBoard: AdminBoardSummary;
  electoralBoard: ElectoralBoardSummary;
  electionGroups: ElectionGroupSummary[];
  votes: VoteSummary[];
  authorizations: AuthorizationSummary[];
  preconfigureSummary: PreconfigureSummary;
}

export interface ElectionGroupSummary {
  electionGroupId: string;
  electionGroupDescription: Description[];
  domainOfInfluence: string;
  countingCircles: string[];
  elections: ElectionSummary[];
}

export interface ElectionSummary {
  electionId: string;
  electionType: number;
  electionDescription: Description[];
  numberOfMandates: number;
  writeInsAllowed: boolean;
  candidateAccumulation: number;
  candidates: CandidateSummary[];
  lists: ListSummary[];
}

export interface CandidateSummary {
  candidateId: string;
  familyName: string;
  firstName: string;
  callName: string;
  dateOfBirth: Date;
  isIncumbent: boolean;
  referenceOnPosition: string;
  eligibility: string;
}

export interface ListSummary {
  listId: string;
  listIndentureNumber: string;
  listDescription: Description[];
  listOrderOfPrecedence: number;
  isEmpty: boolean;
  candidates: CandidateSummary[];
}

export interface VoteSummary {
  voteId: string;
  voteDescription: {
    [language: string]: string;
  };
  domainOfInfluence: string;
  countingCircles: string[];
  ballots: BallotSummary[];
}

export interface BallotSummary {
  ballotId: string;
  ballotPosition: number;
  ballotDescription: Description[];
  questions: QuestionSummary[];
}

export interface QuestionSummary {
  questionNumber: string;
  questionInfo: Description[];
  answers: AnswerSummary[];
}

export interface AnswerSummary {
  answerPosition: number;
  answerInfo: {
    [language: string]: string;
  };
}

export interface AdminBoardSummary {
  adminBoardId: string;
  adminBoardName: string;
  adminBoardDescription: string;
  threshold: number;
  members: string[];
}

export interface ElectoralBoardSummary {
  electoralBoardId: string;
  electoralBoardName: string;
  electoralBoardDescription: string;
  members: string[];
}

export interface AuthorizationSummary {
  authorizationId: string;
  authorization: string;
  authorizationAlias: string;
  isTest: boolean;
  fromDate: Date;
  toDate: Date;
  gracePeriod: number;
}

export interface PreconfigureSummary {
  encryptionGroup: string;
  seed: string;
  maximumNumberOfVotingOptions: number;
  maximumNumberOfSelections: number;
  maximumNumberOfWriteInsPlusOne: number;
  verificationCardSets: VerificationCardSetSummary[];
}

export interface VerificationCardSetSummary {
  verificationCardSetAlias: string;
  testBallotBox: boolean;
  numberOfVotingCards: number;
  numberOfVotingOptions: number;
  gracePeriod: number;
}

export interface Description {
  language: string;
  shortDescription: string;
  longDescription: string;
}
