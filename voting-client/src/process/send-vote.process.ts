/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { Vote } from '../protocol/voting-phase/send-vote/create-vote.types';
import { createVote } from '../protocol/voting-phase/send-vote/create-vote.algorithm';
import { validateUUID } from '../domain/validations/validations';
import { ImmutableArray } from 'crypto-primitives-ts/lib/esm/immutable_array';
import { ZqElement } from 'crypto-primitives-ts/lib/esm/math/zq_element';
import { ZqGroup } from 'crypto-primitives-ts/lib/esm/math/zq_group';
import { SessionService } from '../session.service';
import { PreparedVoteCache } from './prepared-vote-cache';
import { PrimitivesParams } from '../domain/primitives-params.types';
import { VotingServerService } from './voting-server.service';
import { AuthenticationChallengeOutput } from '../protocol/voting-phase/authenticate-voter/get-authentication-challenge.types';
import { VoterAuthenticationData } from '../domain/authenticate-voter.types';
import { getAuthenticationChallenge } from '../protocol/voting-phase/authenticate-voter/get-authentication-challenge.algorithm';
import { SendVoteRequestPayload, SendVoteResponse } from '../domain/send-vote.types';
import {
    serializeElGamalCiphertext,
    serializeExponentiationProof,
    serializeGqGroup,
    serializeImmutableBigInteger,
    serializePlaintextEqualityProof,
} from '../domain/request-payload-serializer';
import { PresentationGroupAnswers } from 'e-voting-libraries-ui-kit';
import { getSelectedActualVotingOptions } from '../domain/election/selected-actual-voting-options-builder';
import { PrimesMappingTable } from '../domain/election/primes-mapping-table';
import { getSelectedWriteIns } from '../domain/election/selected-write-ins-builder';
import { getSelectedAbstentions } from '../domain/election/selected-abstentions-builder';
import { GroupVector } from 'crypto-primitives-ts/lib/esm/group_vector';
import { ElectoralModelContext } from '../domain/election/electoral-model-context';
import { getShortChoiceReturnCodes } from '../domain/short-choice-return-code-builder';
import { validateSendVoteResponsePayload } from '../domain/validations/send-vote-validation';
import { ExtendedAuthenticationFactor } from '../domain/extended-authentication-factor';
import { getAbstentionChoiceReturnCodes } from '../domain/abstention-choice-return-codes-builder';
import { HashService } from 'crypto-primitives-ts/lib/esm/hashing/hash_service';
import { Base64Service } from 'crypto-primitives-ts/lib/esm/math/base64_service';

/**
 * This process implements the sendVote phase of the protocol:
 *  - Receives the PresentationGroupAnswers from the Voter Portal.
 *  - Builds the selected actual voting options and selected write-ins from the voter's answers.
 *  - Calls the CreateVote algorithm.
 *  - Calls the GetAuthenticationChallenge algorithm.
 *  - Sends a SendVoteRequestPayload to the Voting Server.
 *  - Returns a SendVoteResponse to the Voter Portal.
 *
 *  The process is split into two steps: prepareVote and sendVote.
 *  The prepareVote step runs the CreateVote algorithm ahead of time and keeps the resulting vote in worker memory.
 *  The sendVote step consumes that vote and sends it to the Voting Server.
 *  This separation only exists to improve the perceived performance: the expensive zero-knowledge proofs are
 *  computed while the voter reviews the ballot instead of when the voter seals it.
 *
 *  The fingerprint is NOT part of the cryptographic protocol and provides no security guarantee.
 *  It is a defense-in-depth mechanism against a purely local, functional risk: the voter goes back to the
 *  selection screen, changes the answers and seals the ballot, while a vote built from the previous answers
 *  is still cached in worker memory. Since the fingerprint no longer matches, the cached vote is discarded and
 *  the vote is rebuilt from the current answers. The cryptographic correctness of the vote itself is entirely
 *  guaranteed by the CreateVote algorithm, which is unaffected by this caching.
 */
export class SendVoteProcess {
    private readonly sessionService: SessionService;
    private readonly preparedVoteCache: PreparedVoteCache;
    private readonly votingServerService: VotingServerService;
    private readonly hashService: HashService;
    private readonly base64Service: Base64Service;

    constructor() {
        this.sessionService = SessionService.getInstance();
        this.preparedVoteCache = PreparedVoteCache.getInstance();
        this.votingServerService = new VotingServerService();
        this.hashService = new HashService();
        this.base64Service = new Base64Service();
    }

    /**
     * Prepares the vote in the worker cache.
     * The vote is stored under a fingerprint of the voter's answers and context ids, so sendVote can detect
     * that the cached vote no longer matches what the voter is sealing and rebuild it instead.
     *
     * @param {PresentationGroupAnswers[]} presentationGroupsAnswers - the voter's answers.
     *
     * @returns {Promise<void>} resolves when the vote is prepared and stored in memory.
     */
    public async prepareVote(presentationGroupsAnswers: PresentationGroupAnswers[]): Promise<void> {
        const answersFingerprint = this.computeAnswersFingerprint(presentationGroupsAnswers);
        const votePromise = this.buildVote(presentationGroupsAnswers);
        this.preparedVoteCache.prepare(answersFingerprint, votePromise);

        try {
            await votePromise;
        } catch (error) {
            this.preparedVoteCache.cleanIfCurrent(answersFingerprint);
            throw error;
        }
    }

