/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.resource;

import ch.post.it.evoting.backoffice.election.information.model.entity.Status;

/**
 * The Class ElectionEventExportResource.
 */
public class ElectionEventExportResource implements Comparable<ElectionEventExportResource> {

	/**
	 * The election event id.
	 */
	private String id;

	/**
	 * The default title.
	 */
	private String defaultTitle;

	/**
	 * The default description.
	 */
	private String defaultDescription;

	/**
	 * The alias.
	 */
	private String alias;

	/**
	 * The date from.
	 */
	private String dateFrom;

	/**
	 * The date to.
	 */
	private String dateTo;

	/**
	 * The grace period
	 */
	private String gracePeriod;

	/**
	 * The administration authority.
	 */
	private ResourceId administrationAuthority;

	/**
	 * The status.
	 */
	private Status status;

	/**
	 * The file with the representations b64 encoded
	 */
	private String representationsFile;

	/**
	 * The p7 signature of the representations file b64 encoded
	 */
	private String representationsSignatureFile;

	/**
	 * The .sign file with the encryption parameters b64 encoded
	 */
	private String encryptionParametersFile;

	/**
	 * Gets the Election Event id.
	 *
	 * @return Returns the id.
	 */
	public String getId() {
		return id;
	}

	/**
	 * Sets the Election Event id.
	 *
	 * @param id The id to set.
	 */
	public void setId(final String id) {
		this.id = id;
	}

	/**
	 * Gets the default title.
	 *
	 * @return the defaultTitle
	 */
	public String getDefaultTitle() {
		return defaultTitle;
	}

	/**
	 * Sets the default title.
	 *
	 * @param defaultTitle the defaultTitle to set
	 */
	public void setDefaultTitle(final String defaultTitle) {
		this.defaultTitle = defaultTitle;
	}

	/**
	 * Gets the default description.
	 *
	 * @return the defaultDescription
	 */
	public String getDefaultDescription() {
		return defaultDescription;
	}

	/**
	 * Sets the default description.
	 *
	 * @param defaultDescription the defaultDescription to set
	 */
	public void setDefaultDescription(final String defaultDescription) {
		this.defaultDescription = defaultDescription;
	}

	/**
	 * Gets the alias.
	 *
	 * @return the alias
	 */
	public String getAlias() {
		return alias;
	}

	/**
	 * Sets the alias.
	 *
	 * @param alias the alias to set
	 */
	public void setAlias(final String alias) {
		this.alias = alias;
	}

	/**
	 * Gets the date from.
	 *
	 * @return the dateFrom
	 */
	public String getDateFrom() {
		return dateFrom;
	}

	/**
	 * Sets the date from.
	 *
	 * @param dateFrom the dateFrom to set
	 */
	public void setDateFrom(final String dateFrom) {
		this.dateFrom = dateFrom;
	}

	/**
	 * Gets the date to.
	 *
	 * @return the dateTo
	 */
	public String getDateTo() {
		return dateTo;
	}

	/**
	 * Sets the date to.
	 *
	 * @param dateTo the dateTo to set
	 */
	public void setDateTo(final String dateTo) {
		this.dateTo = dateTo;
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
	 * Gets the administration authority.
	 *
	 * @return the administrationAuthority
	 */
	public ResourceId getAdministrationAuthority() {

		if (administrationAuthority == null) {
			administrationAuthority = new ResourceId();
		}

		return administrationAuthority;
	}

	/**
	 * Compare to.
	 *
	 * @param other the other
	 * @return the int
	 * @see java.lang.Comparable#compareTo(java.lang.Object)
	 */
	@Override
	public int compareTo(final ElectionEventExportResource other) {
		final String otherOrderInt = other.getDefaultTitle();
		final String thisOrderInt = getDefaultTitle();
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
		result = prime * result + ((id == null) ? 0 : id.hashCode());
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
		} else if (id == null || obj == null || getClass() != obj.getClass()) {
			equals = false;
		} else {
			final ElectionEventExportResource other = (ElectionEventExportResource) obj;

			if (!id.equals(other.id)) {
				equals = false;
			}
		}

		return equals;
	}

	/**
	 * Gets the grace period.
	 *
	 * @return Value of the grace period.
	 */
	public String getGracePeriod() {
		return gracePeriod;
	}

	/**
	 * Sets new the grace period.
	 *
	 * @param gracePeriod New value of the grace period.
	 */
	public void setGracePeriod(final String gracePeriod) {
		this.gracePeriod = gracePeriod;
	}

	public String getRepresentationsFile() {
		return representationsFile;
	}

	public void setRepresentationsFile(final String representationsFile) {
		this.representationsFile = representationsFile;
	}

	public String getRepresentationsSignatureFile() {
		return representationsSignatureFile;
	}

	public void setRepresentationsSignatureFile(final String representationsSignatureFile) {
		this.representationsSignatureFile = representationsSignatureFile;
	}

	public String getEncryptionParametersFile() {
		return encryptionParametersFile;
	}

	public void setEncryptionParametersFile(final String encryptionParametersFile) {
		this.encryptionParametersFile = encryptionParametersFile;
	}
}
