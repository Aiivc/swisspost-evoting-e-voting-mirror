/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.ControlComponentBallotBoxPayload;
import ch.post.it.evoting.securedatamanager.services.infrastructure.PathResolver;

@Repository
public class ControlComponentBallotBoxPayloadFileRepository extends MixnetPayloadFileRepository {

	@Autowired
	public ControlComponentBallotBoxPayloadFileRepository(
			@Value("${shufflePayload.filePrefix:controlComponentBallotBoxPayload_}")
			final String filePrefix, final ObjectMapper objectMapper, final PathResolver payloadResolver) {
		super(filePrefix, objectMapper, payloadResolver);
	}

	/**
	 * Gets the control component ballot box payload stored on the filesystem for the given election event, ballot and ballot box combination.
	 *
	 * @return the MixnetInitialPayload object read from the stored file.
	 * @throws NullPointerException     if any of the inputs is null.
	 * @throws IllegalArgumentException if any of the inputs is not valid.
	 * @see PathResolver to get the resolved file Path.
	 */
	public ControlComponentBallotBoxPayload getPayload(final String electionEventId, final String ballotId, final String ballotBoxId) {
		validateUUID(electionEventId);
		validateUUID(ballotId);
		validateUUID(ballotBoxId);

		final Path payloadPath = payloadPath(electionEventId, ballotId, ballotBoxId, 0);

		try {
			return objectMapper.readValue(payloadPath.toFile(), ControlComponentBallotBoxPayload.class);
		} catch (final IOException e) {
			throw new UncheckedIOException(
					String.format("Unable to read the control component ballot box payload file [electionEventId: %s, ballotId: %s, ballotBoxId: %s]",
							electionEventId, ballotId, ballotBoxId), e);
		}
	}

	/**
	 * Saves the mix net initial payload to the filesystem for the given election event, ballot and ballot box.
	 *
	 * @return the path of the saved file.
	 * @throws NullPointerException     if any of the inputs is null.
	 * @throws IllegalArgumentException if any of the inputs is not valid.
	 * @see PathResolver to get the resolved file Path.
	 */
	public Path savePayload(final String electionEventId, final String ballotId, final String ballotBoxId, final ControlComponentBallotBoxPayload payload) {
		return super.savePayload(electionEventId, ballotId, ballotBoxId, payload, 0);
	}
}
