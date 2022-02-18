/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.resource.translation;

import java.util.HashMap;
import java.util.Map;

import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.export.rest.resource.ResourceId;

/**
 * The Class TranslationExportResource.
 */
public class TranslationExportResource implements Comparable<TranslationExportResource> {

	/**
	 * The texts.
	 */
	private final Map<String, FieldTranslationExportResource> texts = new HashMap<>();
	/**
	 * The ballot.
	 */
	private ResourceId ballot;
	/**
	 * The locale.
	 */
	private String locale;
	/**
	 * The status.
	 */
	private Status status;

	/**
	 * Gets the locale.
	 *
	 * @return the locale
	 */
	public String getLocale() {
		return locale;
	}

	/**
	 * Sets the locale.
	 *
	 * @param locale the locale to set
	 */
	public void setLocale(final String locale) {
		this.locale = locale;
	}

	/**
	 * Gets the texts.
	 *
	 * @return Returns the texts.
	 */
	public Map<String, FieldTranslationExportResource> getTexts() {
		return texts;
	}

	/**
	 * Gets the ballot.
	 *
	 * @return Returns the ballot.
	 */
	public ResourceId getBallot() {
		if (ballot == null) {
			ballot = new ResourceId();
		}
		return ballot;
	}

	/**
	 * Gets the status
	 *
	 * @return the status
	 */
	public Status getStatus() {
		return status;
	}

	/**
	 * Sets the status
	 *
	 * @param status the status to set
	 */
	public void setStatus(final Status status) {
		this.status = status;
	}

	/**
	 * Compare to.
	 *
	 * @param other the other
	 * @return the int
	 * @see java.lang.Comparable#compareTo(java.lang.Object)
	 */
	@Override
	public int compareTo(final TranslationExportResource other) {
		final String otherOrderInt = other.getBallot().getId();
		final String thisOrderInt = getBallot().getId();
		return thisOrderInt.compareTo(otherOrderInt);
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
		result = prime * result + ((ballot.getId() == null) ? 0 : ballot.getId().hashCode());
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
		} else if (obj == null || getClass() != obj.getClass()) {
			equals = false;
		} else {
			final TranslationExportResource other = (TranslationExportResource) obj;
			if (ballot.getId() == null) {
				if (other.ballot.getId() != null) {
					equals = false;
				}
			} else if (!ballot.getId().equals(other.ballot.getId())) {
				equals = false;
			}

		}
		return equals;
	}
}
