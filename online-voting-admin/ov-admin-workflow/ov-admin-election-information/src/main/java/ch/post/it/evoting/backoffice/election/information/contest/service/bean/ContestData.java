/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.contest.service.bean;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;

/**
 * The Class ContestData.
 */
public class ContestData {

	/**
	 * The contests.
	 */
	private final List<Contest> contests = new ArrayList<Contest>();
	/**
	 * The errors.
	 */
	private final List<ResponseError> errors = new ArrayList<ResponseError>();
	/**
	 * The election event title.
	 */
	private String electionEventTitle;

	/**
	 * Gets the contests.
	 *
	 * @return the contests
	 */
	public List<Contest> getContests() {
		return contests;
	}

	/**
	 * Gets the errors.
	 *
	 * @return Returns the errors.
	 */
	public List<ResponseError> getErrors() {
		return errors;
	}

	/**
	 * Gets the election event title.
	 *
	 * @return Returns the electionEventTitle.
	 */
	public String getElectionEventTitle() {
		return electionEventTitle;
	}

	/**
	 * Sets the election event title.
	 *
	 * @param electionEventTitle The electionEventTitle to set.
	 */
	public void setElectionEventTitle(final String electionEventTitle) {
		this.electionEventTitle = electionEventTitle;
	}
}
