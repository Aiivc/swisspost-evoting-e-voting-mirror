/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { PresentationGroup, PresentationGroupAnswers } from 'e-voting-libraries-ui-kit';
import { AbstentionChoiceReturnCode } from './abstention-choice-return-codes';
import { BackendError } from './backend-error';
import { ShortChoiceReturnCode } from './short-choice-return-code';
import { VoterPortalConfig } from './voter-portal-config';

export const SHARED_FEATURE_KEY = 'sharedState';

export interface SharedState {
    hasAcceptedLegalTerms: boolean;
    hasSubmittedAnswer: boolean;
    isAuthenticated: boolean;
    config: VoterPortalConfig;
    currentLanguage?: string;
    error?: BackendError | null; // last known error (if any)
    startVotingKey?: string;
    presentationGroups?: PresentationGroup[] | null;
    writeInAlphabet?: string | null;
    presentationGroupAnswers?: PresentationGroupAnswers[] | null;
    abstentionChoiceReturnCodes?: AbstentionChoiceReturnCode[] | null;
    shortChoiceReturnCodes?: ShortChoiceReturnCode[] | null;
    confirmationKey?: string | null;
    voteCastReturnCode?: string | null;
    loading: boolean;
    voteSentButNotCastInPreviousSession: boolean; //User sent vote in last session.
    voteSentMultipleTimes: boolean; //User sent vote multiple times.
    voteCastInPreviousSession: boolean; //User cast vote in last session
    voteCastMultipleTimes: boolean; //User cast vote multiple times.
    eGovTokenBlocked: boolean; // eGov token rejected, user must restart from eGov portal
    extendedFactorBlocked: boolean; // too many failed birthDate/birthYear attempts
    extendedFactorFailedAttempts: number; // consecutive failed extended factor attempts
    explicitListSelections: Set<string>; // election IDs where user has explicitly chosen a list
}