    /**
     * Cancels any prepared vote stored in the worker cache.
     */
    public cancelPreparedVote(): void {
        this.preparedVoteCache.clean();
    }

    /**
     * Sends the vote to the Voting Server based on the voter's answers.
     * The prepared vote is reused when the fingerprint matches, otherwise the vote is rebuilt from the answers
     * received here. The answers passed to this method are always the source of truth: a cached vote is only ever
     * an optimization and is never sent when it does not correspond to those answers.
     *
     * @param {PresentationGroupAnswers[]} presentationGroupsAnswers - the voter's answers.
     *
     * @returns {Promise<SendVoteResponse>} the sendVote response expected by the Voter-Portal.
     */
    public async sendVote(
        presentationGroupsAnswers: PresentationGroupAnswers[],
    ): Promise<SendVoteResponse> {
        // Computes the answers fingerprint and consumes the prepared vote from memory, or builds it if not prepared.
        const answersFingerprint = this.computeAnswersFingerprint(presentationGroupsAnswers);
        const createVoteOutput: Vote = await this.preparedVoteCache.consume(
            answersFingerprint,
            () => this.buildVote(presentationGroupsAnswers),
        );

        const voterAuthenticationData: VoterAuthenticationData =
            this.sessionService.voterAuthenticationData();
        const extendedAuthenticationFactor: ExtendedAuthenticationFactor =
            this.sessionService.extendedAuthenticationFactor();

        // Call GetAuthenticationChallenge algorithm
        const authenticationChallengeOutput: AuthenticationChallengeOutput =
            await getAuthenticationChallenge(
                {
                    electionEventId: voterAuthenticationData.electionEventId,
                },
                'sendVote',
                this.sessionService.startVotingKey(),
                extendedAuthenticationFactor,
            );

        const sendVoteRequestPayload: SendVoteRequestPayload = this.prepareSendVoteRequestPayload(
            createVoteOutput,
            authenticationChallengeOutput,
        );

        const { responsePayload, idempotentResponse } =
            await this.votingServerService.sendVote(sendVoteRequestPayload);

        validateSendVoteResponsePayload(responsePayload);

        // The vote has been accepted by the Voting Server, so the prepared vote is no longer needed.
        this.preparedVoteCache.cleanIfCurrent(answersFingerprint);

        const primitivesParams: PrimitivesParams = this.sessionService.primitivesParams();
        const primesMappingTable: PrimesMappingTable = primitivesParams.primesMappingTable;
        const electoralModelContext: ElectoralModelContext =
            this.sessionService.electoralModelContext();
        const selectedAbstentions: GroupVector<ZqElement, ZqGroup> =
            getSelectedAbstentions(presentationGroupsAnswers);

        return {
            shortChoiceReturnCodes: getShortChoiceReturnCodes(
                primesMappingTable,
                ImmutableArray.from(responsePayload.shortChoiceReturnCodes),
            ),
            abstentionChoiceReturnCodes: getAbstentionChoiceReturnCodes(
                presentationGroupsAnswers,
                electoralModelContext,
                ImmutableArray.from(responsePayload.shortChoiceReturnCodes),
                selectedAbstentions,
            ),
            idempotentResponse,
        };
    }

    /**
     * Builds the vote based on the voter's answers by calling the CreateVote algorithm.
     *
     * @param {PresentationGroupAnswers[]} presentationGroupsAnswers - the voter's answers.
     *
     * @returns {Promise<Vote>} the built vote.
     */
    private async buildVote(presentationGroupsAnswers: PresentationGroupAnswers[]): Promise<Vote> {
        const primitivesParams: PrimitivesParams = this.sessionService.primitivesParams();
        const primesMappingTable: PrimesMappingTable = primitivesParams.primesMappingTable;
        const voterAuthenticationData: VoterAuthenticationData =
            this.sessionService.voterAuthenticationData();
        const electoralModelContext: ElectoralModelContext =
            this.sessionService.electoralModelContext();

        const selectedActualVotingOptions: ImmutableArray<string> = getSelectedActualVotingOptions(
            presentationGroupsAnswers,
            primesMappingTable,
        );
        const selectedWriteIns: ImmutableArray<string> =
            getSelectedWriteIns(presentationGroupsAnswers);
        const selectedAbstentions: GroupVector<ZqElement, ZqGroup> =
            getSelectedAbstentions(presentationGroupsAnswers);

        // Call CreateVote algorithm
        return await createVote(
            {
                encryptionGroup: primitivesParams.encryptionGroup,
                electionEventId: validateUUID(voterAuthenticationData.electionEventId),
                verificationCardSetId: validateUUID(voterAuthenticationData.verificationCardSetId),
                verificationCardId: validateUUID(voterAuthenticationData.verificationCardId),
                primesMappingTable: primesMappingTable,
                electoralModelContext: electoralModelContext,
                electionPublicKey: primitivesParams.electionPublicKey,
                choiceReturnCodesEncryptionPublicKey:
                    primitivesParams.choiceReturnCodesEncryptionPublicKey,
            },
            selectedActualVotingOptions,
            selectedWriteIns,
            selectedAbstentions,
            this.sessionService.verificationCardSecretKey(),
        );
    }

