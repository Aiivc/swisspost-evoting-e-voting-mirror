/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.evotinglibraries.domain.validations.EncryptionParametersSeedValidation.validateSeed;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;
import java.util.Map;

import ch.post.it.evoting.evotinglibraries.domain.validations.Validations;
import ch.post.it.evoting.securedatamanager.setup.domain.PrimesMappingTableEntrySubset;

/**
 * Regroups the input values needed by the GenSetupData algorithm.
 *
 * <ul>
 *     <li>seed, the encryption parameter's seed. Non-null and a valid seed.</li>
 *     <li>Primes Mapping Table entry subset for all vcs<sub>i</sub></li>
 *     <ul>
 *        <li>v<sub>tilde</sub>, the list of actual voting options. Non-null and contains valid actual voting options.</li>
 *        <li>&sigma;, the list of semantic information. Non-null and contains valid semantic information.</li>
 *        <li>&tau;, the list of correctness information. Non-null and contains valid UUIDs.</li>
 *     </ul>
 * </ul>
 */
public record GenSetupDataInput(String seed,
								Map<String, List<PrimesMappingTableEntrySubset>> pTableEntrySubsetPerVerificationCardSetId) {

	public GenSetupDataInput {
		validateSeed(seed);

		pTableEntrySubsetPerVerificationCardSetId = Map.copyOf(checkNotNull(pTableEntrySubsetPerVerificationCardSetId));
		pTableEntrySubsetPerVerificationCardSetId.keySet().stream().parallel().forEach(Validations::validateUUID);
		// The constructor of PrimesMappingTableEntrySubset verifies that the actual voting options, the semantic information and the correctness information are valid.
	}
}
