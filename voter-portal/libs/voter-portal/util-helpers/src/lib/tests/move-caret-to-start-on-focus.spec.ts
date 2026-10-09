/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { moveCaretToStartOnFocus } from '../move-caret-to-start-on-focus';

describe('moveCaretToStartOnFocus', () => {
    beforeEach(() => {
        jest.useFakeTimers();
    });

    afterEach(() => {
        jest.useRealTimers();
    });

    it('should do nothing if the target is not an input or textarea', () => {
        const div = document.createElement('div');
        const event = { target: div } as unknown as FocusEvent;
        // No error thrown, no side effects
        moveCaretToStartOnFocus(event, '');
        jest.runAllTimers();
    });

    it('should do nothing if the current value is non-empty', () => {
        const textarea = document.createElement('textarea');
        const setSelectionRangeSpy = jest.spyOn(textarea, 'setSelectionRange');
        const event = { target: textarea } as unknown as FocusEvent;

        moveCaretToStartOnFocus(event, 'some value');
        jest.runAllTimers();

        expect(setSelectionRangeSpy).not.toHaveBeenCalled();
    });

    it('should move caret to start for a textarea when value is empty', () => {
        const textarea = document.createElement('textarea');
        const setSelectionRangeSpy = jest.spyOn(textarea, 'setSelectionRange');
        const event = { target: textarea } as unknown as FocusEvent;

        moveCaretToStartOnFocus(event, '');
        jest.runAllTimers();

        expect(setSelectionRangeSpy).toHaveBeenCalledWith(0, 0);
    });

    it('should move caret to start for an input when value is empty', () => {
        const input = document.createElement('input');
        const setSelectionRangeSpy = jest.spyOn(input, 'setSelectionRange');
        const event = { target: input } as unknown as FocusEvent;

        moveCaretToStartOnFocus(event, '');
        jest.runAllTimers();

        expect(setSelectionRangeSpy).toHaveBeenCalledWith(0, 0);
    });

    it('should move caret to start when value is null', () => {
        const textarea = document.createElement('textarea');
        const setSelectionRangeSpy = jest.spyOn(textarea, 'setSelectionRange');
        const event = { target: textarea } as unknown as FocusEvent;

        moveCaretToStartOnFocus(event, null);
        jest.runAllTimers();

        expect(setSelectionRangeSpy).toHaveBeenCalledWith(0, 0);
    });
});
