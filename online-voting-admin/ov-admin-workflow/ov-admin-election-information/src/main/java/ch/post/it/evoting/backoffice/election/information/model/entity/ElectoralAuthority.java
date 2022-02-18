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

import ch.post.it.evoting.backoffice.election.information.authority.service.bean.Authority;
import ch.post.it.evoting.backoffice.election.information.commons.counter.Countable;
import ch.post.it.evoting.backoffice.election.information.model.field.converter.StatusConverter;

/**
 * The Class ElectoralAuthorities.
 */
@Entity
@Table(name = "ovc_electoral_authority")
public class ElectoralAuthority implements Countable, Serializable, Authority {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = -5313272245041870738L;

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
	 * The electoral board members.
	 */
	@OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
	@JoinColumn(name = "electoral_authority_id", referencedColumnName = "id")
	private final Set<ElectoralBoardMember> electoralBoardMembers = new HashSet<>(0);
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
	 * The minimum threshold.
	 */
	@Column(name = "minimum_threshold")
	private Integer minimumThreshold;
	/**
	 * The mixDecryptionKey
	 */
	@Column(name = "mix_decryption_key")
	private String mixDecryptionKey;
	/**
	 * The election event.
	 */
	@ManyToOne(optional = true, fetch = FetchType.EAGER)
	@JoinColumn(name = "election_event_id")
	private ElectionEvent electionEvent;
	/**
	 * The ballot boxes.
	 */
	@OneToMany(fetch = FetchType.LAZY, mappedBy = "electoralAuthority", cascade = { CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST,
			CascadeType.REFRESH })
	private Set<BallotBox> ballotBoxes = new HashSet<>(0);

	/**
	 * Gets the id.
	 *
	 * @return Returns the id.
	 */
	public String getId() {
		return id;
	}

	/**
	 * Sets the id.
	 *
	 * @param id The id to set.
	 */
	public void setId(final String id) {
		this.id = id;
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
	 * @return Returns the status.
	 */
	public Status getStatus() {
		return status;
	}

	/**
	 * Sets the status.
	 *
	 * @param status The status to set.
	 */
	public void setStatus(final Status status) {
		this.status = status;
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

	/**
	 * Gets the mix decryption key.
	 *
	 * @return Returns the mixDecryption key.
	 */
	public String getMixDecryptionKey() {
		return mixDecryptionKey;
	}

	/**
	 * Sets the mix decryption key.
	 *
	 * @param mixDecryptionKey The mixDecryptionKey to set.
	 */
	public void setMixDecryptionKey(final String mixDecryptionKey) {
		this.mixDecryptionKey = mixDecryptionKey;
	}

	/**
	 * Gets the election event.
	 *
	 * @return Returns the electionEvent.
	 */
	public ElectionEvent getElectionEvent() {
		return electionEvent;
	}

	/**
	 * Sets the election event.
	 *
	 * @param electionEvent The electionEvent to set.
	 */
	public void setElectionEvent(final ElectionEvent electionEvent) {
		this.electionEvent = electionEvent;
	}

	/**
	 * Gets the electoral board members.
	 *
	 * @return Returns the electoralBoardMembers.
	 */
	public Set<ElectoralBoardMember> getElectoralBoardMembers() {
		return electoralBoardMembers;
	}

	/**
	 * Gets the ballot boxes.
	 *
	 * @return the ballotBoxes
	 */
	public Set<BallotBox> getBallotBoxes() {
		return ballotBoxes;
	}

	/**
	 * Sets the ballot boxes.
	 *
	 * @param ballotBoxes the ballotBoxes to set
	 */
	public void setBallotBoxes(final Set<BallotBox> ballotBoxes) {
		this.ballotBoxes = ballotBoxes;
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
			final ElectoralAuthority other = (ElectoralAuthority) obj;

			if (!id.equals(other.id)) {
				equals = false;
			}
		}

		return equals;
	}

}
