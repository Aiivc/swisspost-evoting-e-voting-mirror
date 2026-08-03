/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process.voting.sendvote;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.controlcomponent.process.VerificationCardEntity;
import ch.post.it.evoting.controlcomponent.process.VerificationCardService;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.domain.voting.sendvote.PartiallyDecryptedEncryptedPCC;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;

import tools.jackson.databind.json.JsonMapper;

@Service
public class PartiallyDecryptedPCCService {

	private static final Logger LOGGER = LoggerFactory.getLogger(PartiallyDecryptedPCCService.class);

	private final JsonMapper jsonMapper;
	private final VerificationCardService verificationCardService;
	private final PartiallyDecryptedPCCRepository partiallyDecryptedPCCRepository;

	public PartiallyDecryptedPCCService(
			final JsonMapper jsonMapper,
			final VerificationCardService verificationCardService,
			final PartiallyDecryptedPCCRepository partiallyDecryptedPCCRepository) {
		this.jsonMapper = jsonMapper;
		this.verificationCardService = verificationCardService;
		this.partiallyDecryptedPCCRepository = partiallyDecryptedPCCRepository;
	}

	@Transactional // Required otherwise foreign entity is detached during the save operation.
	public void save(final PartiallyDecryptedEncryptedPCC partiallyDecryptedEncryptedPCC) {
		checkNotNull(partiallyDecryptedEncryptedPCC);

		final ContextIds contextIds = partiallyDecryptedEncryptedPCC.contextIds();

		final VerificationCardEntity verificationCardEntity = verificationCardService.getVerificationCardEntity(contextIds.verificationCardId());

		final ImmutableByteArray partiallyDecryptedEncryptedPCCBytes = new ImmutableByteArray(
				jsonMapper.writeValueAsBytes(partiallyDecryptedEncryptedPCC));

		final PartiallyDecryptedPCCEntity partiallyDecryptedPCCEntity = new PartiallyDecryptedPCCEntity(verificationCardEntity,
				partiallyDecryptedEncryptedPCCBytes);
		partiallyDecryptedPCCRepository.save(partiallyDecryptedPCCEntity);

		LOGGER.debug("Partially decrypted encrypted PCC saved. [contextIds: {}]", contextIds);
	}

	@Transactional // Required due to the lazy loading of entities.
	public PartiallyDecryptedEncryptedPCC get(final String verificationCardId) {
		validateUUID(verificationCardId);

		final PartiallyDecryptedPCCEntity partiallyDecryptedPCCEntity = partiallyDecryptedPCCRepository.findById(verificationCardId)
				.orElseThrow(() -> new IllegalStateException(
						String.format("Partially decrypted encrypted pcc not found. [verificationCardId: %s]", verificationCardId)));
		final GqGroup encryptionGroup = partiallyDecryptedPCCEntity.getVerificationCardEntity().getVerificationCardSetEntity()
				.getElectionEventEntity().getEncryptionGroup();

		LOGGER.debug("Partially decrypted encrypted PCC retrieved. [contextIds: {}]", verificationCardId);

		return jsonMapper.readerFor(PartiallyDecryptedEncryptedPCC.class)
				.withAttribute("group", encryptionGroup)
				.readValue(partiallyDecryptedPCCEntity.getPartiallyDecryptedEncryptedPCC().elements());
	}

}
