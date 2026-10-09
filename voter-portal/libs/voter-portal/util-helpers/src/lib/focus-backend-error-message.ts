/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
export function focusBackendErrorMessage() {
    setTimeout(() => {
        const backendError = document.querySelector<HTMLElement>('vp-backenderror.sticky-top');

        backendError?.offsetParent && window.scrollTo({ top: 0, behavior: 'smooth' });
        backendError?.focus();
    });
}
