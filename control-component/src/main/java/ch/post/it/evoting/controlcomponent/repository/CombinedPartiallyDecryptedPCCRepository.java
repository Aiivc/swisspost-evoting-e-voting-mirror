/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.controlcomponent.domain.CombinedPartiallyDecryptedPCCEntity;

@Repository
@Transactional(readOnly = true)
public interface CombinedPartiallyDecryptedPCCRepository extends CrudRepository<CombinedPartiallyDecryptedPCCEntity, Long> {

	@Query("select e from CombinedPartiallyDecryptedPCCEntity e where e.verificationCardEntity.verificationCardId = ?1")
	Optional<CombinedPartiallyDecryptedPCCEntity> findByVerificationCardId(final String verificationCardId);

}
