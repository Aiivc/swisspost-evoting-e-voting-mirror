/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * The Class CreateUpdateBallotBoxRequest.
 */
public class CreateUpdateBallotBoxRequest {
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
	 * The time zone.
	 */
	private String timeZone;

	/**
	 * The date from.
	 */
	@JsonProperty("dateFrom")
	private String dateFrom;

	/**
	 * The date to.
	 */
	@JsonProperty("dateTo")
	private String dateTo;

	/**
	 * The election event id.
	 */
	@JsonIgnore
	private String electionEventId;

	/**
	 * The bound voting card set ids.
	 */
	@JsonProperty("boundVotingCardSetIds")
	private List<String> boundVotingCardSetIds = new ArrayList<String>();

	/**
	 * The bound ballot id.
	 */
	@JsonProperty("boundBallotId")
	private String boundBallotId;

	/**
	 * The bound electoral authority id.
	 */
	@JsonProperty("boundElectoralAuthorityId")
	private String boundElectoralAuthorityId;

	/**
	 * The mode.
	 */
	private String mode = "create";

	/**
	 * If the ballot box is a test.
	 */
	@JsonProperty("test")
	private String test;

	/**
	 * The grace period for ballot box.
	 */
	@JsonProperty("gracePeriod")
	private String gracePeriod;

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
	 * Gets the time zone.
	 *
	 * @return the timeZone
	 */
	public String getTimeZone() {
		return timeZone;
	}

	/**
	 * Sets the time zone.
	 *
	 * @param timeZone the timeZone to set
	 */
	public void setTimeZone(final String timeZone) {
		this.timeZone = timeZone;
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
	 * Gets the bound voting card set ids.
	 *
	 * @return the boundVotingCardSetIds
	 */
	public List<String> getBoundVotingCardSetIds() {
		return boundVotingCardSetIds;
	}

	/**
	 * Sets the bound voting card set ids.
	 *
	 * @param boundVotingCardSetIds the boundVotingCardSetIds to set
	 */
	public void setBoundVotingCardSetIds(final List<String> boundVotingCardSetIds) {
		this.boundVotingCardSetIds = boundVotingCardSetIds;
	}

	/**
	 * Gets the bound ballot id.
	 *
	 * @return the boundBallotId
	 */
	public String getBoundBallotId() {
		return boundBallotId;
	}

	/**
	 * Sets the bound ballot id.
	 *
	 * @param boundBallotId the boundBallotId to set
	 */
	public void setBoundBallotId(final String boundBallotId) {
		this.boundBallotId = boundBallotId;
	}

	/**
	 * Gets the bound electoral authority id.
	 *
	 * @return the boundElectoralAuthorityId
	 */
	public String getBoundElectoralAuthorityId() {
		return boundElectoralAuthorityId;
	}

	/**
	 * Sets the bound electoral authority id.
	 *
	 * @param boundElectoralAuthorityId the boundElectoralAuthorityId to set
	 */
	public void setBoundElectoralAuthorityId(final String boundElectoralAuthorityId) {
		this.boundElectoralAuthorityId = boundElectoralAuthorityId;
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
	 * Gets the grace period
	 *
	 * @return Returns the grace period
	 */
	public String getGracePeriod() {
		return gracePeriod;
	}

	/**
	 * Sets the grace period
	 *
	 * @param gracePeriod
	 */

	public void setGracePeriod(String gracePeriod) {
		this.gracePeriod = gracePeriod;
	}

}
