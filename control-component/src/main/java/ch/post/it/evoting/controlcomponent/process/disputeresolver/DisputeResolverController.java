/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process.disputeresolver;

import static ch.post.it.evoting.evotinglibraries.domain.validations.TenantIdValidation.validateTenantId;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import java.security.SignatureException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.tally.disputeresolver.ControlComponentExtractedBallotBoxesPayload;
import ch.post.it.evoting.domain.tally.disputeresolver.ExtractedBallotBoxes;
import ch.post.it.evoting.evotinglibraries.domain.common.ChannelSecurityContextData;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.multitenancy.multitenancy.ContextHolder;

/**
 * Endpoint used only for the dispute resolution process under exceptional circumstances. Not accessible under normal operation.
 */
@RestController
@RequestMapping("api/v1/disputeresolver")
public class DisputeResolverController {

	private static final Logger LOGGER = LoggerFactory.getLogger(DisputeResolverController.class);

	private final int nodeId;
	private final DisputeResolverService disputeResolverService;
	private final SignatureKeystore<Alias> signatureKeystoreService;
	private final ContextHolder contextHolder;

	public DisputeResolverController(
			@Value("${nodeID}")
			final int nodeId,
			final DisputeResolverService disputeResolverService,
			final SignatureKeystore<Alias> signatureKeystoreService,
			final ContextHolder contextHolder) {
		this.nodeId = nodeId;
		this.disputeResolverService = disputeResolverService;
		this.signatureKeystoreService = signatureKeystoreService;
		this.contextHolder = contextHolder;
	}

	@GetMapping("tenants/{tenantId}/electionEvents/{electionEventId}/extractBallotBoxes")
	public void extractBallotBoxes(
			@PathVariable
			final String tenantId,
			@PathVariable
			final String electionEventId) {
		validateTenantId(tenantId);
		validateUUID(electionEventId);

		try {
			contextHolder.setTenantId(tenantId);

			final ExtractedBallotBoxes extractedBallotBoxes = disputeResolverService.extract(electionEventId);
			LOGGER.info("Extracted ballot boxes. [electionEventId: {}]", electionEventId);

			final ControlComponentExtractedBallotBoxesPayload controlComponentExtractedBallotBoxesPayload = new ControlComponentExtractedBallotBoxesPayload(
					nodeId, extractedBallotBoxes);

			final CryptoPrimitivesSignature cryptoPrimitivesSignature = generateSignature(electionEventId,
					controlComponentExtractedBallotBoxesPayload);
			controlComponentExtractedBallotBoxesPayload.setSignature(cryptoPrimitivesSignature);
			LOGGER.debug("Generated ballot boxes payload signature. [electionEventId: {}]", electionEventId);

			disputeResolverService.writeBallotBoxesPayload(controlComponentExtractedBallotBoxesPayload);
			LOGGER.info("Wrote ballot boxes payload to file. [electionEventId: {}]", electionEventId);
		} finally {
			contextHolder.clear();
		}
	}

	private CryptoPrimitivesSignature generateSignature(final String electionEventId,
			final ControlComponentExtractedBallotBoxesPayload controlComponentExtractedBallotBoxesPayload) {

		final int payloadNodeId = controlComponentExtractedBallotBoxesPayload.getNodeId();

		final Hashable additionalContextData = ChannelSecurityContextData.controlComponentExtractedBallotBoxes(payloadNodeId, electionEventId);
		try {
			final ImmutableByteArray signature = signatureKeystoreService.generateSignature(controlComponentExtractedBallotBoxesPayload,
					additionalContextData);
			return new CryptoPrimitivesSignature(signature);
		} catch (final SignatureException e) {
			throw new IllegalStateException(String.format("Failed to generate Extracted Ballot Boxes Payload signature [%s, %s]",
					controlComponentExtractedBallotBoxesPayload.getClass().getSimpleName(), additionalContextData), e);
		}
	}

}
