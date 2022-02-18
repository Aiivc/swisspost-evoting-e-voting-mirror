/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.binding.service;

import java.util.List;
import java.util.Set;

import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotPage;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.ContestPage;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestsBallots;

/**
 * The Interface BallotsContestsBindingService.
 */
public interface BallotsAndContestsBindingService {

	/**
	 * Gets the not bound ballots for contest.
	 *
	 * @param electionEventId   the election event id
	 * @param excludedBallotIds the excluded ballot ids
	 * @param pageNumber        the page number
	 * @param pageSize          the page size
	 * @param orderFieldNames   the order field names
	 * @param orderDirections   the order directions
	 * @return the not bound ballots for contest
	 */
	BallotPage getNotBoundBallotsForContest(final String electionEventId, final List<String> excludedBallotIds, final Integer pageNumber,
			final Integer pageSize, final String[] orderFieldNames, final String[] orderDirections);

	/**
	 * Gets the not bound contests for ballot.
	 *
	 * @param electionEventId    the election event id
	 * @param excludedContestIds the excluded contest ids
	 * @param pageNumber         the page number
	 * @param pageSize           the page size
	 * @param orderFieldNames    the order field names
	 * @param orderDirections    the order directions
	 * @return the not bound contests for ballot
	 */
	ContestPage getNotBoundContestsForBallot(final String electionEventId, final List<String> excludedContestIds, final Integer pageNumber,
			final Integer pageSize, final String[] orderFieldNames, final String[] orderDirections);

	/**
	 * Unbind all contests from ballot.
	 *
	 * @param ballotId the ballot id
	 */
	void unbindAllContestsFromBallot(final String ballotId);

	/**
	 * Bind contests to ballot.
	 *
	 * @param ballotId   the ballot id
	 * @param contestIds the contest ids
	 * @return the sets the
	 */
	Set<ContestsBallots> bindContestsToBallot(final String ballotId, final List<String> contestIds);

	/**
	 * Bind ballots to contest.
	 *
	 * @param contest   the contest
	 * @param ballotIds the ballot ids
	 */
	void bindBallotsToContest(final Contest contest, final List<String> ballotIds);

	/**
	 * Unbind affected ballots and reorder contests in them.
	 *
	 * @param contest   the contest
	 * @param ballotIds the ballot ids
	 */
	void unbindAffectedBallotsAndReorderContestsInThem(final Contest contest, final List<String> ballotIds);

	/**
	 * Get database bound ballots to contest
	 *
	 * @param contest the contest for extract de ballots
	 * @return the ballots bound to contest
	 */
	Set<Ballot> getDatabaseBoundBallotsToContest(final Contest contest);
}
