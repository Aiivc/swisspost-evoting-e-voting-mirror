/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.voting.sendvote;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import ch.post.it.evoting.cryptoprimitives.domain.returncodes.SignedPayload;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

@JsonDeserialize(using = ControlComponentLCCSharePayloadDeserializer.class)
@JsonPropertyOrder({ "encryptionGroup", "longChoiceReturnCodesShare", "requestId", "signature" })
public class ControlComponentLCCSharePayload implements SignedPayload {

	@JsonProperty
	private final GqGroup encryptionGroup;

	@JsonProperty
	private final LongChoiceReturnCodesShare longChoiceReturnCodesShare;

	@JsonProperty
	private final String requestId;

	@JsonProperty
	private CryptoPrimitivesSignature signature;

	@JsonCreator
	public ControlComponentLCCSharePayload(
			@JsonProperty("encryptionGroup")
			final GqGroup encryptionGroup,
			@JsonProperty("longChoiceReturnCodesShare")
			final LongChoiceReturnCodesShare longChoiceReturnCodesShare,
			@JsonProperty("requestId")
			final String requestId,
			@JsonProperty("signature")
			final CryptoPrimitivesSignature signature) {

		this.encryptionGroup = checkNotNull(encryptionGroup);
		this.longChoiceReturnCodesShare = checkNotNull(longChoiceReturnCodesShare);
		this.requestId = checkNotNull(requestId);
		this.signature = checkNotNull(signature);

		checkArgument(encryptionGroup.hasSameOrderAs(longChoiceReturnCodesShare.longChoiceReturnCodeShare().getGroup()),
				"The longChoiceReturnCodesShare GqGroup must be of same order as the encryptionGroup.");
	}

	/**
	 * Creates an unsigned payload.
	 */
	public ControlComponentLCCSharePayload(final GqGroup encryptionGroup, final LongChoiceReturnCodesShare longChoiceReturnCodesShare,
			final String requestId) {
		this.encryptionGroup = checkNotNull(encryptionGroup);
		this.longChoiceReturnCodesShare = checkNotNull(longChoiceReturnCodesShare);
		this.requestId = checkNotNull(requestId);
	}

	public GqGroup getEncryptionGroup() {
		return encryptionGroup;
	}

	public LongChoiceReturnCodesShare getLongChoiceReturnCodesShare() {
		return longChoiceReturnCodesShare;
	}

	public String getRequestId() {
		return requestId;
	}

	@Override
	public CryptoPrimitivesSignature getSignature() {
		return signature;
	}

	@Override
	public void setSignature(final CryptoPrimitivesSignature signature) {
		this.signature = checkNotNull(signature);
	}

	@Override
	public List<Hashable> toHashableForm() {
		return List.of(encryptionGroup, longChoiceReturnCodesShare, HashableString.from(requestId));
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final ControlComponentLCCSharePayload that = (ControlComponentLCCSharePayload) o;
		return encryptionGroup.equals(that.encryptionGroup) &&
				longChoiceReturnCodesShare.equals(that.longChoiceReturnCodesShare) &&
				requestId.equals(that.requestId) &&
				Objects.equals(signature, that.signature);
	}

	@Override
	public int hashCode() {
		return Objects.hash(encryptionGroup, longChoiceReturnCodesShare, requestId, signature);
	}
}
