/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents;

import static com.google.common.base.Preconditions.checkNotNull;

import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

@Entity
@Table(name = "ENCRYPTION_PARAMETERS")
public class EncryptionParametersEntity {

	@Id
	private String electionEventId;

	@Column(name = "ENCRYPTION_GROUP")
	@Convert(converter = EncryptionGroupConverter.class)
	private GqGroup encryptionGroup;

	@Version
	@Column(name = "CHANGE_CONTROL_ID")
	private Integer changeControlId;

	public EncryptionParametersEntity() {
	}

	public EncryptionParametersEntity(final String electionEventId, final GqGroup encryptionGroup) {
		this.electionEventId = checkNotNull(electionEventId);
		this.encryptionGroup = checkNotNull(encryptionGroup);
	}

	public GqGroup getEncryptionGroup() {
		return encryptionGroup;
	}
}
