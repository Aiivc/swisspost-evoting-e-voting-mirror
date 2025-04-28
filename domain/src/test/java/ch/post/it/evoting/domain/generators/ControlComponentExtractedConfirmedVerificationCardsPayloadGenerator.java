/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.generators;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap.toImmutableMap;
import static ch.post.it.evoting.cryptoprimitives.hashing.HashFactory.createHash;
import static ch.post.it.evoting.cryptoprimitives.math.GroupVector.toGroupVector;
import static ch.post.it.evoting.cryptoprimitives.math.RandomFactory.createRandom;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;

import java.util.function.Function;
import java.util.stream.IntStream;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.GqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ZqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.domain.tally.disputeresolver.ControlComponentExtractedConfirmedVerificationCardsPayload;
import ch.post.it.evoting.domain.tally.disputeresolver.ExtractedConfirmedVerificationCard;
import ch.post.it.evoting.domain.tally.disputeresolver.ExtractedEncryptedVote;
import ch.post.it.evoting.domain.tally.disputeresolver.ExtractedPartiallyDecryptedPCC;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

public class ControlComponentExtractedConfirmedVerificationCardsPayloadGenerator {

	private static final Hash hash = createHash();
	private static final Random random = createRandom();
	private static final Base64Alphabet base64Alphabet = Base64Alphabet.getInstance();
	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();

	final GqGroup encryptionGroup;
	final GqGroupGenerator gqGroupGenerator;
	final ElGamalGenerator elGamalGenerator;
	final ZqGroupGenerator zqGroupGenerator;

	public ControlComponentExtractedConfirmedVerificationCardsPayloadGenerator(final GqGroup encryptionGroup) {
		this.encryptionGroup = encryptionGroup;
		this.gqGroupGenerator = new GqGroupGenerator(encryptionGroup);
		this.elGamalGenerator = new ElGamalGenerator(encryptionGroup);
		final ZqGroup zqGroup = ZqGroup.sameOrderAs(encryptionGroup);
		this.zqGroupGenerator = new ZqGroupGenerator(zqGroup);
	}

	public ControlComponentExtractedConfirmedVerificationCardsPayloadGenerator() {
		this(GroupTestData.getLargeGqGroup());
	}

	public ImmutableList<ControlComponentExtractedConfirmedVerificationCardsPayload> generate() {
		final String electionEventId = uuidGenerator.generate();

		return ControlComponentNode.ids().stream()
				.map(nodeId -> generate(electionEventId, nodeId))
				.collect(toImmutableList());
	}

	public ControlComponentExtractedConfirmedVerificationCardsPayload generate(final String electionEventId, final int nodeId) {
		final int numberOfVerificationCardSets = random.genRandomInteger(4) + 1;
		final ImmutableMap<String, ImmutableList<ExtractedConfirmedVerificationCard>> extractedConfirmedVerificationCards = IntStream.range(0,
						numberOfVerificationCardSets)
				.mapToObj(i -> generateExtractedConfirmedVerificationCards())
				.collect(toImmutableMap(i -> uuidGenerator.generate(), Function.identity()));

		final ControlComponentExtractedConfirmedVerificationCardsPayload controlComponentExtractedConfirmedVerificationCardsPayload = new ControlComponentExtractedConfirmedVerificationCardsPayload(
				encryptionGroup, electionEventId, nodeId, extractedConfirmedVerificationCards);

		final ImmutableByteArray payloadHash = hash.recursiveHash(controlComponentExtractedConfirmedVerificationCardsPayload);
		final CryptoPrimitivesSignature signature = new CryptoPrimitivesSignature(payloadHash);
		controlComponentExtractedConfirmedVerificationCardsPayload.setSignature(signature);

		return controlComponentExtractedConfirmedVerificationCardsPayload;
	}

	private ImmutableList<ExtractedConfirmedVerificationCard> generateExtractedConfirmedVerificationCards() {
		final int numberOfVerificationCards = random.genRandomInteger(2) + 1;
		return IntStream.range(0, numberOfVerificationCards)
				.mapToObj(i -> generateExtractedConfirmedVerificationCard())
				.collect(toImmutableList());
	}

	public ExtractedConfirmedVerificationCard generateExtractedConfirmedVerificationCard() {
		final String verificationCardId = uuidGenerator.generate();
		final int numberOfSelections = random.genRandomInteger(10) + 2;
		final int numberOfWriteInsPlusOne = random.genRandomInteger(2) + 2;
		final ExtractedPartiallyDecryptedPCC extractedPartiallyDecryptedPCC = generateExtractedPartiallyDecryptedPCC(numberOfSelections);
		final ExtractedEncryptedVote extractedEncryptedVote = generateExtractedEncryptedVote(numberOfSelections, numberOfWriteInsPlusOne);
		final ImmutableList<String> hashedLongVoteCastReturnCodeShares = ControlComponentNode.ids().stream()
				.map(j -> random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, base64Alphabet))
				.collect(ImmutableList.toImmutableList());

		return new ExtractedConfirmedVerificationCard(verificationCardId, extractedPartiallyDecryptedPCC, extractedEncryptedVote,
				hashedLongVoteCastReturnCodeShares);
	}

	private ExtractedPartiallyDecryptedPCC generateExtractedPartiallyDecryptedPCC(final int numberOfSelections) {
		final GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> exponentiatedGammas = ControlComponentNode.ids().stream()
				.map(nodeId -> gqGroupGenerator.genRandomGqElementVector(numberOfSelections))
				.collect(toGroupVector());

		final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> exponentiationProofs = ControlComponentNode.ids().stream()
				.map(nodeId -> IntStream.range(0, numberOfSelections)
						.mapToObj(i -> new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(),
								zqGroupGenerator.genRandomZqElementMember()))
						.collect(toGroupVector()))
				.collect(toGroupVector());

		return new ExtractedPartiallyDecryptedPCC(exponentiatedGammas, exponentiationProofs);
	}

	private ExtractedEncryptedVote generateExtractedEncryptedVote(final int numberOfSelections, final int numberOfWriteInsPlusOne) {
		final ElGamalMultiRecipientCiphertext encryptedVote = elGamalGenerator.genRandomCiphertext(numberOfWriteInsPlusOne);
		final ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote = elGamalGenerator.genRandomCiphertext(1);
		final ElGamalMultiRecipientCiphertext encryptedPartialChoiceReturnCodes = elGamalGenerator.genRandomCiphertext(numberOfSelections);

		return new ExtractedEncryptedVote(encryptedVote, exponentiatedEncryptedVote, encryptedPartialChoiceReturnCodes);
	}
}
