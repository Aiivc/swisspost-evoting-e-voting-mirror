/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.evotinglibraries.domain.validations.StartVotingKeyValidation;
import ch.post.it.evoting.evotinglibraries.domain.validations.Validations;

public record GenCredDatInput(List<String> verificationCardIds, GroupVector<ZqElement, ZqGroup> verificationCardSecretKeys,
							  List<String> startVotingKeys) {

	public GenCredDatInput(final List<String> verificationCardIds, final GroupVector<ZqElement, ZqGroup> verificationCardSecretKeys,
			final List<String> startVotingKeys) {

		checkNotNull(verificationCardIds);
		checkNotNull(verificationCardSecretKeys);
		checkNotNull(startVotingKeys);

		final List<String> verificationCardIdsCopy = verificationCardIds.stream().map(Validations::validateUUID).toList();
		final List<String> startVotingKeysCopy = startVotingKeys.stream().map(StartVotingKeyValidation::validate).toList();

		checkArgument(!verificationCardIdsCopy.isEmpty(), "The vector of verification card ID must not be empty.");
		checkArgument(!verificationCardSecretKeys.isEmpty(), "The vector of verification card secret key must not be empty.");
		checkArgument(!startVotingKeysCopy.isEmpty(), "The start voting keys must not be empty.");

		final int N_E = verificationCardIdsCopy.size();
		checkArgument(N_E == verificationCardSecretKeys.size() && N_E == startVotingKeysCopy.size(),
				"All vectors must have the same size.");

		this.verificationCardIds = verificationCardIdsCopy;
		this.verificationCardSecretKeys = verificationCardSecretKeys;
		this.startVotingKeys = startVotingKeysCopy;
	}
}
