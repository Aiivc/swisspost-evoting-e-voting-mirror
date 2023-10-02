/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.UncheckedIOException;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;

@Service
public class VerificationCardSetService {

	private static final Logger LOGGER = LoggerFactory.getLogger(VerificationCardSetService.class);

	private final ObjectMapper objectMapper;
	private final ElectionEventService electionEventService;
	private final VerificationCardSetRepository verificationCardSetRepository;

	public VerificationCardSetService(
			final ObjectMapper objectMapper,
			final ElectionEventService electionEventService,
			final VerificationCardSetRepository verificationCardSetRepository) {
		this.objectMapper = objectMapper;
		this.electionEventService = electionEventService;
		this.verificationCardSetRepository = verificationCardSetRepository;
	}

	@Transactional
	public void saveAllFromContext(final String electionEventId, final List<VerificationCardSetContext> verificationCardSetContexts) {
		validateUUID(electionEventId);
		checkNotNull(verificationCardSetContexts);

		final ElectionEventEntity electionEventEntity = electionEventService.retrieveElectionEventEntity(electionEventId);

		final List<VerificationCardSetEntity> verificationCardSetEntities = verificationCardSetContexts.stream()
				.map(verificationCardSetContext -> {
					final String verificationCardSetId = verificationCardSetContext.verificationCardSetId();
					final PrimesMappingTable primesMappingTable = verificationCardSetContext.primesMappingTable();

					final byte[] listOfWriteInOptionsBytes = serialize(electionEventId, verificationCardSetId,
							verificationCardSetContext.listOfWriteInOptions(),
							"list of write in options");

					return new VerificationCardSetEntity.Builder()
							.setVerificationCardSetId(verificationCardSetId)
							.setElectionEventEntity(electionEventEntity)
							.setBallotBoxId(verificationCardSetContext.ballotBoxId())
							.setGracePeriod(verificationCardSetContext.gracePeriod())
							.setPrimesMappingTable(primesMappingTable)
							.setCiSelections(verificationCardSetContext.ciSelections())
							.setListOfWriteInOptions(listOfWriteInOptionsBytes)
							.setBallotBoxStartTime(verificationCardSetContext.ballotBoxStartTime())
							.setBallotBoxFinishTime(verificationCardSetContext.ballotBoxFinishTime())
							.setTestBallotBox(verificationCardSetContext.testBallotBox()).build();

				})
				.toList();

		verificationCardSetRepository.saveAll(verificationCardSetEntities);
		LOGGER.info("Successfully saved verification card sets. [electionEventId: {}]", electionEventId);
	}

	private <T> byte[] serialize(final String electionEventId, final String verificationCardSetId, final T object, final String objectDescription) {
		try {
			return objectMapper.writeValueAsBytes(object);
		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException(
					String.format("Failed to serialize %s. [electionEventId: %s, verificationCardSetId: %s]", objectDescription,
							electionEventId, verificationCardSetId), e);
		}
	}

	@Transactional
	public VerificationCardSetEntity getVerificationCardSetEntity(final String verificationCardSetId) {
		validateUUID(verificationCardSetId);

		return verificationCardSetRepository.findById(verificationCardSetId)
				.orElseThrow(() -> new IllegalStateException(
						String.format("Verification card set not found. [verificationCardSetId: %s]", verificationCardSetId)));
	}

}
