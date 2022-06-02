/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.voteverification.service;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;

import javax.ejb.Stateless;
import javax.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.configuration.ElectionEventContext;
import ch.post.it.evoting.domain.configuration.ElectionEventContextPayload;
import ch.post.it.evoting.votingserver.commons.beans.exceptions.DuplicateEntryException;
import ch.post.it.evoting.votingserver.commons.beans.exceptions.ResourceNotFoundException;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RetrofitConsumer;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RetrofitException;
import ch.post.it.evoting.votingserver.voteverification.domain.common.VotingClientPublicKeys;
import ch.post.it.evoting.votingserver.voteverification.domain.model.electioncontext.ElectionEventContextEntity;
import ch.post.it.evoting.votingserver.voteverification.domain.model.electioncontext.ElectionEventContextRepository;
import ch.post.it.evoting.votingserver.voteverification.domain.model.electioncontext.ElectionEventEntity;
import ch.post.it.evoting.votingserver.voteverification.infrastructure.remote.MessageBrokerOrchestratorClient;

/**
 * Saves the election event context - in interaction with the control components. Retrieves the voting client public keys.
 */
@Stateless
public class ElectionEventContextService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ElectionEventContextService.class);

	private static final String GROUP = "group";

	private final ObjectMapper objectMapper;
	private final ElectionEventContextRepository electionEventContextRepository;
	private final ElectionEventService encryptionParametersService;
	private final MessageBrokerOrchestratorClient messageBrokerOrchestratorClient;

	@Inject
	ElectionEventContextService(final ObjectMapper objectMapper,
			final ElectionEventContextRepository electionEventContextRepository,
			final ElectionEventService encryptionParametersService,
			final MessageBrokerOrchestratorClient messageBrokerOrchestratorClient) {
		this.objectMapper = objectMapper;
		this.electionEventContextRepository = electionEventContextRepository;
		this.encryptionParametersService = encryptionParametersService;
		this.messageBrokerOrchestratorClient = messageBrokerOrchestratorClient;
	}

	/**
	 * Saves the election event context and uploads it to the control components.
	 *
	 * @param electionEventContextPayload the request payload. Must be non null.
	 * @throws NullPointerException             if {@code electionEventContextPayload} is null.
	 * @throws IllegalStateException            if an error occurred while verifying the signature of the election event context payload.
	 * @throws InvalidPayloadSignatureException if the signature of the election event context payload is invalid.
	 * @throws DuplicateEntryException          if the election event context is already saved in the database.
	 * @throws UncheckedIOException             if an error occurs while serializing the election event context.
	 * @throws RetrofitException                if an error occurs while saving from the message broker orchestrator.
	 */
	public void saveElectionEventContext(final ElectionEventContextPayload electionEventContextPayload)
			throws DuplicateEntryException, RetrofitException {
		checkNotNull(electionEventContextPayload);

		final String electionEventId = electionEventContextPayload.getElectionEventContext().getElectionEventId();

		// save election event context in vote verification
		electionEventContextRepository.save(getElectionEventContextEntity(electionEventContextPayload.getElectionEventContext()));
		LOGGER.info("Election event context successfully saved in vote verification. [electionEventId: {}]", electionEventId);

		// upload election event context to control components
		RetrofitConsumer.processResponse(
				messageBrokerOrchestratorClient.uploadElectionEventContext(electionEventId, electionEventContextPayload));

		LOGGER.info("Election event context successfully uploaded to the control components. [electionEventId: {}]", electionEventId);
	}

	private ElectionEventContextEntity getElectionEventContextEntity(final ElectionEventContext electionEventContext) {
		final ElectionEventContextEntity electionEventContextEntity = new ElectionEventContextEntity();
		electionEventContextEntity.setStartTime(electionEventContext.getStartTime());
		electionEventContextEntity.setFinishTime(electionEventContext.getFinishTime());

		final byte[] serializedCombinedControlComponentPublicKeys;
		final byte[] serializedElectoralBoardPublicKey;
		final byte[] serializedElectionPublicKey;
		final byte[] serializedChoiceReturnCodesPublicKey;
		final ElectionEventEntity electionEventEntity;
		try {
			serializedCombinedControlComponentPublicKeys = objectMapper.writeValueAsBytes(
					electionEventContext.getCombinedControlComponentPublicKeys());
			serializedElectoralBoardPublicKey = objectMapper.writeValueAsBytes(electionEventContext.getElectoralBoardPublicKey());
			serializedElectionPublicKey = objectMapper.writeValueAsBytes(electionEventContext.getElectionPublicKey());
			serializedChoiceReturnCodesPublicKey = objectMapper.writeValueAsBytes(electionEventContext.getChoiceReturnCodesEncryptionPublicKey());
			electionEventEntity = encryptionParametersService.retrieveElectionEventEncryptionParameters(
					electionEventContext.getElectionEventId());
		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException("Failed to serialize election event context.", e);
		} catch (final ResourceNotFoundException e) {
			throw new IllegalStateException(
					String.format("Election event encryption parameters not found. [electionEventId: %s]", electionEventContext.getElectionEventId()),
					e);
		}
		electionEventContextEntity.setCombinedControlComponentPublicKeys(serializedCombinedControlComponentPublicKeys);
		electionEventContextEntity.setElectoralBoardPublicKey(serializedElectoralBoardPublicKey);
		electionEventContextEntity.setElectionPublicKey(serializedElectionPublicKey);
		electionEventContextEntity.setChoiceReturnCodesEncryptionPublicKey(serializedChoiceReturnCodesPublicKey);
		electionEventContextEntity.setElectionEventEntity(electionEventEntity);

		return electionEventContextEntity;
	}

	/**
	 * Retrieves the election event context for a given election event id and recovers the voting client public keys using the given tenant id,
	 * election event id and verification card set id.
	 *
	 * @param tenantId              the tenant id.
	 * @param electionEventId       the election event id.
	 * @param verificationCardSetId the verification card set id.
	 * @return the voting client public keys.
	 * @throws ResourceNotFoundException if
	 *                                   <ul>
	 *                                   	<li>There is no election event context with the given election event id.</li>
	 *                                   	<li>There is no verification content with the given tenant id, election event id and verification card set id.</li>
	 *                                   </ul>
	 */
	public VotingClientPublicKeys getVotingClientPublicKeys(final String tenantId, final String electionEventId,
			final String verificationCardSetId) throws ResourceNotFoundException {
		checkNotNull(tenantId);
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		// retrieve the election event context
		final ElectionEventContextEntity electionEventContextEntity;
		final ElectionEventEntity encryptionParametersEntity = encryptionParametersService.retrieveElectionEventEncryptionParameters(electionEventId);
		try {
			electionEventContextEntity = electionEventContextRepository.findByElectionEventId(encryptionParametersEntity);
			LOGGER.info("Election event context found. [electionEventId: {}]", electionEventId);
		} catch (final ResourceNotFoundException e) {
			LOGGER.error("Election event context not found. [electionEventId: {}]", electionEventId);
			throw e;
		}

		// retrieve group
		final byte[] encryptionGroupBytes = encryptionParametersEntity.getEncryptionGroup();
		final GqGroup gqGroup;
		try {
			gqGroup = objectMapper.readValue(encryptionGroupBytes, GqGroup.class);
		} catch (IOException e) {
			throw new UncheckedIOException("Could not retrieve the group.", e);
		}
		LOGGER.info("Successfully retrieved the group.");

		// deserialize the voting client public keys
		final ElGamalMultiRecipientPublicKey electionPublicKey;
		final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey;
		try {
			electionPublicKey = objectMapper.reader()
					.withAttribute(GROUP, gqGroup)
					.readValue(electionEventContextEntity.getElectionPublicKey(), ElGamalMultiRecipientPublicKey.class);
			choiceReturnCodesEncryptionPublicKey = objectMapper.reader()
					.withAttribute(GROUP, gqGroup)
					.readValue(electionEventContextEntity.getChoiceReturnCodesEncryptionPublicKey(), ElGamalMultiRecipientPublicKey.class);
		} catch (final IOException e) {
			throw new UncheckedIOException(String.format("Failed to deserialize the voting client public keys. [electionEventId: %s]",
					electionEventContextEntity.getElectionEventEntity().getElectionEventId()), e);
		}

		LOGGER.info("Voting client public keys recovered. [electionEventId: {}]", electionEventId);
		return new VotingClientPublicKeys(gqGroup, electionPublicKey, choiceReturnCodesEncryptionPublicKey);
	}
}
