/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.protocol.tally.mixonline;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@Service
public class ExtractBallotBoxesService {

	private final ExtractBallotBoxesAlgorithm extractBallotBoxesAlgorithm;

	public ExtractBallotBoxesService(final ExtractBallotBoxesAlgorithm extractBallotBoxesAlgorithm) {
		this.extractBallotBoxesAlgorithm = extractBallotBoxesAlgorithm;
	}

	/**
	 * Call the extractBallotBoxes algorithm.
	 *
	 * @param electionEventId the election event id. Must be a valid UUID.
	 * @return the output of the extractBallotBoxes algorithm.
	 * @throws FailedValidationException if {@code electionEventId} is not a valid UUID.
	 * @throws NullPointerException      if {@code electionEventId} is null.
	 */
	public ExtractBallotBoxesOutput extractBallotBoxes(final String electionEventId) {
		validateUUID(electionEventId);

		return extractBallotBoxesAlgorithm.extractBallotBoxes(electionEventId);
	}

}
