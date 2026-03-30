/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.collectdataverifier;

import static ch.post.it.evoting.evotinglibraries.domain.validations.EncryptionParametersSeedValidation.validateSeed;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.shared.process.FileSystemService;
import ch.post.it.evoting.securedatamanager.shared.process.PathResolver;
import ch.post.it.evoting.securedatamanager.shared.process.VerifierExportType;

/**
 * This class collects the SDM files needed for the Verifier.
 * <p/>
 * The needed files are defined by the {@link VerifierWhiteList} class.
 */
@Service
public class CollectFileSystemService {

	private static final Logger LOGGER = LoggerFactory.getLogger(CollectFileSystemService.class);

	private final String electionEventSeed;
	private final PathResolver pathResolver;
	private final FileSystemService fileSystemService;

	public CollectFileSystemService(
			final PathResolver pathResolver,
			@Value("${sdm.election-event-seed}")
			final String electionEventSeed,
			final FileSystemService fileSystemService) {
		this.electionEventSeed = validateSeed(electionEventSeed);
		this.pathResolver = pathResolver;
		this.fileSystemService = fileSystemService;
	}

	/**
	 * Collects the SDM files needed for the Verifier, based on the provided export type and election event ID, and copies them to the specified zip
	 * directory.
	 *
	 * @param verifierExportType the type of data to be collected, which must not be null.
	 * @param electionEventId    the ID of the election event for which the data is being collected, which must be a valid UUID.
	 * @param zipDirectory       the path to the directory where the collected files will be copied, which must not be null.
	 * @throws NullPointerException      if any of the parameters is null.
	 * @throws FailedValidationException if the election event ID is not a valid UUID.
	 */
	public void collect(final VerifierExportType verifierExportType, final String electionEventId, final Path zipDirectory) {
		checkNotNull(verifierExportType);
		validateUUID(electionEventId);
		checkNotNull(zipDirectory);

		LOGGER.debug("Collecting dataset... [verifierExportType: {}, electionEventId: {}, zipDirectory: {}]", verifierExportType, electionEventId,
				zipDirectory);

		final Path workspacePath = pathResolver.resolveWorkspacePath();

		record FileEntry(Path root, Path file, VerifierWhiteList.VerifierEntry verifierEntry) {
		}

		VerifierWhiteList.getList(verifierExportType, electionEventId, electionEventSeed).stream()
				.flatMap(verifierEntry -> fileSystemService.getEligibleFiles(workspacePath, verifierEntry.pattern()).stream()
						.map(file -> new FileEntry(workspacePath, file, verifierEntry)))
				.parallel()
				.forEach(fileEntry -> {
					final Path file = fileEntry.file();
					final int nameCount = file.getNameCount();
					final boolean extendWithParentFolder = fileEntry.verifierEntry().extendWithParentFolder();

					final Path destinationFinalPath = extendWithParentFolder ? file.subpath(nameCount - 2, nameCount) : file.getFileName();

					fileSystemService.copyFile().accept(fileEntry.root().resolve(file),
							zipDirectory.resolve(fileEntry.verifierEntry().destinationPath()).resolve(destinationFinalPath));
				});

		LOGGER.info("Dataset collected successfully. [verifierExportType: {}, electionEventId: {}, zipDirectory: {}]", verifierExportType,
				electionEventId, zipDirectory);
	}
}
