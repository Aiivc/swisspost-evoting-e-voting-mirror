/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process;

import static com.google.common.base.Preconditions.checkNotNull;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import java.time.LocalDateTime;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;

@Service
public class ElectionEventContextService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ElectionEventContextService.class);

	private final BallotBoxService ballotBoxService;
	private final ElectionEventService electionEventService;
	private final ElectionContextRepository electionContextRepository;
	private final VerificationCardSetService verificationCardSetService;

	public ElectionEventContextService(
			final BallotBoxService ballotBoxService,
			final ElectionEventService electionEventService,
			final ElectionContextRepository electionContextRepository,
			final VerificationCardSetService verificationCardSetService) {
		this.ballotBoxService = ballotBoxService;
		this.electionEventService = electionEventService;
		this.electionContextRepository = electionContextRepository;
		this.verificationCardSetService = verificationCardSetService;
	}

	@Transactional
	public void save(final ElectionEventContext electionEventContext) {
		checkNotNull(electionEventContext);

		// Save election event context entity.
		final String electionEventId = electionEventContext.electionEventId();
		final ElectionEventEntity electionEventEntity = electionEventService.getElectionEventEntity(electionEventId);
		final ElectionEventContextEntity electionEventContextEntity = new ElectionEventContextEntity.Builder()
				.setElectionEventEntity(electionEventEntity)
				.setElectionEventAlias(electionEventContext.electionEventAlias())
				.setElectionEventDescription(electionEventContext.electionEventDescription())
				.setStartTime(electionEventContext.startTime())
				.setFinishTime(electionEventContext.finishTime())
				.setMaxNumberOfVotingOptions(electionEventContext.maximumNumberOfVotingOptions())
				.setMaxNumberOfSelections(electionEventContext.maximumNumberOfSelections())
				.setMaxNumberOfWriteInsPlusOne(electionEventContext.maximumNumberOfWriteInsPlusOne())
				.setPresentationGroups(electionEventContext.presentationGroups())
				.build();
		electionContextRepository.save(electionEventContextEntity);
		LOGGER.info("Saved election context entity. [electionEventId: {}]", electionEventId);

		verificationCardSetService.saveFromContext(electionEventContext);
		LOGGER.info("Saved verification card set entities. [electionEventId: {}]", electionEventId);

		// Save ballot box entities.
		ballotBoxService.saveAllFromContexts(electionEventContext.verificationCardSetContexts());
		LOGGER.info("Saved ballot box entities. [electionEventId: {}]", electionEventId);
	}

	public ElectionEventContext getElectionEventContext(final String electionEventId) {
		validateUUID(electionEventId);

		final ElectionEventContextEntity electionEventContextEntity = getElectionContextEntity(electionEventId);

		final ImmutableList<VerificationCardSetContext> verificationCardSetContexts = Flux.fromIterable(
						verificationCardSetService.findAllByElectionEventId(
								electionEventId))
				.publishOn(Schedulers.boundedElastic())
				.map(verificationCardSetEntity -> {
					final String verificationCardSetId = verificationCardSetEntity.getVerificationCardSetId();
					final BallotBoxEntity ballotBoxEntity = ballotBoxService.getBallotBoxByVerificationCardSetId(verificationCardSetId);
					final PrimesMappingTable primesMappingTable = ballotBoxService.getPrimesMappingTableByVerificationCardSetId(
							verificationCardSetId);
					return new VerificationCardSetContext.Builder()
							.setVerificationCardSetId(verificationCardSetId)
							.setVerificationCardSetAlias(verificationCardSetEntity.getVerificationCardSetAlias())
							.setVerificationCardSetDescription(verificationCardSetEntity.getVerificationCardSetDescription())
							.setBallotBoxId(ballotBoxEntity.getBallotBoxId())
							.setBallotBoxStartTime(ballotBoxEntity.getBallotBoxStartTime())
							.setBallotBoxFinishTime(ballotBoxEntity.getBallotBoxFinishTime())
							.setTestBallotBox(ballotBoxEntity.isTestBallotBox())
							.setNumberOfEligibleVoters(ballotBoxEntity.getNumberOfEligibleVoters())
							.setGracePeriod(ballotBoxEntity.getGracePeriod())
							.setPrimesMappingTable(primesMappingTable)
							.setElectoralModelContext(verificationCardSetEntity.getElectoralModelContext())
							.build();
				})
				.collect(toImmutableList())
				.block();

		return new ElectionEventContext(electionEventId, electionEventContextEntity.getElectionEventAlias(),
				electionEventContextEntity.getElectionEventDescription(), verificationCardSetContexts, electionEventContextEntity.getStartTime(),
				electionEventContextEntity.getFinishTime(), electionEventContextEntity.getMaxNumberOfVotingOptions(),
				electionEventContextEntity.getMaxNumberOfSelections(), electionEventContextEntity.getMaxNumberOfWriteInsPlusOne(),
				electionEventContextEntity.getPresentationGroups());
	}

	public LocalDateTime getElectionEventStartTime(final String electionEventId) {
		validateUUID(electionEventId);

		return getElectionContextEntity(electionEventId).getStartTime();
	}

	public LocalDateTime getElectionEventFinishTime(final String electionEventId) {
		validateUUID(electionEventId);

		return getElectionContextEntity(electionEventId).getFinishTime();
	}

	private ElectionEventContextEntity getElectionContextEntity(final String electionEventId) {
		validateUUID(electionEventId);

		final Optional<ElectionEventContextEntity> electionContextEntity = electionContextRepository.findById(electionEventId);

		return electionContextEntity.orElseThrow(
				() -> new IllegalStateException(String.format("Election context entity not found. [electionEventId: %s]", electionEventId)));
	}
}
