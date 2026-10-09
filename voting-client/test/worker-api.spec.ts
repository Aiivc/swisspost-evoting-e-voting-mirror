/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { SessionService } from '../src/session.service';
import { PreparedVoteCache } from '../src/process/prepared-vote-cache';

describe('Worker API', function (): void {
    afterEach(() => {
        jest.restoreAllMocks();
    });

    test('cleanSessionService should clear both the session and the prepared vote cache', async function (): Promise<void> {
        // The worker API module assigns self.onmessage on load, so a worker global is provided before import.
        (globalThis as any).self = globalThis;

        const sessionClean = jest.fn();
        const cacheClean = jest.fn();
        jest.spyOn(SessionService, 'getInstance').mockReturnValue({
            clean: sessionClean,
        } as unknown as SessionService);
        jest.spyOn(PreparedVoteCache, 'getInstance').mockReturnValue({
            clean: cacheClean,
        } as unknown as PreparedVoteCache);

        const { WorkerApi } = await import('../src/worker-api');
        await WorkerApi.cleanSessionService();

        expect(sessionClean).toHaveBeenCalledTimes(1);
        expect(cacheClean).toHaveBeenCalledTimes(1);
    });
});
