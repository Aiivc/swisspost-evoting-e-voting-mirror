/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.voting;

import java.util.Optional;

import javax.persistence.LockModeType;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VerificationCardStateEntityRepository extends CrudRepository<VerificationCardStateEntity, VerificationCardStatePrimaryKey> {

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	Optional<VerificationCardStateEntity> findById(VerificationCardStatePrimaryKey id);

}
