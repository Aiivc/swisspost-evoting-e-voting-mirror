/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.tally.mixonline;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.mixnet.VerifiableShuffle;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.VerifiableDecryptions;

public record MixDecOnlineOutput(VerifiableShuffle verifiableShuffle, VerifiableDecryptions verifiableDecryptions,
						  ElGamalMultiRecipientPublicKey remainingElectionPublicKey) {

}
