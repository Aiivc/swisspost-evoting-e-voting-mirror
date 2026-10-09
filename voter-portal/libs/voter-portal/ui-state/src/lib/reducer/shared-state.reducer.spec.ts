/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Action } from '@ngrx/store';
import {
    ChooseActions,
    initialState,
    reducer,
    StartVotingActions,
} from '@vp/voter-portal-ui-state';
import { SharedState } from '@vp/voter-portal-util-types';
import { VoterAnswers } from 'e-voting-libraries-ui-kit';

describe('SharedState Reducer', () => {
    describe('valid SharedState actions', () => {
        it('loadSvkSuccess should return authentication token', () => {
            const mockVoteCastCode = 'mockVoteCastCode';
            const action = StartVotingActions.voteCastReturnCodeLoaded({
                voteCastReturnCode: mockVoteCastCode,
            });

            const result: SharedState = reducer(initialState, action);

            expect(result.voteCastReturnCode?.length).toBeGreaterThan(0);
        });

        it('should store the voter answers when the voter reviews them', () => {
            const voterAnswers = {
                presentationGroupAnswers: [],
            } as VoterAnswers;

            const result: SharedState = reducer(
                initialState,
                ChooseActions.reviewClicked({ voterAnswers }),
            );

            expect(result.presentationGroupAnswers).toBe(voterAnswers.presentationGroupAnswers);
        });
    });

    describe('unknown action', () => {
        it('should return the previous state', () => {
            const action = {} as Action;

            const result = reducer(initialState, action);

            expect(result).toBe(initialState);
        });
    });
});
