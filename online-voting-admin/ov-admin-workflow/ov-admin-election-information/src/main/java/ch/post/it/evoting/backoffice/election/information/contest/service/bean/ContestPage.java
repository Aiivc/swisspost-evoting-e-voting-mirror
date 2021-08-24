/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.contest.service.bean;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ListPage;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;

/**
 * The Class ContestPage.
 */
public class ContestPage extends ListPage {

	/**
	 * The election event id.
	 */
	private final String electionEventId;

	/**
	 * The election event title.
	 */
	private final String electionEventTitle;

	/**
	 * The election events.
	 */
	private final List<Contest> contests;

	/**
	 * The errors.
	 */
	private final List<ResponseError> errors = new ArrayList<ResponseError>();

	/**
	 * Instantiates a new election event page.
	 *
	 * @param size               the size
	 * @param totalPages         the total pages
	 * @param totalElements      the total elements
	 * @param number             the number
	 * @param numberOfElements   the number of elements
	 * @param contests           the contests
	 * @param electionEventId    the election event id
	 * @param electionEventTitle the election event title
	 */
	public ContestPage(final int size, final int totalPages, final long totalElements, final int number, final int numberOfElements,
			final List<Contest> contests, final String electionEventId, final String electionEventTitle) {
		super(size, totalPages, totalElements, number, numberOfElements);
		this.contests = contests;
		this.electionEventId = electionEventId;
		this.electionEventTitle = electionEventTitle;
	}

	/**
	 * Gets the size.
	 *
	 * @return Returns the size.
	 */
	@Override
	public int getSize() {
		return size;
	}

	/**
	 * Gets the total pages.
	 *
	 * @return Returns the totalPages.
	 */
	@Override
	public int getTotalPages() {
		return totalPages;
	}

	/**
	 * Gets the total elements.
	 *
	 * @return Returns the totalElements.
	 */
	@Override
	public long getTotalElements() {
		return totalElements;
	}

	/**
	 * Gets the number.
	 *
	 * @return Returns the number.
	 */
	@Override
	public int getNumber() {
		return number;
	}

	/**
	 * Gets the number of elements.
	 *
	 * @return Returns the numberOfElements.
	 */
	@Override
	public int getNumberOfElements() {
		return numberOfElements;
	}

	/**
	 * Gets the contests.
	 *
	 * @return the contests
	 */
	public List<Contest> getContests() {
		return contests;
	}

	/**
	 * Gets the election event id.
	 *
	 * @return Returns the electionEventId.
	 */
	public String getElectionEventId() {
		return electionEventId;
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
	 * Gets the errors.
	 *
	 * @return the errors
	 */
	public List<ResponseError> getErrors() {
		return errors;
	}
}
