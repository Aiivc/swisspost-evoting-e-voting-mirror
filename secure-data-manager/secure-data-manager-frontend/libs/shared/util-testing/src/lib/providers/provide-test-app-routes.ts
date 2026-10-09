/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { Provider } from '@angular/core';
import { APP_ROUTES, SdmRoute } from '@sdm/shared-util-types';

/**
 * Provides the `APP_ROUTES` token, which is injected by `RoutingService` and therefore required by
 * every component whose template contains a next/previous button.
 */
export const provideTestAppRoutes = (routes: SdmRoute[] = []): Provider => ({
    provide: APP_ROUTES,
    useValue: routes,
});
