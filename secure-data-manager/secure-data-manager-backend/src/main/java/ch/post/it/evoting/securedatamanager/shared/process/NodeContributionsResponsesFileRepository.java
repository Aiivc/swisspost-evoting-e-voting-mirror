/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkState;
import static java.nio.file.Files.delete;
import static java.nio.file.Files.newDirectoryStream;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.ControlComponentCodeSharesPayload;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.shared.Constants;

/**
 * Allows performing operations with the node contributions responses.
 */
@Repository
public class NodeContributionsResponsesFileRepository {

	private static final Pattern FILE_PATTERN = Pattern.compile(
			String.format("^%s\\.([\\d]+)\\%s$", Constants.CONFIG_FILE_CONTROL_COMPONENT_CODE_SHARES_PAYLOAD, Constants.JSON));
	private static final ToIntFunction<Path> EXTRACT_CHUNK_ID_FROM_PATH = chunkFilePath -> {
		final Matcher matcher = FILE_PATTERN.matcher(chunkFilePath.getFileName().toString());
		if (matcher.find()) {
			return Integer.parseInt(matcher.group(1));
		}
		throw new IllegalStateException(String.format("No chunk id found. [path: %s]", chunkFilePath));
	};

	private final ObjectMapper objectMapper;
	private final PathResolver pathResolver;

	public NodeContributionsResponsesFileRepository(
			final ObjectMapper objectMapper,
			final PathResolver pathResolver) {
		this.objectMapper = objectMapper;
		this.pathResolver = pathResolver;
	}

	/**
	 * Retrieves all node contributions response chunk paths corresponding to the given election event id and verification card set id.
	 *
	 * @param electionEventId       the node contributions responses' election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId the node contributions responses' verification card set id. Must be non-null and a valid UUID.
	 * @return all node contributions response chunk paths.
	 * @throws FailedValidationException if {@code electionEventId} or {@code verificationCardSetId} is invalid.
	 * @throws UncheckedIOException      if the deserialization of the payload fails.
	 */
	public ImmutableList<Path> findAllPathsOrderedByChunkId(final String electionEventId, final String verificationCardSetId) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		final Path verificationCardSetPath = pathResolver.resolveVerificationCardSetPath(electionEventId, verificationCardSetId);
		final Predicate<String> patternPredicate = FILE_PATTERN.asPredicate();

		try (final Stream<Path> paths = Files.walk(verificationCardSetPath, 1)) {
			return paths.filter(path -> patternPredicate.test(path.getFileName().toString()))
					.sorted(Comparator.comparingInt(EXTRACT_CHUNK_ID_FROM_PATH))
					.collect(toImmutableList());
		} catch (final IOException e) {
			throw new UncheckedIOException(
					String.format("Failed to walk verification card set directory. [electionEventId: %s, verificationCardSetId: %s, path: %s]",
							electionEventId, verificationCardSetId, verificationCardSetPath), e);
		}
	}

	public boolean isNodeContributions(final Path path) {
		return FILE_PATTERN.matcher(path.getFileName().toString()).matches();
	}

	public int getChunkId(final Path path) {
		return EXTRACT_CHUNK_ID_FROM_PATH.applyAsInt(path);
	}

	public ImmutableList<ControlComponentCodeSharesPayload> getControlComponentCodeSharesPayloads(final Path path) {
		try {
			final ImmutableList<ControlComponentCodeSharesPayload> controlComponentCodeSharesPayloads = objectMapper.readValue(
					path.toFile(), new TypeReference<>() {
					});
			checkState(getChunkId(path) == controlComponentCodeSharesPayloads.get(0).getChunkId());
			return controlComponentCodeSharesPayloads.stream()
					.sorted(Comparator.comparingInt(ControlComponentCodeSharesPayload::getNodeId))
					.collect(toImmutableList());
		} catch (final IOException e) {
			throw new UncheckedIOException(String.format("Failed to deserialize the ControlComponentCodeSharesPayloads. [path: %s]", path), e);
		}
	}

	public boolean existsNodeContributions(final String electionEventId, final String verificationCardSetId, final int chunkId) {
		final String fileName = Constants.CONFIG_FILE_CONTROL_COMPONENT_CODE_SHARES_PAYLOAD + "." + chunkId + Constants.JSON;
		final Path path = pathResolver.resolveVerificationCardSetPath(electionEventId, verificationCardSetId).resolve(fileName);

		return Files.exists(path);
	}

	public void deleteNodeContributions(final String electionEventId, final String verificationCardSetId) throws IOException {
		final Path folder = pathResolver.resolveVerificationCardSetPath(electionEventId, verificationCardSetId);
		final DirectoryStream.Filter<Path> filter = this::isNodeContributions;
		try (final DirectoryStream<Path> files = newDirectoryStream(folder, filter)) {
			for (final Path file : files) {
				delete(file);
			}
		}
	}

	public void writeNodeContributions(final String electionEventId, final String verificationCardSetId, final int chunkId,
			final ImmutableList<ControlComponentCodeSharesPayload> contributions) {

		final String fileName = Constants.CONFIG_FILE_CONTROL_COMPONENT_CODE_SHARES_PAYLOAD + "." + chunkId + Constants.JSON;
		final Path path = pathResolver.resolveVerificationCardSetPath(electionEventId, verificationCardSetId).resolve(fileName);

		try {
			final byte[] bytes = objectMapper.writeValueAsBytes(contributions);
			Files.write(path, bytes);
		} catch (final IOException e) {
			throw new UncheckedIOException(
					String.format("Failed to write node contributions. [electionEventId: %s, verificationCardSetId: %s, chunkId: %s]",
							electionEventId, verificationCardSetId, chunkId), e);
		}
	}
}
