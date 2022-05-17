/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.domain.returncodes.SignedPayload;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

@JsonDeserialize(using = ElectoralBoardKeyPairPayloadDeserializer.class)
@JsonPropertyOrder({ "encryptionGroup", "electionEventId", "electoralBoardKeyPair", "signature" })
public class ElectoralBoardKeyPairPayload implements SignedPayload {

	@JsonProperty
	private final GqGroup encryptionGroup;

	@JsonProperty
	private final String electionEventId;

	@JsonProperty
	private final ElGamalMultiRecipientKeyPair electoralBoardKeyPair;

	@JsonProperty
	private CryptoPrimitivesPayloadSignature signature;

	@JsonCreator
	public ElectoralBoardKeyPairPayload(
			@JsonProperty("encryptionGroup")
			final GqGroup encryptionGroup,

			@JsonProperty("electionEventId")
			final String electionEventId,

			@JsonProperty("electoralBoardKeyPair")
			final ElGamalMultiRecipientKeyPair electoralBoardKeyPair,

			@JsonProperty("signature")
			final CryptoPrimitivesPayloadSignature signature
	) {

		this.encryptionGroup = checkNotNull(encryptionGroup);
		this.electionEventId = validateUUID(electionEventId);
		this.electoralBoardKeyPair = checkNotNull(electoralBoardKeyPair);
		this.signature = checkNotNull(signature);
	}

	public ElectoralBoardKeyPairPayload(final GqGroup encryptionGroup, final String electionEventId,
			final ElGamalMultiRecipientKeyPair electoralBoardKeyPair) {
		this.encryptionGroup = checkNotNull(encryptionGroup);
		this.electionEventId = validateUUID(electionEventId);
		this.electoralBoardKeyPair = checkNotNull(electoralBoardKeyPair);
	}

	public GqGroup getEncryptionGroup() {
		return encryptionGroup;
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public ElGamalMultiRecipientKeyPair getElectoralBoardKeyPair() {
		return electoralBoardKeyPair;
	}

	public CryptoPrimitivesPayloadSignature getSignature() {
		return signature;
	}

	public void setSignature(final CryptoPrimitivesPayloadSignature signature) {
		this.signature = checkNotNull(signature);
	}

	@Override
	public ImmutableList<? extends Hashable> toHashableForm() {
		return ImmutableList.of(encryptionGroup, HashableString.from(electionEventId), electoralBoardKeyPair);
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final ElectoralBoardKeyPairPayload that = (ElectoralBoardKeyPairPayload) o;
		return encryptionGroup.equals(that.encryptionGroup) &&
				electionEventId.equals(that.electionEventId) &&
				electoralBoardKeyPair.equals(that.electoralBoardKeyPair) &&
				Objects.equals(signature, that.signature);
	}

	@Override
	public int hashCode() {
		return Objects.hash(encryptionGroup, electionEventId, electoralBoardKeyPair, signature);
	}
}
