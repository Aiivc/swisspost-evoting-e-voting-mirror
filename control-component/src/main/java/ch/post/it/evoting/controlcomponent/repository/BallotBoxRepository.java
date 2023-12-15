/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.repository;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.controlcomponent.domain.BallotBoxEntity;
import ch.post.it.evoting.controlcomponent.domain.VerificationCardSetEntity;

@Repository
@Transactional(propagation = Propagation.MANDATORY)
public interface BallotBoxRepository extends CrudRepository<BallotBoxEntity, Long> {

	Optional<BallotBoxEntity> findByBallotBoxId(final String ballotBoxId);

	boolean existsByBallotBoxId(final String ballotBoxId);

	Optional<BallotBoxEntity> findByVerificationCardSetEntity(final VerificationCardSetEntity verificationCardSetEntity);

}
