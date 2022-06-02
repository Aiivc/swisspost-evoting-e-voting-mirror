/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static org.msgpack.core.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.domain.returncodes.SignedPayload;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;

@JsonPropertyOrder({ "electionEventId", "ballotId", "ballotBoxId", "votes", "signature" })
public class FactorizedVotesPayload implements SignedPayload {

	@JsonProperty
	private final String electionEventId;

	@JsonProperty
	private final String ballotId;

	@JsonProperty
	private final String ballotBoxId;

	@JsonProperty
	private final List<List<BigInteger>> votes;

	@JsonProperty
	private CryptoPrimitivesPayloadSignature signature;

	@JsonCreator
	public FactorizedVotesPayload(
			@JsonProperty(value = "electionEventId", required = true)
			final String electionEventId,

			@JsonProperty(value = "ballotId", required = true)
			final String ballotId,

			@JsonProperty(value = "ballotBoxId", required = true)
			final String ballotBoxId,

			@JsonProperty(value = "votes", required = true)
			final List<List<BigInteger>> votes,

			@JsonProperty(value = "signature", required = true)
			final CryptoPrimitivesPayloadSignature signature
	) {
		this.electionEventId = validateUUID(electionEventId);
		this.ballotId = validateUUID(ballotId);
		this.ballotBoxId = validateUUID(ballotBoxId);
		this.votes = checkNotNull(votes);
		this.signature = checkNotNull(signature);
	}

	public FactorizedVotesPayload(
			final String electionEventId,
			final String ballotId,
			final String ballotBoxId,
			final List<List<BigInteger>> votes
	) {
		this.electionEventId = validateUUID(electionEventId);
		this.ballotId = validateUUID(ballotId);
		this.ballotBoxId = validateUUID(ballotBoxId);
		this.votes = checkNotNull(votes);
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public String getBallotId() {
		return ballotId;
	}

	public String getBallotBoxId() {
		return ballotBoxId;
	}

	public List<List<BigInteger>> getVotes() {
		return votes;
	}

	@Override
	public CryptoPrimitivesPayloadSignature getSignature() {
		return signature;
	}

	@Override
	public void setSignature(CryptoPrimitivesPayloadSignature signature) {
		this.signature = signature;
	}

	@Override
	public ImmutableList<? extends Hashable> toHashableForm() {

		if (!votes.isEmpty()) {
			return ImmutableList.of(HashableString.from(electionEventId), HashableString.from(ballotId),
					HashableString.from(ballotBoxId),
					HashableList.from(votes.stream().flatMap(Collection::stream).map(HashableBigInteger::from).toList()));
		} else {
			return ImmutableList.of(HashableString.from(electionEventId), HashableString.from(ballotId), HashableString.from(ballotBoxId));
		}
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final FactorizedVotesPayload that = (FactorizedVotesPayload) o;
		return electionEventId.equals(that.electionEventId) &&
				ballotId.equals(that.ballotId) &&
				ballotBoxId.equals(that.ballotBoxId) &&
				votes.equals(that.votes)
				&& Objects.equals(signature, that.signature);
	}

	@Override
	public int hashCode() {
		return Objects.hash(electionEventId, ballotId, ballotBoxId, votes, signature);
	}

}
