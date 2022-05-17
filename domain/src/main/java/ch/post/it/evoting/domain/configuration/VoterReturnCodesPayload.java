/*
 * (c) Copyright 2022 Swiss Post Ltd
 */
package ch.post.it.evoting.domain.configuration;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

@JsonDeserialize(builder = VoterReturnCodesPayload.Builder.class)
@JsonPropertyOrder({ "electionEventId", "verificationCardSetId", "voterReturnCodes" })
public class VoterReturnCodesPayload {

	private final String electionEventId;
	private final String verificationCardSetId;
	private final List<VoterReturnCodes> voterReturnCodes;

	private VoterReturnCodesPayload(final String electionEventId, final String verificationCardSetId,
			final List<VoterReturnCodes> voterReturnCodes) {
		this.electionEventId = validateUUID(electionEventId);
		this.verificationCardSetId = validateUUID(verificationCardSetId);
		this.voterReturnCodes = checkNotNull(voterReturnCodes);
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public String getVerificationCardSetId() {
		return verificationCardSetId;
	}

	public List<VoterReturnCodes> getVoterReturnCodes() {
		return voterReturnCodes;
	}

	@JsonPOJOBuilder(withPrefix = "set")
	public static class Builder {

		private String electionEventId;
		private String verificationCardSetId;
		private List<VoterReturnCodes> voterReturnCodes;

		@JsonProperty("electionEventId")
		public Builder setElectionEventId(final String electionEventId) {
			this.electionEventId = electionEventId;
			return this;
		}

		@JsonProperty("verificationCardSetId")
		public Builder setVerificationCardSetId(final String verificationCardSetId) {
			this.verificationCardSetId = verificationCardSetId;
			return this;
		}

		@JsonProperty("voterReturnCodes")
		public Builder setVoterReturnCodes(final List<VoterReturnCodes> voterReturnCodes) {
			this.voterReturnCodes = voterReturnCodes;
			return this;
		}

		public VoterReturnCodesPayload build() {
			return new VoterReturnCodesPayload(electionEventId, verificationCardSetId, voterReturnCodes);
		}
	}
}
