/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.net.URL;

import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.orientechnologies.common.exception.OException;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.shared.JsonConstants;
import ch.post.it.evoting.securedatamanager.shared.database.DatabaseFixture;
import ch.post.it.evoting.securedatamanager.shared.database.DatabaseManager;

/**
 * Tests of {@link VerificationCardSetRepository}.
 */
class VerificationCardSetRepositoryTest {

	private static final String VERIFICATION_CARD_SET_ID = "1D9BF23FECD24F899C30B11FE1A6CB5F";
	private static final String BALLOT_BOX_ID = "268872255B9B44F39C5404F3EBD85C07";
	private static final String ELECTION_EVENT_ID = "101549C5A4A04C7B88A0CB9BE8AB3DF6";
	private static final String INVALID_VERIFICATION_CARD_SET_ID = "1D9";
	private static final int NUMBER_OF_ELIGIBLE_VOTERS = 3;
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();

	private DatabaseFixture fixture;
	private BallotBoxRepository ballotBoxRepository;
	private VerificationCardSetRepository repository;

	@BeforeEach
	void setUp() throws OException, IOException {
		fixture = new DatabaseFixture(getClass());
		fixture.setUp();
		final DatabaseManager manager = fixture.databaseManager();
		ballotBoxRepository = mock(BallotBoxRepository.class);
		repository = new VerificationCardSetRepository(manager, ballotBoxRepository);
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
	void testGetBallotBoxId() {
		assertEquals(BALLOT_BOX_ID, repository.getBallotBoxId(VERIFICATION_CARD_SET_ID));
	}

	@Test
	void testGetBallotBoxIdNotFound() {
		final String ballotBoxId = "101549C5A4A04C7B88A0CB9BE8AB3DF6";
		assertTrue(repository.getBallotBoxId(ballotBoxId).isEmpty());
	}

	@Test
	void testUpdateRelatedBallotBox() {
		final JsonObject ballotBox = Json.createObjectBuilder().add(JsonConstants.ALIAS, "ballotBoxAlias").build();
		when(ballotBoxRepository.find(BALLOT_BOX_ID)).thenReturn(ballotBox.toString());
		repository.updateRelatedBallotBox(ImmutableList.of(VERIFICATION_CARD_SET_ID));
		final String json = repository.find(VERIFICATION_CARD_SET_ID);
		final JsonObject object = JsonUtils.getJsonObject(json);
		assertEquals("ballotBoxAlias", object.getString(JsonConstants.BALLOT_BOX_ALIAS));
	}

	@Test
	void testListByElectionEvent() {
		final String json = repository.listByElectionEvent(ELECTION_EVENT_ID);
		final JsonArray array = JsonUtils.getJsonObject(json).getJsonArray(JsonConstants.RESULT);
		assertEquals(1, array.size());
		final JsonObject object = array.getJsonObject(0);
		assertEquals(VERIFICATION_CARD_SET_ID, object.getString(JsonConstants.ID));

	}

	@Test
	void testListByElectionEventUnknown() {
		final String unknownElectionEvent = RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet);
		final String json = repository.listByElectionEvent(unknownElectionEvent);
		final JsonArray array = JsonUtils.getJsonObject(json).getJsonArray(JsonConstants.RESULT);
		assertTrue(array.isEmpty());
	}

	@Test
	void testGetVerificationCardSetAlias() {
		final String alias = repository.getVerificationCardSetAlias(VERIFICATION_CARD_SET_ID);
		assertEquals("vcs_133", alias);
	}

	@Test
	void testGetVerificationCardSetAliasWithNullAndInvalidParameter() {
		assertThrows(NullPointerException.class, () -> repository.getVerificationCardSetAlias(null));
		assertThrows(FailedValidationException.class, () -> repository.getVerificationCardSetAlias(INVALID_VERIFICATION_CARD_SET_ID));
	}

	@Test
	void testGetNumberOfEligibleVoters() throws ResourceNotFoundException {
		final int numberOfEligibleVoters = repository.getNumberOfEligibleVoters(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID);
		assertEquals(NUMBER_OF_ELIGIBLE_VOTERS, numberOfEligibleVoters);
	}

	@Test
	void testGetNumberOfEligibleVotersWithInvalidParametersThrows() {
		assertThrows(FailedValidationException.class, () -> repository.getNumberOfEligibleVoters("", VERIFICATION_CARD_SET_ID));
		assertThrows(FailedValidationException.class, () -> repository.getNumberOfEligibleVoters(ELECTION_EVENT_ID, ""));
	}

	@Test
	void testFindAllVerificationCardSetIds() {
		final ImmutableList<String> verificationCardSetIds = repository.findAllVerificationCardSetIds(ELECTION_EVENT_ID);
		assertEquals(ImmutableList.of(VERIFICATION_CARD_SET_ID), verificationCardSetIds);
	}

	@Test
	void testFindAllVerificationCardSetIdsFailedValidation() {
		assertThrows(FailedValidationException.class, () -> repository.findAllVerificationCardSetIds("ELECTION_EVENT_ID"));
	}

}
