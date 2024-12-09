/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.votingserver.process.Constants.PATTERN_FORMATTER_DATE_TIME;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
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

	@Transactional // Required otherwise foreign entity is detached during the save operation.
	public void saveAllFromContext(final String electionEventId, final ImmutableList<VerificationCardSetContext> verificationCardSetContexts) {
		validateUUID(electionEventId);
		checkNotNull(verificationCardSetContexts);

		final ElectionEventEntity electionEventEntity = electionEventService.retrieveElectionEventEntity(electionEventId);

		final ImmutableList<VerificationCardSetEntity> verificationCardSetEntities = verificationCardSetContexts.stream()
				.map(verificationCardSetContext -> {
					final String verificationCardSetId = verificationCardSetContext.getVerificationCardSetId();
					final PrimesMappingTable primesMappingTable = verificationCardSetContext.getPrimesMappingTable();

					final ImmutableByteArray serializedPrimesMappingTable;
					try {
						serializedPrimesMappingTable = new ImmutableByteArray(objectMapper.writeValueAsBytes(primesMappingTable));
					} catch (final JsonProcessingException e) {
						throw new UncheckedIOException("Failed to serialize the primes mapping table.", e);
					}

					LOGGER.info(
							"Successfully created verification card set. [verificationCardSetId: {}, description: {}, isTest: {}, startTime: {}, finishTime: {}]",
							verificationCardSetId,
							verificationCardSetContext.getVerificationCardSetDescription(),
							verificationCardSetContext.isTestBallotBox(),
							verificationCardSetContext.getBallotBoxStartTime().format(PATTERN_FORMATTER_DATE_TIME),
							verificationCardSetContext.getBallotBoxFinishTime().format(PATTERN_FORMATTER_DATE_TIME));
					return new VerificationCardSetEntity.Builder()
							.setVerificationCardSetId(verificationCardSetId)
							.setElectionEventEntity(electionEventEntity)
							.setBallotBoxId(verificationCardSetContext.getBallotBoxId())
							.setGracePeriod(verificationCardSetContext.getGracePeriod())
							.setPrimesMappingTable(serializedPrimesMappingTable)
							.setBallotBoxStartTime(verificationCardSetContext.getBallotBoxStartTime())
							.setBallotBoxFinishTime(verificationCardSetContext.getBallotBoxFinishTime())
							.setTestBallotBox(verificationCardSetContext.isTestBallotBox())
							.setDomainsOfInfluence(verificationCardSetContext.getDomainsOfInfluence())
							.build();

				})
				.collect(toImmutableList());

		verificationCardSetRepository.saveAll(verificationCardSetEntities);
		LOGGER.info("Successfully saved verification card sets. [electionEventId: {}]", electionEventId);
	}

	public VerificationCardSetEntity getVerificationCardSetEntity(final String verificationCardSetId) {
		validateUUID(verificationCardSetId);

		return verificationCardSetRepository.findById(verificationCardSetId)
				.orElseThrow(() -> new IllegalStateException(
						String.format("Verification card set not found. [verificationCardSetId: %s]", verificationCardSetId)));
	}

	@Transactional // Required due to the lazy loading of entities.
	public PrimesMappingTable getPrimesMappingTable(final String verificationCardSetId) {
		validateUUID(verificationCardSetId);
		final VerificationCardSetEntity verificationCardSetEntity = getVerificationCardSetEntity(verificationCardSetId);

		final String electionEventId = verificationCardSetEntity.getElectionEventEntity().getElectionEventId();
		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);

		final ImmutableByteArray primesMappingTableBytes = verificationCardSetEntity.getPrimesMappingTable();
		final PrimesMappingTable primesMappingTable;
		try {
			primesMappingTable = objectMapper.reader()
					.withAttribute("group", encryptionGroup)
					.readValue(primesMappingTableBytes.elements(), PrimesMappingTable.class);
		} catch (final IOException e) {
			throw new UncheckedIOException(String.format("Failed to deserialize the primes mapping table. [electionEventId: %s]", electionEventId),
					e);
		}

		return primesMappingTable;
	}
}
