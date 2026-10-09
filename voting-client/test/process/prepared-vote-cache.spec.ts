/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { PreparedVoteCache } from '../../src/process/prepared-vote-cache';
import { Vote } from '../../src/protocol/voting-phase/send-vote/create-vote.types';

function createDeferred<T>() {
    let resolve!: (value: T) => void;
    let reject!: (reason?: unknown) => void;
    const promise = new Promise<T>((promiseResolve, promiseReject) => {
        resolve = promiseResolve;
        reject = promiseReject;
    });

    return { promise, resolve, reject };
}

describe('Prepared vote cache', function (): void {
    let preparedVoteCache: PreparedVoteCache;

    beforeEach(() => {
        preparedVoteCache = PreparedVoteCache.getInstance();
        preparedVoteCache.clean();
    });

    afterEach(() => {
        preparedVoteCache.clean();
        jest.restoreAllMocks();
    });

    test('should return a prepared vote when the fingerprint matches', async function (): Promise<void> {
        const preparedVote: Vote = {} as unknown as Vote;
        const fallback = jest.fn(() => Promise.resolve({} as unknown as Vote));

        preparedVoteCache.prepare('same-fingerprint', Promise.resolve(preparedVote));

        await expect(preparedVoteCache.consume('same-fingerprint', fallback)).resolves.toBe(
            preparedVote,
        );
        expect(fallback).not.toHaveBeenCalled();
    });

    test('should fall back when the fingerprint differs', async function (): Promise<void> {
        const preparedDeferred = createDeferred<Vote>();
        const fallbackVote: Vote = {} as unknown as Vote;
        const fallback = jest.fn(() => Promise.resolve(fallbackVote));

        preparedVoteCache.prepare('first-fingerprint', preparedDeferred.promise);

        await expect(preparedVoteCache.consume('second-fingerprint', fallback)).resolves.toBe(
            fallbackVote,
        );

        preparedDeferred.resolve({} as unknown as Vote);
        expect(fallback).toHaveBeenCalledTimes(1);
    });

    test('should clear only the matching prepared vote', async function (): Promise<void> {
        const preparedDeferred = createDeferred<Vote>();
        const fallback = jest.fn(() => Promise.resolve({} as unknown as Vote));

        preparedVoteCache.prepare('first-fingerprint', preparedDeferred.promise);
        preparedVoteCache.cleanIfCurrent('second-fingerprint');
        preparedDeferred.resolve({} as unknown as Vote);

        await expect(preparedVoteCache.consume('first-fingerprint', fallback)).resolves.toEqual({});
        expect(fallback).not.toHaveBeenCalled();
    });

    test('should return the same prepared vote when consumed twice with the same fingerprint', async function (): Promise<void> {
        const preparedVote: Vote = {} as unknown as Vote;
        const fallback = jest.fn(() => Promise.resolve({} as unknown as Vote));

        preparedVoteCache.prepare('same-fingerprint', Promise.resolve(preparedVote));

        await expect(preparedVoteCache.consume('same-fingerprint', fallback)).resolves.toBe(
            preparedVote,
        );
        await expect(preparedVoteCache.consume('same-fingerprint', fallback)).resolves.toBe(
            preparedVote,
        );
        expect(fallback).not.toHaveBeenCalled();
    });
});
