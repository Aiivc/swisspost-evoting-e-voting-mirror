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
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

/**
 * The Class ElectionEventTranslation.
 */
@Entity
@Table(name = "ovc_election_event_translation")
public class ElectionEventTranslation implements Serializable {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = 1380633563369700671L;

	/**
	 * The Constant LEN_15.
	 */
	private static final int LEN_15 = 15;

	/**
	 * The Constant LEN_32.
	 */
	private static final int LEN_32 = 32;

	/**
	 * The Constant LEN_100.
	 */
	private static final int LEN_100 = 100;

	/**
	 * The id.
	 */
	@Id
	@Column(name = "id", length = LEN_32)
	private String id;

	/**
	 * The election event.
	 */
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "business_object_id")
	private ElectionEvent electionEvent;

	/**
	 * The key.
	 */
	@Column(name = "data_key", nullable = false, length = LEN_100)
	private String key;

	/**
	 * The locale.
	 */
	@Column(name = "locale", nullable = false, length = LEN_15)
	private String locale;

	/**
	 * The text.
	 */
	@Lob
	@Column(name = "text", columnDefinition = "CLOB NOT NULL")
	private String text;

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
	 * Gets the key.
	 *
	 * @return Returns the key.
	 */
	public String getKey() {
		return key;
	}

	/**
	 * Sets the key.
	 *
	 * @param key The key to set.
	 */
	public void setKey(final String key) {
		this.key = key;
	}

	/**
	 * Gets the locale.
	 *
	 * @return Returns the locale.
	 */
	public String getLocale() {
		return locale;
	}

	/**
	 * Sets the locale.
	 *
	 * @param locale The locale to set.
	 */
	public void setLocale(final String locale) {
		this.locale = locale;
	}

	/**
	 * Gets the text.
	 *
	 * @return Returns the text.
	 */
	public String getText() {
		return text;
	}

	/**
	 * Sets the text.
	 *
	 * @param text The text to set.
	 */
	public void setText(final String text) {
		this.text = text;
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
			final ElectionEventTranslation other = (ElectionEventTranslation) obj;

			if (!id.equals(other.id)) {
				equals = false;
			}
		}

		return equals;
	}

}
