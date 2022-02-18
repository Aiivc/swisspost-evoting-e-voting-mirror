/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.resource;

import ch.post.it.evoting.backoffice.election.information.model.entity.Status;

/**
 * The Class BallotBoxExportResource.
 */
public class BallotBoxExportResource implements Comparable<BallotBoxExportResource> {

	/**
	 * The ballot box id.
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
	 * The election event.
	 */
	private ResourceId electionEvent;

	/**
	 * The ballot.
	 */
	private ResourceId ballot;

	/**
	 * The electoral authority.
	 */
	private ResourceId electoralAuthority;

	/**
	 * The test.
	 */
	private String test;

	/**
	 * The status.
	 */
	private Status status;

	/**
	 * The grace period
	 */
	private String gracePeriod;

	/**
	 * Gets the id.
	 *
	 * @return Returns the id.
	 */
	public String getId() {
		return id;
	}

	/**
	 * Sets the id.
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
	 * Gets the election event.
	 *
	 * @return the election event
	 */
	public ResourceId getElectionEvent() {
		if (electionEvent == null) {
			electionEvent = new ResourceId();
		}
		return electionEvent;
	}

	/**
	 * Gets the ballot.
	 *
	 * @return the ballot
	 */
	public ResourceId getBallot() {
		if (ballot == null) {
			ballot = new ResourceId();
		}
		return ballot;
	}

	/**
	 * Gets the electoral authority.
	 *
	 * @return the electoralAuthority
	 */
	public ResourceId getElectoralAuthority() {
		if (electoralAuthority == null) {
			electoralAuthority = new ResourceId();
		}
		return electoralAuthority;
	}

	/**
	 * Gets the test.
	 *
	 * @return the test
	 */
	public String getTest() {
		return test;
	}

	/**
	 * Sets the test.
	 *
	 * @param test the new test
	 */
	public void setTest(final String test) {
		this.test = test;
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
	public int compareTo(final BallotBoxExportResource other) {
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
			final BallotBoxExportResource other = (BallotBoxExportResource) obj;

			if (!id.equals(other.id)) {
				equals = false;
			}
		}

		return equals;
	}

	/**
	 * Gets The grace period.
	 *
	 * @return Value of The grace period.
	 */
	public String getGracePeriod() {
		return gracePeriod;
	}

	/**
	 * Sets new The grace period.
	 *
	 * @param gracePeriod New value of The grace period.
	 */
	public void setGracePeriod(final String gracePeriod) {
		this.gracePeriod = gracePeriod;
	}
}
