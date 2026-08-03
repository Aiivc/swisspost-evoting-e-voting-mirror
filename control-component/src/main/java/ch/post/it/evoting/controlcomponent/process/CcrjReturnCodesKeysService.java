/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.controlcomponent.protocol.configuration.setupvoting.GenKeysCCROutput;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;

import tools.jackson.databind.json.JsonMapper;

@Service
public class CcrjReturnCodesKeysService {

	private static final String GROUP = "group";

	private final JsonMapper jsonMapper;
	private final ElectionEventService electionEventService;
	private final CcrjReturnCodesKeysRepository ccrjReturnCodesKeysRepository;

	public CcrjReturnCodesKeysService(
			final JsonMapper jsonMapper,
			final ElectionEventService electionEventService,
			final CcrjReturnCodesKeysRepository ccrjReturnCodesKeysRepository) {
		this.jsonMapper = jsonMapper;
		this.electionEventService = electionEventService;
		this.ccrjReturnCodesKeysRepository = ccrjReturnCodesKeysRepository;
	}

	@Transactional // Required otherwise foreign entity is detached during the save operation.
	public CcrjReturnCodesKeysEntity save(final String electionEventId, final GenKeysCCROutput genKeysCCROutput) {
		validateUUID(electionEventId);
		checkNotNull(genKeysCCROutput);

		final ElGamalMultiRecipientKeyPair ccrjChoiceReturnCodesEncryptionKeyPair = genKeysCCROutput.ccrjChoiceReturnCodesEncryptionKeyPair();
		final ZqElement ccrjReturnCodesGenerationSecretKey = genKeysCCROutput.ccrjReturnCodesGenerationSecretKey();
		final GroupVector<SchnorrProof, ZqGroup> ccrjSchnorrProofs = genKeysCCROutput.ccrjSchnorrProofs();

		final ImmutableByteArray ccrjChoiceReturnCodesEncryptionKeyPairBytes = new ImmutableByteArray(
				jsonMapper.writeValueAsBytes(ccrjChoiceReturnCodesEncryptionKeyPair));
		final ImmutableByteArray ccrjReturnCodesGenerationSecretKeyBytes = new ImmutableByteArray(
				jsonMapper.writeValueAsBytes(ccrjReturnCodesGenerationSecretKey));
		final ImmutableByteArray ccrjSchnorrProofsBytes = new ImmutableByteArray(jsonMapper.writeValueAsBytes(ccrjSchnorrProofs));

		final ElectionEventEntity electionEventEntity = electionEventService.getElectionEventEntity(electionEventId);
		final CcrjReturnCodesKeysEntity entityToSave = new CcrjReturnCodesKeysEntity(electionEventEntity, ccrjChoiceReturnCodesEncryptionKeyPairBytes,
				ccrjReturnCodesGenerationSecretKeyBytes, ccrjSchnorrProofsBytes);

		return ccrjReturnCodesKeysRepository.save(entityToSave);
	}

	@Cacheable("ccrjChoiceReturnCodesEncryptionKeyPair")
	public ElGamalMultiRecipientKeyPair getCcrjChoiceReturnCodesEncryptionKeyPair(final String electionEventId) {
		validateUUID(electionEventId);

		final CcrjReturnCodesKeysEntity ccrjReturnCodesKeysEntity = getCcrjReturnCodesKeysEntity(electionEventId);

		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);

		return jsonMapper.readerFor(ElGamalMultiRecipientKeyPair.class)
				.withAttribute(GROUP, encryptionGroup)
				.readValue(ccrjReturnCodesKeysEntity.getCcrjChoiceReturnCodesEncryptionKeyPair().elements());
	}

	@Cacheable("ccrjReturnCodesGenerationSecretKey")
	public ZqElement getCcrjReturnCodesGenerationSecretKey(final String electionEventId) {
		validateUUID(electionEventId);

		final CcrjReturnCodesKeysEntity ccrjReturnCodesKeysEntity = getCcrjReturnCodesKeysEntity(electionEventId);

		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);

		return jsonMapper.readerFor(ZqElement.class)
				.withAttribute(GROUP, encryptionGroup)
				.readValue(ccrjReturnCodesKeysEntity.getCcrjReturnCodesGenerationSecretKey().elements());
	}

	public GroupVector<SchnorrProof, ZqGroup> getCcrjSchnorrProofs(final String electionEventId) {
		validateUUID(electionEventId);

		final CcrjReturnCodesKeysEntity ccrjReturnCodesKeysEntity = getCcrjReturnCodesKeysEntity(electionEventId);

		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);

		return GroupVector.from(
				ImmutableList.of(
						jsonMapper.readerForArrayOf(SchnorrProof.class)
								.withAttribute(GROUP, encryptionGroup)
								.readValue(ccrjReturnCodesKeysEntity.getCcrjSchnorrProofs().elements())
				)
		);
	}

	private CcrjReturnCodesKeysEntity getCcrjReturnCodesKeysEntity(final String electionEventId) {
		validateUUID(electionEventId);
		return ccrjReturnCodesKeysRepository.findById(electionEventId)
				.orElseThrow(() -> new IllegalStateException(
						String.format("The ccrj Return Codes keys are missing. [electionEventId: %s]", electionEventId)));
	}

}
