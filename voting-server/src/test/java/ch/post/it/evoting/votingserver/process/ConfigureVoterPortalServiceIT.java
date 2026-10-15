/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.verifyNoInteractions;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.TENANT_ID;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import javax.sql.DataSource;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.domain.configuration.VoterPortalConfigPayload;
import ch.post.it.evoting.domain.multitenancy.TenantConstants;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.multitenancy.multitenancy.TenantService;
import ch.post.it.evoting.votingserver.ArtemisSupport;

// Exercises the voter portal configuration upload against the real database.
@DisplayName("Uploading the voter portal configuration")
class ConfigureVoterPortalServiceIT extends ArtemisSupport {

	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();

	// Built here rather than taken from the shipped dummy configuration, which is stale with respect to the voter portal JSON schema.
	private static final String VALID_CONFIG = """
			{
			  "extendedAuthenticationFactorType": "birthDate",
			  "contestsCapabilities": { "writeIns": false },
			  "landingPageRedirectUrl": "https://evoting.example.org",
			  "requestTimeout": { "authenticateVoter": 1000, "sendVote": 1000, "confirmVote": 1000 },
			  "translatePlaceholders": {
			    "page_title": { "DE": "de", "FR": "fr", "IT": "it", "RM": "rm" },
			    "logo_title": { "DE": "de", "FR": "fr", "IT": "it", "RM": "rm" },
			    "voting_card_1": { "DE": "de", "FR": "fr", "IT": "it", "RM": "rm" },
			    "voting_card_2": { "DE": "de", "FR": "fr", "IT": "it", "RM": "rm" },
			    "voting_card_3": { "DE": "de", "FR": "fr", "IT": "it", "RM": "rm" },
			    "voting_card_4": { "DE": "de", "FR": "fr", "IT": "it", "RM": "rm" },
			    "voting_card_5": { "DE": "de", "FR": "fr", "IT": "it", "RM": "rm" },
			    "voting_card_6": { "DE": "de", "FR": "fr", "IT": "it", "RM": "rm" },
			    "support": { "DE": "de", "FR": "fr", "IT": "it", "RM": "rm" },
			    "voting_card_remark_1": { "DE": "de", "FR": "fr", "IT": "it", "RM": "rm" },
			    "voting_card_remark_2": { "DE": "de", "FR": "fr", "IT": "it", "RM": "rm" },
			    "voting_card_remark_3": { "DE": "de", "FR": "fr", "IT": "it", "RM": "rm" }
			  }
			}""";

	@Autowired
	private ConfigureVoterPortalService configureVoterPortalService;

	@Autowired
	private ElectionEventService electionEventService;

	@Autowired
	private ElectionEventStateService electionEventStateService;

	@Autowired
	private ElectionEventRepository electionEventRepository;

	@Autowired
	private ElectionEventStateRepository electionEventStateRepository;

	@Autowired
	private VoterPortalConfigurationRepository voterPortalConfigurationRepository;

	@Autowired
	private DummyVoterPortalConfigurationFileRepository dummyVoterPortalConfigurationFileRepository;

	@Autowired
	private TenantService tenantService;

	@MockitoSpyBean
	private ImageDetectionService imageDetectionService;

	private String electionEventId;
	private VoterPortalConfigPayload payload;
	private JdbcTemplate jdbcTemplate;

	@BeforeEach
	void setUp() {
		final GqGroup encryptionGroup = GroupTestData.getGqGroup();
		electionEventId = uuidGenerator.generate();
		electionEventService.save(electionEventId, encryptionGroup);

		final VoterPortalConfiguration dummy = dummyVoterPortalConfigurationFileRepository.getDummyVoterPortalConfiguration();
		payload = new VoterPortalConfigPayload(electionEventId, ImmutableByteArray.of(VALID_CONFIG.getBytes(UTF_8)), dummy.getFavicon(),
				dummy.getLogo());

		final DataSource dataSource = tenantService.getTenant(TenantConstants.TEST_TENANT_ID).dataSource();
		jdbcTemplate = new JdbcTemplate(dataSource);
	}

	@AfterEach
	void tearDown() {
		voterPortalConfigurationRepository.deleteAll();
		electionEventStateRepository.deleteAll();
		electionEventRepository.deleteAll();
	}

	private int storedChangeControlId() {
		return Objects.requireNonNull(jdbcTemplate.queryForObject(
				"SELECT CHANGE_CONTROL_ID FROM VOTER_PORTAL_CONFIGURATION WHERE ELECTION_EVENT_ID = ?", Integer.class, electionEventId));
	}

	private void assertStoredConfigurationIs(final VoterPortalConfigPayload expected) {
		final VoterPortalConfiguration stored = voterPortalConfigurationRepository.findById(electionEventId).orElseThrow();
		assertEquals(expected.config(), stored.getConfig());
		assertEquals(expected.favicon(), stored.getFavicon());
		assertEquals(expected.logo(), stored.getLogo());
	}

	@Test
	@DisplayName("stores the configuration and completes the setup of the election event")
	void firstUploadStoresTheConfigurationAndCompletesTheSetup() {
		configureVoterPortalService.saveVoterPortalConfiguration(electionEventId, payload);

		assertStoredConfigurationIs(payload);
		assertEquals(ElectionEventState.CONFIGURED, electionEventStateService.getElectionEventState(electionEventId));
	}

