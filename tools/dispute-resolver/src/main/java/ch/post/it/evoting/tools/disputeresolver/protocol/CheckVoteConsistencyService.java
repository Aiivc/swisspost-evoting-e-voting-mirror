/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.disputeresolver.protocol;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.domain.tally.disputeresolver.ControlComponentExtractedVerificationCardsPayload;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;
import ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent.ExtractedVerificationCard;

@Service
public class CheckVoteConsistencyService {

	private static final Logger LOGGER = LoggerFactory.getLogger(CheckVoteConsistencyService.class);

	private final CheckVoteConsistencyAlgorithm checkVoteConsistencyAlgorithm;

	public CheckVoteConsistencyService(final CheckVoteConsistencyAlgorithm checkVoteConsistencyAlgorithm) {
		this.checkVoteConsistencyAlgorithm = checkVoteConsistencyAlgorithm;
	}

	/**
	 * Invokes the CheckVoteConsistency algorithm.
	 *
	 * @param payloads the list of {@link ControlComponentExtractedVerificationCardsPayload}. Must be non-null.
	 * @throws NullPointerException     if {@code payloads} is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                   	<li>The number of payloads differs from the number of node ids.</li>
	 *                                   	<li>The payloads have different encryption groups.</li>
	 *                                   	<li>The payloads have different election event ids.</li>
	 *                                  </ul>
	 */
	public boolean checkVoteConsistency(final ImmutableList<ControlComponentExtractedVerificationCardsPayload> payloads) {
		checkArgument(checkNotNull(payloads).size() == ControlComponentNode.ids().size(),
				"There must be as many ControlComponentExtractedVerificationCards payloads as node ids.");
		checkArgument(allEqual(payloads.stream(),
						ControlComponentExtractedVerificationCardsPayload::getEncryptionGroup),
				"All payloads must have the same encryption group.");
		checkArgument(allEqual(payloads.stream(),
						ControlComponentExtractedVerificationCardsPayload::getElectionEventId),
				"All payloads must have the same election event id.");

		final ImmutableList<ImmutableList<ExtractedVerificationCard>> extractedVerificationCards = payloads.stream()
				.map(ControlComponentExtractedVerificationCardsPayload::getExtractedVerificationCards)
				.collect(toImmutableList());

		LOGGER.debug("Performing checkVoteConsistency algorithm... [electionEventId: {}]", payloads.getFirst().getElectionEventId());

		return checkVoteConsistencyAlgorithm.checkVoteConsistency(extractedVerificationCards);
	}
}
