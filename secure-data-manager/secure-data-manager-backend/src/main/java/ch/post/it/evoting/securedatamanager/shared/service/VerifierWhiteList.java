/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.service;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

import ch.post.it.evoting.securedatamanager.shared.Constants;
import ch.post.it.evoting.securedatamanager.shared.domain.VerifierExportType;

public final class VerifierWhiteList {

	private VerifierWhiteList() {
		// static usage only
	}

	/**
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @return the list of entries needed to be exported for the Verifier.
	 */
	@SuppressWarnings("java:S1192") // Suppress duplication warning for patterns.
	public static List<VerifierEntry> getList(final VerifierExportType verifierExportType, final String electionEventId) {
		checkNotNull(verifierExportType);
		validateUUID(electionEventId);

		final String folderRegex = "[a-zA-Z0-9]{32}";

		final String electionEventFolder = join("config", electionEventId);
		final String customerFolder = join(electionEventFolder, Constants.CONFIG_DIR_NAME_CUSTOMER);
		final String onlineFolder = join(electionEventFolder, Constants.CONFIG_DIR_NAME_ONLINE);
		final String inputFolder = join(customerFolder, Constants.CONFIG_DIR_NAME_INPUT);
		final String outputFolder = join(customerFolder, Constants.CONFIG_DIR_NAME_OUTPUT);
		final String voteVerificationFolder = join(onlineFolder, Constants.CONFIG_DIR_NAME_VOTEVERIFICATION, folderRegex);
		final String ballotBoxesFolder = join(onlineFolder, Constants.CONFIG_DIR_NAME_ELECTIONINFORMATION, Constants.CONFIG_DIR_NAME_BALLOTS,
				folderRegex, Constants.CONFIG_DIR_NAME_BALLOTBOXES);

		final Path setupPath = Path.of(Constants.SETUP);
		final Path verificationCardSetsPath = setupPath.resolve(Constants.VERIFICATION_CARD_SETS);

		final Path tallyPath = Path.of(Constants.TALLY);
		final Path ballotBoxesPath = tallyPath.resolve(Constants.BALLOT_BOXES);

		switch (verifierExportType) {
		case CONTEXT -> {
			return List.of(
					createEntry(join(electionEventFolder, "controlComponentPublicKeysPayload\\.[1-4]{1}\\.json"), setupPath, false),
					createEntry(join(electionEventFolder, "electionEventContextPayload\\.json"), setupPath, false),
					createEntry(join(electionEventFolder, "setupComponentPublicKeysPayload\\.json"), setupPath, false),

					createEntry(join(inputFolder, "configuration-anonymized\\.xml"), setupPath, false),
					createEntry(join(inputFolder, "encryptionParametersPayload\\.json"), setupPath, false),

					createEntry(join(voteVerificationFolder, "setupComponentTallyDataPayload\\.json"), verificationCardSetsPath, true)
			);
		}
		case SETUP -> {
			return List.of(
					createEntry(join(voteVerificationFolder, "controlComponentCodeSharesPayload\\.[0-9]+\\.json"), verificationCardSetsPath, true),
					createEntry(join(voteVerificationFolder, "setupComponentVerificationDataPayload\\.[0-9]+\\.json"), verificationCardSetsPath, true)
			);
		}
		case TALLY -> {
			return List.of(
					createEntry(join(outputFolder, "evoting-decrypt_.+\\.xml"), tallyPath, false),
					createEntry(join(outputFolder, "eCH-0110_.+\\.xml"), tallyPath, false),
					createEntry(join(outputFolder, "eCH-0222_.+\\.xml"), tallyPath, false),

					createEntry(join(ballotBoxesFolder, folderRegex, "controlComponentBallotBoxPayload_[1-4]{1}\\.json"), ballotBoxesPath, true),
					createEntry(join(ballotBoxesFolder, folderRegex, "controlComponentShufflePayload_[1-4]{1}\\.json"), ballotBoxesPath, true),
					createEntry(join(ballotBoxesFolder, folderRegex, "tallyComponent(Shuffle|Votes)Payload\\.json"), ballotBoxesPath, true)
			);
		}
		default -> throw new IllegalArgumentException("The verifier export type does not exist.");
		}
	}

	private static VerifierEntry createEntry(final String regex, final Path destinationPath, final boolean extendWithLastFolder) {
		return new VerifierEntry(Pattern.compile(regex), destinationPath, extendWithLastFolder);
	}

	private static String join(final String... params) {
		final String folderDelimiter = "/";
		return String.join(folderDelimiter, params);
	}

	/**
	 * Represents an entry to be exported.
	 *
	 * @param pattern                the pattern to match the entry.
	 * @param destinationPath        the destination path.
	 * @param extendWithParentFolder if true, the entry is exported with its parent (last) folder. If false, only the entry itself is exported.
	 */
	record VerifierEntry(Pattern pattern, Path destinationPath, boolean extendWithParentFolder) {

	}
}
