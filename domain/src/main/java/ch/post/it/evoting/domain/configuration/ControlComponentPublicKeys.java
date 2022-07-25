/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration;

import static ch.post.it.evoting.cryptoprimitives.domain.ControlComponentConstants.NODE_IDS;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.List;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.SchnorrProofDeserializer;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;

public record ControlComponentPublicKeys(int nodeId,
										 ElGamalMultiRecipientPublicKey ccrChoiceReturnCodesEncryptionPublicKey,
										 ElGamalMultiRecipientPublicKey ccmElectionPublicKey,
										 @JsonDeserialize(using = SchnorrProofDeserializer.class)
										 GroupVector<SchnorrProof, ZqGroup> schnorrProofs) implements HashableList {

	public ControlComponentPublicKeys {
		checkArgument(NODE_IDS.contains(nodeId), String.format("The node id must be part of the known node ids. [nodeId :%s]", nodeId));
		checkNotNull(ccrChoiceReturnCodesEncryptionPublicKey);
		checkNotNull(ccmElectionPublicKey);
		checkArgument(ccrChoiceReturnCodesEncryptionPublicKey.getGroup().equals(ccmElectionPublicKey.getGroup()),
				"The groups of the ccr choice return codes encryption public key and the ccm election public key must be equal.");
		checkNotNull(schnorrProofs);
		checkArgument(ccrChoiceReturnCodesEncryptionPublicKey.getGroup().hasSameOrderAs(schnorrProofs.getGroup()),
				"The groups of the ccr choice codes encryption public key and the schnorr proofs must be of same order.");
	}

	@Override
	public List<Hashable> toHashableForm() {
		return List.of(
				HashableBigInteger.from(BigInteger.valueOf(nodeId)),
				ccrChoiceReturnCodesEncryptionPublicKey,
				ccmElectionPublicKey,
				schnorrProofs);
	}
}
