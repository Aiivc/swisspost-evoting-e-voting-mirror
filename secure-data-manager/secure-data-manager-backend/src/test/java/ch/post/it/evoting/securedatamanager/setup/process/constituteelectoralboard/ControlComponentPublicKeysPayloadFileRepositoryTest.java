/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.constituteelectoralboard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;
import ch.post.it.evoting.evotinglibraries.domain.configuration.ControlComponentPublicKeysPayload;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;
import ch.post.it.evoting.securedatamanager.setup.process.SetupPathResolver;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@DisplayName("ControlComponentPublicKeysPayloadFileRepository")
class ControlComponentPublicKeysPayloadFileRepositoryTest {
	private static final String ELECTION_EVENT_ID = "314BD34DCF6E4DE4B771A92FA3849D3D";
	private static final String WRONG_ELECTION_EVENT_ID = "414BD34DCF6E4DE4B771A92FA3849D3D";
	private static final String CORRUPTED_ELECTION_EVENT_ID = "514BD34DCF6E4DE4B771A92FA3849D3D";
	private static ControlComponentPublicKeysPayloadFileRepository controlComponentPublicKeysPayloadFileRepository;

	@BeforeAll
	static void setUpAll() throws URISyntaxException, IOException {
		final JsonMapper mapper = DomainJsonMapper.getNewInstance();

		final Path path = Paths.get(
				Objects.requireNonNull(ControlComponentPublicKeysPayloadFileRepositoryTest.class.getResource("/controlComponentPublicKeysTest/"))
						.toURI());
		final Path emptyPath = Path.of("");
		final SetupPathResolver pathResolver = new SetupPathResolver(path, emptyPath, emptyPath, emptyPath, emptyPath);
		controlComponentPublicKeysPayloadFileRepository = new ControlComponentPublicKeysPayloadFileRepository(mapper, pathResolver);
	}

	@Nested
	@DisplayName("calling findAllOrderByNodeId")
	class FindAllTest {

		@Test
		@DisplayName("returns all payloads")
		void allPayloads() {
			final ImmutableList<ControlComponentPublicKeysPayload> publicKeys = controlComponentPublicKeysPayloadFileRepository.findAllOrderByNodeId(
					ELECTION_EVENT_ID);

			assertEquals(publicKeys.size(), ControlComponentNode.numberOfIds());
		}

		@Test
		@DisplayName("for non existing election event returns empty list")
		void nonExistingElectionEvent() {
			final ImmutableList<ControlComponentPublicKeysPayload> payloads = controlComponentPublicKeysPayloadFileRepository.findAllOrderByNodeId(
					WRONG_ELECTION_EVENT_ID);

			assertEquals(ImmutableList.emptyList(), payloads);
		}

		@Test
		@DisplayName("with one corrupted payload throws UncheckedIOException")
		void corruptedPayload() {
			assertThrows(JacksonException.class,
					() -> controlComponentPublicKeysPayloadFileRepository.findAllOrderByNodeId(CORRUPTED_ELECTION_EVENT_ID));
		}

	}

}
