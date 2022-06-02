/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.voting.confirmvote;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.MapsId;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Version;

import ch.post.it.evoting.controlcomponents.VerificationCardEntity;

@Entity
@Table(name = "LONG_VOTE_CAST_RETURN_CODES_SHARE")
public class LongVoteCastReturnCodesShareEntity {

	@Id
	private Long id;

	@OneToOne(fetch = FetchType.LAZY)
	@MapsId
	@JoinColumn(name = "VERIFICATION_CARD_FK_ID")
	private VerificationCardEntity verificationCardEntity;

	private byte[] longVoteCastReturnCodeShare;

	private byte[] voterVoteCastReturnCodeGenerationPublicKey;

	private byte[] exponentiationProof;

	@Version
	private Integer changeControlId;

	public LongVoteCastReturnCodesShareEntity(final VerificationCardEntity verificationCardEntity, final byte[] longVoteCastReturnCodeShare,
			final byte[] voterVoteCastReturnCodeGenerationPublicKey, final byte[] exponentiationProof) {
		this.verificationCardEntity = verificationCardEntity;
		this.longVoteCastReturnCodeShare = longVoteCastReturnCodeShare;
		this.voterVoteCastReturnCodeGenerationPublicKey = voterVoteCastReturnCodeGenerationPublicKey;
		this.exponentiationProof = exponentiationProof;
	}

	public LongVoteCastReturnCodesShareEntity() {

	}

	public VerificationCardEntity getVerificationCardEntity() {
		return verificationCardEntity;
	}

	public byte[] getLongVoteCastReturnCodeShare() {
		return longVoteCastReturnCodeShare;
	}

	public byte[] getVoterVoteCastReturnCodeGenerationPublicKey() {
		return voterVoteCastReturnCodeGenerationPublicKey;
	}

	public byte[] getExponentiationProof() {
		return exponentiationProof;
	}
}
