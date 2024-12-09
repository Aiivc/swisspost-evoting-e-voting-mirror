/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.disputeresolver.protocol;

import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;

/**
 * Regroups the context needed by the SendVoteAgreement algorithm.
 *
 * <ul>
 *     <li>(p, q, g), the encryption group. Not null.</li>
 *     <li>ee, the election event id. Not null and a valid UUID.</li>
 *     <li>vcs, the verification card set id. Not null and a valid UUID.</li>
 *     <li>vc<sub>id</sub>, the verification card id. Not null and a valid UUID.</li>
 *     <li>pTable, the primes mapping table of size n. Not null.</li>
 *     <li>EL<sub>pk</sub>, the election public key. Not null.</li>
 *     <li>pk<sub>CCR</sub>, the Choice Return Codes encryption public keys. Not null.</li>
 *     <li>(pk<sub>CCR_1</sub>, pk<sub>CCR_2</sub>, pk<sub>CCR_3</sub>, pk<sub>CCR_4</sub>), the CCR's Choice Return Codes encryption keys. Not null.</li>
 * </ul>
 */
public class SendVoteAgreementContext {

	private final GqGroup encryptionGroup;
	private final String electionEventId;
	private final String verificationCardSetId;
	private final String verificationCardId;
	private final PrimesMappingTable primesMappingTable;
	private final ElGamalMultiRecipientPublicKey electionPublicKey;
	private final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey;
	private final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccrChoiceReturnCodesEncryptionKeys;

	private SendVoteAgreementContext(final GqGroup encryptionGroup, final String electionEventId, final String verificationCardSetId,
			final String verificationCardId, final PrimesMappingTable primesMappingTable, final ElGamalMultiRecipientPublicKey electionPublicKey,
			final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey,
			final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccrChoiceReturnCodesEncryptionKeys) {
		this.encryptionGroup = encryptionGroup;
		this.electionEventId = electionEventId;
		this.verificationCardSetId = verificationCardSetId;
		this.verificationCardId = verificationCardId;
		this.primesMappingTable = primesMappingTable;
		this.electionPublicKey = electionPublicKey;
		this.choiceReturnCodesEncryptionPublicKey = choiceReturnCodesEncryptionPublicKey;
		this.ccrChoiceReturnCodesEncryptionKeys = ccrChoiceReturnCodesEncryptionKeys;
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

	public String getVerificationCardId() {
		return verificationCardId;
	}

	public PrimesMappingTable getPrimesMappingTable() {
		return primesMappingTable;
	}

	public ElGamalMultiRecipientPublicKey getElectionPublicKey() {
		return electionPublicKey;
	}

	public ElGamalMultiRecipientPublicKey getChoiceReturnCodesEncryptionPublicKey() {
		return choiceReturnCodesEncryptionPublicKey;
	}

	public GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> getCcrChoiceReturnCodesEncryptionKeys() {
		return ccrChoiceReturnCodesEncryptionKeys;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final SendVoteAgreementContext that = (SendVoteAgreementContext) o;
		return Objects.equals(encryptionGroup, that.encryptionGroup) && Objects.equals(electionEventId, that.electionEventId)
				&& Objects.equals(verificationCardSetId, that.verificationCardSetId) && Objects.equals(verificationCardId,
				that.verificationCardId) && Objects.equals(primesMappingTable, that.primesMappingTable) && Objects.equals(
				electionPublicKey, that.electionPublicKey) && Objects.equals(choiceReturnCodesEncryptionPublicKey,
				that.choiceReturnCodesEncryptionPublicKey) && Objects.equals(ccrChoiceReturnCodesEncryptionKeys,
				that.ccrChoiceReturnCodesEncryptionKeys);
	}

	@Override
	public int hashCode() {
		return Objects.hash(encryptionGroup, electionEventId, verificationCardSetId, verificationCardId, primesMappingTable, electionPublicKey,
				choiceReturnCodesEncryptionPublicKey, ccrChoiceReturnCodesEncryptionKeys);
	}

	public static class Builder {

		private GqGroup encryptionGroup;
		private String electionEventId;
		private String verificationCardSetId;
		private String verificationCardId;
		private PrimesMappingTable primesMappingTable;
		private ElGamalMultiRecipientPublicKey electionPublicKey;
		private ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey;
		private GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccrChoiceReturnCodesEncryptionKeys;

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

		public Builder setVerificationCardId(final String verificationCardId) {
			this.verificationCardId = verificationCardId;
			return this;
		}

		public Builder setPrimesMappingTable(final PrimesMappingTable primesMappingTable) {
			this.primesMappingTable = primesMappingTable;
			return this;
		}

		public Builder setElectionPublicKey(final ElGamalMultiRecipientPublicKey electionPublicKey) {
			this.electionPublicKey = electionPublicKey;
			return this;
		}

		public Builder setChoiceReturnCodesEncryptionPublicKey(final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey) {
			this.choiceReturnCodesEncryptionPublicKey = choiceReturnCodesEncryptionPublicKey;
			return this;
		}

		public Builder setCcrChoiceReturnCodesEncryptionKeys(
				final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccrChoiceReturnCodesEncryptionKeys) {
			this.ccrChoiceReturnCodesEncryptionKeys = ccrChoiceReturnCodesEncryptionKeys;
			return this;
		}

		public SendVoteAgreementContext build() {
			checkNotNull(encryptionGroup);
			validateUUID(electionEventId);
			validateUUID(verificationCardSetId);
			validateUUID(verificationCardId);
			checkNotNull(primesMappingTable);
			checkNotNull(electionPublicKey);
			checkNotNull(choiceReturnCodesEncryptionPublicKey);
			checkNotNull(ccrChoiceReturnCodesEncryptionKeys);

			// Cross-group checks
			checkArgument(allEqual(Stream.of(encryptionGroup, primesMappingTable.getEncryptionGroup(), electionPublicKey.getGroup(),
							choiceReturnCodesEncryptionPublicKey.getGroup(), ccrChoiceReturnCodesEncryptionKeys.getGroup()), Function.identity()),
					"All inputs must have the same group.");

			// Size checks
			checkArgument(electionPublicKey.size() <= MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1,
					"The size of the election public key must be smaller or equal to the maximum supported number of write-ins + 1. [delta_max: %s, delta_sup: %s]",
					electionPublicKey.size(), MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1);
			checkArgument(choiceReturnCodesEncryptionPublicKey.size() <= MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS,
					"The size of the CCR encryption public key must be smaller or equal to the maximum supported number of selections. [psi_max: %s, psi_sup: %s]",
					choiceReturnCodesEncryptionPublicKey.size(), MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS);
			checkArgument(choiceReturnCodesEncryptionPublicKey.size() == ccrChoiceReturnCodesEncryptionKeys.getElementSize(),
					"The size of the CCR encryption public key must be equal to the size of each CCR's Choice Return Codes encryption key.");
			checkArgument(ccrChoiceReturnCodesEncryptionKeys.size() == ControlComponentNode.ids().size(),
					"There must be as many CCR's Choice Return Codes encryption keys as node ids.");

			return new SendVoteAgreementContext(encryptionGroup, electionEventId, verificationCardSetId, verificationCardId, primesMappingTable,
					electionPublicKey, choiceReturnCodesEncryptionPublicKey, ccrChoiceReturnCodesEncryptionKeys);
		}
	}

}
