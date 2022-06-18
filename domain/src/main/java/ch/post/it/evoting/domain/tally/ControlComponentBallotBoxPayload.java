/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally;

import static ch.post.it.evoting.cryptoprimitives.domain.ControlComponentConstants.NODE_IDS;
import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import ch.post.it.evoting.cryptoprimitives.domain.returncodes.SignedPayload;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.domain.EncryptedVerifiableVote;

@JsonDeserialize(using = ControlComponentBallotBoxPayloadDeserializer.class)
@JsonPropertyOrder({ "encryptionGroup", "electionEventId", "ballotBoxId", "nodeId", "confirmedEncryptedVotes", "signature" })
public class ControlComponentBallotBoxPayload implements SignedPayload {

	private final GqGroup encryptionGroup;
	private final String electionEventId;
	private final String ballotBoxId;
	private final int nodeId;
	private final List<EncryptedVerifiableVote> confirmedEncryptedVotes;
	private CryptoPrimitivesSignature signature;

	@JsonCreator
	public ControlComponentBallotBoxPayload(
			@JsonProperty("encryptionGroup")
			final GqGroup encryptionGroup,
			@JsonProperty("electionEventId")
			final String electionEventId,
			@JsonProperty("ballotBoxId")
			final String ballotBoxId,
			@JsonProperty("nodeId")
			final int nodeId,
			@JsonProperty("confirmedEncryptedVotes")
			final List<EncryptedVerifiableVote> confirmedEncryptedVotes,
			@JsonProperty("signature")
			final CryptoPrimitivesSignature signature) {

		this(encryptionGroup, electionEventId, ballotBoxId, nodeId, confirmedEncryptedVotes);
		this.signature = checkNotNull(signature);
	}

	public ControlComponentBallotBoxPayload(final GqGroup encryptionGroup, final String electionEventId, final String ballotBoxId, final int nodeId,
			final List<EncryptedVerifiableVote> confirmedEncryptedVotes) {

		checkNotNull(encryptionGroup);
		validateUUID(electionEventId);
		validateUUID(ballotBoxId);
		checkNotNull(confirmedEncryptedVotes);

		final List<EncryptedVerifiableVote> confirmedEncryptedVotesCopy = List.copyOf(confirmedEncryptedVotes);

		checkArgument(NODE_IDS.contains(nodeId), "The node id is invalid.");
		checkArgument(
				allEqual(confirmedEncryptedVotesCopy.stream(), encryptedVerifiableVote -> encryptedVerifiableVote.contextIds().electionEventId()),
				"All confirmed votes must have the same election event id.");

		if (!confirmedEncryptedVotesCopy.isEmpty()) {
			checkArgument(confirmedEncryptedVotesCopy.get(0).contextIds().electionEventId().equals(electionEventId),
					"The confirmed votes must have the same election event id as the payload.");
		}

		this.encryptionGroup = encryptionGroup;
		this.electionEventId = electionEventId;
		this.ballotBoxId = ballotBoxId;
		this.nodeId = nodeId;
		this.confirmedEncryptedVotes = confirmedEncryptedVotes;
	}

	public GqGroup getEncryptionGroup() {
		return encryptionGroup;
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public String getBallotBoxId() {
		return ballotBoxId;
	}

	public int getNodeId() {
		return nodeId;
	}

	public List<EncryptedVerifiableVote> getConfirmedEncryptedVotes() {
		return List.copyOf(confirmedEncryptedVotes);
	}

	public CryptoPrimitivesSignature getSignature() {
		return signature;
	}

	@Override
	public void setSignature(final CryptoPrimitivesSignature cryptoPrimitivesPayloadSignature) {
		this.signature = checkNotNull(cryptoPrimitivesPayloadSignature);
	}

	@Override
	public List<? extends Hashable> toHashableForm() {
		if (!confirmedEncryptedVotes.isEmpty()) {
			return List.of(encryptionGroup, HashableString.from(electionEventId), HashableString.from(ballotBoxId),
					HashableBigInteger.from(BigInteger.valueOf(nodeId)), HashableList.from(confirmedEncryptedVotes));
		} else {
			return List.of(encryptionGroup, HashableString.from(electionEventId), HashableString.from(ballotBoxId),
					HashableBigInteger.from(BigInteger.valueOf(nodeId)));
		}
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final ControlComponentBallotBoxPayload that = (ControlComponentBallotBoxPayload) o;
		return nodeId == that.nodeId && encryptionGroup.equals(that.encryptionGroup) && electionEventId.equals(that.electionEventId)
				&& ballotBoxId.equals(that.ballotBoxId) && confirmedEncryptedVotes.equals(that.confirmedEncryptedVotes) && Objects.equals(
				signature, that.signature);
	}

	@Override
	public int hashCode() {
		return Objects.hash(encryptionGroup, electionEventId, ballotBoxId, nodeId, confirmedEncryptedVotes, signature);
	}
}
