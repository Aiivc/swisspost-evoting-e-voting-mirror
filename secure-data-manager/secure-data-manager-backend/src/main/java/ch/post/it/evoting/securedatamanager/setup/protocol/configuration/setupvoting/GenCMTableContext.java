/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.OMEGA;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import com.google.common.base.Preconditions;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPrivateKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

/**
 * Regroups the context values needed by the GenCMTable algorithm.
 */
public class GenCMTableContext {

	private final GqGroup encryptionGroup;
	private final String electionEventId;
	private final String verificationCardSetId;
	private final ElGamalMultiRecipientPrivateKey setupSecretKey;
	private final List<String> correctnessInformation;

	private GenCMTableContext(final GqGroup encryptionGroup, final String electionEventId, final String verificationCardSetId,
			final ElGamalMultiRecipientPrivateKey setupSecretKey, final List<String> correctnessInformation) {
		this.encryptionGroup = encryptionGroup;
		this.electionEventId = electionEventId;
		this.verificationCardSetId = verificationCardSetId;
		this.setupSecretKey = setupSecretKey;
		this.correctnessInformation = correctnessInformation;
	}

	public GqGroup getEncryptionGroup() {
		return encryptionGroup;
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public String getVerificationCardSetId() {
		return verificationCardSetId;
	}

	public ElGamalMultiRecipientPrivateKey getSetupSecretKey() {
		return setupSecretKey;
	}

	public List<String> getCorrectnessInformation() {
		return List.copyOf(correctnessInformation);
	}

	public static class Builder {

		private GqGroup encryptionGroup;
		private String electionEventId;
		private String verificationCardSetId;
		private ElGamalMultiRecipientPrivateKey setupSecretKey;
		private List<String> correctnessInformation;

		public Builder setEncryptionGroup(final GqGroup encryptionGroup) {
			this.encryptionGroup = encryptionGroup;
			return this;
		}

		public Builder setElectionEventId(final String electionEventId) {
			this.electionEventId = electionEventId;
			return this;
		}

		public Builder setVerificationCardSetId(final String verificationCardSetId) {
			this.verificationCardSetId = verificationCardSetId;
			return this;
		}

		public Builder setSetupSecretKey(final ElGamalMultiRecipientPrivateKey setupSecretKey) {
			this.setupSecretKey = setupSecretKey;
			return this;
		}

		public Builder setCorrectnessInformation(final List<String> correctnessInformation) {
			this.correctnessInformation = correctnessInformation;
			return this;
		}

		/**
		 * Creates the GenCMTableContext. All fields must have been set and be non-null.
		 *
		 * @throws NullPointerException      if any of the fields is null or {@code correctnessInformation} contains any null.
		 * @throws IllegalArgumentException  if
		 *                                   <ul>
		 *                                       <li>The {@code encryptionGroup} and {@code setupSecretKey} do not have the same group order.</li>
		 *                                       <li>The {@code setupSecretKey} does not have omega elements.</li>
		 *                                       <li>The {@code correctnessInformation} is not in range [1, {@value ch.post.it.evoting.evotinglibraries.domain.common.Constants#OMEGA}].</li>
		 *                                   </ul>
		 * @throws FailedValidationException if the {@code electionEventId} or {@code verificationCardSetId} do not comply with the UUID format.
		 */
		public GenCMTableContext build() {
			checkNotNull(encryptionGroup);
			validateUUID(electionEventId);
			validateUUID(verificationCardSetId);
			checkNotNull(setupSecretKey);
			correctnessInformation = checkNotNull(correctnessInformation).stream()
					.map(Preconditions::checkNotNull)
					.toList();

			checkArgument(encryptionGroup.hasSameOrderAs(setupSecretKey.getGroup()),
					"The setup secret key must have the same group order than the encryption group.");

			checkArgument(setupSecretKey.size() <= OMEGA, "The setup secret key must have at most omega elements.");
			checkArgument(!correctnessInformation.isEmpty() && correctnessInformation.size() <= OMEGA,
					"The correctness information must be in range [1, %s]", OMEGA);

			return new GenCMTableContext(encryptionGroup, electionEventId, verificationCardSetId, setupSecretKey, correctnessInformation);
		}
	}
}
