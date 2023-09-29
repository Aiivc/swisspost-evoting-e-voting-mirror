/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.domain.configuration.SetupComponentVoterAuthenticationData;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;

@DisplayName("VoterAuthenticationDataConverter calling")
class VoterAuthenticationDataConverterTest {

	private static final Random RANDOM = RandomFactory.createRandom();
	private static final VoterAuthenticationDataConverter converter = new VoterAuthenticationDataConverter(DomainObjectMapper.getNewInstance());

	private SetupComponentVoterAuthenticationData voterAuthenticationData;

	@BeforeEach
	void setup() {
		final String electionEventId = RANDOM.genRandomBase16String(ID_LENGTH);
		final String verificationCardSetId = RANDOM.genRandomBase16String(ID_LENGTH);
		final String votingCardSetId = RANDOM.genRandomBase16String(ID_LENGTH);
		final String ballotBoxId = RANDOM.genRandomBase16String(ID_LENGTH);
		final String ballotId = RANDOM.genRandomBase16String(ID_LENGTH);
		final String verificationCardId = RANDOM.genRandomBase16String(ID_LENGTH);
		final String votingCardId = RANDOM.genRandomBase16String(ID_LENGTH);
		final String credentialId = RANDOM.genRandomBase16String(ID_LENGTH);
		final String baseAuthenticationChallenge = RANDOM.genRandomBase64String(44);
		voterAuthenticationData = new SetupComponentVoterAuthenticationData(electionEventId, verificationCardSetId, votingCardSetId, ballotBoxId,
				ballotId, verificationCardId, votingCardId, credentialId, baseAuthenticationChallenge);
	}

	@Test
	@DisplayName("convert with null argument throws")
	void convertWithNullArgumentThrows() {
		assertThrows(NullPointerException.class, () -> converter.convertToDatabaseColumn(null));
		assertThrows(NullPointerException.class, () -> converter.convertToEntityAttribute(null));
	}

	@RepeatedTest(10)
	@DisplayName("convertToDatabaseColumn then convertToEntityAttribute gives original data")
	void cycle() {
		final byte[] databaseColumnBytes = converter.convertToDatabaseColumn(voterAuthenticationData);
		final SetupComponentVoterAuthenticationData cycledVoterAuthenticationData = converter.convertToEntityAttribute(databaseColumnBytes);
		assertEquals(voterAuthenticationData, cycledVoterAuthenticationData);
	}
}
