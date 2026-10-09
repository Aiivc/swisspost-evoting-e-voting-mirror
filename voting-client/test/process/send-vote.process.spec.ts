/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { VotingServerResponse } from '../../src/domain/voting-server-response.types';
import { SessionService } from '../../src/session.service';
import { SendVoteProcess } from '../../src/process/send-vote.process';
import { VotingServerService } from '../../src/process/voting-server.service';
import { PreparedVoteCache } from '../../src/process/prepared-vote-cache';
import { getAuthenticationChallenge } from '../../src/protocol/voting-phase/authenticate-voter/get-authentication-challenge.algorithm';
import { getShortChoiceReturnCodes } from '../../src/domain/short-choice-return-code-builder';
import { getAbstentionChoiceReturnCodes } from '../../src/domain/abstention-choice-return-codes-builder';
import { validateSendVoteResponsePayload } from '../../src/domain/validations/send-vote-validation';
import { Vote } from '../../src/protocol/voting-phase/send-vote/create-vote.types';
import { SendVoteResponsePayload } from '../../src/domain/send-vote.types';
import { PresentationGroupAnswers } from 'e-voting-libraries-ui-kit';

jest.mock(
    '../../src/protocol/voting-phase/authenticate-voter/get-authentication-challenge.algorithm',
    () => ({
        getAuthenticationChallenge: jest.fn(),
    }),
);

jest.mock('../../src/domain/short-choice-return-code-builder', () => ({
    getShortChoiceReturnCodes: jest.fn(),
}));

jest.mock('../../src/domain/abstention-choice-return-codes-builder', () => ({
    getAbstentionChoiceReturnCodes: jest.fn(),
}));

jest.mock('../../src/domain/validations/send-vote-validation', () => ({
    validateSendVoteResponsePayload: jest.fn(),
}));

function createDeferred<T>() {
    let resolve!: (value: T) => void;
    let reject!: (reason?: unknown) => void;
    const promise = new Promise<T>((promiseResolve, promiseReject) => {
        resolve = promiseResolve;
        reject = promiseReject;
    });

    return { promise, resolve, reject };
}

