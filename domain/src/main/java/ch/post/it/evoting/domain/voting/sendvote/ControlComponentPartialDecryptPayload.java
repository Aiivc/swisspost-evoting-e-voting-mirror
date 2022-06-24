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

@JsonDeserialize(using = ControlComponentPartialDecryptPayloadDeserializer.class)
@JsonPropertyOrder({ "encryptionGroup", "partiallyDecryptedEncryptedPCC", "requestId", "signature" })
public class ControlComponentPartialDecryptPayload implements SignedPayload {

	@JsonProperty
	private final GqGroup encryptionGroup;

	@JsonProperty
	private final PartiallyDecryptedEncryptedPCC partiallyDecryptedEncryptedPCC;

	@JsonProperty
	private final String requestId;

	@JsonProperty
	private CryptoPrimitivesSignature signature;

	@JsonCreator
	public ControlComponentPartialDecryptPayload(
			@JsonProperty("encryptionGroup")
			final GqGroup encryptionGroup,
			@JsonProperty("partiallyDecryptedEncryptedPCC")
			final PartiallyDecryptedEncryptedPCC partiallyDecryptedEncryptedPCC,
			@JsonProperty("requestId")
			final String requestId,
			@JsonProperty("signature")
			final CryptoPrimitivesSignature signature) {
		this(encryptionGroup, partiallyDecryptedEncryptedPCC, requestId);
		this.signature = checkNotNull(signature);
	}

	public ControlComponentPartialDecryptPayload(final GqGroup encryptionGroup, final PartiallyDecryptedEncryptedPCC partiallyDecryptedEncryptedPCC,
			final String requestId) {
		this.encryptionGroup = checkNotNull(encryptionGroup);
		this.partiallyDecryptedEncryptedPCC = checkNotNull(partiallyDecryptedEncryptedPCC);
		this.requestId = checkNotNull(requestId);

		checkArgument(this.partiallyDecryptedEncryptedPCC.exponentiatedGammas().getGroup().equals(encryptionGroup),
				"The group of the exponentiated gammas of the partially decrypted encrypted PCC and of the control component partial decrypt payload must be the same.");
	}

	public GqGroup getEncryptionGroup() {
		return encryptionGroup;
	}

	public PartiallyDecryptedEncryptedPCC getPartiallyDecryptedEncryptedPCC() {
		return partiallyDecryptedEncryptedPCC;
	}

	public String getRequestId() {
		return requestId;
	}

	public CryptoPrimitivesSignature getSignature() {
		return signature;
	}

	public void setSignature(final CryptoPrimitivesSignature signature) {
		this.signature = checkNotNull(signature);
	}

	@Override
	public List<Hashable> toHashableForm() {
		return List.of(encryptionGroup, partiallyDecryptedEncryptedPCC, HashableString.from(requestId));
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final ControlComponentPartialDecryptPayload that = (ControlComponentPartialDecryptPayload) o;
		return encryptionGroup.equals(that.encryptionGroup) &&
				partiallyDecryptedEncryptedPCC.equals(that.partiallyDecryptedEncryptedPCC) &&
				requestId.equals(that.requestId) &&
				Objects.equals(signature, that.signature);
	}

	@Override
	public int hashCode() {
		return Objects.hash(encryptionGroup, partiallyDecryptedEncryptedPCC, requestId, signature);
	}
}
