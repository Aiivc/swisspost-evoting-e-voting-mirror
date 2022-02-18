/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.returncodes.domain;

import java.util.List;

import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.IdClass;
import javax.persistence.Table;
import javax.persistence.Version;

@Entity
@Table(name = "CC_ALLOW_LIST")
@IdClass(AllowListEntityPrimaryKey.class)
public class AllowListEntity {

	@Id
	@Column(name = "ELECTION_EVENT_ID")
	String electionEventID;

	@Id
	@Column(name = "VERIFICATION_CARD_SET_ID")
	String verificationCardSetID;

	@Convert(converter = AllowListConverter.class)
	@Column(name = "ALLOW_LIST_JSON")
	private List<String> allowList;

	@Version
	@Column(name = "CHANGECONTROLID")
	private Integer version;

	public AllowListEntity() {

	}

	public AllowListEntity(final String electionEventID, final String verificationCardSetID, final List<String> allowList) {
		this.electionEventID = electionEventID;
		this.verificationCardSetID = verificationCardSetID;
		this.allowList = allowList;
	}

	public List<String> getAllowList() {
		return allowList;
	}

	public void setAllowList(final List<String> allowList) {
		this.allowList = allowList;
	}
}
