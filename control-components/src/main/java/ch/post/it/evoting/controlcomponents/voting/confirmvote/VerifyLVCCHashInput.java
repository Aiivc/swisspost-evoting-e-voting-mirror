/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.voting.confirmvote;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateBase64Encoded;
import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import ch.post.it.evoting.cryptoprimitives.domain.validations.Validations;

/**
 * Regroups the inputs of the VerifyLVCCHash<sub>j</sub> algorithm.
 */
public class VerifyLVCCHashInput {

	private final List<String> longVoteCastReturnCodesAllowList;
	private final String ccrjHashedLongVoteCastReturnCode;
	private final List<String> otherCCRsHashedLongVoteCastReturnCodes;
	private final String verificationCardId;

	private VerifyLVCCHashInput(
			final List<String> longVoteCastReturnCodesAllowList,
			final String ccrjHashedLongVoteCastReturnCode,
			final List<String> otherCCRsHashedLongVoteCastReturnCodes,
			final String verificationCardId) {
		this.longVoteCastReturnCodesAllowList = longVoteCastReturnCodesAllowList;
		this.ccrjHashedLongVoteCastReturnCode = ccrjHashedLongVoteCastReturnCode;
		this.otherCCRsHashedLongVoteCastReturnCodes = otherCCRsHashedLongVoteCastReturnCodes;
		this.verificationCardId = verificationCardId;
	}

	public List<String> getLongVoteCastReturnCodesAllowList() {
		return List.copyOf(longVoteCastReturnCodesAllowList);
	}

	public String getCcrjHashedLongVoteCastReturnCode() {
		return ccrjHashedLongVoteCastReturnCode;
	}

	public List<String> getOtherCCRsHashedLongVoteCastReturnCodes() {
		return List.copyOf(otherCCRsHashedLongVoteCastReturnCodes);
	}

	public String getVerificationCardId() {
		return verificationCardId;
	}

	public static class Builder {
		private List<String> longVoteCastReturnCodesAllowList;
		private String ccrjHashedLongVoteCastReturnCode;
		private List<String> otherCCRsHashedLongVoteCastReturnCodes;
		private String verificationCardId;

		public Builder setLongVoteCastReturnCodesAllowList(final List<String> longVoteCastReturnCodesAllowList) {
			this.longVoteCastReturnCodesAllowList = List.copyOf(checkNotNull(longVoteCastReturnCodesAllowList));

			checkArgument(!this.longVoteCastReturnCodesAllowList.isEmpty(), "The Long Vote Cast Return codes allow list cannot be empty.");
			this.longVoteCastReturnCodesAllowList.forEach(Validations::validateBase64Encoded);
			this.longVoteCastReturnCodesAllowList.forEach(element -> checkArgument(element.length() == 44,
					"The length of the Long Vote Cast Return Codes allow list elements must be 44."));

			return this;
		}

		public Builder setCcrjHashedLongVoteCastReturnCode(final String ccrjHashedLongVoteCastReturnCode) {
			this.ccrjHashedLongVoteCastReturnCode = ccrjHashedLongVoteCastReturnCode;
			validateBase64Encoded(this.ccrjHashedLongVoteCastReturnCode);
			checkArgument(this.ccrjHashedLongVoteCastReturnCode.length() == 44,
					"The length of the CCRj hashed long Vote Cast Return Code shares elements must be 44.");

			return this;
		}

		public Builder setOtherCCRsHashedLongVoteCastReturnCodes(final List<String> otherCCRsHashedLongVoteCastReturnCodes) {

			this.otherCCRsHashedLongVoteCastReturnCodes = List.copyOf(checkNotNull(otherCCRsHashedLongVoteCastReturnCodes));
			checkArgument(this.otherCCRsHashedLongVoteCastReturnCodes.size() == 3,
					"There must be exactly 3 other CCRs hashed long vote cast return codes.");
			this.otherCCRsHashedLongVoteCastReturnCodes.forEach(Validations::validateBase64Encoded);
			this.otherCCRsHashedLongVoteCastReturnCodes.forEach(element -> checkArgument(element.length() == 44,
					"The length of the other CCRj hashed long Vote Cast Return Code shares elements must be 44."));

			return this;
		}

		public Builder setVerificationCardId(final String verificationCardId) {
			this.verificationCardId = validateUUID(verificationCardId);

			return this;
		}

		public VerifyLVCCHashInput build() {
			checkNotNull(longVoteCastReturnCodesAllowList);
			checkNotNull(ccrjHashedLongVoteCastReturnCode);
			checkNotNull(otherCCRsHashedLongVoteCastReturnCodes);
			checkNotNull(verificationCardId);

			return new VerifyLVCCHashInput(longVoteCastReturnCodesAllowList, ccrjHashedLongVoteCastReturnCode, otherCCRsHashedLongVoteCastReturnCodes,
					verificationCardId);
		}
	}

}
