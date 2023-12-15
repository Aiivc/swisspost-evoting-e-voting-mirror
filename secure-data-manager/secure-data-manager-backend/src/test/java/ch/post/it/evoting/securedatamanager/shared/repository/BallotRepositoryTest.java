/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.repository;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static java.util.Arrays.asList;
import static java.util.Collections.singletonList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.net.URL;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.orientechnologies.common.exception.OException;
import com.orientechnologies.orient.core.db.document.ODatabaseDocument;
import com.orientechnologies.orient.core.iterator.ORecordIteratorClass;
import com.orientechnologies.orient.core.record.impl.ODocument;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.securedatamanager.shared.JsonConstants;
import ch.post.it.evoting.securedatamanager.shared.domain.DatabaseException;
import ch.post.it.evoting.securedatamanager.shared.service.DatabaseFixture;
import ch.post.it.evoting.securedatamanager.shared.service.DatabaseManager;
import ch.post.it.evoting.securedatamanager.shared.service.JsonUtils;

/**
 * Tests of {@link BallotRepository}.
 */
class BallotRepositoryTest {
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();

	private DatabaseFixture fixture;
	private DatabaseManager manager;
	private BallotBoxRepository ballotBoxRepository;
	private BallotRepository repository;

	@BeforeEach
	void setUp() throws OException, IOException {
		fixture = new DatabaseFixture(getClass());
		fixture.setUp();
		manager = fixture.databaseManager();
		ballotBoxRepository = mock(BallotBoxRepository.class);
		repository = new BallotRepository(manager);
		repository.ballotBoxRepository = ballotBoxRepository;
		repository.initialize();
		final URL resource = getClass().getResource(getClass().getSimpleName() + ".json");
		fixture.createDocuments(repository.entityName(), resource);
	}

	@AfterEach
	void tearDown() {
		fixture.tearDown();
	}

	@Test
	void testListAliases() {
		final List<String> aliases = repository.listAliases("3d3da2b8ad05485c9a5daab870e8c1c5");
		assertEquals(1, aliases.size());
		assertEquals("343", aliases.get(0));
	}

	@Test
	void testListAliasesNotFound() {
		assertTrue(repository.listAliases("unknownBallot").isEmpty());
	}

	@Test
	void testUpdateRelatedBallotBox() {
		when(ballotBoxRepository.listAliases("3d3da2b8ad05485c9a5daab870e8c1c5")).thenReturn(asList("ballotBox1", "ballotBox2"));
		when(ballotBoxRepository.listAliases("6770803ba4fa48d0afd1aeb9106af2dc")).thenReturn(asList("ballotBox3", "ballotBox4"));
		repository.updateRelatedBallotBox(asList("3d3da2b8ad05485c9a5daab870e8c1c5", "6770803ba4fa48d0afd1aeb9106af2dc"));
		try (final ODatabaseDocument database = manager.openDatabase()) {
			final ORecordIteratorClass<ODocument> iterator = database.browseClass(repository.entityName());
			while (iterator.hasNext()) {
				final ODocument document = iterator.next();
				final String id = document.field(JsonConstants.ID, String.class);
				final String ballotBoxes = document.field("ballotBoxes", String.class);
				switch (id) {
				case "3d3da2b8ad05485c9a5daab870e8c1c5":
					assertEquals("ballotBox1,ballotBox2", ballotBoxes);
					break;
				case "6770803ba4fa48d0afd1aeb9106af2dc":
					assertEquals("ballotBox3,ballotBox4", ballotBoxes);
					break;
				default:
					assertEquals("56,70,72,85,119,152,176,177,198,203,222", ballotBoxes);
				}
			}
		}
	}

	@Test
	void testUpdateRelatedBallotBoxNoyFound() {
		final List<String> unknownBallot = singletonList("unknownBallot");
		assertThrows(DatabaseException.class, () -> repository.updateRelatedBallotBox(unknownBallot));
	}

	@Test
	void updateBallotContests() throws JsonProcessingException {
		final ObjectMapper objectMapper = DomainObjectMapper.getNewInstance();
		final String bb = "3d3da2b8ad05485c9a5daab870e8c1c5";

		final ObjectNode options = objectMapper.createObjectNode()
				.put("id", "ac5fb87096e7407d97aeeadb83ca3d4b")
				.put("representation", "187009")
				.put("attribute", "4b856ad7759a4c389fa3c080165537d4");
		final ObjectNode contest = objectMapper.createObjectNode().set(JsonConstants.OPTIONS, objectMapper.createArrayNode().add(options));
		final String newBallotContestsJson = objectMapper.createArrayNode().add(contest).add(contest).toString();
		repository.updateBallotContests(bb, newBallotContestsJson);

		final JsonNode updated = DomainObjectMapper.getNewInstance().readTree(repository.find(bb))
				.get(JsonConstants.CONTESTS)
				.get(0)
				.get(JsonConstants.OPTIONS);
		assertEquals(1, updated.size());
	}

	@Test
	void testListByElectionEvent() {
		final String json = repository.listByElectionEvent("101549c5a4a04c7b88a0cb9be8ab3df6");
		final JsonArray array = JsonUtils.getJsonObject(json).getJsonArray(JsonConstants.RESULT);
		assertEquals(2, array.size());
		final Set<String> ids = new HashSet<>();
		for (final JsonValue value : array) {
			ids.add(((JsonObject) value).getString(JsonConstants.ID));
		}

		assertTrue(ids.containsAll(asList("3d3da2b8ad05485c9a5daab870e8c1c5", "6770803ba4fa48d0afd1aeb9106af2dc")));
	}

	@Test
	void testListByElectionEventNotFound() {
		final String unknownElectionEvent = RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet);
		final String json = repository.listByElectionEvent(unknownElectionEvent);
		final JsonArray array = JsonUtils.getJsonObject(json).getJsonArray(JsonConstants.RESULT);
		assertTrue(array.isEmpty());
	}
}
