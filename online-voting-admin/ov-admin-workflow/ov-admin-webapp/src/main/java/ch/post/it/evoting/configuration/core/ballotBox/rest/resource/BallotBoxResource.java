/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.rest.resource;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.configuration.core.authority.rest.resource.ElectoralAuthorityResource;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.BallotResource;
import ch.post.it.evoting.configuration.core.votingCardSet.rest.resource.VotingCardSetResource;

/**
 * The Class BallotBoxResource.
 */
public class BallotBoxResource {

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
	 * The time zone.
	 */
	private String timeZone;

	/**
	 * The date from.
	 */
	private String dateFrom;

	/**
	 * The time from.
	 */
	private String timeFrom;

	/**
	 * The date to.
	 */
	private String dateTo;

	/**
	 * The time to.
	 */
	private String timeTo;

	/**
	 * The modification date.
	 */
	private String modificationDate;

	/**
	 * The test.
	 */
	private boolean test;

	/**
	 * The grace period
	 */
	private String gracePeriod;

	/**
	 * The bound voting cards.
	 */
	private List<VotingCardSetResource> boundVotingCardSets = new ArrayList<VotingCardSetResource>();

	/**
	 * The bound ballot.
	 */
	private BallotResource boundBallot;

	/**
	 * The bound ballot.
	 */
	private ElectoralAuthorityResource boundElectoralAuthority;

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
	 * Gets the time zone.
	 *
	 * @return the time zone
	 */
	public String getTimeZone() {
		return timeZone;
	}

	/**
	 * Sets the time zone.
	 *
	 * @param timeZone the new time zone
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
	 * Gets the time from.
	 *
	 * @return the timeFrom
	 */
	public String getTimeFrom() {
		return timeFrom;
	}

	/**
	 * Sets the time from.
	 *
	 * @param timeFrom the timeFrom to set
	 */
	public void setTimeFrom(final String timeFrom) {
		this.timeFrom = timeFrom;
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
	 * Gets the time to.
	 *
	 * @return the timeTo
	 */
	public String getTimeTo() {
		return timeTo;
	}

	/**
	 * Sets the time to.
	 *
	 * @param timeTo the timeTo to set
	 */
	public void setTimeTo(final String timeTo) {
		this.timeTo = timeTo;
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
	 * Gets the bound voting card sets.
	 *
	 * @return the boundVotingCardSets
	 */
	public List<VotingCardSetResource> getBoundVotingCardSets() {
		return boundVotingCardSets;
	}

	/**
	 * Sets the bound voting card sets.
	 *
	 * @param boundVotingCardSets the boundVotingCardSets to set
	 */
	public void setBoundVotingCardSets(final List<VotingCardSetResource> boundVotingCardSets) {
		this.boundVotingCardSets = boundVotingCardSets;
	}

	/**
	 * Gets the bound ballot.
	 *
	 * @return Returns the boundBallot.
	 */
	public BallotResource getBoundBallot() {
		return boundBallot;
	}

	/**
	 * Sets the bound ballot.
	 *
	 * @param boundBallot The boundBallot to set.
	 */
	public void setBoundBallot(final BallotResource boundBallot) {
		this.boundBallot = boundBallot;
	}

	/**
	 * Gets the bound electoral authority.
	 *
	 * @return Returns the boundElectoralAuthority.
	 */
	public ElectoralAuthorityResource getBoundElectoralAuthority() {
		return boundElectoralAuthority;
	}

	/**
	 * Sets the bound electoral authority.
	 *
	 * @param boundElectoralAuthority The boundElectoralAuthority to set.
	 */
	public void setBoundElectoralAuthority(final ElectoralAuthorityResource boundElectoralAuthority) {
		this.boundElectoralAuthority = boundElectoralAuthority;
	}

	/**
	 * Checks if is test.
	 *
	 * @return true, if is test
	 */
	public boolean isTest() {
		return test;
	}

	/**
	 * Sets the test.
	 *
	 * @param test the new test
	 */
	public void setTest(final boolean test) {
		this.test = test;
	}

	/**
	 * Gets gracePeriod.
	 *
	 * @return Value of gracePeriod.
	 */
	public String getGracePeriod() {
		return gracePeriod;
	}

	/**
	 * Sets new gracePeriod.
	 *
	 * @param gracePeriod New value of gracePeriod.
	 */
	public void setGracePeriod(final String gracePeriod) {
		this.gracePeriod = gracePeriod;
	}
}
