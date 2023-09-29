/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent;

import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(propagation = Propagation.MANDATORY)
public interface ElectionEventStateRepository extends CrudRepository<ElectionEventStateEntity, Long> {

	@Query("select e from ElectionEventStateEntity e where e.electionEventEntity.electionEventId = ?1")
	Optional<ElectionEventStateEntity> findByElectionEventId(final String electionEventId);

}