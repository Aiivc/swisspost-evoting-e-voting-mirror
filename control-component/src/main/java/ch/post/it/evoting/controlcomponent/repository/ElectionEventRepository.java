/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.repository;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.controlcomponent.domain.ElectionEventEntity;

@Repository
@Transactional(propagation = Propagation.MANDATORY)
public interface ElectionEventRepository extends CrudRepository<ElectionEventEntity, Long> {

	Optional<ElectionEventEntity> findByElectionEventId(final String electionEventId);

	boolean existsByElectionEventId(final String electionEventId);
}
