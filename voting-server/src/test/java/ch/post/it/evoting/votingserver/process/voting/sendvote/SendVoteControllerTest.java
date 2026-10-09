/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.voting.sendvote;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;

import java.math.BigInteger;
import java.util.concurrent.CompletableFuture;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.http.server.reactive.MockServerHttpResponse;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ZqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.PlaintextEqualityProof;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.common.EncryptedVerifiableVote;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.votingserver.idempotence.IdempotenceContext;
import ch.post.it.evoting.votingserver.idempotence.IdempotenceService;
import ch.post.it.evoting.votingserver.idempotence.IdempotentResult;
import ch.post.it.evoting.votingserver.process.IdentifierValidationService;
import ch.post.it.evoting.votingserver.process.voting.AuthenticationChallenge;
import ch.post.it.evoting.votingserver.protocol.voting.authenticatevoter.VerifyAuthenticationChallengeService;

@ExtendWith(MockitoExtension.class)
@DisplayName("SendVoteController")
class SendVoteControllerTest extends TestGroupSetup {

	private static final Random random = RandomFactory.createRandom();
	private static final Alphabet base64Alphabet = Base64Alphabet.getInstance();
	private static final String TWO_POW_256 = "115792089237316195423570985008687907853269984665640564039457584007913129639936";
	// Must be a multiple of 4 to be a valid base64 string when generating a random string.
	private static final int ENCRYPTED_ABSTENTION_VECTOR_LENGTH = 52;

	private static SendVotePayload sendVotePayload;
	private static SendVoteController sendVoteController;

	private static String electionEventId;
	private static String verificationCardSetId;
	private static String credentialId;
	private static String verificationCardId;

	@Mock
	private SendVoteService mockSendVoteService;

	@Mock
	private IdentifierValidationService mockIdentifierValidationService;

	@Mock
	private IdempotenceService<IdempotenceContext> mockIdempotenceService;

	@Mock
	private VerifyAuthenticationChallengeService mockVerifyAuthenticationChallengeService;

	@BeforeAll
	static void setUpAll() {
		final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();
		electionEventId = uuidGenerator.generate();
		verificationCardSetId = uuidGenerator.generate();
		credentialId = uuidGenerator.generate();
		verificationCardId = uuidGenerator.generate();

		// Create payload.
		sendVotePayload = createSendVotePayload(verificationCardSetId, verificationCardId);
	}

	@BeforeEach
	void setUp() {
		sendVoteController = new SendVoteController(mockSendVoteService, mockIdentifierValidationService, mockIdempotenceService,
				mockVerifyAuthenticationChallengeService);
	}

	@Test
	@DisplayName("retrieveShortChoiceReturnCodes with valid parameters and happy path")
	void retrieveShortChoiceReturnCodesHappyPath() {
		final SendVoteResponsePayload shortChoiceReturnCodes = new SendVoteResponsePayload(ImmutableList.of("1234"));

		final String expectedExecutionKey = "%s-%s-%s-%s".formatted(electionEventId, verificationCardSetId, verificationCardId, credentialId);

		/* Expectations */
		final CompletableFuture<ImmutableList<String>> future = CompletableFuture.completedFuture(shortChoiceReturnCodes.shortChoiceReturnCodes());
		doReturn(new IdempotentResult<>(future, false))
				.when(mockIdempotenceService)
				.execute(eq(IdempotenceContext.SEND_VOTE), eq(expectedExecutionKey), eq(sendVotePayload), any(), any());

		/* Execution */
		final MockServerHttpResponse httpResponse = new MockServerHttpResponse();
		final SendVoteResponsePayload response = sendVoteController.retrieveShortChoiceReturnCodes(electionEventId, verificationCardSetId,
				credentialId, verificationCardId, sendVotePayload, httpResponse).block();

		/* Verification */
		verify(mockIdempotenceService).execute(eq(IdempotenceContext.SEND_VOTE), eq(expectedExecutionKey), eq(sendVotePayload), any(), any());

		assertNotNull(response);
		assertEquals(shortChoiceReturnCodes, response);
		assertEquals("false", httpResponse.getHeaders().getFirst("X-Idempotent-Response"));
	}

	@Test
	@DisplayName("retrieveShortChoiceReturnCodes with bypassed idempotent execution sets header to true")
	void retrieveShortChoiceReturnCodesBypassed() {
		final SendVoteResponsePayload shortChoiceReturnCodes = new SendVoteResponsePayload(ImmutableList.of("1234"));

		final String expectedExecutionKey = "%s-%s-%s-%s".formatted(electionEventId, verificationCardSetId, verificationCardId, credentialId);

		/* Expectations */
		final CompletableFuture<ImmutableList<String>> future = CompletableFuture.completedFuture(shortChoiceReturnCodes.shortChoiceReturnCodes());
		doReturn(new IdempotentResult<>(future, true))
				.when(mockIdempotenceService)
				.execute(eq(IdempotenceContext.SEND_VOTE), eq(expectedExecutionKey), eq(sendVotePayload), any(), any());

		/* Execution */
		final MockServerHttpResponse httpResponse = new MockServerHttpResponse();
		final SendVoteResponsePayload response = sendVoteController.retrieveShortChoiceReturnCodes(electionEventId, verificationCardSetId,
				credentialId, verificationCardId, sendVotePayload, httpResponse).block();

		/* Verification */
		assertNotNull(response);
		assertEquals(shortChoiceReturnCodes, response);
		assertEquals("true", httpResponse.getHeaders().getFirst("X-Idempotent-Response"));
	}

