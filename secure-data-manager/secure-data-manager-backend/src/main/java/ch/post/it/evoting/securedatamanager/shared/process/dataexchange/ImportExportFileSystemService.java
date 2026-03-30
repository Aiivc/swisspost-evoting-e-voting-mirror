/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.dataexchange;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.securedatamanager.shared.Constants.USB_DIRECTORY_NOT_A_DIRECTORY_MESSAGE;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.nio.file.Files;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.shared.process.FileSystemService;
import ch.post.it.evoting.securedatamanager.shared.process.PathResolver;

/**
 * This class imports and exports the SDM files needed to other SDM instances.
 * <p/>
 * The import will load all elections present on the given path, while the export will only export a single election.
 * <p/>
 * The needed files are defined by the {@link WhiteListService} class.
 */
@Service
public class ImportExportFileSystemService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ImportExportFileSystemService.class);

	private final PathResolver pathResolver;
	private final WhiteListService whiteListService;
	private final FileSystemService fileSystemService;

	public ImportExportFileSystemService(
			final PathResolver pathResolver,
			final WhiteListService whiteListService,
			final FileSystemService fileSystemService) {
		this.pathResolver = pathResolver;
		this.whiteListService = whiteListService;
		this.fileSystemService = fileSystemService;
	}

	/**
	 * Import the SDM file system according the whitelist.
	 *
	 * @param temporarySourceDirectory to import.
	 */
	public void importFileSystem(final Path temporarySourceDirectory) {
		checkNotNull(temporarySourceDirectory);
		checkArgument(Files.isDirectory(temporarySourceDirectory), USB_DIRECTORY_NOT_A_DIRECTORY_MESSAGE + "[%s]", temporarySourceDirectory);

		LOGGER.debug("Importing SDM file system... [temporarySourceDirectory: {}]", temporarySourceDirectory);

		final Path localSdmDirectory = pathResolver.resolveWorkspacePath();

		checkArgument(Files.isDirectory(localSdmDirectory), "localSdmDirectory is not a directory. [%s]", localSdmDirectory);

		whiteListService.getImportList().stream()
				.flatMap(pattern -> fileSystemService.getEligibleFiles(temporarySourceDirectory, pattern).stream())
				.forEach(file -> fileSystemService.copyFileIfNotExist()
						.accept(temporarySourceDirectory.resolve(file), localSdmDirectory.resolve(file)));

		LOGGER.info("SDM file system imported successfully. [temporarySourceDirectory: {}, localSdmDirectory: {}]", temporarySourceDirectory,
				localSdmDirectory);
	}

	/**
	 * Export the SDM file system according the whitelist.
	 *
	 * @param electionEventId          the election event id. Must be non-null and a valid UUID.
	 * @param temporaryTargetDirectory to export.
	 * @param exchangeIndex            the index of the exchange, used to determine the workflow step and filter the files to export accordingly. Must
	 *                                 be non-negative.
	 * @throws FailedValidationException if the election event ID is not a valid UUID.
	 * @throws NullPointerException      if the temporary target directory is null.
	 * @throws IllegalArgumentException  if the exchange index is negative or if the temporary target directory is not a directory.
	 */
	public void exportFileSystem(final String electionEventId, final Path temporaryTargetDirectory, final int exchangeIndex) {
		validateUUID(electionEventId);
		checkNotNull(temporaryTargetDirectory);
		checkArgument(Files.isDirectory(temporaryTargetDirectory), "temporaryTargetDirectory is not a directory. [%s]", temporaryTargetDirectory);
		checkArgument(exchangeIndex >= 0, "Exchange index must be non-negative.");

		LOGGER.debug("Exporting SDM file system... [electionEventId: {}, temporaryTargetDirectory: {}, exchangeIndex: {}]", electionEventId,
				temporaryTargetDirectory, exchangeIndex);

		final Path workspace = pathResolver.resolveWorkspacePath();

		whiteListService.getExportList(electionEventId, exchangeIndex).stream()
				.flatMap(pattern -> fileSystemService.getEligibleFiles(workspace, pattern).stream())
				.forEach(file -> fileSystemService.copyFile().accept(workspace.resolve(file), temporaryTargetDirectory.resolve(file)));

		LOGGER.info("SDM file system exported successfully. [electionEventId: {}, temporaryTargetDirectory: {}, exchangeIndex: {}]", electionEventId,
				temporaryTargetDirectory, exchangeIndex);
	}

}
