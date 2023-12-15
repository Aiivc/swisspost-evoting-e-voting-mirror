/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.service;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CONFIG_FILE_NAME_BALLOT_JSON;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CONFIG_FILE_NAME_CONFIGURATION_ANONYMIZED;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CONFIG_FILE_NAME_ELECTION_EVENT_CONTEXT_PAYLOAD;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CONFIG_FILE_NAME_ENCRYPTION_PARAMETERS_PAYLOAD_JSON;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CONFIG_FILE_NAME_SETUP_COMPONENT_TALLY_DATA_PAYLOAD;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CONFIG_FILE_NAME_SETUP_COMPONENT_VERIFICATION_CARD_KEYSTORES_PAYLOAD;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CONFIG_SETUP_COMPONENT_ADMIN_BOARD_HASHES_PAYLOAD;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CONFIG_SETUP_COMPONENT_ELECTORAL_BOARD_HASHES_PAYLOAD;
import static ch.post.it.evoting.securedatamanager.shared.Constants.SDM_CONFIG_FILE_NAME_ELECTIONS_CONFIG;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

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
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.securedatamanager.shared.domain.VerifierExportType;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_METHOD)
class ImportExportFileSystemServiceTest {

	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private final Random random = RandomFactory.createRandom();
	private final String electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
	private final String adminBoardId = random.genRandomString(ID_LENGTH, base16Alphabet);
	private final List<String> verificationCardSetIds = List.of(
			random.genRandomString(ID_LENGTH, base16Alphabet),
			random.genRandomString(ID_LENGTH, base16Alphabet));
	private final List<String> ballotIds = List.of(
			random.genRandomString(ID_LENGTH, base16Alphabet),
			random.genRandomString(ID_LENGTH, base16Alphabet));
	private final String ballotBoxId = random.genRandomString(ID_LENGTH, base16Alphabet);

	@Mock
	private PathResolver pathResolver;
	@TempDir(cleanup = CleanupMode.ALWAYS)
	private Path sdmDirectory;
	@TempDir(cleanup = CleanupMode.ALWAYS)
	private Path usbDirectory;
	private ImportExportFileSystemService importExportFilesystemServiceFullExport;
	private ImportExportFileSystemService importExportFilesystemServicePhaseExport;
	private List<FileExportInformation> files;

	@BeforeEach
	void setUp() {
		when(pathResolver.resolveSdmPath()).thenReturn(sdmDirectory);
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
		validateTargetDirectory(sdmDirectory);
	}

	@Test
	void exportFileSystemFullExport() {
		// given
		when(pathResolver.resolveElectionEventPath(electionEventId)).thenReturn(sdmDirectory.resolve("config").resolve(electionEventId));
		initializeSourceDirectory(sdmDirectory);

		// when
		importExportFilesystemServiceFullExport.exportFileSystem(electionEventId, usbDirectory);

		// then
		validateTargetDirectory(usbDirectory);
	}

	@Test
	void exportFileSystemPhaseAfterPreConfigurationPreCompute() {
		// given
		when(pathResolver.resolveElectionEventPath(electionEventId)).thenReturn(sdmDirectory.resolve("config").resolve(electionEventId));
		initializeSourceDirectory(sdmDirectory, List.of(SyncExportPhase.AFTER_PRE_CONFIGURATION_PRE_COMPUTE));

		// when
		importExportFilesystemServicePhaseExport.exportFileSystem(electionEventId, usbDirectory);

		// then
		validateTargetDirectory(usbDirectory, SyncExportPhase.AFTER_PRE_CONFIGURATION_PRE_COMPUTE);
	}

	@Test
	void exportFileSystemPhaseAfterCCKeysComputeDownload() {
		// given
		when(pathResolver.resolveElectionEventPath(electionEventId)).thenReturn(sdmDirectory.resolve("config").resolve(electionEventId));
		initializeSourceDirectory(sdmDirectory,
				List.of(SyncExportPhase.AFTER_PRE_CONFIGURATION_PRE_COMPUTE, SyncExportPhase.AFTER_CC_KEYS_COMPUTE_DOWNLOAD));

		// when
		importExportFilesystemServicePhaseExport.exportFileSystem(electionEventId, usbDirectory);

		// then
		validateTargetDirectory(usbDirectory, SyncExportPhase.AFTER_CC_KEYS_COMPUTE_DOWNLOAD);
	}

