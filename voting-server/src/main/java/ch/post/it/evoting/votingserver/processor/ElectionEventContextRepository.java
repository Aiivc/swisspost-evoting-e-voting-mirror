/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor;

import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Repository for handling ElectionEventContext entities
 */
@Repository
@Transactional(propagation = Propagation.MANDATORY)
public interface ElectionEventContextRepository extends CrudRepository<ElectionEventContextEntity, Long> {

	@Query("select e from ElectionEventContextEntity e where e.electionEventEntity.electionEventId = ?1")
	Optional<ElectionEventContextEntity> findByElectionEventId(final String electionEventId);

}
