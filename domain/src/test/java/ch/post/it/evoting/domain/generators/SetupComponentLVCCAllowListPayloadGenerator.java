/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.generators;

import static ch.post.it.evoting.cryptoprimitives.hashing.HashFactory.createHash;
import static ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory.createBase64;
import static ch.post.it.evoting.cryptoprimitives.math.RandomFactory.createRandom;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base64;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.domain.configuration.setupvoting.SetupComponentLVCCAllowListPayload;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

public class SetupComponentLVCCAllowListPayloadGenerator {

	private static final Hash hash = createHash();
	private static final Random random = createRandom();
	private static final Base16Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static final Base64 base64 = createBase64();

	public SetupComponentLVCCAllowListPayload generate() {
		final String electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final String verificationCardSetId = random.genRandomString(ID_LENGTH, base16Alphabet);

		return generate(electionEventId, verificationCardSetId);
	}

	public SetupComponentLVCCAllowListPayload generate(final String electionEventId, final String verificationCardSetId) {
		final ImmutableList<String> longVoteCastReturnCodesAllowList = ImmutableList.of(
				base64.base64Encode(ImmutableByteArray.of((byte) 5)),
				base64.base64Encode(ImmutableByteArray.of((byte) 17))
		);

		final SetupComponentLVCCAllowListPayload setupComponentLVCCAllowListPayload = new SetupComponentLVCCAllowListPayload(electionEventId,
				verificationCardSetId, longVoteCastReturnCodesAllowList);

		final ImmutableByteArray payloadHash = hash.recursiveHash(setupComponentLVCCAllowListPayload);
		final CryptoPrimitivesSignature signature = new CryptoPrimitivesSignature(payloadHash);
		setupComponentLVCCAllowListPayload.setSignature(signature);

		return setupComponentLVCCAllowListPayload;
	}
}