/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.voting.confirmvote;

import static ch.post.it.evoting.cryptoprimitives.domain.ControlComponentConstants.NODE_IDS;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import ch.post.it.evoting.cryptoprimitives.domain.returncodes.SignedPayload;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

@JsonPropertyOrder({ "encryptionGroup", "nodeId", "hashLongVoteCastCodeShare", "requestId", "confirmationKey", "signature" })
@JsonDeserialize(using = ControlComponenthlVCCSharePayloadDeserializer.class)
public class ControlComponenthlVCCPayload implements SignedPayload {

	@JsonProperty
	private final GqGroup encryptionGroup;

	@JsonProperty
	private final int nodeId;

	@JsonProperty
	private final String hashLongVoteCastCodeShare;

	@JsonProperty
	private final String requestId;

	@JsonProperty
	private ConfirmationKey confirmationKey;

	@JsonProperty
	private CryptoPrimitivesSignature signature;

	@JsonCreator
	public ControlComponenthlVCCPayload(
			@JsonProperty("encryptionGroup")
			final GqGroup encryptionGroup,
			@JsonProperty("nodeId")
			final int nodeId,
			@JsonProperty("hashLongVoteCastCodeShare")
			final String hashLongVoteCastCodeShare,
			@JsonProperty("requestId")
			final String requestId,
			@JsonProperty("confirmationKey")
			final ConfirmationKey confirmationKey,
			@JsonProperty("signature")
			final CryptoPrimitivesSignature signature) {

		this(encryptionGroup, nodeId, hashLongVoteCastCodeShare, requestId, confirmationKey);

		this.signature = checkNotNull(signature);
	}

	/**
	 * Checks that a string value is in format Base64.
	 * <p>
	 * A regular expression that validates base64 encoded data needs to check for the characters A to Z, a to z, 0 to 9, plus (+), and forward-slash
	 * (/) combined in a multiple of 4. If the number of characters is not an exact multiple of 4, the expression must search for the equal sign (=)
	 * as padding at the end.
	 * <p>
	 * Regex:  ^(?:[A-Za-z\d+/]{4})*(?:[A-Za-z\d+/]{3}=|[A-Za-z\d+/]{2}==)?$
	 *
	 * @param toValidate The value to be validated
	 * @return true if the value is in format Base64
	 */
	private boolean isStringBase64Encoded(String toValidate) {
		final String base64Regex = "^(?:[A-Za-z\\d+/]{4})*(?:[A-Za-z\\d+/]{3}=|[A-Za-z\\d+/]{2}==)?$";
		try {
			final Pattern pattern = Pattern.compile(base64Regex);

			return pattern.matcher(toValidate).matches();
		} catch (final Exception ex) {
			return false;
		}
	}

	public ControlComponenthlVCCPayload(final GqGroup encryptionGroup, final int nodeId, final String hashLongVoteCastCodeShare,
			final String requestId, final ConfirmationKey confirmationKey) {

		this.encryptionGroup = checkNotNull(encryptionGroup);
		this.nodeId = nodeId;
		this.hashLongVoteCastCodeShare = checkNotNull(hashLongVoteCastCodeShare);
		this.requestId = checkNotNull(requestId);
		this.confirmationKey = checkNotNull(confirmationKey);

		checkArgument(NODE_IDS.contains(nodeId), "The node id must be part of the known node ids. [nodeId: %s]", nodeId);
		checkArgument(encryptionGroup.equals(confirmationKey.element().getGroup()),
				"The confirmation key must be in the encryption group");
		checkArgument(isStringBase64Encoded(hashLongVoteCastCodeShare),
				String.format("The hashLongVoteCastCodeShare (%s) must be in format Base64 ", hashLongVoteCastCodeShare));

	}

	public String getHashLongVoteCastCodeShare() {
		return hashLongVoteCastCodeShare;
	}

	public int getNodeId() {
		return nodeId;
	}

	public String getRequestId() {
		return requestId;
	}

	public ConfirmationKey getConfirmationKey() {
		return confirmationKey;
	}

	@Override
	public CryptoPrimitivesSignature getSignature() {
		return this.signature;
	}

	@Override
	public void setSignature(CryptoPrimitivesSignature signature) {
		this.signature = checkNotNull(signature);

	}

	@Override
	public List<? extends Hashable> toHashableForm() {
		return List.of(HashableBigInteger.from(BigInteger.valueOf(nodeId)),
				HashableString.from(hashLongVoteCastCodeShare),
				HashableString.from(requestId),
				confirmationKey);
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final ControlComponenthlVCCPayload that = (ControlComponenthlVCCPayload) o;
		return nodeId == that.nodeId && encryptionGroup.equals(that.encryptionGroup) && hashLongVoteCastCodeShare.equals(
				that.hashLongVoteCastCodeShare)
				&& requestId.equals(that.requestId) && confirmationKey.equals(that.confirmationKey) && Objects.equals(signature,
				that.signature);
	}

	@Override
	public int hashCode() {
		return Objects.hash(encryptionGroup, nodeId, hashLongVoteCastCodeShare, requestId, confirmationKey, signature);
	}
}
