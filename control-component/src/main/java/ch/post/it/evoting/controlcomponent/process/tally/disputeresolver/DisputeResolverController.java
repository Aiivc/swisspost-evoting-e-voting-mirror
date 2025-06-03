/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process.tally.disputeresolver;

import static ch.post.it.evoting.evotinglibraries.domain.validations.TenantIdValidation.validateTenantId;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.domain.tally.disputeresolver.ControlComponentExtractedElectionEventPayload;
import ch.post.it.evoting.domain.tally.disputeresolver.ControlComponentExtractedVerificationCardsPayload;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextHolder;

/**
 * Endpoint used only for the dispute resolution process under exceptional circumstances. Not accessible under normal operation.
 */
@RestController
@RequestMapping("api/v1/disputeresolver")
public class DisputeResolverController {

	private final DisputeResolverExtractionService disputeResolverExtractionService;
	private final ContextHolder contextHolder;

	public DisputeResolverController(
			final DisputeResolverExtractionService disputeResolverExtractionService,
			final ContextHolder contextHolder) {
		this.disputeResolverExtractionService = disputeResolverExtractionService;
		this.contextHolder = contextHolder;
	}

	@GetMapping("tenants/{tenantId}/electionevents/{electionEventId}/electionevent/extraction")
	public ControlComponentExtractedElectionEventPayload extractElectionEvent(
			@PathVariable
			final String tenantId,
			@PathVariable
			final String electionEventId) {
		validateTenantId(tenantId);
		validateUUID(electionEventId);

		try {
			contextHolder.setTenantId(tenantId);
			return disputeResolverExtractionService.extractElectionEvent(electionEventId);
		} finally {
			contextHolder.clear();
		}
	}

	@GetMapping("tenants/{tenantId}/electionevents/{electionEventId}/verificationcards/extraction")
	public ControlComponentExtractedVerificationCardsPayload extractVerificationCards(
			@PathVariable
			final String tenantId,
			@PathVariable
			final String electionEventId) {
		validateTenantId(tenantId);
		validateUUID(electionEventId);

		try {
			contextHolder.setTenantId(tenantId);
			return disputeResolverExtractionService.extractVerificationCards(electionEventId);
		} finally {
			contextHolder.clear();
		}
	}

}
