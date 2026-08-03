/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.preconfigure;

import static ch.post.it.evoting.evotinglibraries.domain.validations.EncryptionParametersSeedValidation.validateSeed;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.caching.GqGroupCacheWarmer;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.securedatamanager.caching.GqGroupCacheWarmUpProperties;
import ch.post.it.evoting.securedatamanager.setup.process.SetupKeyPairService;
import ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting.GenSetupDataOutput;
import ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting.GenSetupDataService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventContextPayloadService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;

/**
 * This is a service for handling election event entities.
 */
@Service
@ConditionalOnProperty("role.isSetup")
public class ElectionEventConfigService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ElectionEventConfigService.class);

	private final String electionEventSeed;
	private final GenSetupDataService genSetupDataService;
	private final SetupKeyPairService setupKeyPairService;
	private final ElectionEventService electionEventService;
	private final GqGroupCacheWarmUpProperties gqGroupCacheWarmUpProperties;
	private final ElectionEventContextPayloadBuilder electionEventContextPayloadBuilder;
	private final ElectionEventContextPayloadService electionEventContextPayloadService;

	public ElectionEventConfigService(
			@Value("${sdm.election-event-seed}")
			final String electionEventSeed,
			final GenSetupDataService genSetupDataService,
			final SetupKeyPairService setupKeyPairService,
			final ElectionEventService electionEventService,
			final GqGroupCacheWarmUpProperties gqGroupCacheWarmUpProperties,
			final ElectionEventContextPayloadBuilder electionEventContextPayloadBuilder,
			final ElectionEventContextPayloadService electionEventContextPayloadService) {
		this.electionEventSeed = validateSeed(electionEventSeed);
		this.genSetupDataService = genSetupDataService;
		this.setupKeyPairService = setupKeyPairService;
		this.electionEventService = electionEventService;
		this.gqGroupCacheWarmUpProperties = gqGroupCacheWarmUpProperties;
		this.electionEventContextPayloadBuilder = electionEventContextPayloadBuilder;
		this.electionEventContextPayloadService = electionEventContextPayloadService;
	}

	/**
	 * Creates an election event based on the given id and if everything ok, it sets its status to ready.
	 *
	 * @param electionEventId identifies the election event to be created. Must be non-null and a valid UUID.
	 */
	public void create(final String electionEventId) {
		validateUUID(electionEventId);

		// Generate setup data.
		final GenSetupDataOutput genSetupDataOutput = genSetupDataService.genSetupData(electionEventId, electionEventSeed);
		LOGGER.info("Successfully generated the setup data. [electionEventId: {}, seed: {}]", electionEventId, electionEventSeed);

		// Create and persist the election event context payload.
		final ElectionEventContextPayload electionEventContextPayload = electionEventContextPayloadBuilder.build(electionEventId, electionEventSeed,
				genSetupDataOutput);
		electionEventContextPayloadService.save(electionEventContextPayload);
		LOGGER.info("Successfully persisted election event context payload. [electionEventId: {}]", electionEventId);

		// Update database with encryption group.
		final GqGroup encryptionGroup = genSetupDataOutput.getEncryptionGroup();
		electionEventService.saveEncryptionGroup(electionEventId, encryptionGroup);

		// Put Gq group in the caches.
		final boolean deserializationCacheEnabled = gqGroupCacheWarmUpProperties.deserializationCacheEnabled();
		final boolean vmgjCacheEnabled = gqGroupCacheWarmUpProperties.vmgjCacheEnabled();

		GqGroupCacheWarmer.warmUpCaches(encryptionGroup, deserializationCacheEnabled, vmgjCacheEnabled);
		LOGGER.info("Added encryption group to caches.");

		// Persist the setup key pair.
		final ElGamalMultiRecipientKeyPair setupKeyPair = genSetupDataOutput.getSetupKeyPair();
		setupKeyPairService.save(electionEventId, setupKeyPair);
	}

}
