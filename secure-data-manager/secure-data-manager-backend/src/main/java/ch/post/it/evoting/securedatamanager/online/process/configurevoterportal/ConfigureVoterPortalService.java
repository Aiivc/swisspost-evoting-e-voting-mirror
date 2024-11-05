/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online.process.configurevoterportal;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.CONFIGURE_VOTER_PORTAL;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.domain.configuration.VoterPortalConfigPayload;
import ch.post.it.evoting.securedatamanager.online.WebClientFactory;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStepRunner;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowTask;

import reactor.core.publisher.Mono;

@Service
@ConditionalOnProperty(prefix = "role", name = { "isSetup", "isTally" }, havingValue = "false")
public class ConfigureVoterPortalService {

	private final WorkflowStepRunner workflowStepRunner;
	private final WebClientFactory webClientFactory;
	private static final Logger LOGGER = LoggerFactory.getLogger(ConfigureVoterPortalService.class);

	public ConfigureVoterPortalService(
			final WorkflowStepRunner workflowStepRunner,
			final WebClientFactory webClientFactory) {
		this.workflowStepRunner = workflowStepRunner;
		this.webClientFactory = webClientFactory;
	}

	@Cacheable("voterPortalConfig")
	public VoterPortalConfigPayload getVoterPortalConfiguration(final String electionEventId) {
		validateUUID(electionEventId);

		final Optional<VoterPortalConfigPayload> response = webClientFactory.getWebClient(
						String.format("Request for uploading voter portal configuration payload failed. [electionEventId: %s]", electionEventId))
				.get()
				.uri(uriBuilder -> uriBuilder.path(
						"api/v1/configuration/voterportalconfig/electionevent/{electionEventId}").build(electionEventId))
				.exchangeToMono(res -> {
					if (res.statusCode() == HttpStatus.OK) {
						return res.bodyToMono(VoterPortalConfigPayload.class);
					} else if (res.statusCode() == HttpStatus.NOT_FOUND) {
						return Mono.empty();
					} else {
						return res.createException().flatMap(Mono::error);
					}
				})
				.blockOptional();

		return response.orElse(null);
	}

	@CacheEvict(value = "voterPortalConfig", key = "#electionEventId")
	public void setVoterPortalConfiguration(final String electionEventId, final VoterPortalConfigPayload voterPortalConfigPayload) {
		validateUUID(electionEventId);
		checkNotNull(voterPortalConfigPayload);

		LOGGER.debug("Uploading the voter portal configuration... [electionEventId: {}]", electionEventId);

		final WorkflowTask workflowTask = new WorkflowTask(
				() -> performUpload(electionEventId, voterPortalConfigPayload),
				() -> LOGGER.info("Upload of voter portal configuration successful. [electionEventId: {}]", electionEventId),
				throwable -> LOGGER.error("Upload of voter portal configuration failed. [electionEventId: {}]", electionEventId, throwable)
		);

		workflowStepRunner.run(CONFIGURE_VOTER_PORTAL, workflowTask);
	}

	private void performUpload(final String electionEventId, final VoterPortalConfigPayload voterPortalConfigPayload) {
		final ResponseEntity<Void> response = webClientFactory.getWebClient(
						String.format("Request for uploading voter portal configuration payload failed. [electionEventId: %s]", electionEventId))
				.post()
				.uri(uriBuilder -> uriBuilder.path(
						"api/v1/configuration/voterportalconfig/electionevent/{electionEventId}").build(electionEventId))
				.body(Mono.just(voterPortalConfigPayload), VoterPortalConfigPayload.class)
				.exchangeToMono(res -> {
					if (res.statusCode() == HttpStatus.PRECONDITION_FAILED) {
						throw new IllegalStateException(String.format("Invalid voter portal configuration. [electionEventId: %s]", electionEventId));
					} else {
						return res.toBodilessEntity();
					}
				})
				.block();
		checkState(checkNotNull(response).getStatusCode().is2xxSuccessful());
	}

}
