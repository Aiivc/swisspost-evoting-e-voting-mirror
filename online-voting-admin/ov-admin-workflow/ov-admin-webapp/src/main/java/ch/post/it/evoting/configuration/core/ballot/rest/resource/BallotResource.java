/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballot.rest.resource;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxResource;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ContestRESTResource;

/**
 * The Class BallotResource.
 */
public class BallotResource {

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
	 * The modification date.
	 */
	private String modificationDate;

	/**
	 * The bound contests.
	 */
	private List<ContestRESTResource> boundContests = new ArrayList<ContestRESTResource>();

	/**
	 * The bound ballot boxes.
	 */
	private List<BallotBoxResource> boundBallotBoxes = new ArrayList<BallotBoxResource>();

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
	 * Gets the bound contests.
	 *
	 * @return Returns the boundContests.
	 */
	public List<ContestRESTResource> getBoundContests() {
		return boundContests;
	}

	/**
	 * Sets the bound contests.
	 *
	 * @param boundContests The boundContests to set.
	 */
	public void setBoundContests(final List<ContestRESTResource> boundContests) {
		this.boundContests = boundContests;
	}

	/**
	 * Gets the bound ballot boxes.
	 *
	 * @return Returns the boundBallotBoxes.
	 */
	public List<BallotBoxResource> getBoundBallotBoxes() {
		return boundBallotBoxes;
	}

	/**
	 * Sets the bound ballot boxes.
	 *
	 * @param boundBallotBoxes The boundBallotBoxes to set.
	 */
	public void setBoundBallotBoxes(final List<BallotBoxResource> boundBallotBoxes) {
		this.boundBallotBoxes = boundBallotBoxes;
	}
}
