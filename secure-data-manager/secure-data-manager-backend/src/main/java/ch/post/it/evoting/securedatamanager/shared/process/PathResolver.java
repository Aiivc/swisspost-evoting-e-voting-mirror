/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.shared.Constants;

@Service
public class PathResolver {

	private final Path workspace;
	private final Path output;
	private final Path verifierOutput;
	private final Path printOutput;

	public PathResolver(
			@Value("${sdm.workspace}")
			final Path workspace,
			@Value("${sdm.output.folder.path}")
			final Path output,
			@Value("${sdm.output.verifier.folder.path:}")
			final Path verifierOutput,
			@Value("${sdm.output.print.folder.path:}")
			final Path printOutput,
			@Value("${role.isTally}")
			final boolean isTally,
			@Value("${role.isSetup}")
			final boolean isSetup) throws IOException {

		checkNotNull(workspace, "The workspace path is required.");
		checkNotNull(output, "The output path is required.");

		this.workspace = workspace.toRealPath(LinkOption.NOFOLLOW_LINKS);
		this.output = output.toRealPath(LinkOption.NOFOLLOW_LINKS);

		checkArgument(Files.isDirectory(this.workspace), "The given workspace is not a directory. [path: %s]", this.workspace);
		checkArgument(Files.isDirectory(this.output), "The given output path is not a directory. [path: %s]", this.output);

		this.verifierOutput = verifierOutput != null ? verifierOutput.toRealPath(LinkOption.NOFOLLOW_LINKS) : null;
		this.printOutput = printOutput != null ? printOutput.toRealPath(LinkOption.NOFOLLOW_LINKS) : null;

		if (isSetup) {
			checkNotNull(this.verifierOutput, "The verifier output path is required for setup.");
			checkNotNull(this.printOutput, "The print output path is required for setup.");

			checkArgument(Files.isDirectory(this.verifierOutput), "The given verifier output path is not a directory. [path: %s]", this.verifierOutput);
			checkArgument(Files.isDirectory(this.printOutput), "The given print output path is not a directory. [path: %s]", this.printOutput);
		} else if (isTally) {
			checkNotNull(this.verifierOutput, "The verifier output path is required for tally.");

			checkArgument(Files.isDirectory(this.verifierOutput), "The given verifier output path is not a directory. [path: %s]", this.verifierOutput);
		}
	}

	/**
	 * Provides the output path.
	 *
	 * @return the output directory path.
	 */
	public Path resolveOutputPath() {
		return output;
	}

	/**
	 * Provides the verifier output path.
	 *
	 * @return the verifier output directory path.
	 * @throws UnsupportedOperationException if the verifier output path is not available.
	 */
	public Path resolveVerifierOutputPath() {
		if (Objects.isNull(verifierOutput)) {
			throw new UnsupportedOperationException("The verifier output path is not available.");
		}

		return verifierOutput;
	}

	/**
	 * Provides the printing output path.
	 *
	 * @return the printing output directory path.
	 * @throws UnsupportedOperationException if the printing output path is not available.
	 */
	public Path resolvePrintingOutputPath() {
		if (Objects.isNull(printOutput)) {
			throw new UnsupportedOperationException("The print output path is not available.");
		}

		return printOutput;
	}

	/**
	 * Provides the workspace path.
	 *
	 * @return the workspace directory path.
	 */
	public Path resolveWorkspacePath() {
		return workspace;
	}

	/**
	 * Provides the configuration directory path in the workspace.
	 * <p>
	 * The path corresponds to the location {@value Constants#CONFIGURATION}.
	 *
	 * @return the configuration directory path.
	 */
	@Cacheable(value = "configurationPaths", sync = true)
	public Path resolveConfigurationPath() {
		final Path configurationPath = resolveWorkspacePath().resolve(Constants.CONFIGURATION);

		createFolderIfNotExists(configurationPath);

		return configurationPath;
	}

	/**
	 * Provides the election event directory path in the workspace for the given election event.
	 * <p>
	 * The path corresponds to the location {@code electionEventId}.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @return the election event path in the workspace.
	 * @throws NullPointerException      if {@code electionEventId} is null.
	 * @throws FailedValidationException if {@code electionEventId} is not valid.
	 */
	@Cacheable(value = "electionEventPaths", sync = true)
	public Path resolveElectionEventPath(final String electionEventId) {
		validateUUID(electionEventId);

		final Path electionEventPath = resolveWorkspacePath().resolve(electionEventId);

		createFolderIfNotExists(electionEventPath);

		return electionEventPath;
	}

