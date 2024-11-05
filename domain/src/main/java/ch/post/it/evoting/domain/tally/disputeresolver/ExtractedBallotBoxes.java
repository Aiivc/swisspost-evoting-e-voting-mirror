/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally.disputeresolver;

import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.function.Function;
import java.util.stream.Stream;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamal;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalFactory;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;

@JsonDeserialize(using = ExtractedBallotBoxesPayloadDeserializer.class)
public record ExtractedBallotBoxes(GqGroup encryptionGroup,
								   String electionEventId,
								   ElGamalMultiRecipientPublicKey electionPublicKey,
								   ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey,
								   GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccrChoiceReturnCodesEncryptionPublicKeys,
								   ImmutableList<ExtractedVerificationCardSet> verificationCardSets) implements HashableList {

	public ExtractedBallotBoxes {
		checkNotNull(encryptionGroup);
		validateUUID(electionEventId);
		checkNotNull(electionPublicKey);
		checkNotNull(choiceReturnCodesEncryptionPublicKey);
		checkNotNull(verificationCardSets);

		checkArgument(ccrChoiceReturnCodesEncryptionPublicKeys.size() == ControlComponentNode.ids().size(),
				"The Choice Return Codes encryption public keys do not have the correct size.");
		checkArgument(allEqual(ccrChoiceReturnCodesEncryptionPublicKeys.stream(), ElGamalMultiRecipientPublicKey::getGroup),
				"The Choice Return Codes encryption public keys must have the same group.");
		checkArgument(allEqual(Stream.of(encryptionGroup, electionPublicKey.getGroup(), choiceReturnCodesEncryptionPublicKey.getGroup(),
				ccrChoiceReturnCodesEncryptionPublicKeys.getFirst().getGroup()), Function.identity()), "All parameters must have the same group.");

		final ElGamal elGamal = ElGamalFactory.createElGamal();
		final ElGamalMultiRecipientPublicKey combinedCCrChoiceReturnCodesPublicKeys = elGamal.combinePublicKeys(
				ccrChoiceReturnCodesEncryptionPublicKeys);
		checkArgument(choiceReturnCodesEncryptionPublicKey.equals(combinedCCrChoiceReturnCodesPublicKeys),
				"Multiplication of the ccrChoiceReturnCodesPublicKeys must equal the choiceReturnCodesPublicKey");
	}

	@Override
	public ImmutableList<? extends Hashable> toHashableForm() {
		return ImmutableList.of(
				encryptionGroup,
				HashableString.from(electionEventId),
				electionPublicKey,
				choiceReturnCodesEncryptionPublicKey,
				ccrChoiceReturnCodesEncryptionPublicKeys,
				HashableList.from(verificationCardSets));
	}

}
