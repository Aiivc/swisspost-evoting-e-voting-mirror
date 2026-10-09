/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

const focusableElementSelector = [
    'a[href]',
    'input:not([type="hidden"])',
    'select',
    'textarea',
    'button',
    '[tabindex]',
].join(', ');

export function focusFirstFocusableElement(): void {
    setTimeout(() => {
        const main = document.getElementById('main');
        if (!main) return;

        const firstFocusable = Array.from(
            main.querySelectorAll<HTMLElement>(focusableElementSelector),
        ).find(
            element =>
                element.getAttribute('tabindex') !== '-1' &&
                !element.hasAttribute('disabled') &&
                element.getAttribute('aria-hidden') !== 'true' &&
                !element.hasAttribute('hidden') &&
                getComputedStyle(element).display !== 'none' &&
                getComputedStyle(element).visibility !== 'hidden',
        );

        firstFocusable?.focus();
    });
}
