/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { focusFirstFocusableElement } from '../focus-first-focusable-element';

describe('focusFirstFocusableElement', () => {
    beforeEach(() => {
        document.body.innerHTML = '';
        jest.useFakeTimers();
    });

    it('should do nothing when main container does not exist', () => {
        focusFirstFocusableElement();
        jest.runAllTimers();
    });

    it('should focus the first focusable element inside main', () => {
        document.body.innerHTML = `
			<main id="main">
				<button id="first">first</button>
				<button id="second">second</button>
			</main>
		`;

        const firstButton = document.getElementById('first') as HTMLButtonElement;
        const secondButton = document.getElementById('second') as HTMLButtonElement;
        const firstFocusSpy = jest.spyOn(firstButton, 'focus');
        const secondFocusSpy = jest.spyOn(secondButton, 'focus');

        focusFirstFocusableElement();
        jest.runAllTimers();

        expect(firstFocusSpy).toHaveBeenCalled();
        expect(secondFocusSpy).not.toHaveBeenCalled();
    });

    it('should ignore hidden and disabled elements', () => {
        document.body.innerHTML = `
			<main id="main">
				<button id="hidden" style="display:none">hidden</button>
				<button id="disabled" disabled>disabled</button>
				<a id="target" href="#">target</a>
			</main>
		`;

        const target = document.getElementById('target') as HTMLAnchorElement;
        const focusSpy = jest.spyOn(target, 'focus');

        focusFirstFocusableElement();
        jest.runAllTimers();

        expect(focusSpy).toHaveBeenCalled();
    });
});
