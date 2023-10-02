/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.tally.mixonline;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.SecureRandom;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

import ch.post.it.evoting.controlcomponent.BallotBoxEntity;
import ch.post.it.evoting.controlcomponent.BallotBoxService;
import ch.post.it.evoting.controlcomponent.ElectionEventEntity;
import ch.post.it.evoting.controlcomponent.ElectionEventService;
import ch.post.it.evoting.controlcomponent.TestDatabaseCleanUpService;
import ch.post.it.evoting.controlcomponent.VerificationCardSetEntity;
import ch.post.it.evoting.controlcomponent.VerificationCardSetService;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("BallotBoxService")
class BallotBoxServiceIT {
	private static final Random RANDOM_SERVICE = RandomFactory.createRandom();
	private static final SecureRandom RANDOM = new SecureRandom();
	private static final String BAD_ID = "Bad Id";
	private static PrimesMappingTable primesMappingTable;
	private static List<String> ciSelections;
	private static GroupVector<PrimeGqElement, GqGroup> listOfWriteInOptions;

	@Autowired
	private BallotBoxService ballotBoxService;

	@Autowired
	private ElectionEventService electionEventService;

	@Autowired
	private VerificationCardSetService verificationCardSetService;

	// This test does not need keystore functionality
	@MockBean
	private SignatureKeystore<Alias> signatureKeystoreService;

	private String ballotBoxId;
	private String electionEventId;
	private String verificationCardSetId;
	private GqGroup encryptionGroup;
	private boolean testBallotBox;

	@BeforeAll
	static void setupAll() {
		final GqGroup encryptionGroup = GroupTestData.getLargeGqGroup();
		final GroupVector<PrimeGqElement, GqGroup> smallPrimeGroupMembers = PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers(
				encryptionGroup, 5);

		primesMappingTable = PrimesMappingTable.from(
				List.of(new PrimesMappingTableEntry("actualVotingOption", smallPrimeGroupMembers.get(0), "semantic",
								"correctnessInformation"),
						new PrimesMappingTableEntry("actualVotingOption2", smallPrimeGroupMembers.get(1), "semantic2",
								"correctnessInformation2"),
						new PrimesMappingTableEntry("actualVotingOption3", smallPrimeGroupMembers.get(2), "semantic3",
								"correctnessInformation3"),
						new PrimesMappingTableEntry("actualVotingOption4", smallPrimeGroupMembers.get(3), "semantic4",
								"correctnessInformation4"),
						new PrimesMappingTableEntry("actualVotingOption5", smallPrimeGroupMembers.get(4), "semantic5",
								"correctnessInformation5")
				));

		ciSelections = List.of(primesMappingTable.getCiVotingOptions().get(0));

		listOfWriteInOptions = GroupVector.of();
	}

	@AfterAll
	static void cleanUpAll(
			@Autowired
			final TestDatabaseCleanUpService testDatabaseCleanUpService) {

		testDatabaseCleanUpService.cleanUp();
	}

	@BeforeEach
	void setup() {
		ballotBoxId = RANDOM_SERVICE.genRandomBase16String(ID_LENGTH).toLowerCase(Locale.ENGLISH);
		electionEventId = RANDOM_SERVICE.genRandomBase16String(ID_LENGTH).toLowerCase(Locale.ENGLISH);
		verificationCardSetId = RANDOM_SERVICE.genRandomBase16String(ID_LENGTH).toLowerCase(Locale.ENGLISH);
		encryptionGroup = GroupTestData.getGqGroup();
		testBallotBox = RANDOM.nextBoolean();
	}

