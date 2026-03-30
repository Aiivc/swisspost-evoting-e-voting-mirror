/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.collectdataverifier;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.xml.XsdConstants.TALLY_COMPONENT_ECH_0222_VERSION;
import static ch.post.it.evoting.securedatamanager.shared.Constants.BALLOT_BOXES;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CONFIGURATION;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CONFIG_FILE_NAME_CONFIGURATION_ANONYMIZED;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CONFIG_FILE_NAME_ELECTION_EVENT_CONTEXT_PAYLOAD;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CONFIG_FILE_NAME_SETUP_COMPONENT_TALLY_DATA_PAYLOAD;
import static ch.post.it.evoting.securedatamanager.shared.Constants.TALLY_COMPONENT_ECH_0222_XML;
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
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.CleanupMode;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.junit.jupiter.MockitoExtension;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.securedatamanager.setup.process.SetupPathResolver;
import ch.post.it.evoting.securedatamanager.shared.process.FileSystemService;
import ch.post.it.evoting.securedatamanager.shared.process.PathResolver;
import ch.post.it.evoting.securedatamanager.shared.process.VerifierExportType;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_METHOD)
class CollectFileSystemServiceTest {

	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();
	private static final String ELECTION_EVENT_SEED = "NE_20231124_TT05";
	private final String electionEventId = uuidGenerator.generate();
	private final ImmutableList<String> verificationCardSetIds = ImmutableList.of(uuidGenerator.generate(), uuidGenerator.generate());
	private final ImmutableList<String> ballotBoxIds = ImmutableList.of(uuidGenerator.generate(), uuidGenerator.generate());

	@TempDir(cleanup = CleanupMode.ALWAYS)
	private Path workspace;
	@TempDir(cleanup = CleanupMode.ALWAYS)
	private Path output;
	@TempDir(cleanup = CleanupMode.ALWAYS)
	private Path externalConfiguration;
	@TempDir(cleanup = CleanupMode.ALWAYS)
	private Path verifierOutput;
	@TempDir(cleanup = CleanupMode.ALWAYS)
	private Path printingOutput;
	@TempDir(cleanup = CleanupMode.ALWAYS)
	private Path temporaryCollectDirectoryPath;
	private FileSystemService fileSystemService;
	private CollectFileSystemService collectFileSystemService;
	private ImmutableList<FileExportInformation> files;

	@BeforeEach
	void setUp() throws IOException {
		fileSystemService = new FileSystemService();
		final PathResolver pathResolver = new SetupPathResolver(workspace, output, externalConfiguration, verifierOutput, printingOutput);
		collectFileSystemService = new CollectFileSystemService(pathResolver, ELECTION_EVENT_SEED, fileSystemService);

		files = getFiles();
	}

	@Test
	void collectContextZip() {
		// given
		initializeSourceDirectory(workspace, VerifierExportType.CONTEXT);

		// when
		collectFileSystemService.collect(VerifierExportType.CONTEXT, electionEventId, temporaryCollectDirectoryPath);

		// then
		validateTargetDirectory(temporaryCollectDirectoryPath, VerifierExportType.CONTEXT);
	}

	@Test
	void collectTallyZip() {
		// given
		initializeSourceDirectory(workspace, VerifierExportType.TALLY);

		// when
		collectFileSystemService.collect(VerifierExportType.TALLY, electionEventId, temporaryCollectDirectoryPath);

		// then
		validateTargetDirectory(temporaryCollectDirectoryPath, VerifierExportType.TALLY);
	}

