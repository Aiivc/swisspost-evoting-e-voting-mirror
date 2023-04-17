/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor;

import static com.google.common.base.Preconditions.checkNotNull;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.MapsId;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Version;

@Entity
@Table(name = "RETURN_CODES_MAPPING_TABLE")
public class ReturnCodesMappingTableEntity {

	@Id
	private String verificationCardSetId;

	@MapsId
	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "VERIFICATION_CARD_SET_ID", referencedColumnName = "VERIFICATION_CARD_SET_ID")
	private VerificationCardSetEntity verificationCardSetEntity;

	private byte[] returnCodesMappingTable;

	@Version
	private Integer changeControlId;

	public ReturnCodesMappingTableEntity() {
	}

	public ReturnCodesMappingTableEntity(final VerificationCardSetEntity verificationCardSetEntity, final byte[] returnCodesMappingTable) {
		this.verificationCardSetEntity = checkNotNull(verificationCardSetEntity);
		this.returnCodesMappingTable = checkNotNull(returnCodesMappingTable);
	}

	public String getVerificationCardSetId() {
		return verificationCardSetId;
	}

	public VerificationCardSetEntity getVerificationCardSetEntity() {
		return verificationCardSetEntity;
	}

	public byte[] getReturnCodesMappingTable() {
		return returnCodesMappingTable;
	}

}
