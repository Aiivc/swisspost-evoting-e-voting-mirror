/*
 * (c) Copyright 2022. Swiss Post Ltd
 */
package ch.post.it.evoting.domain.configuration;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;
import java.util.Objects;
import java.util.SortedMap;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.domain.returncodes.SignedPayload;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;

@JsonDeserialize(builder = ReturnCodesMappingTablePayload.Builder.class)
@JsonPropertyOrder({ "electionEventId", "verificationCardSetId", "returnCodesMappingTable", "signature" })
public class ReturnCodesMappingTablePayload implements SignedPayload {

	private final String electionEventId;
	private final String verificationCardSetId;
	private final SortedMap<String, String> returnCodesMappingTable;
	private CryptoPrimitivesPayloadSignature signature;

	private ReturnCodesMappingTablePayload(final String electionEventId, final String verificationCardSetId,
			final SortedMap<String, String> returnCodesMappingTable, final CryptoPrimitivesPayloadSignature signature) {
		this.electionEventId = validateUUID(electionEventId);
		this.verificationCardSetId = validateUUID(verificationCardSetId);
		this.returnCodesMappingTable = checkNotNull(returnCodesMappingTable, "returnCodesMappingTable must not be null");
		this.signature = signature; // signature may be null
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public String getVerificationCardSetId() {
		return verificationCardSetId;
	}

	public SortedMap<String, String> getReturnCodesMappingTable() {
		return returnCodesMappingTable;
	}

	public CryptoPrimitivesPayloadSignature getSignature() {
		return signature;
	}

	@Override
	public void setSignature(final CryptoPrimitivesPayloadSignature signature) {
		this.signature = signature;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		} else if (o == null || getClass() != o.getClass()) {
			return false;
		}

		final ReturnCodesMappingTablePayload that = (ReturnCodesMappingTablePayload) o;

		return electionEventId.equals(that.electionEventId) &&
				verificationCardSetId.equals(that.verificationCardSetId) &&
				returnCodesMappingTable.equals(that.returnCodesMappingTable) &&
				Objects.equals(signature, that.signature);
	}

	@Override
	public int hashCode() {
		return Objects.hash(electionEventId, verificationCardSetId, returnCodesMappingTable, signature);
	}

	@Override
	public ImmutableList<Hashable> toHashableForm() {

		final List<HashableList> hashableReturnCodesMappingTable = returnCodesMappingTable.entrySet().stream()
				.map(entry -> HashableList.of(HashableString.from(entry.getKey()), HashableString.from(entry.getValue())))
				.collect(Collectors.toList());

		return ImmutableList.of(HashableString.from(electionEventId), HashableString.from(verificationCardSetId),
				HashableList.from(hashableReturnCodesMappingTable));

	}

	@JsonPOJOBuilder(withPrefix = "set")
	public static class Builder {

		private String electionEventId;
		private String verificationCardSetId;
		private SortedMap<String, String> returnCodesMappingTable;
		private CryptoPrimitivesPayloadSignature signature;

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

		@JsonProperty("returnCodesMappingTable")
		public Builder setReturnCodesMappingTable(final SortedMap<String, String> returnCodesMappingTable) {
			this.returnCodesMappingTable = returnCodesMappingTable;
			return this;
		}

		@JsonProperty("signature")
		public Builder setSignature(final CryptoPrimitivesPayloadSignature signature) {
			this.signature = signature;
			return this;
		}

		public ReturnCodesMappingTablePayload build() {
			return new ReturnCodesMappingTablePayload(electionEventId, verificationCardSetId, returnCodesMappingTable, signature);
		}
	}
}
