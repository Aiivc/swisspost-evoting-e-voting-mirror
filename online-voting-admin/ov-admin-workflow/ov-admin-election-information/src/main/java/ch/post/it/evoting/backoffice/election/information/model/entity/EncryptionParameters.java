/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

/**
 * The Class EncryptionParameters.
 */
@Entity
@Table(name = "ovc_encryption_parameters")
public class EncryptionParameters implements Serializable {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = 1552378944900454258L;

	/**
	 * The Constant LEN_32.
	 */
	private static final int LEN_32 = 32;

	/**
	 * The id.
	 */
	@Id
	@Column(name = "id", length = LEN_32)
	private String id;

	/**
	 * The encryption parameter p.
	 */
	@Column(name = "encryption_parameter_p")
	private String encryptionParameterP;

	/**
	 * The encryption parameter q.
	 */
	@Column(name = "encryption_parameter_q")
	private String encryptionParameterQ;

	/**
	 * The encryption parameter g.
	 */
	@Column(name = "encryption_parameter_g")
	private String encryptionParameterG;

	/**
	 * The file with the representations
	 */
	@Column(name = "representations_file")
	private byte[] representationsFile;

	/**
	 * The p7 signature of the representations file
	 */
	@Column(name = "representations_signature_file")
	private byte[] representationsSignatureFile;

	/**
	 * The .sign file with the encryption parameters
	 */
	@Column(name = "encryption_parameters_file")
	private byte[] encryptionParametersFile;

	public EncryptionParameters() {

	}

	public EncryptionParameters(final String p, final String q, final String g, final byte[] representationsFile, final byte[] representationsSignatureFile,
			final byte[] encryptionParametersFile) {
		encryptionParameterP = p;
		encryptionParameterQ = q;
		encryptionParameterG = g;

		this.representationsFile = representationsFile;
		this.representationsSignatureFile = representationsSignatureFile;
		this.encryptionParametersFile = encryptionParametersFile;
	}

	/**
	 * Gets the encryption parameter p.
	 *
	 * @return the encryptionParameterP
	 */
	public String getEncryptionParameterP() {
		return encryptionParameterP;
	}

	/**
	 * Sets the encryption parameter p.
	 *
	 * @param encryptionParameterP the encryptionParameterP to set
	 */
	public void setEncryptionParameterP(final String encryptionParameterP) {
		this.encryptionParameterP = encryptionParameterP;
	}

	/**
	 * Gets the encryption parameter q.
	 *
	 * @return the encryptionParameterQ
	 */
	public String getEncryptionParameterQ() {
		return encryptionParameterQ;
	}

	/**
	 * Sets the encryption parameter q.
	 *
	 * @param encryptionParameterQ the encryptionParameterQ to set
	 */
	public void setEncryptionParameterQ(final String encryptionParameterQ) {
		this.encryptionParameterQ = encryptionParameterQ;
	}

	/**
	 * Gets the encryption parameter g.
	 *
	 * @return the encryptionParameterG
	 */
	public String getEncryptionParameterG() {
		return encryptionParameterG;
	}

	/**
	 * Sets the encryption parameter g.
	 *
	 * @param encryptionParameterG the encryptionParameterG to set
	 */
	public void setEncryptionParameterG(final String encryptionParameterG) {
		this.encryptionParameterG = encryptionParameterG;
	}

	/**
	 * Gets the id.
	 *
	 * @return the id
	 */
	public String getId() {
		return id;
	}

	/**
	 * Sets the encryption parameter id.
	 *
	 * @param id the id to set
	 */
	public void setId(final String id) {
		this.id = id;
	}

	public byte[] getRepresentationsFile() {
		return representationsFile;
	}

	public void setRepresentationsFile(final byte[] representationsFile) {
		this.representationsFile = representationsFile;
	}

	public byte[] getRepresentationsSignatureFile() {
		return representationsSignatureFile;
	}

	public void setRepresentationsSignatureFile(final byte[] representationsSignatureFile) {
		this.representationsSignatureFile = representationsSignatureFile;
	}

	public byte[] getEncryptionParametersFile() {
		return encryptionParametersFile;
	}

	public void setEncryptionParametersFile(final byte[] encryptionParametersFile) {
		this.encryptionParametersFile = encryptionParametersFile;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((encryptionParameterG == null) ? 0 : encryptionParameterG.hashCode());
		result = prime * result + ((encryptionParameterP == null) ? 0 : encryptionParameterP.hashCode());
		result = prime * result + ((encryptionParameterQ == null) ? 0 : encryptionParameterQ.hashCode());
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
		final EncryptionParameters other = (EncryptionParameters) obj;
		if (encryptionParameterG == null) {
			if (other.encryptionParameterG != null) {
				return false;
			}
		} else if (!encryptionParameterG.equals(other.encryptionParameterG)) {
			return false;
		}
		if (encryptionParameterP == null) {
			if (other.encryptionParameterP != null) {
				return false;
			}
		} else if (!encryptionParameterP.equals(other.encryptionParameterP)) {
			return false;
		}
		if (encryptionParameterQ == null) {
			return other.encryptionParameterQ == null;
		} else {
			return encryptionParameterQ.equals(other.encryptionParameterQ);
		}
	}

}
