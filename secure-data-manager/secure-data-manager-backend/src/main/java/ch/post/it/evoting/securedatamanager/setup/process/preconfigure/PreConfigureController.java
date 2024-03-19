/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.preconfigure;

import java.io.InputStream;
import org.springframework.web.multipart.MultipartFile;
import static com.google.common.base.Preconditions.checkNotNull;

import static ch.post.it.evoting.evotinglibraries.domain.validations.EncryptionParametersSeedValidation.validateSeed;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.securedatamanager.shared.process.summary.ContestSummary;

import org.springframework.web.bind.annotation.RequestParam;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStatus;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep;

@RestController
@RequestMapping("/sdm-setup/pre-configure")
@ConditionalOnProperty("role.isSetup")
public class PreConfigureController {
	private static final Logger LOGGER = LoggerFactory.getLogger(PreConfigureController.class);
	private final PreConfigureService preConfigureService;

	public PreConfigureController(final PreConfigureService preConfigureService) {
		this.preConfigureService = preConfigureService;
	}

	@PostMapping()
	@ResponseStatus(value = HttpStatus.CREATED)
	public void preconfigureElectionEvent(
			@RequestBody
			final String seed) {
		validateSeed(seed);

		LOGGER.debug("Starting pre-configuration... [seed: {}]", seed);

		preConfigureService.preConfigureElectionEvent(seed);

		LOGGER.info("The pre-configuration has been started.");
	}

	@GetMapping(produces = APPLICATION_JSON_VALUE)
	public ContestSummary getContestSummary() {
		return preConfigureService.getContestSummary();
	}

	@PostMapping("upload")
	public void uploadConfiguration(
			@RequestParam("file")
			final MultipartFile configurationFile
	) {
		checkNotNull(configurationFile);

		LOGGER.debug("Uploading the configuration of the election event...");

		try (final InputStream configurationFileInputStream = configurationFile.getInputStream()) {
			preConfigureService.uploadConfiguration(configurationFileInputStream);
		} catch (final Exception e) {
			LOGGER.error("The upload of the configuration of the election event failed.", e);
			return;
		}

		LOGGER.info("The configuration of the election event has been uploaded.");
	}
}
