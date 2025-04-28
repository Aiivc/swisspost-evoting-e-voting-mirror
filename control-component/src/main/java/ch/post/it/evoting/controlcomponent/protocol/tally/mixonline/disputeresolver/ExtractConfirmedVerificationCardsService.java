/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.protocol.tally.mixonline.disputeresolver;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.domain.tally.disputeresolver.ExtractedConfirmedVerificationCard;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@Service
public class ExtractConfirmedVerificationCardsService {

	private final ExtractConfirmedVerificationCardsAlgorithm extractConfirmedVerificationCardsAlgorithm;

	public ExtractConfirmedVerificationCardsService(final ExtractConfirmedVerificationCardsAlgorithm extractConfirmedVerificationCardsAlgorithm) {
		this.extractConfirmedVerificationCardsAlgorithm = extractConfirmedVerificationCardsAlgorithm;
	}

	/**
	 * Call the ExtractConfirmedVerificationCards algorithm.
	 *
	 * @param electionEventId the election event id. Must be a valid UUID.
	 * @return the output of the ExtractConfirmedVerificationCards algorithm.
	 * @throws FailedValidationException if {@code electionEventId} is not a valid UUID.
	 * @throws NullPointerException      if {@code electionEventId} is null.
	 */
	public ImmutableMap<String, ImmutableList<ExtractedConfirmedVerificationCard>> extractConfirmedVerificationCards(final String electionEventId) {
		validateUUID(electionEventId);

		return extractConfirmedVerificationCardsAlgorithm.extractConfirmedVerificationCards(electionEventId);
	}

}
