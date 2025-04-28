/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.generators;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.hashing.HashFactory.createHash;
import static ch.post.it.evoting.cryptoprimitives.math.RandomFactory.createRandom;

import java.util.stream.Stream;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.domain.tally.disputeresolver.DisputeResolverConfirmedVotesPayload;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

public class DisputeResolverConfirmedVotesPayloadGenerator {

	private static final Hash hash = createHash();
	private static final Random random = createRandom();
	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();

	public DisputeResolverConfirmedVotesPayload generate() {
		final String electionEventId = uuidGenerator.generate();

		return generate(electionEventId);
	}

	public DisputeResolverConfirmedVotesPayload generate(final String electionEventId) {

		final int numberOfConfirmedVotes = random.genRandomInteger(10) + 1;
		final ImmutableList<String> confirmedVerificationCardIds = Stream.generate(uuidGenerator::generate)
				.limit(numberOfConfirmedVotes)
				.collect(toImmutableList());

		final DisputeResolverConfirmedVotesPayload disputeResolverConfirmedVotesPayload = new DisputeResolverConfirmedVotesPayload(
				electionEventId, confirmedVerificationCardIds);

		final ImmutableByteArray payloadHash = hash.recursiveHash(disputeResolverConfirmedVotesPayload);
		final CryptoPrimitivesSignature signature = new CryptoPrimitivesSignature(payloadHash);
		disputeResolverConfirmedVotesPayload.setSignature(signature);

		return disputeResolverConfirmedVotesPayload;
	}
}
