/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.infrastructure.cc;

import static java.nio.file.Files.createDirectories;
import static java.nio.file.Files.deleteIfExists;
import static java.nio.file.Files.exists;
import static java.nio.file.Files.newDirectoryStream;
import static java.nio.file.Files.newInputStream;
import static java.nio.file.Files.newOutputStream;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.DirectoryStream;
import java.nio.file.DirectoryStream.Filter;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.returncodes.SetupComponentVerificationDataPayload;
import ch.post.it.evoting.securedatamanager.commons.Constants;
import ch.post.it.evoting.securedatamanager.services.infrastructure.PathResolver;

/**
 * Manages the storage and retrieval of return code generation (for both choice return codes and vote cast return codes) request payloads stored on
 * the file system.
 */
@Repository
public class SetupComponentVerificationDataPayloadFileRepository {

	private static final Logger LOGGER = LoggerFactory.getLogger(SetupComponentVerificationDataPayloadFileRepository.class);

	private final ObjectMapper objectMapper;
	private final PathResolver pathResolver;

	@Autowired
	public SetupComponentVerificationDataPayloadFileRepository(
			final ObjectMapper objectMapper,
			final PathResolver pathResolver) {
		this.objectMapper = objectMapper;
		this.pathResolver = pathResolver;
	}

	/**
	 * Obtains the path where the pre-computed data is stored.
	 *
	 * @param electionEventId       the election event the payload belongs to
	 * @param verificationCardSetId the verification card set the payload was generated for
	 * @param chunkId               the chunk identifier
	 */
	private Path getStoragePath(final String electionEventId, final String verificationCardSetId, final int chunkId) {
		final String fileName = Constants.CONFIG_FILE_NAME_PREFIX_SETUP_COMPONENT_VERIFICATION_DATA_PAYLOAD + chunkId + Constants.JSON;
		return getVerificationCardSetFolder(electionEventId, verificationCardSetId).resolve(fileName);
	}

	private Path getVerificationCardSetFolder(final String electionEventId, final String verificationCardSetId) {
		return pathResolver.resolveVoteVerificationPath(electionEventId).resolve(verificationCardSetId);
	}

	private static boolean isPayloadFile(final Path file) {
		final String name = file.getFileName().toString();
		return name.startsWith(Constants.CONFIG_FILE_NAME_PREFIX_SETUP_COMPONENT_VERIFICATION_DATA_PAYLOAD) && name
				.endsWith(Constants.JSON);
	}

	/**
	 * Stores a setup component verification data payload.
	 *
	 * @param setupComponentVerificationDataPayload the payload to store.
	 * @throws UncheckedIOException if the storage did not succeed
	 */
	public void store(final SetupComponentVerificationDataPayload setupComponentVerificationDataPayload) throws UncheckedIOException {
		final String electionEventId = setupComponentVerificationDataPayload.getElectionEventId();
		final String verificationCardSetId = setupComponentVerificationDataPayload.getVerificationCardSetId();
		final int chunkId = setupComponentVerificationDataPayload.getChunkId();

		LOGGER.debug("Storing setup component verification data payload... [electionEventId: {}, verificationCardSetId: {}, chunkId: {}]",
				electionEventId, verificationCardSetId, chunkId);

		final Path file = getStoragePath(electionEventId, verificationCardSetId, chunkId);
		try {
			if (!exists(file.getParent())) {
				createDirectories(file.getParent());
			}
			try (final OutputStream stream = newOutputStream(file)) {
				objectMapper.writeValue(stream, setupComponentVerificationDataPayload);
			}
		} catch (final IOException e) {
			throw new UncheckedIOException(e);
		}

		LOGGER.info(
				"Successfully stored setup component verification data payload. [electionEventId: {}, verificationCardSetId: {}, chunkId: {}, path: {}]",
				electionEventId, verificationCardSetId, chunkId, file.toAbsolutePath());
	}

	/**
	 * Retrieves a setup component verification data payload.
	 *
	 * @param electionEventId       the identifier of the election event the verification card set belongs to
	 * @param verificationCardSetId the identifier of the verification card set the payload is for
	 * @param chunkId               the chunk identifier
	 * @return the requested setup component verification data payload
	 * @throws PayloadStorageException if retrieving the payload did not succeed
	 */
	public SetupComponentVerificationDataPayload retrieve(final String electionEventId, final String verificationCardSetId, final int chunkId)
			throws PayloadStorageException {
		final Path file = getStoragePath(electionEventId, verificationCardSetId, chunkId);

		LOGGER.debug("Retrieving choice code generation request payload... [electionEventId: {}, verificationCardSetId: {}, chunkId: {}, path: {}]",
				electionEventId, verificationCardSetId, chunkId, file.toAbsolutePath());

		final SetupComponentVerificationDataPayload payload;
		try (final InputStream stream = newInputStream(file)) {
			payload = objectMapper.readValue(stream, SetupComponentVerificationDataPayload.class);
		} catch (final IOException e) {
			throw new PayloadStorageException(e);
		}

		LOGGER.info("Successfully retrieved Choice code generation request payload. [electionEventId: {}, verificationCardSetId: {}, chunkId: {}]",
				electionEventId, verificationCardSetId, chunkId);

		return payload;
	}

	/**
	 * Removes all the payloads for given election event and verification card set.
	 *
	 * @param electionEventId       the election event identifier
	 * @param verificationCardSetId the verification card set identifier
	 * @throws PayloadStorageException failed to remove payloads
	 */
	public void remove(final String electionEventId, final String verificationCardSetId) throws PayloadStorageException {
		try (final DirectoryStream<Path> files = getPayloadFiles(electionEventId, verificationCardSetId)) {
			for (final Path file : files) {
				deleteIfExists(file);
			}
		} catch (final NoSuchFileException e) {
			LOGGER.debug("The verification card set folder does not exist.", e);
			// nothing to do, the verification card set folder does not exist.
		} catch (final IOException e) {
			throw new PayloadStorageException(e);
		}
	}

	/**
	 * Returns the number of payloads for given election event and verification card set.
	 *
	 * @param electionEventId       the election event identifier
	 * @param verificationCardSetId the verification card set identifier
	 * @return the number of payloads
	 * @throws PayloadStorageException failed to get the number of payloads
	 */
	public int getCount(final String electionEventId, final String verificationCardSetId) throws PayloadStorageException {
		int count = 0;
		try (final DirectoryStream<Path> files = getPayloadFiles(electionEventId, verificationCardSetId)) {
			for (
					@SuppressWarnings("unused")
					final
					Path file : files) {
				count++;
			}
		} catch (final IOException e) {
			throw new PayloadStorageException(e);
		}
		return count;
	}

	private DirectoryStream<Path> getPayloadFiles(final String electionEventId, final String verificationCardSetId) throws IOException {
		final Path folder = getVerificationCardSetFolder(electionEventId, verificationCardSetId);
		final Filter<? super Path> filter = SetupComponentVerificationDataPayloadFileRepository::isPayloadFile;
		return newDirectoryStream(folder, filter);
	}
}
