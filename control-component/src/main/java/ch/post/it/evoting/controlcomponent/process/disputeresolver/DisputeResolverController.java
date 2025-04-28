/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process.disputeresolver;

import static ch.post.it.evoting.evotinglibraries.domain.validations.TenantIdValidation.validateTenantId;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.evotinglibraries.domain.common.ContextHolder;

/**
 * Endpoint used only for the dispute resolution process under exceptional circumstances. Not accessible under normal operation.
 */
@RestController
@RequestMapping("api/v1/disputeresolver")
public class DisputeResolverController {

	private static final Logger LOGGER = LoggerFactory.getLogger(DisputeResolverController.class);

	private final DisputeResolverService disputeResolverService;
	private final ContextHolder contextHolder;

	public DisputeResolverController(
			final DisputeResolverService disputeResolverService,
			final ContextHolder contextHolder) {
		this.disputeResolverService = disputeResolverService;
		this.contextHolder = contextHolder;
	}

	@GetMapping("tenants/{tenantId}/electionEvents/{electionEventId}/extract")
	public void extract(
			@PathVariable
			final String tenantId,
			@PathVariable
			final String electionEventId) {
		validateTenantId(tenantId);
		validateUUID(electionEventId);

		try {
			contextHolder.setTenantId(tenantId);

			disputeResolverService.extractElectionEvent(electionEventId);
			LOGGER.info("Extracted and saved election event. [electionEventId: {}]", electionEventId);

			disputeResolverService.extractConfirmedVerificationCards(electionEventId);
			LOGGER.info("Extracted and saved confirmed verification cards. [electionEventId: {}]", electionEventId);
		} finally {
			contextHolder.clear();
		}
	}

}
