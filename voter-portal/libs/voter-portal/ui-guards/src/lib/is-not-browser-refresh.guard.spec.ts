/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ActivatedRouteSnapshot, Router, RouterStateSnapshot } from '@angular/router';
import { TestBed } from '@angular/core/testing';
import { MockProvider } from 'ng-mocks';
import { isNotBrowserRefresh } from './is-not-browser-refresh.guard';

describe('isNotBrowserRefresh', () => {
    let router: Router;
    let getEntriesByTypeMock: jest.Mock;

    beforeEach(() => {
        TestBed.configureTestingModule({
            providers: [
                MockProvider(Router, {
                    navigated: false,
                    createUrlTree: jest.fn().mockImplementation(commands => commands.join('/')),
                } as unknown as Router),
            ],
        });

        router = TestBed.inject(Router);
        getEntriesByTypeMock = jest.fn();
        Object.defineProperty(performance, 'getEntriesByType', {
            value: getEntriesByTypeMock,
            configurable: true,
        });
    });

    it('should return true when first navigation is not a browser refresh', () => {
        getEntriesByTypeMock.mockReturnValue([{ type: 'navigate' } as PerformanceNavigationTiming]);

        TestBed.runInInjectionContext(() => {
            const result = isNotBrowserRefresh(
                {} as ActivatedRouteSnapshot,
                {} as RouterStateSnapshot,
            );
            expect(result).toBe(true);
        });
    });

    it('should redirect to base URL on browser refresh before first navigation', () => {
        getEntriesByTypeMock.mockReturnValue([{ type: 'reload' } as PerformanceNavigationTiming]);

        TestBed.runInInjectionContext(() => {
            const result = isNotBrowserRefresh(
                {} as ActivatedRouteSnapshot,
                {} as RouterStateSnapshot,
            );
            expect(router.createUrlTree).toHaveBeenCalledWith(['']);
            expect(result).toBe('');
        });
    });

    it('should return true after first navigation even if browser navigation type is reload', () => {
        (router as { navigated: boolean }).navigated = true;
        getEntriesByTypeMock.mockReturnValue([{ type: 'reload' } as PerformanceNavigationTiming]);

        TestBed.runInInjectionContext(() => {
            const result = isNotBrowserRefresh(
                {} as ActivatedRouteSnapshot,
                {} as RouterStateSnapshot,
            );
            expect(result).toBe(true);
        });
    });
});
