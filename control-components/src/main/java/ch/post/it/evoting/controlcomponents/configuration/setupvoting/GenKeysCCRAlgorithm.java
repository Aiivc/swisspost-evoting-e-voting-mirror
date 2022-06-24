/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.VotingOptionsConstants.MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;

/**
 * Implements the GenKeysCCR<sub>j</sub> algorithm.
 */
@Service
public class GenKeysCCRAlgorithm {

	private static final int PHI = MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS;
	private final Random random;

	public GenKeysCCRAlgorithm(final Random random) {
		this.random = random;
	}

	/**
	 * Generates the CCR<sub>j</sub> Choice Return Codes encryption key pair and the CCR<sub>j</sub> Return Codes Generation secret key.
	 *
	 * @param encryptionGroup the GqGroup in which to generate the keys.
	 * @return the CCR<sub>j</sub> Choice Return Codes encryption key pair and the CCR<sub>j</sub> Return Codes Generation secret key as a
	 * {@link GenKeysCCROutput}.
	 * @throws NullPointerException if the provided GqGroup is null.
	 */
	@SuppressWarnings("java:S117")
	public GenKeysCCROutput genKeysCCR(final GqGroup encryptionGroup) {
		checkNotNull(encryptionGroup);

		// Variables.
		final BigInteger q = encryptionGroup.getQ();

		// Operation.
		final ElGamalMultiRecipientKeyPair keyPair = ElGamalMultiRecipientKeyPair.genKeyPair(encryptionGroup, PHI, random);
		final ZqElement k_prime_j = ZqElement.create(random.genRandomInteger(q), ZqGroup.sameOrderAs(encryptionGroup));

		// Output.
		return new GenKeysCCROutput(keyPair, k_prime_j);
	}

	/**
	 * Holds the output of the GenKeysCCR algorithm.
	 */
	public record GenKeysCCROutput(ElGamalMultiRecipientKeyPair ccrjChoiceReturnCodesEncryptionKeyPair,
								   ZqElement ccrjReturnCodesGenerationSecretKey) {

		public GenKeysCCROutput {

			checkNotNull(ccrjChoiceReturnCodesEncryptionKeyPair);
			checkNotNull(ccrjReturnCodesGenerationSecretKey);

			// Size check.
			checkArgument(ccrjChoiceReturnCodesEncryptionKeyPair.size() == PHI,
					"The ccrj Choice Return Codes encryption key pair must be of size phi. [phi: %s]", PHI);

			// Cross group check.
			checkArgument(ccrjChoiceReturnCodesEncryptionKeyPair.getGroup().hasSameOrderAs(ccrjReturnCodesGenerationSecretKey.getGroup()),
					"The ccrj Return Codes generation secret key must have the same order than the ccr Choice Return Codes encryption key pair.");

		}

	}

}
