/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.voting;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.PlaintextEqualityProof;
import ch.post.it.evoting.domain.ContextIds;
import ch.post.it.evoting.domain.voting.sendvote.EncryptedVerifiableVote;

@Service
public class EncryptedVerifiableVoteService {

	private final ObjectMapper objectMapper;
	private final EncryptedVerifiableVoteEntityRepository encryptedVerifiableVoteEntityRepository;

	public EncryptedVerifiableVoteService(ObjectMapper objectMapper,
			EncryptedVerifiableVoteEntityRepository encryptedVerifiableVoteEntityRepository) {
		this.objectMapper = objectMapper;
		this.encryptedVerifiableVoteEntityRepository = encryptedVerifiableVoteEntityRepository;
	}

	public void save(EncryptedVerifiableVote encryptedVerifiableVote) {
		checkNotNull(encryptedVerifiableVote);

		byte[] serializedEncodeEncryptedVote;
		byte[] serializedExponentiatedEncryptedVote;
		byte[] serializedEncryptedPartialChoiceReturnCodes;
		byte[] serializedExponentiationProof;
		byte[] serializedPlaintextEqualityProof;
		byte[] serializedContextIds;
		ContextIds contextIds = encryptedVerifiableVote.getContextIds();
		try {
			serializedContextIds = objectMapper.writeValueAsBytes(contextIds);
			serializedEncodeEncryptedVote = objectMapper.writeValueAsBytes(encryptedVerifiableVote.getEncryptedVote());
			serializedExponentiatedEncryptedVote = objectMapper.writeValueAsBytes(encryptedVerifiableVote.getExponentiatedEncryptedVote());
			serializedEncryptedPartialChoiceReturnCodes = objectMapper.writeValueAsBytes(
					encryptedVerifiableVote.getEncryptedPartialChoiceReturnCodes());
			serializedExponentiationProof = objectMapper.writeValueAsBytes(encryptedVerifiableVote.getExponentiationProof());
			serializedPlaintextEqualityProof = objectMapper.writeValueAsBytes(encryptedVerifiableVote.getPlaintextEqualityProof());

		} catch (JsonProcessingException e) {
			throw new UncheckedIOException("Failed to serialize encrypted verifiable vote.", e);
		}
		EncryptedVerifiableVoteEntity encryptedVerifiableVoteEntity = new EncryptedVerifiableVoteEntity.Builder()
				.setElectionEventId(contextIds.getElectionEventId())
				.setVerificationCardSetId(contextIds.getVerificationCardSetId())
				.setVerificationCardId(contextIds.getVerificationCardId())
				.setContextIds(serializedContextIds)
				.setEncryptedVote(serializedEncodeEncryptedVote)
				.setExponentiatedEncryptedVote(serializedExponentiatedEncryptedVote)
				.setEncryptedPartialChoiceReturnCodes(serializedEncryptedPartialChoiceReturnCodes)
				.setExponentiationProof(serializedExponentiationProof)
				.setPlaintextEqualityProof(serializedPlaintextEqualityProof)
				.build();
		encryptedVerifiableVoteEntityRepository.save(encryptedVerifiableVoteEntity);

	}

	public EncryptedVerifiableVote getEncryptedVerifiableVoteEntity(ContextIds contextIds, GqGroup gqGroup) {
		checkNotNull(contextIds);
		checkNotNull(gqGroup);

		String electionEventId = contextIds.getElectionEventId();
		String verificationCardSetId = contextIds.getVerificationCardSetId();
		String verificationCardId = contextIds.getVerificationCardId();

		EncryptedVerifiableVotePrimaryKey encryptedVerifiableVotePrimayKey = new EncryptedVerifiableVotePrimaryKey(electionEventId,
				verificationCardSetId, verificationCardId);

		EncryptedVerifiableVoteEntity encryptedVerifiableVoteEntity = encryptedVerifiableVoteEntityRepository.findById(
						encryptedVerifiableVotePrimayKey)
				.orElseThrow(() -> new IllegalStateException(
						String.format("No entity found for the given id. [id: %s]", encryptedVerifiableVotePrimayKey)));

		ElGamalMultiRecipientCiphertext encryptedVote;
		ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote;
		ElGamalMultiRecipientCiphertext encryptedPartialChoiceReturnCodes;
		ExponentiationProof exponentiationProof;
		PlaintextEqualityProof plaintextEqualityProof;

		ObjectReader reader = objectMapper.reader().withAttribute("group", gqGroup);

		try {
			encryptedVote = reader.readValue(encryptedVerifiableVoteEntity.getEncryptedVote(), ElGamalMultiRecipientCiphertext.class);
			exponentiatedEncryptedVote = reader.readValue(encryptedVerifiableVoteEntity.getExponentiatedEncryptedVote(),
					ElGamalMultiRecipientCiphertext.class);
			encryptedPartialChoiceReturnCodes = reader.readValue(encryptedVerifiableVoteEntity.getEncryptedPartialChoiceReturnCodes(),
					ElGamalMultiRecipientCiphertext.class);
			exponentiationProof = reader.readValue(encryptedVerifiableVoteEntity.getExponentiationProof(), ExponentiationProof.class);
			plaintextEqualityProof = reader.readValue(encryptedVerifiableVoteEntity.getPlaintextEqualityProof(), PlaintextEqualityProof.class);
		} catch (IOException e) {
			throw new UncheckedIOException("Failed to deserialize encrypted verifiable vote.", e);
		}

		return new EncryptedVerifiableVote(contextIds,
				encryptedVote,
				exponentiatedEncryptedVote,
				encryptedPartialChoiceReturnCodes,
				exponentiationProof,
				plaintextEqualityProof);
	}

}
