/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import java.io.Serializable;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import ch.post.it.evoting.backoffice.election.information.commons.counter.Countable;
import ch.post.it.evoting.backoffice.election.information.commons.translation.Translatable;
import ch.post.it.evoting.backoffice.election.information.model.field.converter.BallotBoxTypeConverter;
import ch.post.it.evoting.backoffice.election.information.model.field.converter.StatusConverter;

/**
 * The Class Ballot.
 */
@Entity
@Table(name = "ovc_ballot_box")
public class BallotBox implements Translatable, Countable, Serializable {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = 610333674013917452L;

	/**
	 * The Constant LEN_15.
	 */
	private static final int LEN_15 = 15;

	/**
	 * The Constant LEN_32.
	 */
	private static final int LEN_32 = 32;

	/**
	 * The Constant LEN_50.
	 */
	private static final int LEN_50 = 50;

	/**
	 * The Constant LEN_100.
	 */
	private static final int LEN_100 = 100;

	/**
	 * The Constant LEN_200.
	 */
	private static final int LEN_200 = 200;

	/**
	 * The language tag.
	 */
	@Transient
	private String languageTag;

	/**
	 * The id.
	 */
	@Id
	@Column(name = "id", length = LEN_32)
	private String id;

	/**
	 * The title.
	 */
	@Column(name = "title", nullable = false, length = LEN_100)
	private String title;

	/**
	 * The alias.
	 */
	@Column(name = "alias", length = LEN_50)
	private String alias;

	/**
	 * The description.
	 */
	@Column(name = "description", length = LEN_200)
	private String description;

	/**
	 * The time zone.
	 */
	@Column(name = "time_zone", nullable = false)
	private String timeZone;

