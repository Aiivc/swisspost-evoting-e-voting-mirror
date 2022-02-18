/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;

/**
 * The Class ElectionEventCounters.
 */
@Entity
@Table(name = "ovc_election_event_counters")
public class ElectionEventCounters implements Serializable {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = 2110465706213132429L;

	/**
	 * The Constant LEN_32.
	 */
	private static final int LEN_32 = 32;

	/**
	 * The id.
	 */
	@Id
	@Column(name = "id", length = LEN_32)
	private String id;

	/**
	 * The election event.
	 */
	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "election_event_id", nullable = false)
	private ElectionEvent electionEvent;

	/**
	 * The ballots count.
	 */
	@Column(name = "ballots_count")
	private int ballotsCount;

	/**
	 * The ballot boxes count.
	 */
	@Column(name = "ballot_boxes_count")
	private int ballotBoxesCount;

	/**
	 * The contests count.
	 */
	@Column(name = "votations_count")
	private int contestsCount;

	/**
	 * The voting card sets count.
	 */
	@Column(name = "voting_card_sets_count")
	private int votingCardSetsCount;

	/**
	 * The voting cards count.
	 */
	@Column(name = "voting_cards_count")
	private int votingCardsCount;

	/**
	 * The election authorities count.
	 */
	@Column(name = "election_authorities_count")
	private int electionAuthoritiesCount;

	/**
	 * The reports count.
	 */
	@Column(name = "reports_count")
	private int reportsCount;

	/**
	 * Gets the id.
	 *
	 * @return the id
	 */
	public String getId() {
		return id;
	}

	/**
	 * Sets the id.
	 *
	 * @param id the id to set
	 */
	public void setId(final String id) {
		this.id = id;
	}

	/**
	 * Gets the election event.
	 *
	 * @return the electionEvent
	 */
	public ElectionEvent getElectionEvent() {
		return electionEvent;
	}

	/**
	 * Sets the election event.
	 *
	 * @param electionEvent the electionEvent to set
	 */
	public void setElectionEvent(final ElectionEvent electionEvent) {
		this.electionEvent = electionEvent;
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
	public void setBallotsCount(final int ballotsCount) {
		this.ballotsCount = ballotsCount;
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
	public void setBallotBoxesCount(final int ballotBoxesCount) {
		this.ballotBoxesCount = ballotBoxesCount;
	}

	/**
	 * Gets the contests count.
	 *
	 * @return the contests count
	 */
	public int getContestsCount() {
		return contestsCount;
	}

	/**
	 * Sets the contests count.
	 *
	 * @param contestsCount the new contests count
	 */
	public void setContestsCount(final int contestsCount) {
		this.contestsCount = contestsCount;
	}

	/**
	 * Gets the voting card sets count.
	 *
	 * @return the voting card sets count
	 */
	public int getVotingCardSetsCount() {
		return votingCardSetsCount;
	}

	/**
	 * Sets the voting card sets count.
	 *
	 * @param votingCardSetsCount the new voting card sets count
	 */
	public void setVotingCardSetsCount(final int votingCardSetsCount) {
		this.votingCardSetsCount = votingCardSetsCount;
	}

	/**
	 * Gets the voting cards count.
	 *
	 * @return the votingCardsCount
	 */
	public int getVotingCardsCount() {
		return votingCardsCount;
	}

	/**
	 * Sets the voting cards count.
	 *
	 * @param votingCardsCount the votingCardsCount to set
	 */
	public void setVotingCardsCount(final int votingCardsCount) {
		this.votingCardsCount = votingCardsCount;
	}

	/**
	 * Gets the election authorities count.
	 *
	 * @return the electionAuthoritiesCount
	 */
	public int getElectionAuthoritiesCount() {
		return electionAuthoritiesCount;
	}

	/**
	 * Sets the election authorities count.
	 *
	 * @param electionAuthoritiesCount the electionAuthoritiesCount to set
	 */
	public void setElectionAuthoritiesCount(final int electionAuthoritiesCount) {
		this.electionAuthoritiesCount = electionAuthoritiesCount;
	}

	/**
	 * Gets the reports count.
	 *
	 * @return the reportsCount
	 */
	public int getReportsCount() {
		return reportsCount;
	}

	/**
	 * Sets the reports count.
	 *
	 * @param reportsCount the reportsCount to set
	 */
	public void setReportsCount(final int reportsCount) {
		this.reportsCount = reportsCount;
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
			final ElectionEventCounters other = (ElectionEventCounters) obj;

			if (!id.equals(other.id)) {
				equals = false;
			}
		}

		return equals;
	}

}
