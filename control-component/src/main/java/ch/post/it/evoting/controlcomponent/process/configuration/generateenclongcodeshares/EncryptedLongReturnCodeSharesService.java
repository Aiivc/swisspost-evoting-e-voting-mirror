/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process.configuration.generateenclongcodeshares;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.controlcomponent.process.VerificationCardSetEntity;
import ch.post.it.evoting.controlcomponent.process.VerificationCardSetService;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.ControlComponentCodeShare;

import tools.jackson.databind.json.JsonMapper;

@Service
public class EncryptedLongReturnCodeSharesService {

	private final JsonMapper jsonMapper;
	private final VerificationCardSetService verificationCardSetService;
	private final EncryptedLongReturnCodeSharesRepository encryptedLongReturnCodeSharesRepository;

	public EncryptedLongReturnCodeSharesService(final JsonMapper jsonMapper,
			final VerificationCardSetService verificationCardSetService,
			final EncryptedLongReturnCodeSharesRepository encryptedLongReturnCodeSharesRepository) {
		this.jsonMapper = jsonMapper;
		this.verificationCardSetService = verificationCardSetService;
		this.encryptedLongReturnCodeSharesRepository = encryptedLongReturnCodeSharesRepository;
	}

	@Transactional // Required otherwise foreign entity is detached during the save operation.
	public void save(final int chunkId, final String verificationCardSetId,
			final ImmutableList<ControlComponentCodeShare> controlComponentCodeShares) {
		checkArgument(chunkId >= 0, "The chunkId must be positive.");
		validateUUID(verificationCardSetId);
		checkNotNull(controlComponentCodeShares);

		final VerificationCardSetEntity verificationCardSetEntity = verificationCardSetService.getVerificationCardSet(verificationCardSetId);

		final ImmutableByteArray serializedControlComponentCodeShares = new ImmutableByteArray(jsonMapper.writeValueAsBytes(controlComponentCodeShares));

		final EncryptedLongReturnCodeSharesEntity encryptedLongReturnCodeSharesEntity = new EncryptedLongReturnCodeSharesEntity(chunkId,
				verificationCardSetEntity, serializedControlComponentCodeShares);

		encryptedLongReturnCodeSharesRepository.save(encryptedLongReturnCodeSharesEntity);
	}

	@Transactional // Required due to the lazy loading of entities.
	public ImmutableList<ControlComponentCodeShare> getControlComponentCodeShares(final int chunkId, final String verificationCardSetId) {
		checkArgument(chunkId >= 0, "The chunkId must be positive.");
		validateUUID(verificationCardSetId);

		final VerificationCardSetEntity verificationCardSetEntity = verificationCardSetService.getVerificationCardSet(verificationCardSetId);
		final GqGroup encryptionGroup = verificationCardSetEntity.getElectionEventEntity().getEncryptionGroup();

		final EncryptedLongReturnCodeSharesEntityKey id = new EncryptedLongReturnCodeSharesEntityKey(chunkId, verificationCardSetId);
		final EncryptedLongReturnCodeSharesEntity encryptedLongReturnCodeSharesEntity = encryptedLongReturnCodeSharesRepository.findById(id)
				.orElseThrow(
						() -> new IllegalStateException(
								String.format("Encrypted long Return Code shares entity not found. [chunkId: %s, verificationCardSetId: %s]", chunkId,
										verificationCardSetId)));

		final ImmutableByteArray controlComponentCodeSharesBytes = encryptedLongReturnCodeSharesEntity.getControlComponentCodeShares();

		return ImmutableList.of(jsonMapper.readerForArrayOf(ControlComponentCodeShare.class)
					.withAttribute("group", encryptionGroup)
					.readValue(controlComponentCodeSharesBytes.elements()));
	}
}
