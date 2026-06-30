/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Arrays;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponenthlVCCSharePayload;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;

import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.ObjectReader;

@Service
public class HashedLVCCSharesService {

	private final JsonMapper jsonMapper;
	private final ElectionEventService electionEventService;
	private final VerificationCardService verificationCardService;
	private final HashedLVCCSharesRepository hashedLVCCSharesRepository;

	public HashedLVCCSharesService(
			final JsonMapper jsonMapper,
			final ElectionEventService electionEventService,
			final VerificationCardService verificationCardService,
			final HashedLVCCSharesRepository hashedLVCCSharesRepository) {
		this.jsonMapper = jsonMapper;
		this.electionEventService = electionEventService;
		this.verificationCardService = verificationCardService;
		this.hashedLVCCSharesRepository = hashedLVCCSharesRepository;
	}

	@Transactional // Required otherwise foreign entity is detached during the save operation.
	public void save(final String verificationCardId, final ImmutableList<ControlComponenthlVCCSharePayload> controlComponenthlVCCPayloads,
			final boolean isVerified) {
		validateUUID(verificationCardId);
		checkNotNull(controlComponenthlVCCPayloads);
		checkArgument(controlComponenthlVCCPayloads.size() == ControlComponentNode.numberOfIds(),
				"There must be %s hashed Long Vote Cast Return Code shares.", ControlComponentNode.numberOfIds());

		final ImmutableList<String> hashedLVCCShares = controlComponenthlVCCPayloads.stream()
				.map(ControlComponenthlVCCSharePayload::getHashLongVoteCastReturnCodeShare)
				.collect(toImmutableList());

		final ImmutableByteArray serializedHashedLVCCShares = new ImmutableByteArray(jsonMapper.writeValueAsBytes(hashedLVCCShares));

		final VerificationCardEntity verificationCardEntity = verificationCardService.getVerificationCardEntity(verificationCardId);
		final HashedLVCCSharesEntity hashedLVCCSharesEntity = hashedLVCCSharesRepository.findById(verificationCardId)
				.orElseGet(() -> {
					final HashedLVCCSharesEntity result = new HashedLVCCSharesEntity();
					result.setVerificationCardEntity(verificationCardEntity);
					return result;
				});
		hashedLVCCSharesEntity.setHashedLongVoteCastReturnCodeShares(serializedHashedLVCCShares);
		hashedLVCCSharesEntity.setIsVerified(isVerified);

		hashedLVCCSharesRepository.save(hashedLVCCSharesEntity);
	}

	@Transactional // Required due to the lazy loading of entities.
	public ImmutableList<String> getHashedLVCCShares(final String verificationCardId) {
		validateUUID(verificationCardId);

		final HashedLVCCSharesEntity hashedLVCCSharesEntity = load(verificationCardId);

		final VerificationCardSetEntity verificationCardSetEntity = hashedLVCCSharesEntity.getVerificationCardEntity()
				.getVerificationCardSetEntity();
		final String electionEventId = verificationCardSetEntity.getElectionEventEntity().getElectionEventId();

		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);

		return deserializeHashedLVCCShares(encryptionGroup, hashedLVCCSharesEntity.getHashedLongVoteCastReturnCodeShares());
	}

	@Transactional // Required due to the lazy loading of entities.
	public boolean isLVCCHashVerified(final String verificationCardId) {
		validateUUID(verificationCardId);

		final HashedLVCCSharesEntity hashedLVCCSharesEntity = load(verificationCardId);

		return hashedLVCCSharesEntity.isVerified();
	}

	private HashedLVCCSharesEntity load(final String verificationCardId) {
		return hashedLVCCSharesRepository.findById(verificationCardId)
				.orElseThrow(() -> new IllegalStateException(
						String.format("Hashed Long Vote Cast Return Code shares not found. [verificationCardId: %s]", verificationCardId)));
	}

	private ImmutableList<String> deserializeHashedLVCCShares(final GqGroup encryptionGroup, final ImmutableByteArray serializedHashedLVCCShares) {
		final ObjectReader reader = jsonMapper.readerForArrayOf(String.class).withAttribute("group", encryptionGroup);

		return Arrays.stream((String[]) reader.readValue(serializedHashedLVCCShares.elements())).collect(toImmutableList());
	}

}
