/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import java.io.Serializable;

import javax.persistence.Embeddable;
import javax.persistence.JoinColumn;
import javax.persistence.JoinColumns;
import javax.persistence.ManyToOne;

/**
 * The Class ElectionRepresentationId.
 */
@Embeddable
public class ElectionRepresentationId implements Serializable {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = -4643740589501890059L;

	/**
	 * The contest.
	 */
	@ManyToOne
	@JoinColumn(name = "election_event_id", referencedColumnName = "id")
	private ElectionEvent electionEvent;

	/**
	 * The ballot.
	 */
	@ManyToOne
	@JoinColumns({ @JoinColumn(name = "encryption_parameters_id", referencedColumnName = "encryption_parameters_id"),
			@JoinColumn(name = "representation_id", referencedColumnName = "id") })
	private Representation representation;

	public ElectionEvent getElectionEvent() {
		return electionEvent;
	}

	public void setElectionEvent(final ElectionEvent electionEvent) {
		this.electionEvent = electionEvent;
	}

	public Representation getRepresentation() {
		return representation;
	}

	public void setRepresentation(final Representation representation) {
		this.representation = representation;
	}

	@Override
	public boolean equals(final Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		final ElectionRepresentationId other = (ElectionRepresentationId) obj;
		if (electionEvent == null) {
			if (other.electionEvent != null) {
				return false;
			}
		} else if (!electionEvent.equals(other.electionEvent)) {
			return false;
		}
		if (representation == null) {
			return other.representation == null;
		} else {
			return representation.equals(other.representation);
		}
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((electionEvent == null) ? 0 : electionEvent.hashCode());
		result = prime * result + ((representation == null) ? 0 : representation.hashCode());
		return result;
	}
}
