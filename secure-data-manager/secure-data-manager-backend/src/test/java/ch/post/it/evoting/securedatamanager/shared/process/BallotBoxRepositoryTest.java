/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static java.util.Arrays.asList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URL;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.orientechnologies.common.exception.OException;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.securedatamanager.shared.JsonConstants;
import ch.post.it.evoting.securedatamanager.shared.database.DatabaseFixture;
import ch.post.it.evoting.securedatamanager.shared.database.DatabaseManager;

/**
 * Tests of {@link BallotBoxRepository}.
 */
class BallotBoxRepositoryTest {
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();

	private Random random;
	private DatabaseFixture fixture;
	private DatabaseManager manager;
	private BallotBoxRepository repository;

	@BeforeEach
	void setUp() throws OException, IOException {
		random = RandomFactory.createRandom();
		fixture = new DatabaseFixture(getClass());
		fixture.setUp();
		manager = fixture.databaseManager();
		repository = new BallotBoxRepository(manager);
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
		final String json = repository.findByElectoralBoard("331279FEBBB0423298D44EE58702D581");
		final JsonArray array = JsonUtils.getJsonObject(json).getJsonArray(JsonConstants.RESULT);
		assertEquals(2, array.size());

		final Set<String> ids = new HashSet<>();
		for (final JsonValue value : array) {
			ids.add(((JsonObject) value).getString(JsonConstants.ID));
		}
		assertTrue(ids.containsAll(asList("03BBC588D0B04D9BBFE60DF81B94943E", "EB6ED778B44C463F8B54C95E846DFE49")));
	}

	@Test
	void testFindByElectoralBoardNotFound() {
		final String unknownElectoralBoard = random.genRandomString(ID_LENGTH, base16Alphabet);
		final String json = repository.findByElectoralBoard(unknownElectoralBoard);
		final JsonArray array = JsonUtils.getJsonObject(json).getJsonArray(JsonConstants.RESULT);
		assertTrue(array.isEmpty());
	}

	@Test
	void testGetGracePeriod() {
		final int gracePeriod = repository.getGracePeriod("03BBC588D0B04D9BBFE60DF81B94943E");
		assertEquals(600, gracePeriod);
	}

	@Test
	void testListByElectionEvent() {
		final String json = repository.listByElectionEvent("101549C5A4A04C7B88A0CB9BE8AB3DF6");
		final JsonArray array = JsonUtils.getJsonObject(json).getJsonArray(JsonConstants.RESULT);
		assertEquals(2, array.size());

		final Set<String> ids = new HashSet<>();
		for (final JsonValue value : array) {
			ids.add(((JsonObject) value).getString(JsonConstants.ID));
		}
		assertTrue(ids.containsAll(asList("03BBC588D0B04D9BBFE60DF81B94943E", "EB6ED778B44C463F8B54C95E846DFE49")));
	}

	@Test
	void testListByElectionEventNotFound() {
		final String unknownElectionEvent = random.genRandomString(ID_LENGTH, base16Alphabet);
		final String json = repository.listByElectionEvent(unknownElectionEvent);
		final JsonArray array = JsonUtils.getJsonObject(json).getJsonArray(JsonConstants.RESULT);
		assertTrue(array.isEmpty());
	}

	@Test
	void testIsTestBallotBox() {
		assertTrue(repository.isTestBallotBox("03BBC588D0B04D9BBFE60DF81B94943E"));
	}
}
