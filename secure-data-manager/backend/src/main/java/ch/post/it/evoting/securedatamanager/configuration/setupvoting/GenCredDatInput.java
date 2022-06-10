/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;
import java.util.regex.Pattern;

import com.google.common.base.Preconditions;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.securedatamanager.commons.Constants;

public record GenCredDatInput(List<String> verificationCardIds, GroupVector<ZqElement, ZqGroup> verificationCardSecretKeys,
							  List<String> startVotingKeys) {

	public GenCredDatInput(final List<String> verificationCardIds, final GroupVector<ZqElement, ZqGroup> verificationCardSecretKeys,
			final List<String> startVotingKeys) {
		final int l_SVK = Constants.SVK_LENGTH;

		checkNotNull(verificationCardIds);
		checkNotNull(verificationCardSecretKeys);
		checkNotNull(startVotingKeys);

		final List<String> verificationCardIdsCopy = List.copyOf(verificationCardIds);
		final List<String> startVotingKeysCopy = List.copyOf(startVotingKeys);

		verificationCardIdsCopy.forEach(UUIDValidations::validateUUID);
		startVotingKeysCopy.forEach(GenCredDatInput::validateSVK);

		checkArgument(!verificationCardIdsCopy.isEmpty(), "The vector of verification card ID must not be empty.");
		checkArgument(!verificationCardSecretKeys.isEmpty(), "The vector of verification card secret key must not be empty.");
		checkArgument(!startVotingKeysCopy.isEmpty(), "The start voting keys must not be empty.");
		checkArgument(startVotingKeysCopy.stream().allMatch(vc -> vc.length() == l_SVK),
				"The elements of the start voting keys must have the correct size.");

		final int N_E = verificationCardIdsCopy.size();
		checkArgument(N_E == verificationCardSecretKeys.size() && N_E == startVotingKeysCopy.size(),
				"All vectors must have the same size.");

		this.verificationCardIds = verificationCardIdsCopy;
		this.verificationCardSecretKeys = verificationCardSecretKeys;
		this.startVotingKeys = startVotingKeysCopy;
	}

	static final int SVK_LENGTH = Constants.SVK_LENGTH;
	static final String SVK_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567".toLowerCase();
	private static final String SVK_REGEX = String.format("^[%s]{%d}$", SVK_ALPHABET, SVK_LENGTH);
	private static final Pattern SVK_PATTERN;

	private static String validateSVK(String toValidate) {
		Preconditions.checkNotNull(toValidate);
		if (!SVK_PATTERN.matcher(toValidate).matches()) {
			throw new FailedValidationException(
					String.format("The given string does not comply with the required UUID format. [string: %s, format: %s].", toValidate,
							SVK_REGEX));
		} else {
			return toValidate;
		}
	}

	static {
		SVK_PATTERN = Pattern.compile(SVK_REGEX);
	}

}
