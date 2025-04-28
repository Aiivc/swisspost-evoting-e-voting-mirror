/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally.disputeresolver;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.hasNoDuplicates;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.domain.signature.SignedPayload;
import ch.post.it.evoting.evotinglibraries.domain.validations.Validations;

@JsonDeserialize(using = ControlComponentExtractedConfirmedVerificationCardsPayloadDeserializer.class)
public class ControlComponentExtractedConfirmedVerificationCardsPayload implements SignedPayload {

	private final GqGroup encryptionGroup;
	private final String electionEventId;
	private final int nodeId;
	private final ImmutableMap<String, ImmutableList<ExtractedConfirmedVerificationCard>> extractedConfirmedVerificationCards;

	private CryptoPrimitivesSignature signature;

	@JsonCreator
	public ControlComponentExtractedConfirmedVerificationCardsPayload(
			@JsonProperty("encryptionGroup")
			final GqGroup encryptionGroup,
			@JsonProperty("electionEventId")
			final String electionEventId,
			@JsonProperty("nodeId")
			final int nodeId,
			@JsonProperty("extractedConfirmedVerificationCards")
			final ImmutableMap<String, ImmutableList<ExtractedConfirmedVerificationCard>> extractedConfirmedVerificationCards,
			@JsonProperty("signature")
			final CryptoPrimitivesSignature signature) {

		this(encryptionGroup, electionEventId, nodeId, extractedConfirmedVerificationCards);
		this.signature = checkNotNull(signature);
	}

	public ControlComponentExtractedConfirmedVerificationCardsPayload(final GqGroup encryptionGroup, final String electionEventId, final int nodeId,
			final ImmutableMap<String, ImmutableList<ExtractedConfirmedVerificationCard>> extractedConfirmedVerificationCards) {
		checkArgument(ControlComponentNode.ids().contains(nodeId), "The node id must be part of the known node ids. [nodeId: %s]", nodeId);
		this.electionEventId = validateUUID(electionEventId);
		this.encryptionGroup = checkNotNull(encryptionGroup);
		this.nodeId = nodeId;
		this.extractedConfirmedVerificationCards = checkNotNull(extractedConfirmedVerificationCards);

		extractedConfirmedVerificationCards.keySet().forEach(Validations::validateUUID);
		checkArgument(
				hasNoDuplicates(
						extractedConfirmedVerificationCards.values()
								.stream()
								.flatMap(ImmutableList::stream)
								.map(ExtractedConfirmedVerificationCard::verificationCardId)
								.collect(toImmutableList())),
				"The verification card ids must be unique.");
	}

	public GqGroup getEncryptionGroup() {
		return encryptionGroup;
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public int getNodeId() {
		return nodeId;
	}

	public ImmutableMap<String, ImmutableList<ExtractedConfirmedVerificationCard>> getExtractedConfirmedVerificationCards() {
		return extractedConfirmedVerificationCards;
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
		return ImmutableList.of(
				encryptionGroup,
				HashableString.from(electionEventId),
				HashableBigInteger.from(nodeId),
				HashableList.from(extractedConfirmedVerificationCards.keySet().stream()
						.map(HashableString::from)
						.collect(toImmutableList())),
				HashableList.from(extractedConfirmedVerificationCards.values().stream()
						.map(HashableList::from)
						.collect(toImmutableList()))
		);
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final ControlComponentExtractedConfirmedVerificationCardsPayload that = (ControlComponentExtractedConfirmedVerificationCardsPayload) o;
		return nodeId == that.nodeId && Objects.equals(encryptionGroup, that.encryptionGroup) && Objects.equals(electionEventId,
				that.electionEventId) && Objects.equals(extractedConfirmedVerificationCards, that.extractedConfirmedVerificationCards)
				&& Objects.equals(signature, that.signature);
	}

	@Override
	public int hashCode() {
		return Objects.hash(encryptionGroup, electionEventId, nodeId, extractedConfirmedVerificationCards, signature);
	}
}
