/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.PlaintextEqualityProof;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.common.EncryptedVerifiableVote;

import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.ObjectReader;

@Service
public class EncryptedVerifiableVoteService {

	private static final String GROUP = "group";

	private final JsonMapper jsonMapper;
	private final ElectionEventService electionEventService;
	private final VerificationCardService verificationCardService;
	private final EncryptedVerifiableVoteRepository encryptedVerifiableVoteRepository;

	public EncryptedVerifiableVoteService(
			final JsonMapper jsonMapper,
			final ElectionEventService electionEventService,
			final VerificationCardService verificationCardService,
			final EncryptedVerifiableVoteRepository encryptedVerifiableVoteRepository) {
		this.jsonMapper = jsonMapper;
		this.electionEventService = electionEventService;
		this.verificationCardService = verificationCardService;
		this.encryptedVerifiableVoteRepository = encryptedVerifiableVoteRepository;
	}

	@Transactional // Required otherwise foreign entity is detached during the save operation.
	public void save(final EncryptedVerifiableVote encryptedVerifiableVote) {
		checkNotNull(encryptedVerifiableVote);

		final ContextIds contextIds = encryptedVerifiableVote.contextIds();

		final ImmutableByteArray serializedEncodeEncryptedVote = new ImmutableByteArray(
				jsonMapper.writeValueAsBytes(encryptedVerifiableVote.encryptedVote()));
		final ImmutableByteArray serializedExponentiatedEncryptedVote = new ImmutableByteArray(
				jsonMapper.writeValueAsBytes(encryptedVerifiableVote.exponentiatedEncryptedVote()));
		final ImmutableByteArray serializedEncryptedPartialChoiceReturnCodes = new ImmutableByteArray(jsonMapper.writeValueAsBytes(
				encryptedVerifiableVote.encryptedPartialChoiceReturnCodes()));
		final ImmutableByteArray serializedExponentiationProof = new ImmutableByteArray(
				jsonMapper.writeValueAsBytes(encryptedVerifiableVote.exponentiationProof()));
		final ImmutableByteArray serializedPlaintextEqualityProof = new ImmutableByteArray(
				jsonMapper.writeValueAsBytes(encryptedVerifiableVote.plaintextEqualityProof()));
		final ImmutableByteArray serializedContextIds = new ImmutableByteArray(jsonMapper.writeValueAsBytes(contextIds));

		final VerificationCardEntity verificationCardEntity = verificationCardService.getVerificationCardEntity(contextIds.verificationCardId());

		final EncryptedVerifiableVoteEntity encryptedVerifiableVoteEntity = new EncryptedVerifiableVoteEntity.Builder()
				.setContextIds(serializedContextIds)
				.setEncryptedVote(serializedEncodeEncryptedVote)
				.setExponentiatedEncryptedVote(serializedExponentiatedEncryptedVote)
				.setEncryptedPartialChoiceReturnCodes(serializedEncryptedPartialChoiceReturnCodes)
				.setExponentiationProof(serializedExponentiationProof)
				.setPlaintextEqualityProof(serializedPlaintextEqualityProof)
				.setVerificationCardEntity(verificationCardEntity)
				.build();
		encryptedVerifiableVoteRepository.save(encryptedVerifiableVoteEntity);
	}

	@Transactional // Required due to the lazy loading of entities.
	public EncryptedVerifiableVote getEncryptedVerifiableVote(final String verificationCardId) {
		validateUUID(verificationCardId);

		final EncryptedVerifiableVoteEntity encryptedVerifiableVoteEntity = encryptedVerifiableVoteRepository.findById(verificationCardId)
				.orElseThrow(() -> new IllegalStateException(
						String.format("Encrypted verifiable vote not found. [verificationCardId: %s]", verificationCardId)));

		final VerificationCardSetEntity verificationCardSetEntity = encryptedVerifiableVoteEntity.getVerificationCardEntity()
				.getVerificationCardSetEntity();
		final String electionEventId = verificationCardSetEntity.getElectionEventEntity().getElectionEventId();

		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);

		return deserializeEncryptedVerifiableVote(encryptedVerifiableVoteEntity, encryptionGroup);
	}

	@Transactional // Required due to the lazy loading of entities.
	public ImmutableList<EncryptedVerifiableVote> getConfirmedVotes(final String verificationCardSetId) {
		validateUUID(verificationCardSetId);

		final ImmutableList<EncryptedVerifiableVoteEntity> confirmedVoteEntities = ImmutableList.from(
				encryptedVerifiableVoteRepository.findAllConfirmedByVerificationCardSetId(verificationCardSetId));

		if (confirmedVoteEntities.isEmpty()) {
			return ImmutableList.emptyList();
		}

		final VerificationCardSetEntity verificationCardSetEntity = confirmedVoteEntities.get(0).getVerificationCardEntity()
				.getVerificationCardSetEntity();
		final String electionEventId = verificationCardSetEntity.getElectionEventEntity().getElectionEventId();

		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);

		return confirmedVoteEntities.stream()
				.map(encryptedVerifiableVoteEntity -> deserializeEncryptedVerifiableVote(encryptedVerifiableVoteEntity, encryptionGroup))
				.collect(toImmutableList());
	}

	public ImmutableList<EncryptedVerifiableVote> getSentVotes(final String electionEventId) {
		validateUUID(electionEventId);

		final GqGroup encryptionGroup = electionEventService.getEncryptionGroup(electionEventId);

		return encryptedVerifiableVoteRepository.findAllSentByElectionEventId(electionEventId).stream()
				.map(encryptedVerifiableVoteEntity -> deserializeEncryptedVerifiableVote(encryptedVerifiableVoteEntity, encryptionGroup))
				.collect(toImmutableList());
	}

	private EncryptedVerifiableVote deserializeEncryptedVerifiableVote(final EncryptedVerifiableVoteEntity encryptedVerifiableVoteEntity,
			final GqGroup encryptionGroup) {
		final ObjectReader reader = jsonMapper.reader().withAttribute(GROUP, encryptionGroup);

		final ContextIds contextIds = reader.forType(ContextIds.class).readValue(encryptedVerifiableVoteEntity.getContextIds().elements());

		final ObjectReader ciphertextReader = reader.forType(ElGamalMultiRecipientCiphertext.class);
		final ElGamalMultiRecipientCiphertext encryptedVote = ciphertextReader.readValue(encryptedVerifiableVoteEntity.getEncryptedVote().elements());
		final ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote = ciphertextReader.readValue(
				encryptedVerifiableVoteEntity.getExponentiatedEncryptedVote().elements());
		final ElGamalMultiRecipientCiphertext encryptedPartialChoiceReturnCodes = ciphertextReader.readValue(
				encryptedVerifiableVoteEntity.getEncryptedPartialChoiceReturnCodes().elements());
		final ExponentiationProof exponentiationProof = reader.forType(ExponentiationProof.class)
				.readValue(encryptedVerifiableVoteEntity.getExponentiationProof().elements());
		final PlaintextEqualityProof plaintextEqualityProof = reader.forType(PlaintextEqualityProof.class)
				.readValue(encryptedVerifiableVoteEntity.getPlaintextEqualityProof().elements());

		return new EncryptedVerifiableVote(contextIds, encryptedVote, exponentiatedEncryptedVote, encryptedPartialChoiceReturnCodes,
				exponentiationProof, plaintextEqualityProof);
	}

}
