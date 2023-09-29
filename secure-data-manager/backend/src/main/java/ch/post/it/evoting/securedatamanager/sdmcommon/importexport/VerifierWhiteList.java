/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.sdmcommon.importexport;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

import ch.post.it.evoting.securedatamanager.sdmcommon.Constants;

public final class VerifierWhiteList {

	private VerifierWhiteList() {
		// static usage only
	}

	/**
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @return the list of entries needed to be exported for the Verifier.
	 */
	@SuppressWarnings("java:S1192") // Suppress duplication warning for patterns.
	public static List<VerifierEntry> getList(final String electionEventId) {

		validateUUID(electionEventId);

		final String folderRegex = "[a-zA-Z0-9]{32}";

		final String electionEventFolder = String.format("config/%s", electionEventId);
		final String customerFolder = String.format("%s/%s", electionEventFolder, Constants.CONFIG_DIR_NAME_CUSTOMER);
		final String onlineFolder = String.format("%s/%s", electionEventFolder, Constants.CONFIG_DIR_NAME_ONLINE);
		final String inputFolder = String.format("%s/%s", customerFolder, Constants.CONFIG_DIR_NAME_INPUT);
		final String outputFolder = String.format("%s/%s", customerFolder, Constants.CONFIG_DIR_NAME_OUTPUT);
		final String voteVerificationFolder = String.format("%s/%s/%s", onlineFolder, Constants.CONFIG_DIR_NAME_VOTEVERIFICATION, folderRegex);
		final String ballotBoxesFolder = String.format("%s/%s/%s/%s/%s", onlineFolder, Constants.CONFIG_DIR_NAME_ELECTIONINFORMATION,
				Constants.CONFIG_DIR_NAME_BALLOTS, folderRegex, Constants.CONFIG_DIR_NAME_BALLOTBOXES);

		final Path setupPath = Path.of(Constants.SETUP);
		final Path verificationCardSetsPath = setupPath.resolve(Constants.VERIFICATION_CARD_SETS);

		final Path tallyPath = Path.of(Constants.TALLY);
		final Path ballotBoxesPath = tallyPath.resolve(Constants.BALLOT_BOXES);

		return List.of(
				/* Setup files */
				createEntry(String.format("%s/%s", electionEventFolder, "controlComponentPublicKeysPayload\\.[1-4]{1}\\.json"), setupPath, false),
				createEntry(String.format("%s/%s", electionEventFolder, "electionEventContextPayload\\.json"), setupPath, false),
				createEntry(String.format("%s/%s", electionEventFolder, "setupComponentPublicKeysPayload\\.json"), setupPath, false),

				createEntry(String.format("%s/%s", inputFolder, "configuration-anonymized\\.xml"), setupPath, false),
				createEntry(String.format("%s/%s", inputFolder, "encryptionParametersPayload\\.json"), setupPath, false),

				createEntry(String.format("%s/%s", voteVerificationFolder, "controlComponentCodeSharesPayload\\.[0-9]+\\.json"),
						verificationCardSetsPath, true),
				createEntry(String.format("%s/%s", voteVerificationFolder, "setupComponentTallyDataPayload\\.json"), verificationCardSetsPath, true),
				createEntry(String.format("%s/%s", voteVerificationFolder, "setupComponentVerificationDataPayload\\.[0-9]+\\.json"),
						verificationCardSetsPath, true),

				/* Tally files */
				createEntry(String.format("%s/%s", outputFolder, "evoting-decrypt_.+\\.xml"), tallyPath, false),
				createEntry(String.format("%s/%s", outputFolder, "eCH-0110_.+\\.xml"), tallyPath, false),
				createEntry(String.format("%s/%s", outputFolder, "eCH-0222_.+\\.xml"), tallyPath, false),

				createEntry(String.format("%s/%s/%s", ballotBoxesFolder, folderRegex, "controlComponentBallotBoxPayload_[1-4]{1}\\.json"),
						ballotBoxesPath, true),
				createEntry(String.format("%s/%s/%s", ballotBoxesFolder, folderRegex, "controlComponentShufflePayload_[1-4]{1}\\.json"),
						ballotBoxesPath, true),
				createEntry(String.format("%s/%s/%s", ballotBoxesFolder, folderRegex, "tallyComponent(Shuffle|Votes)Payload\\.json"), ballotBoxesPath,
						true)
		);
	}

	private static VerifierEntry createEntry(final String regex, final Path destinationPath, final boolean extendWithLastFolder) {
		return new VerifierEntry(Pattern.compile(regex), destinationPath, extendWithLastFolder);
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
