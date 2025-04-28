/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process.disputeresolver;

import static ch.post.it.evoting.domain.Constants.CONTROL_COMPONENT_EXTRACTED_CONFIRMED_VERIFICATION_CARDS_PAYLOAD_NAME_FORMAT;
import static ch.post.it.evoting.domain.Constants.CONTROL_COMPONENT_EXTRACTED_ELECTION_EVENT_PAYLOAD_NAME_FORMAT;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SignatureException;
import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.controlcomponent.process.ElectionEventContextService;
import ch.post.it.evoting.controlcomponent.protocol.preliminaries.extractedelectionevent.ExtractElectionEventService;
import ch.post.it.evoting.controlcomponent.protocol.tally.mixonline.disputeresolver.ExtractConfirmedVerificationCardsService;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.tally.disputeresolver.ControlComponentExtractedConfirmedVerificationCardsPayload;
import ch.post.it.evoting.domain.tally.disputeresolver.ControlComponentExtractedElectionEventPayload;
import ch.post.it.evoting.domain.tally.disputeresolver.ExtractedConfirmedVerificationCard;
import ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils;
import ch.post.it.evoting.evotinglibraries.domain.common.ChannelSecurityContextData;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent.ExtractedElectionEvent;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.domain.signature.SignedPayload;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@Service
public class DisputeResolverService {

	private static final Logger LOGGER = LoggerFactory.getLogger(DisputeResolverService.class);

	private final int nodeId;
	private final ObjectMapper objectMapper;
	private final SignatureKeystore<Alias> signatureKeystoreService;
	private final ExtractElectionEventService extractElectionEventService;
	private final ExtractConfirmedVerificationCardsService extractConfirmedVerificationCardsService;
	private final ElectionEventContextService electionEventContextService;

	public DisputeResolverService(
			@Value("${nodeID}")
			final int nodeId,
			final ObjectMapper objectMapper,
			final SignatureKeystore<Alias> signatureKeystoreService,
			final ExtractElectionEventService extractElectionEventService,
			final ExtractConfirmedVerificationCardsService extractConfirmedVerificationCardsService,
			final ElectionEventContextService electionEventContextService) {
		this.nodeId = nodeId;
		this.objectMapper = objectMapper;
		this.signatureKeystoreService = signatureKeystoreService;
		this.extractElectionEventService = extractElectionEventService;
		this.extractConfirmedVerificationCardsService = extractConfirmedVerificationCardsService;
		this.electionEventContextService = electionEventContextService;
	}

	/**
	 * Extracts the election event and writes it to the file system. The extraction can only be called once the election event has ended and is
	 * reserved for the exception dispute resolution process.
	 * <p>
	 * The dispute resolution process comes into action when control components fail to agree on the list of confirmed votes, a prerequisite for
	 * initiating the tally process.
	 *
	 * @param electionEventId the election event id. Must be a valid UUID.
	 * @throws FailedValidationException if {@code electionEventId} is not a valid UUID.
	 * @throws IllegalStateException     if the election event has not ended yet.
	 */
	public void extractElectionEvent(final String electionEventId) {
		validateUUID(electionEventId);

		final ElectionEventContext electionEventContext = electionEventContextService.getElectionEventContext(electionEventId);
		final LocalDateTime electionEventFinishTime = electionEventContext.finishTime();
		final int maxGracePeriod = electionEventContext.verificationCardSetContexts().stream()
				.map(VerificationCardSetContext::getGracePeriod)
				.max(Integer::compareTo)
				.orElseThrow();
		checkState(LocalDateTimeUtils.now().isAfter(electionEventFinishTime.plusSeconds(maxGracePeriod)), "The election event has not ended yet.");

		final ExtractedElectionEvent extractedElectionEvent = extractElectionEventService.extractElectionEvent(electionEventId);
		LOGGER.info("Extracted election event. [electionEventId: {}]", electionEventId);

		final ControlComponentExtractedElectionEventPayload controlComponentExtractedElectionEventPayload = new ControlComponentExtractedElectionEventPayload(
				nodeId, extractedElectionEvent);

		final Hashable additionalContextData = ChannelSecurityContextData.controlComponentExtractedElectionEvent(nodeId, electionEventId);
		final CryptoPrimitivesSignature cryptoPrimitivesSignature = generateSignature(additionalContextData,
				controlComponentExtractedElectionEventPayload);
		controlComponentExtractedElectionEventPayload.setSignature(cryptoPrimitivesSignature);
		LOGGER.debug("Generated Extracted Election Event payload signature. [electionEventId: {}]", electionEventId);

		final String fileName = String.format(CONTROL_COMPONENT_EXTRACTED_ELECTION_EVENT_PAYLOAD_NAME_FORMAT, nodeId);
		writePayload(fileName, controlComponentExtractedElectionEventPayload);
		LOGGER.info("Write Extracted Election Event payload to file. [electionEventId: {}]", electionEventId);
	}

