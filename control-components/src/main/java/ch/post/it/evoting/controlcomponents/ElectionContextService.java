/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;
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
import ch.post.it.evoting.cryptoprimitives.domain.election.ControlComponentPublicKeys;
import ch.post.it.evoting.cryptoprimitives.domain.election.ElectionEventContext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;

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
		final byte[] serializedCombinedControlComponentPublicKeys;
		final byte[] serializedElectoralBoardPublicKey;
		final byte[] serializedElectoralBoardSchnorrProofs;
		final byte[] serializedElectionPublicKey;
		final byte[] serializedChoiceReturnCodesPublicKey;
		try {
			serializedCombinedControlComponentPublicKeys = objectMapper.writeValueAsBytes(
					electionEventContext.combinedControlComponentPublicKeys());
			serializedElectoralBoardPublicKey = objectMapper.writeValueAsBytes(electionEventContext.electoralBoardPublicKey());
			serializedElectoralBoardSchnorrProofs = objectMapper.writeValueAsBytes(electionEventContext.electoralBoardSchnorrProofs());
			serializedElectionPublicKey = objectMapper.writeValueAsBytes(electionEventContext.electionPublicKey());
			serializedChoiceReturnCodesPublicKey = objectMapper.writeValueAsBytes(electionEventContext.choiceReturnCodesEncryptionPublicKey());

		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException("Failed to serialize election event context.", e);
		}

		final ElectionEventEntity electionEventEntity = electionEventService.getElectionEventEntity(electionEventContext.electionEventId());

		final ElectionContextEntity electionContextEntity = new ElectionContextEntity.Builder()
				.setElectionEventEntity(electionEventEntity)
				.setCombinedControlComponentPublicKey(serializedCombinedControlComponentPublicKeys)
				.setElectoralBoardPublicKey(serializedElectoralBoardPublicKey)
				.setElectoralBoardSchnorrProofs(serializedElectoralBoardSchnorrProofs)
				.setElectionPublicKey(serializedElectionPublicKey)
				.setChoiceReturnCodesEncryptionPublicKey(serializedChoiceReturnCodesPublicKey)
				.setStartTime(electionEventContext.startTime())
				.setFinishTime(electionEventContext.finishTime())
				.build();
		electionContextRepository.save(electionContextEntity);

		// Save ballot box entities.
		ballotBoxService.saveFromContexts(electionEventContext.verificationCardSetContexts());
	}

	@Transactional
	public GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> getCcmElectionPublicKeys(final String electionEventId) {
		validateUUID(electionEventId);

		final List<ControlComponentPublicKeys> controlComponentPublicKeys = getCombinedControlComponentPublicKeys(electionEventId);
		return controlComponentPublicKeys.stream()
				.map(ControlComponentPublicKeys::ccmjElectionPublicKey)
				.collect(GroupVector.toGroupVector());
	}

	@Transactional
	public List<ControlComponentPublicKeys> getCombinedControlComponentPublicKeys(final String electionEventId) {
		validateUUID(electionEventId);

		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);
		final ElectionContextEntity electionContextEntity = getElectionContextEntity(electionEventId);
		final byte[] controlComponentsPublicKeysBytes = electionContextEntity.getCombinedControlComponentPublicKeys();
		final ControlComponentPublicKeys[] controlComponentsPublicKeys;
		try {
			controlComponentsPublicKeys = objectMapper
					.reader().withAttribute(GROUP, encryptionGroup)
					.readValue(controlComponentsPublicKeysBytes, ControlComponentPublicKeys[].class);
		} catch (final IOException e) {
			throw new UncheckedIOException(
					String.format("Failed to deserialize combined control component public keys. [electionEventId: %s]", electionEventId), e);
		}
		return Arrays.asList(controlComponentsPublicKeys);
	}

	@Transactional
	public ElGamalMultiRecipientPublicKey getElectoralBoardPublicKey(final String electionEventId) {
		validateUUID(electionEventId);

		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);
		final ElectionContextEntity electionContextEntity = getElectionContextEntity(electionEventId);
		final byte[] electoralBoardPublicKeyBytes = electionContextEntity.getElectoralBoardPublicKey();
		final ElGamalMultiRecipientPublicKey electoralBoardPublicKey;
		try {
			electoralBoardPublicKey = objectMapper.reader()
					.withAttribute(GROUP, encryptionGroup)
					.readValue(electoralBoardPublicKeyBytes, ElGamalMultiRecipientPublicKey.class);
		} catch (final IOException e) {
			throw new UncheckedIOException(String.format("Failed to deserialize electoral board public key. [electionEventId: %s]", electionEventId),
					e);
		}
		return electoralBoardPublicKey;
	}

	@Transactional
	public ElGamalMultiRecipientPublicKey getElectionPublicKey(final String electionEventId) {
		validateUUID(electionEventId);

		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);
		final ElectionContextEntity electionContextEntity = getElectionContextEntity(electionEventId);
		final byte[] electionPublicKeyBytes = electionContextEntity.getElectionPublicKey();
		final ElGamalMultiRecipientPublicKey electionPublicKey;
		try {
			electionPublicKey = objectMapper.reader()
					.withAttribute(GROUP, encryptionGroup)
					.readValue(electionPublicKeyBytes, ElGamalMultiRecipientPublicKey.class);
		} catch (final IOException e) {
			throw new UncheckedIOException(String.format("Failed to deserialize election public key. [electionEventId: %s]", electionEventId), e);
		}
		return electionPublicKey;
	}

	@Transactional
	public ElGamalMultiRecipientPublicKey getChoiceReturnCodesEncryptionPublicKey(final String electionEventId) {
		validateUUID(electionEventId);

		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);
		final ElectionContextEntity electionContextEntity = getElectionContextEntity(electionEventId);
		final byte[] choiceReturnCodesEncryptionPublicKeyBytes = electionContextEntity.getChoiceReturnCodesEncryptionPublicKey();
		final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey;
		try {
			choiceReturnCodesEncryptionPublicKey = objectMapper.reader()
					.withAttribute(GROUP, encryptionGroup)
					.readValue(choiceReturnCodesEncryptionPublicKeyBytes, ElGamalMultiRecipientPublicKey.class);
		} catch (final IOException e) {
			throw new UncheckedIOException(
					String.format("Failed to deserialize choice return codes encryption public key. [electionEventId: %s]", electionEventId), e);
		}
		return choiceReturnCodesEncryptionPublicKey;
	}

	@Transactional
	public ElectionContextEntity getElectionContextEntity(final String electionEventId) {
		validateUUID(electionEventId);

		final Optional<ElectionContextEntity> electionContextEntity = electionContextRepository.findByElectionEventId(electionEventId);

		return electionContextEntity.orElseThrow(
				() -> new IllegalStateException(String.format("Election context entity not found. [electionEventId: %s]", electionEventId)));
	}
}
