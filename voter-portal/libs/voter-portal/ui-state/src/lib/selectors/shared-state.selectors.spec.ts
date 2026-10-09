/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { SharedState } from '@vp/voter-portal-util-types';
import { PresentationGroup } from 'e-voting-libraries-ui-kit';
import * as SharedStateSelectors from '@vp/voter-portal-ui-state';
import { initialState } from '@vp/voter-portal-ui-state';
import { MockPresentationGroups, RandomArray } from '@vp/shared-util-testing';

describe('SharedState Selectors', () => {
    let state: SharedState;

    beforeEach(() => {
        state = {
            ...initialState,
            error: null,
            presentationGroups: RandomArray(() => MockPresentationGroups(), 2, 2),
        };
    });

    it('getPresentationGroups() should return the list of PresentationGroups', () => {
        const presentationGroups: PresentationGroup[] = <PresentationGroup[]>(
            SharedStateSelectors.getPresentationGroups.projector(state)
        );

        expect(presentationGroups.length).toBe(2);
    });

    it('getLoading() should return the current "loading" status', () => {
        const loading: boolean = SharedStateSelectors.getLoading.projector(state);

        expect(loading).toBe(false);
    });
});
