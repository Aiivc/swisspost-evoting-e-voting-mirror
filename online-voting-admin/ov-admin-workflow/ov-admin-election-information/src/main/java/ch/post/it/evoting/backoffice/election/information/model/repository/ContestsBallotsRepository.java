/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestsBallots;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestsBallotsId;

/**
 * The Interface ContestsBallotsRepository.
 */
public interface ContestsBallotsRepository extends JpaRepository<ContestsBallots, ContestsBallotsId> {

	/**
	 * Count by primary key ballot.
	 *
	 * @param ballot the ballot
	 * @return the long
	 */
	Long countByPrimaryKeyBallot(Ballot ballot);

	/**
	 * Count by primary key contest.
	 *
	 * @param contest the contest
	 * @return the long
	 */
	Long countByPrimaryKeyContest(Contest contest);
}