	/**
	 * The date from.
	 */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "date_from", nullable = false, length = LEN_15)
	private Date dateFrom;

	/**
	 * The date to.
	 */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "date_to", nullable = false, length = LEN_15)
	private Date dateTo;

	/**
	 * The created.
	 */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "created_date", nullable = false, length = LEN_15)
	private Date created;

	/**
	 * The last modified.
	 */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "last_modified_date", nullable = false, length = LEN_15)
	private Date lastModified;

	/**
	 * The status.
	 */
	@Convert(converter = StatusConverter.class)
	@Column(name = "status", nullable = false)
	private Status status;

	/**
	 * The election event.
	 */
	@ManyToOne(optional = true, fetch = FetchType.EAGER)
	@JoinColumn(name = "election_event_id")
	private ElectionEvent electionEvent;

	/**
	 * The ballot.
	 */
	@ManyToOne(optional = true, fetch = FetchType.EAGER)
	@JoinColumn(name = "ballot_id")
	private Ballot ballot;

	/**
	 * The electoral authority.
	 */
	@ManyToOne(optional = true, fetch = FetchType.EAGER)
	@JoinColumn(name = "electoral_authority_id")
	private ElectoralAuthority electoralAuthority;

	/**
	 * The voting card sets.
	 */
	@OneToMany(fetch = FetchType.LAZY, mappedBy = "ballotBox", cascade = { CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST,
			CascadeType.REFRESH })
	private Set<VotingCardSet> votingCardSets = new HashSet<VotingCardSet>(0);

	/**
	 * The test.
	 */
	@Convert(converter = BallotBoxTypeConverter.class)
	@Column(name = "is_test", nullable = true)
	private BallotBoxType test;

	/**
	 * The grace period threshold.
	 */
	@Column(name = "grace_period", nullable = false)
	private Integer gracePeriod;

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
	 * Gets the title.
	 *
	 * @return the title
	 */
	public String getTitle() {
		return title;
	}

	/**
	 * Sets the title.
	 *
	 * @param title the title to set
	 */
	public void setTitle(final String title) {
		this.title = title;
	}

	/**
	 * Gets the alias.
	 *
	 * @return the alias
	 */
	public String getAlias() {
		return alias;
	}

	/**
	 * Sets the alias.
	 *
	 * @param alias the alias to set
	 */
	public void setAlias(final String alias) {
		this.alias = alias;
	}

	/**
	 * Gets the description.
	 *
	 * @return the description
	 */
	public String getDescription() {
		return description;
	}

	/**
	 * Sets the description.
	 *
	 * @param description the description to set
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
	public Date getDateFrom() {
		return new Date(dateFrom.getTime());
	}

	/**
	 * Sets the date from.
	 *
	 * @param dateFrom the new date from
	 */
	public void setDateFrom(final Date dateFrom) {
		this.dateFrom = new Date(dateFrom.getTime());
	}

	/**
	 * Gets the date to.
	 *
	 * @return the dateTo
	 */
	public Date getDateTo() {
		return new Date(dateTo.getTime());
	}

	/**
	 * Sets the date to.
	 *
	 * @param dateTo the new date to
	 */
	public void setDateTo(final Date dateTo) {
		this.dateTo = new Date(dateTo.getTime());
	}

	/**
	 * Gets the created.
	 *
	 * @return Returns the created.
	 */
	public Date getCreated() {
		return new Date(created.getTime());
	}

	/**
	 * Sets the created.
	 *
	 * @param created The created to set.
	 */
	public void setCreated(final Date created) {
		this.created = new Date(created.getTime());
	}

	/**
	 * Gets the last modified.
	 *
	 * @return Returns the lastModified.
	 */
	public Date getLastModified() {
		return new Date(lastModified.getTime());
	}

	/**
	 * Sets the last modified.
	 *
	 * @param lastModified The lastModified to set.
	 */
	public void setLastModified(final Date lastModified) {
		this.lastModified = new Date(lastModified.getTime());
	}

	/**
	 * Gets the status.
	 *
	 * @return the status
	 */
	public Status getStatus() {
		return status;
	}

	/**
	 * Sets the status.
	 *
	 * @param status the status to set
	 */
	public void setStatus(final Status status) {
		this.status = status;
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
	 * Gets the ballot.
	 *
	 * @return the ballot
	 */
	public Ballot getBallot() {
		return ballot;
	}

	/**
	 * Sets the ballot.
	 *
	 * @param ballot the ballot to set
	 */
	public void setBallot(final Ballot ballot) {
		this.ballot = ballot;
	}

	/**
	 * Gets the election event grace period
	 *
	 * @return gracePeriod The election event grace period
	 */
	public Integer getGracePeriod() {
		return gracePeriod;
	}

	/**
	 * Sets the election event grace period
	 *
	 * @param gracePeriod
	 */

	public void setGracePeriod(final Integer gracePeriod) {
		this.gracePeriod = gracePeriod;
	}

	/**
	 * Gets the electoral authority.
	 *
	 * @return the electoral authority
	 */
	public ElectoralAuthority getElectoralAuthority() {
		return electoralAuthority;
	}

	/**
	 * Sets the electoral authority.
	 *
	 * @param electoralAuthority the new electoral authority
	 */
	public void setElectoralAuthority(final ElectoralAuthority electoralAuthority) {
		this.electoralAuthority = electoralAuthority;
	}

	/**
	 * Gets the voting card sets.
	 *
	 * @return the votingCardSets
	 */
	public Set<VotingCardSet> getVotingCardSets() {
		return votingCardSets;
	}

	/**
	 * Sets the voting card sets.
	 *
	 * @param votingCardSets the votingCardSets to set
	 */
	public void setVotingCardSets(final Set<VotingCardSet> votingCardSets) {
		this.votingCardSets = votingCardSets;
	}

	/**
	 * Gets the language tag.
	 *
	 * @return the languageTag
	 */
	@Override
	public String getLanguageTag() {
		return languageTag;
	}

	/**
	 * Sets the language tag.
	 *
	 * @param languageTag the languageTag to set
	 */
	@Override
	public void setLanguageTag(final String languageTag) {
		this.languageTag = languageTag;
	}

	/**
	 * Checks if it is a test ballot box..
	 *
	 * @return the boolean
	 */
	public Boolean isTest() {
		return test != null && test.equals(BallotBoxType.TEST);
	}

	/**
	 * Sets if it is a test ballot box.
	 *
	 * @param test whether or not its a test ballot box.
	 */
	public void setTest(final Boolean test) {
		this.test = (test != null && test ? BallotBoxType.TEST : BallotBoxType.REGULAR);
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
			final BallotBox other = (BallotBox) obj;

			if (!id.equals(other.id)) {
				equals = false;
			}
		}

		return equals;
	}

}
