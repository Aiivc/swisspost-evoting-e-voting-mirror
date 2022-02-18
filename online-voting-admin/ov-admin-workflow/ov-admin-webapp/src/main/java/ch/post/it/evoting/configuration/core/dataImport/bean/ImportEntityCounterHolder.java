/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.bean;

/**
 * The Class ImportEntityCounterHolder.
 */
public class ImportEntityCounterHolder {

	/**
	 * The election events count.
	 */
	private int electionEventsCount;

	/**
	 * The ballots count.
	 */
	private int ballotsCount;

	/**
	 * The contests count.
	 */
	private int contestsCount;

	/**
	 * The ballot boxes count.
	 */
	private int ballotBoxesCount;

	/**
	 * The voting card sets count.
	 */
	private int votingCardSetsCount;

	/**
	 * The electoral authorities count.
	 */
	private int electoralAuthoritiesCount;

	/**
	 * Gets the total count.
	 *
	 * @return the totalCount
	 */
	public int getTotalCount() {
		return electionEventsCount + ballotsCount + contestsCount + ballotBoxesCount + votingCardSetsCount + electoralAuthoritiesCount;
	}

	/**
	 * Gets the election events count.
	 *
	 * @return the electionEventsCount
	 */
	public int getElectionEventsCount() {
		return electionEventsCount;
	}

	/**
	 * Sets the election events count.
	 *
	 * @param electionEventsCount the electionEventsCount to set
	 */
	public void setElectionEventsCount(int electionEventsCount) {
		this.electionEventsCount = electionEventsCount;
	}

	/**
	 * Gets the ballots count.
	 *
	 * @return the ballotsCount
	 */
	public int getBallotsCount() {
		return ballotsCount;
	}

	/**
	 * Sets the ballots count.
	 *
	 * @param ballotsCount the ballotsCount to set
	 */
	public void setBallotsCount(int ballotsCount) {
		this.ballotsCount = ballotsCount;
	}

	/**
	 * Gets the contests count.
	 *
	 * @return the contestsCount
	 */
	public int getContestsCount() {
		return contestsCount;
	}

	/**
	 * Sets the contests count.
	 *
	 * @param contestsCount the contestsCount to set
	 */
	public void setContestsCount(int contestsCount) {
		this.contestsCount = contestsCount;
	}

	/**
	 * Gets the ballot boxes count.
	 *
	 * @return the ballotBoxesCount
	 */
	public int getBallotBoxesCount() {
		return ballotBoxesCount;
	}

	/**
	 * Sets the ballot boxes count.
	 *
	 * @param ballotBoxesCount the ballotBoxesCount to set
	 */
	public void setBallotBoxesCount(int ballotBoxesCount) {
		this.ballotBoxesCount = ballotBoxesCount;
	}

	/**
	 * Gets the voting card sets count.
	 *
	 * @return the votingCardSetsCount
	 */
	public int getVotingCardSetsCount() {
		return votingCardSetsCount;
	}

	/**
	 * Sets the voting card sets count.
	 *
	 * @param votingCardSetsCount the votingCardSetsCount to set
	 */
	public void setVotingCardSetsCount(int votingCardSetsCount) {
		this.votingCardSetsCount = votingCardSetsCount;
	}

	/**
	 * Gets the electoral authorities count.
	 *
	 * @return the electoralAuthoritiesCount
	 */
	public int getElectoralAuthoritiesCount() {
		return electoralAuthoritiesCount;
	}

	/**
	 * Sets the electoral authorities count.
	 *
	 * @param electoralAuthoritiesCount the electoralAuthoritiesCount to set
	 */
	public void setElectoralAuthoritiesCount(int electoralAuthoritiesCount) {
		this.electoralAuthoritiesCount = electoralAuthoritiesCount;
	}

}
