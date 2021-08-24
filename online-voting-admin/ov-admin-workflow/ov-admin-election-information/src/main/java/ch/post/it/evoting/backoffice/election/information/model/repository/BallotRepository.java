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

import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;

/**
 * The Interface BallotRepository.
 */
public interface BallotRepository extends JpaRepository<Ballot, String> {

	/**
	 * The locked.
	 */
	int LOCKED = 2;

	/**
	 * Find by election event.
	 *
	 * @param electionEvent the election event
	 * @param pageable      the pageable
	 * @return the page
	 */
	Page<Ballot> findByElectionEvent(ElectionEvent electionEvent, Pageable pageable);

	/**
	 * Find unlocked ballots.
	 *
	 * @param electionEventId the election event id
	 * @param pageable        the pageable
	 * @return the page
	 */
	@Query("select b1 from Ballot b1 " + "where b1.electionEvent.id = :electionEventId and b1.status not in (" + LOCKED + ")")
	Page<Ballot> findUnlockedBallots(
			@Param("electionEventId")
					String electionEventId, Pageable pageable);

	/**
	 * Count by election event.
	 *
	 * @param electionEvent the election event
	 * @return the long
	 */
	Long countByElectionEvent(ElectionEvent electionEvent);

	/**
	 * Find unlocked not bound to contest ballots.
	 *
	 * @param electionEventId   the election event id
	 * @param excludedBallotIds the excluded ballot ids
	 * @param pageable          the pageable
	 * @return the page
	 */
	@Query("select b1 from Ballot b1 " + "where b1.electionEvent.id = :electionEventId and b1.id not in (:excludedBallotIds) and b1.status not in ("
			+ LOCKED + ")")
	Page<Ballot> findUnlockedNotBoundToContestBallots(
			@Param("electionEventId")
					String electionEventId,
			@Param("excludedBallotIds")
					List<String> excludedBallotIds, Pageable pageable);

	/**
	 * Find by election event.
	 *
	 * @param electionEvent the election event
	 * @return the list
	 */
	List<Ballot> findByElectionEvent(ElectionEvent electionEvent);

	/**
	 * Find ballot ids for election event.
	 *
	 * @param electionEventId the election event id
	 * @return the list
	 */
	@Query("select b.id from Ballot b " + "where b.electionEvent.id = :electionEventId")
	List<String> findBallotIdsForElectionEvent(
			@Param("electionEventId")
					String electionEventId);

}
