/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;

/**
 * The Class BallotBoxData.
 */
public class BallotBoxData {
	/**
	 * The ballot boxes.
	 */
	private final List<BallotBox> ballotBoxes = new ArrayList<BallotBox>();
	/**
	 * The errors.
	 */
	private final List<ResponseError> errors = new ArrayList<ResponseError>();
	/**
	 * The election event title.
	 */
	private String electionEventTitle;

	/**
	 * Gets the election event title.
	 *
	 * @return the electionEventTitle
	 */
	public String getElectionEventTitle() {
		return electionEventTitle;
	}

	/**
	 * Sets the election event title.
	 *
	 * @param electionEventTitle the electionEventTitle to set
	 */
	public void setElectionEventTitle(final String electionEventTitle) {
		this.electionEventTitle = electionEventTitle;
	}

	/**
	 * Gets the ballot boxes.
	 *
	 * @return the ballotBoxes
	 */
	public List<BallotBox> getBallotBoxes() {
		return ballotBoxes;
	}

	/**
	 * Gets the errors.
	 *
	 * @return the errors
	 */
	public List<ResponseError> getErrors() {
		return errors;
	}
}
