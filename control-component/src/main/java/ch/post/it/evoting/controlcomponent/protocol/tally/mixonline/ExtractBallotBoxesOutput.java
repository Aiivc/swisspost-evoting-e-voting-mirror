/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.protocol.tally.mixonline;

import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.function.Function;
import java.util.stream.Stream;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamal;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalFactory;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.domain.tally.disputeresolver.ExtractedVerificationCardSet;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;

/**
 * Encapsulates the output of the extract ballot boxes algorithm.
 *
 * @param encryptionGroup                          (p, q, g), the encryption group. Must be non-null.
 * @param electionEventId                          ee, the election event id. Must be a valid UUID.
 * @param electionPublicKey                        EL<sub>pk</sub>, the election public key. Must be non-null.
 * @param choiceReturnCodesEncryptionPublicKey     pk<sub>CCR</sub>, the Choice Return Codes encryption public key. Must be non-null.
 * @param ccrChoiceReturnCodesEncryptionPublicKeys (pk<sub>CCR1</sub>, pk<sub>CCR2</sub>, pk<sub>CCR3</sub>, pk<sub>CCR4</sub>), the CCR's Choice
 *                                                 Return Codes encryption keys. Must be non-null.
 * @param verificationCardSets                     the list of {@link ExtractedVerificationCardSet}. Must be non-null.
 */
public record ExtractBallotBoxesOutput(GqGroup encryptionGroup,
									   String electionEventId,
									   ElGamalMultiRecipientPublicKey electionPublicKey,
									   ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey,
									   GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccrChoiceReturnCodesEncryptionPublicKeys,
									   ImmutableList<ExtractedVerificationCardSet> verificationCardSets) {

	public ExtractBallotBoxesOutput {
		checkNotNull(encryptionGroup);
		validateUUID(electionEventId);
		checkNotNull(electionPublicKey);
		checkNotNull(choiceReturnCodesEncryptionPublicKey);
		checkNotNull(verificationCardSets);

		checkArgument(ccrChoiceReturnCodesEncryptionPublicKeys.size() == ControlComponentNode.ids().size(),
				"The number of CCRj Choice Return Codes encryption public keys must equal the number of nodes.");
		checkArgument(allEqual(Stream.of(encryptionGroup, electionPublicKey.getGroup(), choiceReturnCodesEncryptionPublicKey.getGroup(),
				ccrChoiceReturnCodesEncryptionPublicKeys.getFirst().getGroup()), Function.identity()), "All parameters must have the same group.");

		final ElGamal elGamal = ElGamalFactory.createElGamal();
		final ElGamalMultiRecipientPublicKey combinedCCrChoiceReturnCodesEncryptionPublicKey = elGamal.combinePublicKeys(
				ccrChoiceReturnCodesEncryptionPublicKeys);
		checkArgument(choiceReturnCodesEncryptionPublicKey.equals(combinedCCrChoiceReturnCodesEncryptionPublicKey),
				"Multiplication of the ccrChoiceReturnCodesEncryptionPublicKeys must equal the choiceReturnCodesEncryptionPublicKey");
	}

}
