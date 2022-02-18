/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballot.service.bean;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * The Class CreateUpdateBallotRequest.
 */
public class CreateUpdateBallotRequest {
	/**
	 * The title.
	 */
	@JsonProperty("title")
	private String title;

	/**
	 * The alias.
	 */
	@JsonProperty("alias")
	private String alias;

	/**
	 * The description.
	 */
	@JsonProperty("description")
	private String description;

	/**
	 * The bound contest ids.
	 */
	@JsonProperty("boundContestIds")
	private List<String> boundContestIds = new ArrayList<String>();

	/**
	 * The bound ballot box ids.
	 */
	@JsonProperty("boundBallotBoxIds")
	private List<String> boundBallotBoxIds = new ArrayList<String>();

	/**
	 * The election event id.
	 */
	@JsonIgnore
	private String electionEventId;

	/**
	 * The mode.
	 */
	private String mode = "create";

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
	 * Gets the mode.
	 *
	 * @return Returns the mode.
	 */
	public String getMode() {
		return mode;
	}

	/**
	 * Sets the mode.
	 *
	 * @param mode The mode to set.
	 */
	public void setMode(final String mode) {
		this.mode = mode;
	}

	/**
	 * Gets the bound contest ids.
	 *
	 * @return Returns the boundContestIds.
	 */
	public List<String> getBoundContestIds() {
		return boundContestIds;
	}

	/**
	 * Sets the bound contest ids.
	 *
	 * @param boundContestIds The boundContestIds to set.
	 */
	public void setBoundContestIds(final List<String> boundContestIds) {
		this.boundContestIds = boundContestIds;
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
	 * Gets the bound ballot box ids.
	 *
	 * @return Returns the boundBallotBoxIds.
	 */
	public List<String> getBoundBallotBoxIds() {
		return boundBallotBoxIds;
	}

	/**
	 * Sets the bound ballot box ids.
	 *
	 * @param boundBallotBoxIds The boundBallotBoxIds to set.
	 */
	public void setBoundBallotBoxIds(final List<String> boundBallotBoxIds) {
		this.boundBallotBoxIds = boundBallotBoxIds;
	}
}
