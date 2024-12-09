/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally.disputeresolver;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.domain.signature.SignedPayload;

@JsonDeserialize(using = ControlComponentExtractedBallotBoxesPayloadDeserializer.class)
public class ControlComponentExtractedBallotBoxesPayload implements SignedPayload {

	private final int nodeId;
	private final ExtractedBallotBoxes extractedBallotBoxes;

	private CryptoPrimitivesSignature signature;

	@JsonCreator
	public ControlComponentExtractedBallotBoxesPayload(
			@JsonProperty("nodeId")
			final int nodeId,
			@JsonProperty("extractedBallotBoxes")
			final ExtractedBallotBoxes extractedBallotBoxes,
			@JsonProperty("signature")
			final CryptoPrimitivesSignature signature) {

		this(nodeId, extractedBallotBoxes);
		this.signature = checkNotNull(signature);
	}

	public ControlComponentExtractedBallotBoxesPayload(final int nodeId, final ExtractedBallotBoxes extractedBallotBoxes) {
		checkArgument(ControlComponentNode.ids().contains(nodeId), "The node id must be part of the known node ids. [nodeId: %s]", nodeId);
		this.nodeId = nodeId;
		this.extractedBallotBoxes = checkNotNull(extractedBallotBoxes);
	}

	public int getNodeId() {
		return nodeId;
	}

	public ExtractedBallotBoxes getExtractedBallotBoxes() {
		return extractedBallotBoxes;
	}

	@Override
	public CryptoPrimitivesSignature getSignature() {
		return this.signature;
	}

	@Override
	public void setSignature(final CryptoPrimitivesSignature signature) {
		this.signature = checkNotNull(signature);
	}

	@Override
	public ImmutableList<Hashable> toHashableForm() {
		return ImmutableList.of(HashableBigInteger.from(nodeId), extractedBallotBoxes);
	}

}
