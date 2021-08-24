/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import java.io.Serializable;
import java.math.BigInteger;

import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Table;

import org.springframework.data.domain.Persistable;

/**
 * The Class Representation .
 */
@Entity
@Table(name = "ovc_representation")
public class Representation implements Serializable, Persistable<RepresentationPK> {

	/**
	 *
	 */
	private static final long serialVersionUID = 8736906230596968710L;

	/**
	 * The primary key.
	 */
	@EmbeddedId
	private final RepresentationPK primaryKey = new RepresentationPK();

	public Representation() {

	}

	public Representation(BigInteger id, String encryptionParametersId) {
		this.primaryKey.setId(id);
		this.primaryKey.setEncryptionParametersId(encryptionParametersId);
	}

	public RepresentationPK getPrimaryKey() {
		return primaryKey;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((primaryKey == null) ? 0 : primaryKey.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		Representation other = (Representation) obj;
		if (primaryKey == null) {
			return other.primaryKey == null;
		} else {
			return primaryKey.equals(other.primaryKey);
		}
	}

	// prevent Spring Data doing a select-before-insert - this particular entity is never updated
	@Override
	public boolean isNew() {
		return true;
	}

	@Override
	public RepresentationPK getId() {
		return primaryKey;
	}
}
