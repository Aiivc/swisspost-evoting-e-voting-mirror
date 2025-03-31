/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process.disputeresolver;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.controlcomponent.process.ElectionEventContextService;
import ch.post.it.evoting.controlcomponent.protocol.tally.mixonline.ExtractBallotBoxesOutput;
import ch.post.it.evoting.controlcomponent.protocol.tally.mixonline.ExtractBallotBoxesService;
import ch.post.it.evoting.domain.tally.disputeresolver.ControlComponentExtractedBallotBoxesPayload;
import ch.post.it.evoting.domain.tally.disputeresolver.ExtractedBallotBoxes;
import ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@Service
public class DisputeResolverService {

	private final ObjectMapper objectMapper;
	private final ExtractBallotBoxesService extractBallotBoxesService;
	private final ElectionEventContextService electionEventContextService;

	public DisputeResolverService(
			final ObjectMapper objectMapper,
			final ExtractBallotBoxesService extractBallotBoxesService,
			final ElectionEventContextService electionEventContextService) {
		this.objectMapper = objectMapper;
		this.extractBallotBoxesService = extractBallotBoxesService;
		this.electionEventContextService = electionEventContextService;
	}

	/**
	 * Extracts the ballot boxes for the given election event. The extraction can only be called once the election event has ended and is reserved for
	 * the exception dispute resolution process. The dispute resolution process comes into action when control components fail to agree on the list of
	 * confirmed votes, a prerequisite for initiating the tally process.
	 *
	 * @param electionEventId the election event id. Must be a valid UUID.
	 * @return the extracted ballot boxes as a {@code ExtractedBallotBoxes}.
	 * @throws FailedValidationException if {@code electionEventId} is not a valid UUID.
	 * @throws IllegalStateException     if the election event has not ended yet.
	 */
	public ExtractedBallotBoxes extract(final String electionEventId) {
		validateUUID(electionEventId);

		final ElectionEventContext electionEventContext = electionEventContextService.getElectionEventContext(electionEventId);
		final LocalDateTime electionEventFinishTime = electionEventContext.finishTime();
		final int maxGracePeriod = electionEventContext.verificationCardSetContexts().stream()
				.map(VerificationCardSetContext::getGracePeriod)
				.max(Integer::compareTo)
				.orElseThrow();
		checkState(LocalDateTimeUtils.now().isAfter(electionEventFinishTime.plusSeconds(maxGracePeriod)), "The election event has not ended yet.");

		final ExtractBallotBoxesOutput extractBallotBoxesOutput = extractBallotBoxesService.extractBallotBoxes(electionEventId);

		return new ExtractedBallotBoxes(
				extractBallotBoxesOutput.encryptionGroup(),
				extractBallotBoxesOutput.electionEventId(),
				extractBallotBoxesOutput.electionPublicKey(),
				extractBallotBoxesOutput.choiceReturnCodesEncryptionPublicKey(),
				extractBallotBoxesOutput.ccrChoiceReturnCodesEncryptionPublicKeys(),
				extractBallotBoxesOutput.verificationCardSets());
	}

	/**
	 * Writes the control component extracted ballot boxes payload to the file system.
	 *
	 * @param controlComponentExtractedBallotBoxesPayload the payload. Must be non-null.
	 * @throws NullPointerException if {@code controlComponentExtractedBallotBoxPayload} is null.
	 * @throws UncheckedIOException if the serialization to the files system fails.
	 */
	public void writeBallotBoxesPayload(final ControlComponentExtractedBallotBoxesPayload controlComponentExtractedBallotBoxesPayload) {
		checkNotNull(controlComponentExtractedBallotBoxesPayload);

		try {
			final byte[] payloadBytes = objectMapper.writeValueAsBytes(controlComponentExtractedBallotBoxesPayload);
			Files.write(Path.of("controlComponentExtractedBallotBoxesPayload.json"), payloadBytes);
		} catch (final IOException e) {
			throw new UncheckedIOException("Failed to serialize the control component extracted ballot box payload.", e);
		}
	}

}
