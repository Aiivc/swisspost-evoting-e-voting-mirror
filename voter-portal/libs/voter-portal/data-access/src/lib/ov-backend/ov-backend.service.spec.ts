/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { TestBed } from '@angular/core/testing';
import {
    BackendError,
    ConfirmVoteResponse,
    OvApi,
    SendVoteResponse,
    Voter,
    VoterPortalConfig,
} from '@vp/voter-portal-util-types';
import { OvBackendService } from './ov-backend.service';
import { PresentationGroupAnswers } from 'e-voting-libraries-ui-kit';

const mockVoter: Voter = {
    startVotingKey: '',
    extendedFactor: '',
};

class MockOvApi implements OvApi {
    authenticateVoter = jest.fn().mockReturnValue(Promise.resolve({}));
    prepareVote = jest.fn().mockReturnValue(Promise.resolve());
    cancelPreparedVote = jest.fn().mockReturnValue(Promise.resolve());
    sendVote = jest.fn().mockReturnValue(
        Promise.resolve({
            shortChoiceReturnCodes: [],
            abstentionChoiceReturnCodes: [],
        }),
    );
    confirmVote = jest.fn().mockReturnValue(Promise.resolve(''));
    isBrowserCompatible = jest.fn().mockReturnValue(Promise.resolve(true));
    configureVoterPortal = jest.fn().mockReturnValue(Promise.resolve({}));
    cleanSessionService = jest.fn();
}

describe('BackendService', () => {
    let backendService: OvBackendService;
    let mockOvApi: MockOvApi;

    beforeEach(() => {
        TestBed.configureTestingModule({
            providers: [OvBackendService],
        });

        backendService = TestBed.inject(OvBackendService);

        mockOvApi = new MockOvApi();
        Object.assign(global, { OvApi: () => mockOvApi });
        Object.assign(window, { OvApi: mockOvApi });
    });

    function throwError() {
        throw new Error();
    }

    describe('authenticateVoter', () => {
        it('should return the authentication response fetched from the OvApi', async () => {
            const mockOvApiResponse = {
                mockAuthenticateVoterResponse: 'mockAuthenticateVoterResponse',
            };

            mockOvApi.authenticateVoter.mockReturnValueOnce(mockOvApiResponse);
            const authenticateVoterResponse = await backendService.authenticateVoter(
                mockVoter,
                {} as VoterPortalConfig,
            );

            expect(authenticateVoterResponse).toBe(mockOvApiResponse);
        });

        it('should throw a backend error if the OvApi throws an error', async () => {
            mockOvApi.authenticateVoter.mockImplementationOnce(throwError);

            await expect(
                backendService.authenticateVoter(mockVoter, {} as VoterPortalConfig),
            ).rejects.toBeInstanceOf(BackendError);
        });
    });

    describe('sendVote', () => {
        it('should return the send vote response fetched from the OvApi', async () => {
            const mockSendVoteResponse: SendVoteResponse = {
                shortChoiceReturnCodes: [
                    {
                        questionIdentification: 'mockQuestionIdentification',
                        shortChoiceReturnCode: 'mockChoiceReturnCode',
                    },
                ],
                abstentionChoiceReturnCodes: [
                    {
                        presentationGroupIdentification: 'mockPresentationGroupIdentification',
                        abstentionChoiceReturnCode: 'mockAbstentionChoiceReturnCode',
                    },
                ],
                idempotentResponse: false,
            };

            mockOvApi.sendVote.mockReturnValueOnce(mockSendVoteResponse);
            const sendVoteResponse = await backendService.sendVote(
                [] as PresentationGroupAnswers[],
            );

            expect(sendVoteResponse).toBe(mockSendVoteResponse);
        });

        describe('prepareVote', () => {
            it('should forward the prepare vote call to the OvApi', async () => {
                const presentationGroupAnswers = [] as PresentationGroupAnswers[];
                await backendService.prepareVote(presentationGroupAnswers);
                expect(mockOvApi.prepareVote).toHaveBeenCalledWith(presentationGroupAnswers);
            });

            it('should throw a backend error if the OvApi throws an error', async () => {
                mockOvApi.prepareVote.mockImplementationOnce(throwError);
                await expect(
                    backendService.prepareVote([] as PresentationGroupAnswers[]),
                ).rejects.toBeInstanceOf(BackendError);
            });
        });

        describe('cancelPreparedVote', () => {
            it('should forward the cancel prepared vote call to the OvApi', async () => {
                await backendService.cancelPreparedVote();
                expect(mockOvApi.cancelPreparedVote).toHaveBeenCalled();
            });

            it('should throw a backend error if the OvApi throws an error', async () => {
                mockOvApi.cancelPreparedVote.mockImplementationOnce(throwError);
                await expect(backendService.cancelPreparedVote()).rejects.toBeInstanceOf(
                    BackendError,
                );
            });
        });

        it('should throw a backend error if the OvApi throws an error', async () => {
            mockOvApi.sendVote.mockImplementationOnce(throwError);

            await expect(
                backendService.sendVote([] as PresentationGroupAnswers[]),
            ).rejects.toBeInstanceOf(BackendError);
        });
    });

    describe('confirmVote', () => {
        it('should return the vote cast code fetched from the OvApi', async () => {
            const mockVoteCastReturnCode = 'mockVoteCastReturnCode';

            mockOvApi.confirmVote.mockReturnValueOnce({
                voteCastReturnCode: mockVoteCastReturnCode,
                idempotentResponse: false,
            });
            const confirmVoteResponse: ConfirmVoteResponse = await backendService.confirmVote('');

            expect(confirmVoteResponse).toStrictEqual({
                voteCastReturnCode: mockVoteCastReturnCode,
                idempotentResponse: false,
            });
        });

        it('should throw a backend error if the OvApi throws an error', async () => {
            mockOvApi.confirmVote.mockImplementationOnce(throwError);

            await expect(backendService.confirmVote('')).rejects.toBeInstanceOf(BackendError);
        });
    });

    describe('isBrowserCompatible', () => {
        it('should return true if the OvApi indicates the browser is compatible', async () => {
            mockOvApi.isBrowserCompatible.mockReturnValueOnce(Promise.resolve(true));
            const isCompatible = await backendService.isBrowserCompatible();
            expect(isCompatible).toBe(true);
        });

        it('should throw a backend error if the OvApi throws an error', async () => {
            mockOvApi.isBrowserCompatible.mockImplementationOnce(throwError);
            await expect(backendService.isBrowserCompatible()).rejects.toBeInstanceOf(BackendError);
        });
    });
});
