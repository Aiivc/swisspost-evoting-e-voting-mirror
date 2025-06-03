/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.disputeresolver.protocol;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableSet.toImmutableSet;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.domain.tally.disputeresolver.ControlComponentExtractedVerificationCardsPayload;
import ch.post.it.evoting.domain.tally.disputeresolver.ResolvedConfirmedVote;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;
import ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent.ExtractedElectionEvent;
import ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent.ExtractedVerificationCard;
import ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent.ExtractedVerificationCardSet;

@Service
public class CheckVoteConfirmationConsistencyService {

	private static final Logger LOGGER = LoggerFactory.getLogger(CheckVoteConfirmationConsistencyService.class);

	private final CheckVoteConfirmationConsistencyAlgorithm checkVoteConfirmationConsistencyAlgorithm;

	public CheckVoteConfirmationConsistencyService(final CheckVoteConfirmationConsistencyAlgorithm checkVoteConfirmationConsistencyAlgorithm) {
		this.checkVoteConfirmationConsistencyAlgorithm = checkVoteConfirmationConsistencyAlgorithm;
	}

	/**
	 * Invokes the CheckVoteConfirmationConsistency algorithm.
	 *
	 * @param extractedElectionEvent the {@link ExtractedElectionEvent}. Must be non-null.
	 * @param payloads               the list of {@link ControlComponentExtractedVerificationCardsPayload}, already checked by
	 *                               {@link CheckVoteConsistencyAlgorithm}. Must be non-null.
	 * @throws NullPointerException     if any parameter is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                   	<li>The number of payloads differs from the number of node ids.</li>
	 *                                   	<li>The payloads have different encryption group than the extracted election event.</li>
	 *                                   	<li>The payloads have different election event id than the extracted election event.</li>
	 *                                   	<li>The payloads contain unknown verification card set ids.</li>
	 *                                  </ul>
	 */
	public ImmutableList<ResolvedConfirmedVote> checkVoteConfirmationConsistency(final ExtractedElectionEvent extractedElectionEvent,
			final ImmutableList<ControlComponentExtractedVerificationCardsPayload> payloads) {
		checkNotNull(extractedElectionEvent);
		checkArgument(checkNotNull(payloads).size() == ControlComponentNode.ids().size(),
				"There must be as many ControlComponentExtractedVerificationCards payloads as node ids.");

		final ControlComponentExtractedVerificationCardsPayload controlComponentExtractedVerificationCardsPayload = payloads.getFirst();
		checkArgument(controlComponentExtractedVerificationCardsPayload.getEncryptionGroup().equals(extractedElectionEvent.encryptionGroup()),
				"The ControlComponentExtractedVerificationCards payloads must have the same encryption group as the extracted election event.");
		checkArgument(controlComponentExtractedVerificationCardsPayload.getElectionEventId().equals(extractedElectionEvent.electionEventId()),
				"The ControlComponentExtractedVerificationCards payloads must have the same election event id as the extracted election event.");
		checkArgument(
				extractedElectionEvent.extractedVerificationCardSets().stream()
						.map(ExtractedVerificationCardSet::verificationCardSetId)
						.collect(toImmutableSet())
						.containsAll(
								controlComponentExtractedVerificationCardsPayload.getExtractedVerificationCards().stream()
										.map(ExtractedVerificationCard::verificationCardSetId)
										.collect(toImmutableSet())),
				"All verification card set ids in the ControlComponentExtractedVerificationCards payloads must be in the extracted election event."
		);

		final ImmutableList<ImmutableList<ExtractedVerificationCard>> extractedVerificationCards = payloads.stream()
				.map(ControlComponentExtractedVerificationCardsPayload::getExtractedVerificationCards)
				.collect(toImmutableList());

		LOGGER.debug("Performing checkVoteConfirmationConsistency algorithm... [electionEventId: {}]", payloads.getFirst().getElectionEventId());

		return checkVoteConfirmationConsistencyAlgorithm.checkVoteConfirmationConsistency(extractedElectionEvent, extractedVerificationCards);
	}
}
