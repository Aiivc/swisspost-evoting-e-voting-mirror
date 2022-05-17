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

import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBoxType;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;

/**
 * The Interface BallotBoxRepository.
 */
public interface BallotBoxRepository extends JpaRepository<BallotBox, String> {

	/**
	 * Find by election event.
	 *
	 * @param electionEvent the election event
	 * @param pageable      the pageable
	 * @return the page
	 */
	Page<BallotBox> findByElectionEvent(ElectionEvent electionEvent, Pageable pageable);

	/**
	 * Find by election event, by status and by type.
	 *
	 * @param electionEventId the election event id
	 * @param status          the status (New, Locked, ...)
	 * @param type            the type (Regular or Test)
	 * @param pageable        the pageable
	 * @return the page
	 */
	@Query("select bb from BallotBox bb " + "where bb.electionEvent.id = :electionEventId " + "and bb.status = :status AND bb.test = :type")
	Page<BallotBox> findByElectionEventByStatusByType(
			@Param("electionEventId")
					String electionEventId,
			@Param("status")
					Status status,
			@Param("type")
					BallotBoxType type, Pageable pageable);

	/**
	 * Count by election event.
	 *
	 * @param electionEvent the election event
	 * @return the long
	 */
	Long countByElectionEvent(ElectionEvent electionEvent);

	/**
	 * Find not bound to ballot ballot boxes.
	 *
	 * @param electionEventId      the election event id
	 * @param ballotId             the ballot id
	 * @param excludedBallotBoxIds the excluded ballot box ids
	 * @param pageable             the pageable
	 * @return the page
	 */
	@Query("select bb from BallotBox bb " + "where bb.electionEvent.id = :electionEventId "
			+ "and (bb.ballot.id is null or bb.ballot.id = :ballotId) " + "and bb.id not in (:excludedBallotBoxIds)")
	Page<BallotBox> findNotBoundToBallotBallotBoxes(
			@Param("electionEventId")
					String electionEventId,
			@Param("ballotId")
					String ballotId,
			@Param("excludedBallotBoxIds")
					List<String> excludedBallotBoxIds, Pageable pageable);

	/**
	 * Find not bound to ballot ballot boxes.
	 *
	 * @param electionEventId the election event id
	 * @param ballotId        the ballot id
	 * @param pageable        the pageable
	 * @return the page
	 */
	@Query("select bb from BallotBox bb " + "where bb.electionEvent.id = :electionEventId "
			+ "and (bb.ballot.id is null or bb.ballot.id = :ballotId)")
	Page<BallotBox> findNotBoundToBallotBallotBoxes(
			@Param("electionEventId")
					String electionEventId,
			@Param("ballotId")
					String ballotId, Pageable pageable);

	/**
	 * Find not bound to electoral authority ballot boxes.
	 *
	 * @param electionEventId      the election event id
	 * @param electoralAuthorityId the electoral authority id
	 * @param excludedBallotBoxIds the excluded ballot box ids
	 * @param pageable             the pageable
	 * @return the page
	 */
	@Query("select bb from BallotBox bb " + "where bb.electionEvent.id = :electionEventId "
			+ "and (bb.electoralAuthority.id is null or bb.electoralAuthority.id = :electoralAuthorityId) "
			+ "and bb.id not in (:excludedBallotBoxIds)")
	Page<BallotBox> findNotBoundToElectoralAuthorityBallotBoxes(
			@Param("electionEventId")
					String electionEventId,
			@Param("electoralAuthorityId")
					String electoralAuthorityId,
			@Param("excludedBallotBoxIds")
					List<String> excludedBallotBoxIds, Pageable pageable);

	/**
	 * Find not bound to electoral authority ballot boxes.
	 *
	 * @param electionEventId      the election event id
	 * @param electoralAuthorityId the electoral authority id
	 * @param pageable             the pageable
	 * @return the page
	 */
	@Query("select bb from BallotBox bb " + "where bb.electionEvent.id = :electionEventId "
			+ "and (bb.electoralAuthority.id is null or bb.electoralAuthority.id = :electoralAuthorityId) ")
	Page<BallotBox> findNotBoundToElectoralAuthorityBallotBoxes(
			@Param("electionEventId")
					String electionEventId,
			@Param("electoralAuthorityId")
					String electoralAuthorityId, Pageable pageable);

	/**
	 * Find by election event.
	 *
	 * @param electionEvent the election event
	 * @return the list
	 */
	List<BallotBox> findByElectionEvent(ElectionEvent electionEvent);

	/**
	 * Find by election event and status.
	 *
	 * @param electionEventId the election event
	 * @param status
	 * @return the list
	 */
	@Query("select bb from BallotBox bb where bb.electionEvent.id = :electionEventId and bb.status = :status")
	List<BallotBox> findByElectionEventStatus(
			@Param("electionEventId")
					String electionEventId,
			@Param("status")
					Status status);

	/**
	 * Find ballot box ids for election event.
	 *
	 * @param electionEventId the election event id
	 * @return the list
	 */
	@Query("select bb.id from BallotBox bb where bb.electionEvent.id = :electionEventId")
	List<String> findBallotBoxIdsForElectionEvent(
			@Param("electionEventId")
					String electionEventId);

}
