/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.voting.sendvote;

import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import com.google.common.base.Preconditions;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

/**
 * Regroups the context values needed by the ExtractCRC algorithm.
 */
public record ExtractCRCContext(GqGroup encryptionGroup, String electionEventId, List<String> blankCorrectnessInformation) {

	/**
	 * @throws NullPointerException      if any of the fields is null or {@code blankCorrectnessInformation} contains any null.
	 * @throws FailedValidationException if {@code electionEventId} is invalid.
	 * @throws IllegalArgumentException  if {@code blankCorrectnessInformation} is not in range [1,
	 *                                   {@value
	 *                                   ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants#MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS}].
	 */
	public ExtractCRCContext {
		checkNotNull(encryptionGroup);
		validateUUID(electionEventId);

		blankCorrectnessInformation = checkNotNull(blankCorrectnessInformation).stream()
				.map(Preconditions::checkNotNull)
				.toList();

		final int psi = blankCorrectnessInformation.size();
		checkArgument(psi >= 1 && psi <= MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS,
				"The blank correctness information size must be in range [1, %s].", MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS);
	}

	@Override
	public List<String> blankCorrectnessInformation() {
		return List.copyOf(blankCorrectnessInformation);
	}

	public int getPsi() {
		return blankCorrectnessInformation().size();
	}

}
