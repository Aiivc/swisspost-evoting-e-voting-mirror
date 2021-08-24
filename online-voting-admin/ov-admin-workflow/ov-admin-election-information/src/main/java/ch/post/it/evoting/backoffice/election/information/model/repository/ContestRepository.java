/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;

/**
 * The Interface ContestRepository.
 */
public interface ContestRepository extends JpaRepository<Contest, String> {

	/**
	 * Find by election event.
	 *
	 * @param electionEvent the election event
	 * @param pageable      the pageable
	 * @return the page
	 */
	Page<Contest> findByElectionEvent(ElectionEvent electionEvent, Pageable pageable);

	/**
	 * Count by election event.
	 *
	 * @param electionEvent the election event
	 * @return the long
	 */
	Long countByElectionEvent(ElectionEvent electionEvent);

	/**
	 * Find not bound to ballot contests.
	 *
	 * @param electionEventId    the election event id
	 * @param excludedContestIds the excluded contest ids
	 * @param pageable           the pageable
	 * @return the page
	 */
	@Query("select c1 from Contest c1 " + "where c1.electionEvent.id = :electionEventId and c1.id not in (:excludedContestIds)")
	Page<Contest> findNotBoundToBallotContests(
			@Param("electionEventId")
					String electionEventId,
			@Param("excludedContestIds")
					List<String> excludedContestIds, Pageable pageable);

	/**
	 * Find bound to specific ballot contests.
	 *
	 * @param ballotId the ballot id
	 * @return the list
	 */
	@Query("select distinct c1 from Contest c1, ContestsBallots cb "
			+ "where c1.id = cb.primaryKey.contest.id and cb.primaryKey.ballot.id = :ballotId")
	List<Contest> findBoundToSpecificBallotContests(
			@Param("ballotId")
					String ballotId);

	/**
	 * Find contest ids for election event.
	 *
	 * @param electionEventId the election event id
	 * @return the list
	 */
	@Query("select c.id from Contest c " + "where c.electionEvent.id = :electionEventId")
	List<String> findContestIdsForElectionEvent(
			@Param("electionEventId")
					String electionEventId);

}
