/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCardSet.rest.resource;

import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxResource;

/**
 * The Class VotingCardSetResource.
 */
public class VotingCardSetResource {

	/**
	 * The resource id.
	 */
	private String resourceId;

	/**
	 * The election event id.
	 */
	private String electionEventId;

	/**
	 * The title.
	 */
	private String title;

	/**
	 * The alias.
	 */
	private String alias;

	/**
	 * The status.
	 */
	private String status;

	/**
	 * The description.
	 */
	private String description;

	/**
	 * The requested voting cards number.
	 */
	private String requestedVotingCardsNumber;

	/**
	 * The modification date.
	 */
	private String modificationDate;

	/**
	 * The ballot box resourse.
	 */
	private BallotBoxResource boundBallotBox;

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
	 * Gets the title.
	 *
	 * @return Returns the title.
	 */
	public String getTitle() {
		return title;
	}

	/**
	 * Sets the title.
	 *
	 * @param title The title to set.
	 */
	public void setTitle(final String title) {
		this.title = title;
	}

	/**
	 * Gets the alias.
	 *
	 * @return Returns the alias.
	 */
	public String getAlias() {
		return alias;
	}

	/**
	 * Sets the alias.
	 *
	 * @param alias The alias to set.
	 */
	public void setAlias(final String alias) {
		this.alias = alias;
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
	 * Gets the description.
	 *
	 * @return Returns the description.
	 */
	public String getDescription() {
		return description;
	}

	/**
	 * Sets the description.
	 *
	 * @param description The description to set.
	 */
	public void setDescription(final String description) {
		this.description = description;
	}

	/**
	 * Gets the requested voting cards number.
	 *
	 * @return the requestedVotingCardsNumber
	 */
	public String getRequestedVotingCardsNumber() {
		return requestedVotingCardsNumber;
	}

	/**
	 * Sets the requested voting cards number.
	 *
	 * @param requestedVotingCardsNumber the requestedVotingCardsNumber to set
	 */
	public void setRequestedVotingCardsNumber(final String requestedVotingCardsNumber) {
		this.requestedVotingCardsNumber = requestedVotingCardsNumber;
	}

	/**
	 * Gets the modification date.
	 *
	 * @return Returns the modificationDate.
	 */
	public String getModificationDate() {
		return modificationDate;
	}

	/**
	 * Sets the modification date.
	 *
	 * @param modificationDate The modificationDate to set.
	 */
	public void setModificationDate(final String modificationDate) {
		this.modificationDate = modificationDate;
	}

	/**
	 * Gets the bound ballot box.
	 *
	 * @return Returns the boundBallotBox.
	 */
	public BallotBoxResource getBoundBallotBox() {
		return boundBallotBox;
	}

	/**
	 * Sets the bound ballot box.
	 *
	 * @param boundBallotBox The boundBallotBox to set.
	 */
	public void setBoundBallotBox(final BallotBoxResource boundBallotBox) {
		this.boundBallotBox = boundBallotBox;
	}
}
