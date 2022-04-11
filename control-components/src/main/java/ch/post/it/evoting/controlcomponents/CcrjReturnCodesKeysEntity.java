/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents;

import static com.google.common.base.Preconditions.checkNotNull;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

@Entity
@Table(name = "CCR_RETURN_CODES_KEYS")
public class CcrjReturnCodesKeysEntity {

	@Id
	private String electionEventId;

	@Version
	@Column(name = "CHANGE_CONTROL_ID")
	private Integer changeControlId;

	private byte[] ccrjReturnCodesGenerationSecretKey;

	private byte[] ccrjChoiceReturnCodesEncryptionKeyPair;

	public CcrjReturnCodesKeysEntity() {
		// Needed by the repository.
	}

	public CcrjReturnCodesKeysEntity(
			final String electionEventId,
			final byte[] ccrjReturnCodesGenerationSecretKey,
			final byte[] ccrjChoiceReturnCodesEncryptionKeyPair) {
		this.electionEventId = checkNotNull(electionEventId);
		this.ccrjReturnCodesGenerationSecretKey = checkNotNull(ccrjReturnCodesGenerationSecretKey);
		this.ccrjChoiceReturnCodesEncryptionKeyPair = checkNotNull(ccrjChoiceReturnCodesEncryptionKeyPair);
	}

	public byte[] getCcrjReturnCodesGenerationSecretKey() {
		return ccrjReturnCodesGenerationSecretKey;
	}

	public byte[] getCcrjChoiceReturnCodesEncryptionKeyPair() {
		return ccrjChoiceReturnCodesEncryptionKeyPair;
	}
}
