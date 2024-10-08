/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online.process.download;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.securedatamanager.shared.process.Status.VCS_DOWNLOADED;
import static com.google.common.base.Preconditions.checkState;

import java.io.IOException;
import java.io.UncheckedIOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.securedatamanager.shared.process.ConfigurationEntityStatusService;
import ch.post.it.evoting.securedatamanager.shared.process.NodeContributionsResponsesFileRepository;
import ch.post.it.evoting.securedatamanager.shared.process.SetupComponentVerificationDataPayloadFileRepository;
import ch.post.it.evoting.securedatamanager.shared.process.VerificationCardSetRepository;

/**
 * This is an application service that manages verification card sets.
 */
@Service
@ConditionalOnProperty(prefix = "role", name = { "isSetup", "isTally" }, havingValue = "false")
public class VerificationCardSetDownloadService {

	private static final Logger LOGGER = LoggerFactory.getLogger(VerificationCardSetDownloadService.class);

	private final boolean deleteNodeContributions;
	private final VerificationCardSetRepository verificationCardSetRepository;
	private final ConfigurationEntityStatusService configurationEntityStatusService;
	private final NodeContributionsResponsesFileRepository nodeContributionsResponsesFileRepository;
	private final EncryptedLongReturnCodeSharesDownloadService encryptedLongReturnCodeSharesDownloadService;
	private final SetupComponentVerificationDataPayloadFileRepository setupComponentVerificationDataPayloadFileRepository;

	public VerificationCardSetDownloadService(
			@Value("${download-genenclongcodeshares.delete}")
			final boolean deleteNodeContributions,
			final VerificationCardSetRepository verificationCardSetRepository,
			final ConfigurationEntityStatusService configurationEntityStatusService,
			final NodeContributionsResponsesFileRepository nodeContributionsResponsesFileRepository,
			final EncryptedLongReturnCodeSharesDownloadService encryptedLongReturnCodeSharesDownloadService,
			final SetupComponentVerificationDataPayloadFileRepository setupComponentVerificationDataPayloadFileRepository) {
		this.deleteNodeContributions = deleteNodeContributions;
		this.verificationCardSetRepository = verificationCardSetRepository;
		this.configurationEntityStatusService = configurationEntityStatusService;
		this.nodeContributionsResponsesFileRepository = nodeContributionsResponsesFileRepository;
		this.encryptedLongReturnCodeSharesDownloadService = encryptedLongReturnCodeSharesDownloadService;
		this.setupComponentVerificationDataPayloadFileRepository = setupComponentVerificationDataPayloadFileRepository;
	}

	/**
	 * Download the computed values for a verification card set.
	 */
	public void download(final String electionEventId, final String verificationCardSetId) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		LOGGER.info("Downloading the computed values. [electionEventId: {}, verificationCardSetId: {}]", electionEventId, verificationCardSetId);

		if (deleteNodeContributions) {
			try {
				nodeContributionsResponsesFileRepository.deleteNodeContributions(electionEventId, verificationCardSetId);
			} catch (final IOException e) {
				throw new UncheckedIOException(
						String.format(
								"Failed to delete node contribution before verification cards download. [electionEventId: %s, verificationCardSetId: %s]",
								electionEventId, verificationCardSetId), e);
			}
		}

		final int chunkCount = setupComponentVerificationDataPayloadFileRepository.getCount(electionEventId, verificationCardSetId);

		checkState(chunkCount > 0, "No chunk found for download. [electionEventId: %s, verificationCardSetId: %s]", electionEventId,
				verificationCardSetId);

		encryptedLongReturnCodeSharesDownloadService.downloadGenEncLongCodeShares(electionEventId, verificationCardSetId, chunkCount)
				.doOnNext(contributions -> {
					final int chunkId = contributions.get(0).getChunkId();
					nodeContributionsResponsesFileRepository.writeNodeContributions(electionEventId, verificationCardSetId, chunkId, contributions);
					LOGGER.debug("Node contributions saved. [electionEventId: {}, verificationCardSetId: {}, chunkId: {}]", electionEventId,
							verificationCardSetId, chunkId);
				})
				.sequential()
				.doOnComplete(() -> {
					LOGGER.debug("Download of all chunks completed. [electionEventId: {}, verificationCardSetId: {}]", electionEventId,
							verificationCardSetId);

					configurationEntityStatusService.update(VCS_DOWNLOADED.name(), verificationCardSetId, verificationCardSetRepository);
					LOGGER.debug("Verification card set updated. [electionEventId: {}, verificationCardSetId: {}]", electionEventId,
							verificationCardSetId);
				})
				.blockLast();
	}
}
