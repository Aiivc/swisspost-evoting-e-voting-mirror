/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { SendVoteProcess } from './process/send-vote.process';
import { SendVoteResponse } from './domain/send-vote.types';
import { ConfirmVoteProcess } from './process/confirm-vote.process';
import { ConfirmVoteResponse } from './domain/confirm-vote.types';
import { AuthenticateVoterProcess } from './process/authenticate-voter.process';
import { AuthenticateVoterResponse } from './domain/authenticate-voter.types';
import { PresentationGroupAnswers } from 'e-voting-libraries-ui-kit';
import { CompatibilityCheckProcess } from './process/compatibility-check.process';
import { ConfigureVoterPortalProcess } from './process/configure-voter-portal.process';
import { SessionService } from './session.service';
import { PreparedVoteCache } from './process/prepared-vote-cache';

/**
 * Provides an api for the worker calls.
 */
export class WorkerApi {
    public static authenticateVoter(
        electionEventId: string,
        startVotingKey: string,
        extendedAuthenticationFactorValue?: string,
    ): Promise<AuthenticateVoterResponse> {
        const authenticateVoterProcess: AuthenticateVoterProcess = new AuthenticateVoterProcess();
        return authenticateVoterProcess.authenticateVoter(
            electionEventId,
            startVotingKey,
            extendedAuthenticationFactorValue,
        );
    }

    public static sendVote(
        presentationGroupAnswers: PresentationGroupAnswers[],
    ): Promise<SendVoteResponse> {
        const sendVoteProcess: SendVoteProcess = new SendVoteProcess();
        return sendVoteProcess.sendVote(presentationGroupAnswers);
    }

    public static prepareVote(presentationGroupAnswers: PresentationGroupAnswers[]): Promise<void> {
        const sendVoteProcess: SendVoteProcess = new SendVoteProcess();
        return sendVoteProcess.prepareVote(presentationGroupAnswers);
    }

    public static cancelPreparedVote(): Promise<void> {
        const sendVoteProcess: SendVoteProcess = new SendVoteProcess();
        sendVoteProcess.cancelPreparedVote();
        return Promise.resolve();
    }

    public static confirmVote(ballotCastingKey: string): Promise<ConfirmVoteResponse> {
        const confirmVoteProcess: ConfirmVoteProcess = new ConfirmVoteProcess();
        return confirmVoteProcess.confirmVote(ballotCastingKey);
    }

    public static isBrowserCompatible(): Promise<boolean> {
        const compatibilityCheckProcess: CompatibilityCheckProcess =
            new CompatibilityCheckProcess();
        return compatibilityCheckProcess.isBrowserCompatible();
    }

    public static configureVoterPortal(electionEventId: string, eGovToken?: string): Promise<{}> {
        const configureVoterPortalProcess: ConfigureVoterPortalProcess =
            new ConfigureVoterPortalProcess();
        return configureVoterPortalProcess.configureVoterPortal(electionEventId, eGovToken);
    }

    public static cleanSessionService(): Promise<void> {
        SessionService.getInstance().clean();
        PreparedVoteCache.getInstance().clean();
        return Promise.resolve();
    }
}

/**
 * @typedef {object} WorkerRequestPayload.
 * @property {string} operation, the operation to invoke.
 * @property {Array} args, arguments for the invoked operation.
 */

/**
 * @typedef {object} MessageEvent.
 * @property {WorkerRequestPayload} data, the request from the api.
 */

/**
 * Handles a request from the api.
 * @param {MessageEvent} workerMessage - the message received from the worker.
 * @returns {Promise<unknown>} - operation response.
 */
globalThis.onmessage = function handleRequestFromApi(workerMessage: MessageEvent): void {
    const { callId, operation, args } = workerMessage.data;
    // Validate operation
    if (
        !operation ||
        !Object.prototype.hasOwnProperty.call(WorkerApi, operation) ||
        typeof WorkerApi[operation] !== 'function'
    ) {
        return;
    }
    let response;
    try {
        response = WorkerApi[operation](...args);
    } catch (error) {
        throw new Error(`Error calling the Worker API. [operation: "${operation}, error:${error}]`);
    }

    // Handling only the result and error (no progress or pending).
    response.then(
        (promiseResult: any) => {
            self.postMessage({
                callId: callId,
                operation: operation,
                result: promiseResult,
            });
        },
        (promiseError: any) => {
            // Prepare log error
            let loggedMessage: string;
            let loggedCause: string;
            if (promiseError.cause) {
                loggedMessage = promiseError.message;
                loggedCause = promiseError.cause;
            } else {
                loggedMessage = 'Unexpected error.';
                loggedCause = promiseError.message ? promiseError.message : promiseError.name;
            }

            const consoleError: ConsoleError = {
                operation: operation,
                message: loggedMessage,
                cause: loggedCause,
            };
            console.error('Error:', consoleError);

            // Bubble up the error
            self.postMessage({
                callId: callId,
                operation: operation,
                error: promiseError.errorResponse ? promiseError.errorResponse : { status: 0 },
            });
        },
    );
};

interface ConsoleError {
    operation: string;
    message: string;
    cause: string;
}
