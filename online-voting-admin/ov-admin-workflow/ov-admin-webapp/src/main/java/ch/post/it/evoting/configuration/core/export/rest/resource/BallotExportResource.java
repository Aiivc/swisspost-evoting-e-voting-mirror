/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.resource;

import java.util.List;

import ch.post.it.evoting.backoffice.election.information.model.entity.Status;

/**
 * The Class BallotExportResource.
 */
public class BallotExportResource implements Comparable<BallotExportResource> {

	/**
	 * The ballot id.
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
	 * The election event.
	 */
	private ResourceId electionEvent;

	/**
	 * The contests.
	 */
	private List<ContestExportResource> contests;

	/**
	 * The status.
	 */
	private Status status;

	/**
	 * Gets the id.
	 *
	 * @return the id
	 */
	public String getId() {
		return id;
	}

	/**
	 * Sets the id.
	 *
	 * @param ballotId the new id
	 */
	public void setId(final String ballotId) {
		id = ballotId;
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
	 * Gets the election event.
	 *
	 * @return the electionEvent
	 */
	public ResourceId getElectionEvent() {
		if (electionEvent == null) {
			electionEvent = new ResourceId();
		}
		return electionEvent;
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
	public void setStatus(Status status) {
		this.status = status;
	}

	/**
	 * Gets the contests.
	 *
	 * @return the contests
	 */
	public List<ContestExportResource> getContests() {
		return contests;
	}

	/**
	 * Sets the contests.
	 *
	 * @param contests the contests to set
	 */
	public void setContests(final List<ContestExportResource> contests) {
		this.contests = contests;
	}

	/**
	 * Compare to.
	 *
	 * @param other the other
	 * @return the int
	 * @see java.lang.Comparable#compareTo(java.lang.Object)
	 */
	@Override
	public int compareTo(final BallotExportResource other) {
		String otherOrderInt = other.getDefaultTitle();
		String thisOrderInt = getDefaultTitle();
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
		int prime = 31;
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
			BallotExportResource other = (BallotExportResource) obj;

			if (!id.equals(other.id)) {
				equals = false;
			}
		}

		return equals;
	}
}
