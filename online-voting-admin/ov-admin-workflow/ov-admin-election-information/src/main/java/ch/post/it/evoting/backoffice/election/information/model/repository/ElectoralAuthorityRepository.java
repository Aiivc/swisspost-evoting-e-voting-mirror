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
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;

/**
 * The Interface ElectoralAuthorityRepository.
 */
public interface ElectoralAuthorityRepository extends JpaRepository<ElectoralAuthority, String> {

	/**
	 * Find by election event.
	 *
	 * @param electionEvent the election event
	 * @param pageable      the pageable
	 * @return the page
	 */
	Page<ElectoralAuthority> findByElectionEvent(ElectionEvent electionEvent, Pageable pageable);

	/**
	 * Count by election event.
	 *
	 * @param electionEvent the election event
	 * @return the long
	 */
	Long countByElectionEvent(ElectionEvent electionEvent);

	/**
	 * Find by election event.
	 *
	 * @param electionEvent the election event
	 * @return the list
	 */
	List<ElectoralAuthority> findByElectionEvent(ElectionEvent electionEvent);

	/**
	 * Find electoral authority ids for election event.
	 *
	 * @param electionEventId the election event id
	 * @return the list
	 */
	@Query("select ea.id from ElectoralAuthority ea " + "where ea.electionEvent.id = :electionEventId")
	List<String> findElectoralAuthorityIdsForElectionEvent(
			@Param("electionEventId")
					String electionEventId);

}
