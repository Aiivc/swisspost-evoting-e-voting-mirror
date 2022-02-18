/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import java.io.Serializable;

import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

/**
 * The Class ElectionRepresentation.
 */
@Entity

@Table(name = "ovc_election_representation", uniqueConstraints = { @UniqueConstraint(columnNames = { "election_event_id", "option_id" }) })
public class ElectionRepresentation implements Serializable {

	/**
	 * The serial version UID
	 */
	private static final long serialVersionUID = -5547784706046543923L;

	/**
	 * The primary key.
	 */
	@EmbeddedId
	private final ElectionRepresentationId primaryKey = new ElectionRepresentationId();

	/**
	 * The contest option id.
	 */

	@OneToOne
	@JoinColumn(name = "option_id", nullable = false)
	private Option option;

	/**
	 * Gets the primary key.
	 *
	 * @return the primaryKey
	 */
	public ElectionRepresentationId getPrimaryKey() {
		return primaryKey;
	}

	public Option getOption() {
		return option;
	}

	public void setOption(final Option option) {
		this.option = option;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		final ElectionRepresentation that = (ElectionRepresentation) o;

		return primaryKey.equals(that.primaryKey) && option.equals(that.option);
	}

	@Override
	public int hashCode() {
		int result = primaryKey.hashCode();
		result = 31 * result + option.hashCode();
		return result;
	}
}
