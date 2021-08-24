/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.rest.resource;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.backoffice.election.information.authority.service.bean.BoardMember;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxResource;

/**
 * The Class ElectoralAuthorityResource.
 */
public class ElectoralAuthorityResource {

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
	 * The minimum threshold.
	 */
	private Integer minimumThreshold;

	/**
	 * The modification date.
	 */
	private String modificationDate;

	/**
	 * The electoral board members.
	 */
	private List<BoardMember> electoralBoardMembers = new ArrayList<BoardMember>();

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
	 * Gets the electoral board members.
	 *
	 * @return Returns the electoralBoardMembers.
	 */
	public List<BoardMember> getElectoralBoardMembers() {
		return electoralBoardMembers;
	}

	/**
	 * Sets the electoral board members.
	 *
	 * @param electoralBoardMembers The electoralBoardMembers to set.
	 */
	public void setElectoralBoardMembers(final List<BoardMember> electoralBoardMembers) {
		this.electoralBoardMembers = electoralBoardMembers;
	}

	/**
	 * Gets the bound ballot boxes.
	 *
	 * @return the boundBallotBoxes
	 */
	public List<BallotBoxResource> getBoundBallotBoxes() {
		return boundBallotBoxes;
	}

	/**
	 * Sets the bound ballot boxes.
	 *
	 * @param boundBallotBoxes the boundBallotBoxes to set
	 */
	public void setBoundBallotBoxes(final List<BallotBoxResource> boundBallotBoxes) {
		this.boundBallotBoxes = boundBallotBoxes;
	}

	/**
	 * Gets the minimum threshold.
	 *
	 * @return Returns the minimumThreshold.
	 */
	public Integer getMinimumThreshold() {
		return minimumThreshold;
	}

	/**
	 * Sets the minimum threshold.
	 *
	 * @param minimumThreshold The minimumThreshold to set.
	 */
	public void setMinimumThreshold(final Integer minimumThreshold) {
		this.minimumThreshold = minimumThreshold;
	}
}