	@Test
	@DisplayName("accepts an identical retry without changing anything")
	void identicalRetryIsANoOp() {
		configureVoterPortalService.saveVoterPortalConfiguration(electionEventId, payload);
		final int changeControlIdAfterFirstUpload = storedChangeControlId();
		clearInvocations(imageDetectionService);

		assertDoesNotThrow(() -> configureVoterPortalService.saveVoterPortalConfiguration(electionEventId, payload));

		assertStoredConfigurationIs(payload);
		assertEquals(changeControlIdAfterFirstUpload, storedChangeControlId());
		assertEquals(ElectionEventState.CONFIGURED, electionEventStateService.getElectionEventState(electionEventId));

		verifyNoInteractions(imageDetectionService);
	}

	@Test
	@DisplayName("refuses a retry whose configuration differs and leaves the stored one untouched")
	void retryWithADifferentConfigurationIsRefused() {
		configureVoterPortalService.saveVoterPortalConfiguration(electionEventId, payload);
		final int changeControlIdAfterFirstUpload = storedChangeControlId();

		final VoterPortalConfigPayload differentPayload = new VoterPortalConfigPayload(electionEventId, payload.config(), payload.favicon(),
				ImmutableByteArray.of((byte) 0x01, (byte) 0x02, (byte) 0x03));

		assertThrows(ElectionEventAlreadyConfiguredException.class,
				() -> configureVoterPortalService.saveVoterPortalConfiguration(electionEventId, differentPayload));

		assertStoredConfigurationIs(payload);
		assertEquals(changeControlIdAfterFirstUpload, storedChangeControlId());
		assertEquals(ElectionEventState.CONFIGURED, electionEventStateService.getElectionEventState(electionEventId));
	}

	// Asserts the contract only: exactly one upload wins and the other is refused by a database concurrency conflict on the election event,
	// either the duplicate configuration key or the stale election event state version.
	// ConfigureVoterPortalControllerAdvice is what turns that refusal into a conflict for the caller.
	@Test
	@DisplayName("refuses one of two concurrent first uploads with a database conflict the advice maps to a conflict")
	void concurrentFirstUploadsLeaveExactlyOneWinner() throws Exception {
		final String otherConfig = VALID_CONFIG.replace("https://evoting.example.org", "https://evoting.example.com");
		assertNotEquals(VALID_CONFIG, otherConfig);
		final VoterPortalConfigPayload otherPayload = new VoterPortalConfigPayload(electionEventId,
				ImmutableByteArray.of(otherConfig.getBytes(UTF_8)), payload.favicon(), payload.logo());

		final CyclicBarrier bothThreadsReady = new CyclicBarrier(2);
		final ExecutorService executor = Executors.newFixedThreadPool(2);
		final List<Throwable> refusals = new ArrayList<>();
		try {
			final List<Future<Optional<Throwable>>> outcomes = executor.invokeAll(
					List.of(uploadTask(bothThreadsReady, payload), uploadTask(bothThreadsReady, otherPayload)));

			for (final Future<Optional<Throwable>> outcome : outcomes) {
				outcome.get(60, TimeUnit.SECONDS).ifPresent(refusals::add);
			}
		} finally {
			executor.shutdownNow();
		}

		assertEquals(1, refusals.size(), () -> "Exactly one of the two concurrent uploads must be refused, but got " + refusals);
		final Throwable refusal = refusals.get(0);
		assertTrue(refusal instanceof DataIntegrityViolationException || refusal instanceof OptimisticLockingFailureException,
				() -> "The refused upload must fail with a conflict the advice maps to 409, but was " + refusal);
		assertEquals(ElectionEventState.CONFIGURED, electionEventStateService.getElectionEventState(electionEventId));
	}

	private Callable<Optional<Throwable>> uploadTask(final CyclicBarrier bothThreadsReady, final VoterPortalConfigPayload uploadedPayload) {
		return () -> {
			contextHolder.setValue(TENANT_ID, TenantConstants.TEST_TENANT_ID);
			bothThreadsReady.await(60, TimeUnit.SECONDS);
			try {
				configureVoterPortalService.saveVoterPortalConfiguration(electionEventId, uploadedPayload);
				return Optional.empty();
			} catch (final Throwable t) {
				return Optional.of(t);
			}
		};
	}

	@Test
	@DisplayName("refuses an election event that has no state at all")
	void electionEventWithoutStateIsRefused() {
		final String unknownElectionEventId = uuidGenerator.generate();
		electionEventRepository.save(new ElectionEventEntity(unknownElectionEventId, GroupTestData.getGqGroup()));

		final VoterPortalConfigPayload payloadForUnknownElectionEvent = new VoterPortalConfigPayload(unknownElectionEventId, payload.config(),
				payload.favicon(), payload.logo());

		assertThrows(IllegalStateException.class,
				() -> configureVoterPortalService.saveVoterPortalConfiguration(unknownElectionEventId, payloadForUnknownElectionEvent));
	}
}
