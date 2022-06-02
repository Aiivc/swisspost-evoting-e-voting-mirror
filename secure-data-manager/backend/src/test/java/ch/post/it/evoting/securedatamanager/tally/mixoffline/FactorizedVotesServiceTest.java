/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.mixoffline;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import ch.post.it.evoting.cryptoprimitives.math.RandomService;
import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.domain.tally.FactorizedVotesPayload;
import ch.post.it.evoting.securedatamanager.services.infrastructure.PathResolver;

@ExtendWith(MockitoExtension.class)
class FactorizedVotesServiceTest {

	private static FactorizedVotesService factorizedVotesService;

	private static final List<List<BigInteger>> votes = Arrays.asList(
			Arrays.asList(
					BigInteger.ONE,
					BigInteger.valueOf(7)
			),
			Arrays.asList(
					BigInteger.TEN,
					BigInteger.valueOf(11)
			)
	);

	private static final String electionEventId = new RandomService().genRandomBase16String(32).toLowerCase();
	private static final String ballotId = new RandomService().genRandomBase16String(32).toLowerCase();
	private static final String ballotBoxId = new RandomService().genRandomBase16String(32).toLowerCase();

	@BeforeAll
	static void setUp(
			@TempDir
			final Path tempDir) {
		PathResolver pathResolverMock = Mockito.mock(PathResolver.class);
		when(pathResolverMock.resolveBallotBoxPath(anyString(), anyString(), anyString())).thenReturn(tempDir);

		FactorizedVotesFileRepository factorizedVotesFileRepository = new FactorizedVotesFileRepository(pathResolverMock,
				DomainObjectMapper.getNewInstance());
		factorizedVotesService = new FactorizedVotesService(factorizedVotesFileRepository);
	}

	@Test
	@DisplayName("load with null parameters throws a NullPointerException")
	void verifyLoadFactorizedVotesWithNullParametersThrows() {
		assertThrows(NullPointerException.class, () -> factorizedVotesService.load(null, ballotId, ballotBoxId));
		assertThrows(NullPointerException.class, () -> factorizedVotesService.load(electionEventId, null, ballotBoxId));
		assertThrows(NullPointerException.class, () -> factorizedVotesService.load(electionEventId, ballotId, null));
	}

	@Test
	@DisplayName("save with null parameters throws a NullPointerException")
	void verifySaveFactorizedVotesWithNullParametersThrows() {
		assertThrows(NullPointerException.class, () -> factorizedVotesService.save(null));
	}

	@Test
	@DisplayName("persist factorized votes payload")
	void testSaveAndLoad() {
		FactorizedVotesPayload payload = new FactorizedVotesPayload(electionEventId, ballotId, ballotBoxId, votes);
		payload.setSignature(new CryptoPrimitivesPayloadSignature("".getBytes(StandardCharsets.UTF_8), null));

		IllegalStateException ise1 = assertThrows(IllegalStateException.class,
				() -> factorizedVotesService.load(electionEventId, ballotId, ballotBoxId));
		assertTrue(ise1.getMessage().startsWith("Requested factorized votes payload is not present."));

		//persist
		assertDoesNotThrow(() -> factorizedVotesService.save(payload));

		//load
		assertDoesNotThrow(() -> factorizedVotesService.load(payload.getElectionEventId(), payload.getBallotId(), payload.getBallotBoxId()));

		//try to persist again
		IllegalStateException ise2 = assertThrows(IllegalStateException.class, () -> factorizedVotesService.save(payload));
		assertTrue(ise2.getMessage().startsWith("Requested factorized votes payload already exists."));
	}
}