/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.mixoffline;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.domain.tally.TallyComponentVotesPayload;
import ch.post.it.evoting.securedatamanager.services.infrastructure.PathResolver;

@ExtendWith(MockitoExtension.class)
class TallyComponentVoteFileRepositoryTest {

	@Mock
	private PathResolver pathResolverMock;

	@Spy
	private ObjectMapper objectMapper;

	@InjectMocks
	private TallyComponentVotesFileRepository tallyComponentVotesFileRepository;

	private final String ballotId = "b7e28ca876364dfa9a9315d795f59172";
	private final String ballotBoxId = "089378cdc15c480b85560b7f9adcea64";
	private final String electionEventId = "3a2434c5a1004d71ac53b55d3ccdbfb8";
	private final List<List<BigInteger>> votes = new ArrayList<>(Arrays.asList(
			new ArrayList<>(Arrays.asList(BigInteger.valueOf(35),
					BigInteger.valueOf(1),
					BigInteger.valueOf(21),
					BigInteger.valueOf(7))),
			new ArrayList<>(Arrays.asList(
					BigInteger.valueOf(48),
					BigInteger.valueOf(28),
					BigInteger.valueOf(25),
					BigInteger.valueOf(53)
			))));

	private final CryptoPrimitivesPayloadSignature signature = new CryptoPrimitivesPayloadSignature("".getBytes(
			StandardCharsets.UTF_8), null);

	private final TallyComponentVotesPayload tallyComponentVotesPayload = new TallyComponentVotesPayload(electionEventId, ballotId, ballotBoxId, votes,
			signature);

	@BeforeEach
	void setup() {
		objectMapper = DomainObjectMapper.getNewInstance();
	}

	@Test
	void persistTallyComponentVotesTest(
			@TempDir
			final Path tempDir) {
		when(pathResolverMock.resolveBallotBoxPath(anyString(), anyString(), anyString())).thenReturn(tempDir);

		assertEquals(Optional.empty(), tallyComponentVotesFileRepository.load(electionEventId, ballotId, ballotBoxId));

		assertDoesNotThrow(() -> tallyComponentVotesFileRepository.save(tallyComponentVotesPayload));

		final Optional<TallyComponentVotesPayload> optionalPayload = tallyComponentVotesFileRepository.load(electionEventId, ballotId, ballotBoxId);
		final TallyComponentVotesPayload payload = optionalPayload.get();
		assertNotNull(payload);
		assertAll(
				() -> assertEquals(electionEventId, payload.getElectionEventId()),
				() -> assertEquals(ballotId, payload.getBallotId()),
				() -> assertEquals(ballotBoxId, payload.getBallotBoxId()),
				() -> assertEquals(votes.size(), payload.getVotes().size()),
				() -> assertEquals(signature, payload.getSignature())
		);
	}

	@Test
	void persistTallyComponentVotesNullTest() {
		assertThrows(NullPointerException.class, () -> tallyComponentVotesFileRepository.save(null));
	}

	@Test
	void loadTallyComponentVotesNullTest() {
		assertAll(
				() -> assertThrows(NullPointerException.class, () -> tallyComponentVotesFileRepository.load(null, ballotId, ballotBoxId)),
				() -> assertThrows(NullPointerException.class, () -> tallyComponentVotesFileRepository.load(electionEventId, null, ballotBoxId)),
				() -> assertThrows(NullPointerException.class, () -> tallyComponentVotesFileRepository.load(electionEventId, ballotId, null))
		);
	}

	@Test
	void loadTallyComponentVotesInvalidUUIDTest() {
		assertAll(
				() -> assertThrows(FailedValidationException.class, () -> tallyComponentVotesFileRepository.load("123", ballotId, ballotBoxId)),
				() -> assertThrows(FailedValidationException.class, () -> tallyComponentVotesFileRepository.load(electionEventId, "123", ballotBoxId)),
				() -> assertThrows(FailedValidationException.class, () -> tallyComponentVotesFileRepository.load(electionEventId, ballotId, "123"))
		);

	}
}
