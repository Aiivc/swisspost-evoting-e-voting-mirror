/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

function isBrowserRefreshNavigation(): boolean {
    if (typeof performance === 'undefined') return false;
    if (typeof performance.getEntriesByType !== 'function') return false;

    const [navigationEntry] = performance.getEntriesByType(
        'navigation',
    ) as PerformanceNavigationTiming[];

    return navigationEntry?.type === 'reload';
}

export const isNotBrowserRefresh: CanActivateFn = () => {
    const router = inject(Router);

    // Only enforce on the very first navigation.
    if (!router.navigated && isBrowserRefreshNavigation()) {
        return router.createUrlTree(['']);
    }

    return true;
};
