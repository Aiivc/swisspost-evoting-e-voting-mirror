/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

import ch.post.it.evoting.cryptoprimitives.domain.election.CombinedCorrectnessInformation;
import ch.post.it.evoting.cryptoprimitives.domain.election.CorrectnessInformation;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;

import uk.org.webcompere.systemstubs.environment.EnvironmentVariables;
import uk.org.webcompere.systemstubs.jupiter.SystemStub;
import uk.org.webcompere.systemstubs.jupiter.SystemStubsExtension;

@SpringBootTest
@ContextConfiguration(initializers = TestKeyStoreInitializer.class)
@ActiveProfiles("test")
@ExtendWith(SystemStubsExtension.class)
@DisplayName("A verificationCardSetService")
class VerificationCardSetServiceTest {
	private static final Random random = RandomFactory.createRandom();
	private static final String ELECTION_EVENT_ID = random.genRandomBase16String(32).toLowerCase();
	private static final String VERIFICATION_CARD_SET_ID = random.genRandomBase16String(32).toLowerCase();
	private static final String ALREADY_SET_VERIFICATION_CARD_SET_ID = random.genRandomBase16String(32).toLowerCase();

	@SystemStub
	private static EnvironmentVariables environmentVariables;

	@Autowired
	private VerificationCardSetService verificationCardSetService;

	@BeforeAll
	static void setUpElection(
			@Autowired
			final ElectionEventService electionEventService,
			@Autowired
			final VerificationCardSetRepository verificationCardSetRepository) {
		environmentVariables.set("SECURITY_LEVEL", "TESTING_ONLY");

		final GqGroup encryptionGroup = GroupTestData.getGqGroup();

		// Save election event.
		final ElectionEventEntity savedElectionEventEntity = electionEventService.save(ELECTION_EVENT_ID, encryptionGroup);

		// Create and save verification card sets
		final VerificationCardSetEntity verificationCardSet1 = new VerificationCardSetEntity(VERIFICATION_CARD_SET_ID, savedElectionEventEntity);
		verificationCardSet1.setPartialChoiceReturnCodesAllowList(Collections.singletonList("PartialChoiceReturnCodesAllowList"));
		verificationCardSet1.setCombinedCorrectnessInformation(
				new CombinedCorrectnessInformation(Collections.singletonList(new CorrectnessInformation("correctnessId", 1, 1))));

		final VerificationCardSetEntity verificationCardSet2 =
				new VerificationCardSetEntity(ALREADY_SET_VERIFICATION_CARD_SET_ID, savedElectionEventEntity);
		verificationCardSet2.setPartialChoiceReturnCodesAllowList(Collections.singletonList("PartialChoiceReturnCodesAllowList"));
		verificationCardSet2.setCombinedCorrectnessInformation(
				new CombinedCorrectnessInformation(Collections.singletonList(new CorrectnessInformation("correctnessId", 1, 1))));
		verificationCardSet2.setLongVoteCastReturnCodesAllowList(Collections.emptyList());

		verificationCardSetRepository.saveAll(Arrays.asList(verificationCardSet1, verificationCardSet2));
	}

	@AfterAll
	static void cleanUpAll(
			@Autowired
			final TestDatabaseCleanUpService testDatabaseCleanUpService) {

		testDatabaseCleanUpService.cleanUp();
	}

	@DisplayName("setting a long vote cast return codes allow list behaves as expected.")
	@Test
	void happyPathTest() {
		final List<String> longVoteCastReturnCodesAllowList = Arrays.asList("A", "B", "C");

		assertDoesNotThrow(
				() -> verificationCardSetService.setLongVoteCastReturnCodesAllowList(VERIFICATION_CARD_SET_ID, longVoteCastReturnCodesAllowList));

		assertEquals(longVoteCastReturnCodesAllowList,
				verificationCardSetService.getVerificationCardSet(VERIFICATION_CARD_SET_ID).getLongVoteCastReturnCodesAllowList());
	}

	@DisplayName("setting with an invalid input throws.")
	@Test
	void invalidInputValidationTest() {
		final List<String> longVoteCastReturnCodesAllowList = Collections.emptyList();

		assertAll(
				() -> assertThrows(NullPointerException.class,
						() -> verificationCardSetService.setLongVoteCastReturnCodesAllowList(null, longVoteCastReturnCodesAllowList)),
				() -> assertThrows(FailedValidationException.class,
						() -> verificationCardSetService.setLongVoteCastReturnCodesAllowList("invalidVerificationCardSetId",
								longVoteCastReturnCodesAllowList)),
				() -> assertThrows(NullPointerException.class,
						() -> verificationCardSetService.setLongVoteCastReturnCodesAllowList(VERIFICATION_CARD_SET_ID, null))
		);
	}

	@DisplayName("setting a long vote cast return codes allow list with non-matching verification card set ids throws.")
	@Test
	void nonMatchingVerificationCardSetThrows() {
		final String verificationCardSetId = random.genRandomBase16String(32).toLowerCase();
		final List<String> longVoteCastReturnCodesAllowList = Collections.emptyList();

		final IllegalStateException illegalStateException = assertThrows(IllegalStateException.class,
				() -> verificationCardSetService.setLongVoteCastReturnCodesAllowList(verificationCardSetId, longVoteCastReturnCodesAllowList));

		assertEquals(String.format("Could not find any matching verification card set [verificationCardSetId: %s]", verificationCardSetId),
				illegalStateException.getMessage());

	}

	@DisplayName("setting a long vote cast return codes allow list on a verification card set already containing throws.")
	@Test
	void alreadyExistsInputValidationTest() {
		final List<String> longVoteCastReturnCodesAllowList = Collections.emptyList();

		final IllegalStateException illegalStateException = assertThrows(IllegalStateException.class,
				() -> verificationCardSetService.setLongVoteCastReturnCodesAllowList(ALREADY_SET_VERIFICATION_CARD_SET_ID, longVoteCastReturnCodesAllowList));

		assertEquals(String.format("Long vote cast return codes allow list already exists for verification card set. [verificationCardSetId: %s]",
				ALREADY_SET_VERIFICATION_CARD_SET_ID), illegalStateException.getMessage());
	}

}
