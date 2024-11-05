/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URL;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.orientechnologies.common.exception.OException;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.shared.database.DatabaseFixture;

/**
 * Tests of {@link ElectionEventRepository}.
 */
class ElectionEventRepositoryTest {

	private static final String ELECTION_EVENT_ID = "101549C5A4A04C7B88A0CB9BE8AB3DF6";
	private DatabaseFixture fixture;
	private ElectionEventRepository repository;

	@BeforeEach
	void setUp() throws OException, IOException {
		fixture = new DatabaseFixture(getClass());
		fixture.setUp();
		repository = new ElectionEventRepository(fixture.databaseManager());
		repository.initialize();
		final URL resource = getClass().getResource(getClass().getSimpleName() + ".json");
		fixture.createDocuments(repository.entityName(), resource);
	}

	@AfterEach
	void tearDown() {
		fixture.tearDown();
	}

	@Test
	void testGetElectionEventAlias() {
		assertEquals("legislative2017T2", repository.getElectionEventAlias(ELECTION_EVENT_ID));
	}

	@Test
	void testGetElectionEventAliasNotFound() {
		final String electionEventId = "301549C5A4A04C7B88A0CB9BE8AB3DF6";
		assertThrows(IllegalStateException.class, () -> repository.getElectionEventAlias(electionEventId));
	}

	@Test
	void testListIds() {
		final ImmutableList<String> ids = repository.listIds();
		assertEquals(2, ids.size());
		assertTrue(ids.contains("101549C5A4A04C7B88A0CB9BE8AB3DF6"));
		assertTrue(ids.contains("101549C5A4A04C7B88A0CB9BE8AB3DF7"));
	}

	@Test
	void getDateFromTest() {
		assertEquals("2016-10-13T10:00:00Z", repository.getDateFrom(ELECTION_EVENT_ID));
	}

	@Test
	void getDateFromFailedValidation() {
		assertThrows(FailedValidationException.class, () -> repository.getDateFrom("ELECTION_EVENT_ID"));
	}

	@Test
	void getDateFromNoElectionEvent() {
		assertThrows(IllegalStateException.class, () -> repository.getDateFrom("201549C5A4A04C7B88A0CB9BE8AB3DF7"));
	}

	@Test
	void getDateToTest() {
		assertEquals("2026-11-05T09:00:00Z", repository.getDateTo(ELECTION_EVENT_ID));
	}

	@Test
	void getDateToFailedValidation() {
		assertThrows(FailedValidationException.class, () -> repository.getDateTo("ELECTION_EVENT_ID"));
	}

	@Test
	void getDateToNoElectionEvent() {
		assertThrows(IllegalStateException.class, () -> repository.getDateTo("201549C5A4A04C7B88A0CB9BE8AB3DF7"));
	}
}
