/*
 * Copyright 2022 by Swiss Post, Information Technology
 */
package ch.post.it.evoting.securedatamanager.services.domain.service;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Properties;

import javax.json.JsonObject;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.google.common.annotations.VisibleForTesting;

import ch.post.it.evoting.cryptolib.certificates.bean.CertificateParameters.Type;
import ch.post.it.evoting.securedatamanager.commons.Constants;
import ch.post.it.evoting.securedatamanager.commons.PathResolver;
import ch.post.it.evoting.securedatamanager.commons.domain.CreateBallotBoxesInput;
import ch.post.it.evoting.securedatamanager.config.commons.config.exceptions.ConfigurationEngineException;
import ch.post.it.evoting.securedatamanager.config.commons.utils.JsonUtils;
import ch.post.it.evoting.securedatamanager.config.engine.commands.api.output.BallotBoxesServiceOutput;
import ch.post.it.evoting.securedatamanager.config.engine.commands.ballotbox.BallotBoxGenerator;
import ch.post.it.evoting.securedatamanager.config.engine.commands.ballotbox.BallotBoxHolderInitializer;
import ch.post.it.evoting.securedatamanager.config.engine.commands.ballotbox.BallotBoxParametersHolder;
import ch.post.it.evoting.securedatamanager.config.engine.exceptions.CreateBallotBoxesException;
import ch.post.it.evoting.securedatamanager.services.domain.model.generator.DataGeneratorResponse;
import ch.post.it.evoting.securedatamanager.services.domain.service.impl.BallotBoxParametersHolderAdapter;
import ch.post.it.evoting.securedatamanager.services.domain.service.utils.SystemTenantPublicKeyLoader;
import ch.post.it.evoting.securedatamanager.services.infrastructure.JsonConstants;
import ch.post.it.evoting.securedatamanager.services.infrastructure.ballotbox.BallotBoxRepository;
import ch.post.it.evoting.securedatamanager.services.infrastructure.electionevent.ElectionEventRepository;

/**
 * This implementation generates the ballot box data.
 */
@Service
public class BallotBoxDataGeneratorService {

	private static final Logger LOGGER = LoggerFactory.getLogger(BallotBoxDataGeneratorService.class);
	private static final String TAB_LOG = "\t {}";

	private final BallotBoxRepository ballotBoxRepository;
	private final ElectionEventRepository electionEventRepository;
	private final PathResolver pathResolver;
	private final SystemTenantPublicKeyLoader systemTenantPublicKeyLoader;
	private final BallotBoxHolderInitializer ballotBoxHolderInitializer;
	private final BallotBoxGenerator ballotBoxGenerator;

	private final BallotBoxParametersHolderAdapter ballotBoxParametersHolderAdapter;

	private final String tenantId;
	private final String ballotBoxCertificateProperties;

	public BallotBoxDataGeneratorService(final BallotBoxRepository ballotBoxRepository, final ElectionEventRepository electionEventRepository,
			final PathResolver pathResolver, final SystemTenantPublicKeyLoader systemTenantPublicKeyLoader,
			final BallotBoxGenerator ballotBoxGenerator, final BallotBoxParametersHolderAdapter ballotBoxParametersHolderAdapter,
			final BallotBoxHolderInitializer ballotBoxHolderInitializer,
			@Value("${tenantID}")
			final String tenantId,
			@Value("${ballotbox.certificate.properties}")
			final String ballotBoxCertificateProperties) {
		this.ballotBoxRepository = ballotBoxRepository;
		this.electionEventRepository = electionEventRepository;
		this.pathResolver = pathResolver;
		this.systemTenantPublicKeyLoader = systemTenantPublicKeyLoader;
		this.tenantId = tenantId;
		this.ballotBoxCertificateProperties = ballotBoxCertificateProperties;
		this.ballotBoxParametersHolderAdapter = ballotBoxParametersHolderAdapter;
		this.ballotBoxGenerator = ballotBoxGenerator;
		this.ballotBoxHolderInitializer = ballotBoxHolderInitializer;
	}

