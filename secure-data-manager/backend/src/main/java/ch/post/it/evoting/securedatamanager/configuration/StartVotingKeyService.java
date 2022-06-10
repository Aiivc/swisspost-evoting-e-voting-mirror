/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.securedatamanager.configuration;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.File;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.securedatamanager.commons.Constants;

/**
 * Allows saving, retrieving and finding start voting keys
 */
@Service
public class StartVotingKeyService {
	private static final Logger LOGGER = LoggerFactory.getLogger(StartVotingKeyService.class);

	private final StartVotingKeyRepository startVotingKeyRepository;

	public StartVotingKeyService(final StartVotingKeyRepository startVotingKeyRepository) {
		this.startVotingKeyRepository = startVotingKeyRepository;
	}

	/**
	 * Saves a start voting key for the given {@code electionEventId}, {@code verificationCardSetId}, {@code verificationCardId}.
	 *
	 * @param electionEventId       the election event id.
	 * @param verificationCardSetId the verification card set id.
	 * @param verificationCardId    the verification card id.
	 * @param value                 the value of start voting key to save.
	 * @throws FailedValidationException if any of {@code electionEventId}, {@code verificationCardSetId}, {@code verificationCardId} are invalid.
	 * @throws NullPointerException      if any of {@code electionEventId}, {@code verificationCardSetId}, {@code verificationCardId}, {@code value}
	 *                                   is null.
	 */
	public void save(final String electionEventId, final String verificationCardSetId, final String verificationCardId, final String value) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);
		validateUUID(verificationCardId);
		checkNotNull(value);

		createPath(electionEventId, verificationCardSetId);

		startVotingKeyRepository.save(electionEventId, verificationCardSetId, verificationCardId, value);
		LOGGER.info("Saved start voting key. [electionEventId: {}, verificationCardSetId: {}, verificationCardId: {}]", electionEventId,
				verificationCardSetId, verificationCardId);
	}

	/**
	 * Checks if a start voting key exist for the given {@code electionEventId}, {@code verificationCardSetId}, {@code verificationCardId}.
	 *
	 * @param electionEventId       the election event id.
	 * @param verificationCardSetId the verification card set id.
	 * @param verificationCardId    the verification card id.
	 * @return {@code true} if the start voting key is present, {@code false} otherwise.
	 * @throws FailedValidationException if any of {@code electionEventId}, {@code verificationCardSetId}, {@code verificationCardId} are invalid.
	 * @throws NullPointerException      if any of {@code electionEventId}, {@code verificationCardSetId}, {@code verificationCardId} is null.
	 */
	public boolean exist(final String electionEventId, final String verificationCardSetId, final String verificationCardId) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);
		validateUUID(verificationCardId);

		return startVotingKeyRepository.existsById(electionEventId, verificationCardSetId, verificationCardId);
	}

	/**
	 * Loads the start voting key for the given {@code electionEventId}, {@code verificationCardSetId}, {@code verificationCardId}. The result of this
	 * method is cached.
	 *
	 * @param electionEventId       the election event id.
	 * @param verificationCardSetId the verification card set id.
	 * @param verificationCardId    the verification card id.
	 * @return the start voting key for {@code electionEventId}, {@code verificationCardSetId}, {@code verificationCardId}.
	 * @throws FailedValidationException if any of {@code electionEventId}, {@code verificationCardSetId}, {@code verificationCardId} are invalid.
	 * @throws NullPointerException      if any of {@code electionEventId}, {@code verificationCardSetId}, {@code verificationCardId} is null.
	 * @throws IllegalStateException     if the requested start voting key is not present.
	 */
	@Cacheable("startVotingKeys")
	public String load(final String electionEventId, final String verificationCardSetId, final String verificationCardId) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);
		validateUUID(verificationCardId);

		final String value = startVotingKeyRepository.findById(electionEventId, verificationCardSetId, verificationCardId)
				.orElseThrow(() -> new IllegalStateException(
						String.format(
								"Requested start voting key is not present. [electionEventId: %s, verificationCardSetId: %s, verificationCardId: %s]",
								electionEventId, verificationCardSetId, verificationCardId)));

		LOGGER.info("Loaded start voting key. [electionEventId: {}, verificationCardSetId: {}, verificationCardId: {}]",
				electionEventId, verificationCardSetId, verificationCardId);

		return value;
	}

	private void createPath(final String electionEventId, final String verificationCardSetId) {
		final Path startVotingKeyDirPath = this.startVotingKeyRepository.pathResolver
				.resolveOfflinePath(electionEventId)
				.resolve(Constants.CONFIG_START_VOTING_KEYS_DIRECTORY)
				.resolve(verificationCardSetId);

		final File startVotingKeyDirPathFile = startVotingKeyDirPath.toFile();

		if (!startVotingKeyDirPathFile.exists() && !startVotingKeyDirPathFile.mkdirs()) {
			throw new IllegalStateException(String.format(
					"An error occurred while creating the directory for saving the start voting key. [electionEventId %s, verificationCardSetId %s]",
					electionEventId, verificationCardSetId));
		}

	}
}
