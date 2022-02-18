/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;

/**
 * The Class VotingCardSetData.
 */
public class VotingCardSetData {
	/**
	 * The voting card set.
	 */
	private final List<VotingCardSet> votingCardSets = new ArrayList<VotingCardSet>();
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
	public void setElectionEventTitle(String electionEventTitle) {
		this.electionEventTitle = electionEventTitle;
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