	/**
	 * This method generates all the data for a ballot box.
	 *
	 * @param id              The identifier of the ballot box for which to generate the data.
	 * @param electionEventId The identifier of the election event to whom this ballot box belongs.
	 * @return a bean containing information about the result of the generation.
	 */
	public DataGeneratorResponse generate(final String ballotBoxId, final String electionEventId) throws IOException {
		// some basic validation of the input
		DataGeneratorResponse result = new DataGeneratorResponse();
		if (StringUtils.isEmpty(ballotBoxId)) {
			result.setSuccessful(false);
			return result;
		}

		String ballotBoxAsJson = ballotBoxRepository.find(ballotBoxId);
		// simple check if exists data
		if (JsonConstants.EMPTY_OBJECT.equals(ballotBoxAsJson)) {
			result.setSuccessful(false);
			return result;
		}

		JsonObject ballotBox = JsonUtils.getJsonObject(ballotBoxAsJson);
		String ballotId = ballotBox.getJsonObject(JsonConstants.BALLOT).getString(JsonConstants.ID);

		// The election event is retrieved in order to check later some settings
		String electionEventAsJson = electionEventRepository.find(electionEventId);
		if (JsonConstants.EMPTY_OBJECT.equals(electionEventAsJson)) {
			result.setSuccessful(false);
			return result;
		}
		JsonObject electionEvent = JsonUtils.getJsonObject(electionEventAsJson);

		Path configPath = pathResolver.resolve(Constants.CONFIG_FILES_BASE_DIR);
		Path configElectionEventPath = configPath.resolve(electionEventId);

		CreateBallotBoxesInput input = new CreateBallotBoxesInput();
		input.setBallotBoxID(ballotBoxId);
		input.setBallotID(ballotId);
		input.setAlias(ballotBox.getString(JsonConstants.ALIAS));
		input.setElectoralAuthorityID(ballotBox.getJsonObject(JsonConstants.ELECTORAL_AUTHORITY).getString(JsonConstants.ID));
		input.setOutputFolder(configElectionEventPath.toString());
		input.setKeyForProtectingKeystorePassword(getPublicKeyForProtectingKeystorePassword());
		input.setTest(ballotBox.getString(JsonConstants.TEST));
		input.setGracePeriod(ballotBox.getString(JsonConstants.GRACE_PERIOD));
		input.setBallotBoxCertificateProperties(getCertificateProperties());

		LOGGER.debug("------------------------------ Dates in BB");
		input.setStart(ballotBox.getString(JsonConstants.DATE_FROM));
		input.setEnd(ballotBox.getString(JsonConstants.DATE_TO));
		input.setValidityPeriod(electionEvent.getJsonObject(JsonConstants.SETTINGS).getInt(JsonConstants.CERTIFICATES_VALIDITY_PERIOD));
		input.setWriteInAlphabet(electionEvent.getJsonObject(JsonConstants.SETTINGS).getString(JsonConstants.WRITE_IN_ALPHABET));
		LOGGER.debug("Start {}", input.getStart());
		LOGGER.debug("End {}", input.getEnd());
		LOGGER.debug("------------------------------ End Dates in BB");

		final BallotBoxParametersHolder holder = ballotBoxParametersHolderAdapter.adapt(input);
		try {
			createBallotBoxes(holder);
		} catch (ConfigurationEngineException e) {
			LOGGER.error(String.format("Error creating ballot box. [ballotId=%s, ballotBoxId=%s]", ballotId, ballotBoxId), e);
			result.setSuccessful(false);
		}

		return result;
	}

	@VisibleForTesting
	public BallotBoxesServiceOutput createBallotBoxes(BallotBoxParametersHolder ballotBoxHolder) {

		try {
			LOGGER.info("Loading required certificates and private keys...");

			try (InputStream is = getKeysConfiguration()) {
				ballotBoxHolderInitializer.init(ballotBoxHolder, is);
			}

			LOGGER.info("Creating ballot boxes...");

			final BallotBoxesServiceOutput boxesServiceOutput = ballotBoxGenerator.generate(ballotBoxHolder);

			LOGGER.info("The ballot boxes were successfully created. They can be found in:");
			LOGGER.info(TAB_LOG, boxesServiceOutput.getOutputPath());

			return boxesServiceOutput;

		} catch (Exception e) {
			throw new CreateBallotBoxesException(e);
		}
	}

	private InputStream getKeysConfiguration() throws FileNotFoundException {
		// get inputstream to keys_config.json from classpath
		String resourceName = "/" + Constants.KEYS_CONFIG_FILENAME;
		final InputStream resourceAsStream = this.getClass().getResourceAsStream(resourceName);
		if (resourceAsStream == null) {
			throw new FileNotFoundException(String.format("Resource file '%s' was not found on the classpath", resourceName));
		}
		return resourceAsStream;
	}

	private Properties getCertificateProperties() throws IOException {

		LOGGER.info("Obtaining certificate properties from the following paths:");
		LOGGER.info(" {}", ballotBoxCertificateProperties);

		Properties loadedBallotBoxCertificateProperties = getCertificateParameters(ballotBoxCertificateProperties);
		LOGGER.info("Obtained certificate properties");

		return loadedBallotBoxCertificateProperties;
	}

	private Properties getCertificateParameters(String path) throws IOException {
		final Properties props = new Properties();
		try (FileInputStream fis = new FileInputStream(path)) {
			props.load(fis);
		}
		return props;
	}

	private String getPublicKeyForProtectingKeystorePassword() throws IOException {

		return systemTenantPublicKeyLoader.load(tenantId, "EI", Type.ENCRYPTION);
	}
}
