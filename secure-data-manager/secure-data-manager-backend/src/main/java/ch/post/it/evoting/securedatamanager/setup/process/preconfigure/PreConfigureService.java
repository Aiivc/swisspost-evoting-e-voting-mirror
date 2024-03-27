/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.preconfigure;

import static ch.post.it.evoting.evotinglibraries.domain.validations.EncryptionParametersSeedValidation.validateSeed;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CONFIG_FILE_NAME_CONFIGURATION_ANONYMIZED;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.PRE_CONFIGURE;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.securedatamanager.setup.process.CantonConfigConfigFileRepository;
import ch.post.it.evoting.securedatamanager.shared.process.summary.ContestSummary;
import ch.post.it.evoting.securedatamanager.shared.process.summary.SummaryService;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowCompletableFutureRunner;

@Service
@ConditionalOnProperty("role.isSetup")
public class PreConfigureService {
	private static final Logger LOGGER = LoggerFactory.getLogger(PreConfigureService.class);
	private final PreConfigureRepository preConfigureRepository;
	private final CantonConfigConfigFileRepository cantonConfigConfigFileRepository;
	private final ElectionEventConfigService electionEventConfigService;
	private final WorkflowCompletableFutureRunner workflowCompletableFutureRunner;
	private final SummaryService summaryService;

	public PreConfigureService(
			final PreConfigureRepository preConfigureRepository,
			final CantonConfigConfigFileRepository cantonConfigConfigFileRepository,
			final ElectionEventConfigService electionEventConfigService,
			final WorkflowCompletableFutureRunner workflowCompletableFutureRunner,
			final SummaryService summaryService) {
		this.preConfigureRepository = preConfigureRepository;
		this.cantonConfigConfigFileRepository = cantonConfigConfigFileRepository;
		this.electionEventConfigService = electionEventConfigService;
		this.workflowCompletableFutureRunner = workflowCompletableFutureRunner;
		this.summaryService = summaryService;
	}

	/**
	 * Reads the configuration anonymized XML file.
	 *
	 * @return the serialized ContestSummary object.
	 */
	public ContestSummary getContestSummary() {
		return summaryService.getContestSummary();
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
	 * @param filename                     the configuration file name.
	 */
	public void uploadConfiguration(final InputStream configurationFileInputStream, final String filename) {
		LOGGER.debug("Uploading the configuration of the election event...");
		checkNotNull(filename);
		checkArgument(CONFIG_FILE_NAME_CONFIGURATION_ANONYMIZED.equals(filename),
				"The wrong file has been uploaded. [expectedFile: %s, uploadedFile: %s]", CONFIG_FILE_NAME_CONFIGURATION_ANONYMIZED, filename);

		cantonConfigConfigFileRepository.savePreConfiguration(configurationFileInputStream);

		LOGGER.info("The configuration of the election event has been uploaded.");
	}
}
