/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

@Entity
@Table(name = "RETURN_CODES_MAPPING_TABLE")
public class ReturnCodesMappingTableEntity {

	@Id
	private String verificationCardSetId;

	private String electionEventId;

	private byte[] mappingTable;

	@Version
	private Integer changeControlId;

	public String getVerificationCardSetId() {
		return verificationCardSetId;
	}

	public void setVerificationCardSetId(final String verificationCardSetId) {
		this.verificationCardSetId = verificationCardSetId;
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public void setElectionEventId(final String electionEventId) {
		this.electionEventId = electionEventId;
	}

	public byte[] getMappingTable() {
		return mappingTable;
	}

	public void setMappingTable(final byte[] mappingTable) {
		this.mappingTable = mappingTable;
	}

	public Integer getChangeControlId() {
		return changeControlId;
	}

	public void setChangeControlId(final Integer changeControlId) {
		this.changeControlId = changeControlId;
	}
}