	private void initializeSourceDirectory(final Path baseDirectory, final VerifierExportType verifierExportType) {
		files.stream()
				.filter(file -> file.verifierExportType() == verifierExportType)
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

	private void validateTargetDirectory(final Path baseDirectory, final VerifierExportType exportType) {
		final Map<Boolean, ImmutableList<FileExportInformation>> filesByExistence = files.stream()
				.collect(Collectors.partitioningBy(
						file -> file.verifierExportType() != null && file.verifierExportType().equals(exportType), toImmutableList()));

		final Function<FileExportInformation, String> getPathName = file -> file.verifierPath() + file.fileName();
		validateFileExistence(baseDirectory, filesByExistence, getPathName);
	}

	private void validateFileExistence(final Path baseDirectory, final Map<Boolean, ImmutableList<FileExportInformation>> filesByExistence,
			final Function<FileExportInformation, String> getPathName) {
		filesByExistence.get(true).stream()
				.map(getPathName)
				.forEach(pathName -> assertTrue(baseDirectory.resolve(pathName).toFile().exists()));

		filesByExistence.get(false).stream()
				.map(getPathName)
				.forEach(pathName -> assertFalse(baseDirectory.resolve(pathName).toFile().exists()));
	}

	private ImmutableList<FileExportInformation> getFiles() {
		final List<FileExportInformation> fileExportInformationList = new ArrayList<>();

		final String configurationDirectory = CONFIGURATION + "/";
		final String electionEventDirectory = String.format("%s/", electionEventId);
		final String context = "context/";
		final String verificationCardSets = context + VERIFICATION_CARD_SETS + "/";
		final String tally = "tally/";
		final String ballotBoxes = tally + BALLOT_BOXES + "/";

		fileExportInformationList.addAll(List.of(
				new FileExportInformation(configurationDirectory, CONFIG_FILE_NAME_CONFIGURATION_ANONYMIZED, context, VerifierExportType.CONTEXT),
				new FileExportInformation(electionEventDirectory,
						String.format(TALLY_COMPONENT_ECH_0222_XML, TALLY_COMPONENT_ECH_0222_VERSION, ELECTION_EVENT_SEED), tally,
						VerifierExportType.TALLY),
				new FileExportInformation(electionEventDirectory,
						String.format(TALLY_COMPONENT_ECH_0222_XML, TALLY_COMPONENT_ECH_0222_VERSION, ELECTION_EVENT_SEED + "-wrong"))
				// unwanted file

		));

		fileExportInformationList.addAll(List.of(
				new FileExportInformation(electionEventDirectory, "controlComponentPublicKeysPayload.0.json"), // unwanted file
				new FileExportInformation(electionEventDirectory, "controlComponentPublicKeysPayload.1.json", context, VerifierExportType.CONTEXT),
				new FileExportInformation(electionEventDirectory, "controlComponentPublicKeysPayload.2.json", context, VerifierExportType.CONTEXT),
				new FileExportInformation(electionEventDirectory, "controlComponentPublicKeysPayload.3.json", context, VerifierExportType.CONTEXT),
				new FileExportInformation(electionEventDirectory, "controlComponentPublicKeysPayload.4.json", context, VerifierExportType.CONTEXT),
				new FileExportInformation(electionEventDirectory, "controlComponentPublicKeysPayload.5.json"), // unwanted file
				new FileExportInformation(electionEventDirectory, CONFIG_FILE_NAME_ELECTION_EVENT_CONTEXT_PAYLOAD, context,
						VerifierExportType.CONTEXT)
		));

		fileExportInformationList.addAll(verificationCardSetIds.stream()
				.flatMap(verificationCardSetId -> {
					final String sdmVerificationCardSetDirectory =
							electionEventDirectory + VERIFICATION_CARD_SETS + "/" + verificationCardSetId + "/";
					final String verifierVerificationCardSetDirectory = verificationCardSets + verificationCardSetId + "/";

					return Stream.of(
							new FileExportInformation(sdmVerificationCardSetDirectory, "wrongPayload.json"), // unwanted file
							new FileExportInformation(sdmVerificationCardSetDirectory, CONFIG_FILE_NAME_SETUP_COMPONENT_TALLY_DATA_PAYLOAD,
									verifierVerificationCardSetDirectory, VerifierExportType.CONTEXT));
				}).toList());

		fileExportInformationList.addAll(ballotBoxIds.stream()
				.flatMap(ballotBoxId -> {
					final String sdmBallotBoxDirectory = electionEventDirectory + BALLOT_BOXES + "/" + ballotBoxId + "/";
					final String verifierBallotBoxDirectory = ballotBoxes + ballotBoxId + "/";

					return Stream.of(
							new FileExportInformation(sdmBallotBoxDirectory, "controlComponentBallotBoxPayload_0.json"), // unwanted file
							new FileExportInformation(sdmBallotBoxDirectory, "controlComponentBallotBoxPayload_1.json", verifierBallotBoxDirectory,
									VerifierExportType.TALLY),
							new FileExportInformation(sdmBallotBoxDirectory, "controlComponentBallotBoxPayload_2.json", verifierBallotBoxDirectory,
									VerifierExportType.TALLY),
							new FileExportInformation(sdmBallotBoxDirectory, "controlComponentBallotBoxPayload_3.json", verifierBallotBoxDirectory,
									VerifierExportType.TALLY),
							new FileExportInformation(sdmBallotBoxDirectory, "controlComponentBallotBoxPayload_4.json", verifierBallotBoxDirectory,
									VerifierExportType.TALLY),
							new FileExportInformation(sdmBallotBoxDirectory, "controlComponentBallotBoxPayload_5.json"), // unwanted file
							new FileExportInformation(sdmBallotBoxDirectory, "controlComponentShufflePayload_0.json"), // unwanted file
							new FileExportInformation(sdmBallotBoxDirectory, "controlComponentShufflePayload_1.json", verifierBallotBoxDirectory,
									VerifierExportType.TALLY),
							new FileExportInformation(sdmBallotBoxDirectory, "controlComponentShufflePayload_2.json", verifierBallotBoxDirectory,
									VerifierExportType.TALLY),
							new FileExportInformation(sdmBallotBoxDirectory, "controlComponentShufflePayload_3.json", verifierBallotBoxDirectory,
									VerifierExportType.TALLY),
							new FileExportInformation(sdmBallotBoxDirectory, "controlComponentShufflePayload_4.json", verifierBallotBoxDirectory,
									VerifierExportType.TALLY),
							new FileExportInformation(sdmBallotBoxDirectory, "controlComponentShufflePayload_5.json"), // unwanted file
							new FileExportInformation(sdmBallotBoxDirectory, "tallyComponentShufflePayload.json", verifierBallotBoxDirectory,
									VerifierExportType.TALLY),
							new FileExportInformation(sdmBallotBoxDirectory, "tallyComponentVotesPayload.json", verifierBallotBoxDirectory,
									VerifierExportType.TALLY)
					);
				}).toList());

		return ImmutableList.from(fileExportInformationList);
	}

	private record FileExportInformation(String sdmPath, String fileName, String verifierPath, VerifierExportType verifierExportType) {
		public FileExportInformation(final String sdmPath, final String fileName) {
			this(sdmPath, fileName, null, null);
		}
	}
}
