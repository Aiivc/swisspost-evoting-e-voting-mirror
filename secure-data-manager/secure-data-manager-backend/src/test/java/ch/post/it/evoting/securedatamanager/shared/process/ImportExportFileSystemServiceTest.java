/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static ch.post.it.evoting.securedatamanager.shared.Constants.BALLOTS;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CONFIGURATION;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CONFIG_FILE_NAME_BALLOT_JSON;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CONFIG_FILE_NAME_CONFIGURATION_ANONYMIZED;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CONFIG_FILE_NAME_ELECTION_EVENT_CONTEXT_PAYLOAD;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CONFIG_FILE_NAME_SETUP_COMPONENT_TALLY_DATA_PAYLOAD;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CONFIG_FILE_NAME_SETUP_COMPONENT_VERIFICATION_CARD_KEYSTORES_PAYLOAD;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CONFIG_SETUP_COMPONENT_ELECTORAL_BOARD_HASHES_PAYLOAD;
import static ch.post.it.evoting.securedatamanager.shared.Constants.SDM_CONFIG_FILE_NAME_ELECTIONS_CONFIG;
import static ch.post.it.evoting.securedatamanager.shared.Constants.VERIFICATION_CARD_SETS;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.CleanupMode;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.junit.jupiter.MockitoExtension;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.securedatamanager.shared.Constants;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_METHOD)
class ImportExportFileSystemServiceTest {

	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static final String ELECTION_EVENT_ALIAS = "ELECTION_DEV";
	private final Random random = RandomFactory.createRandom();
	private final String electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
	private final List<String> verificationCardSetIds = List.of(
			random.genRandomString(ID_LENGTH, base16Alphabet),
			random.genRandomString(ID_LENGTH, base16Alphabet));
	private final List<String> ballotIds = List.of(
			random.genRandomString(ID_LENGTH, base16Alphabet),
			random.genRandomString(ID_LENGTH, base16Alphabet));
	private final String ballotBoxId = random.genRandomString(ID_LENGTH, base16Alphabet);

	@TempDir(cleanup = CleanupMode.ALWAYS)
	private Path workspace;
	@TempDir(cleanup = CleanupMode.ALWAYS)
	private Path output;
	@TempDir(cleanup = CleanupMode.ALWAYS)
	private Path verifierOutput;
	@TempDir(cleanup = CleanupMode.ALWAYS)
	private Path printingOutput;
	@TempDir(cleanup = CleanupMode.ALWAYS)
	private Path usbDirectory;
	private ImportExportFileSystemService importExportFilesystemServiceFullExport;
	private ImportExportFileSystemService importExportFilesystemServicePhaseExport;
	private List<FileExportInformation> files;

	@BeforeEach
	void setUp() throws IOException {
		final PathResolver pathResolver = new PathResolver(workspace, output, verifierOutput, printingOutput, true, true);
		final WhiteListService whiteListServiceFullExport = new WhiteListService(pathResolver, true);
		importExportFilesystemServiceFullExport = new ImportExportFileSystemService(pathResolver, whiteListServiceFullExport);

		final WhiteListService whiteListServicePhaseExport = new WhiteListService(pathResolver, false);
		importExportFilesystemServicePhaseExport = new ImportExportFileSystemService(pathResolver, whiteListServicePhaseExport);

		files = getFiles();
	}

	@Test
	void importFileSystem() {
		// given
		initializeSourceDirectory(usbDirectory);

		// when
		importExportFilesystemServiceFullExport.importFileSystem(usbDirectory);

		// then
		validateTargetDirectory(workspace);
	}

	@Test
	void exportFileSystemFullExport() {
		// given
		initializeSourceDirectory(workspace);

		// when
		importExportFilesystemServiceFullExport.exportFileSystem(electionEventId, usbDirectory);

		// then
		validateTargetDirectory(usbDirectory);
	}

	@Test
	void exportFileSystemPhaseAfterPreConfigurationPreCompute() {
		// given
		initializeSourceDirectory(workspace, List.of(SyncExportPhase.AFTER_PRE_CONFIGURATION_PRE_COMPUTE));

		// when
		importExportFilesystemServicePhaseExport.exportFileSystem(electionEventId, usbDirectory);

		// then
		validateTargetDirectory(usbDirectory, SyncExportPhase.AFTER_PRE_CONFIGURATION_PRE_COMPUTE);
	}

