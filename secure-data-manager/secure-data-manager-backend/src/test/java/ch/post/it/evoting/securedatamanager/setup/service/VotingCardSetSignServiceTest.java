/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import ch.post.it.evoting.securedatamanager.shared.domain.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.shared.repository.VotingCardSetRepository;
import ch.post.it.evoting.securedatamanager.shared.service.VotingCardSetServiceTestBase;
import ch.post.it.evoting.securedatamanager.shared.service.VotingCardSetServiceTestSpringConfig;

@ExtendWith(MockitoExtension.class)
@SpringJUnitConfig(VotingCardSetServiceTestSpringConfig.class)
class VotingCardSetSignServiceTest extends VotingCardSetServiceTestBase {

	private static final String ELECTION_EVENT_ID = "A3D790FD1AC543F9B0A05CA79A20C9E2";
	@Autowired
	private VotingCardSetSignService votingCardSetSignService;

	@Autowired
	private VotingCardSetRepository votingCardSetRepositoryMock;

	@BeforeEach
	void setup() {
		Mockito.reset(votingCardSetRepositoryMock);
	}

	@Test
	void signReturnsFalseWhenTheRequestedSetIsAlreadySigned() {
		assertDoesNotThrow(() -> votingCardSetSignService.sign(ELECTION_EVENT_ID));
	}

	@Test
	void sign() throws ResourceNotFoundException {
		setStatusForVotingCardSetFromRepository("GENERATED", votingCardSetRepositoryMock);

		assertDoesNotThrow(() -> votingCardSetSignService.sign(ELECTION_EVENT_ID));
	}
}
