/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPrivateKey;

/**
 * Regroups the context values needed by the CombineEncLongCodeShares algorithm.
 *
 * <ul>
 * <li>vcs, the verification card set ID. Not null.</li>
 * <li>sk<sub>setup</sub>, the setup secret key. Not null.</li>
 * </ul>
 */
public class CombineEncLongCodeSharesContext {

	private final String electionEventID;
	private final String verificationCardSetID;
	private final ElGamalMultiRecipientPrivateKey setupSecretKey;

	private CombineEncLongCodeSharesContext(final String electionEventID, final String verificationCardSetID,
			final ElGamalMultiRecipientPrivateKey setupSecretKey) {
		this.electionEventID = electionEventID;
		this.verificationCardSetID = verificationCardSetID;
		this.setupSecretKey = setupSecretKey;
	}

	public String getElectionEventID() {
		return electionEventID;
	}

	public String getVerificationCardSetID() {
		return verificationCardSetID;
	}

	public ElGamalMultiRecipientPrivateKey getSetupSecretKey() {
		return setupSecretKey;
	}

	/**
	 * Builder performing input validations before constructing a {@link CombineEncLongCodeSharesContext}.
	 */
	public static class Builder {
		private String electionEventID;
		private String verificationCardSetID;
		private ElGamalMultiRecipientPrivateKey setupSecretKey;

		public Builder electionEventID(final String electionEventID) {
			this.electionEventID = electionEventID;
			return this;
		}

		public Builder verificationCardSetID(final String verificationCardSetID) {
			this.verificationCardSetID = verificationCardSetID;
			return this;
		}

		public Builder setupSecretKey(final ElGamalMultiRecipientPrivateKey setupSecretKey) {
			this.setupSecretKey = setupSecretKey;
			return this;
		}

		/**
		 * Creates the CombineEncLongCodeSharesContext. All fields must have been set and be non-null.
		 *
		 * @return a new CombineEncLongCodeSharesContext.
		 * @throws NullPointerException      if any of the fields is null.
		 * @throws FailedValidationException if {@code electionEventID} or {@code verificationCardSetID} have invalid UUID.
		 */
		public CombineEncLongCodeSharesContext build() {

			checkNotNull(electionEventID, "The Election Event ID must not be null.");
			checkNotNull(verificationCardSetID, "The VerificationCard Set ID must not be null.");
			checkNotNull(setupSecretKey, "The Setup Secret Key must not be null.");

			UUIDValidations.validateUUID(electionEventID);
			UUIDValidations.validateUUID(verificationCardSetID);

			return new CombineEncLongCodeSharesContext(electionEventID, verificationCardSetID, setupSecretKey);
		}
	}
}
