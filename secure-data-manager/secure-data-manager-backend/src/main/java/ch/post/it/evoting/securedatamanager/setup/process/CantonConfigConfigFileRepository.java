/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CONFIG_FILE_NAME_CONFIGURATION_ANONYMIZED;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SignatureException;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.evotinglibraries.domain.common.ChannelSecurityContextData;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.xml.XmlFileRepository;
import ch.post.it.evoting.evotinglibraries.xml.XsdConstants;
import ch.post.it.evoting.evotinglibraries.xml.hashable.HashableCantonConfigFactory;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.securedatamanager.shared.Constants;
import ch.post.it.evoting.securedatamanager.shared.process.CantonConfigFileRepository;
import ch.post.it.evoting.securedatamanager.shared.process.PathResolver;

@Repository
@ConditionalOnProperty("role.isSetup")
public class CantonConfigConfigFileRepository extends XmlFileRepository<Configuration> implements CantonConfigFileRepository {
	private static final Logger LOGGER = LoggerFactory.getLogger(CantonConfigConfigFileRepository.class);

	private static final String CANTON_CONFIG_XML = Constants.CONFIG_FILE_NAME_CONFIGURATION_ANONYMIZED;
	private final PathResolver pathResolver;
	private final SignatureKeystore<Alias> signatureKeystoreServiceSdmConfig;

	public CantonConfigConfigFileRepository(
			final PathResolver pathResolver,
			@Qualifier("keystoreServiceSdmConfig")
			final SignatureKeystore<Alias> signatureKeystoreServiceSdmConfig) {
		this.pathResolver = pathResolver;
		this.signatureKeystoreServiceSdmConfig = signatureKeystoreServiceSdmConfig;
	}

	/**
	 * Saves the canton config for the given election event id and validates it against the related XSD. The canton config is located in the
	 * {@value CANTON_CONFIG_XML} file and the related XSD in {@value XsdConstants#CANTON_CONFIG_XSD}.
	 * <p>
	 * This method also validates the signature of the loaded file.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @param configuration   the configuration. Must be non-null.
	 * @throws NullPointerException      if any input is null.
	 * @throws FailedValidationException if the election event id is not a valid UUID.
	 * @throws IllegalStateException     if the signature is invalid, or it could not be verified.
	 */
	public void save(final String electionEventId, final Configuration configuration) {
		validateUUID(electionEventId);
		checkNotNull(configuration);
		checkState(isSignatureValid(configuration), "The signature of the configuration-anonymized is not valid. [electionEventId: %s]",
				electionEventId);

		LOGGER.debug("Saving canton config file. [electionEventId: {}]", electionEventId);

		final Path xmlFilePath = pathResolver.resolveInputPath(electionEventId).resolve(CANTON_CONFIG_XML);

		final Path writePath = write(configuration, XsdConstants.CANTON_CONFIG_XSD, xmlFilePath);

		LOGGER.debug("Configuration file successfully saved. [electionEventId: {}, path: {}]", electionEventId, writePath);
	}

	/**
	 * Saves the preconfiguration file and validates it against the related XSD. The file is saved in the followinf path
	 * {@value Constants#SDM_INPUT_FILES_BASE_DIR}/{@value CANTON_CONFIG_XML} folder and the related XSD in {@value XsdConstants#CANTON_CONFIG_XSD}.
	 * <p>
	 * This method also validates the signature of the loaded file.
	 *
	 * @param configurationFileInputStream the configuration InputStream. Must be non-null.
	 * @throws NullPointerException  if any input is null.
	 * @throws IllegalStateException if the signature is invalid, or it could not be verified.
	 */
	public void savePreConfiguration(final InputStream configurationFileInputStream) {
		checkNotNull(configurationFileInputStream);

		LOGGER.debug("Saving preconfiguration file...");

		final Configuration configuration = read(configurationFileInputStream, XsdConstants.CANTON_CONFIG_XSD, Configuration.class);
		checkState(isSignatureValid(configuration), "The signature of the configuration-anonymized is not valid.");

		final Path xmlFilePath = pathResolver.resolveInputPath().resolve(CONFIG_FILE_NAME_CONFIGURATION_ANONYMIZED);
		final Path writePath = write(configuration, XsdConstants.CANTON_CONFIG_XSD, xmlFilePath);

		LOGGER.info("Preconfiguration file successfully saved. [path: {}]", writePath);
	}