	@Test
	void exportFileSystemPhaseAfterCCKeysComputeDownload() {
		// given
		initializeSourceDirectory(workspace,
				List.of(SyncExportPhase.AFTER_PRE_CONFIGURATION_PRE_COMPUTE, SyncExportPhase.AFTER_CC_KEYS_COMPUTE_DOWNLOAD));

		// when
		importExportFilesystemServicePhaseExport.exportFileSystem(electionEventId, usbDirectory);

		// then
		validateTargetDirectory(usbDirectory, SyncExportPhase.AFTER_CC_KEYS_COMPUTE_DOWNLOAD);
	}

	@Test
	void exportFileSystemPhaseAfterGenerateSign() {
		// given
		initializeSourceDirectory(workspace,
				List.of(SyncExportPhase.AFTER_PRE_CONFIGURATION_PRE_COMPUTE, SyncExportPhase.AFTER_CC_KEYS_COMPUTE_DOWNLOAD,
						SyncExportPhase.AFTER_GENERATE_SIGN));

		// when
		importExportFilesystemServicePhaseExport.exportFileSystem(electionEventId, usbDirectory);

		// then
		validateTargetDirectory(usbDirectory, SyncExportPhase.AFTER_GENERATE_SIGN);
	}

	@Test
	void exportFileSystemPhaseAfterElectoralBoardSign() {
		// given
		initializeSourceDirectory(workspace,
				List.of(SyncExportPhase.AFTER_PRE_CONFIGURATION_PRE_COMPUTE, SyncExportPhase.AFTER_CC_KEYS_COMPUTE_DOWNLOAD,
						SyncExportPhase.AFTER_GENERATE_SIGN, SyncExportPhase.AFTER_ELECTORAL_BOARD_SIGN));

		// when
		importExportFilesystemServicePhaseExport.exportFileSystem(electionEventId, usbDirectory);

		// then
		validateTargetDirectory(usbDirectory, SyncExportPhase.AFTER_ELECTORAL_BOARD_SIGN);
	}

	@Test
	void exportFileSystemPhaseAfterMixDownload() {
		// given
		initializeSourceDirectory(workspace);

		// when
		importExportFilesystemServicePhaseExport.exportFileSystem(electionEventId, usbDirectory);

		// then
		validateTargetDirectory(usbDirectory, SyncExportPhase.AFTER_MIX_DOWNLOAD);
	}

	@Test
	void collectForVerifierContextZip() {
		// given
		initializeSourceDirectory(workspace);

		// when
		importExportFilesystemServiceFullExport.collectForVerifier(VerifierExportType.CONTEXT, electionEventId, ELECTION_EVENT_ALIAS, usbDirectory);

		// then
		validateTargetDirectory(usbDirectory, VerifierExportType.CONTEXT);
	}

	@Test
	void collectForVerifierSetupZip() {
		// given
		initializeSourceDirectory(workspace);

		// when
		importExportFilesystemServiceFullExport.collectForVerifier(VerifierExportType.SETUP, electionEventId, ELECTION_EVENT_ALIAS, usbDirectory);

		// then
		validateTargetDirectory(usbDirectory, VerifierExportType.SETUP);
	}

	@Test
	void collectForVerifierTallyZip() {
		// given
		initializeSourceDirectory(workspace);

		// when
		importExportFilesystemServiceFullExport.collectForVerifier(VerifierExportType.TALLY, electionEventId, ELECTION_EVENT_ALIAS, usbDirectory);

		// then
		validateTargetDirectory(usbDirectory, VerifierExportType.TALLY);
	}

	private void initializeSourceDirectory(final Path baseDirectory) {
		initializeSourceDirectory(baseDirectory, List.of());
	}

	private void initializeSourceDirectory(final Path baseDirectory, final List<SyncExportPhase> phases) {
		files.stream()
				.filter(file -> file.phases() == null || phases.isEmpty() || phases.stream().anyMatch(phase -> file.phases().contains(phase)))
				.map(file -> file.sdmPath() + file.fileName())
				.forEach(pathName -> createTestFile(baseDirectory, pathName));
	}

	private void createTestFile(final Path baseDirectory, final String pathName) {
		try {
			final Path path = baseDirectory.resolve(pathName);
			Files.createDirectories(path.getParent());
			Files.createFile(path);
		} catch (final IOException e) {
			throw new UncheckedIOException("An error occurred creating test file.", e);
		}
	}

	private void validateTargetDirectory(final Path baseDirectory) {
		validateTargetDirectory(baseDirectory, (SyncExportPhase) null);
	}

