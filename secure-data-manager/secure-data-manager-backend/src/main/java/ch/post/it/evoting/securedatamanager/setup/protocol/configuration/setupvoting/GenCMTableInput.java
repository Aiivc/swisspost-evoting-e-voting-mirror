/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.hasNoDuplicates;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.domain.validations.Validations;

/**
 * Regroups the inputs of the GenCMTable algorithm.
 */
public record GenCMTableInput(List<String> verificationCardIds, GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedPreChoiceReturnCodes,
							  GroupVector<GqElement, GqGroup> preVoteCastReturnCodes) {

	/**
	 * @throws NullPointerException      if any of the fields is null or {@code verificationCardIds} contains any null value.
	 * @throws IllegalArgumentException  if
	 *                                   <ul>
	 *                                       <li>Any of the {@code verificationCardIds}, {@code encryptedPreChoiceReturnCodes} and {@code encryptedPreVoteCastReturnCodes} is empty.</li>
	 *                                       <li>The sizes of {@code verificationCardIds}, {@code encryptedPreChoiceReturnCodes} and {@code encryptedPreVoteCastReturnCodes} are not equal.</li>
	 *                                       <li>The GqGroup of {@code encryptedPreChoiceReturnCodes} and {@code encryptedPreVoteCastReturnCodes} are not equal.</li>
	 *                                   </ul>
	 * @throws FailedValidationException if the {@code verificationCardIds} values do not comply with the UUID format.
	 */
	public GenCMTableInput {
		verificationCardIds = checkNotNull(verificationCardIds).stream()
				.map(Validations::validateUUID)
				.toList();
		encryptedPreChoiceReturnCodes = GroupVector.from(checkNotNull(encryptedPreChoiceReturnCodes));
		preVoteCastReturnCodes = GroupVector.from(checkNotNull(preVoteCastReturnCodes));

		// Input size checks.
		final List<Integer> inputsSize = Arrays.asList(verificationCardIds.size(), encryptedPreChoiceReturnCodes.size(),
				preVoteCastReturnCodes.size());
		checkArgument(inputsSize.stream().allMatch(size -> size > 0), "All inputs must not be empty.");
		checkArgument(allEqual(inputsSize.stream(), Function.identity()), "All inputs sizes must be the same.");

		// Cross group checks.
		checkArgument(encryptedPreChoiceReturnCodes.getGroup().equals(preVoteCastReturnCodes.getGroup()),
				"All inputs must have the same Gq group.");

		// Ensure that all verificationCardIds are unique.
		checkArgument(hasNoDuplicates(verificationCardIds), "All verificationCardIds must be unique.");
	}

	@Override
	public List<String> verificationCardIds() {
		return List.copyOf(verificationCardIds);
	}

	@Override
	public GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedPreChoiceReturnCodes() {
		return GroupVector.from(encryptedPreChoiceReturnCodes);
	}

	@Override
	public GroupVector<GqElement, GqGroup> preVoteCastReturnCodes() {
		return GroupVector.from(preVoteCastReturnCodes);
	}

	public GqGroup getGroup() {
		return this.encryptedPreChoiceReturnCodes.getGroup();
	}

}
