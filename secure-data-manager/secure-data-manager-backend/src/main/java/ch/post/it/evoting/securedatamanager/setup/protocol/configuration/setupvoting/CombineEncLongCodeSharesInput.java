/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPrivateKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;

/**
 * Regroups the inputs needed by the CombineEncLongCodeShares algorithm.
 *
 * <ul>
 *    <li>sk<sub>setup</sub>, the setup secret key. Non-null.</li>
 *    <li>C<sub>expPCC</sub>, the vectors of exponentiated, encrypted, hashed partial Choice Return Codes. Non-null.</li>
 *    <li>C<sub>expCK</sub>, the vectors of exponentiated, encrypted, hashed Confirmation Keys. Non-null.</li>
 * </ul>
 */
public record CombineEncLongCodeSharesInput(
		ElGamalMultiRecipientPrivateKey setupSecretKey,
		GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> exponentiatedEncryptedHashedPartialChoiceReturnCodesVectors,
		GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> exponentiatedEncryptedHashedConfirmationKeysVectors) {

	public CombineEncLongCodeSharesInput {
		checkNotNull(setupSecretKey);
		checkNotNull(exponentiatedEncryptedHashedPartialChoiceReturnCodesVectors);
		checkNotNull(exponentiatedEncryptedHashedConfirmationKeysVectors);

		// Cross-group checks.
		checkArgument(exponentiatedEncryptedHashedPartialChoiceReturnCodesVectors.getGroup().equals(
						exponentiatedEncryptedHashedConfirmationKeysVectors.getGroup()),
				"All input elements must have the same encryption group.");
		checkArgument(setupSecretKey.getGroup().hasSameOrderAs(exponentiatedEncryptedHashedPartialChoiceReturnCodesVectors.getGroup()),
				"The input's ZqGroup must have the same order as the input's encryption group.");

		// Size checks.
		checkArgument(setupSecretKey.size() <= MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS,
				"The size of the setup secret key must be smaller or equal to the maximum supported number of voting options.");
		checkArgument(exponentiatedEncryptedHashedPartialChoiceReturnCodesVectors.getElementSize() ==
						exponentiatedEncryptedHashedConfirmationKeysVectors.getElementSize(),
				"All input elements must have the same size.");
		checkArgument(!exponentiatedEncryptedHashedPartialChoiceReturnCodesVectors.isEmpty()
						&& exponentiatedEncryptedHashedPartialChoiceReturnCodesVectors.getElementSize() > 0,
				"All input elements must be non-empty.");
		checkArgument(exponentiatedEncryptedHashedPartialChoiceReturnCodesVectors.size() ==
						exponentiatedEncryptedHashedConfirmationKeysVectors.size(),
				"The size of the control component's vectors must all be equal.");
		checkArgument(exponentiatedEncryptedHashedPartialChoiceReturnCodesVectors.size() == ControlComponentNode.numberOfIds(),
				"There must be exactly %s control component's vectors.", ControlComponentNode.numberOfIds());

		checkArgument(exponentiatedEncryptedHashedPartialChoiceReturnCodesVectors.getFirst().getElementSize() <= setupSecretKey.size(),
				"The size of each exponentiated, encrypted, hashed partial Choice Return Codes must be smaller or equal to the size of the setup secret key. [n: %s, n_max: %s]",
				exponentiatedEncryptedHashedPartialChoiceReturnCodesVectors.getFirst().getElementSize(), setupSecretKey.size());

		checkArgument(exponentiatedEncryptedHashedConfirmationKeysVectors.getFirst().getElementSize() == 1,
				"Each ciphertext of the exponentiated, encrypted, hashed Confirmation Keys must have 1 gamma element and 1 phi element.");
	}
}
