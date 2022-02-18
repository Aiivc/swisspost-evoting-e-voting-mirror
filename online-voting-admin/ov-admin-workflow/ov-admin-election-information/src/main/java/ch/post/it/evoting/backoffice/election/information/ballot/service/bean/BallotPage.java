/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballot.service.bean;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ListPage;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;

/**
 * The Class BallotPage.
 */
public class BallotPage extends ListPage {

	/**
	 * The election event id.
	 */
	private final String electionEventId;

	/**
	 * The election event title.
	 */
	private final String electionEventTitle;

	/**
	 * The ballots.
	 */
	private final List<Ballot> ballots;

	/**
	 * The errors.
	 */
	private final List<ResponseError> errors = new ArrayList<ResponseError>();

	/**
	 * Instantiates a new ballot page.
	 *
	 * @param totalPages           the total pages
	 * @param totalElements        the total elements
	 * @param pageSize             the page size
	 * @param pageNumber           the page number
	 * @param numberOfPageElements the number of page elements
	 * @param ballots              the ballots
	 * @param electionEventId      the election event id
	 * @param electionEventTitle   the election event title
	 */
	public BallotPage(final int totalPages, final long totalElements, final int pageSize, final int pageNumber, final int numberOfPageElements,
			final List<Ballot> ballots, final String electionEventId, final String electionEventTitle) {
		super(pageSize, totalPages, totalElements, pageNumber, numberOfPageElements);
		this.ballots = ballots;
		this.electionEventId = electionEventId;
		this.electionEventTitle = electionEventTitle;
	}

	/**
	 * Gets the election event id.
	 *
	 * @return the electionEventId
	 */
	public String getElectionEventId() {
		return electionEventId;
	}

	/**
	 * Gets the election event title.
	 *
	 * @return the electionEventTitle
	 */
	public String getElectionEventTitle() {
		return electionEventTitle;
	}

	/**
	 * Gets the ballots.
	 *
	 * @return the ballots
	 */
	public List<Ballot> getBallots() {
		return ballots;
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
