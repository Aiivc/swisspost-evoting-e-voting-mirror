/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, signal, WritableSignal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, Navigation, Router, RouterStateSnapshot } from '@angular/router';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { ProcessCancellationService } from '@vp/voter-portal-ui-services';
import { NavigateAwayAction } from '@vp/voter-portal-util-types';
import { MockProvider } from 'ng-mocks';
import { confirmDeactivationIfNeeded } from './confirm-deactivation-if-needed.guard';

describe('confirmDeactivationIfNeeded', () => {
    let cancellationService: ProcessCancellationService;
    let modalService: NgbModal;
    let mockNavigation: WritableSignal<Navigation | null>;

    beforeEach(() => {
        mockNavigation = signal(null);

        TestBed.configureTestingModule({
            providers: [
                MockProvider(Router, {
                    createUrlTree: jest.fn().mockImplementation(commands => {
                        return commands.join('/');
                    }),
                    currentNavigation: mockNavigation,
                }),
                MockProvider(ProcessCancellationService),
                MockProvider(NgbModal),
            ],
        });

        cancellationService = TestBed.inject(ProcessCancellationService);
        modalService = TestBed.inject(NgbModal);

        jest.spyOn(modalService, 'hasOpenModals').mockReturnValue(false);
        jest.spyOn(history, 'pushState').mockImplementation();
    });

    describe('route data with reachableSteps', () => {
        function runDeactivationGuard(nextURL: string) {
            return TestBed.runInInjectionContext(() =>
                confirmDeactivationIfNeeded(
                    {} as Component,
                    {
                        data: { reachablePaths: ['authorized-url'] },
                    } as unknown as ActivatedRouteSnapshot,
                    {} as RouterStateSnapshot,
                    { url: nextURL } as RouterStateSnapshot,
                ),
            );
        }

        it('should allow deactivation to navigate to an authorized URL', () => {
            const deactivationAllowed = runDeactivationGuard('authorized-url');

            expect(deactivationAllowed).toBe(true);
        });

        it('should not allow deactivation to navigate to an unauthorized URL', () => {
            const deactivationAllowed = runDeactivationGuard('unauthorized-url');

            expect(deactivationAllowed).toBe(false);
        });

        it('should not allow deactivation if a modal is currently open', () => {
            jest.spyOn(modalService, 'hasOpenModals').mockReturnValueOnce(true);

            const deactivationAllowed = runDeactivationGuard('authorized-url');

            expect(deactivationAllowed).toBe(false);
        });
    });

    describe('route data with navigateAwayAction', () => {
        function runDeactivationGuard(navigateAwayAction: NavigateAwayAction) {
            return TestBed.runInInjectionContext(() =>
                confirmDeactivationIfNeeded(
                    {} as Component,
                    {
                        data: {
                            reachablePaths: ['authorized-url'],
                            navigateAwayAction: navigateAwayAction,
                        },
                    } as unknown as ActivatedRouteSnapshot,
                    {} as RouterStateSnapshot,
                    { url: 'unauthorized-url' } as RouterStateSnapshot,
                ),
            );
        }

        it('should show the "Cancel Vote" dialog', () => {
            jest.spyOn(cancellationService, 'cancelVote');

            const deactivationAllowed = runDeactivationGuard(
                NavigateAwayAction.ShowCancelVoteDialog,
            );

            expect(deactivationAllowed).toBe(false);
            expect(cancellationService.cancelVote).toHaveBeenCalled();
        });

        it('should show the "Leave Process" dialog', () => {
            jest.spyOn(cancellationService, 'leaveProcess');

            const deactivationAllowed = runDeactivationGuard(
                NavigateAwayAction.ShowLeaveProcessDialog,
            );

            expect(deactivationAllowed).toBe(false);
            expect(cancellationService.leaveProcess).toHaveBeenCalled();
        });

        it('should show the "Quit Process" dialog', () => {
            jest.spyOn(cancellationService, 'quitProcess');

            const deactivationAllowed = runDeactivationGuard(
                NavigateAwayAction.ShowQuitProcessDialog,
            );

            expect(deactivationAllowed).toBe(false);
            expect(cancellationService.quitProcess).toHaveBeenCalled();
        });

        it('should log out', () => {
            jest.spyOn(cancellationService, 'logOut');

            const deactivationAllowed = runDeactivationGuard(NavigateAwayAction.LogOut);

            expect(deactivationAllowed).toBe(false);
            expect(cancellationService.logOut).toHaveBeenCalled();
        });

        it('should block the navigation when no navigate away action is defined', () => {
            const deactivationAllowed = runDeactivationGuard(
                undefined as unknown as NavigateAwayAction,
            );

            expect(deactivationAllowed).toBe(false);
            expect(history.pushState).toHaveBeenCalled();
        });
    });

    describe('imperative navigation', () => {
        function runDeactivationGuard(nextURL: string) {
            return TestBed.runInInjectionContext(() =>
                confirmDeactivationIfNeeded(
                    {} as Component,
                    {
                        data: { reachablePaths: ['authorized-url'] },
                    } as unknown as ActivatedRouteSnapshot,
                    {} as RouterStateSnapshot,
                    { url: nextURL } as RouterStateSnapshot,
                ),
            );
        }

        it('should always allow application-driven navigation', () => {
            mockNavigation.set({ trigger: 'imperative' } as Navigation);

            const deactivationAllowed = runDeactivationGuard('unauthorized-url');

            expect(deactivationAllowed).toBe(true);
        });
    });
});
