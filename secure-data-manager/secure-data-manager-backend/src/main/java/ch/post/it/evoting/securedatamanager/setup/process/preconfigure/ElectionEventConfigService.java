/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.preconfigure;

import static ch.post.it.evoting.evotinglibraries.domain.validations.EncryptionParametersSeedValidation.validateSeed;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting.GenSetupDataOutput;
import ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting.GenSetupDataService;
import ch.post.it.evoting.securedatamanager.setup.process.SetupKeyPairService;
import ch.post.it.evoting.securedatamanager.shared.process.Status;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventRepository;
import ch.post.it.evoting.securedatamanager.shared.process.ConfigurationEntityStatusService;

/**
 * This is a service for handling election event entities.
 */
@Service
@ConditionalOnProperty("role.isSetup")
public class ElectionEventConfigService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ElectionEventConfigService.class);

	private final GenSetupDataService genSetupDataService;
	private final SetupKeyPairService setupKeyPairService;
	private final ElectionEventRepository electionEventRepository;
	private final ConfigurationEntityStatusService configurationEntityStatusService;
	private final ElectionEventDataGeneratorService electionEventDataGeneratorService;
	private final ElectionEventContextPersistenceService electionEventContextPersistenceService;

	public ElectionEventConfigService(
			final GenSetupDataService genSetupDataService,
			final SetupKeyPairService setupKeyPairService,
			final ElectionEventRepository electionEventRepository,
			final ConfigurationEntityStatusService configurationEntityStatusService,
			final ElectionEventDataGeneratorService electionEventDataGeneratorService,
			final ElectionEventContextPersistenceService electionEventContextPersistenceService) {
		this.genSetupDataService = genSetupDataService;
		this.setupKeyPairService = setupKeyPairService;
		this.electionEventRepository = electionEventRepository;
		this.configurationEntityStatusService = configurationEntityStatusService;
		this.electionEventDataGeneratorService = electionEventDataGeneratorService;
		this.electionEventContextPersistenceService = electionEventContextPersistenceService;
	}

	/**
	 * Creates an election event based on the given id and if everything ok, it sets its status to ready.
	 *
	 * @param electionEventId identifies the election event to be created. Must be non-null and a valid UUID.
	 * @param seed            the encryption parameters seed. Must be non-null and a valid seed.
	 * @return true if the creation was successful, false otherwise.
	 */
	public boolean create(final String electionEventId, final String seed) {
		validateUUID(electionEventId);
		validateSeed(seed);

		// Generate setup data.
		final GenSetupDataOutput genSetupDataOutput = genSetupDataService.genSetupData(electionEventId, seed);
		LOGGER.info("Successfully generated the setup data. [electionEventId: {}]", electionEventId);

		// Create and persist the election event context payload.
		electionEventContextPersistenceService.persist(electionEventId, seed, genSetupDataOutput);
		LOGGER.info("Successfully persisted election event context payload. [electionEventId: {}]", electionEventId);

		// Persist the setup key pair.
		final ElGamalMultiRecipientKeyPair setupKeyPair = genSetupDataOutput.getSetupKeyPair();
		setupKeyPairService.save(electionEventId, setupKeyPair);

		if (electionEventDataGeneratorService.generate(electionEventId)) {
			configurationEntityStatusService.update(Status.READY.name(), electionEventId, electionEventRepository);
		} else {
			return false;
		}

		return true;
	}

}
