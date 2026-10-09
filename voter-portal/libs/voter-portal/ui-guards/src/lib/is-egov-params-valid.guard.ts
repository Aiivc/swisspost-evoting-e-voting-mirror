/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router, UrlTree } from '@angular/router';

const BASE64_REGEX = /^[A-Za-z0-9+/]{43}=?$/;
const EGOV_TOKEN_REGEX = /^[0-9A-F]{32}$/;

export const isEGovParamsValid = (route: ActivatedRouteSnapshot): boolean | UrlTree => {
    const router = inject(Router);

    const rawRequestId = route.paramMap.get('requestId');
    const requestId = rawRequestId ? decodeURIComponent(rawRequestId) : '';
    const eGovToken = route.paramMap.get('eGovToken');

    if (BASE64_REGEX.test(requestId) && EGOV_TOKEN_REGEX.test(eGovToken ?? '')) {
        return true;
    }

    return router.createUrlTree(['page-not-found']);
};
