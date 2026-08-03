/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.ElectionEventContextPayloadGenerator;

@DisplayName("BallotBoxService")
class BallotBoxServiceTest {

	private static BallotBoxRepository ballotBoxRepository;
	private static VerificationCardSetService verificationCardSetService;
	private static BallotBoxStateService ballotBoxStateService;
	private static BallotBoxService ballotBoxService;

	private ImmutableList<VerificationCardSetContext> verificationCardSetContexts;

	@BeforeAll
	static void setUpAll() {
		final JsonMapper jsonMapper = DomainJsonMapper.getNewInstance();
		ballotBoxRepository = mock(BallotBoxRepository.class);
		final ElectionEventService electionEventService = mock(ElectionEventService.class);
		verificationCardSetService = mock(VerificationCardSetService.class);
		ballotBoxStateService = mock(BallotBoxStateService.class);
		ballotBoxService = new BallotBoxService(jsonMapper, ballotBoxRepository, electionEventService, verificationCardSetService,
				ballotBoxStateService);
	}

	@Nested
	@DisplayName("saveAllFromContexts with")
	class SaveAllFromContextsTest {

		@BeforeEach
		void setUp() {
			reset(ballotBoxRepository, verificationCardSetService, ballotBoxStateService);

			final ElectionEventContextPayload electionEventContextPayload = new ElectionEventContextPayloadGenerator().generate();
			final ElectionEventContext electionEventContext = electionEventContextPayload.getElectionEventContext();
			verificationCardSetContexts = electionEventContext.verificationCardSetContexts();
		}

		@Test
		@DisplayName("null parameters throw NullPointerException")
		void nullParams() {
			assertThrows(NullPointerException.class, () -> ballotBoxService.saveAllFromContexts(null));
		}

		@Test
		@DisplayName("valid contexts persist the ballot boxes and their states")
		void persistsBallotBoxesAndStates() {
			when(verificationCardSetService.getVerificationCardSetEntity(anyString())).thenReturn(mock(VerificationCardSetEntity.class));

			ballotBoxService.saveAllFromContexts(verificationCardSetContexts);

			verify(ballotBoxRepository).saveAll(any());
			verify(ballotBoxStateService).saveBallotBoxStates(any());
		}
	}
}
