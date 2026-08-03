/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process.tally.disputeresolver;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.hasNoDuplicates;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.controlcomponent.commandmessaging.CommandId;
import ch.post.it.evoting.controlcomponent.commandmessaging.Context;
import ch.post.it.evoting.controlcomponent.process.BallotBoxEntity;
import ch.post.it.evoting.controlcomponent.process.BallotBoxService;
import ch.post.it.evoting.controlcomponent.process.tally.mixdecrypt.MixnetInitialCiphertextsEntity;
import ch.post.it.evoting.controlcomponent.process.tally.mixdecrypt.MixnetInitialCiphertextsRepository;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.domain.ContextIdExtractor;
import ch.post.it.evoting.domain.tally.GetMixnetInitialCiphertextsRequestPayload;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.domain.validations.Validations;

/**
 * Capable of deleting the immutable mix net initial ciphertexts. This service is reserved exceptionally for the dispute resolution process: this bean
 * only exists under the {@code dispute-resolution} profile, so that outside of it the mix net initial ciphertexts cannot be silently discarded and
 * recomputed.
 */
@Service
@Profile("dispute-resolution")
public class DisputeResolverMixnetInitialCiphertextsService {

	private static final Logger LOGGER = LoggerFactory.getLogger(DisputeResolverMixnetInitialCiphertextsService.class);

	private final int nodeId;
	private final BallotBoxService ballotBoxService;
	private final DisputeResolverCommandService disputeResolverCommandService;
	private final MixnetInitialCiphertextsRepository mixnetInitialCiphertextsRepository;

	public DisputeResolverMixnetInitialCiphertextsService(
			@Value("${nodeID}")
			final int nodeId,
			final BallotBoxService ballotBoxService,
			final DisputeResolverCommandService disputeResolverCommandService,
			final MixnetInitialCiphertextsRepository mixnetInitialCiphertextsRepository) {
		this.nodeId = nodeId;
		this.ballotBoxService = ballotBoxService;
		this.disputeResolverCommandService = disputeResolverCommandService;
		this.mixnetInitialCiphertextsRepository = mixnetInitialCiphertextsRepository;
	}

	/**
	 * Deletes the exactly-once commands and the mix net initial ciphertexts stored for the given verification card set ids, so that the mix can be
	 * re-run on the resolved list of confirmed votes.
	 *
	 * @param electionEventId        the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetIds the verification card set ids whose mix net initial ciphertexts must be deleted. Must be non-null.
	 * @throws NullPointerException      if {@code electionEventId} or {@code verificationCardSetIds} is null.
	 * @throws FailedValidationException if any of the verification card set ids is not a valid UUID.
	 * @throws IllegalArgumentException  if there are duplicates in the list of verification card set ids.
	 * @throws IllegalStateException     if the number of mix net initial ciphertexts to delete does not match the number of deleted commands.
	 */
	@Transactional // Deletes the exactly-once commands and mix net initial ciphertexts atomically, rolling all back on any failure.
	public void deleteByElectionEventIdAndVerificationCardSetIds(final String electionEventId, final ImmutableList<String> verificationCardSetIds) {
		validateUUID(electionEventId);

		checkNotNull(verificationCardSetIds);
		verificationCardSetIds.forEach(Validations::validateUUID);
		checkArgument(hasNoDuplicates(verificationCardSetIds),
				"The verification card set id list must not have duplicates. [verificationCardSetIds : %s]",
				String.join(",", verificationCardSetIds));

		final ImmutableList<String> ballotBoxIds = verificationCardSetIds.stream()
				.map(ballotBoxService::getBallotBoxByVerificationCardSetId)
				.filter(ballotBoxEntity -> {
					final boolean isMixed = ballotBoxEntity.isMixed();
					if (isMixed) {
						LOGGER.info(
								"Ballot box is already mixed. Skipping deletion of exactly-once commands and mix net initial ciphertexts. [electionEventId: {}, ballotBoxId: {}]",
								electionEventId, ballotBoxEntity.getBallotBoxId());
					}
					return !isMixed;
				})
				.map(BallotBoxEntity::getBallotBoxId)
				.collect(toImmutableList());

		final String ballotBoxIdsString = String.join(", ", ballotBoxIds);

		LOGGER.info("Deleting exactly-once commands and mix net initial ciphertexts... [electionEventId: {}, ballotBoxIds: {}]",
				electionEventId, ballotBoxIdsString);

		// Delete related exactly-once commands.
		int deletedCommands = 0;
		for (final String ballotBoxId : ballotBoxIds) {
			final String contextId = ContextIdExtractor.extract(new GetMixnetInitialCiphertextsRequestPayload(electionEventId, ballotBoxId));
			final CommandId getMixnetInitialCiphertextsCommandId = CommandId.builder()
					.contextId(contextId)
					.context(Context.MIXING_TALLY_GET_MIXNET_INITIAL_CIPHERTEXTS.toString())
					.nodeId(nodeId)
					.build();

			final boolean isCommandDeleted = disputeResolverCommandService.deleteSemanticallyIdenticalCommand(getMixnetInitialCiphertextsCommandId);
			if (isCommandDeleted) {
				deletedCommands++;
				LOGGER.info("Deleted semantically identical exactly-once command. [electionEventId: {}, ballotBoxId: {}]", electionEventId,
						ballotBoxId);
			} else {
				LOGGER.info("No semantically identical exactly-once command found to delete. [electionEventId: {}, ballotBoxId: {}]", electionEventId,
						ballotBoxId);
			}
		}

		// Delete related mixnet initial ciphertexts.
		final ImmutableList<MixnetInitialCiphertextsEntity> mixnetInitialCiphertextsEntities = ImmutableList.from(
				mixnetInitialCiphertextsRepository.findAllById(ballotBoxIds));

		checkState(mixnetInitialCiphertextsEntities.size() == deletedCommands,
				"There must be exactly one mix net initial ciphertexts entity for each deleted command. [mixnetInitialCiphertextsEntitiesSize: %s, deletedCommands: %s]",
				mixnetInitialCiphertextsEntities.size(), deletedCommands);

		if (mixnetInitialCiphertextsEntities.isEmpty()) {
			LOGGER.info("No mix net initial ciphertexts found to delete. [ballotBoxIds: {}]", ballotBoxIdsString);
			return;
		}

		mixnetInitialCiphertextsRepository.deleteAll(mixnetInitialCiphertextsEntities);

		final String deletedMixnetInitialCiphertextsBallotBoxIdsString = mixnetInitialCiphertextsEntities.stream()
				.map(MixnetInitialCiphertextsEntity::getBallotBoxId)
				.collect(Collectors.joining(", "));
		LOGGER.info("Deleted mix net initial ciphertexts. [ballotBoxIds: {}]", deletedMixnetInitialCiphertextsBallotBoxIdsString);
	}
}
