/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import java.security.SignatureException;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableSet;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.ElectionEventContextPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.votingserver.process.votingcardmanagement.ElectionEventDto;

@Service
class ElectionEventContextServiceTest {

	private static ElectionEventContextService electionEventContextService;
	private static ElectionEventContextPayload electionEventContextPayload;
	private static ElectionEventContextRepository electionEventContextRepository;
	private static ElectionEventStateService electionEventStateService;

	@BeforeAll
	static void beforeAll() throws SignatureException {
		final ElectionEventContextPayloadGenerator electionEventContextPayloadGenerator = new ElectionEventContextPayloadGenerator();
		electionEventContextPayload = electionEventContextPayloadGenerator.generate();

		final ElectionEventContext electionEventContext = electionEventContextPayload.getElectionEventContext();
		final String electionEventId = electionEventContext.electionEventId();
		final ElectionEventEntity electionEventEntity = new ElectionEventEntity(electionEventId, electionEventContextPayload.getEncryptionGroup());

		final JsonMapper mapper = DomainJsonMapper.getNewInstance();

		final BallotBoxRepository ballotBoxRepository = mock(BallotBoxRepository.class);
		final VerificationCardSetRepository verificationCardSetRepository = mock(VerificationCardSetRepository.class);
		final ElectionEventService electionEventService = mock(ElectionEventService.class);
		electionEventContextRepository = mock(ElectionEventContextRepository.class);
		electionEventStateService = mock(ElectionEventStateService.class);
		final SignatureKeystore<Alias> signatureKeystore = mock(SignatureKeystore.class);
		final BallotBoxStateService ballotBoxStateService = mock(BallotBoxStateService.class);

		final VerificationCardSetService verificationCardSetService = spy(
				new VerificationCardSetService(electionEventService, verificationCardSetRepository));
		final BallotBoxService ballotBoxService = spy(
				new BallotBoxService(mapper, ballotBoxRepository, electionEventService, verificationCardSetService, ballotBoxStateService));

		when(electionEventService.retrieveElectionEventEntity(anyString())).thenReturn(electionEventEntity);
		when(electionEventContextRepository.save(any()))
				.thenReturn(new ElectionEventContextEntity(electionEventEntity, electionEventContext.startTime(), electionEventContext.finishTime(),
						electionEventContext.electionEventAlias(), electionEventContext.electionEventDescription(),
						electionEventContext.presentationGroups()));
		when(verificationCardSetRepository.findById(anyString())).thenReturn(genVerificationCardEntity(electionEventEntity));
		electionEventContextService = spy(new ElectionEventContextService(electionEventService, verificationCardSetService, ballotBoxService,
				electionEventContextRepository, electionEventStateService, signatureKeystore));

		doReturn(true).when(signatureKeystore).verifySignature(any(), any(), any(), any());
	}

	private static Optional<VerificationCardSetEntity> genVerificationCardEntity(final ElectionEventEntity electionEventEntity) {
		final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();
		return Optional.of(new VerificationCardSetEntity.Builder()
				.setVerificationCardSetId(uuidGenerator.generate())
				.setVerificationCardSetDescription("description")
				.setVerificationCardSetAlias("alias-123")
				.setElectionEventEntity(electionEventEntity)
				.setElectoralModelContext(ElectionEventContextPayloadGenerator.generateElectoralModelContext())
				.build());
	}

	@DisplayName("saveElectionEventContext with valid arguments does not throw")
	@Test
	void saveElectionEventContextWithValidArgumentsDoesNotThrow() {
		assertDoesNotThrow(() -> electionEventContextService.saveElectionEventContext(electionEventContextPayload));
	}

	@DisplayName("saveElectionEventContext with null argument throws a NullPointerException")
	@Test
	void saveElectionEventContextWithNullArgumentThrows() {
		assertThrows(NullPointerException.class, () -> electionEventContextService.saveElectionEventContext(null));
	}

	@DisplayName("retrieveConfiguredElections only returns configured election events")
	@Test
	void retrieveConfiguredElectionsOnlyReturnsConfiguredElectionEvents() {
		final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();
		final ElectionEventContext electionEventContext = electionEventContextPayload.getElectionEventContext();

		final String configuredElectionEventId = uuidGenerator.generate();
		final String initialElectionEventId = uuidGenerator.generate();

		final ElectionEventContextEntity configuredElectionEventContextEntity = spy(
				new ElectionEventContextEntity(new ElectionEventEntity(configuredElectionEventId, electionEventContextPayload.getEncryptionGroup()),
						electionEventContext.startTime(), electionEventContext.finishTime(), electionEventContext.electionEventAlias(),
						electionEventContext.electionEventDescription(), electionEventContext.presentationGroups()));
		doReturn(configuredElectionEventId).when(configuredElectionEventContextEntity).getElectionEventId();

		final ElectionEventContextEntity initialElectionEventContextEntity = spy(
				new ElectionEventContextEntity(new ElectionEventEntity(initialElectionEventId, electionEventContextPayload.getEncryptionGroup()),
						electionEventContext.startTime(), electionEventContext.finishTime(), electionEventContext.electionEventAlias(),
						electionEventContext.electionEventDescription(), electionEventContext.presentationGroups()));
		doReturn(initialElectionEventId).when(initialElectionEventContextEntity).getElectionEventId();

		when(electionEventContextRepository.findAll())
				.thenReturn(List.of(configuredElectionEventContextEntity, initialElectionEventContextEntity));
		when(electionEventStateService.getConfiguredElectionEventIds()).thenReturn(ImmutableSet.of(configuredElectionEventId));

		final ImmutableList<ElectionEventDto> electionEvents = electionEventContextService.retrieveConfiguredElections();

		assertEquals(1, electionEvents.size());
		assertEquals(configuredElectionEventId, electionEvents.get(0).electionEventId());
	}
}
