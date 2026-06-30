/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration.setupvoting;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BALLOT_CASTING_KEY_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.validations.StartVotingKeyValidation.validate;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.evotinglibraries.domain.common.ExtendedAuthenticationFactor;

public record VoterInitialCodes(String voterIdentification,
								String votingCardId,
								String verificationCardId,
								String startVotingKey,
								ExtendedAuthenticationFactor extendedAuthenticationFactor,
								String ballotCastingKey) implements HashableList {

	private static final String DIGIT_OF_LENGTH = "^\\d{%s}$";

	public VoterInitialCodes {
		checkNotNull(voterIdentification);
		validateUUID(votingCardId);
		validateUUID(verificationCardId);
		checkNotNull(extendedAuthenticationFactor);
		checkNotNull(ballotCastingKey);
		checkArgument(!voterIdentification.isBlank(), "The voter identification must not be blank.");
		validate(startVotingKey);

		final int l_BCK = BALLOT_CASTING_KEY_LENGTH;
		checkArgument(ballotCastingKey.matches(String.format(DIGIT_OF_LENGTH, l_BCK)),
				"The ballot casting key should be a string of l_BCK decimal numbers. [l_BCK: %s]", l_BCK);
	}

	@Override
	public ImmutableList<Hashable> toHashableForm() {
		return ImmutableList.of(
				HashableString.from(voterIdentification),
				HashableString.from(votingCardId),
				HashableString.from(verificationCardId),
				HashableString.from(startVotingKey),
				extendedAuthenticationFactor,
				HashableString.from(ballotCastingKey)
		);
	}
}

