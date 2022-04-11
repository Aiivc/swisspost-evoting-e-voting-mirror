/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;

/**
 * Regroups the output values returned by the CombineEncLongCodeShares algorithm.
 *
 * <ul>
 *     <li>c<sub>pC</sub>, The Vector of encrypted pre-Choice Return Codes.</li>
 *     <li>p<sub>VCC</sub>, The Vector of pre-Vote Cast Return Codes.</li>
 *     <li>L<sub>lVCC</sub>, The Vector of Long Vote Cast Return Codes.</li>
 * </ul>
 */
public class CombineEncLongCodeSharesOutput {

	private final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedPreChoiceReturnCodesVector;
	private final GroupVector<GqElement, GqGroup> preVoteCastReturnCodesVector;
	private final List<String> longVoteCastReturnCodesVector;

	public CombineEncLongCodeSharesOutput(final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedPreChoiceReturnCodesVector,
			final GroupVector<GqElement, GqGroup> preVoteCastReturnCodesVector,
			final List<String> longVoteCastReturnCodesVector) {

		this.encryptedPreChoiceReturnCodesVector = encryptedPreChoiceReturnCodesVector;
		this.preVoteCastReturnCodesVector = preVoteCastReturnCodesVector;
		this.longVoteCastReturnCodesVector = longVoteCastReturnCodesVector;
	}

	public GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> getEncryptedPreChoiceReturnCodesVector() {
		return encryptedPreChoiceReturnCodesVector;
	}

	public List<GqElement> getPreVoteCastReturnCodesVector() {
		return preVoteCastReturnCodesVector;
	}

	public List<String> getLongVoteCastReturnCodesVector() {
		return longVoteCastReturnCodesVector;
	}

	public static class Builder {
		private GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedPreChoiceReturnCodesVector;
		private GroupVector<GqElement, GqGroup> preVoteCastReturnCodesVector;
		private List<String> longVoteCastReturnCodesVector;

		public Builder encryptedPreChoiceReturnCodesVector(
				final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedPreChoiceReturnCodesVector) {
			this.encryptedPreChoiceReturnCodesVector = encryptedPreChoiceReturnCodesVector;
			return this;
		}

		public Builder preVoteCastReturnCodesVector(final GroupVector<GqElement, GqGroup> preVoteCastReturnCodesVector) {
			this.preVoteCastReturnCodesVector = preVoteCastReturnCodesVector;
			return this;
		}

		public Builder longVoteCastReturnCodesVector(final List<String> longVoteCastReturnCodesVector) {
			this.longVoteCastReturnCodesVector = longVoteCastReturnCodesVector;
			return this;
		}

		/**
		 * Creates the CombineEncLongCodeSharesOutput. All fields must have been set and be non-null.
		 *
		 * @return a new CombineEncLongCodeSharesOutput.
		 * @throws NullPointerException     if any of the fields is null.
		 * @throws IllegalArgumentException if
		 *                                  <ul>
		 *                                      <li>All lists/vectors do not have the exactly same size.</li>
		 *                                      <li>The vector of exponentiated, encrypted, hashed partial Choice Return Codes and the
		 *                                      vector of exponentiated, encrypted, hashed Confirmation Keys do not have the same group order.</li>
		 *                                  </ul>
		 */
		public CombineEncLongCodeSharesOutput build() {

			checkNotNull(encryptedPreChoiceReturnCodesVector, "The Vector of Encrypted Pre-Choice Return Codes must not be null.");
			checkNotNull(preVoteCastReturnCodesVector, "The Vector of Pre-Vote Cast Return Codes must not be null.");
			checkNotNull(longVoteCastReturnCodesVector, "The Vector of Long Vote Cast Return Codes must not be null.");

			// Size checks.

			checkArgument(!encryptedPreChoiceReturnCodesVector.isEmpty(),
					"The Vector of encrypted Pre-Choice Return Codes must have more than zero elements.");

			final int N_E = encryptedPreChoiceReturnCodesVector.size();

			checkArgument(preVoteCastReturnCodesVector.size() == N_E,
					"The Vector of pre-Vote Cast Return Codes is of incorrect size [size: expected: %s, actual: %s].",
					N_E, preVoteCastReturnCodesVector.size());

			checkArgument(longVoteCastReturnCodesVector.size() == N_E,
					"The Vector of long Vote Cast Return Codes is of incorrect size [size: expected: %s, actual: %s].",
					N_E, longVoteCastReturnCodesVector.size());

			// Cross group checks.
			checkArgument(preVoteCastReturnCodesVector.getGroup().equals(encryptedPreChoiceReturnCodesVector.getGroup()),
					"The Vector of Encrypted Pre-Choice Return Codes and the Vector of Pre-Vote Cast Return Codes do not have the same group order.");

			return new CombineEncLongCodeSharesOutput(encryptedPreChoiceReturnCodesVector, preVoteCastReturnCodesVector,
					longVoteCastReturnCodesVector);
		}
	}
}
