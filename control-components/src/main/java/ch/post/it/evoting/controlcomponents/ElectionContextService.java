/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.controlcomponents.tally.mixonline.BallotBoxService;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.domain.configuration.ControlComponentPublicKeys;
import ch.post.it.evoting.domain.configuration.ElectionEventContext;

@Service
public class ElectionContextService {

	private static final String GROUP = "group";

	private final ObjectMapper objectMapper;
	private final BallotBoxService ballotBoxService;
	private final ElectionEventService electionEventService;
	private final ElectionContextRepository electionContextRepository;

	public ElectionContextService(
			final ObjectMapper objectMapper,
			final BallotBoxService ballotBoxService,
			final ElectionEventService electionEventService,
			final ElectionContextRepository electionContextRepository) {
		this.objectMapper = objectMapper;
		this.ballotBoxService = ballotBoxService;
		this.electionEventService = electionEventService;
		this.electionContextRepository = electionContextRepository;
	}

	@Transactional
	public void save(final ElectionEventContext electionEventContext) {
		checkNotNull(electionEventContext);

		// Save election event context entity.
		byte[] serializedCombinedControlComponentPublicKeys;
		byte[] serializedElectoralBoardPublicKey;
		byte[] serializedElectionPublicKey;
		byte[] serializedChoiceReturnCodesPublicKey;
		try {
			serializedCombinedControlComponentPublicKeys = objectMapper.writeValueAsBytes(
					electionEventContext.getCombinedControlComponentPublicKeys());
			serializedElectoralBoardPublicKey = objectMapper.writeValueAsBytes(electionEventContext.getElectoralBoardPublicKey());
			serializedElectionPublicKey = objectMapper.writeValueAsBytes(electionEventContext.getElectionPublicKey());
			serializedChoiceReturnCodesPublicKey = objectMapper.writeValueAsBytes(electionEventContext.getChoiceReturnCodesEncryptionPublicKey());

		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException("Failed to serialize election event context.", e);
		}

		final ElectionEventEntity electionEventEntity = electionEventService.getElectionEventEntity(electionEventContext.getElectionEventId());

		final ElectionContextEntity electionContextEntity = new ElectionContextEntity.Builder()
				.setElectionEventEntity(electionEventEntity)
				.setCombinedControlComponentPublicKey(serializedCombinedControlComponentPublicKeys)
				.setElectoralBoardPublicKey(serializedElectoralBoardPublicKey)
				.setElectionPublicKey(serializedElectionPublicKey)
				.setChoiceReturnCodesEncryptionPublicKey(serializedChoiceReturnCodesPublicKey)
				.setStartTime(electionEventContext.getStartTime())
				.setFinishTime(electionEventContext.getFinishTime())
				.build();
		electionContextRepository.save(electionContextEntity);

		// Save ballot box entities.
		ballotBoxService.saveFromContexts(electionEventContext.getVerificationCardSetContexts());
	}

	@Transactional
	public ElGamalMultiRecipientPublicKey getElectionPublicKey(final String electionEventId) {
		validateUUID(electionEventId);

		final GqGroup encryptionGroup = electionEventService.getElectionEventEntity(electionEventId).getEncryptionGroup();
		final ElectionContextEntity electionContextEntity = getElectionContextEntity(electionEventId);
		final byte[] electionPublicKeyBytes = electionContextEntity.getElectionPublicKey();

		try {
			return objectMapper.reader()
					.withAttribute(GROUP, encryptionGroup)
					.readValue(electionPublicKeyBytes, ElGamalMultiRecipientPublicKey.class);
		} catch (final IOException e) {
			throw new UncheckedIOException(String.format("Failed to deserialize election public key. [electionEventId: %s]", electionEventId), e);
		}
	}

