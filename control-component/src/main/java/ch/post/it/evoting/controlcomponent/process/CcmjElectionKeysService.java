/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.controlcomponent.protocol.configuration.setuptally.SetupTallyCCMOutput;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;

import tools.jackson.databind.json.JsonMapper;

@Service
public class CcmjElectionKeysService {

	private final JsonMapper jsonMapper;
	private final ElectionEventService electionEventService;
	private final CcmjElectionKeysRepository ccmjElectionKeysRepository;

	public CcmjElectionKeysService(
			final JsonMapper jsonMapper,
			final ElectionEventService electionEventService,
			final CcmjElectionKeysRepository ccmjElectionKeysRepository) {
		this.jsonMapper = jsonMapper;
		this.electionEventService = electionEventService;
		this.ccmjElectionKeysRepository = ccmjElectionKeysRepository;
	}

	@Transactional // Required otherwise foreign entity is detached during the save operation.
	public CcmjElectionKeysEntity save(final String electionEventId, final SetupTallyCCMOutput setupTallyCCMOutput) {
		validateUUID(electionEventId);
		checkNotNull(setupTallyCCMOutput);

		final ImmutableByteArray ccmjElectionKeyPairBytes = new ImmutableByteArray(
				jsonMapper.writeValueAsBytes(setupTallyCCMOutput.getCcmjElectionKeyPair()));
		final ImmutableByteArray ccmjSchnorrProofsBytes = new ImmutableByteArray(
				jsonMapper.writeValueAsBytes(setupTallyCCMOutput.getSchnorrProofs()));

		final ElectionEventEntity electionEventEntity = electionEventService.getElectionEventEntity(electionEventId);
		final CcmjElectionKeysEntity entityToSave = new CcmjElectionKeysEntity(electionEventEntity, ccmjElectionKeyPairBytes, ccmjSchnorrProofsBytes);

		return ccmjElectionKeysRepository.save(entityToSave);
	}

	public ElGamalMultiRecipientKeyPair getCcmjElectionKeyPair(final String electionEventId) {
		validateUUID(electionEventId);

		final CcmjElectionKeysEntity ccmjElectionKeysEntity = getCcmjElectionKeysEntity(electionEventId);

		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);

		return jsonMapper.readerFor(ElGamalMultiRecipientKeyPair.class)
				.withAttribute("group", encryptionGroup)
				.readValue(ccmjElectionKeysEntity.getCcmjElectionKeyPair().elements());
	}

	public GroupVector<SchnorrProof, ZqGroup> getCcmjSchnorrProofs(final String electionEventId) {
		validateUUID(electionEventId);

		final CcmjElectionKeysEntity ccmjElectionKeysEntity = getCcmjElectionKeysEntity(electionEventId);

		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);

		return GroupVector.from(
				ImmutableList.of(
						jsonMapper.readerForArrayOf(SchnorrProof.class)
								.withAttribute("group", encryptionGroup)
								.readValue(ccmjElectionKeysEntity.getCcmjSchnorrProofs().elements())
				)
		);
	}

	private CcmjElectionKeysEntity getCcmjElectionKeysEntity(final String electionEventId) {
		validateUUID(electionEventId);
		return ccmjElectionKeysRepository.findById(electionEventId)
				.orElseThrow(() -> new IllegalStateException(
						String.format("The ccmj election keys are missing. [electionEventId: %s]", electionEventId)));
	}

}
