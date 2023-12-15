/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.protocol.voting.sendvote;

import static ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants.NODE_IDS;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import com.google.common.base.Preconditions;

import ch.post.it.evoting.controlcomponent.domain.PartialChoiceReturnCodeAllowList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

/**
 * Regroups the context values needed by the CreateLCCShare<sub>j</sub> algorithm.
 *
 * @param encryptionGroup             the {@code GqGroup} with modulus p, cardinality q and generator g. Not null.
 * @param nodeId                      j, the CCR's index.
 * @param electionEventId             ee, the election event id. Not null and a valid UUID.
 * @param verificationCardSetId       vcs, the verification card set id. Not null and a valid UUID.
 * @param blankCorrectnessInformation &#964;&#770;, the list of blank correctness information. Not null, non-empty and size smaller than or equal to
 *                                    {@value
 *                                    ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants#MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS}.
 * @param pCCAllowList                L<sub>pCC</sub>, the partial Choice Return Codes allow list. Not null.
 */
public record CreateLCCShareContext(GqGroup encryptionGroup,
									int nodeId,
									String electionEventId,
									String verificationCardSetId,
									List<String> blankCorrectnessInformation,
									PartialChoiceReturnCodeAllowList pCCAllowList
) {

	/**
	 * @throws NullPointerException      if any of the fields is null or {@code blankCorrectnessInformation} contains any null.
	 * @throws FailedValidationException if {@code electionEventId} or {@code verificationCardSetId} is not a valid UUID.
	 * @throws IllegalArgumentException  if {@code blankCorrectnessInformation} is not in range [1,
	 *                                   {@value
	 *                                   ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants#MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS}].
	 */
	public CreateLCCShareContext(final GqGroup encryptionGroup, final int nodeId, final String electionEventId, final String verificationCardSetId,
			final List<String> blankCorrectnessInformation, final PartialChoiceReturnCodeAllowList pCCAllowList) {
		this.encryptionGroup = checkNotNull(encryptionGroup);
		this.electionEventId = validateUUID(electionEventId);
		this.verificationCardSetId = validateUUID(verificationCardSetId);
		this.pCCAllowList = checkNotNull(pCCAllowList);
		this.blankCorrectnessInformation = checkNotNull(blankCorrectnessInformation).stream()
				.map(Preconditions::checkNotNull)
				.toList();

		// Cross-checks
		checkArgument(NODE_IDS.contains(nodeId), "The node id must be part of the known node ids. [nodeId: %s]", nodeId);
		this.nodeId = nodeId;

		final int psi = blankCorrectnessInformation.size();
		checkArgument(1 <= psi && psi <= MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS,
				"The blank correctness information size must be in range [1, %s].", MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS);
	}

	@Override
	public List<String> blankCorrectnessInformation() {
		return List.copyOf(blankCorrectnessInformation);
	}

}
