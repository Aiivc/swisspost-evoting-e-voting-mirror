/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { Provider } from '@angular/core';
import { ActivatedRoute, ActivatedRouteSnapshot, Data, Params } from '@angular/router';
import { MockProvider } from 'ng-mocks';
import { of } from 'rxjs';

export interface MockActivatedRouteOptions {
    data?: Data;
    params?: Params;
    queryParams?: Params;
}

/**
 * Provides an `ActivatedRoute` whose observables and `snapshot` are both populated from the same
 * values, so a component reading either `route.data` or `route.snapshot.data` behaves identically.
 */
export const provideMockActivatedRoute = ({
    data = {},
    params = {},
    queryParams = {},
}: MockActivatedRouteOptions = {}): Provider =>
    MockProvider(ActivatedRoute, {
        data: of(data),
        params: of(params),
        queryParams: of(queryParams),
        snapshot: { data, params, queryParams } as ActivatedRouteSnapshot,
    });
