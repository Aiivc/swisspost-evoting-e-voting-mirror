/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import ch.post.it.evoting.backoffice.election.information.commons.counter.Countable;
import ch.post.it.evoting.backoffice.election.information.commons.translation.Translatable;
import ch.post.it.evoting.backoffice.election.information.model.field.converter.StatusConverter;

/**
 * The Class VotingCardSet.
 */
@Entity
@Table(name = "ovc_voting_card_set")
public class VotingCardSet implements Translatable, Countable, Serializable {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = -1157825231308080264L;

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
	 * The requested voting cards number.
	 */
	@Column(name = "requested_voting_cards_number", nullable = false)
	private Integer requestedVotingCardsNumber;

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
	 * The ballot box.
	 */
	@ManyToOne(optional = true, fetch = FetchType.EAGER)
	@JoinColumn(name = "ballot_box_id")
	private BallotBox ballotBox;

	/**
	 * The choiceCodesGenerationKey
	 */
	@Column(name = "choice_codes_generation_key")
	private String choiceCodesGenerationKey;

	/**
	 * The choiceCodesDecryptionKey
	 */
	@Column(name = "choice_codes_decryption_key")
	private String choiceCodesDecryptionKey;

	/**
	 * The related verification card set id
	 */
	@Column(name = "verification_card_set_id")
	private String verificationCardSetId;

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
	 * Gets the requested voting cards number.
	 *
	 * @return the requestedVotingCardsNumber
	 */
	public Integer getRequestedVotingCardsNumber() {
		return requestedVotingCardsNumber;
	}

	/**
	 * Sets the requested voting cards number.
	 *
	 * @param requestedVotingCardsNumber the requestedVotingCardsNumber to set
	 */
	public void setRequestedVotingCardsNumber(final Integer requestedVotingCardsNumber) {
		this.requestedVotingCardsNumber = requestedVotingCardsNumber;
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
	 * Gets the ballot box.
	 *
	 * @return the ballotBox
	 */
	public BallotBox getBallotBox() {
		return ballotBox;
	}

	/**
	 * Sets the ballot box.
	 *
	 * @param ballotBox the ballotBox to set
	 */
	public void setBallotBox(final BallotBox ballotBox) {
		this.ballotBox = ballotBox;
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
	 * Gets the choice codes generation key.
	 *
	 * @return Returns the choice codes generation key.
	 */
	public String getChoiceCodesGenerationKey() {
		return choiceCodesGenerationKey;
	}

	/**
	 * Sets the choice codes generation key.
	 *
	 * @param choiceCodesGenerationKey The choice codes generation key to set.
	 */
	public void setChoiceCodesGenerationKey(final String choiceCodesGenerationKey) {
		this.choiceCodesGenerationKey = choiceCodesGenerationKey;
	}

	/**
	 * Gets the choice codes decryption key.
	 *
	 * @return Returns the choice codes decryption key.
	 */
	public String getChoiceCodesDecryptionKey() {
		return choiceCodesDecryptionKey;
	}

	/**
	 * Sets the choice codes decryption key.
	 *
	 * @param choiceCodesDecryptionKey The choice codes decryption key to set.
	 */
	public void setChoiceCodesDecryptionKey(final String choiceCodesDecryptionKey) {
		this.choiceCodesDecryptionKey = choiceCodesDecryptionKey;
	}

	/**
	 * Gets the verification card set id.
	 *
	 * @return Returns the verification card set id.
	 */
	public String getVerificationCardSetId() {
		return verificationCardSetId;
	}

	/**
	 * Sets the verification card set id.
	 *
	 * @param verificationCardSetId The verification card set id to set.
	 */
	public void setVerificationCardSetId(final String verificationCardSetId) {
		this.verificationCardSetId = verificationCardSetId;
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
			final VotingCardSet other = (VotingCardSet) obj;

			if (!id.equals(other.id)) {
				equals = false;
			}
		}

		return equals;
	}

}
