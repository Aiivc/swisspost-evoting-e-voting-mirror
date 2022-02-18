/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * The Class CreateUpdateVotingCardSetRequest .
 */
public class CreateUpdateVotingCardSetRequest {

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
	 * The requested voting cards number.
	 */
	@JsonProperty("requestedVotingCardsNumber")
	private String requestedVotingCardsNumber;

	/**
	 * The bound ballot box id.
	 */
	@JsonProperty("boundBallotBoxId")
	private String boundBallotBoxId;

	/**
	 * The mode.
	 */
	private String mode = "create";

	/**
	 * The election event id.
	 */
	@JsonIgnore
	private String electionEventId;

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
	 * Gets the bound ballot box id.
	 *
	 * @return the boundBallotBoxId
	 */
	public String getBoundBallotBoxId() {
		return boundBallotBoxId;
	}

	/**
	 * Sets the bound ballot box id.
	 *
	 * @param boundBallotBoxId the boundBallotBoxId to set
	 */
	public void setBoundBallotBoxId(String boundBallotBoxId) {
		this.boundBallotBoxId = boundBallotBoxId;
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
}