	private void validateTargetDirectory(final Path baseDirectory, final SyncExportPhase phase) {
		final Predicate<FileExportInformation> isInPhase = file -> phase == null || file.phases().contains(phase);
		final Map<Boolean, List<FileExportInformation>> filesByExistence = files.stream()
				.collect(Collectors.partitioningBy(file -> file.phases() != null && isInPhase.test(file)));

		final Function<FileExportInformation, String> getPathName = file -> file.sdmPath() + file.fileName();
		validateFileExistence(baseDirectory, filesByExistence, getPathName);
	}

	private void validateTargetDirectory(final Path baseDirectory, final VerifierExportType exportType) {
		final Map<Boolean, List<FileExportInformation>> filesByExistence = files.stream()
				.collect(Collectors.partitioningBy(
						file -> file.verifierExportType() != null && file.verifierExportType().equals(exportType)));

		final Function<FileExportInformation, String> getPathName = file -> file.verifierPath() + file.fileName();
		validateFileExistence(baseDirectory, filesByExistence, getPathName);
	}

	private void validateFileExistence(final Path baseDirectory, final Map<Boolean, List<FileExportInformation>> filesByExistence,
			final Function<FileExportInformation, String> getPathName) {
		filesByExistence.get(true).stream()
				.map(getPathName)
				.forEach(pathName -> assertTrue(baseDirectory.resolve(pathName).toFile().exists()));

		filesByExistence.get(false).stream()
				.map(getPathName)
				.forEach(pathName -> assertFalse(baseDirectory.resolve(pathName).toFile().exists()));
	}

