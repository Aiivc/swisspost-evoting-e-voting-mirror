/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;

/**
 * The Interface ElectionEventCountersRepository.
 */
@Repository
public interface ElectionEventCountersRepository extends JpaRepository<ElectionEventCounters, String> {

	/**
	 * Find by election event id.
	 *
	 * @param electionEventId the election event id
	 * @return the election event counters
	 */
	ElectionEventCounters findByElectionEventId(final String electionEventId);
}
