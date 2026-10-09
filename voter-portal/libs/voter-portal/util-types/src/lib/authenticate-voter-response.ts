/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { PresentationGroup } from 'e-voting-libraries-ui-kit';
import { ShortChoiceReturnCode } from './short-choice-return-code';
import { AbstentionChoiceReturnCode } from './abstention-choice-return-codes';

export type AuthenticateVoterResponse =
    | AuthenticateVoterResponseForUnsentVote
    | AuthenticateVoterResponseForSentVote
    | AuthenticateVoterResponseForCastVote;

interface AuthenticateVoterResponseBase {
    verificationCardState: VerificationCardState;
}

export enum VerificationCardState {
    INITIAL = 'INITIAL',
    SENT = 'SENT',
    CONFIRMED = 'CONFIRMED',
}

export interface AuthenticateVoterResponseForUnsentVote extends AuthenticateVoterResponseBase {
    presentationGroups: PresentationGroup[];
    writeInAlphabet: string;
}

export interface AuthenticateVoterResponseForSentVote extends AuthenticateVoterResponseBase {
    presentationGroups: PresentationGroup[];
    writeInAlphabet: string;
    shortChoiceReturnCodes: ShortChoiceReturnCode[];
    abstentionChoiceReturnCodes: AbstentionChoiceReturnCode[];
}

export interface AuthenticateVoterResponseForCastVote extends AuthenticateVoterResponseBase {
    voteCastReturnCode: string;
}
