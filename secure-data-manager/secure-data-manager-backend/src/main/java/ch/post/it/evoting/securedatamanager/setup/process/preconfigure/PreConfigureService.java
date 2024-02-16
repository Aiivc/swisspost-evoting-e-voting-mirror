/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.preconfigure;

import static ch.post.it.evoting.evotinglibraries.domain.validations.EncryptionParametersSeedValidation.validateSeed;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.PRE_CONFIGURE;
import static com.google.common.base.Preconditions.checkState;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.securedatamanager.setup.process.CantonConfigConfigFileRepository;
import ch.post.it.evoting.securedatamanager.setup.process.CantonConfigConfigService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowService;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStatus;

@Service
@ConditionalOnProperty("role.isSetup")
public class PreConfigureService {
	private static final Logger LOGGER = LoggerFactory.getLogger(PreConfigureService.class);
	private final ExecutorService executorService;
	private final WorkflowService workflowService;
	private final ElectionEventService electionEventService;
	private final PreConfigureRepository preConfigureRepository;
	private final CantonConfigConfigService cantonConfigConfigService;
	private final ElectionEventConfigService electionEventConfigService;
	private final CantonConfigConfigFileRepository cantonConfigConfigFileRepository;

	public PreConfigureService(
			final ExecutorService executorService,
			final WorkflowService workflowService,
			final ElectionEventService electionEventService,
			final PreConfigureRepository preConfigureRepository,
			final CantonConfigConfigService cantonConfigConfigService,
			final ElectionEventConfigService electionEventConfigService,
			final CantonConfigConfigFileRepository cantonConfigConfigFileRepository) {
		this.executorService = executorService;
		this.workflowService = workflowService;
		this.electionEventService = electionEventService;
		this.preConfigureRepository = preConfigureRepository;
		this.cantonConfigConfigService = cantonConfigConfigService;
		this.electionEventConfigService = electionEventConfigService;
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

		LOGGER.debug("Starting the workflow step [{}]...", PRE_CONFIGURE.name());
		workflowService.notify(PRE_CONFIGURE, WorkflowStatus.IN_PROGRESS);

		CompletableFuture.runAsync(() -> {
					final String electionEventId;
					try {
						LOGGER.debug("Creating the elections_config file...");
						electionEventId = preConfigureRepository.createElectionsConfig();
						LOGGER.info("Successfully created the elections_config. [electionEventId: {}]", electionEventId);

						LOGGER.debug("Reading and saving configuration from elections_config file...");
						preConfigureRepository.loadElectionEventInDatabase();
						LOGGER.info("Successfully saved the elections_config. [electionEventId: {}]", electionEventId);
					} catch (IOException e) {
						throw new UncheckedIOException(e);
					}

					LOGGER.debug("Creating the election event...");
					electionEventConfigService.create(electionEventId, seed);
					LOGGER.info("Successfully created the election event. [electionEventId: {}]", electionEventId);
				}, executorService)
				.thenRun(() -> {
					LOGGER.info("The workflow step [{}] has been successfully processed.", PRE_CONFIGURE.name());
					workflowService.notify(PRE_CONFIGURE, WorkflowStatus.COMPLETE);
				})
				.exceptionally(throwable -> {
					LOGGER.error("The workflow step [{}] has failed.", PRE_CONFIGURE.name());
					workflowService.notify(PRE_CONFIGURE, WorkflowStatus.ERROR);
					throw new IllegalStateException(
							String.format("The workflow step [%s] failed.", PRE_CONFIGURE.name()), throwable);
				});

	}
}