	@Test
	void exportFileSystemPhaseAfterGenerateSign() {
		// given
		when(pathResolver.resolveElectionEventPath(electionEventId)).thenReturn(sdmDirectory.resolve("config").resolve(electionEventId));
		initializeSourceDirectory(sdmDirectory,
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
		when(pathResolver.resolveElectionEventPath(electionEventId)).thenReturn(sdmDirectory.resolve("config").resolve(electionEventId));
		initializeSourceDirectory(sdmDirectory,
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
		when(pathResolver.resolveElectionEventPath(electionEventId)).thenReturn(sdmDirectory.resolve("config").resolve(electionEventId));
		initializeSourceDirectory(sdmDirectory);

		// when
		importExportFilesystemServicePhaseExport.exportFileSystem(electionEventId, usbDirectory);

		// then
		validateTargetDirectory(usbDirectory, SyncExportPhase.AFTER_MIX_DOWNLOAD);
	}

	@Test
	void collectForVerifierContextZip() {
		// given
		initializeSourceDirectory(sdmDirectory);

		// when
		importExportFilesystemServiceFullExport.collectForVerifier(VerifierExportType.CONTEXT, electionEventId, usbDirectory);

		// then
		validateTargetDirectory(usbDirectory, VerifierExportType.CONTEXT);
	}

	@Test
	void collectForVerifierSetupZip() {
		// given
		initializeSourceDirectory(sdmDirectory);

		// when
		importExportFilesystemServiceFullExport.collectForVerifier(VerifierExportType.SETUP, electionEventId, usbDirectory);

		// then
		validateTargetDirectory(usbDirectory, VerifierExportType.SETUP);
	}

	@Test
	void collectForVerifierTallyZip() {
		// given
		initializeSourceDirectory(sdmDirectory);

		// when
		importExportFilesystemServiceFullExport.collectForVerifier(VerifierExportType.TALLY, electionEventId, usbDirectory);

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
				.collect(Collectors.partitioningBy(
						file -> file.phases() != null && isInPhase.test(file)));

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
				.forEach(pathName -> assertThat(baseDirectory.resolve(pathName)).exists());

		filesByExistence.get(false).stream()
				.map(getPathName)
				.forEach(pathName -> assertThat(baseDirectory.resolve(pathName)).doesNotExist());
	}

	private List<FileExportInformation> getFiles() {
		final List<FileExportInformation> files = new ArrayList<>();

		final String sdmConfigDirectory = "sdmConfig/";
		final String configDirectory = "config/";
		final String adminBoardsDirectory = configDirectory + "admin-boards/";
		final String electionEventDirectory = String.format(configDirectory + "%s/", electionEventId);
		final String online = electionEventDirectory + "ONLINE/";
		final String offline = electionEventDirectory + "OFFLINE/";

		files.add(new FileExportInformation(sdmConfigDirectory, SDM_CONFIG_FILE_NAME_ELECTIONS_CONFIG,
				List.of(SyncExportPhase.AFTER_PRE_CONFIGURATION_PRE_COMPUTE, SyncExportPhase.AFTER_MIX_DOWNLOAD)));

		files.add(new FileExportInformation(adminBoardsDirectory + adminBoardId + "/", CONFIG_SETUP_COMPONENT_ADMIN_BOARD_HASHES_PAYLOAD,
				List.of(SyncExportPhase.AFTER_PRE_CONFIGURATION_PRE_COMPUTE, SyncExportPhase.AFTER_MIX_DOWNLOAD)));

		files.addAll(getCustomerFiles(electionEventDirectory));
		files.addAll(getElectionDirectoryFiles(electionEventDirectory));

		files.add(new FileExportInformation(offline, CONFIG_SETUP_COMPONENT_ELECTORAL_BOARD_HASHES_PAYLOAD,
				List.of(SyncExportPhase.AFTER_ELECTORAL_BOARD_SIGN, SyncExportPhase.AFTER_MIX_DOWNLOAD)));

		files.addAll(getVerificationCardSetDirectoryFiles(online));

		files.addAll(getBallotDirectoryFiles(online));

		return files;
	}

	private List<FileExportInformation> getCustomerFiles(final String electionEventDirectory) {
		final String customer = electionEventDirectory + "CUSTOMER/";
		final String input = customer + "input/";
		final String output = customer + "output/";
		final String setup = "setup/";
		final String tally = "tally/";

		return List.of(
				new FileExportInformation(input, CONFIG_FILE_NAME_CONFIGURATION_ANONYMIZED,
						setup,
						List.of(SyncExportPhase.AFTER_PRE_CONFIGURATION_PRE_COMPUTE, SyncExportPhase.AFTER_MIX_DOWNLOAD),
						VerifierExportType.CONTEXT),
				new FileExportInformation(input, CONFIG_FILE_NAME_ENCRYPTION_PARAMETERS_PAYLOAD_JSON,
						setup,
						List.of(SyncExportPhase.AFTER_PRE_CONFIGURATION_PRE_COMPUTE, SyncExportPhase.AFTER_MIX_DOWNLOAD),
						VerifierExportType.CONTEXT),
				new FileExportInformation(output, "eCH-0110_ELECTION_DEV.xml",
						tally,
						VerifierExportType.TALLY),
				new FileExportInformation(output, "eCH-0222_ELECTION_DEV.xml",
						tally,
						VerifierExportType.TALLY),
				new FileExportInformation(output, "evoting-decrypt_ELECTION_DEV.xml",
						tally,
						VerifierExportType.TALLY)
		);
	}

	private List<FileExportInformation> getElectionDirectoryFiles(final String electionEventDirectory) {
		final String setup = "setup/";

		return List.of(
				new FileExportInformation(electionEventDirectory, "controlComponentPublicKeysPayload.0.json"), // unwanted file
				new FileExportInformation(electionEventDirectory, "controlComponentPublicKeysPayload.1.json",
						setup,
						List.of(SyncExportPhase.AFTER_CC_KEYS_COMPUTE_DOWNLOAD),
						VerifierExportType.CONTEXT),
				new FileExportInformation(electionEventDirectory, "controlComponentPublicKeysPayload.2.json",
						setup,
						List.of(SyncExportPhase.AFTER_CC_KEYS_COMPUTE_DOWNLOAD),
						VerifierExportType.CONTEXT),
				new FileExportInformation(electionEventDirectory, "controlComponentPublicKeysPayload.3.json",
						setup,
						List.of(SyncExportPhase.AFTER_CC_KEYS_COMPUTE_DOWNLOAD),
						VerifierExportType.CONTEXT),
				new FileExportInformation(electionEventDirectory, "controlComponentPublicKeysPayload.4.json",
						setup,
						List.of(SyncExportPhase.AFTER_CC_KEYS_COMPUTE_DOWNLOAD),
						VerifierExportType.CONTEXT),
				new FileExportInformation(electionEventDirectory, "controlComponentPublicKeysPayload.5.json"), // unwanted file

				new FileExportInformation(electionEventDirectory, CONFIG_FILE_NAME_ELECTION_EVENT_CONTEXT_PAYLOAD,
						setup,
						List.of(SyncExportPhase.AFTER_PRE_CONFIGURATION_PRE_COMPUTE, SyncExportPhase.AFTER_MIX_DOWNLOAD),
						VerifierExportType.CONTEXT)
		);
	}

	private List<FileExportInformation> getVerificationCardSetDirectoryFiles(final String online) {
		final String verificationCardSets = "setup/verification_card_sets/";

		return verificationCardSetIds.stream()
				.flatMap(verificationCardSetId -> {
					final String voteVerificationDirectory = online + "voteVerification/" + verificationCardSetId + "/";
					final String verificationCardSetsDirectory = verificationCardSets + verificationCardSetId + "/";

					return Stream.of(
							new FileExportInformation(voteVerificationDirectory, "controlComponentCodeSharesPayload.0.json",
									verificationCardSetsDirectory,
									List.of(SyncExportPhase.AFTER_CC_KEYS_COMPUTE_DOWNLOAD),
									VerifierExportType.SETUP),
							new FileExportInformation(voteVerificationDirectory, "controlComponentCodeSharesPayload.1.json",
									verificationCardSetsDirectory,
									List.of(SyncExportPhase.AFTER_CC_KEYS_COMPUTE_DOWNLOAD),
									VerifierExportType.SETUP),
							new FileExportInformation(voteVerificationDirectory, "setupComponentCMTablePayload.0.json",
									List.of(SyncExportPhase.AFTER_GENERATE_SIGN)
							),
							new FileExportInformation(voteVerificationDirectory, "setupComponentCMTablePayload.1.json",
									List.of(SyncExportPhase.AFTER_GENERATE_SIGN)
							),
							new FileExportInformation(voteVerificationDirectory, "setupComponentLVCCAllowListPayload.json",
									List.of(SyncExportPhase.AFTER_GENERATE_SIGN)
							),
							new FileExportInformation(voteVerificationDirectory, CONFIG_FILE_NAME_SETUP_COMPONENT_TALLY_DATA_PAYLOAD,
									verificationCardSetsDirectory,
									List.of(SyncExportPhase.AFTER_PRE_CONFIGURATION_PRE_COMPUTE, SyncExportPhase.AFTER_MIX_DOWNLOAD),
									VerifierExportType.CONTEXT),
							new FileExportInformation(voteVerificationDirectory, CONFIG_FILE_NAME_SETUP_COMPONENT_VERIFICATION_CARD_KEYSTORES_PAYLOAD,
									List.of(SyncExportPhase.AFTER_ELECTORAL_BOARD_SIGN)
							),
							new FileExportInformation(voteVerificationDirectory, "setupComponentVerificationDataPayload.0.json",
									verificationCardSetsDirectory,
									List.of(SyncExportPhase.AFTER_PRE_CONFIGURATION_PRE_COMPUTE),
									VerifierExportType.SETUP),
							new FileExportInformation(voteVerificationDirectory, "setupComponentVerificationDataPayload.1.json",
									verificationCardSetsDirectory,
									List.of(SyncExportPhase.AFTER_PRE_CONFIGURATION_PRE_COMPUTE),
									VerifierExportType.SETUP),
							new FileExportInformation(voteVerificationDirectory, "setupComponentVoterAuthenticationDataPayload.json",
									List.of(SyncExportPhase.AFTER_PRE_CONFIGURATION_PRE_COMPUTE)
							)
					);
				}).toList();
	}

	private List<FileExportInformation> getBallotDirectoryFiles(final String online) {
		final String ballotBoxes = "tally/ballot_boxes/";

		return ballotIds.stream()
				.flatMap(ballotId -> {
					final String ballotDirectory = online + "electionInformation/ballots/" + ballotId + "/";
					final String electionInformationDirectory = ballotDirectory + "ballotBoxes/" + ballotBoxId + "/";
					final String ballotBoxesDirectory = ballotBoxes + ballotBoxId + "/";

					return Stream.of(
							new FileExportInformation(ballotDirectory, CONFIG_FILE_NAME_BALLOT_JSON,
									List.of(SyncExportPhase.AFTER_GENERATE_SIGN, SyncExportPhase.AFTER_MIX_DOWNLOAD)
							),
							new FileExportInformation(electionInformationDirectory, "controlComponentBallotBoxPayload_0.json"), // unwanted file
							new FileExportInformation(electionInformationDirectory, "controlComponentBallotBoxPayload_1.json",
									ballotBoxesDirectory,
									List.of(SyncExportPhase.AFTER_MIX_DOWNLOAD),
									VerifierExportType.TALLY),
							new FileExportInformation(electionInformationDirectory, "controlComponentBallotBoxPayload_2.json",
									ballotBoxesDirectory,
									List.of(SyncExportPhase.AFTER_MIX_DOWNLOAD),
									VerifierExportType.TALLY),
							new FileExportInformation(electionInformationDirectory, "controlComponentBallotBoxPayload_3.json",
									ballotBoxesDirectory,
									List.of(SyncExportPhase.AFTER_MIX_DOWNLOAD),
									VerifierExportType.TALLY),
							new FileExportInformation(electionInformationDirectory, "controlComponentBallotBoxPayload_4.json",
									ballotBoxesDirectory,
									List.of(SyncExportPhase.AFTER_MIX_DOWNLOAD),
									VerifierExportType.TALLY),
							new FileExportInformation(electionInformationDirectory, "controlComponentBallotBoxPayload_5.json"), // unwanted file
							new FileExportInformation(electionInformationDirectory, "controlComponentShufflePayload_0.json"), // unwanted file
							new FileExportInformation(electionInformationDirectory, "controlComponentShufflePayload_1.json",
									ballotBoxesDirectory,
									List.of(SyncExportPhase.AFTER_MIX_DOWNLOAD),
									VerifierExportType.TALLY),
							new FileExportInformation(electionInformationDirectory, "controlComponentShufflePayload_2.json",
									ballotBoxesDirectory,
									List.of(SyncExportPhase.AFTER_MIX_DOWNLOAD),
									VerifierExportType.TALLY),
							new FileExportInformation(electionInformationDirectory, "controlComponentShufflePayload_3.json",
									ballotBoxesDirectory,
									List.of(SyncExportPhase.AFTER_MIX_DOWNLOAD),
									VerifierExportType.TALLY),
							new FileExportInformation(electionInformationDirectory, "controlComponentShufflePayload_4.json",
									ballotBoxesDirectory,
									List.of(SyncExportPhase.AFTER_MIX_DOWNLOAD),
									VerifierExportType.TALLY),
							new FileExportInformation(electionInformationDirectory, "controlComponentShufflePayload_5.json"), // unwanted file
							new FileExportInformation(electionInformationDirectory, "tallyComponentShufflePayload.json",
									ballotBoxesDirectory,
									VerifierExportType.TALLY),
							new FileExportInformation(electionInformationDirectory, "tallyComponentVotesPayload.json",
									ballotBoxesDirectory,
									VerifierExportType.TALLY)
					);
				}).toList();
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