	/**
	 * Provides the ballot directory path in the workspace for the given election event and ballot.
	 * <p>
	 * The path corresponds to the location {@code electionEventId}/{@value Constants#BALLOTS}/{@code ballotId}.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @param ballotId        the ballot id. Must be non-null and a valid UUID.
	 * @return the ballot path in the workspace.
	 * @throws NullPointerException      if any of the inputs is null.
	 * @throws FailedValidationException if any of the inputs is not valid.
	 */
	@Cacheable(value = "ballotPaths", sync = true)
	public Path resolveBallotPath(final String electionEventId, final String ballotId) {
		validateUUID(electionEventId);
		validateUUID(ballotId);

		final Path ballotPath = resolveElectionEventPath(electionEventId)
				.resolve(Constants.BALLOTS)
				.resolve(ballotId);

		createFolderIfNotExists(ballotPath);

		return ballotPath;
	}

	/**
	 * Provides the ballot box directory path in the workspace for the given election event, ballot and ballot box.
	 * <p>
	 * The path corresponds to the location
	 * {@code electionEventId}/{@value Constants#BALLOTS}/{@code ballotId}/{@value Constants#BALLOT_BOXES}/{@code ballotBoxId}.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @param ballotId        the ballot id. Must be non-null and a valid UUID.
	 * @param ballotBoxId     the ballot box id. Must be non-null and a valid UUID.
	 * @return the ballot box path in the workspace.
	 * @throws NullPointerException      if any of the inputs is null.
	 * @throws FailedValidationException if any of the inputs is not valid.
	 */
	@Cacheable(value = "ballotBoxPaths", sync = true)
	public Path resolveBallotBoxPath(final String electionEventId, final String ballotId, final String ballotBoxId) {
		validateUUID(electionEventId);
		validateUUID(ballotId);
		validateUUID(ballotBoxId);

		final Path ballotBoxPath = resolveBallotPath(electionEventId, ballotId)
				.resolve(Constants.BALLOT_BOXES)
				.resolve(ballotBoxId);

		createFolderIfNotExists(ballotBoxPath);

		return ballotBoxPath;
	}

	/**
	 * Provides the verification card set directory path in the workspace for the given election event and verification card set.
	 * <p>
	 * The path corresponds to the location {@code electionEventId}/{@value Constants#VERIFICATION_CARD_SETS}/{@code verificationCardSetId}.
	 *
	 * @param electionEventId       the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId the verification card set id. Must be non-null and a valid UUID.
	 * @return the verification card set path in the workspace.
	 * @throws NullPointerException      if any of the inputs is null.
	 * @throws FailedValidationException if any of the inputs is not valid.
	 */
	@Cacheable(value = "verificationCardSetPaths", sync = true)
	public Path resolveVerificationCardSetPath(final String electionEventId, final String verificationCardSetId) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		final Path verificationCardSetPath = resolveElectionEventPath(electionEventId)
				.resolve(Constants.VERIFICATION_CARD_SETS)
				.resolve(verificationCardSetId);

		createFolderIfNotExists(verificationCardSetPath);

		return verificationCardSetPath;
	}

	/**
	 * Provides the voting card sets directory path in the workspace for the given election event.
	 * <p>
	 * The path corresponds to the location {@code electionEventId}/{@value Constants#VOTING_CARD_SETS}.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @return the election event printing path in the workspace.
	 * @throws NullPointerException      if {@code electionEventId} is null.
	 * @throws FailedValidationException if {@code electionEventId} is not valid.
	 */
	@Cacheable(value = "votingCardSetsPaths", sync = true)
	public Path resolveVotingCardSetsPath(final String electionEventId) {
		validateUUID(electionEventId);

		final Path printingPath = resolveElectionEventPath(electionEventId)
				.resolve(Constants.VOTING_CARD_SETS);

		createFolderIfNotExists(printingPath);

		return printingPath;
	}

	/**
	 * Provides the voting card set directory path in the workspace for the given election event and voting card set.
	 * <p>
	 * The path corresponds to the location {@code electionEventId}/{@value Constants#VOTING_CARD_SETS}/{@code votingCardSetId}.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @param votingCardSetId the voting card set id. Must be non-null and a valid UUID.
	 * @return the election event printing path in the workspace.
	 * @throws NullPointerException      if any of the inputs is null.
	 * @throws FailedValidationException if any of the inputs is not valid.
	 */
	@Cacheable(value = "votingCardSetPaths", sync = true)
	public Path resolveVotingCardSetPath(final String electionEventId, final String votingCardSetId) {
		validateUUID(electionEventId);
		validateUUID(votingCardSetId);

		final Path printingPath = resolveVotingCardSetsPath(electionEventId).resolve(votingCardSetId);

		createFolderIfNotExists(printingPath);

		return printingPath;
	}

	private void createFolderIfNotExists(final Path path) {
		if (!Files.exists(path)) {
			try {
				Files.createDirectories(path);
			} catch (final IOException e) {
				throw new UncheckedIOException(String.format("An error occurred while creating the folder. [folder: %s]", path), e);
			}
		}
	}
}
