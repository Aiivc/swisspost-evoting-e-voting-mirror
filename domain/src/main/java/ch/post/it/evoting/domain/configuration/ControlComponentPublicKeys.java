/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.SchnorrProofDeserializer;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;

@JsonPropertyOrder({ "nodeId", "ccrChoiceReturnCodesEncryptionPublicKey", "ccmElectionPublicKey", "schnorrProofs" })
public record ControlComponentPublicKeys(@JsonProperty int nodeId,
										 @JsonProperty ElGamalMultiRecipientPublicKey ccrChoiceReturnCodesEncryptionPublicKey,
										 @JsonProperty ElGamalMultiRecipientPublicKey ccmElectionPublicKey,
										 @JsonProperty @JsonDeserialize(using = SchnorrProofDeserializer.class) GroupVector<SchnorrProof, ZqGroup> schnorrProofs)
		implements HashableList {

	@JsonCreator
	public ControlComponentPublicKeys(
			@JsonProperty("nodeId")
			final int nodeId,
			@JsonProperty("ccrChoiceReturnCodesEncryptionPublicKey")
			final ElGamalMultiRecipientPublicKey ccrChoiceReturnCodesEncryptionPublicKey,
			@JsonProperty("ccmElectionPublicKey")
			final ElGamalMultiRecipientPublicKey ccmElectionPublicKey,
			@JsonProperty("schnorrProofs")
			final GroupVector<SchnorrProof, ZqGroup> schnorrProofs) {

		checkArgument(nodeId >= 1 && nodeId <= 4, "Node Id's should have a value in the range 1 to 4");
		this.nodeId = nodeId;
		this.ccrChoiceReturnCodesEncryptionPublicKey = checkNotNull(ccrChoiceReturnCodesEncryptionPublicKey);
		this.ccmElectionPublicKey = checkNotNull(ccmElectionPublicKey);
		this.schnorrProofs = checkNotNull(schnorrProofs);
	}

	@Override
	public ImmutableList<? extends Hashable> toHashableForm() {
		return ImmutableList.of(HashableBigInteger.from(BigInteger.valueOf(nodeId)), ccrChoiceReturnCodesEncryptionPublicKey, ccmElectionPublicKey);
	}
}
