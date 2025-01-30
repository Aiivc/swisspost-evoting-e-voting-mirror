/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.generators;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.hashing.HashFactory.createHash;
import static ch.post.it.evoting.cryptoprimitives.math.RandomFactory.createRandom;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;

import java.util.stream.Stream;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.evotinglibraries.domain.configuration.SetupComponentTallyDataPayload;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

public class SetupComponentTallyDataPayloadGenerator {

	private static final Hash hash = createHash();
	private static final Random random = createRandom();
	private static final Base16Alphabet base16Alphabet = Base16Alphabet.getInstance();

	private final GqGroup encryptionGroup;
	private final ElGamalGenerator elGamalGenerator;

	public SetupComponentTallyDataPayloadGenerator(final GqGroup encryptionGroup) {
		this.encryptionGroup = encryptionGroup;
		this.elGamalGenerator = new ElGamalGenerator(encryptionGroup);
	}

	public SetupComponentTallyDataPayloadGenerator() {
		this(GroupTestData.getLargeGqGroup());
	}

	public SetupComponentTallyDataPayload generate() {
		final String electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final String verificationCardSetId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final int numberOfEligibleVoters = random.genRandomInteger(10) + 1;

		return generate(electionEventId, verificationCardSetId, numberOfEligibleVoters);
	}

	public SetupComponentTallyDataPayload generate(final String electionEventId, final String verificationCardSetId,
			final int numberOfEligibleVoters) {
		final ImmutableList<String> verificationCardIds = Stream.generate(() -> random.genRandomString(ID_LENGTH, base16Alphabet))
				.limit(numberOfEligibleVoters)
				.collect(toImmutableList());
		return generate(electionEventId, verificationCardSetId, verificationCardIds);
	}

	public SetupComponentTallyDataPayload generate(final String electionEventId, final String verificationCardSetId,
			final ImmutableList<String> verificationCardIds) {
		final String ballotBoxAlias = random.genRandomString(ID_LENGTH, base16Alphabet);

		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> verificationCardPublicKeys = verificationCardIds.stream()
				.map(verificationCardId -> elGamalGenerator.genRandomPublicKey(1))
				.collect(GroupVector.toGroupVector());

		final SetupComponentTallyDataPayload setupComponentVerificationDataPayload = new SetupComponentTallyDataPayload(encryptionGroup,
				electionEventId, verificationCardSetId, verificationCardIds, ballotBoxAlias, verificationCardPublicKeys);

		final ImmutableByteArray payloadHash = hash.recursiveHash(setupComponentVerificationDataPayload);
		final CryptoPrimitivesSignature signature = new CryptoPrimitivesSignature(payloadHash);
		setupComponentVerificationDataPayload.setSignature(signature);

		return setupComponentVerificationDataPayload;
	}
}
