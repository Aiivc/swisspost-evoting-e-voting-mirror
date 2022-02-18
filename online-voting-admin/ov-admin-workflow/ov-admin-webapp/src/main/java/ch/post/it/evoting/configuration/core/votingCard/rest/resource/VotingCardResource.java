/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCard.rest.resource;

/**
 * The Class VotingCardResource.
 */
public class VotingCardResource {

	/**
	 * The resource id.
	 */
	private String resourceId;

	/**
	 * The election event id.
	 */
	private String electionEventId;

	/**
	 * The voting card set id.
	 */
	private String votingCardSetId;

	/**
	 * The status.
	 */
	private String status;

	/**
	 * The status details.
	 */
	private String statusDetails;

	/**
	 * Gets the resource id.
	 *
	 * @return Returns the resourceId.
	 */
	public String getResourceId() {
		return resourceId;
	}

	/**
	 * Sets the resource id.
	 *
	 * @param resourceId The resourceId to set.
	 */
	public void setResourceId(final String resourceId) {
		this.resourceId = resourceId;
	}

	/**
	 * Gets the election event id.
	 *
	 * @return Returns the electionEventId.
	 */
	public String getElectionEventId() {
		return electionEventId;
	}

	/**
	 * Sets the election event id.
	 *
	 * @param electionEventId The electionEventId to set.
	 */
	public void setElectionEventId(final String electionEventId) {
		this.electionEventId = electionEventId;
	}

	/**
	 * Gets the status.
	 *
	 * @return Returns the status.
	 */
	public String getStatus() {
		return status;
	}

	/**
	 * Sets the status.
	 *
	 * @param status The status to set.
	 */
	public void setStatus(final String status) {
		this.status = status;
	}

	/**
	 * Gets the voting card set id.
	 *
	 * @return Returns the votingCardSetId.
	 */
	public String getVotingCardSetId() {
		return votingCardSetId;
	}

	/**
	 * Sets the voting card set id.
	 *
	 * @param votingCardSetId The votingCardSetId to set.
	 */
	public void setVotingCardSetId(final String votingCardSetId) {
		this.votingCardSetId = votingCardSetId;
	}

	/**
	 * Get the status details
	 *
	 * @return Return the status details
	 */
	public String getStatusDetails() {
		return statusDetails;
	}

	/**
	 * Sets the status details
	 *
	 * @param statusDetails The status details to set
	 */
	public void setStatusDetails(final String statusDetails) {
		this.statusDetails = statusDetails;
	}
}
