/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Action, createReducer, on } from '@ngrx/store';
import {
    ChooseActions,
    InitializationActions,
    LanguageSelectorActions,
    LegalTermsActions,
    ReviewActions,
    SharedActions,
    StartVotingActions,
    VerifyActions,
} from '@vp/voter-portal-ui-state';
import {
    ErrorStatus,
    ExtendedAuthenticationFactorType,
    SharedState,
} from '@vp/voter-portal-util-types';

export const initialState: SharedState = {
    // set initial required properties
    hasAcceptedLegalTerms: false,
    hasSubmittedAnswer: false,
    isAuthenticated: false,
    loading: false,
    error: null,
    config: {
        electionEventId: '',
        extendedAuthenticationFactorType: ExtendedAuthenticationFactorType.BirthDate,
        contestsCapabilities: {
            writeIns: false,
        },
        requestTimeout: {
            authenticateVoter: 30000,
            sendVote: 30000,
            confirmVote: 30000,
        },
    },
    currentLanguage: '',
    voteSentButNotCastInPreviousSession: false,
    voteSentMultipleTimes: false,
    voteCastInPreviousSession: false,
    voteCastMultipleTimes: false,
    eGovTokenBlocked: false,
    extendedFactorBlocked: false,
    extendedFactorFailedAttempts: 0,
    explicitListSelections: new Set<string>(),
};

const stateReducer = createReducer(
    initialState,
    on(InitializationActions.initializationLoaded, (state, { config }) => ({
        ...initialState,
        currentLanguage: state.currentLanguage,
        config,
    })),
    on(InitializationActions.initializationFailed, (state, { error }) => ({
        ...state,
        error,
        loading: false,
    })),
    on(LanguageSelectorActions.languageSelected, (state, { lang }) => ({
        ...state,
        currentLanguage: lang,
    })),
    on(LegalTermsActions.agreeClicked, state => ({
        ...state,
        hasAcceptedLegalTerms: true,
    })),
    on(StartVotingActions.startClicked, state => ({
        ...state,
        isAuthenticated: false,
        presentationGroups: null,
        writeInAlphabet: null,
        abstentionChoiceReturnCodes: null,
        shortChoiceReturnCodes: null,
        voteSentButNotCastInPreviousSession: false,
        voteCastInPreviousSession: false,
        error: null,
        voteCastReturnCode: null,
        hasSubmittedAnswer: false,
        loading: true,
    })),
    // Authentication, verification card state is INITIAL
    on(StartVotingActions.textsLoaded, (state, { presentationGroups, writeInAlphabet }) => ({
        ...state,
        presentationGroups,
        writeInAlphabet,
        isAuthenticated: true,
        presentationGroupAnswers: null,
        error: null,
        loading: false,
    })),
    // Authentication, verification card state is SENT
    on(
        StartVotingActions.choiceReturnCodesLoaded,
        (
            state,
            {
                abstentionChoiceReturnCodes,
                shortChoiceReturnCodes,
                presentationGroups,
                writeInAlphabet,
            },
        ) => ({
            ...state,
            presentationGroups,
            writeInAlphabet,
            isAuthenticated: true,
            abstentionChoiceReturnCodes,
            shortChoiceReturnCodes,
            presentationGroupAnswers: null,
            error: null,
            voteSentButNotCastInPreviousSession: true,
            loading: false,
        }),
    ),
    // Authentication, verification card state is CONFIRMED
    on(StartVotingActions.voteCastReturnCodeLoaded, (state, { voteCastReturnCode }) => ({
        ...state,
        voteCastReturnCode,
        isAuthenticated: true,
        voteCastInPreviousSession: true,
        error: null,
        loading: false,
    })),
    on(StartVotingActions.authenticationFailed, (state, { error }) => {
        const isExtendedFactorError = error.errorStatus === ErrorStatus.ExtendedFactorInvalid;
        const factorType = state.config.extendedAuthenticationFactorType;
        const updatedAttempts = isExtendedFactorError
            ? state.extendedFactorFailedAttempts + 1
            : state.extendedFactorFailedAttempts;
        const maxAttempts = state.config.maxExtendedFactorAttempts ?? 3;
        const isExtendedFactorBlocked =
            isExtendedFactorError &&
            factorType !== ExtendedAuthenticationFactorType.EGovToken &&
            updatedAttempts >= maxAttempts;

        return {
            ...state,
            error,
            loading: false,
            extendedFactorFailedAttempts: updatedAttempts,
            eGovTokenBlocked:
                state.eGovTokenBlocked ||
                (isExtendedFactorError &&
                    factorType === ExtendedAuthenticationFactorType.EGovToken),
            extendedFactorBlocked: state.extendedFactorBlocked || isExtendedFactorBlocked,
        };
    }),
    on(ChooseActions.formSubmitted, state => ({
        ...state,
        hasSubmittedAnswer: true,
    })),
    on(ChooseActions.reviewClicked, (state, { voterAnswers }) => ({
        ...state,
        presentationGroupAnswers: voterAnswers.presentationGroupAnswers,
    })),
    on(ChooseActions.listSelected, (state, { electionInformation }) => ({
        ...state,
        explicitListSelections: new Set(state.explicitListSelections).add(
            electionInformation.election.electionIdentification,
        ),
    })),
    on(ReviewActions.sealVoteClicked, state => ({
        ...state,
        abstentionChoiceReturnCodes: null,
        shortChoiceReturnCodes: null,
        loading: true,
        error: null,
    })),
    on(
        ReviewActions.sealedVoteLoaded,
        (state, { shortChoiceReturnCodes, abstentionChoiceReturnCodes, idempotentResponse }) => ({
            ...state,
            abstentionChoiceReturnCodes,
            shortChoiceReturnCodes,
            voteSentMultipleTimes: idempotentResponse,
            loading: false,
            error: null,
        }),
    ),
    on(ReviewActions.sealedVoteLoadFailed, (state, { error }) => ({
        ...state,
        abstentionChoiceReturnCodes: null,
        shortChoiceReturnCodes: null,
        loading: false,
        error: error,
    })),
    on(VerifyActions.castVoteClicked, state => ({
        ...state,
        loading: true,
        error: null,
    })),
    on(VerifyActions.castVoteLoaded, (state, { voteCastReturnCode, idempotentResponse }) => ({
        ...state,
        voteCastReturnCode,
        voteCastMultipleTimes: idempotentResponse,
        presentationGroups: null,
        writeInAlphabet: null,
        abstentionChoiceReturnCodes: null,
        shortChoiceReturnCodes: null,
        presentationGroupAnswers: null,
        loading: false,
        error: null,
    })),
    on(VerifyActions.castVoteLoadFailed, (state, { error }) => ({
        ...state,
        error,
        loading: false,
    })),
    on(SharedActions.loggedOut, state => ({
        ...initialState,
        config: state.config,
        error: state.error,
        currentLanguage: state.currentLanguage,
        hasAcceptedLegalTerms: true,
        eGovTokenBlocked: state.eGovTokenBlocked,
        extendedFactorBlocked: state.extendedFactorBlocked,
        extendedFactorFailedAttempts: state.extendedFactorFailedAttempts,
    })),
    on(SharedActions.serverErrorCleared, state => ({
        ...state,
        loading: false,
        error: null,
    })),
);

export function reducer(state: SharedState | undefined, action: Action) {
    return stateReducer(state, action);
}
