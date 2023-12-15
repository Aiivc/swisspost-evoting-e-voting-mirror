/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.shared.domain.InvalidStatusTransitionException;
import ch.post.it.evoting.securedatamanager.shared.domain.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.shared.repository.VotingCardSetRepository;
import ch.post.it.evoting.securedatamanager.shared.service.IdleStatusService;
import ch.post.it.evoting.securedatamanager.shared.service.VotingCardSetServiceTestBase;
import ch.post.it.evoting.securedatamanager.shared.service.VotingCardSetServiceTestSpringConfig;

@ExtendWith(MockitoExtension.class)
@SpringJUnitConfig(VotingCardSetServiceTestSpringConfig.class)
class VotingCardSetGenerateServiceTest extends VotingCardSetServiceTestBase {

	private static final String ELECTION_EVENT_ID = "A3D790FD1AC543F9B0A05CA79A20C9E2";

	@Autowired
	private IdleStatusService idleStatusService;

	@Autowired
	private VotingCardSetRepository votingCardSetRepository;

	@Autowired
	private VotingCardSetGenerateService votingCardSetGenerateService;

	@MockBean
	private VotingCardSetGenerateBallotService votingCardSetGenerateBallotService;

	static Stream<Arguments> invalidParameters() {
		return Stream.of(
				Arguments.of("", VOTING_CARD_SET_ID),
				Arguments.of(ELECTION_EVENT_ID, "")
		);
	}

	@ParameterizedTest
	@MethodSource("invalidParameters")
	void generateWithInvalidParametersThrows(final String electionEventId, final String votingCardSetId) {
		when(idleStatusService.getIdLock(votingCardSetId)).thenReturn(true);
		assertThrows(FailedValidationException.class, () -> votingCardSetGenerateService.generate(electionEventId, votingCardSetId));
	}

	static Stream<Arguments> nullParameters() {
		return Stream.of(
				Arguments.of(null, VOTING_CARD_SET_ID),
				Arguments.of(ELECTION_EVENT_ID, null)
		);
	}

	@ParameterizedTest
	@MethodSource("nullParameters")
	void generateWithNullParametersThrows(final String electionEventId, final String votingCardSetId) {
		when(idleStatusService.getIdLock(votingCardSetId)).thenReturn(true);
		assertThrows(NullPointerException.class, () -> votingCardSetGenerateService.generate(electionEventId, votingCardSetId));
	}

	@Test
	void generateWithUnsuccessfulBallotGenerationFails() throws ResourceNotFoundException, InvalidStatusTransitionException {
		when(idleStatusService.getIdLock(anyString())).thenReturn(true);
		setStatusForVotingCardSetFromRepository("VCS_DOWNLOADED", votingCardSetRepository);
		when(votingCardSetGenerateBallotService.generate(ELECTION_EVENT_ID, VOTING_CARD_SET_ID)).thenReturn(false);

		assertFalse(votingCardSetGenerateService.generate(ELECTION_EVENT_ID, VOTING_CARD_SET_ID));
	}

	@Test
	void generateWithUnsuccessfulVotingCardSetDataGenerationFails() throws ResourceNotFoundException, InvalidStatusTransitionException {
		when(idleStatusService.getIdLock(anyString())).thenReturn(true);
		setStatusForVotingCardSetFromRepository("VCS_DOWNLOADED", votingCardSetRepository);
		when(votingCardSetGenerateBallotService.generate(ELECTION_EVENT_ID, VOTING_CARD_SET_ID)).thenReturn(false);

		assertFalse(votingCardSetGenerateService.generate(ELECTION_EVENT_ID, VOTING_CARD_SET_ID));
	}

	@Test
	void generateWithInvalidStatusTransitionFails() throws ResourceNotFoundException {
		when(idleStatusService.getIdLock(anyString())).thenReturn(true);

		setStatusForVotingCardSetFromRepository("COMPUTED", votingCardSetRepository);

		assertThrows(InvalidStatusTransitionException.class, () -> votingCardSetGenerateService.generate(ELECTION_EVENT_ID, VOTING_CARD_SET_ID));
	}

	@Test
	void generateWhenGenerationAlreadyStartedSuccess() throws ResourceNotFoundException, InvalidStatusTransitionException {
		when(idleStatusService.getIdLock(anyString())).thenReturn(false);

		assertTrue(votingCardSetGenerateService.generate(ELECTION_EVENT_ID, VOTING_CARD_SET_ID));
	}
}