	@Test
	void testSaveWithBadArgumentThrows() {
		assertThrows(NullPointerException.class,
				() -> ballotBoxService.save(null, verificationCardSetId, testBallotBox, 1, 10, 900, primesMappingTable, ciSelections,
						listOfWriteInOptions));
		assertThrows(NullPointerException.class,
				() -> ballotBoxService.save(ballotBoxId, null, testBallotBox, 1, 10, 900, primesMappingTable, ciSelections,
						listOfWriteInOptions));
		assertThrows(NullPointerException.class,
				() -> ballotBoxService.save(ballotBoxId, null, testBallotBox, 1, 10, 900, null, ciSelections, listOfWriteInOptions));
		assertThrows(IllegalArgumentException.class,
				() -> ballotBoxService.save(ballotBoxId, verificationCardSetId, testBallotBox, -1, 10, 900, primesMappingTable, ciSelections,
						listOfWriteInOptions));
		assertThrows(IllegalArgumentException.class,
				() -> ballotBoxService.save(ballotBoxId, verificationCardSetId, testBallotBox, 1, -1, 900, primesMappingTable, ciSelections,
						listOfWriteInOptions));
		assertThrows(IllegalArgumentException.class,
				() -> ballotBoxService.save(ballotBoxId, verificationCardSetId, testBallotBox, 1, 10, -1, primesMappingTable, ciSelections,
						listOfWriteInOptions));
		assertThrows(NullPointerException.class,
				() -> ballotBoxService.save(ballotBoxId, verificationCardSetId, testBallotBox, 1, 10, 900, primesMappingTable, null,
						listOfWriteInOptions));
		assertThrows(NullPointerException.class,
				() -> ballotBoxService.save(ballotBoxId, verificationCardSetId, testBallotBox, 1, 10, 900, primesMappingTable, ciSelections,
						null));
		final List<String> emptyCiSelections = List.of();
		assertThrows(IllegalArgumentException.class,
				() -> ballotBoxService.save(ballotBoxId, verificationCardSetId, testBallotBox, 1, 10, 900, primesMappingTable, emptyCiSelections,
						listOfWriteInOptions));
		final List<String> tooBigCiSelections = primesMappingTable.getCiVotingOptions();
		assertThrows(IllegalArgumentException.class,
				() -> ballotBoxService.save(ballotBoxId, verificationCardSetId, testBallotBox, 1, 10, 900, primesMappingTable,
						tooBigCiSelections, listOfWriteInOptions));
		final List<String> ciSelectionsNotPartOfPrimesMappingTable = primesMappingTable.getCiVotingOptions()
				.subList(0, primesMappingTable.getCiVotingOptions().size() - 1).stream()
				.map(ci -> "another").toList();
		assertThrows(IllegalArgumentException.class,
				() -> ballotBoxService.save(ballotBoxId, verificationCardSetId, testBallotBox, 1, 10, 900, primesMappingTable,
						ciSelectionsNotPartOfPrimesMappingTable, listOfWriteInOptions));
		assertThrows(NullPointerException.class,
				() -> ballotBoxService.save(ballotBoxId, verificationCardSetId, testBallotBox, 1, 10, 900, primesMappingTable, ciSelections,
						null));
	}

	@Test
	void testExistsWithBadArgumentThrows() {
		assertThrows(NullPointerException.class, () -> ballotBoxService.existsForElectionEventId(null, electionEventId));
		assertThrows(NullPointerException.class, () -> ballotBoxService.existsForElectionEventId(ballotBoxId, null));
		assertThrows(FailedValidationException.class, () -> ballotBoxService.existsForElectionEventId(BAD_ID, electionEventId));
		assertThrows(FailedValidationException.class, () -> ballotBoxService.existsForElectionEventId(ballotBoxId, BAD_ID));
	}

	@Test
	void testExistsWithValidArgumentDoesNotThrow() {
		final boolean existsBefore = ballotBoxService.existsForElectionEventId(ballotBoxId, electionEventId);
		assertFalse(existsBefore);
		setUpElection();
		final boolean existsAfter = ballotBoxService.existsForElectionEventId(ballotBoxId, electionEventId);
		assertTrue(existsAfter);
	}

	@Test
	void testGetBallotBoxWithBadArgumentThrows() {
		assertThrows(NullPointerException.class, () -> ballotBoxService.getBallotBox((String) null));
		assertThrows(FailedValidationException.class, () -> ballotBoxService.getBallotBox(BAD_ID));
	}

	@Test
	void testGetBallotBoxForUnsavedBallotBoxThrows() {
		assertThrows(IllegalStateException.class, () -> ballotBoxService.getBallotBox(ballotBoxId));
	}

	@Test
	void testGetBallotBoxWithValidArgumentDoesNotThrow() {
		setUpElection();
		final BallotBoxEntity ballotBoxEntity = ballotBoxService.getBallotBox(ballotBoxId);
		assertEquals(ballotBoxId, ballotBoxEntity.getBallotBoxId());
		assertEquals(testBallotBox, ballotBoxEntity.isTestBallotBox());
	}

	@Test
	void testIsMixedWithBadArgumentThrows() {
		assertThrows(NullPointerException.class, () -> ballotBoxService.isMixed(null));
	}

	@Test
	void testIsMixedWithValidArgumentDoesNotThrow() {
		setUpElection();
		assertFalse(ballotBoxService.isMixed(ballotBoxId));
		ballotBoxService.setMixed(ballotBoxId);
		assertTrue(ballotBoxService.isMixed(ballotBoxId));
	}

	@Test
	void testSetMixedSetsMixedStateCorrectly() {
		setUpElection();
		final BallotBoxEntity ballotBoxEntity = ballotBoxService.setMixed(ballotBoxId);
		assertTrue(ballotBoxEntity.isMixed());
	}

	private void setUpElection() {
		// Save election event.
		final ElectionEventEntity savedElectionEventEntity = electionEventService.save(electionEventId, encryptionGroup);
		// Save verification card set.
		final VerificationCardSetEntity verificationCardSetEntity = new VerificationCardSetEntity(verificationCardSetId,
				savedElectionEventEntity);
		verificationCardSetService.save(verificationCardSetEntity);

		ballotBoxService.save(ballotBoxId, verificationCardSetId, testBallotBox, 1, 10, 900, primesMappingTable, ciSelections, listOfWriteInOptions);
	}
}
