/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.uploadpreconfiguration;

import java.io.InputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.securedatamanager.setup.process.CantonConfigConfigFileRepository;

@Service
@ConditionalOnProperty("role.isSetup")
public class UploadPreConfigurationService {
	private static final Logger LOGGER = LoggerFactory.getLogger(UploadPreConfigurationService.class);
	private final CantonConfigConfigFileRepository cantonConfigConfigFileRepository;

	public UploadPreConfigurationService(
			final CantonConfigConfigFileRepository cantonConfigConfigFileRepository) {
		this.cantonConfigConfigFileRepository = cantonConfigConfigFileRepository;
	}

	/**
	 * Uploads the configuration of the election event.
	 *
	 * @param configurationFileInputStream the configuration stream of the election event.
	 */
	public void uploadConfiguration(final InputStream configurationFileInputStream) {
		LOGGER.debug("Uploading the configuration of the election event...");

		cantonConfigConfigFileRepository.savePreConfiguration(configurationFileInputStream);

		LOGGER.info("The configuration of the election event has been uploaded.");
	}
}
