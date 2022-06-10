/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally;

import static ch.post.it.evoting.cryptolib.commons.validations.Validate.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.ControlComponentShufflePayload;
import ch.post.it.evoting.securedatamanager.commons.Constants;
import ch.post.it.evoting.securedatamanager.services.infrastructure.PathResolver;

@Repository
public class ControlComponentShufflePayloadFileRepository extends MixnetPayloadFileRepository {

	@Autowired
	public ControlComponentShufflePayloadFileRepository(
			@Value("${shufflePayload.filePrefix:controlComponentShufflePayload_}")
			final String filePrefix, final ObjectMapper objectMapper, final PathResolver payloadResolver) {
		super(filePrefix, objectMapper, payloadResolver);
	}

	/**
	 * Gets the control component shuffle payload stored on the filesystem for the given election event, ballot, ballot box, control component combination.
	 *
	 * @return the ControlComponentShufflePayload object read from the stored file.
	 * @throws NullPointerException     if any of the inputs is null.
	 * @throws IllegalArgumentException if any of the inputs is not valid.
	 * @see PathResolver to get the resolved file Path.
	 */
	public ControlComponentShufflePayload getPayload(final String electionEventId, final String ballotId, final String ballotBoxId,
			final int controlComponentNodeId) {
		checkNotNull(electionEventId);
		checkNotNull(ballotId);
		checkNotNull(ballotBoxId);
		validateUUID(electionEventId);
		validateUUID(ballotId);
		validateUUID(ballotBoxId);
		checkArgument(controlComponentNodeId >= Constants.NODE_IDS.first() && controlComponentNodeId <= Constants.NODE_IDS.last());

		final Path payloadPath = payloadPath(electionEventId, ballotId, ballotBoxId, controlComponentNodeId);

		try {
			return objectMapper.readValue(payloadPath.toFile(), ControlComponentShufflePayload.class);
		} catch (final IOException e) {
			throw new UncheckedIOException(
					String.format("Unable to read the control component shuffle payload file. [electionEventId: %s, ballotId: %s, ballotBoxId: %s, nodeId: %d]",
							electionEventId, ballotId, ballotBoxId, controlComponentNodeId), e);
		}
	}

	/**
	 * Saves the control component shuffle payload to the filesystem for the given election event, ballot, ballot box, control component combination.
	 *
	 * @return the path of the saved file.
	 * @throws NullPointerException     if any of the inputs is null.
	 * @throws IllegalArgumentException if any of the inputs is not valid.
	 * @see PathResolver to get the resolved file Path.
	 */
	public Path savePayload(final String electionEventId, final String ballotId, final String ballotBoxId,
			final ControlComponentShufflePayload payload) {
		return super.savePayload(electionEventId, ballotId, ballotBoxId, payload, payload.getNodeId());
	}
}
