/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.mixoffline;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.collect.ImmutableList.toImmutableList;

import java.util.List;

import org.springframework.stereotype.Service;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamal;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientMessage;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.securedatamanager.services.domain.model.mixing.PrimeFactors;

@Service
public record ProcessPlaintextsAlgorithm(FactorizeService factorizeService, ElGamal elGamal) {

	/**
	 * Factorizes each plaintext vote.
	 *
	 * @param plaintextVotes                  m, the list of plaintext votes. Must be non-null.
	 * @param numberOfSelectableVotingOptions psi, the number of selectable voting options. Must be between 1 and 120 inclusive.
	 * @param numberOfAllowedWriteInsPlusOne  delta_hat, the number of write-ins + 1. Must be strictly positive.
	 * @param encodedVotingOptions            p_tile, the encoded voting options. Must be non-null.
	 * @return the list of all selected encoded voting options L_votes.
	 * @throws NullPointerException     if any of the inputs is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>the encoded voting options are not from the same group.</li>
	 *                                      <li>the encoded voting options do not contain only prime elements.</li>
	 *                                      <li>the encoded voting options contain the group generator.</li>
	 *                                      <li>the number of selectable voting options is strictly smaller than 1.</li>
	 *                                      <li>the number of selectable voting options is strictly greater than 120.</li>
	 *                                      <li>the number of allowed write-ins + 1 is smaller or equal to 0.</li>
	 *                                      <li>the number of allowed write-ins + 1 is strictly greater to the number of elements in the decrypted votes.</li>
	 *                                  </ul>
	 */
	@SuppressWarnings("java:S117")
	public List<PrimeFactors> processPlaintexts(final GroupVector<ElGamalMultiRecipientMessage, GqGroup> plaintextVotes,
			final int numberOfSelectableVotingOptions, final int numberOfAllowedWriteInsPlusOne, final List<GqElement> encodedVotingOptions) {
		checkNotNull(plaintextVotes);
		plaintextVotes.forEach(Preconditions::checkNotNull);
		checkNotNull(encodedVotingOptions);
		encodedVotingOptions.forEach(Preconditions::checkNotNull);

		// Context
		final GqGroup group = plaintextVotes.getGroup();
		final ImmutableList<GqElement> p_tilde = ImmutableList.copyOf(encodedVotingOptions);

		// Input
		final GroupVector<ElGamalMultiRecipientMessage, GqGroup> m = plaintextVotes;
		final int psi = numberOfSelectableVotingOptions;
		final int delta_hat = numberOfAllowedWriteInsPlusOne;
		checkArgument(psi >= 1, "The number of selectable voting options must be greater or equal to 1. [psi: %s]", psi);
		checkArgument(psi <= 120, "The number of selectable voting options must be smaller or equal to 120. [psi: %s]", psi);
		checkArgument(delta_hat > 0, "The number of allowed write-ins + 1 must be strictly greater than 0. [delta_hat: %s]", delta_hat);

		// Requires
		final int l = m.getElementSize();
		checkArgument(delta_hat <= l,
				"The number of allowed write-ins + 1 must be smaller or equal to the number of elements in the decrypted votes. [delta_hat: %s, l: %s]",
				delta_hat, l);

		// Operation
		final ElGamalMultiRecipientMessage identity = elGamal.ones(group, delta_hat);

		return m.stream()
				.filter(m_i -> !m_i.equals(identity))
				.map(m_i -> factorizeService.factorize(m_i.get(0), p_tilde, psi))
				.collect(toImmutableList());
	}
}
