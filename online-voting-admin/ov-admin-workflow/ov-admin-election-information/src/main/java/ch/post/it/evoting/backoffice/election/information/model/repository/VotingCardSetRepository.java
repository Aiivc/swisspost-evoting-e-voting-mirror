/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;

/**
 * The Interface VotingCardSetRepository.
 */
public interface VotingCardSetRepository extends JpaRepository<VotingCardSet, String> {

	/**
	 * Find by election event.
	 *
	 * @param electionEvent the election event
	 * @param pageable      the pageable
	 * @return the page
	 */
	Page<VotingCardSet> findByElectionEvent(ElectionEvent electionEvent, Pageable pageable);

	/**
	 * Count by election event.
	 *
	 * @param electionEvent the election event
	 * @return the long
	 */
	Long countByElectionEvent(ElectionEvent electionEvent);

	/**
	 * Find not bound to ballot box - voting card sets.
	 *
	 * @param electionEventId          the election event id
	 * @param ballotBoxId              the ballot box id
	 * @param excludedVotingCardSetIds the excluded voting card set ids
	 * @param pageable                 the pageable
	 * @return the page
	 */
	@Query("select vcs from VotingCardSet vcs " + "where vcs.electionEvent.id = :electionEventId "
			+ "and (vcs.ballotBox.id is null or vcs.ballotBox.id = :ballotBoxId) " + "and vcs.id not in (:excludedVotingCardSetIds)")
	Page<VotingCardSet> findNotBoundToBallotBoxVotingCardSets(
			@Param("electionEventId")
					String electionEventId,
			@Param("ballotBoxId")
					String ballotBoxId,
			@Param("excludedVotingCardSetIds")
					List<String> excludedVotingCardSetIds, Pageable pageable);

	/**
	 * Find not bound to ballot box - voting card sets.
	 *
	 * @param electionEventId the election event id
	 * @param ballotBoxId     the ballot box id
	 * @param pageable        the pageable
	 * @return the page
	 */
	@Query("select vcs from VotingCardSet vcs " + "where vcs.electionEvent.id = :electionEventId "
			+ "and (vcs.ballotBox.id is null or vcs.ballotBox.id = :ballotBoxId)")
	Page<VotingCardSet> findNotBoundToBallotBoxVotingCardSets(
			@Param("electionEventId")
					String electionEventId,
			@Param("ballotBoxId")
					String ballotBoxId, Pageable pageable);

	/**
	 * Find by election event.
	 *
	 * @param electionEvent the election event
	 * @return the list
	 */
	List<VotingCardSet> findByElectionEvent(ElectionEvent electionEvent);

	/**
	 * Find voting card set ids for election event.
	 *
	 * @param electionEventId the election event id
	 * @return the list
	 */
	@Query("select vcs.id from VotingCardSet vcs " + "where vcs.electionEvent.id = :electionEventId")
	List<String> findVotingCardSetIdsForElectionEvent(
			@Param("electionEventId")
					String electionEventId);

}