	@Test
	@DisplayName("null parameters throw NullPointerException")
	void nullParams() {
		final MockServerHttpResponse httpResponse = new MockServerHttpResponse();
		assertAll(
				() -> assertThrowsExactly(NullPointerException.class,
						() -> sendVoteController.retrieveShortChoiceReturnCodes(null,
								verificationCardSetId, credentialId, verificationCardId, sendVotePayload, httpResponse)),
				() -> assertThrowsExactly(NullPointerException.class,
						() -> sendVoteController.retrieveShortChoiceReturnCodes(electionEventId,
								null, credentialId, verificationCardId, sendVotePayload, httpResponse)),
				() -> assertThrowsExactly(NullPointerException.class,
						() -> sendVoteController.retrieveShortChoiceReturnCodes(electionEventId,
								verificationCardSetId, null, verificationCardId, sendVotePayload, httpResponse)),
				() -> assertThrowsExactly(NullPointerException.class,
						() -> sendVoteController.retrieveShortChoiceReturnCodes(electionEventId,
								verificationCardSetId, credentialId, null, sendVotePayload, httpResponse)),
				() -> assertThrowsExactly(NullPointerException.class,
						() -> sendVoteController.retrieveShortChoiceReturnCodes(electionEventId,
								verificationCardSetId, credentialId, verificationCardId, null, httpResponse))
		);
	}

	@Test
	@DisplayName("invalid parameters throw FailedValidationException")
	void invalidParams() {
		final MockServerHttpResponse httpResponse = new MockServerHttpResponse();
		assertAll(
				() -> assertThrowsExactly(FailedValidationException.class,
						() -> sendVoteController.retrieveShortChoiceReturnCodes("electionEventId",
								verificationCardSetId, credentialId, verificationCardId, sendVotePayload, httpResponse)),
				() -> assertThrowsExactly(FailedValidationException.class,
						() -> sendVoteController.retrieveShortChoiceReturnCodes(electionEventId,
								"verificationCardSetId", credentialId, verificationCardId, sendVotePayload, httpResponse)),
				() -> assertThrowsExactly(FailedValidationException.class,
						() -> sendVoteController.retrieveShortChoiceReturnCodes(electionEventId,
								verificationCardSetId, credentialId, "votingCardId", sendVotePayload, httpResponse))
		);
	}

	private static SendVotePayload createSendVotePayload(final String verificationCardSetId, final String verificationCardId) {
		final String derivedAuthenticationChallenge = random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, base64Alphabet);
		final BigInteger authenticationNonce = random.genRandomInteger(new BigInteger(TWO_POW_256));

		final ContextIds contextIds = new ContextIds(electionEventId, verificationCardSetId, verificationCardId);
		final EncryptedVerifiableVote encryptedVerifiableVote = genEncryptedVerifiableVote(contextIds);
		final String abstentionVectorValue = random.genRandomString(ENCRYPTED_ABSTENTION_VECTOR_LENGTH, base64Alphabet);
		final EncryptedAbstentionVector encryptedAbstentionVector = new EncryptedAbstentionVector(abstentionVectorValue);
		final AuthenticationChallenge authenticationChallenge = new AuthenticationChallenge(credentialId, derivedAuthenticationChallenge,
				authenticationNonce);

		return new SendVotePayload(gqGroup, encryptedVerifiableVote, encryptedAbstentionVector, authenticationChallenge);
	}

	private static EncryptedVerifiableVote genEncryptedVerifiableVote(final ContextIds contextIds) {
		final int numberOfWriteInsPlusOne = 1;
		final ElGamalMultiRecipientCiphertext encryptedVote = elGamalGenerator.genRandomCiphertext(numberOfWriteInsPlusOne);
		final GqGroup encryptionGroup = encryptedVote.getGroup();
		final ZqGroup zqGroup = ZqGroup.sameOrderAs(encryptionGroup);
		final BigInteger exponentValue = RandomFactory.createRandom().genRandomInteger(encryptionGroup.getQ());
		final ZqElement exponent = ZqElement.create(exponentValue, zqGroup);
		final ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote = encryptedVote.getCiphertextExponentiation(exponent);
		final ZqGroupGenerator zqGroupGenerator = new ZqGroupGenerator(zqGroup);
		final ExponentiationProof exponentiationProof = new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementMember());
		final PlaintextEqualityProof plaintextEqualityProof = new PlaintextEqualityProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementVector(2));
		final ElGamalMultiRecipientCiphertext encryptedPartialChoiceReturnCodes = elGamalGenerator.genRandomCiphertext(numberOfWriteInsPlusOne);

		return new EncryptedVerifiableVote(contextIds, encryptedVote, encryptedPartialChoiceReturnCodes, exponentiatedEncryptedVote,
				exponentiationProof, plaintextEqualityProof);
	}

}
