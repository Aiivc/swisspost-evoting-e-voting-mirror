/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Base64;
import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.domain.returncodes.SignedPayload;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;

@JsonPropertyOrder({ "electionEventId", "electoralBoardHashes", "signature" })
public class ElectoralBoardHashesPayload implements SignedPayload {

	@JsonProperty
	private final String electionEventId;

	@JsonProperty
	private final List<String> electoralBoardHashes;

	@JsonProperty
	private CryptoPrimitivesPayloadSignature signature;

	@JsonCreator
	public ElectoralBoardHashesPayload(
			@JsonProperty("electionEventId")
			final String electionEventId,

			@JsonProperty("electoralBoardHashes")
			final List<String> electoralBoardHashes,

			@JsonProperty("signature")
			final CryptoPrimitivesPayloadSignature signature
	) {
		final ImmutableList<String> immutableHashes = ImmutableList.copyOf(checkNotNull(electoralBoardHashes));
		immutableHashes.forEach(Preconditions::checkNotNull);
		checkArgument(immutableHashes.size() >= 2);
		this.electionEventId = validateUUID(electionEventId);
		this.electoralBoardHashes = immutableHashes;
		this.signature = checkNotNull(signature);
	}

	public ElectoralBoardHashesPayload(final String electionEventId, final List<byte[]> electoralBoardHashes) {
		final ImmutableList<byte[]> immutableHashes = ImmutableList.copyOf(checkNotNull(electoralBoardHashes).stream().map(byte[]::clone).toList());
		immutableHashes.forEach(Preconditions::checkNotNull);
		checkArgument(immutableHashes.size() >= 2);
		this.electionEventId = validateUUID(electionEventId);
		this.electoralBoardHashes = immutableHashes.stream().map(hash -> Base64.getEncoder().encodeToString(hash)).toList();
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public ImmutableList<byte[]> getElectoralBoardHashes() {
		return ImmutableList.copyOf(electoralBoardHashes.stream().map(hash -> Base64.getDecoder().decode(hash)).toList());
	}

	public CryptoPrimitivesPayloadSignature getSignature() {
		return signature;
	}

	public void setSignature(final CryptoPrimitivesPayloadSignature signature) {
		this.signature = checkNotNull(signature);
	}

	@Override
	public ImmutableList<? extends Hashable> toHashableForm() {
		return ImmutableList.of(HashableString.from(electionEventId),
				HashableList.from(electoralBoardHashes.stream().map(HashableString::from).toList()));
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final ElectoralBoardHashesPayload that = (ElectoralBoardHashesPayload) o;
		return electionEventId.equals(that.electionEventId) &&
				electoralBoardHashes.equals(that.electoralBoardHashes) &&
				Objects.equals(signature, that.signature);
	}

	@Override
	public int hashCode() {
		return Objects.hash(electionEventId, electoralBoardHashes, signature);
	}
}
