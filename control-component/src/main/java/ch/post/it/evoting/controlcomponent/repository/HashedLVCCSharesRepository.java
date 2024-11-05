/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.controlcomponent.domain.HashedLVCCSharesEntity;

@Repository
@Transactional(readOnly = true)
public interface HashedLVCCSharesRepository extends CrudRepository<HashedLVCCSharesEntity, Long> {

	@Query("select e from HashedLVCCSharesEntity e where e.verificationCardEntity.verificationCardId = ?1")
	Optional<HashedLVCCSharesEntity> findByVerificationCardId(final String verificationCardId);

}
