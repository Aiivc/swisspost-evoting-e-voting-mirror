/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.controlcomponents.voting.confirmvote;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.SignatureException;
import java.util.UUID;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.controlcomponents.ElectionEventService;
import ch.post.it.evoting.controlcomponents.ExactlyOnceCommand;
import ch.post.it.evoting.controlcomponents.ExactlyOnceCommandExecutor;
import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomService;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.GqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ZqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.domain.ContextIds;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.voting.confirmvote.ConfirmationKey;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponentlVCCSharePayload;
import ch.post.it.evoting.domain.voting.confirmvote.LongVoteCastReturnCodesShare;
import ch.post.it.evoting.domain.voting.confirmvote.VotingServerConfirmPayload;

import uk.org.webcompere.systemstubs.environment.EnvironmentVariables;
import uk.org.webcompere.systemstubs.jupiter.SystemStub;
import uk.org.webcompere.systemstubs.jupiter.SystemStubsExtension;

@ExtendWith(SystemStubsExtension.class)
@DisplayName("LVCCShareProcessor")
class LVCCShareProcessorTest {
	private static final Logger LOGGER = LoggerFactory.getLogger(LVCCShareProcessorTest.class);

	private static final Random RANDOM = new RandomService();
	private static final String ELECTION_EVENT_ID = RANDOM.genRandomBase16String(32).toLowerCase();
	private static final String VERIFICATION_CARD_SET_ID = RANDOM.genRandomBase16String(32).toLowerCase();
	private static final String VERIFICATION_CARD_ID = RANDOM.genRandomBase16String(32).toLowerCase();
	private static final String REQUEST_ID = RANDOM.genRandomBase16String(32).toLowerCase();
	private static final byte[] SIGNATURE_CONTENT = "04FGFBLUAbNuZg==".getBytes(StandardCharsets.UTF_8);
	private static final UUID CORRELATION_ID = UUID.randomUUID();

	@SystemStub
	private static EnvironmentVariables environmentVariables;

	@Spy
	private ObjectMapper objectMapper = DomainObjectMapper.getNewInstance();
	@Mock
	private RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
	@Mock
	private LongVoteCastReturnCodesShareService lvccShareService = mock(LongVoteCastReturnCodesShareService.class);
	@Mock
	private ExactlyOnceCommandExecutor exactlyOnceCommandExecutor = mock(ExactlyOnceCommandExecutor.class);
	@Mock
	private ElectionEventService electionEventService = mock(ElectionEventService.class);
	@Mock
	private SignatureKeystoreService<Alias> signatureKeystoreService = mock(SignatureKeystoreService.class);

	@InjectMocks
	private LVCCShareProcessor cut = new LVCCShareProcessor(objectMapper, rabbitTemplate, lvccShareService, electionEventService,
			exactlyOnceCommandExecutor, signatureKeystoreService);

	private Message message;
	private VotingServerConfirmPayload votingServerConfirmPayload;

	@BeforeAll
	static void setUpAll() {
		environmentVariables.set("SECURITY_LEVEL", "TESTING_ONLY");
	}

