/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.orchestrator.configuration.setupvoting;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.commandmessaging.Context;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.votingserver.orchestrator.voting.CommandFacade;

@DisplayName("QueuedComputeChunkIdsService calling")
class QueuedComputeChunkIdsServiceTest {

	private static final Random RANDOM = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();

	private static CommandFacade commandFacade;
	private static QueuedComputeChunkIdsService queuedComputeChunkIdsService;

	private String electionEventId;
	private String verificationCardSetId;

	@BeforeAll
	static void setupAll() {
		commandFacade = mock(CommandFacade.class);
		queuedComputeChunkIdsService = new QueuedComputeChunkIdsService(commandFacade);
	}

	@BeforeEach
	void setup() {
		electionEventId = RANDOM.genRandomString(ID_LENGTH, base16Alphabet);
		verificationCardSetId = RANDOM.genRandomString(ID_LENGTH, base16Alphabet);
	}

	@DisplayName("getQueuedComputeChunksIds with null arguments throws a NullPointerException")
	@Test
	void getQueuedComputeChunksIdsWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class, () -> queuedComputeChunkIdsService.getQueuedComputeChunksIds(null, verificationCardSetId));
		assertThrows(NullPointerException.class, () -> queuedComputeChunkIdsService.getQueuedComputeChunksIds(electionEventId, null));
	}

	@DisplayName("getQueuedComputeChunksIds with non UUIDs throws a FailedValidationException")
	@Test
	void getQueuedComputeChunksIdsWithNonUuidsThrows() {
		assertThrows(FailedValidationException.class, () -> queuedComputeChunkIdsService.getQueuedComputeChunksIds("nonUUID", verificationCardSetId));
		assertThrows(FailedValidationException.class, () -> queuedComputeChunkIdsService.getQueuedComputeChunksIds(electionEventId, "nonUUID"));
	}

	@DisplayName("getQueuedComputeChunksIds with valid input returns list of chunk ids")
	@Test
	void getQueuedComputeChunksIdsWithValidArgumentsReturns() {
		final String contextIdPrefix = String.join("-", electionEventId, verificationCardSetId);
		final List<String> chunks = IntStream.range(0, 20).mapToObj(i -> String.join("-", contextIdPrefix, String.valueOf(i))).toList();
		doReturn(chunks).when(commandFacade)
				.getAllDistinctContextIdsByContextAndContextIdLike(Context.CONFIGURATION_RETURN_CODES_GEN_ENC_LONG_CODE_SHARES, contextIdPrefix);
		final List<Integer> chunkIds = IntStream.range(0, 20).boxed().toList();
		assertEquals(chunkIds, queuedComputeChunkIdsService.getQueuedComputeChunksIds(electionEventId, verificationCardSetId));
	}
}
