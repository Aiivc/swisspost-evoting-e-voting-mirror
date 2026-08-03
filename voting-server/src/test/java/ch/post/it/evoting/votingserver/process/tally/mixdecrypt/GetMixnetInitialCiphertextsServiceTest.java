/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.tally.mixdecrypt;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.domain.tally.BallotBoxStatus;
import ch.post.it.evoting.domain.tally.GetMixnetInitialCiphertextsRequestPayload;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ControlComponentVotesHashPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.ControlComponentVotesHashPayloadGenerator;
import ch.post.it.evoting.votingserver.messaging.MessageHandler;
import ch.post.it.evoting.votingserver.messaging.Serializer;
import ch.post.it.evoting.votingserver.process.BallotBoxStateService;

@DisplayName("GetMixnetInitialCiphertextsService")
class GetMixnetInitialCiphertextsServiceTest {

	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();
	private static final Random random = RandomFactory.createRandom();
	private static final Base64Alphabet base64Alphabet = Base64Alphabet.getInstance();
	private static final ControlComponentVotesHashPayloadGenerator controlComponentVotesHashPayloadGenerator =
			new ControlComponentVotesHashPayloadGenerator();

	private static MessageHandler messageHandler;
	private static MixDecryptOnlinePayloadService mixDecryptOnlinePayloadService;
	private static MixDecryptService mixDecryptService;
	private static BallotBoxStateService ballotBoxStateService;
	private static GetMixnetInitialCiphertextsService getMixnetInitialCiphertextsService;

	private String electionEventId;
	private String ballotBoxId;
	private String correlationId;

	@BeforeAll
	static void setUpAll() {
		final Serializer serializer = mock(Serializer.class);
		messageHandler = mock(MessageHandler.class);
		mixDecryptOnlinePayloadService = mock(MixDecryptOnlinePayloadService.class);
		mixDecryptService = mock(MixDecryptService.class);
		ballotBoxStateService = mock(BallotBoxStateService.class);
		getMixnetInitialCiphertextsService = new GetMixnetInitialCiphertextsService(serializer, messageHandler, mixDecryptOnlinePayloadService,
				mixDecryptService, ballotBoxStateService);
	}

	@Nested
	@DisplayName("onRequest with")
	class OnRequestTest {

		@BeforeEach
		void setUp() {
			reset(messageHandler, mixDecryptOnlinePayloadService, mixDecryptService, ballotBoxStateService);
			electionEventId = uuidGenerator.generate();
			ballotBoxId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("valid ids move the ballot box to the mixing status and send the request")
		void prepareThenSend() {
			getMixnetInitialCiphertextsService.onRequest(electionEventId, ballotBoxId);

			verify(ballotBoxStateService).updateStatus(ballotBoxId, BallotBoxStatus.MIXING);
			verify(messageHandler).sendMessage(new GetMixnetInitialCiphertextsRequestPayload(electionEventId, ballotBoxId));
		}
	}

	@Nested
	@DisplayName("onResponse with")
	class OnResponseTest {

		@BeforeEach
		void setUp() {
			reset(messageHandler, mixDecryptOnlinePayloadService, mixDecryptService, ballotBoxStateService);
			electionEventId = uuidGenerator.generate();
			ballotBoxId = uuidGenerator.generate();
			correlationId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("an inconsistent view records a mixing error and does not start the mixing nor throw")
		void inconsistentViewRecordsErrorAndDoesNotThrow() {
			// One control component (node 1) disagrees with the others on the list of confirmed votes.
			final String consistentHash = random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, base64Alphabet);
			final String divergentHash = random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, base64Alphabet);
			final ImmutableList<ControlComponentVotesHashPayload> controlComponentVotesHashPayloads = ImmutableList.of(
					controlComponentVotesHashPayloadGenerator.generate(1, electionEventId, ballotBoxId, divergentHash),
					controlComponentVotesHashPayloadGenerator.generate(2, electionEventId, ballotBoxId, consistentHash),
					controlComponentVotesHashPayloadGenerator.generate(3, electionEventId, ballotBoxId, consistentHash),
					controlComponentVotesHashPayloadGenerator.generate(4, electionEventId, ballotBoxId, consistentHash));

			assertDoesNotThrow(() -> getMixnetInitialCiphertextsService.onResponse(correlationId, controlComponentVotesHashPayloads));

			verify(ballotBoxStateService).updateStatus(ballotBoxId, BallotBoxStatus.MIXING_ERROR);
			verify(mixDecryptOnlinePayloadService, never()).saveControlComponentVotesHashPayloads(any());
			verify(mixDecryptService, never()).onRequest(anyString(), anyString(), any());
		}

		@Test
		@DisplayName("a consistent view starts the mixing and records no error")
		void consistentViewStartsMixing() {
			final ImmutableList<ControlComponentVotesHashPayload> controlComponentVotesHashPayloads =
					controlComponentVotesHashPayloadGenerator.generate(electionEventId, ballotBoxId);
			when(mixDecryptOnlinePayloadService.getControlComponentVotesHashPayloads(electionEventId, ballotBoxId)).thenReturn(
					ImmutableList.of());

			getMixnetInitialCiphertextsService.onResponse(correlationId, controlComponentVotesHashPayloads);

			verify(ballotBoxStateService, never()).updateStatus(anyString(), eq(BallotBoxStatus.MIXING_ERROR));
			verify(mixDecryptOnlinePayloadService).saveControlComponentVotesHashPayloads(any());
			verify(mixDecryptService).onRequest(electionEventId, ballotBoxId, controlComponentVotesHashPayloads);
		}
	}
}
