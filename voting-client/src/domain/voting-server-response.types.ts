/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
export interface VotingServerResponse<T> {
    responsePayload: T;
    idempotentResponse: boolean;
}
