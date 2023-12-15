/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.service;

import static ch.post.it.evoting.evotinglibraries.domain.validations.EncryptionParametersSeedValidation.validateSeed;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import java.security.SignatureException;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.EncryptionParametersPayload;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting.GenSetupDataOutput;
import ch.post.it.evoting.securedatamanager.shared.domain.Status;
import ch.post.it.evoting.securedatamanager.shared.repository.ElectionEventRepository;
import ch.post.it.evoting.securedatamanager.shared.service.ConfigurationEntityStatusService;
import ch.post.it.evoting.securedatamanager.shared.service.EncryptionParametersPayloadService;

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
	private final SignatureKeystore<Alias> signatureKeystoreService;
	private final PrimesMappingTableService primesMappingTableService;
	private final ConfigurationEntityStatusService configurationEntityStatusService;
	private final EncryptionParametersPayloadService encryptionParametersPayloadService;
	private final ElectionEventDataGeneratorService electionEventDataGeneratorService;
	private final ElectionEventContextPersistenceService electionEventContextPersistenceService;

	public ElectionEventConfigService(
			final GenSetupDataService genSetupDataService,
			final SetupKeyPairService setupKeyPairService,
			final ElectionEventRepository electionEventRepository,
			@Qualifier("keystoreServiceSdmConfig")
			final SignatureKeystore<Alias> signatureKeystoreService,
			final PrimesMappingTableService primesMappingTableService,
			final ConfigurationEntityStatusService configurationEntityStatusService,
			final EncryptionParametersPayloadService encryptionParametersPayloadService,
			final ElectionEventDataGeneratorService electionEventDataGeneratorService,
			final ElectionEventContextPersistenceService electionEventContextPersistenceService) {
		this.genSetupDataService = genSetupDataService;
		this.setupKeyPairService = setupKeyPairService;
		this.electionEventRepository = electionEventRepository;
		this.signatureKeystoreService = signatureKeystoreService;
		this.primesMappingTableService = primesMappingTableService;
		this.configurationEntityStatusService = configurationEntityStatusService;
		this.encryptionParametersPayloadService = encryptionParametersPayloadService;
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

		// Create and persist the encryption parameters.
		final EncryptionParametersPayload encryptionParametersPayload = new EncryptionParametersPayload(genSetupDataOutput.getEncryptionGroup(), seed,
				genSetupDataOutput.getSmallPrimes());
		encryptionParametersPayload.setSignature(getPayloadSignature(electionEventId, encryptionParametersPayload));
		encryptionParametersPayloadService.save(electionEventId, encryptionParametersPayload);

		// Create and persist the election event context.
		electionEventContextPersistenceService.persist(electionEventId, genSetupDataOutput);
		LOGGER.info("Successfully persisted election event context. [electionEventId: {}]", electionEventId);

		// Persist the setup key pair.
		final ElGamalMultiRecipientKeyPair setupKeyPair = genSetupDataOutput.getSetupKeyPair();
		setupKeyPairService.save(electionEventId, setupKeyPair);

		// Persist the primes mapping tables.
		final Map<String, PrimesMappingTable> primesMappingTables = genSetupDataOutput.getPrimesMappingTables();
		primesMappingTables.forEach((verificationCardSetId, primesMappingTable) -> {
			primesMappingTableService.save(electionEventId, verificationCardSetId, primesMappingTable);
			LOGGER.info("Successfully persisted the primes mapping table. [electionEventId: {}, verificationCardSetId: {}]", electionEventId,
					verificationCardSetId);
		});

		if (electionEventDataGeneratorService.generate(electionEventId)) {
			configurationEntityStatusService.update(Status.READY.name(), electionEventId, electionEventRepository);
		} else {
			return false;
		}

		return true;
	}

	private CryptoPrimitivesSignature getPayloadSignature(final String electionEventId, final EncryptionParametersPayload payload) {
		final Hashable additionalContextData = HashableString.from("encryption parameters");
		final byte[] signature;
		try {
			signature = signatureKeystoreService.generateSignature(payload, additionalContextData);
		} catch (final SignatureException e) {
			throw new IllegalStateException(String.format("Failed to generate payload signature [electionEventId: %s]", electionEventId), e);
		}
		return new CryptoPrimitivesSignature(signature);
	}

}
