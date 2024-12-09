/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.controlcomponent.domain.VerificationCardSetEntity;

@Repository
@Transactional(readOnly = true)
public interface VerificationCardSetRepository extends CrudRepository<VerificationCardSetEntity, String> {

	@Query("select e from VerificationCardSetEntity e where e.electionEventEntity.electionEventId = ?1")
	List<VerificationCardSetEntity> findAllByElectionEventId(final String electionEventId);

}
