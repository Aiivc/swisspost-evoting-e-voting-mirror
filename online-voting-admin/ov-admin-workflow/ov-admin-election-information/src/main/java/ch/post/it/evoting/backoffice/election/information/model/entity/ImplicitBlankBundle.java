/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Embeddable;

/**
 * The Class ImplicitBlankBundle.
 */
@Embeddable
public class ImplicitBlankBundle implements Serializable {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = 702466702188500027L;

	/**
	 * The implicit blank id.
	 */
	@Column(name = "implicit_blank_id", nullable = true)
	private String implicitBlankId;

	/**
	 * The implicit blank.
	 */
	@Column(name = "implicit_blank", nullable = true)
	private Integer implicitBlank;

	/**
	 * The implicit blank text.
	 */
	@Column(name = "implicit_blank_text", nullable = true)
	private String implicitBlankText;

	/**
	 * Gets the implicit blank id.
	 *
	 * @return the implicitBlankId
	 */
	public String getImplicitBlankId() {
		return implicitBlankId;
	}

	/**
	 * Sets the implicit blank id.
	 *
	 * @param implicitBlankId the implicitBlankId to set
	 */
	public void setImplicitBlankId(final String implicitBlankId) {
		this.implicitBlankId = implicitBlankId;
	}

	/**
	 * Checks for implicit blank.
	 *
	 * @return true, if successful
	 */
	public boolean hasImplicitBlank() {
		return implicitBlank != null && implicitBlank.equals(1);
	}

	/**
	 * Sets the implicit blank.
	 *
	 * @param implicitBlank the new implicit blank
	 */
	public void setImplicitBlank(final Boolean implicitBlank) {
		this.implicitBlank = implicitBlank != null && implicitBlank ? Integer.valueOf(1) : Integer.valueOf(0);
	}

	/**
	 * Gets the implicit blank text.
	 *
	 * @return the implicitBlankText
	 */
	public String getImplicitBlankText() {
		return implicitBlankText;
	}

	/**
	 * Sets the implicit blank text.
	 *
	 * @param implicitBlankText the implicitBlankText to set
	 */
	public void setImplicitBlankText(final String implicitBlankText) {
		this.implicitBlankText = implicitBlankText;
	}

	/**
	 * Hash code.
	 *
	 * @return the int
	 * @see java.lang.Object#hashCode()
	 */
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((implicitBlankId == null) ? 0 : implicitBlankId.hashCode());
		return result;
	}

	/**
	 * Equals.
	 *
	 * @param obj the obj
	 * @return true, if successful
	 * @see java.lang.Object#equals(java.lang.Object)
	 */
	@Override
	public boolean equals(final Object obj) {
		boolean equals = true;

		if (this == obj) {
			equals = true;
		} else if (implicitBlankId == null || obj == null || getClass() != obj.getClass()) {
			equals = false;
		} else {
			final ImplicitBlankBundle other = (ImplicitBlankBundle) obj;

			if (!implicitBlankId.equals(other.implicitBlankId)) {
				equals = false;
			}
		}

		return equals;
	}

}
