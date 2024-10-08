/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {ElectionTexts, VoteTexts} from "./texts";
import {ShortChoiceReturnCode} from "./short-choice-return-code";

export type AuthenticateVoterResponse =
	| AuthenticateVoterResponseForUnsentVote
	| AuthenticateVoterResponseForSentVote
	| AuthenticateVoterResponseForCastVote;

export interface AuthenticateVoterResponseForUnsentVote
	extends AuthenticateVoterResponseBase {
	votesTexts: VoteTexts[];
	electionsTexts: ElectionTexts[];
	writeInAlphabet: string;
}

export interface AuthenticateVoterResponseForSentVote
	extends AuthenticateVoterResponseBase {
	votesTexts: VoteTexts[];
	electionsTexts: ElectionTexts[];
	writeInAlphabet: string;
	shortChoiceReturnCodes: ShortChoiceReturnCode[];
}

export interface AuthenticateVoterResponseForCastVote
	extends AuthenticateVoterResponseBase {
	voteCastReturnCode: string;
}

interface AuthenticateVoterResponseBase {
	votingCardState: VotingCardState;
}

export enum VotingCardState {
	Initial = 'INITIAL',
	Sent = 'SENT',
	Confirmed = 'CONFIRMED',
}
