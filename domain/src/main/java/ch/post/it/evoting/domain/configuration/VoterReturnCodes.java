/*
 * (c) Copyright 2022 Swiss Post Ltd
 */
package ch.post.it.evoting.domain.configuration;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

@JsonDeserialize(builder = VoterReturnCodes.Builder.class)
@JsonPropertyOrder({ "verificationCardId", "voteCastReturnCode", "choiceReturnCodesToEncodedVotingOptions" })
public class VoterReturnCodes {

	private final String verificationCardId;
	private final String voteCastReturnCode;
	private final Map<String, Integer> choiceReturnCodesToEncodedVotingOptions;

	private VoterReturnCodes(final String verificationCardId, final String voteCastReturnCode,
			final Map<String, Integer> choiceReturnCodesToEncodedVotingOptions) {
		this.verificationCardId = validateUUID(verificationCardId);
		this.voteCastReturnCode = checkNotNull(voteCastReturnCode);
		this.choiceReturnCodesToEncodedVotingOptions = checkNotNull(choiceReturnCodesToEncodedVotingOptions);
	}

	public String getVerificationCardId() {
		return verificationCardId;
	}

	public String getVoteCastReturnCode() {
		return voteCastReturnCode;
	}

	public Map<String, Integer> getChoiceReturnCodesToEncodedVotingOptions() {
		return choiceReturnCodesToEncodedVotingOptions;
	}

	@JsonPOJOBuilder(withPrefix = "set")
	public static class Builder {

		private String verificationCardId;
		private String voteCastReturnCode;
		private Map<String, Integer> choiceReturnCodesToEncodedVotingOptions;

		@JsonProperty("verificationCardId")
		public Builder setVerificationCardId(final String verificationCardId) {
			this.verificationCardId = verificationCardId;
			return this;
		}

		@JsonProperty("voteCastReturnCode")
		public Builder setVoteCastReturnCode(final String voteCastReturnCode) {
			this.voteCastReturnCode = voteCastReturnCode;
			return this;
		}

		@JsonProperty("choiceReturnCodesToEncodedVotingOptions")
		public Builder setChoiceReturnCodesToEncodedVotingOptions(final Map<String, Integer> choiceReturnCodesToEncodedVotingOptions) {
			this.choiceReturnCodesToEncodedVotingOptions = choiceReturnCodesToEncodedVotingOptions;
			return this;
		}

		public VoterReturnCodes build() {
			return new VoterReturnCodes(verificationCardId, voteCastReturnCode, choiceReturnCodesToEncodedVotingOptions);
		}
	}
}

