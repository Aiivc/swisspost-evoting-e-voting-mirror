/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.sdmsetup.configuration.setupvoting;

import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_NUMBER_OF_VOTING_OPTIONS;
import static com.google.common.base.Preconditions.checkNotNull;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;

/**
 * Implements the GenSetupEncryptionKeys algorithm.
 */
@Service
public class GenSetupEncryptionKeysAlgorithm {

	private static final int OMEGA = MAXIMUM_NUMBER_OF_VOTING_OPTIONS;

	private final Random random;

	public GenSetupEncryptionKeysAlgorithm(final Random random) {
		this.random = random;
	}

	/**
	 * Generates a key pair to encrypt the partial Choice Return Codes pCC<sub>id</sub> during the configuration phase.
	 *
	 * @param group the {@link GqGroup}. Non-null.
	 * @return the generated key pair in a {@link ElGamalMultiRecipientKeyPair}.
	 * @throws NullPointerException if the group parameter is null.
	 */
	@SuppressWarnings("java:S117")
	public ElGamalMultiRecipientKeyPair genSetupEncryptionKeys(final GqGroup group) {
		checkNotNull(group);

		return ElGamalMultiRecipientKeyPair.genKeyPair(group, OMEGA, random);
	}

}