	/**
	 * Loads the canton config for the given election event id and validates it against the related XSD. The canton config is located in the
	 * {@value CANTON_CONFIG_XML} file and the related XSD in {@value XsdConstants#CANTON_CONFIG_XSD}.
	 * <p>
	 * If the canton config file or the related XSD does not exist this method returns an empty Optional.
	 * <p>
	 * This method also validates the signature of the loaded file.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @return the contest configuration as an {@link Optional}.
	 * @throws NullPointerException      if the election event id is null.
	 * @throws FailedValidationException if the election event id is not a valid UUID.
	 * @throws IllegalStateException     if the signature is invalid, or it could not be verified.
	 */
	public Optional<Configuration> load(final String electionEventId) {

		validateUUID(electionEventId);

		LOGGER.debug("Loading canton config file. [electionEventId: {}]", electionEventId);

		final Path xmlFilePath = pathResolver.resolveInputPath(electionEventId).resolve(CANTON_CONFIG_XML);

		if (!Files.exists(xmlFilePath)) {
			LOGGER.debug("The requested file does not exist. [electionEventId: {}, xmlFilePath: {}]", electionEventId, xmlFilePath);
			return Optional.empty();
		}

		final Configuration configuration = read(xmlFilePath, XsdConstants.CANTON_CONFIG_XSD, Configuration.class);

		checkState(isSignatureValid(configuration), "The signature of the configuration-anonymized is not valid. [electionEventId: %s]",
				electionEventId);

		LOGGER.debug("File successfully loaded. [file: {}]", CANTON_CONFIG_XML);

		return Optional.of(configuration);
	}

	/**
	 * Loads the canton config from the {@value Constants#SDM_INPUT_FILES_BASE_DIR} directory for the pre-configuration phase and validates it against
	 * the related XSD. The canton config is located in the {@value CANTON_CONFIG_XML} file and the related XSD in
	 * {@value XsdConstants#CANTON_CONFIG_XSD}.
	 * <p>
	 * If the canton config file or the related XSD does not exist this method returns an empty Optional.
	 * <p>
	 * This method also validates the signature of the loaded file.
	 *
	 * @return the contest configuration as an {@link Optional}.
	 * @throws IllegalStateException if the signature is invalid, or it could not be verified.
	 */
	public Optional<Configuration> loadPreConfiguration() {

		LOGGER.debug("Loading canton config file for pre-configuration.");

		final Path xmlFilePath = pathResolver.resolveInputPath().resolve(CANTON_CONFIG_XML);

		if (!Files.exists(xmlFilePath)) {
			LOGGER.debug("The requested file does not exist. [xmlFilePath: {}]", xmlFilePath);
			return Optional.empty();
		}

		final Configuration configuration = read(xmlFilePath, XsdConstants.CANTON_CONFIG_XSD, Configuration.class);

		checkState(isSignatureValid(configuration), "The signature of the configuration-anonymized is not valid.");

		LOGGER.debug("File successfully loaded. [file: {}]", CANTON_CONFIG_XML);

		return Optional.of(configuration);
	}

	/**
	 * Renames the canton config file from {@value CANTON_CONFIG_XML} to {ee}-{@value CANTON_CONFIG_XML} at the end of the pre-configuration phase.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 */
	public void renameConfigurationFile(final String electionEventId) throws IOException {
		validateUUID(electionEventId);
		Files.move(pathResolver.resolveInputPath().resolve(CANTON_CONFIG_XML),
				pathResolver.resolveInputPath().resolve(electionEventId + "-" + CANTON_CONFIG_XML));

	}

	private boolean isSignatureValid(final Configuration configuration) {
		final byte[] signature = configuration.getSignature();
		final Hashable hashable = HashableCantonConfigFactory.fromConfiguration(configuration);
		final Hashable additionalContextData = ChannelSecurityContextData.cantonConfig();
		try {
			return signatureKeystoreServiceSdmConfig.verifySignature(Alias.CANTON, hashable, additionalContextData, signature);
		} catch (final SignatureException e) {
			throw new IllegalStateException("Unable to verify canton config signature.", e);
		}
	}

}