	/**
	 * Extracts the confirmed verification cards and writes them to the file system. The extraction can only be called once the election event has
	 * ended and is reserved for the exception dispute resolution process.
	 * <p>
	 * The dispute resolution process comes into action when control components fail to agree on the list of confirmed votes, a prerequisite for
	 * initiating the tally process.
	 *
	 * @param electionEventId the election event id. Must be a valid UUID.
	 * @throws FailedValidationException if {@code electionEventId} is not a valid UUID.
	 * @throws IllegalStateException     if the election event has not ended yet.
	 */
	public void extractConfirmedVerificationCards(final String electionEventId) {
		validateUUID(electionEventId);

		final ElectionEventContext electionEventContext = electionEventContextService.getElectionEventContext(electionEventId);
		final LocalDateTime electionEventFinishTime = electionEventContext.finishTime();
		final int maxGracePeriod = electionEventContext.verificationCardSetContexts().stream()
				.map(VerificationCardSetContext::getGracePeriod)
				.max(Integer::compareTo)
				.orElseThrow();
		checkState(LocalDateTimeUtils.now().isAfter(electionEventFinishTime.plusSeconds(maxGracePeriod)), "The election event has not ended yet.");

		final ImmutableMap<String, ImmutableList<ExtractedConfirmedVerificationCard>> extractedConfirmedVerificationCards = extractConfirmedVerificationCardsService.extractConfirmedVerificationCards(
				electionEventId);
		LOGGER.info("Extracted confirmed verification cards. [electionEventId: {}]", electionEventId);

		final ControlComponentExtractedConfirmedVerificationCardsPayload controlComponentExtractedConfirmedVerificationCardsPayload = new ControlComponentExtractedConfirmedVerificationCardsPayload(
				electionEventContext.encryptionGroup(), electionEventId, nodeId, extractedConfirmedVerificationCards);

		final Hashable additionalContextData = ChannelSecurityContextData.controlComponentExtractedConfirmedVerificationCards(nodeId,
				electionEventId);
		final CryptoPrimitivesSignature cryptoPrimitivesSignature = generateSignature(additionalContextData,
				controlComponentExtractedConfirmedVerificationCardsPayload);
		controlComponentExtractedConfirmedVerificationCardsPayload.setSignature(cryptoPrimitivesSignature);
		LOGGER.debug("Generated Extracted Confirmed Verification Cards payload signature. [electionEventId: {}]", electionEventId);

		final String fileName = String.format(CONTROL_COMPONENT_EXTRACTED_CONFIRMED_VERIFICATION_CARDS_PAYLOAD_NAME_FORMAT, nodeId);
		writePayload(fileName, controlComponentExtractedConfirmedVerificationCardsPayload);
		LOGGER.info("Write Extracted Confirmed Verification Cards payload to file. [electionEventId: {}]", electionEventId);
	}

	/**
	 * Signs the payload with the additional context data.
	 *
	 * @param additionalContextData the additional context data. Must be non-null.
	 * @param payload               the payload to sign. Must be non-null.
	 * @param <T>                   the payload type. Must extend {@link SignedPayload}.
	 * @return the signature of the payload.
	 * @throws NullPointerException if any parameter is null.
	 * @throws UncheckedIOException if the generation of the payload signature fails.
	 */
	private <T extends SignedPayload> CryptoPrimitivesSignature generateSignature(final Hashable additionalContextData, final T payload) {
		checkNotNull(additionalContextData);
		checkNotNull(payload);

		try {
			final ImmutableByteArray signature = signatureKeystoreService.generateSignature(payload, additionalContextData);
			return new CryptoPrimitivesSignature(signature);
		} catch (final SignatureException e) {
			throw new IllegalStateException(
					String.format("Failed to generate payload signature. [payload: %s, additionalContextData: %s]",
							payload.getClass().getSimpleName(), additionalContextData), e);
		}
	}

	/**
	 * Writes the payload to the file system.
	 *
	 * @param payload the payload to write. Must be non-null.
	 * @param <T>     the payload type. Must extend {@link SignedPayload}.
	 * @throws NullPointerException if {@code payload} is null.
	 * @throws UncheckedIOException if the serialization to the files system fails.
	 */
	private <T extends SignedPayload> void writePayload(final String fileName, final T payload) {
		checkNotNull(payload);

		try {
			final byte[] payloadBytes = objectMapper.writeValueAsBytes(payload);
			Files.write(Path.of(fileName), payloadBytes);
		} catch (final IOException e) {
			throw new UncheckedIOException(String.format("Failed to serialize payload. [payload: %s]", payload.getClass().getSimpleName()), e);
		}
	}

}
