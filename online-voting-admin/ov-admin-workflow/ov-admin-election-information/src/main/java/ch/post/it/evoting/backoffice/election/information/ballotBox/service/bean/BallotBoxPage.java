/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ListPage;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;

/**
 * The Class BallotBoxPage.
 */
public class BallotBoxPage extends ListPage {

	/**
	 * The election event id.
	 */
	private final String electionEventId;

	/**
	 * The election event title.
	 */
	private final String electionEventTitle;

	/**
	 * The ballot boxes.
	 */
	private final List<BallotBox> ballotBoxes;

	/**
	 * The errors.
	 */
	private final List<ResponseError> errors = new ArrayList<ResponseError>();

	/**
	 * Instantiates a new ballot box page.
	 *
	 * @param totalPages           the total pages
	 * @param totalElements        the total elements
	 * @param pageSize             the page size
	 * @param pageNumber           the page number
	 * @param numberOfPageElements the number of page elements
	 * @param ballotBoxes          the ballot boxes
	 * @param electionEventId      the election event id
	 * @param electionEventTitle   the election event title
	 */
	public BallotBoxPage(final int totalPages, final long totalElements, final int pageSize, final int pageNumber, final int numberOfPageElements,
			final List<BallotBox> ballotBoxes, final String electionEventId, final String electionEventTitle) {
		super(pageSize, totalPages, totalElements, pageNumber, numberOfPageElements);
		this.ballotBoxes = ballotBoxes;
		this.electionEventId = electionEventId;
		this.electionEventTitle = electionEventTitle;
	}

	/**
	 * Gets the election event id.
	 *
	 * @return the election event id
	 */
	public String getElectionEventId() {
		return electionEventId;
	}

	/**
	 * Gets the election event title.
	 *
	 * @return the election event title
	 */
	public String getElectionEventTitle() {
		return electionEventTitle;
	}

	/**
	 * Gets the ballot boxes.
	 *
	 * @return the ballot boxes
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
