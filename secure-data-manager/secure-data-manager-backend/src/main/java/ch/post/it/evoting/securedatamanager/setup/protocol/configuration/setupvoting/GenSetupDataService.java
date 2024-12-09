/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap.toImmutableMap;
import static ch.post.it.evoting.evotinglibraries.domain.validations.EncryptionParametersSeedValidation.validateSeed;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import java.util.function.Function;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.securedatamanager.setup.process.preconfigure.PrimesMappingTableEntrySubsetBuilder;
import ch.post.it.evoting.securedatamanager.shared.process.EvotingConfigService;
import ch.post.it.evoting.securedatamanager.shared.process.VerificationCardSetRepository;

@Service
@ConditionalOnProperty("role.isSetup")
public class GenSetupDataService {

	private final EvotingConfigService evotingConfigService;
	private final GenSetupDataAlgorithm genSetupDataAlgorithm;
	private final VerificationCardSetRepository verificationCardSetRepository;

	public GenSetupDataService(
			final EvotingConfigService evotingConfigService,
			final GenSetupDataAlgorithm genSetupDataAlgorithm,
			final VerificationCardSetRepository verificationCardSetRepository) {
		this.evotingConfigService = evotingConfigService;
		this.genSetupDataAlgorithm = genSetupDataAlgorithm;
		this.verificationCardSetRepository = verificationCardSetRepository;
	}

	/**
	 * Invokes the GenSetupData algorithm.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @param seed            the encryption parameters seed. Must be non-null and a valid seed.
	 */
	public GenSetupDataOutput genSetupData(final String electionEventId, final String seed) {
		validateUUID(electionEventId);
		validateSeed(seed);

		final ImmutableList<String> verificationCardSetIds = verificationCardSetRepository.findAllVerificationCardSetIds(electionEventId);
		final Configuration configuration = evotingConfigService.load();

		final ImmutableMap<String, ImmutableList<PrimesMappingTableEntrySubset>> optionsInformationPerVerificationCardSetId = verificationCardSetIds.stream()
				.parallel()
				.collect(toImmutableMap(
						Function.identity(),
						verificationCardSetId -> {
							final ImmutableList<String> domainsOfInfluence = verificationCardSetRepository.getVerificationCardSetDomainsOfInfluence(
									verificationCardSetId);
							return PrimesMappingTableEntrySubsetBuilder.create(configuration, domainsOfInfluence);
						}));

		final GenSetupDataContext genSetupDataContext = new GenSetupDataContext(optionsInformationPerVerificationCardSetId);
		return genSetupDataAlgorithm.genSetupData(genSetupDataContext, seed);
	}
}
