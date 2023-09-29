/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.sdmsetup.configuration.setupvoting;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.SVK_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.validations.ExtendedAuthenticationFactorValidation.validate;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateBase32NoPadAlphabet;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import com.google.common.base.Preconditions;

/**
 * @param startVotingKeys                    SVK, the vector of start voting keys. Must be non-null and must contain N<sub>E</sub> valid Base32
 *                                           strings of size l<sub>SVK</sub>.
 * @param extendedAuthenticationFactors      EA, the vector of extended authentication factors. Must be non-null and must contain N<sub>E</sub> digit
 *                                           sequences of size l<sub>EA</sub>.
 * @param extendedAuthenticationFactorLength l<sub>EA</sub>, character length of the extended authentication factor. Must be part of the possible
 *                                           extended authentication factor character lengths.
 */
public record GetVoterAuthenticationDataInput(List<String> startVotingKeys, List<String> extendedAuthenticationFactors,
											  int extendedAuthenticationFactorLength) {

	public GetVoterAuthenticationDataInput(final List<String> startVotingKeys, final List<String> extendedAuthenticationFactors,
			final int extendedAuthenticationFactorLength) {
		checkNotNull(startVotingKeys).forEach(Preconditions::checkNotNull);
		final List<String> startVotingKeysCopy = List.copyOf(startVotingKeys);
		checkArgument(!startVotingKeysCopy.isEmpty(), "The start voting keys must not be empty.");
		startVotingKeysCopy.forEach(startVotingKey -> validateBase32NoPadAlphabet(startVotingKey, SVK_LENGTH));

		checkNotNull(extendedAuthenticationFactors).forEach(Preconditions::checkNotNull);
		final List<String> extendedAuthenticationFactorsCopy = List.copyOf(extendedAuthenticationFactors);
		checkArgument(!extendedAuthenticationFactorsCopy.isEmpty(), "The extended authentication factors must not be empty.");

		extendedAuthenticationFactorsCopy.forEach(
				extendedAuthenticationFactor -> validate(extendedAuthenticationFactor, extendedAuthenticationFactorLength));

		checkArgument(startVotingKeysCopy.size() == extendedAuthenticationFactorsCopy.size(),
				"There must be as many extended authentication factors as start voting keys.");

		this.startVotingKeys = startVotingKeysCopy;
		this.extendedAuthenticationFactors = extendedAuthenticationFactorsCopy;
		this.extendedAuthenticationFactorLength = extendedAuthenticationFactorLength;
	}

	@Override
	public List<String> extendedAuthenticationFactors() {
		return List.copyOf(extendedAuthenticationFactors);
	}

	@Override
	public List<String> startVotingKeys() {
		return List.copyOf(startVotingKeys);
	}
}
