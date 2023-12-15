/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_NUMBER_OF_VOTING_OPTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_NUMBER_OF_WRITE_IN_OPTIONS;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.PrimesMappingTableAlgorithms;
import ch.post.it.evoting.securedatamanager.setup.domain.PrimesMappingTableEntrySubset;

/**
 * Implements the GenSetupData algorithm.
 */
@Service
public class GenSetupDataAlgorithm {

	private final Random random;
	private final PrimesMappingTableAlgorithms primesMappingTableAlgorithms;
	private final GetElectionEventEncryptionParametersAlgorithm getElectionEventEncryptionParametersAlgorithm;

	public GenSetupDataAlgorithm(final Random random,
			final PrimesMappingTableAlgorithms primesMappingTableAlgorithms,
			final GetElectionEventEncryptionParametersAlgorithm getElectionEventEncryptionParametersAlgorithm) {
		this.random = random;
		this.primesMappingTableAlgorithms = primesMappingTableAlgorithms;
		this.getElectionEventEncryptionParametersAlgorithm = getElectionEventEncryptionParametersAlgorithm;
	}

	/**
	 * Generates the encryption parameters, the small primes, the primes mapping table for each verification card set and a key pair to encrypt the
	 * partial Choice Return Codes pCC<sub>id</sub> during the configuration phase.
	 *
	 * @param input the input as a {@link GenSetupDataInput}. Must be non-null.
	 * @return the generated setup data as a {@link GenSetupDataOutput}.
	 */
	@SuppressWarnings("java:S117")
	public GenSetupDataOutput genSetupData(final GenSetupDataInput input) {
		checkNotNull(input);

		// Context.
		final int omega = MAXIMUM_NUMBER_OF_VOTING_OPTIONS;
		final int phi = MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS;
		final int mu = MAXIMUM_NUMBER_OF_WRITE_IN_OPTIONS + 1;
		final List<String> vcs_vector = input.pTableEntrySubsetPerVerificationCardSetId().keySet().stream()
				.sorted(String::compareTo)
				.toList();

		// Input.
		final String seed = input.seed();
		// vcs_to_v_tilde_sigma_tau_vector contains the actual voting options, the semantic information and the correctness information for each vcs.
		final Map<String, List<PrimesMappingTableEntrySubset>> vcs_to_v_tilde_sigma_tau_vector = input.pTableEntrySubsetPerVerificationCardSetId();

		// Operation.
		final GetElectionEventEncryptionParametersOutput p_q_g_p_vector = getElectionEventEncryptionParametersAlgorithm.getElectionEventEncryptionParameters(
				omega, seed);
		final GqGroup p_q_g = p_q_g_p_vector.encryptionGroup();
		final GroupVector<PrimeGqElement, GqGroup> p_vector = p_q_g_p_vector.smallPrimes();

		final Map<String, PrimeGqElement> p_map = new HashMap<>();

		int k = 0;
		int n_max = 0;
		int psi_max = 0;
		int delta = 0;

		final Map<String, PrimesMappingTable> pTable = new HashMap<>();
		for (final String vcs : vcs_vector) {

			final List<PrimesMappingTableEntry> v_p_tilde_sigma_tau = new ArrayList<>();
			// for i in [0, n)
			for (final PrimesMappingTableEntrySubset v_tilde_sigma_tau_i : vcs_to_v_tilde_sigma_tau_vector.get(vcs)) {

				final PrimeGqElement p_i_tilde;
				final String v_i = v_tilde_sigma_tau_i.actualVotingOption();
				if (p_map.containsKey(v_i)) {

					p_i_tilde = p_map.get(v_i);
				} else {

					p_i_tilde = p_vector.get(k);

					p_map.put(v_i, p_i_tilde);

					k++;

					checkState(k <= omega,
							"The amount of distinct voting options across all verification card set must not exceed the maximum number of possible voting options. [omega: %s]",
							omega);
				}

				final String sigma_i = v_tilde_sigma_tau_i.semanticInformation();
				final String tau_i = v_tilde_sigma_tau_i.correctnessInformation();
				v_p_tilde_sigma_tau.add(new PrimesMappingTableEntry(v_i, p_i_tilde, sigma_i, tau_i));
			}

			final PrimesMappingTable pTable_vcs = new PrimesMappingTable(p_q_g, GroupVector.from(v_p_tilde_sigma_tau));

			n_max = Math.max(n_max, pTable_vcs.size());
			psi_max = Math.max(psi_max, primesMappingTableAlgorithms.getPsi(pTable_vcs));
			delta = Math.max(delta, primesMappingTableAlgorithms.getDeltaHat(pTable_vcs));

			pTable.put(vcs, pTable_vcs);
		}
		checkState(psi_max <= phi && delta <= mu,
				"The maximum amount of selections or write-ins must not exceed the supported values. [psi_max: %s, phi: %s, delta: %s, mu: %s]",
				psi_max, phi, delta, mu);

		final ElGamalMultiRecipientKeyPair pk_setup_sk_setup = ElGamalMultiRecipientKeyPair.genKeyPair(p_q_g, n_max, random);

		return new GenSetupDataOutput.Builder()
				.setEncryptionGroup(p_q_g)
				.setSmallPrimes(p_vector)
				.setMaximumNumberOfVotingOptions(n_max)
				.setMaximumNumberOfSelections(psi_max)
				.setMaximumNumberOfWriteInsPlusOne(delta)
				.setPrimesMappingTables(pTable)
				.setSetupKeyPair(pk_setup_sk_setup)
				.build();
	}

}
