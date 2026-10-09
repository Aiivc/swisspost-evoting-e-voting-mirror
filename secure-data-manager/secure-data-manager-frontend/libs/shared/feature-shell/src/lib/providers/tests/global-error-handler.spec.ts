/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { TestBed } from '@angular/core/testing';

import { GlobalErrorHandler } from '../global-error-handler';

describe('GlobalErrorHandler', () => {
    let consoleErrorSpy: jest.SpyInstance;

    let globalErrorHandler: GlobalErrorHandler;

    beforeEach(() => {
        consoleErrorSpy = jest.spyOn(console, 'error').mockImplementation();

        TestBed.configureTestingModule({
            providers: [GlobalErrorHandler],
        });

        globalErrorHandler = TestBed.inject(GlobalErrorHandler);
    });

    afterEach(() => {
        consoleErrorSpy.mockRestore();
    });

    it('should log the error', () => {
        const error = new Error('MOCK ERROR');

        globalErrorHandler.handleError(error);

        expect(consoleErrorSpy).toHaveBeenNthCalledWith(1, error);
    });

    it('should not log anything when there is no error', () => {
        globalErrorHandler.handleError();

        expect(consoleErrorSpy).not.toHaveBeenCalled();
    });
});
