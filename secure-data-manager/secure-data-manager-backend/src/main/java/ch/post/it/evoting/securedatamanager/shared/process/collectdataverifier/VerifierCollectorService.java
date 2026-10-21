/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.collectdataverifier;

import static ch.post.it.evoting.evotinglibraries.domain.validations.EncryptionParametersSeedValidation.validateSeed;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.evotinglibraries.protocol.algorithms.channelsecurity.StreamableSymmetricEncryptionDecryptionService.validatePlaintextSize;
import static ch.post.it.evoting.evotinglibraries.xml.XsdConstants.TALLY_COMPONENT_ECH_0222_VERSION;
import static ch.post.it.evoting.securedatamanager.shared.Constants.DATE_TIME_FORMAT_PATTERN;
import static ch.post.it.evoting.securedatamanager.shared.Constants.TALLY_COMPONENT_ECH_0222_XML;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.domain.validations.PasswordValidation;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.channelsecurity.StreamableSymmetricEncryptionDecryptionService;
import ch.post.it.evoting.evotinglibraries.toolbox.OutputToInputStreamConverter;
import ch.post.it.evoting.securedatamanager.shared.process.CompressionService;
import ch.post.it.evoting.securedatamanager.shared.process.FileSystemService;
import ch.post.it.evoting.securedatamanager.shared.process.PathResolver;
import ch.post.it.evoting.securedatamanager.shared.process.VerifierExportType;

@Service
public class VerifierCollectorService {
	private static final Logger LOGGER = LoggerFactory.getLogger(VerifierCollectorService.class);
	private static final ImmutableByteArray ASSOCIATED_DATA = ImmutableByteArray.EMPTY;
	private static final String FILE_NAME_PATTERN = "Dataset-%s-%s-%s.zip"; // Dataset-{$Type}-{Seed}-{timestamp}.zip ($Type is context or tally)

	private final PathResolver pathResolver;
	private final CompressionService compressionService;
	private final CollectFileSystemService collectFileSystemService;
	private final VerifierDatasetManifestService verifierDatasetManifestService;
	private final StreamableSymmetricEncryptionDecryptionService symmetricEncryptionDecryptionService;

	private final char[] verifierExportZipPassword;
	private final String electionEventSeed;
	private final FileSystemService fileSystemService;

	public VerifierCollectorService(
			final PathResolver pathResolver,
			final CompressionService compressionService,
			final CollectFileSystemService collectFileSystemService,
			final VerifierDatasetManifestService verifierDatasetManifestService,
			final StreamableSymmetricEncryptionDecryptionService symmetricEncryptionDecryptionService,
			@Value("${sdm.process.collect-data-verifier.zip-password}")
			final char[] verifierExportZipPassword,
			@Value("${sdm.election-event-seed}")
			final String electionEventSeed,
			final FileSystemService fileSystemService) {
		this.pathResolver = pathResolver;
		this.compressionService = compressionService;
		this.collectFileSystemService = collectFileSystemService;
		this.verifierDatasetManifestService = verifierDatasetManifestService;
		this.symmetricEncryptionDecryptionService = symmetricEncryptionDecryptionService;
		this.verifierExportZipPassword = PasswordValidation.validate(verifierExportZipPassword, "verifier export zip", StandardCharsets.ISO_8859_1);
		this.electionEventSeed = validateSeed(electionEventSeed);
		this.fileSystemService = fileSystemService;
	}

	/**
	 * Collects the SDM files needed for the Verifier, based on the provided export type and election event ID, and creates an encrypted zip file with
	 * them.
	 *
	 * @param verifierExportType the type of data to be collected, must not be null.
	 * @param electionEventId    the ID of the election event for which the data is being collected, must be a valid UUID.
	 * @throws NullPointerException      if any of the parameters is null.
	 * @throws FailedValidationException if the election event ID is not a valid UUID or if the collected data exceeds the maximum size supported by
	 *                                   AES-GCM. No dataset file is created in the latter case.
	 */
	public void collectDataset(final VerifierExportType verifierExportType, final String electionEventId) {
		checkNotNull(verifierExportType);
		validateUUID(electionEventId);

		LOGGER.debug("Collecting dataset... [verifierExportType: {}, electionEventId: {}]", verifierExportType, electionEventId);

		final Path temporaryCollectDirectoryPath = fileSystemService.createTemporaryDirectory();
		try {
			verifierDatasetManifestService.createManifest(electionEventId, verifierExportType, temporaryCollectDirectoryPath);
			collectFileSystemService.collect(verifierExportType, electionEventId, temporaryCollectDirectoryPath);

			validatePlaintextSize(compressionService.estimateZipSize(temporaryCollectDirectoryPath));

			final String datasetFilename = getExportFilename(verifierExportType, true);
			final Path filePath = pathResolver.resolveVerifierOutputPath().resolve(datasetFilename);

			try (final OutputToInputStreamConverter converter = new OutputToInputStreamConverter();
					final InputStream zipInputStream = converter.convert(os -> {
						try {
							compressionService.zipDirectory(os, temporaryCollectDirectoryPath);
						} catch (final IOException e) {
							throw new UncheckedIOException(e);
						}
					});
					final OutputStream outputStream = new FileOutputStream(filePath.toString())) {
				symmetricEncryptionDecryptionService.genStreamCiphertext(outputStream, zipInputStream, verifierExportZipPassword,
						ASSOCIATED_DATA);
			}
		} catch (final IOException e) {
			throw new UncheckedIOException("Error during export.", e);
		} finally {
			fileSystemService.deleteDirectory(temporaryCollectDirectoryPath);
		}
	}

	/**
	 * Generates the export filename for the given verifier export type, election event seed and current timestamp.
	 *
	 * @param verifierExportType the type of data to be collected, must not be null.
	 * @param withExportTime     a boolean indicating whether to include the export time in the filename. If true, the current timestamp will be
	 *                           included; if false, a wildcard character will be used instead.
	 * @return the generated export filename.
	 * @throws NullPointerException if the verifier export type is null.
	 */
	public String getExportFilename(final VerifierExportType verifierExportType, final boolean withExportTime) {
		checkNotNull(verifierExportType);
		final String verifierExportTypeName = verifierExportType.toString().toLowerCase(Locale.ENGLISH);

		final String exportTime;
		if (withExportTime) {
			final LocalDateTime timestamp = LocalDateTimeUtils.now();
			final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern(DATE_TIME_FORMAT_PATTERN);
			exportTime = timestamp.format(timeFormatter);
		} else {
			exportTime = "*";
		}

		return String.format(FILE_NAME_PATTERN, verifierExportTypeName, electionEventSeed, exportTime);
	}

	public String getExportECH0222Filename(final VerifierExportType verifierExportType) {
		checkNotNull(verifierExportType);
		return String.format(TALLY_COMPONENT_ECH_0222_XML, TALLY_COMPONENT_ECH_0222_VERSION, electionEventSeed);
	}

}
