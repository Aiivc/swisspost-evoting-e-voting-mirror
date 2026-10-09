/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

/**
 * Wraps the worker calls and responses with a promise.
 */

export class WorkerWrapper {
    private static instance: WorkerWrapper;
    worker: Worker;

    constructor() {
        // Create the worker with its fixed bundle name (see Voter-Portal build configuration)
        this.worker = new Worker('./crypto.ov-worker.js');
        this.worker.onmessage = handleResponseFromWorker;
    }

    /**
     * Provides a fresh new instance of WorkerWrapper.
     * @returns {WorkerWrapper}
     */
    static getInstance(): WorkerWrapper {
        if (!WorkerWrapper.instance) {
            WorkerWrapper.instance = new WorkerWrapper();
        }
        return WorkerWrapper.instance;
    }

    invoke<T>(operation: string, ...args: any[]): Promise<T> {
        const callId = `${operation}-${callIdCounter++}`;
        return sendRequestToWorker<T>(this.worker, {
            callId,
            operation: operation,
            args: args,
        });
    }
}

export type WorkerRequestPayload = {
    callId: string;
    operation: string;
    args: any[];
};

let callIdCounter = 0;

const callbacks = {
    resolves: {} as Record<string, (value: any) => void>,
    rejects: {} as Record<string, (reason?: any) => void>,
};

/**
 * Sends a request to the worker api.
 * @param {Worker} worker - the worker object who expect request.
 * @param {WorkerRequestPayload} payload - the payload to send.
 * @returns {Promise<unknown>|void}
 */
function sendRequestToWorker<T>(worker: Worker, payload: WorkerRequestPayload): Promise<T> {
    const { callId } = payload;
    return new Promise(function (resolve, reject) {
        // Save promise callbacks keyed by unique callId so concurrent calls for the same
        // operation do not collide.
        callbacks.resolves[callId] = resolve;
        callbacks.rejects[callId] = reject;
        // Send request to the worker.
        worker.postMessage(payload);
    });
}

/**
 * Handles a worker response.
 * @param {CustomMessageEvent} workerMessage - the message received from the worker.
 * @returns {Promise<unknown>|unknown}
 */
function handleResponseFromWorker(workerMessage: CustomMessageEvent): void {
    const { callId, operation, result, error } = workerMessage.data;
    if (error) {
        const reject = callbacks.rejects[callId];
        if (reject) {
            reject(error);
        } else {
            throw new Error(`Unhandled worker error [operation: ${operation}]`);
        }
    } else {
        const resolve = callbacks.resolves[callId];
        if (resolve) {
            resolve(result);
        } else {
            throw new Error(`Unhandled worker response [operation: ${operation}]`);
        }
    }

    // Delete callbacks
    delete callbacks.resolves[callId];
    delete callbacks.rejects[callId];
}

interface WorkerResponsePayload {
    callId: string;
    operation: string;
    result?: any;
    error?: any;
}

interface CustomMessageEvent extends MessageEvent {
    data: WorkerResponsePayload;
}
