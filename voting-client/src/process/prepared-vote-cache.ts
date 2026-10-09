/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { Vote } from '../protocol/voting-phase/send-vote/create-vote.types';

interface PreparedVoteEntry {
    fingerprint: string;
    votePromise: Promise<Vote>;
}

/**
 * Stores a prepared vote in worker memory until it is consumed or cleared.
 *
 * The fingerprint used as the cache key is not part of the cryptographic protocol and provides no security
 * guarantee. It only lets the cache detect that the vote it holds was built from answers the voter has since
 * changed, so that the stale vote is dropped and the vote is rebuilt from the current answers.
 */
export class PreparedVoteCache {
    private static instance: PreparedVoteCache;
    private preparedVote?: PreparedVoteEntry;

    private constructor() {}

    /**
     * Returns the singleton cache used by the worker.
     *
     * @returns {PreparedVoteCache} the shared cache instance.
     */
    public static getInstance(): PreparedVoteCache {
        if (!PreparedVoteCache.instance) {
            PreparedVoteCache.instance = new PreparedVoteCache();
        }
        return PreparedVoteCache.instance;
    }

    /**
     * Stores the prepared vote under the given fingerprint.
     *
     * @param {string} fingerprint the stable fingerprint of the answers.
     * @param {Promise<Vote>} votePromise the in-flight or resolved vote.
     */
    public prepare(fingerprint: string, votePromise: Promise<Vote>): void {
        this.preparedVote = {
            fingerprint,
            votePromise,
        };
    }

    /**
     * Reuses the prepared vote when the fingerprint matches, otherwise rebuilds it.
     *
     * @param {string} fingerprint the fingerprint of the current answers.
     * @param {() => Promise<Vote>} fallback builds the vote when the cache is stale.
     *
     * @returns {Promise<Vote>} the prepared or rebuilt vote.
     */
    public async consume(fingerprint: string, fallback: () => Promise<Vote>): Promise<Vote> {
        const preparedVote: PreparedVoteEntry | undefined = this.preparedVote;

        if (preparedVote?.fingerprint === fingerprint) {
            return await preparedVote.votePromise;
        } else {
            this.preparedVote = undefined;
        }

        return await fallback();
    }

    /**
     * Clears the cached prepared vote.
     */
    public clean(): void {
        this.preparedVote = undefined;
    }

    /**
     * Clears the cached prepared vote only when the fingerprint still matches.
     *
     * @param {string} fingerprint the fingerprint to compare with the cached vote.
     */
    public cleanIfCurrent(fingerprint: string): void {
        if (this.preparedVote?.fingerprint === fingerprint) {
            this.preparedVote = undefined;
        }
    }
}
