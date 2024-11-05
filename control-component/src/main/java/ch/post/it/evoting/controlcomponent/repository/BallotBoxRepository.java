/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.controlcomponent.domain.BallotBoxEntity;

@Repository
@Transactional(readOnly = true)
public interface BallotBoxRepository extends CrudRepository<BallotBoxEntity, Long> {

	Optional<BallotBoxEntity> findByBallotBoxId(final String ballotBoxId);

	boolean existsByBallotBoxId(final String ballotBoxId);

	@Query("select e from BallotBoxEntity e where e.verificationCardSetEntity.verificationCardSetId = ?1")
	Optional<BallotBoxEntity> findByVerificationCardSetId(final String verificationCardSetId);

}