    /**
     * Prepares the sendVote request payload expected by the Voting Server.
     *
     * @param {Vote} createVoteOutput - the output of the createVote algorithm.
     * @param {AuthenticationChallengeOutput} authenticationChallengeOutput - the output of the authentication challenge algorithm.
     *
     * @returns {SendVoteRequestPayload} the sendVote request payload expected by the Voting Server.
     */
    private prepareSendVoteRequestPayload(
        createVoteOutput: Vote,
        authenticationChallengeOutput: AuthenticationChallengeOutput,
    ): SendVoteRequestPayload {
        // Serialize vote elements for payload
        const serializedEncryptedVote: string = serializeElGamalCiphertext(
            createVoteOutput.encryptedVote,
        );
        const serializedExponentiatedEncryptedVote: string = serializeElGamalCiphertext(
            createVoteOutput.exponentiatedEncryptedVote,
        );
        const serializedEncryptedPartialChoiceReturnCodes: string = serializeElGamalCiphertext(
            createVoteOutput.encryptedPartialChoiceReturnCodes,
        );
        const serializedExponentiationProof: string = serializeExponentiationProof(
            createVoteOutput.exponentiationProof,
        );
        const serializedPlaintextEqualityProof: string = serializePlaintextEqualityProof(
            createVoteOutput.plaintextEqualityProof,
        );

        const primitivesParams: PrimitivesParams = this.sessionService.primitivesParams();
        const serializedEncryptionGroup: string = serializeGqGroup(
            primitivesParams.encryptionGroup,
        );
        const voterAuthenticationData: VoterAuthenticationData =
            this.sessionService.voterAuthenticationData();

        return {
            encryptionGroup: JSON.parse(serializedEncryptionGroup),
            encryptedVerifiableVote: {
                contextIds: {
                    electionEventId: voterAuthenticationData.electionEventId,
                    verificationCardSetId: voterAuthenticationData.verificationCardSetId,
                    verificationCardId: voterAuthenticationData.verificationCardId,
                },
                encryptedVote: JSON.parse(serializedEncryptedVote),
                exponentiatedEncryptedVote: JSON.parse(serializedExponentiatedEncryptedVote),
                encryptedPartialChoiceReturnCodes: JSON.parse(
                    serializedEncryptedPartialChoiceReturnCodes,
                ),
                exponentiationProof: JSON.parse(serializedExponentiationProof),
                plaintextEqualityProof: JSON.parse(serializedPlaintextEqualityProof),
            },
            encryptedAbstentionVector: createVoteOutput.encryptedAbstentionVector,
            authenticationChallenge: {
                derivedVoterIdentifier: authenticationChallengeOutput.derivedVoterIdentifier,
                derivedAuthenticationChallenge:
                    authenticationChallengeOutput.derivedAuthenticationChallenge,
                authenticationNonce: serializeImmutableBigInteger(
                    authenticationChallengeOutput.authenticationNonce,
                ),
            },
        };
    }

    /**
     * Computes the fingerprint identifying a prepared vote in the worker cache.
     * This is a plain cache key, not a cryptographic commitment: it is never sent to the Voting Server and
     * carries no security guarantee. Its only purpose is to detect that a cached vote was built from different
     * answers or a different voter context, so that a stale vote is discarded instead of being sent.
     * The voter's context ids are included so a prepared vote can never survive a change of election event,
     * verification card set or verification card.
     *
     * @param {PresentationGroupAnswers[]} presentationGroupsAnswers - the voter's answers.
     *
     * @returns {string} the stable fingerprint used by the worker cache.
     */
    private computeAnswersFingerprint(
        presentationGroupsAnswers: PresentationGroupAnswers[],
    ): string {
        const voterAuthenticationData: VoterAuthenticationData =
            this.sessionService.voterAuthenticationData();
        const fingerprintInput = {
            electionEventId: voterAuthenticationData.electionEventId,
            verificationCardSetId: voterAuthenticationData.verificationCardSetId,
            verificationCardId: voterAuthenticationData.verificationCardId,
            presentationGroupsAnswers: presentationGroupsAnswers,
        };

        const canonicalized = JSON.stringify(fingerprintInput, (_key, value) => {
            if (value !== null && typeof value === 'object' && !Array.isArray(value)) {
                return Object.keys(value)
                    .sort((a, b) => a.localeCompare(b))
                    .reduce((sorted: Record<string, unknown>, k) => {
                        if ((value as Record<string, unknown>)[k] !== undefined) {
                            sorted[k] = (value as Record<string, unknown>)[k];
                        }
                        return sorted;
                    }, {});
            }
            return value;
        });
        const hash = this.hashService.recursiveHash(canonicalized);
        return this.base64Service.base64Encode(hash.value());
    }
}
