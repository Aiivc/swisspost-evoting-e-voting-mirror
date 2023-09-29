/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.sdmsetup.configuration.setupvoting;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.securedatamanager.sdmcommon.CCKeysNotExistException;
import ch.post.it.evoting.securedatamanager.sdmcommon.ConfigurationEntityStatusService;
import ch.post.it.evoting.securedatamanager.sdmcommon.Constants;
import ch.post.it.evoting.securedatamanager.sdmcommon.ControlComponentPublicKeysService;
import ch.post.it.evoting.securedatamanager.sdmcommon.ElectionEventRepository;
import ch.post.it.evoting.securedatamanager.sdmcommon.EncryptionParametersPayloadService;
import ch.post.it.evoting.securedatamanager.sdmcommon.infrastructure.PathResolver;
import ch.post.it.evoting.securedatamanager.sdmcommon.status.Status;

/**
 * This is a service for handling election event entities.
 */
@Service
public class ElectionEventConfigService {

	private final ObjectMapper mapper;
	private final PathResolver pathResolver;
	private final SetupKeyPairService setupKeyPairService;
	private final ElectionEventRepository electionEventRepository;
	private final GenSetupEncryptionKeysAlgorithm genSetupEncryptionKeysAlgorithm;
	private final ConfigurationEntityStatusService configurationEntityStatusService;
	private final ControlComponentPublicKeysService controlComponentPublicKeysService;
	private final ElectionEventDataGeneratorService electionEventDataGeneratorService;
	private final EncryptionParametersPayloadService encryptionParametersPayloadService;

	public ElectionEventConfigService(
			final ObjectMapper mapper,
			final PathResolver pathResolver,
			final SetupKeyPairService setupKeyPairService,
			final ElectionEventRepository electionEventRepository,
			final GenSetupEncryptionKeysAlgorithm genSetupEncryptionKeysAlgorithm,
			final ConfigurationEntityStatusService configurationEntityStatusService,
			final ControlComponentPublicKeysService controlComponentPublicKeysService,
			final ElectionEventDataGeneratorService electionEventDataGeneratorService,
			final EncryptionParametersPayloadService encryptionParametersPayloadService) {
		this.mapper = mapper;
		this.pathResolver = pathResolver;
		this.setupKeyPairService = setupKeyPairService;
		this.electionEventRepository = electionEventRepository;
		this.genSetupEncryptionKeysAlgorithm = genSetupEncryptionKeysAlgorithm;
		this.configurationEntityStatusService = configurationEntityStatusService;
		this.controlComponentPublicKeysService = controlComponentPublicKeysService;
		this.electionEventDataGeneratorService = electionEventDataGeneratorService;
		this.encryptionParametersPayloadService = encryptionParametersPayloadService;
	}

	/**
	 * Creates an election event based on the given id and if everything ok, it sets its status to ready.
	 *
	 * @param electionEventId identifies the election event to be created.
	 * @return a boolean.
	 */
	public boolean create(final String electionEventId) throws IOException, CCKeysNotExistException {
		validateUUID(electionEventId);

		// Check if Control Components keys exists
		if (!controlComponentPublicKeysService.exist(electionEventId)) {
			throw new CCKeysNotExistException(
					String.format("The Control Components keys do not exist for this election event. [electionEventId: %s]", electionEventId));
		}

		// Load the election encryption parameters.
		final GqGroup group = encryptionParametersPayloadService.loadEncryptionGroup(electionEventId);

		// Generate the setup key pair
		final ElGamalMultiRecipientKeyPair setupKeyPair = genSetupEncryptionKeysAlgorithm.genSetupEncryptionKeys(group);

		final Path offlinePath = pathResolver.resolveOfflinePath(electionEventId);
		Files.createDirectories(offlinePath);

		// Persist the setup key pair.
		setupKeyPairService.save(electionEventId, setupKeyPair);

		// Persist the setup secret key.
		mapper.writeValue(offlinePath.resolve(Constants.SETUP_SECRET_KEY_FILE_NAME).toFile(), setupKeyPair.getPrivateKey());

		// Create election event data.
		if (electionEventDataGeneratorService.generate(electionEventId)) {
			configurationEntityStatusService.update(Status.READY.name(), electionEventId, electionEventRepository);
		} else {
			return false;
		}

		return true;
	}

}