	private List<FileExportInformation> getFiles() {
		final List<FileExportInformation> files = new ArrayList<>();

		final String configurationDirectory = CONFIGURATION + "/";
		final String electionEventDirectory = String.format("%s/", electionEventId);
		final String context = "context/";
		final String setup = "setup/";
		final String verificationCardSets = Constants.VERIFICATION_CARD_SETS + "/";
		final String tally = "tally/";
		final String ballotBoxes = tally + Constants.BALLOT_BOXES + "/";

		files.add(new FileExportInformation(configurationDirectory, SDM_CONFIG_FILE_NAME_ELECTIONS_CONFIG,
				List.of(SyncExportPhase.AFTER_PRE_CONFIGURATION_PRE_COMPUTE, SyncExportPhase.AFTER_MIX_DOWNLOAD)));

		files.addAll(List.of(
				new FileExportInformation(configurationDirectory, CONFIG_FILE_NAME_CONFIGURATION_ANONYMIZED,
						context,
						List.of(SyncExportPhase.AFTER_PRE_CONFIGURATION_PRE_COMPUTE, SyncExportPhase.AFTER_MIX_DOWNLOAD),
						VerifierExportType.CONTEXT),
				new FileExportInformation("", "eCH-0110_" + ELECTION_EVENT_ALIAS + ".xml",
						tally,
						VerifierExportType.TALLY),
				new FileExportInformation("", "eCH-0110_" + ELECTION_EVENT_ALIAS + "-wrong" + ".xml"), // unwanted file
				new FileExportInformation("", "eCH-0222_" + ELECTION_EVENT_ALIAS + ".xml",
						tally,
						VerifierExportType.TALLY),
				new FileExportInformation("", "eCH-0222_" + ELECTION_EVENT_ALIAS + "-wrong" + ".xml"), // unwanted file
				new FileExportInformation("", "evoting-decrypt_" + ELECTION_EVENT_ALIAS + ".xml",
						tally,
						VerifierExportType.TALLY),
				new FileExportInformation("", "evoting-decrypt_" + ELECTION_EVENT_ALIAS + "-wrong" + ".xml") // unwanted file
		));

		files.addAll(List.of(
				new FileExportInformation(electionEventDirectory, "controlComponentPublicKeysPayload.0.json"), // unwanted file
				new FileExportInformation(electionEventDirectory, "controlComponentPublicKeysPayload.1.json",
						context,
						List.of(SyncExportPhase.AFTER_CC_KEYS_COMPUTE_DOWNLOAD),
						VerifierExportType.CONTEXT),
				new FileExportInformation(electionEventDirectory, "controlComponentPublicKeysPayload.2.json",
						context,
						List.of(SyncExportPhase.AFTER_CC_KEYS_COMPUTE_DOWNLOAD),
						VerifierExportType.CONTEXT),
				new FileExportInformation(electionEventDirectory, "controlComponentPublicKeysPayload.3.json",
						context,
						List.of(SyncExportPhase.AFTER_CC_KEYS_COMPUTE_DOWNLOAD),
						VerifierExportType.CONTEXT),
				new FileExportInformation(electionEventDirectory, "controlComponentPublicKeysPayload.4.json",
						context,
						List.of(SyncExportPhase.AFTER_CC_KEYS_COMPUTE_DOWNLOAD),
						VerifierExportType.CONTEXT),
				new FileExportInformation(electionEventDirectory, "controlComponentPublicKeysPayload.5.json"), // unwanted file

				new FileExportInformation(electionEventDirectory, CONFIG_FILE_NAME_ELECTION_EVENT_CONTEXT_PAYLOAD,
						context,
						List.of(SyncExportPhase.AFTER_PRE_CONFIGURATION_PRE_COMPUTE, SyncExportPhase.AFTER_MIX_DOWNLOAD),
						VerifierExportType.CONTEXT)
		));

		files.add(new FileExportInformation(electionEventDirectory, CONFIG_SETUP_COMPONENT_ELECTORAL_BOARD_HASHES_PAYLOAD,
				List.of(SyncExportPhase.AFTER_ELECTORAL_BOARD_SIGN, SyncExportPhase.AFTER_MIX_DOWNLOAD)));

		files.addAll(verificationCardSetIds.stream()
				.flatMap(verificationCardSetId -> {
					final String sdmVerificationCardSetDirectory =
							electionEventDirectory + VERIFICATION_CARD_SETS + "/" + verificationCardSetId + "/";
					final String verifierVerificationCardSetDirectory = verificationCardSets + verificationCardSetId + "/";

					return Stream.of(
							new FileExportInformation(sdmVerificationCardSetDirectory, "controlComponentCodeSharesPayload.0.json",
									setup + verifierVerificationCardSetDirectory,
									List.of(SyncExportPhase.AFTER_CC_KEYS_COMPUTE_DOWNLOAD),
									VerifierExportType.SETUP),
							new FileExportInformation(sdmVerificationCardSetDirectory, "controlComponentCodeSharesPayload.1.json",
									setup + verifierVerificationCardSetDirectory,
									List.of(SyncExportPhase.AFTER_CC_KEYS_COMPUTE_DOWNLOAD),
									VerifierExportType.SETUP),
							new FileExportInformation(sdmVerificationCardSetDirectory, "setupComponentCMTablePayload.0.json",
									List.of(SyncExportPhase.AFTER_GENERATE_SIGN)
							),
							new FileExportInformation(sdmVerificationCardSetDirectory, "setupComponentCMTablePayload.1.json",
									List.of(SyncExportPhase.AFTER_GENERATE_SIGN)
							),
							new FileExportInformation(sdmVerificationCardSetDirectory, "setupComponentLVCCAllowListPayload.json",
									List.of(SyncExportPhase.AFTER_GENERATE_SIGN)
							),
							new FileExportInformation(sdmVerificationCardSetDirectory, CONFIG_FILE_NAME_SETUP_COMPONENT_TALLY_DATA_PAYLOAD,
									context + verifierVerificationCardSetDirectory,
									List.of(SyncExportPhase.AFTER_PRE_CONFIGURATION_PRE_COMPUTE, SyncExportPhase.AFTER_MIX_DOWNLOAD),
									VerifierExportType.CONTEXT),
							new FileExportInformation(sdmVerificationCardSetDirectory,
									CONFIG_FILE_NAME_SETUP_COMPONENT_VERIFICATION_CARD_KEYSTORES_PAYLOAD,
									List.of(SyncExportPhase.AFTER_ELECTORAL_BOARD_SIGN)
							),
							new FileExportInformation(sdmVerificationCardSetDirectory, "setupComponentVerificationDataPayload.0.json",
									setup + verifierVerificationCardSetDirectory,
									List.of(SyncExportPhase.AFTER_PRE_CONFIGURATION_PRE_COMPUTE),
									VerifierExportType.SETUP),
							new FileExportInformation(sdmVerificationCardSetDirectory, "setupComponentVerificationDataPayload.1.json",
									setup + verifierVerificationCardSetDirectory,
									List.of(SyncExportPhase.AFTER_PRE_CONFIGURATION_PRE_COMPUTE),
									VerifierExportType.SETUP),
							new FileExportInformation(sdmVerificationCardSetDirectory, "setupComponentVoterAuthenticationDataPayload.json",
									List.of(SyncExportPhase.AFTER_PRE_CONFIGURATION_PRE_COMPUTE)
							)
					);
				}).toList());

		files.addAll(ballotIds.stream()
				.flatMap(ballotId -> {
					final String sdmBallotDirectory = electionEventDirectory + BALLOTS + "/" + ballotId + "/";
					final String sdmBallotBoxDirectory = sdmBallotDirectory + "ballotBoxes/" + ballotBoxId + "/";
					final String verifierBallotBoxDirectory = ballotBoxes + ballotBoxId + "/";

					return Stream.of(
							new FileExportInformation(sdmBallotDirectory, CONFIG_FILE_NAME_BALLOT_JSON,
									List.of(SyncExportPhase.AFTER_GENERATE_SIGN, SyncExportPhase.AFTER_MIX_DOWNLOAD)
							),
							new FileExportInformation(sdmBallotBoxDirectory, "controlComponentBallotBoxPayload_0.json"), // unwanted file
							new FileExportInformation(sdmBallotBoxDirectory, "controlComponentBallotBoxPayload_1.json",
									verifierBallotBoxDirectory,
									List.of(SyncExportPhase.AFTER_MIX_DOWNLOAD),
									VerifierExportType.TALLY),
							new FileExportInformation(sdmBallotBoxDirectory, "controlComponentBallotBoxPayload_2.json",
									verifierBallotBoxDirectory,
									List.of(SyncExportPhase.AFTER_MIX_DOWNLOAD),
									VerifierExportType.TALLY),
							new FileExportInformation(sdmBallotBoxDirectory, "controlComponentBallotBoxPayload_3.json",
									verifierBallotBoxDirectory,
									List.of(SyncExportPhase.AFTER_MIX_DOWNLOAD),
									VerifierExportType.TALLY),
							new FileExportInformation(sdmBallotBoxDirectory, "controlComponentBallotBoxPayload_4.json",
									verifierBallotBoxDirectory,
									List.of(SyncExportPhase.AFTER_MIX_DOWNLOAD),
									VerifierExportType.TALLY),
							new FileExportInformation(sdmBallotBoxDirectory, "controlComponentBallotBoxPayload_5.json"), // unwanted file
							new FileExportInformation(sdmBallotBoxDirectory, "controlComponentShufflePayload_0.json"), // unwanted file
							new FileExportInformation(sdmBallotBoxDirectory, "controlComponentShufflePayload_1.json",
									verifierBallotBoxDirectory,
									List.of(SyncExportPhase.AFTER_MIX_DOWNLOAD),
									VerifierExportType.TALLY),
							new FileExportInformation(sdmBallotBoxDirectory, "controlComponentShufflePayload_2.json",
									verifierBallotBoxDirectory,
									List.of(SyncExportPhase.AFTER_MIX_DOWNLOAD),
									VerifierExportType.TALLY),
							new FileExportInformation(sdmBallotBoxDirectory, "controlComponentShufflePayload_3.json",
									verifierBallotBoxDirectory,
									List.of(SyncExportPhase.AFTER_MIX_DOWNLOAD),
									VerifierExportType.TALLY),
							new FileExportInformation(sdmBallotBoxDirectory, "controlComponentShufflePayload_4.json",
									verifierBallotBoxDirectory,
									List.of(SyncExportPhase.AFTER_MIX_DOWNLOAD),
									VerifierExportType.TALLY),
							new FileExportInformation(sdmBallotBoxDirectory, "controlComponentShufflePayload_5.json"), // unwanted file
							new FileExportInformation(sdmBallotBoxDirectory, "tallyComponentShufflePayload.json",
									verifierBallotBoxDirectory,
									VerifierExportType.TALLY),
							new FileExportInformation(sdmBallotBoxDirectory, "tallyComponentVotesPayload.json",
									verifierBallotBoxDirectory,
									VerifierExportType.TALLY)
					);
				}).toList());

		return files;
	}

	private enum SyncExportPhase {
		AFTER_PRE_CONFIGURATION_PRE_COMPUTE,
		AFTER_CC_KEYS_COMPUTE_DOWNLOAD,
		AFTER_GENERATE_SIGN,
		AFTER_ELECTORAL_BOARD_SIGN,
		AFTER_MIX_DOWNLOAD
	}

	private record FileExportInformation(String sdmPath, String fileName, String verifierPath, List<SyncExportPhase> phases,
										 VerifierExportType verifierExportType) {
		public FileExportInformation(final String sdmPath, final String fileName) {
			this(sdmPath, fileName, null, null, null);
		}

		public FileExportInformation(final String sdmPath, final String fileName, final List<SyncExportPhase> phases) {
			this(sdmPath, fileName, null, phases, null);
		}

		public FileExportInformation(final String sdmPath, final String fileName, final String verifierPath,
				final VerifierExportType verifierExportType) {
			this(sdmPath, fileName, verifierPath, null, verifierExportType);
		}
	}
}
