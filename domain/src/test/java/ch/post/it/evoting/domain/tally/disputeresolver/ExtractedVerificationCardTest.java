/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally.disputeresolver;

import static ch.post.it.evoting.cryptoprimitives.math.GroupVector.toGroupVector;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

class ExtractedVerificationCardTest extends TestGroupSetup {

	private static final int NUM_ELEMENTS = 10;

	private final Random random = RandomFactory.createRandom();
	private final Alphabet base16Alphabet = Base16Alphabet.getInstance();

	private String verificationCardId;
	private GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> exponentiatedGammas;
	private GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> exponentiationProofs;
	private ElGamalMultiRecipientCiphertext encryptedVote;
	private ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote;
	private ElGamalMultiRecipientCiphertext encryptedPartialChoiceReturnCode;
	private ImmutableList<String> hashedLongVoteCastReturnCodeShares;

	@BeforeEach
	void setUp() {
		verificationCardId = random.genRandomString(ID_LENGTH, base16Alphabet);
		exponentiatedGammas = ControlComponentNode.ids().stream()
				.map(i -> gqGroupGenerator.genRandomGqElementVector(NUM_ELEMENTS))
				.collect(toGroupVector());
		exponentiationProofs = ControlComponentNode.ids().stream()
				.map(i -> genRandomExponentiationProofVector())
				.collect(toGroupVector());
		encryptedVote = elGamalGenerator.genRandomCiphertext(1);
		hashedLongVoteCastReturnCodeShares = ControlComponentNode.ids().stream()
				.map(j -> random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, base16Alphabet))
				.collect(ImmutableList.toImmutableList());
	}

	@Test
	@DisplayName("invalid verification card id throws FailedValidationException")
	void invalidVerificationCardId() {
		assertThrows(FailedValidationException.class,
				() -> new ExtractedVerificationCard("invalidId", exponentiatedGammas, exponentiationProofs, encryptedVote, exponentiatedEncryptedVote,
						encryptedPartialChoiceReturnCode, null));
	}

	private GroupVector<ExponentiationProof, ZqGroup> genRandomExponentiationProofVector() {
		return IntStream.range(0, NUM_ELEMENTS)
				.mapToObj(i ->
						new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(), zqGroupGenerator.genRandomZqElementMember()))
				.collect(toGroupVector());
	}

}
