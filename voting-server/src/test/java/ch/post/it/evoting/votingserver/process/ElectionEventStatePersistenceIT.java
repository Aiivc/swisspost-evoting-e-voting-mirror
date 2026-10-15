/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import javax.sql.DataSource;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableSet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.domain.multitenancy.TenantConstants;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.multitenancy.multitenancy.TenantService;
import ch.post.it.evoting.votingserver.ArtemisSupport;

/**
 * Exercises the election event state against the real database: storage by name rather than ordinal.
 */
@DisplayName("The election event state")
class ElectionEventStatePersistenceIT extends ArtemisSupport {

	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();

	@Autowired
	private ElectionEventService electionEventService;

	@Autowired
	private ElectionEventStateService electionEventStateService;

	@Autowired
	private ElectionEventRepository electionEventRepository;

	@Autowired
	private ElectionEventStateRepository electionEventStateRepository;

	@Autowired
	private TenantService tenantService;

	private GqGroup encryptionGroup;
	private JdbcTemplate jdbcTemplate;

	@BeforeEach
	void setUp() {
		encryptionGroup = GroupTestData.getGqGroup();

		final DataSource dataSource = tenantService.getTenant(TenantConstants.TEST_TENANT_ID).dataSource();
		jdbcTemplate = new JdbcTemplate(dataSource);
	}

	@AfterEach
	void tearDown() {
		electionEventStateRepository.deleteAll();
		electionEventRepository.deleteAll();
	}

	private String storedState(final String electionEventId) {
		return jdbcTemplate.queryForObject("SELECT STATE FROM ELECTION_EVENT_STATE WHERE ELECTION_EVENT_ID = ?", String.class, electionEventId);
	}

	@Nested
	@DisplayName("when stored")
	class StorageTest {

		@Test
		@DisplayName("is written as its name and not as its ordinal")
		void isStoredByName() {
			final String electionEventId = uuidGenerator.generate();

			electionEventService.save(electionEventId, encryptionGroup);

			assertEquals("INITIAL", storedState(electionEventId));
		}

		@Test
		@DisplayName("is still written as its name after the transition")
		void isStoredByNameAfterTransition() {
			final String electionEventId = uuidGenerator.generate();
			electionEventService.save(electionEventId, encryptionGroup);

			electionEventStateService.updateElectionEventState(electionEventId, ElectionEventState.CONFIGURED);

			assertEquals("CONFIGURED", storedState(electionEventId));
			assertEquals(ElectionEventState.CONFIGURED, electionEventStateService.getElectionEventState(electionEventId));
			assertTrue(electionEventStateService.isConfigured(electionEventId));
		}

		@Test
		@DisplayName("reports a newly created election event as not configured")
		void newElectionEventIsNotConfigured() {
			final String electionEventId = uuidGenerator.generate();

			electionEventService.save(electionEventId, encryptionGroup);

			assertEquals(ElectionEventState.INITIAL, electionEventStateService.getElectionEventState(electionEventId));
			assertFalse(electionEventStateService.isConfigured(electionEventId));
		}

		@Test
		@DisplayName("is listed among the configured election events only once configured")
		void isListedOnceConfigured() {
			final String configuredElectionEventId = uuidGenerator.generate();
			final String initialElectionEventId = uuidGenerator.generate();
			electionEventService.save(configuredElectionEventId, encryptionGroup);
			electionEventService.save(initialElectionEventId, encryptionGroup);

			assertTrue(electionEventStateService.getConfiguredElectionEventIds().isEmpty());

			electionEventStateService.updateElectionEventState(configuredElectionEventId, ElectionEventState.CONFIGURED);

			assertEquals(ImmutableSet.of(configuredElectionEventId), electionEventStateService.getConfiguredElectionEventIds());
		}
	}
}
