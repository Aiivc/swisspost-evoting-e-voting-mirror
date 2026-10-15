/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { createActionGroup, emptyProps, props } from '@ngrx/store';
import {
    AbstentionChoiceReturnCode,
    BackendError,
    ShortChoiceReturnCode,
    Voter,
    VoterPortalConfig,
} from '@vp/voter-portal-util-types';
import { ElectionInformation, PresentationGroup, VoterAnswers } from 'e-voting-libraries-ui-kit';

export const LanguageSelectorActions = createActionGroup({
    source: 'Language Selector',
    events: {
        'Language Selected': props<{ lang: string }>(),
    },
});

export const InitializationActions = createActionGroup({
    source: 'Initialization Page',
    events: {
        'Initialization Loading': props<{
            electionEventId: string;
            requestId?: string;
            eGovToken?: string;
        }>(),
        'Initialization Loaded': props<{ config: VoterPortalConfig }>(),
        'Initialization Failed': props<{ error: BackendError }>(),
    },
});

export const LegalTermsActions = createActionGroup({
    source: 'Legal Terms Page',
    events: {
        'Agree Clicked': emptyProps(),
    },
});

export const StartVotingActions = createActionGroup({
    source: 'Start Voting Page',
    events: {
        'Start Clicked': props<{ voter: Voter }>(),
        'Texts Loaded': props<{
            presentationGroups: PresentationGroup[];
            writeInAlphabet: string;
        }>(),
        'Choice Return Codes Loaded': props<{
            abstentionChoiceReturnCodes: AbstentionChoiceReturnCode[];
            presentationGroups: PresentationGroup[];
            shortChoiceReturnCodes: ShortChoiceReturnCode[];
            writeInAlphabet: string;
        }>(),
        'Vote Cast Return Code Loaded': props<{ voteCastReturnCode: string }>(),
        'Authentication Failed': props<{ error: BackendError }>(),
    },
});

export const ChooseActions = createActionGroup({
    source: 'Choose Page',
    events: {
        'Form Submitted': emptyProps(),
        'Review Clicked': props<{ voterAnswers: VoterAnswers }>(),
        'List Selected': props<{ electionInformation: ElectionInformation }>(),
    },
});

export const ReviewActions = createActionGroup({
    source: 'Review Page',
    events: {
        'Prepare Vote Succeeded': emptyProps(),
        'Prepare Vote Failed': props<{ error: BackendError }>(),
        'Seal Vote Clicked': emptyProps(),
        'Seal Vote Canceled': emptyProps(),
        'Sealed Vote Loaded': props<{
            shortChoiceReturnCodes: ShortChoiceReturnCode[];
            abstentionChoiceReturnCodes: AbstentionChoiceReturnCode[];
            idempotentResponse: boolean;
        }>(),
        'Sealed Vote Load Failed': props<{ error: BackendError }>(),
    },
});

export const VerifyActions = createActionGroup({
    source: 'Verify Page',
    events: {
        'Codes Verified': emptyProps(),
    },
});

export const CastActions = createActionGroup({
    source: 'Cast Page',
    events: {
        'Cast Vote Clicked': props<{ confirmationKey: string }>(),
        'Cast Vote Loaded': props<{
            voteCastReturnCode: string;
            idempotentResponse: boolean;
        }>(),
        'Cast Vote Load Failed': props<{ error: BackendError }>(),
    },
});

export const ConfirmActions = createActionGroup({
    source: 'Confirm Page',
    events: {
        'End Clicked': emptyProps(),
    },
});

export const SharedActions = createActionGroup({
    source: 'Generic',
    events: {
        'Logged out': emptyProps(),
        'Server Error Cleared': emptyProps(),
    },
});
