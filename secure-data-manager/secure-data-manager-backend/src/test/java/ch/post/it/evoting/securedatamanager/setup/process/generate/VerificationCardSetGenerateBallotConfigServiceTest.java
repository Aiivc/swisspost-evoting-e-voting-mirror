/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.generate;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.domain.tally.BallotBoxStatus;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.shared.VerificationCardSetServiceTestSpringConfig;
import ch.post.it.evoting.securedatamanager.shared.process.BallotBoxService;
import ch.post.it.evoting.securedatamanager.shared.process.VerificationCardSetRepository;

@ExtendWith(MockitoExtension.class)
@SpringJUnitConfig(VerificationCardSetServiceTestSpringConfig.class)
class VerificationCardSetGenerateBallotConfigServiceTest {

	private static final Random RANDOM = RandomFactory.createRandom();
	private static final Base16Alphabet BASE_16_ALPHABET = Base16Alphabet.getInstance();
	private static final String ELECTION_EVENT_ID = RANDOM.genRandomString(ID_LENGTH, BASE_16_ALPHABET);
	private static final String VERIFICATION_CARD_SET_ID = RANDOM.genRandomString(ID_LENGTH, BASE_16_ALPHABET);
	private static final String BALLOT_BOX_ID = RANDOM.genRandomString(ID_LENGTH, BASE_16_ALPHABET);

	@Autowired
	private BallotBoxService ballotBoxService;

	@Autowired
	private VerificationCardSetRepository verificationCardSetRepository;

	@Autowired
	private VerificationCardSetBallotBoxService verificationCardSetBallotBoxService;

	static Stream<Arguments> invalidParameters() {
		return Stream.of(
				Arguments.of("", VERIFICATION_CARD_SET_ID),
				Arguments.of(ELECTION_EVENT_ID, "")
		);
	}

	@ParameterizedTest
	@MethodSource("invalidParameters")
	void generateWithInvalidParametersThrows(final String electionEventId, final String verificationCardSetId) {
		assertThrows(FailedValidationException.class,
				() -> verificationCardSetBallotBoxService.updateBallotBox(electionEventId, verificationCardSetId));
	}

	static Stream<Arguments> nullParameters() {
		return Stream.of(
				Arguments.of(null, VERIFICATION_CARD_SET_ID),
				Arguments.of(ELECTION_EVENT_ID, null)
		);
	}

	@ParameterizedTest
	@MethodSource("nullParameters")
	void generateWithNullParametersThrows(final String electionEventId, final String verificationCardSetId) {
		assertThrows(NullPointerException.class, () -> verificationCardSetBallotBoxService.updateBallotBox(electionEventId, verificationCardSetId));
	}

	@Test
	void generateWhenBallotBoxIdIsEmptyFails() {
		when(verificationCardSetRepository.getBallotBoxId(VERIFICATION_CARD_SET_ID)).thenReturn("");

		assertThrows(IllegalStateException.class,
				() -> verificationCardSetBallotBoxService.updateBallotBox(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID));
	}

	@Test
	void generateSuccessful() {
		when(verificationCardSetRepository.getBallotBoxId(VERIFICATION_CARD_SET_ID)).thenReturn(BALLOT_BOX_ID);
		when(ballotBoxService.hasStatus(BALLOT_BOX_ID, BallotBoxStatus.LOCKED)).thenReturn(true);

		assertDoesNotThrow(() -> verificationCardSetBallotBoxService.updateBallotBox(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID));
	}
}
