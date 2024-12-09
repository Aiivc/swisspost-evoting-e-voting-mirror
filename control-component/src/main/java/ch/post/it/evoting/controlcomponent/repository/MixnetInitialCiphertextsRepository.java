/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.controlcomponent.domain.MixnetInitialCiphertextsEntity;

@Repository
@Transactional(readOnly = true)
public interface MixnetInitialCiphertextsRepository extends CrudRepository<MixnetInitialCiphertextsEntity, String> {

	@Query("select e from MixnetInitialCiphertextsEntity e where e.electionEventEntity.electionEventId = ?1 and e.ballotBoxId = ?2")
	Optional<MixnetInitialCiphertextsEntity> findByElectionEventIdAndBallotBoxId(final String electionEventId, final String ballotBoxId);
}
