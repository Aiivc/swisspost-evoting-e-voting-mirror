/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.voteverification.service;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;

import javax.ejb.Stateless;
import javax.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.domain.configuration.SetupComponentVerificationCardKeystoresPayload;
import ch.post.it.evoting.domain.configuration.VerificationCardKeystore;
import ch.post.it.evoting.votingserver.commons.beans.exceptions.DuplicateEntryException;
import ch.post.it.evoting.votingserver.voteverification.domain.model.content.SetupComponentVerificationCardKeystoreEntity;
import ch.post.it.evoting.votingserver.voteverification.domain.model.content.SetupComponentVerificationCardKeystoreRepository;

/**
 * Saves the setup component verification card keystores.
 */
@Stateless
public class SetupComponentVerificationCardKeystoreService {

	private static final Logger LOGGER = LoggerFactory.getLogger(SetupComponentVerificationCardKeystoreService.class);

	private final ObjectMapper objectMapper;
	private final SetupComponentVerificationCardKeystoreRepository setupComponentVerificationCardKeystoreRepository;

	@Inject
	public SetupComponentVerificationCardKeystoreService(final ObjectMapper objectMapper,
			final SetupComponentVerificationCardKeystoreRepository setupComponentVerificationCardKeystoreRepository) {
		this.objectMapper = objectMapper;
		this.setupComponentVerificationCardKeystoreRepository = setupComponentVerificationCardKeystoreRepository;
	}

	/**
	 * Saves the setup component verification card keystores.
	 *
	 * @param setupComponentVerificationCardKeystoresPayload the setup component verification card keystores payload. Must be non-null.
	 * @throws NullPointerException    if the setup component verification card keystores is null.
	 * @throws DuplicateEntryException if the setup component verification card keystores is already saved in the database.
	 * @throws UncheckedIOException    if an error occurs while serializing the setup component verification card keystores.
	 */
	public void save(final SetupComponentVerificationCardKeystoresPayload setupComponentVerificationCardKeystoresPayload)
			throws DuplicateEntryException, UncheckedIOException {

		checkNotNull(setupComponentVerificationCardKeystoresPayload);

		final String electionEventId = setupComponentVerificationCardKeystoresPayload.getElectionEventId();
		final String verificationCardSetId = setupComponentVerificationCardKeystoresPayload.getVerificationCardSetId();

		for (final VerificationCardKeystore verificationCardKeystore : setupComponentVerificationCardKeystoresPayload.getVerificationCardKeystores()) {
			saveVerificationCardKeystore(electionEventId, verificationCardSetId, verificationCardKeystore);
		}

		LOGGER.info(
				"Setup component verification card keystores successfully saved in vote verification. [electionEventId: {}, verificationCardSetId: {}]",
				electionEventId, verificationCardSetId);
	}

	private void saveVerificationCardKeystore(final String electionEventId, final String verificationCardSetId,
			final VerificationCardKeystore verificationCardKeystore) throws DuplicateEntryException {

		final SetupComponentVerificationCardKeystoreEntity setupComponentVerificationCardKeystoreEntity = new SetupComponentVerificationCardKeystoreEntity();
		setupComponentVerificationCardKeystoreEntity.setVerificationCardId(verificationCardKeystore.verificationCardId());
		setupComponentVerificationCardKeystoreEntity.setVerificationCardSetId(verificationCardSetId);
		setupComponentVerificationCardKeystoreEntity.setElectionEventId(electionEventId);

		final byte[] serializedVerificationCardKeystore;
		try {
			serializedVerificationCardKeystore = objectMapper.writeValueAsBytes(verificationCardKeystore);
		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException(String.format(
					"Failed to serialize the setup component verification card keystore. [electionEventId: %s, verificationCardSetId: %s, verificationCardId: %s]",
					electionEventId, verificationCardSetId, verificationCardKeystore.verificationCardId()), e);
		}
		setupComponentVerificationCardKeystoreEntity.setVerificationCardKeystore(serializedVerificationCardKeystore);

		setupComponentVerificationCardKeystoreRepository.save(setupComponentVerificationCardKeystoreEntity);
	}

	/**
	 * Loads the verification card keystore related to the given ids.
	 *
	 * @param electionEventId       the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId the verification card set id. Must be non-null and a valid UUID.
	 * @param verificationCardId    the verification card id. Must be non-null and a valid UUID.
	 * @return the verification card keystore.
	 * @throws NullPointerException      if any input is null.
	 * @throws FailedValidationException if any input is not a valid UUID.
	 */
	public VerificationCardKeystore loadVerificationCardKeystore(final String electionEventId, final String verificationCardSetId,
			final String verificationCardId) {

		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);
		validateUUID(verificationCardId);

		final SetupComponentVerificationCardKeystoreEntity entity = setupComponentVerificationCardKeystoreRepository.find(verificationCardId);

		try {
			return objectMapper.readValue(entity.getVerificationCardKeystore(), VerificationCardKeystore.class);
		} catch (final IOException e) {
			throw new UncheckedIOException(String.format(
					"Failed to deserialize the setup component verification card keystore. [electionEventId: %s, verificationCardSetId: %s, verificationCardId: %s]",
					electionEventId, verificationCardSetId, verificationCardId), e);
		}
	}

	/**
	 * Loads the setup component verification card keystore entity related to the given ids.
	 *
	 * @param electionEventId    the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardId the verification card id. Must be non-null and a valid UUID.
	 * @return the setup component verification card keystore entity.
	 * @throws NullPointerException      if any input is null.
	 * @throws FailedValidationException if any input is not a valid UUID.
	 */
	public SetupComponentVerificationCardKeystoreEntity load(final String electionEventId, final String verificationCardId) {

		validateUUID(electionEventId);
		validateUUID(verificationCardId);

		return setupComponentVerificationCardKeystoreRepository.find(verificationCardId);
	}
}
