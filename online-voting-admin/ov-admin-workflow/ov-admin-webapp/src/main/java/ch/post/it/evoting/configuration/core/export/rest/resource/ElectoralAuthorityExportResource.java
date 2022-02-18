/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.resource;

import java.util.List;

import ch.post.it.evoting.backoffice.election.information.model.entity.Status;

/**
 * The Class ElectoralAuthorityExportResource.
 */
public class ElectoralAuthorityExportResource implements Comparable<ElectoralAuthorityExportResource> {

	/**
	 * The electoral authority id.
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
	 * The minimum threshold.
	 */
	private String minimumThreshold;

	/**
	 * The election event.
	 */
	private ResourceId electionEvent;

	/**
	 * The electoral board.
	 */
	private List<String> electoralBoard;

	/**
	 * The MixDec keys.
	 */
	private String mixDecKey;

	/**
	 * The status.
	 */
	private Status status;

	/**
	 * Gets the electoral authority id.
	 *
	 * @return the electoralAuthorityId
	 */
	public String getId() {
		return id;
	}

	/**
	 * Sets the electoral authority id.
	 *
	 * @param electoralAuthorityId the electoralAuthorityId to set
	 */
	public void setId(final String electoralAuthorityId) {
		id = electoralAuthorityId;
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
	 * @return the default description
	 */
	public String getDefaultDescription() {
		return defaultDescription;
	}

	/**
	 * Sets the default description.
	 *
	 * @param defaultDescription the new default description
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
	 * Gets the electoral board.
	 *
	 * @return the electoralBoard
	 */
	public List<String> getElectoralBoard() {
		return electoralBoard;
	}

	/**
	 * Sets the electoral board.
	 *
	 * @param electoralBoard the electoralBoard to set
	 */
	public void setElectoralBoard(final List<String> electoralBoard) {
		this.electoralBoard = electoralBoard;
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
	public int compareTo(final ElectoralAuthorityExportResource other) {
		final String otherOrderInt = other.getDefaultTitle();
		final String thisOrderInt = getDefaultTitle();
		return thisOrderInt.compareTo(otherOrderInt);
	}

	/**
	 * Gets the minimum threshold.
	 *
	 * @return Returns the minimumThreshold.
	 */
	public String getMinimumThreshold() {
		return minimumThreshold;
	}

	/**
	 * Sets the minimum threshold.
	 *
	 * @param minimumThreshold The minimumThreshold to set.
	 */
	public void setMinimumThreshold(final String minimumThreshold) {
		this.minimumThreshold = minimumThreshold;
	}

	/**
	 * Gets the MixDec key.
	 *
	 * @return the MixDec key.
	 */
	public String getMixDecKey() {
		return mixDecKey;
	}

	/**
	 * Sets the MixDec key.
	 *
	 * @param mixDecKey The MixDec key to set.
	 */
	public void setMixDecKey(final String mixDecKey) {
		this.mixDecKey = mixDecKey;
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
			final ElectoralAuthorityExportResource other = (ElectoralAuthorityExportResource) obj;

			if (!id.equals(other.id)) {
				equals = false;
			}
		}

		return equals;
	}

}
