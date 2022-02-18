/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ListPage;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;

/**
 * The Class VotingCardSetPage.
 */
public class VotingCardSetPage extends ListPage {

	/**
	 * The election event id.
	 */
	private final String electionEventId;

	/**
	 * The election event title.
	 */
	private final String electionEventTitle;

	/**
	 * The voting card sets.
	 */
	private final List<VotingCardSet> votingCardSets;

	/**
	 * The errors.
	 */
	private final List<ResponseError> errors = new ArrayList<ResponseError>();

	/**
	 * Instantiates a new voting card set page.
	 *
	 * @param totalPages           the total pages
	 * @param totalElements        the total elements
	 * @param pageSize             the page size
	 * @param pageNumber           the page number
	 * @param numberOfPageElements the number of page elements
	 * @param votingCardSets       the voting card sets
	 * @param electionEventId      the election event id
	 * @param electionEventTitle   the election event title
	 */
	public VotingCardSetPage(final int totalPages, final long totalElements, final int pageSize, final int pageNumber, final int numberOfPageElements,
			final List<VotingCardSet> votingCardSets, final String electionEventId, final String electionEventTitle) {
		super(pageSize, totalPages, totalElements, pageNumber, numberOfPageElements);
		this.votingCardSets = votingCardSets;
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
	 * Gets the voting card sets.
	 *
	 * @return the votingCardSets
	 */
	public List<VotingCardSet> getVotingCardSets() {
		return votingCardSets;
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
