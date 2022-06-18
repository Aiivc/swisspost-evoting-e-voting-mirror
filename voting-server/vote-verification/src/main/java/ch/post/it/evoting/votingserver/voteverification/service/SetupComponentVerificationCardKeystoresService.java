/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.voteverification.service;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.io.IOException;
import java.io.UncheckedIOException;

import javax.ejb.Stateless;
import javax.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.MoreCollectors;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.domain.configuration.SetupComponentVerificationCardKeystoresPayload;
import ch.post.it.evoting.domain.configuration.VerificationCardKeystore;
import ch.post.it.evoting.votingserver.commons.beans.exceptions.DuplicateEntryException;
import ch.post.it.evoting.votingserver.voteverification.domain.model.content.SetupComponentVerificationCardKeystoresEntity;
import ch.post.it.evoting.votingserver.voteverification.domain.model.content.SetupComponentVerificationCardKeystoresRepository;

/**
 * Saves the setup component verification card keystores.
 */
@Stateless
public class SetupComponentVerificationCardKeystoresService {

	private static final Logger LOGGER = LoggerFactory.getLogger(SetupComponentVerificationCardKeystoresService.class);

	private final ObjectMapper objectMapper;
	private final SetupComponentVerificationCardKeystoresRepository setupComponentVerificationCardKeystoresRepository;

	@Inject
	public SetupComponentVerificationCardKeystoresService(final ObjectMapper objectMapper,
			final SetupComponentVerificationCardKeystoresRepository setupComponentVerificationCardKeystoresRepository) {
		this.objectMapper = objectMapper;
		this.setupComponentVerificationCardKeystoresRepository = setupComponentVerificationCardKeystoresRepository;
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

		final SetupComponentVerificationCardKeystoresEntity setupComponentVerificationCardKeystoresEntity = new SetupComponentVerificationCardKeystoresEntity();

		setupComponentVerificationCardKeystoresEntity.setVerificationCardSetId(verificationCardSetId);
		setupComponentVerificationCardKeystoresEntity.setElectionEventId(electionEventId);

		final byte[] serializedSetupComponentVerificationCardKeystoresPayload;
		try {
			serializedSetupComponentVerificationCardKeystoresPayload = objectMapper.writeValueAsBytes(setupComponentVerificationCardKeystoresPayload);
		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException("Failed to serialize the setup component verification card keystores.", e);
		}
		setupComponentVerificationCardKeystoresEntity.setSetupComponentVerificationCardKeystores(
				serializedSetupComponentVerificationCardKeystoresPayload);

		setupComponentVerificationCardKeystoresRepository.save(setupComponentVerificationCardKeystoresEntity);
		LOGGER.info(
				"Setup component verification card keystores successfully saved in vote verification. [electionEventId: {}, verificationCardSetId: {}]",
				electionEventId, verificationCardSetId);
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

		final SetupComponentVerificationCardKeystoresPayload setupComponentVerificationCardKeystoresPayload = load(electionEventId,
				verificationCardSetId);

		return setupComponentVerificationCardKeystoresPayload.getVerificationCardKeystores().stream()
				.filter(verificationCardKeystore -> verificationCardId.equals(verificationCardKeystore.verificationCardId()))
				.collect(MoreCollectors.onlyElement());
	}

	private SetupComponentVerificationCardKeystoresPayload load(final String electionEventId, final String verificationCardSetId) {
		final SetupComponentVerificationCardKeystoresEntity setupComponentVerificationCardKeystoresEntity = setupComponentVerificationCardKeystoresRepository.find(
				verificationCardSetId);

		checkState(setupComponentVerificationCardKeystoresEntity != null, "The requested entity could not be found");

		try {
			return objectMapper.readValue(setupComponentVerificationCardKeystoresEntity.getSetupComponentVerificationCardKeystores(),
					SetupComponentVerificationCardKeystoresPayload.class);
		} catch (final IOException e) {
			throw new UncheckedIOException(String.format(
					"Failed to deserialize the setup component verification card keystores payload. [electionEventId: %s, verificationCardSetId: %s]",
					electionEventId, verificationCardSetId), e);
		}
	}
}
