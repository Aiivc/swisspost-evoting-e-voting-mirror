/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { SessionService } from '../src/session.service';
import { PreparedVoteCache } from '../src/process/prepared-vote-cache';

interface WorkerGlobal {
    postMessage: jest.Mock;
}

function flushPromises(): Promise<void> {
    return new Promise(function (resolve): void {
        setImmediate(resolve);
    });
}

describe('Worker API', function (): void {
    let workerGlobal: WorkerGlobal;
    let onmessage: (workerMessage: MessageEvent) => void;
    let sessionClean: jest.Mock;
    let cacheClean: jest.Mock;

    beforeEach(function (): void {
        sessionClean = jest.fn();
        cacheClean = jest.fn();
        jest.spyOn(SessionService, 'getInstance').mockReturnValue({
            clean: sessionClean,
        } as unknown as SessionService);
        jest.spyOn(PreparedVoteCache, 'getInstance').mockReturnValue({
            clean: cacheClean,
        } as unknown as PreparedVoteCache);
    });

    afterEach(function (): void {
        jest.restoreAllMocks();
        jest.resetModules();
    });

    // The worker api module assigns globalThis.onmessage on load and posts its responses through
    // self, so a worker global is provided before import.
    async function loadWorkerApi(): Promise<typeof import('../src/worker-api')> {
        workerGlobal = { postMessage: jest.fn() };
        (globalThis as any).self = workerGlobal;

        const workerApi = await import('../src/worker-api');
        onmessage = (globalThis as any).onmessage;

        return workerApi;
    }

    test('cleanSessionService should clear both the session and the prepared vote cache', async function (): Promise<void> {
        const { WorkerApi } = await loadWorkerApi();

        await WorkerApi.cleanSessionService();

        expect(sessionClean).toHaveBeenCalledTimes(1);
        expect(cacheClean).toHaveBeenCalledTimes(1);
    });

    test.each(['constructor', 'call', 'apply', '__proto__', 'prototype', 'name'])(
        'onmessage should ignore the operation "%s" which is not an own callable member of the api',
        async function (operation: string): Promise<void> {
            await loadWorkerApi();

            onmessage({
                data: { callId: 1, operation: operation, args: [] },
            } as MessageEvent);
            await flushPromises();

            expect(workerGlobal.postMessage).not.toHaveBeenCalled();
        },
    );

    test('onmessage should dispatch an own callable member of the api', async function (): Promise<void> {
        await loadWorkerApi();

        onmessage({
            data: { callId: 1, operation: 'cleanSessionService', args: [] },
        } as MessageEvent);
        await flushPromises();

        expect(workerGlobal.postMessage).toHaveBeenCalledWith({
            callId: 1,
            operation: 'cleanSessionService',
            result: undefined,
        });
    });
});
