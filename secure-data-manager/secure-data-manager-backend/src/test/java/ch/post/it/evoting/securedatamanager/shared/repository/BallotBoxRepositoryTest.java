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
import java.util.Objects;
import java.util.Set;

import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.orientechnologies.common.exception.OException;
import com.orientechnologies.orient.core.db.document.ODatabaseDocument;
import com.orientechnologies.orient.core.iterator.ORecordIteratorClass;
import com.orientechnologies.orient.core.record.impl.ODocument;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.securedatamanager.shared.JsonConstants;
import ch.post.it.evoting.securedatamanager.shared.domain.DatabaseException;
import ch.post.it.evoting.securedatamanager.shared.service.DatabaseFixture;
import ch.post.it.evoting.securedatamanager.shared.service.DatabaseManager;
import ch.post.it.evoting.securedatamanager.shared.service.JsonUtils;

/**
 * Tests of {@link BallotBoxRepository}.
 */
class BallotBoxRepositoryTest {
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();

	private Random random;
	private DatabaseFixture fixture;
	private DatabaseManager manager;
	private BallotRepository ballotRepository;
	private BallotBoxRepository repository;

	@BeforeEach
	void setUp() throws OException, IOException {
		random = RandomFactory.createRandom();
		fixture = new DatabaseFixture(getClass());
		fixture.setUp();
		manager = fixture.databaseManager();
		ballotRepository = mock(BallotRepository.class);
		repository = new BallotBoxRepository(manager);
		repository.ballotRepository = ballotRepository;
		repository.initialize();
		final URL resource = getClass().getResource(getClass().getSimpleName() + ".json");
		fixture.createDocuments(repository.entityName(), Objects.requireNonNull(resource));
	}

	@AfterEach
	void tearDown() {
		fixture.tearDown();
	}

	@Test
	void testFindByElectoralBoard() {
		final String json = repository.findByElectoralBoard("331279febbb0423298d44ee58702d581");
		final JsonArray array = JsonUtils.getJsonObject(json).getJsonArray(JsonConstants.RESULT);
		assertEquals(2, array.size());

		final Set<String> ids = new HashSet<>();
		for (JsonValue value : array) {
			ids.add(((JsonObject) value).getString(JsonConstants.ID));
		}
		assertTrue(ids.containsAll(asList("03bbc588d0b04d9bbfe60df81b94943e", "eb6ed778b44c463f8b54c95e846dfe49")));
	}

	@Test
	void testFindByElectoralBoardNotFound() {
		final String unknownElectoralBoard = random.genRandomString(ID_LENGTH, base16Alphabet);
		final String json = repository.findByElectoralBoard(unknownElectoralBoard);
		final JsonArray array = JsonUtils.getJsonObject(json).getJsonArray(JsonConstants.RESULT);
		assertTrue(array.isEmpty());
	}

	@Test
	void testGetBallotId() {
		final String ballotId = repository.getBallotId("03bbc588d0b04d9bbfe60df81b94943e");
		assertEquals("6db73a32b0ec4f72b259ed5b70945267", ballotId);
	}

	@Test
	void testGetGracePeriod() {
		final int gracePeriod = repository.getGracePeriod("03bbc588d0b04d9bbfe60df81b94943e");
		assertEquals(600, gracePeriod);
	}

	@Test
	void testGetBallotIdNotFound() {
		assertThrows(IllegalArgumentException.class, () -> repository.getBallotId("3dbed6dd9684a50592bf411ab6bc7648"));
	}

	@Test
	void testListAliases() {
		final List<String> aliases = repository.listAliases("bf411ab6bc76483dbed6dd9684a50592");
		assertEquals(2, aliases.size());
		assertTrue(aliases.containsAll(asList("2", "3")));
	}

	@Test
	void testListAliasesNotFound() {
		final String unknownBallot = random.genRandomString(ID_LENGTH, base16Alphabet);
		assertTrue(repository.listAliases(unknownBallot).isEmpty());
	}

	@Test
	void testListByElectionEvent() {
		final String json = repository.listByElectionEvent("101549c5a4a04c7b88a0cb9be8ab3df6");
		final JsonArray array = JsonUtils.getJsonObject(json).getJsonArray(JsonConstants.RESULT);
		assertEquals(2, array.size());

		final Set<String> ids = new HashSet<>();
		for (JsonValue value : array) {
			ids.add(((JsonObject) value).getString(JsonConstants.ID));
		}
		assertTrue(ids.containsAll(asList("03bbc588d0b04d9bbfe60df81b94943e", "eb6ed778b44c463f8b54c95e846dfe49")));
	}

	@Test
	void testListByElectionEventNotFound() {
		final String unknownElectionEvent = random.genRandomString(ID_LENGTH, base16Alphabet);
		final String json = repository.listByElectionEvent(unknownElectionEvent);
		final JsonArray array = JsonUtils.getJsonObject(json).getJsonArray(JsonConstants.RESULT);
		assertTrue(array.isEmpty());
	}

	@Test
	void testUpdateRelatedBallotAlias() {
		when(ballotRepository.listAliases("6db73a32b0ec4f72b259ed5b70945267")).thenReturn(asList("alias1", "alias2"));
		when(ballotRepository.listAliases("bf411ab6bc76483dbed6dd9684a50592")).thenReturn(asList("alias3", "alias4"));
		repository.updateRelatedBallotAlias(asList("03bbc588d0b04d9bbfe60df81b94943e", "eb6ed778b44c463f8b54c95e846dfe49"));
		try (ODatabaseDocument database = manager.openDatabase()) {
			final ORecordIteratorClass<ODocument> iterator = database.browseClass(repository.entityName());
			while (iterator.hasNext()) {
				final ODocument document = iterator.next();
				final String id = document.field(JsonConstants.ID, String.class);
				final String alias = document.field("ballotAlias", String.class);
				switch (id) {
				case "03bbc588d0b04d9bbfe60df81b94943e" -> assertEquals("alias1,alias2", alias);
				case "eb6ed778b44c463f8b54c95e846dfe49" -> assertEquals("alias3,alias4", alias);
				default -> assertEquals("352", alias);
				}
			}
		}
	}

	@Test
	void testUpdateRelatedBallotAliasNotFound() {
		final String unknownBallotBoxId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final List<String> unknownBallotBox = singletonList(unknownBallotBoxId);
		assertThrows(DatabaseException.class, () -> repository.updateRelatedBallotAlias(unknownBallotBox));
	}

	@Test
	void testIsTestBallotBox() {
		assertTrue(repository.isTestBallotBox("03bbc588d0b04d9bbfe60df81b94943e"));
	}
}