	@Transactional
	public GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> getCcmElectionPublicKeys(final String electionEventId) {
		validateUUID(electionEventId);

		final GqGroup encryptionGroup = electionEventService.getElectionEventEntity(electionEventId).getEncryptionGroup();
		final ElectionContextEntity electionContextEntity = getElectionContextEntity(electionEventId);
		final byte[] combinedControlComponentPublicKeys = electionContextEntity.getCombinedControlComponentPublicKeys();

		final List<ControlComponentPublicKeys> controlComponentPublicKeys;
		try {
			controlComponentPublicKeys = Arrays.asList(objectMapper.reader()
					.withAttribute(GROUP, encryptionGroup)
					.readValue(combinedControlComponentPublicKeys, ControlComponentPublicKeys[].class));
		} catch (final IOException e) {
			throw new UncheckedIOException(
					String.format("Failed to deserialize control components public keys. [electionEventId: %s]", electionEventId), e);
		}

		return controlComponentPublicKeys.stream()
				.map(ControlComponentPublicKeys::getCcmElectionPublicKey)
				.collect(GroupVector.toGroupVector());
	}

	@Transactional
	public ElGamalMultiRecipientPublicKey getElectoralBoardPublicKey(final String electionEventId) {
		validateUUID(electionEventId);

		final GqGroup encryptionGroup = electionEventService.getElectionEventEntity(electionEventId).getEncryptionGroup();
		final ElectionContextEntity electionContextEntity = getElectionContextEntity(electionEventId);
		final byte[] electoralBoardPublicKey = electionContextEntity.getElectoralBoardPublicKey();

		try {
			return objectMapper.reader()
					.withAttribute(GROUP, encryptionGroup)
					.readValue(electoralBoardPublicKey, ElGamalMultiRecipientPublicKey.class);
		} catch (IOException e) {
			throw new UncheckedIOException(String.format("Failed to deserialize electoral board public key. [electionEventId: %s]", electionEventId),
					e);
		}
	}

	@Transactional
	public ElGamalMultiRecipientPublicKey getChoiceReturnCodesEncryptionPublicKey(final String electionEventId) {
		validateUUID(electionEventId);

		final ElectionContextEntity electionContextEntity = getElectionContextEntity(electionEventId);
		final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey;
		try {
			choiceReturnCodesEncryptionPublicKey = objectMapper.reader()
					.withAttribute(GROUP, electionEventService.getEncryptionGroup(electionEventId))
					.readValue(electionContextEntity.getChoiceReturnCodesEncryptionPublicKey(), ElGamalMultiRecipientPublicKey.class);
		} catch (final IOException e) {
			throw new UncheckedIOException(
					String.format("Failed to deserialize choice return codes encryption public key. [electionEventId: %s]", electionEventId), e);
		}
		return choiceReturnCodesEncryptionPublicKey;
	}

	@Transactional
	public List<ControlComponentPublicKeys> getCombinedControlComponentPublicKeys(final String electionEventId) {
		validateUUID(electionEventId);

		final ElectionContextEntity electionContextEntity = getElectionContextEntity(electionEventId);
		final ControlComponentPublicKeys[] controlComponentsPublicKeys;
		try {
			controlComponentsPublicKeys = objectMapper
					.reader().withAttribute(GROUP, electionEventService.getEncryptionGroup(electionEventId))
					.readValue(electionContextEntity.getCombinedControlComponentPublicKeys(), ControlComponentPublicKeys[].class);
		} catch (final IOException e) {
			throw new UncheckedIOException(
					String.format("Failed to deserialize combined control component public keys. [electionEventId: %s]", electionEventId), e);
		}
		return Arrays.asList(controlComponentsPublicKeys);
	}

	@Transactional
	public ElectionContextEntity getElectionContextEntity(final String electionEventId) {
		validateUUID(electionEventId);

		final Optional<ElectionContextEntity> electionContextEntity = electionContextRepository.findByElectionEventId(electionEventId);

		return electionContextEntity.orElseThrow(
				() -> new IllegalStateException(String.format("Election context entity not found. [electionEventId: %s]", electionEventId)));
	}
}
