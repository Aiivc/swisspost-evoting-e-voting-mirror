/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.disputeresolver.protocol;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashFactory;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base64;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;

@DisplayName("ConfirmVoteAgreementAlgorithm with")
class ConfirmVoteAgreementAlgorithmTest {

	private static Hash hash;
	private static Base64 base64;
	private static Random random;
	private static Alphabet base64Alphabet;
	private static int numberOfEligibleVoters;
	private static ConfirmVoteAgreementContext context;
	private static ConfirmVoteAgreementInput input;
	private static ConfirmVoteAgreementAlgorithm confirmVoteAgreementAlgorithm;

	@BeforeAll
	static void setUpAll() {
		hash = HashFactory.createHash();
		base64 = BaseEncodingFactory.createBase64();
		confirmVoteAgreementAlgorithm = new ConfirmVoteAgreementAlgorithm(hash, base64);

		random = RandomFactory.createRandom();
		numberOfEligibleVoters = random.genRandomInteger(15) + 1;

		base64Alphabet = Base64Alphabet.getInstance();
		final ImmutableList<String> ccrHashedLongVoteCastReturnCodeShares = ControlComponentNode.ids().stream()
				.map(j -> random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, base64Alphabet))
				.collect(ImmutableList.toImmutableList());
		context = getConfirmVoteAgreementContext(ccrHashedLongVoteCastReturnCodeShares);
		input = new ConfirmVoteAgreementInput(ccrHashedLongVoteCastReturnCodeShares);
	}

	@Test
	@DisplayName("hhlVCCid in L_lVCC returns true.")
	void validReturnsTrue() {
		assertTrue(() -> confirmVoteAgreementAlgorithm.confirmVoteAgreement(context, input));
	}

	@Test
	@DisplayName("hhlVCCid not in L_lVCC returns false.")
	void invalidReturnsFalse() {
		final ImmutableList<String> otherLongVoteCastReturnCodesAllowList = IntStream.range(0, numberOfEligibleVoters)
				.mapToObj(i -> random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, base64Alphabet))
				.collect(ImmutableList.toImmutableList());
		final ConfirmVoteAgreementContext contextWithOtherLlVCC = new ConfirmVoteAgreementContext.Builder()
				.setElectionEventId(context.getElectionEventId())
				.setVerificationCardSetId(context.getVerificationCardSetId())
				.setVerificationCardId(context.getVerificationCardId())
				.setLongVoteCastReturnCodesAllowList(otherLongVoteCastReturnCodesAllowList)
				.build();

		assertFalse(() -> confirmVoteAgreementAlgorithm.confirmVoteAgreement(contextWithOtherLlVCC, input));
	}

	@Test
	@DisplayName("null arguments throws NullPointerException.")
	void nullArgumentsThrows() {
		assertAll(
				() -> assertThrows(NullPointerException.class, () -> confirmVoteAgreementAlgorithm.confirmVoteAgreement(null, input)),
				() -> assertThrows(NullPointerException.class, () -> confirmVoteAgreementAlgorithm.confirmVoteAgreement(context, null))
		);
	}

	private static ConfirmVoteAgreementContext getConfirmVoteAgreementContext(final ImmutableList<String> ccrHashedLongVoteCastReturnCodeShares) {
		final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		final String electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final String verificationCardSetId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final String verificationCardId = random.genRandomString(ID_LENGTH, base16Alphabet);

		final HashableList i_aux = HashableList.of(HashableString.from("VerifyLVCCHash"), HashableString.from(electionEventId),
				HashableString.from(verificationCardSetId), HashableString.from(verificationCardId));
		final ImmutableList<String> longVoteCastReturnCodesAllowList = ImmutableList.of(base64.base64Encode(hash.recursiveHash(i_aux,
				HashableString.from(ccrHashedLongVoteCastReturnCodeShares.get(0)), HashableString.from(ccrHashedLongVoteCastReturnCodeShares.get(1)),
				HashableString.from(ccrHashedLongVoteCastReturnCodeShares.get(2)), HashableString.from(ccrHashedLongVoteCastReturnCodeShares.get(3))))
		);

		return new ConfirmVoteAgreementContext.Builder()
				.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setVerificationCardId(verificationCardId)
				.setLongVoteCastReturnCodesAllowList(longVoteCastReturnCodesAllowList)
				.build();
	}
}
