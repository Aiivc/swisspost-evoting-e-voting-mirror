/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.evotinglibraries.domain.election.ControlComponentPublicKeys;
import ch.post.it.evoting.evotinglibraries.domain.election.SetupComponentPublicKeys;

import tools.jackson.databind.json.JsonMapper;

@Service
public class SetupComponentPublicKeysService {

	private static final String GROUP = "group";

	private final JsonMapper jsonMapper;
	private final ElectionEventService electionEventService;
	private final SetupComponentPublicKeysRepository setupComponentPublicKeysRepository;

	public SetupComponentPublicKeysService(
			final JsonMapper jsonMapper,
			final ElectionEventService electionEventService,
			final SetupComponentPublicKeysRepository setupComponentPublicKeysRepository) {
		this.jsonMapper = jsonMapper;
		this.electionEventService = electionEventService;
		this.setupComponentPublicKeysRepository = setupComponentPublicKeysRepository;
	}

	@Transactional // Required otherwise foreign entity is detached during the save operation.
	public void save(final String electionEventId, final SetupComponentPublicKeys setupComponentPublicKeys) {
		validateUUID(electionEventId);
		checkNotNull(setupComponentPublicKeys);

		// Save setup component public keys entity.
		final ElectionEventEntity electionEventEntity = electionEventService.getElectionEventEntity(electionEventId);

		final ImmutableByteArray serializedCombinedControlComponentPublicKeys = new ImmutableByteArray(jsonMapper.writeValueAsBytes(
				setupComponentPublicKeys.combinedControlComponentPublicKeys()));
		final ImmutableByteArray serializedElectoralBoardPublicKey = new ImmutableByteArray(
				jsonMapper.writeValueAsBytes(setupComponentPublicKeys.electoralBoardPublicKey()));
		final ImmutableByteArray serializedElectoralBoardSchnorrProofs = new ImmutableByteArray(
				jsonMapper.writeValueAsBytes(setupComponentPublicKeys.electoralBoardSchnorrProofs()));
		final ImmutableByteArray serializedElectionPublicKey = new ImmutableByteArray(
				jsonMapper.writeValueAsBytes(setupComponentPublicKeys.electionPublicKey()));
		final ImmutableByteArray serializedChoiceReturnCodesPublicKey = new ImmutableByteArray(
				jsonMapper.writeValueAsBytes(setupComponentPublicKeys.choiceReturnCodesEncryptionPublicKey()));

		final SetupComponentPublicKeysEntity setupComponentPublicKeysEntity = new SetupComponentPublicKeysEntity.Builder()
				.setElectionEventEntity(electionEventEntity)
				.setCombinedControlComponentPublicKey(serializedCombinedControlComponentPublicKeys)
				.setElectoralBoardPublicKey(serializedElectoralBoardPublicKey)
				.setElectoralBoardSchnorrProofs(serializedElectoralBoardSchnorrProofs)
				.setElectionPublicKey(serializedElectionPublicKey)
				.setChoiceReturnCodesEncryptionPublicKey(serializedChoiceReturnCodesPublicKey)
				.build();
		setupComponentPublicKeysRepository.save(setupComponentPublicKeysEntity);
	}

	public GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> getCcmElectionPublicKeys(final String electionEventId) {
		validateUUID(electionEventId);

		final ImmutableList<ControlComponentPublicKeys> controlComponentPublicKeys = getCombinedControlComponentPublicKeys(electionEventId);
		return controlComponentPublicKeys.stream()
				.map(ControlComponentPublicKeys::ccmjElectionPublicKey)
				.collect(GroupVector.toGroupVector());
	}

	public ImmutableList<ControlComponentPublicKeys> getCombinedControlComponentPublicKeys(final String electionEventId) {
		validateUUID(electionEventId);

		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);
		final SetupComponentPublicKeysEntity setupComponentPublicKeysEntity = getSetupComponentPublicKeysEntity(electionEventId);
		final ImmutableByteArray controlComponentsPublicKeysBytes = setupComponentPublicKeysEntity.getCombinedControlComponentPublicKeys();
		final ControlComponentPublicKeys[] controlComponentsPublicKeys = jsonMapper
				.readerForArrayOf(ControlComponentPublicKeys.class).withAttribute(GROUP, encryptionGroup)
				.readValue(controlComponentsPublicKeysBytes.elements());

		return ImmutableList.of(controlComponentsPublicKeys);
	}

	public ElGamalMultiRecipientPublicKey getElectoralBoardPublicKey(final String electionEventId) {
		validateUUID(electionEventId);

		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);
		final SetupComponentPublicKeysEntity setupComponentPublicKeysEntity = getSetupComponentPublicKeysEntity(electionEventId);
		final ImmutableByteArray electoralBoardPublicKeyBytes = setupComponentPublicKeysEntity.getElectoralBoardPublicKey();

		return jsonMapper.readerFor(ElGamalMultiRecipientPublicKey.class)
				.withAttribute(GROUP, encryptionGroup)
				.readValue(electoralBoardPublicKeyBytes.elements());
	}

	public ElGamalMultiRecipientPublicKey getElectionPublicKey(final String electionEventId) {
		validateUUID(electionEventId);

		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);
		final SetupComponentPublicKeysEntity setupComponentPublicKeysEntity = getSetupComponentPublicKeysEntity(electionEventId);
		final ImmutableByteArray electionPublicKeyBytes = setupComponentPublicKeysEntity.getElectionPublicKey();

		return jsonMapper.readerFor(ElGamalMultiRecipientPublicKey.class)
				.withAttribute(GROUP, encryptionGroup)
				.readValue(electionPublicKeyBytes.elements());
	}

	public ElGamalMultiRecipientPublicKey getChoiceReturnCodesEncryptionPublicKey(final String electionEventId) {
		validateUUID(electionEventId);

		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);
		final SetupComponentPublicKeysEntity setupComponentPublicKeysEntity = getSetupComponentPublicKeysEntity(electionEventId);
		final ImmutableByteArray choiceReturnCodesEncryptionPublicKeyBytes = setupComponentPublicKeysEntity.getChoiceReturnCodesEncryptionPublicKey();

		return jsonMapper.readerFor(ElGamalMultiRecipientPublicKey.class)
				.withAttribute(GROUP, encryptionGroup)
				.readValue(choiceReturnCodesEncryptionPublicKeyBytes.elements());
	}

	SetupComponentPublicKeysEntity getSetupComponentPublicKeysEntity(final String electionEventId) {
		validateUUID(electionEventId);

		final Optional<SetupComponentPublicKeysEntity> setupComponentPublicKeysEntity = setupComponentPublicKeysRepository.findById(electionEventId);

		return setupComponentPublicKeysEntity.orElseThrow(
				() -> new IllegalStateException(
						String.format("Setup component public keys entity not found. [electionEventId: %s]", electionEventId)));
	}
}
