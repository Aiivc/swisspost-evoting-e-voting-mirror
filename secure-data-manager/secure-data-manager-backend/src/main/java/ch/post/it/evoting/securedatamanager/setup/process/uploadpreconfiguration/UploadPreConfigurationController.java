/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.uploadpreconfiguration;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.InputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowService;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStatus;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep;

@RestController
@RequestMapping("/sdm-setup/upload-pre-configuration")
@ConditionalOnProperty("role.isSetup")
public class UploadPreConfigurationController {

	private static final Logger LOGGER = LoggerFactory.getLogger(UploadPreConfigurationController.class);
	private final UploadPreConfigurationService uploadPreConfigurationService;

	private final WorkflowService workflowService;

	public UploadPreConfigurationController(final UploadPreConfigurationService uploadPreConfigurationService,
			final WorkflowService workflowService) {
		this.uploadPreConfigurationService = uploadPreConfigurationService;
		this.workflowService = workflowService;
	}

	@PostMapping()
	public void uploadConfiguration(
			@RequestParam("file")
			final MultipartFile configurationFile
	) {
		checkNotNull(configurationFile);

		LOGGER.debug("Uploading the configuration of the election event...");

		workflowService.notify(WorkflowStep.UPLOAD_PRE_CONFIGURATION, WorkflowStatus.IN_PROGRESS);

		try (final InputStream configurationFileInputStream = configurationFile.getInputStream()) {
			uploadPreConfigurationService.uploadConfiguration(configurationFileInputStream);
		} catch (final Exception e) {
			LOGGER.error("The upload of the configuration of the election event failed.");
			workflowService.notify(WorkflowStep.UPLOAD_PRE_CONFIGURATION, WorkflowStatus.ERROR);
			return;
		}

		workflowService.notify(WorkflowStep.UPLOAD_PRE_CONFIGURATION, WorkflowStatus.COMPLETE);

		LOGGER.info("The configuration of the election event has been uploaded.");
	}
}
