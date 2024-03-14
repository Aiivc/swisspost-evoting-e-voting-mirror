/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.preconfigure;

import java.io.InputStream;

import static ch.post.it.evoting.evotinglibraries.domain.validations.EncryptionParametersSeedValidation.validateSeed;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.PRE_CONFIGURE;
import static com.google.common.base.Preconditions.checkState;

import java.io.IOException;
import java.io.UncheckedIOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.securedatamanager.setup.process.CantonConfigConfigFileRepository;
import ch.post.it.evoting.securedatamanager.setup.process.CantonConfigConfigService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowCompletableFutureRunner;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowService;

@Service
@ConditionalOnProperty("role.isSetup")
public class PreConfigureService {
	private static final Logger LOGGER = LoggerFactory.getLogger(PreConfigureService.class);
	private final WorkflowService workflowService;
	private final ElectionEventService electionEventService;
	private final PreConfigureRepository preConfigureRepository;
	private final CantonConfigConfigService cantonConfigConfigService;
	private final ElectionEventConfigService electionEventConfigService;
	private final WorkflowCompletableFutureRunner workflowCompletableFutureRunner;
	private final CantonConfigConfigFileRepository cantonConfigConfigFileRepository;

	public PreConfigureService(
			final WorkflowService workflowService,
			final ElectionEventService electionEventService,
			final PreConfigureRepository preConfigureRepository,
			final CantonConfigConfigService cantonConfigConfigService,
			final ElectionEventConfigService electionEventConfigService,
			final WorkflowCompletableFutureRunner workflowCompletableFutureRunner,
			final CantonConfigConfigFileRepository cantonConfigConfigFileRepository) {
		this.workflowService = workflowService;
		this.electionEventService = electionEventService;
		this.preConfigureRepository = preConfigureRepository;
		this.cantonConfigConfigService = cantonConfigConfigService;
		this.electionEventConfigService = electionEventConfigService;
		this.workflowCompletableFutureRunner = workflowCompletableFutureRunner;
		this.cantonConfigConfigFileRepository = cantonConfigConfigFileRepository;
	}

	/**
	 * Reads the configuration anonymized XML file.
	 *
	 * @return the serialized Configuration object.
	 */
	public Configuration getConfiguration() {
		final Configuration configuration;
		if (workflowService.isStepComplete(PRE_CONFIGURE)) {
			final String electionEventId = electionEventService.findElectionEventId();
			configuration = cantonConfigConfigService.load(electionEventId);
		} else {
			configuration = cantonConfigConfigFileRepository.loadPreConfiguration()
					.orElseThrow(() -> new IllegalArgumentException(
							"A configuration-anonymized.xml file in sdm/input is needed for the election event pre-configuration."));
		}

		checkState(configuration.getHeader().getVoterTotal() == configuration.getRegister().getVoter().size(),
				"The counted number of voters in the configuration-anonymized does not equal the voter total.");

		return configuration;
	}

	/**
	 * Implements the preconfigure process:
	 * <ul>
	 *     <li>creates the election_config.json file,</li>
	 *     <li>loads the database from the election_config,</li>
	 *     <li>creates the election event.</li>
	 * </ul>
	 *
	 * @param seed the encryption parameters seed. Must be non-null and a valid seed.
	 */
	public void preConfigureElectionEvent(final String seed) {
		validateSeed(seed);

		workflowCompletableFutureRunner.run(PRE_CONFIGURE, () -> {
			final String electionEventId;
			try {
				LOGGER.debug("Creating the elections_config file...");
				electionEventId = preConfigureRepository.createElectionsConfig();
				LOGGER.info("Successfully created the elections_config. [electionEventId: {}]", electionEventId);

				LOGGER.debug("Reading and saving configuration from elections_config file...");
				preConfigureRepository.loadElectionEventInDatabase();
				LOGGER.info("Successfully saved the elections_config. [electionEventId: {}]", electionEventId);
			} catch (final IOException e) {
				throw new UncheckedIOException(e);
			}

			LOGGER.debug("Creating the election event...");
			electionEventConfigService.create(electionEventId, seed);
			LOGGER.info("Successfully created the election event. [electionEventId: {}]", electionEventId);
		});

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
