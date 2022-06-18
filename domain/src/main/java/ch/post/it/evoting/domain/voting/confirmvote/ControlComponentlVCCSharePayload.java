/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.voting.confirmvote;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import ch.post.it.evoting.cryptoprimitives.domain.returncodes.SignedPayload;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

//TODO check serialisation is correct with Optional
@JsonDeserialize(using = ControlComponentlVCCSharePayloadDeserializer.class)
@JsonInclude(JsonInclude.Include.NON_ABSENT)
@JsonPropertyOrder({"electionEventId", "verificationCardSetId", "verificationCardId", "nodeId", "encryptionGroup", "longVoteCastReturnCodesShare", "requestId", "confirmationKey", "isVerified", "signature" })
public class ControlComponentlVCCSharePayload implements SignedPayload {

	@JsonProperty
	private final GqGroup encryptionGroup;

	@JsonProperty
	private final String electionEventId;

	@JsonProperty
	private final String verificationCardSetId;

	@JsonProperty
	private final String verificationCardId;

	@JsonProperty
	private final int nodeId;

	@JsonProperty
	private final LongVoteCastReturnCodesShare longVoteCastReturnCodesShare;

	@JsonProperty
	private final String requestId;

	@JsonProperty
	public boolean isVerified;

	@JsonProperty
	public ConfirmationKey confirmationKey;

	@JsonProperty
	private CryptoPrimitivesSignature signature;

	@JsonCreator
	public ControlComponentlVCCSharePayload(
			@JsonProperty("electionEventId")
			String electionEventId,
			@JsonProperty("verificationCardSetId")
			String verificationCardSetId,
			@JsonProperty("verificationCardId")
			String verificationCardId,
			@JsonProperty("nodeId")
			int nodeId,
			@JsonProperty("encryptionGroup")
			final GqGroup encryptionGroup,
			@JsonProperty("longVoteCastReturnCodesShare")
			final LongVoteCastReturnCodesShare longVoteCastReturnCodesShare,
			@JsonProperty("requestId")
			final String requestId,
			@JsonProperty("isVerified")
			final boolean isVerified,
			@JsonProperty("confirmationKey")
			final ConfirmationKey confirmationKey,
			@JsonProperty("signature")
			final CryptoPrimitivesSignature signature) {

		this(electionEventId, verificationCardSetId, verificationCardId, nodeId, encryptionGroup, longVoteCastReturnCodesShare, requestId, confirmationKey, isVerified);

		this.signature = checkNotNull(signature);
	}

	public ControlComponentlVCCSharePayload(String electionEventId, String verificationCardSetId, String verificationCardId, int nodeId, final GqGroup encryptionGroup,
			final LongVoteCastReturnCodesShare longVoteCastReturnCodesShare, final String requestId, final ConfirmationKey confirmationKey,
			final boolean isVerified) {
		this.encryptionGroup = checkNotNull(encryptionGroup);
		this.electionEventId = electionEventId;
		this.verificationCardSetId = verificationCardSetId;
		this.verificationCardId = verificationCardId;
		this.nodeId = nodeId;
		this.longVoteCastReturnCodesShare = checkNotNull(longVoteCastReturnCodesShare);
		this.requestId = checkNotNull(requestId);
		this.isVerified = isVerified;
		this.confirmationKey = checkNotNull(confirmationKey);

		checkArgument(encryptionGroup.equals(longVoteCastReturnCodesShare.longVoteCastReturnCodeShare().getGroup()),
				"The long vote cast return codes share key must be in the encryption group");

	}

	public ControlComponentlVCCSharePayload(GqGroup encryptionGroup, String electionEventId, String verificationCardSetId, String verificationCardId,
			int nodeId, final String requestId, final ConfirmationKey confirmationKey, final boolean isVerified) {
		this.electionEventId = electionEventId;
		this.verificationCardSetId = verificationCardSetId;
		this.verificationCardId = verificationCardId;
		this.nodeId = nodeId;
		this.requestId = checkNotNull(requestId);
		this.isVerified = isVerified;
		this.confirmationKey = checkNotNull(confirmationKey);

		this.encryptionGroup = checkNotNull(encryptionGroup);
		this.longVoteCastReturnCodesShare = null;
	}

	public GqGroup getEncryptionGroup() {
		return encryptionGroup;
	}

	public Optional<LongVoteCastReturnCodesShare> getLongVoteCastReturnCodesShare() {
		return Optional.ofNullable(longVoteCastReturnCodesShare);
	}

	public String getRequestId() {
		return requestId;
	}

	@JsonProperty("isVerified")
	public boolean isVerified() {
		return isVerified;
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
		if (isVerified) {
			return List.of(
					HashableString.from(electionEventId),
					HashableString.from(verificationCardSetId),
					HashableString.from(verificationCardId),
					HashableBigInteger.from(BigInteger.valueOf(nodeId)),
					encryptionGroup,
					longVoteCastReturnCodesShare,
					HashableString.from(requestId),
					confirmationKey,
					HashableString.from(Boolean.toString(isVerified)));
		} else {
			return List.of(
					HashableString.from(electionEventId),
					HashableString.from(verificationCardSetId),
					HashableString.from(verificationCardId),
					HashableBigInteger.from(BigInteger.valueOf(nodeId)),
					encryptionGroup,
					HashableString.from(requestId),
					confirmationKey,
					HashableString.from(Boolean.toString(isVerified)));
		}
	}
	public String getElectionEventId() {
		return electionEventId;
	}

	public String getVerificationCardSetId() {
		return verificationCardSetId;
	}

	public String getVerificationCardId() {
		return verificationCardId;
	}

	public int getNodeId() {
		return nodeId;
	}

	public ConfirmationKey getConfirmationKey() {
		return confirmationKey;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		ControlComponentlVCCSharePayload that = (ControlComponentlVCCSharePayload) o;
		return nodeId == that.nodeId && isVerified == that.isVerified && Objects.equals(encryptionGroup, that.encryptionGroup)
				&& Objects.equals(electionEventId, that.electionEventId) && Objects.equals(verificationCardSetId,
				that.verificationCardSetId) && Objects.equals(verificationCardId, that.verificationCardId) && Objects.equals(
				longVoteCastReturnCodesShare, that.longVoteCastReturnCodesShare) && Objects.equals(requestId, that.requestId)
				&& Objects.equals(confirmationKey, that.confirmationKey) && Objects.equals(signature, that.signature);
	}

	@Override
	public int hashCode() {
		return Objects.hash(encryptionGroup, electionEventId, verificationCardSetId, verificationCardId, nodeId, longVoteCastReturnCodesShare,
				requestId,
				isVerified, confirmationKey, signature);
	}

	@Override
	public String toString() {
		return "ControlComponentlVCCSharePayload{" +
				"encryptionGroup=" + encryptionGroup +
				", electionEventId='" + electionEventId + '\'' +
				", verificationCardSetId='" + verificationCardSetId + '\'' +
				", verificationCardId='" + verificationCardId + '\'' +
				", nodeId=" + nodeId +
				", longVoteCastReturnCodesShare=" + longVoteCastReturnCodesShare +
				", requestId='" + requestId + '\'' +
				", isVerified=" + isVerified +
				", confirmationKey=" + confirmationKey +
				", signature=" + signature +
				'}';
	}
}
