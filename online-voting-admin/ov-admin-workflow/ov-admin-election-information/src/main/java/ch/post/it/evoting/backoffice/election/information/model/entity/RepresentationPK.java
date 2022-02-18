/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import java.io.Serializable;
import java.math.BigInteger;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.persistence.Transient;

@Embeddable
public class RepresentationPK implements Serializable {

	private static final long serialVersionUID = -2232146012235253503L;

	/**
	 * The Constant LEN_32.
	 */
	@Transient
	private static final int LEN_32 = 32;

	/**
	 * The id.
	 */
	@Column(name = "id", length = LEN_32)
	private BigInteger id;

	/**
	 * The Encryption Parameters id.
	 */
	@Column(name = "encryption_parameters_id")
	private String encryptionParametersId;

	public RepresentationPK() {

	}

	public BigInteger getId() {
		return id;
	}

	public void setId(final BigInteger id) {
		this.id = id;
	}

	public String getEncryptionParametersId() {
		return encryptionParametersId;
	}

	public void setEncryptionParametersId(final String encryptionParametersId) {
		this.encryptionParametersId = encryptionParametersId;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((encryptionParametersId == null) ? 0 : encryptionParametersId.hashCode());
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		return result;
	}

	@Override
	public boolean equals(final Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		final RepresentationPK other = (RepresentationPK) obj;
		if (encryptionParametersId == null) {
			if (other.encryptionParametersId != null) {
				return false;
			}
		} else if (!encryptionParametersId.equals(other.encryptionParametersId)) {
			return false;
		}
		if (id == null) {
			return other.id == null;
		} else {
			return id.equals(other.id);
		}
	}

}
