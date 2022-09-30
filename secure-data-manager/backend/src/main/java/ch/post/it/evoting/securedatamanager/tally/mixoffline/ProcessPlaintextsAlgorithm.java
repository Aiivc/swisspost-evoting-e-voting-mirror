/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.mixoffline;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.domain.election.PrimesMappingTable;
import ch.post.it.evoting.cryptoprimitives.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamal;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientMessage;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.securedatamanager.tally.DecodeVotingOptionsAlgorithm;

/**
 * Implements the ProcessPlaintexts algorithm.
 */
@Service
public final class ProcessPlaintextsAlgorithm {

	private final FactorizeService factorizeService;
	private final DecodeVotingOptionsAlgorithm decodeVotingOptionsAlgorithm;
	private final ElGamal elGamal;

	public ProcessPlaintextsAlgorithm(final FactorizeService factorizeService, final DecodeVotingOptionsAlgorithm decodeVotingOptionsAlgorithm,
			final ElGamal elGamal) {
		this.factorizeService = factorizeService;
		this.decodeVotingOptionsAlgorithm = decodeVotingOptionsAlgorithm;
		this.elGamal = elGamal;
	}

	/**
	 * Factorizes each plaintext vote to retrieve the voter's encoded voting options and decodes them to the actual voting options.
	 *
	 * @param primesMappingTable              pTable, the primes mapping table. Must be non-null.{@link PrimesMappingTableEntry} constructor validates actualVotingOption.
	 * @param plaintextVotes                  m, the list of plaintext votes. Must be non-null.
	 * @param numberOfSelectableVotingOptions psi, the number of selectable voting options. Must be between 1 and 120 inclusive.
	 * @param numberOfAllowedWriteInsPlusOne  delta_hat, the number of write-ins + 1. Must be strictly positive.
	 * @return (L<sub>votes</sub>, L<sub>decodedVotes</sub>) - the list of all selected encoded voting options and the list of all selected decoded
	 * voting options as a {@link ProcessPlaintextsAlgorithmOutput}.
	 * @throws NullPointerException     if any of the inputs is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>the number of selectable voting options is strictly smaller than 1.</li>
	 *                                      <li>the number of selectable voting options is strictly greater than 120.</li>
	 *                                      <li>the number of allowed write-ins + 1 is smaller or equal to 0.</li>
	 *                                      <li>the number of allowed write-ins + 1 is strictly greater to the number of elements in the decrypted votes.</li>
	 *                                  </ul>
	 */
	@SuppressWarnings("java:S117")
	public ProcessPlaintextsAlgorithmOutput processPlaintexts(final PrimesMappingTable primesMappingTable,
			final GroupVector<ElGamalMultiRecipientMessage, GqGroup> plaintextVotes, final int numberOfSelectableVotingOptions,
			final int numberOfAllowedWriteInsPlusOne) {

		// Context
		final GqGroup group = checkNotNull(plaintextVotes).getGroup();
		final PrimesMappingTable pTable = checkNotNull(primesMappingTable);
		final GroupVector<PrimeGqElement, GqGroup> p_tilde = pTable.getPTable().stream()
				.map(PrimesMappingTableEntry::encodedVotingOption)
				.collect(GroupVector.toGroupVector());
		checkArgument(group.equals(p_tilde.getGroup()), "The group of the plaintext votes and of the primes mapping table must be equal.");

		// Input
		final GroupVector<ElGamalMultiRecipientMessage, GqGroup> m = plaintextVotes;
		final int psi = numberOfSelectableVotingOptions;
		final int delta_hat = numberOfAllowedWriteInsPlusOne;
		checkArgument(psi >= 1, "The number of selectable voting options must be greater or equal to 1. [psi: %s]", psi);
		checkArgument(psi <= 120, "The number of selectable voting options must be smaller or equal to 120. [psi: %s]", psi);
		checkArgument(delta_hat > 0, "The number of allowed write-ins + 1 must be strictly greater than 0. [delta_hat: %s]", delta_hat);

		// Requires
		final int l = m.getElementSize();
		final int N_c_hat = plaintextVotes.size();
		checkArgument(delta_hat <= l,
				"The number of allowed write-ins + 1 must be smaller or equal to the number of elements in the decrypted votes. [delta_hat: %s, l: %s]",
				delta_hat, l);
		checkArgument(N_c_hat >= 2, "There must be at least two mixed votes. [N_c_hat: %s]", N_c_hat);

		// Operation
		final ElGamalMultiRecipientMessage one_vector = elGamal.ones(group, delta_hat);

		record SelectedVotingOptions(GroupVector<PrimeGqElement, GqGroup> encoded, List<String> decoded) {
		}

		final List<SelectedVotingOptions> selectedVotingOptionsList = m.stream()
				.filter(m_i -> !m_i.equals(one_vector))
				.map(m_i -> {
					final GroupVector<PrimeGqElement, GqGroup> p_k_hat = factorizeService.factorize(m_i.get(0), p_tilde, psi);
					final List<String> v_k_hat = decodeVotingOptionsAlgorithm.decodeVotingOptions(p_k_hat, pTable);

					return new SelectedVotingOptions(p_k_hat, v_k_hat);
				}).toList();

		final GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> L_votes = selectedVotingOptionsList.stream()
				.map(SelectedVotingOptions::encoded)
				.collect(GroupVector.toGroupVector());
		final List<List<String>> L_decodedVotes = selectedVotingOptionsList.stream()
				.map(SelectedVotingOptions::decoded)
				.toList();

		return new ProcessPlaintextsAlgorithmOutput(L_votes, L_decodedVotes);
	}

}
