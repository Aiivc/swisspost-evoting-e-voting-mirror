/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { TestBed } from '@angular/core/testing';
import { Store } from '@ngrx/store';
import { provideMockStore } from '@ngrx/store/testing';
import { ConfirmationService } from '@vp/voter-portal-ui-confirmation';
import { CancelMode } from '@vp/voter-portal-util-types';
import { MockProvider } from 'ng-mocks';
import { of } from 'rxjs';

import { CancelState, ProcessCancellationService } from './process-cancellation.service';

describe('ProcessCancellationService', () => {
    let service: ProcessCancellationService;
    let store: Store;
    let confirmationService: ConfirmationService;

    const loggedOutAction = expect.objectContaining({ type: '[Generic] Logged out' });

    function setConfirmationResult(confirmed: boolean) {
        jest.spyOn(confirmationService, 'confirm').mockReturnValue(of(confirmed));
    }

    beforeEach(() => {
        TestBed.configureTestingModule({
            providers: [provideMockStore({}), MockProvider(ConfirmationService)],
        });
        service = TestBed.inject(ProcessCancellationService);
        store = TestBed.inject(Store);
        confirmationService = TestBed.inject(ConfirmationService);

        jest.spyOn(store, 'dispatch');
        setConfirmationResult(true);
    });

    it('should be created', () => {
        expect(service).toBeTruthy();
    });

    describe('confirm', () => {
        it('should show the cancel vote dialog for the CancelVote mode', () => {
            jest.spyOn(service, 'cancelVote');

            service.confirm(CancelMode.CancelVote);

            expect(service.cancelVote).toHaveBeenCalled();
        });

        it('should show the leave process dialog for the LeaveProcess mode', () => {
            jest.spyOn(service, 'leaveProcess');

            service.confirm(CancelMode.LeaveProcess);

            expect(service.leaveProcess).toHaveBeenCalled();
        });

        it('should show the quit process dialog for the QuitProcess mode', () => {
            jest.spyOn(service, 'quitProcess');

            service.confirm(CancelMode.QuitProcess);

            expect(service.quitProcess).toHaveBeenCalled();
        });
    });

    describe('cancelVote', () => {
        it('should open a confirmation modal with the cancel vote configuration', () => {
            service.cancelVote();

            expect(confirmationService.confirm).toHaveBeenCalledWith(
                expect.objectContaining({
                    title: 'cancelvote.title',
                    content: 'cancelvote.note',
                    confirmLabel: 'cancelvote.yes',
                    cancelLabel: 'cancelvote.no',
                }),
            );
        });

        it('should log out with the cancel vote state when confirmed', () => {
            setConfirmationResult(true);

            service.cancelVote();

            expect(service.cancelState).toBe(CancelState.CANCEL_VOTE);
            expect(store.dispatch).toHaveBeenCalledWith(loggedOutAction);
        });

        it('should not log out when the cancellation is dismissed', () => {
            setConfirmationResult(false);

            service.cancelVote();

            expect(service.cancelState).toBe(CancelState.NO_CANCEL_VOTE_OR_LEAVE_PROCESS);
            expect(store.dispatch).not.toHaveBeenCalled();
        });
    });

    describe('leaveProcess', () => {
        it('should open a confirmation modal with the leave process configuration', () => {
            service.leaveProcess();

            expect(confirmationService.confirm).toHaveBeenCalledWith(
                expect.objectContaining({
                    title: 'leaveprocess.title',
                    content: 'leaveprocess.note',
                    confirmLabel: 'leaveprocess.yes',
                    cancelLabel: 'leaveprocess.no',
                }),
            );
        });

        it('should log out with the leave process state when confirmed', () => {
            setConfirmationResult(true);

            service.leaveProcess();

            expect(service.cancelState).toBe(CancelState.LEAVE_PROCESS);
            expect(store.dispatch).toHaveBeenCalledWith(loggedOutAction);
        });

        it('should not log out when the exit is dismissed', () => {
            setConfirmationResult(false);

            service.leaveProcess();

            expect(service.cancelState).toBe(CancelState.NO_CANCEL_VOTE_OR_LEAVE_PROCESS);
            expect(store.dispatch).not.toHaveBeenCalled();
        });
    });

    describe('quitProcess', () => {
        it('should open a confirmation modal with the quit process configuration', () => {
            service.quitProcess();

            expect(confirmationService.confirm).toHaveBeenCalledWith(
                expect.objectContaining({
                    title: 'quitprocess.title',
                    content: 'quitprocess.note',
                    confirmLabel: 'quitprocess.yes',
                    cancelLabel: 'quitprocess.no',
                }),
            );
        });

        it('should log out with the quit state when confirmed', () => {
            setConfirmationResult(true);

            service.quitProcess();

            expect(service.cancelState).toBe(CancelState.QUIT);
            expect(store.dispatch).toHaveBeenCalledWith(loggedOutAction);
        });

        it('should not log out when the quit is dismissed', () => {
            setConfirmationResult(false);

            service.quitProcess();

            expect(service.cancelState).toBe(CancelState.NO_CANCEL_VOTE_OR_LEAVE_PROCESS);
            expect(store.dispatch).not.toHaveBeenCalled();
        });
    });

    describe('logOut', () => {
        it('should dispatch the logged out action and default to the no cancel state', () => {
            service.logOut();

            expect(service.cancelState).toBe(CancelState.NO_CANCEL_VOTE_OR_LEAVE_PROCESS);
            expect(store.dispatch).toHaveBeenCalledWith(loggedOutAction);
        });

        it('should set the provided cancel state', () => {
            service.logOut(CancelState.QUIT);

            expect(service.cancelState).toBe(CancelState.QUIT);
            expect(store.dispatch).toHaveBeenCalledWith(loggedOutAction);
        });
    });

    describe('reset', () => {
        it('should reset the cancel state to the default', () => {
            service.cancelState = CancelState.CANCEL_VOTE;

            service.reset();

            expect(service.cancelState).toBe(CancelState.NO_CANCEL_VOTE_OR_LEAVE_PROCESS);
        });
    });
});