	@BeforeEach
	void setup() throws IOException, SignatureException {
		final GqGroup gq = new GqGroup(BigInteger.valueOf(23), BigInteger.valueOf(11), BigInteger.valueOf(2));
		final ContextIds contextIds = new ContextIds(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID, VERIFICATION_CARD_ID);
		final ConfirmationKey key = new ConfirmationKey(contextIds, GqElement.GqElementFactory.fromValue(BigInteger.valueOf(3), gq));
		final CryptoPrimitivesPayloadSignature payloadSignature = new CryptoPrimitivesPayloadSignature(SIGNATURE_CONTENT, null);

		votingServerConfirmPayload = new VotingServerConfirmPayload(gq, key, REQUEST_ID, payloadSignature);

		final byte[] requestBody = objectMapper.writeValueAsBytes(votingServerConfirmPayload);

		LOGGER.info("votingServerConfirmPayload: encryptionGroup: {}, votingServerConfirm: {}",
				votingServerConfirmPayload.getEncryptionGroup(),
				votingServerConfirmPayload.getConfirmationKey().element());

		message = new Message(requestBody);
		message.getMessageProperties().setCorrelationId(CORRELATION_ID.toString());

		final String electionEventId = votingServerConfirmPayload.getConfirmationKey().contextIds().electionEventId();
		final String verificationCardSetId = votingServerConfirmPayload.getConfirmationKey().contextIds().verificationCardSetId();
		final String verificationCardId = votingServerConfirmPayload.getConfirmationKey().contextIds().verificationCardId();
		final String requestId = "1";
		final int nodeId = 1;

		final GqGroup gqGroup = votingServerConfirmPayload.getEncryptionGroup();
		final GqElement longVoteCastCode = new GqGroupGenerator(gqGroup).genMember();
		final GqElement publicKey = new GqGroupGenerator(gqGroup).genMember();
		final ZqElement e = new ZqGroupGenerator(ZqGroup.sameOrderAs(gqGroup)).genRandomZqElementMember();
		final ZqElement q = new ZqGroupGenerator(ZqGroup.sameOrderAs(gqGroup)).genRandomZqElementMember();
		final ExponentiationProof exponentiationProof = new ExponentiationProof(e, q);

		LOGGER.info("gqGroup: {}, longVoteCastCode: {}, publicKey: {}, exponentiationProof: [g:{}, e:{}, q:{}]",
				gqGroup, longVoteCastCode, publicKey, exponentiationProof.getGroup(), e, q);

		final LongVoteCastReturnCodesShare longVoteCastReturnCodesShare = new LongVoteCastReturnCodesShare(electionEventId,
				verificationCardSetId, verificationCardId, nodeId, longVoteCastCode, publicKey, exponentiationProof);

		final ControlComponentlVCCSharePayload payload = new ControlComponentlVCCSharePayload(gqGroup, longVoteCastReturnCodesShare, requestId);
		payload.setSignature(new CryptoPrimitivesPayloadSignature(SIGNATURE_CONTENT, null));

		final byte[] responseBody = objectMapper.writeValueAsBytes(payload);

		when(signatureKeystoreService.verifySignature(any(), any(), any(), any())).thenReturn(true);
		when(electionEventService.getEncryptionGroup(any())).thenReturn(votingServerConfirmPayload.getEncryptionGroup());
		when(lvccShareService.computeLVCCShare(any())).thenReturn(longVoteCastReturnCodesShare);
		when(signatureKeystoreService.generateSignature(any(), any())).thenReturn(responseBody);
		when(exactlyOnceCommandExecutor.process(any())).thenAnswer(invocation -> {
			final Object[] args = invocation.getArguments();
			final ExactlyOnceCommand cmd = (ExactlyOnceCommand) args[0];

			return cmd.getTask().call();
		});
	}

	@Test
	void happyPath() throws IOException {
		final Message[] responseMessages = new Message[1];

		doAnswer(invocation -> {
			final Object[] args = invocation.getArguments();

			responseMessages[0] = (Message) args[2];

			return null;
		}).when(rabbitTemplate).send(any(), any(), (Message) any());

		cut.onMessage(message);

		assertNotNull(responseMessages);

		final Message responseMessage = responseMessages[0];
		assertEquals(responseMessage.getMessageProperties().getCorrelationId(), CORRELATION_ID.toString());
		assertNotNull(responseMessage.getBody());
		assertTrue(responseMessage.getBody().length > 0);

		final String body = new String(responseMessage.getBody(), StandardCharsets.UTF_8);

		final ControlComponentlVCCSharePayload responsePayload = objectMapper.readValue(body, ControlComponentlVCCSharePayload.class);

		assertNotNull(responsePayload);
		assertNotNull(responsePayload.getSignature());
	}

	@Test
	void votingServerConfirmPayloadInvalidSignature() throws SignatureException {

		when(signatureKeystoreService.verifySignature(any(), any(), any(), any())).thenReturn(false);

		final InvalidPayloadSignatureException exception = assertThrows(InvalidPayloadSignatureException.class, () -> cut.onMessage(message));

		final String errorMessage = String.format("Signature of payload %s is invalid. [contextIds: %s]",
				VotingServerConfirmPayload.class.getSimpleName(), votingServerConfirmPayload.getConfirmationKey().contextIds());
		assertEquals(errorMessage, exception.getMessage());
	}

	@Test
	void votingServerConfirmPayloadInvalidSignatureContent() throws SignatureException {

		when(signatureKeystoreService.verifySignature(any(), any(), any(), any())).thenThrow(SignatureException.class);

		final IllegalStateException exception = assertThrows(IllegalStateException.class, () -> cut.onMessage(message));

		final String errorMessage = String.format("Couldn't verify the %s signature.", VotingServerConfirmPayload.class.getSimpleName());
		assertEquals(errorMessage, exception.getMessage());
	}

	@Test
	void votingServerConfirmPayloadInvalidSignatureCreation() throws SignatureException {

		when(signatureKeystoreService.generateSignature(any(), any())).thenThrow(SignatureException.class);

		final IllegalStateException exception = assertThrows(IllegalStateException.class, () -> cut.onMessage(message));

		final String errorMessage = String.format("Could not sign payload. [contextIds: %s]",
				votingServerConfirmPayload.getConfirmationKey().contextIds());
		assertEquals(errorMessage, exception.getMessage());
	}
}
