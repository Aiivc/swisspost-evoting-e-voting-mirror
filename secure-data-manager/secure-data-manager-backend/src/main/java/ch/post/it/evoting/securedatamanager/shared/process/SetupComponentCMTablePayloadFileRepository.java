/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;
import static java.nio.file.Files.newDirectoryStream;
import static java.nio.file.Files.newInputStream;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

import ch.post.it.evoting.domain.configuration.SetupComponentCMTablePayload;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.shared.Constants;

@Repository
public class SetupComponentCMTablePayloadFileRepository {

	private static final Logger LOGGER = LoggerFactory.getLogger(SetupComponentCMTablePayloadFileRepository.class);

	private final JsonMapper jsonMapper;
	private final PathResolver pathResolver;

	public SetupComponentCMTablePayloadFileRepository(
			final JsonMapper jsonMapper,
			final PathResolver pathResolver) {
		this.jsonMapper = jsonMapper;
		this.pathResolver = pathResolver;
	}

	/**
	 * Saves the setup component CMTable payload to the filesystem for the given election event and verification card set.
	 *
	 * @param payload the setup component CMTable payload to save. Must be non-null.
	 * @return the path of the saved file.
	 * @throws NullPointerException if any of the inputs is null.
	 * @see PathResolver to get the resolved file Path.
	 */
	public Path save(final SetupComponentCMTablePayload payload) {
		checkNotNull(payload);

		final String electionEventId = validateUUID(payload.getElectionEventId());
		final String verificationCardSetId = validateUUID(payload.getVerificationCardSetId());
		final int chunkId = payload.getChunkId();

		final Path payloadPath = payloadPath(electionEventId, verificationCardSetId, chunkId);
		final byte[] payloadBytes = jsonMapper.writeValueAsBytes(payload);

		try {
			final Path filePath = Files.write(payloadPath, payloadBytes);

			LOGGER.debug("Successfully persisted setup component CMTable payload. [electionEventId: {}, verificationCardSetId: {}, chunkId {}]",
					electionEventId, verificationCardSetId, chunkId);

			return filePath;
		} catch (final IOException e) {
			throw new UncheckedIOException(
					"Unable to write the setup component CMTable payload file. [electionEventId: %s, verificationCardSetId: %s, chunkId: %s]"
							.formatted(electionEventId, verificationCardSetId, chunkId), e);
		}
	}

	/**
	 * Finds a CMtable payload by {@code electionEventId}, {@code verificationCardSetId} and {@code chunkId}.
	 *
	 * @param electionEventId       the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId the verification card set id. Must be non-null and a valid UUID.
	 * @param chunkId               the chunk id. Must be greater than or equal to 0.
	 * @return an Optional with the setup component CMTable or {@link Optional#empty()} if no matching is found.
	 * @throws FailedValidationException if either {@code electionEventId} or {@code verificationCardSetId} is no a valid UUID.
	 * @throws NullPointerException      if any parameter is null.
	 * @throws IllegalArgumentException  if {@code chunkId} is negative.
	 */
	public Optional<SetupComponentCMTablePayload> findByElectionEventIdAndVerificationCardSetId(final String electionEventId,
			final String verificationCardSetId, final int chunkId) {

		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);
		checkArgument(chunkId >= 0);

		final Path file = payloadPath(electionEventId, verificationCardSetId, chunkId);

		LOGGER.debug("Retrieving CM table payload... [electionEventId: {}, verificationCardSetId: {}, chunkId: {}, path: {}]", electionEventId,
				verificationCardSetId, chunkId, file.toAbsolutePath());

		final SetupComponentCMTablePayload setupComponentCMTablePayload;
		try (final InputStream stream = newInputStream(file)) {
			setupComponentCMTablePayload = jsonMapper.readValue(stream, SetupComponentCMTablePayload.class);
		} catch (final IOException _) {
			return Optional.empty();
		}

		LOGGER.debug("Successfully retrieved CM table payload. [electionEventId: {}, verificationCardSetId: {}, chunkId: {}]", electionEventId,
				verificationCardSetId, chunkId);

		return Optional.of(setupComponentCMTablePayload);
	}

	/**
	 * Gets the payload chunk file size for a given verificationCardSetId. The result of this method is cached.
	 *
	 * @param electionEventId       the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId the verification card set id. Must be non-null and a valid UUID.
	 * @return the size of the file in bytes.
	 * @throws FailedValidationException if either {@code electionEventId} or {@code verificationCardSetId} is no a valid UUID.
	 * @throws NullPointerException      if any parameter is null.
	 * @throws IllegalStateException     if no payload is found.
	 */
	@Cacheable("setupComponentCMTablePayloadSizes")
	public long getPayloadSize(final String electionEventId, final String verificationCardSetId) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		LOGGER.debug("Calculating the SetupComponentCMTablePayload size. [electionEventId: {}, verificationCardSetId: {}]", electionEventId,
				verificationCardSetId);

		final Path path = payloadPath(electionEventId, verificationCardSetId, 0);
		checkState(Files.exists(path), "The required SetupComponentCMTablePayload file does not exist. [path: %s]", path.toAbsolutePath());

		return path.toFile().length();
	}

	/**
	 * Returns the number of payloads for given election event and verification card set.
	 *
	 * @param electionEventId       the election event identifier. Must be a non-null and a valid UUID.
	 * @param verificationCardSetId the verification card set identifier. Must be a non-null and a valid UUID.
	 * @return the number of payloads.
	 * @throws FailedValidationException if either {@code electionEventId} or {@code verificationCardSetId} is no a valid UUID.
	 * @throws NullPointerException      if any parameter is null.
	 */
	public int count(final String electionEventId, final String verificationCardSetId) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		int count = 0;
		try (final DirectoryStream<Path> files = getPayloadFiles(electionEventId, verificationCardSetId)) {
			for (
					@SuppressWarnings("unused")
					final Path file : files) {
				count++;
			}
		} catch (final IOException e) {
			throw new UncheckedIOException(e);
		}
		return count;
	}

	private DirectoryStream<Path> getPayloadFiles(final String electionEventId, final String verificationCardSetId) throws IOException {
		final Path folder = pathResolver.resolveVerificationCardSetPath(electionEventId, verificationCardSetId);
		final DirectoryStream.Filter<? super Path> filter = SetupComponentCMTablePayloadFileRepository::isPayloadFile;
		return newDirectoryStream(folder, filter);
	}

	private Path payloadPath(final String electionEventId, final String verificationCardSetId, final int chunkId) {
		final Path verificationCardSetPath = pathResolver.resolveVerificationCardSetPath(electionEventId, verificationCardSetId);
		return verificationCardSetPath.resolve(Constants.CONFIG_FILE_NAME_PREFIX_SETUP_COMPONENT_CM_TABLE_PAYLOAD + chunkId + Constants.JSON);
	}

	private static boolean isPayloadFile(final Path file) {
		final String name = file.getFileName().toString();
		return name.startsWith(Constants.CONFIG_FILE_NAME_PREFIX_SETUP_COMPONENT_CM_TABLE_PAYLOAD) && name.endsWith(Constants.JSON);
	}

}