describe('Send vote process', function (): void {
    const electionEventId = '34caee78ed3d4cf981ca06b659f558eb';
    const verificationCardSetId = '34caee78ed3d4cf981ca06b659f558ec';
    const verificationCardId = '34caee78ed3d4cf981ca06b659f558ed';
    const startVotingKey = '4d65ej2adb4ia6ghhzb52kg6';
    const extendedAuthenticationFactor = { value: '1990-01-01' } as any;
    const voterAuthenticationData = {
        electionEventId,
        verificationCardSetId,
        verificationCardId,
    } as any;
    const sendVoteResponsePayload: SendVoteResponsePayload = {
        shortChoiceReturnCodes: ['abcd'],
    };
    const votingServerResponse: VotingServerResponse<SendVoteResponsePayload> = {
        responsePayload: sendVoteResponsePayload,
        idempotentResponse: false,
    };

    let preparedVoteCache: PreparedVoteCache;
    let process: SendVoteProcess;
    let sendVoteMock: jest.SpyInstance;
    let sessionService: {
        voterAuthenticationData: jest.Mock;
        startVotingKey: jest.Mock;
        extendedAuthenticationFactor: jest.Mock;
        primitivesParams: jest.Mock;
        electoralModelContext: jest.Mock;
    };

    beforeEach(() => {
        preparedVoteCache = PreparedVoteCache.getInstance();
        preparedVoteCache.clean();

        sessionService = {
            voterAuthenticationData: jest.fn(() => voterAuthenticationData),
            startVotingKey: jest.fn(() => startVotingKey),
            extendedAuthenticationFactor: jest.fn(() => extendedAuthenticationFactor),
            primitivesParams: jest.fn(() => ({ primesMappingTable: {} })),
            electoralModelContext: jest.fn(() => ({})),
        };

        jest.spyOn(SessionService, 'getInstance').mockReturnValue(
            sessionService as unknown as SessionService,
        );
        sendVoteMock = jest
            .spyOn(VotingServerService.prototype, 'sendVote')
            .mockResolvedValue(votingServerResponse);
        (getAuthenticationChallenge as jest.Mock).mockResolvedValue({
            derivedVoterIdentifier: 'derived-voter',
            derivedAuthenticationChallenge: 'derived-challenge',
            authenticationNonce: {} as any,
        });
        (getShortChoiceReturnCodes as jest.Mock).mockReturnValue([
            {
                questionIdentification: 'q1',
                shortChoiceReturnCode: 'abcd',
            },
        ]);
        (getAbstentionChoiceReturnCodes as jest.Mock).mockReturnValue([]);
        (validateSendVoteResponsePayload as jest.Mock).mockImplementation(() => undefined);

        process = new SendVoteProcess();
    });

    afterEach(() => {
        preparedVoteCache.clean();
        jest.restoreAllMocks();
    });

    test('should compute a stable fingerprint for reordered answers', function (): void {
        const answersA = [
            {
                position: 1,
                nested: { b: 2, a: 1 },
            },
        ] as any;
        const answersB = [
            {
                nested: { a: 1, b: 2 },
                position: 1,
            },
        ] as any;

        const fingerprintA = (process as any).computeAnswersFingerprint(answersA);
        const fingerprintB = (process as any).computeAnswersFingerprint(answersB);

        expect(fingerprintA).toBe(fingerprintB);
    });

    test('should reuse the prepared vote when submitting', async function (): Promise<void> {
        const deferredVote = createDeferred<Vote>();
        const preparedVote = {} as unknown as Vote;
        const buildVoteMock = jest
            .spyOn(process as any, 'buildVote')
            .mockReturnValue(deferredVote.promise);
        const prepareSpy = jest.spyOn(preparedVoteCache, 'prepare');
        const consumeSpy = jest.spyOn(preparedVoteCache, 'consume');
        const prepareSendVoteRequestPayloadMock = jest
            .spyOn(process as any, 'prepareSendVoteRequestPayload')
            .mockReturnValue({ payload: 'prepared' } as any);

        const presentationGroupAnswers: PresentationGroupAnswers[] = [
            {
                position: 1,
                nested: { b: 2, a: 1 },
            },
        ] as any;

        const preparePromise = process.prepareVote(presentationGroupAnswers);
        const sendPromise = process.sendVote([
            {
                nested: { a: 1, b: 2 },
                position: 1,
            },
        ] as any);

        expect(buildVoteMock).toHaveBeenCalledTimes(1);
        expect(prepareSpy).toHaveBeenCalledTimes(1);
        expect(consumeSpy).toHaveBeenCalledTimes(1);

        const prepareFingerprint = prepareSpy.mock.calls[0][0];
        const consumeFingerprint = consumeSpy.mock.calls[0][0];
        expect(consumeFingerprint).toBe(prepareFingerprint);
        expect(prepareSpy.mock.calls[0][1]).toBe(deferredVote.promise);

        deferredVote.resolve(preparedVote);

        await expect(preparePromise).resolves.toBeUndefined();
        await expect(sendPromise).resolves.toEqual({
            shortChoiceReturnCodes: [
                {
                    questionIdentification: 'q1',
                    shortChoiceReturnCode: 'abcd',
                },
            ],
            abstentionChoiceReturnCodes: [],
            idempotentResponse: false,
        });

        expect(prepareSendVoteRequestPayloadMock).toHaveBeenCalledWith(preparedVote, {
            derivedVoterIdentifier: 'derived-voter',
            derivedAuthenticationChallenge: 'derived-challenge',
            authenticationNonce: {} as any,
        });

        expect(getAuthenticationChallenge).toHaveBeenCalledWith(
            {
                electionEventId,
            },
            'sendVote',
            startVotingKey,
            extendedAuthenticationFactor,
        );
        expect(sendVoteMock).toHaveBeenCalledTimes(1);
        expect(getShortChoiceReturnCodes).toHaveBeenCalledTimes(1);
        expect(getAbstentionChoiceReturnCodes).toHaveBeenCalledTimes(1);
    });

    test('should clear the prepared vote after a successful send', async function (): Promise<void> {
        const preparedVote = {} as unknown as Vote;
        jest.spyOn(process as any, 'buildVote').mockResolvedValue(preparedVote);
        jest.spyOn(process as any, 'prepareSendVoteRequestPayload').mockReturnValue({
            payload: 'prepared',
        } as any);
        const cleanIfCurrentSpy = jest.spyOn(preparedVoteCache, 'cleanIfCurrent');

        const presentationGroupAnswers: PresentationGroupAnswers[] = [{ position: 1 }] as any;

        await process.prepareVote(presentationGroupAnswers);
        await process.sendVote(presentationGroupAnswers);

        const fingerprint = (process as any).computeAnswersFingerprint(presentationGroupAnswers);
        expect(cleanIfCurrentSpy).toHaveBeenCalledWith(fingerprint);

        // The cache no longer holds the vote, so a subsequent consume falls back.
        const fallback = jest.fn(() => Promise.resolve({} as unknown as Vote));
        await preparedVoteCache.consume(fingerprint, fallback);
        expect(fallback).toHaveBeenCalledTimes(1);
    });

    test('should keep the prepared vote when the send fails', async function (): Promise<void> {
        const preparedVote = {} as unknown as Vote;
        jest.spyOn(process as any, 'buildVote').mockResolvedValue(preparedVote);
        jest.spyOn(process as any, 'prepareSendVoteRequestPayload').mockReturnValue({
            payload: 'prepared',
        } as any);
        sendVoteMock.mockRejectedValue(new Error('network error'));
        const cleanIfCurrentSpy = jest.spyOn(preparedVoteCache, 'cleanIfCurrent');

        const presentationGroupAnswers: PresentationGroupAnswers[] = [{ position: 1 }] as any;

        await process.prepareVote(presentationGroupAnswers);
        await expect(process.sendVote(presentationGroupAnswers)).rejects.toThrow('network error');

        expect(cleanIfCurrentSpy).not.toHaveBeenCalled();

        // The prepared vote is still cached, so a consume reuses it without falling back.
        const fingerprint = (process as any).computeAnswersFingerprint(presentationGroupAnswers);
        const fallback = jest.fn(() => Promise.resolve({} as unknown as Vote));
        await expect(preparedVoteCache.consume(fingerprint, fallback)).resolves.toBe(preparedVote);
        expect(fallback).not.toHaveBeenCalled();
    });

    test('should keep the prepared vote when the response validation fails', async function (): Promise<void> {
        const preparedVote = {} as unknown as Vote;
        jest.spyOn(process as any, 'buildVote').mockResolvedValue(preparedVote);
        jest.spyOn(process as any, 'prepareSendVoteRequestPayload').mockReturnValue({
            payload: 'prepared',
        } as any);
        (validateSendVoteResponsePayload as jest.Mock).mockImplementation(() => {
            throw new Error('invalid response payload');
        });
        const cleanIfCurrentSpy = jest.spyOn(preparedVoteCache, 'cleanIfCurrent');

        const presentationGroupAnswers: PresentationGroupAnswers[] = [{ position: 1 }] as any;

        await process.prepareVote(presentationGroupAnswers);
        await expect(process.sendVote(presentationGroupAnswers)).rejects.toThrow(
            'invalid response payload',
        );

        // The vote is cleared only after a successful validation, so a failed validation retains it.
        expect(cleanIfCurrentSpy).not.toHaveBeenCalled();

        const fingerprint = (process as any).computeAnswersFingerprint(presentationGroupAnswers);
        const fallback = jest.fn(() => Promise.resolve({} as unknown as Vote));
        await expect(preparedVoteCache.consume(fingerprint, fallback)).resolves.toBe(preparedVote);
        expect(fallback).not.toHaveBeenCalled();
    });
});
