/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.voting.sendvote;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.stream.Stream;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Streams;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.PlaintextEqualityProof;
import ch.post.it.evoting.domain.ContextIds;

@JsonPropertyOrder({ "contextIds", "encryptedVote", "exponentiatedEncryptedVote", "encryptedPartialChoiceReturnCodes", "exponentiationProof",
		"plaintextEqualityProof" })
public record EncryptedVerifiableVote(@JsonProperty ContextIds contextIds, @JsonProperty ElGamalMultiRecipientCiphertext encryptedVote,
									  @JsonProperty ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote,
									  @JsonProperty ElGamalMultiRecipientCiphertext encryptedPartialChoiceReturnCodes,
									  @JsonProperty ExponentiationProof exponentiationProof,
									  @JsonProperty PlaintextEqualityProof plaintextEqualityProof) implements HashableList {

	@JsonCreator
	public EncryptedVerifiableVote(
			@JsonProperty("contextIds")
			final ContextIds contextIds,
			@JsonProperty("encryptedVote")
			final ElGamalMultiRecipientCiphertext encryptedVote,
			@JsonProperty("exponentiatedEncryptedVote")
			final ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote,
			@JsonProperty("encryptedPartialChoiceReturnCodes")
			final ElGamalMultiRecipientCiphertext encryptedPartialChoiceReturnCodes,
			@JsonProperty("exponentiationProof")
			final ExponentiationProof exponentiationProof,
			@JsonProperty("plaintextEqualityProof")
			final PlaintextEqualityProof plaintextEqualityProof) {
		this.contextIds = checkNotNull(contextIds);
		this.encryptedVote = checkNotNull(encryptedVote);
		this.exponentiatedEncryptedVote = checkNotNull(exponentiatedEncryptedVote);
		this.encryptedPartialChoiceReturnCodes = checkNotNull(encryptedPartialChoiceReturnCodes);
		this.exponentiationProof = checkNotNull(exponentiationProof);
		this.plaintextEqualityProof = checkNotNull(plaintextEqualityProof);
	}

	@Override
	public ImmutableList<Hashable> toHashableForm() {
		return Streams.concat(
				contextIds.toHashableForm().stream(),
				Stream.of(encryptedVote, exponentiatedEncryptedVote, encryptedPartialChoiceReturnCodes, exponentiationProof, plaintextEqualityProof)
		).collect(ImmutableList.toImmutableList());
	}
}
