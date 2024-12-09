/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.controlcomponent.domain.EncryptedVerifiableVoteEntity;

@Repository
@Transactional(readOnly = true)
public interface EncryptedVerifiableVoteRepository extends CrudRepository<EncryptedVerifiableVoteEntity, String> {

	@Query("select e from EncryptedVerifiableVoteEntity e "
			+ "where e.verificationCardEntity.verificationCardSetEntity.verificationCardSetId = ?1 "
			+ "and e.verificationCardEntity.verificationCardStateEntity.confirmed = true")
	List<EncryptedVerifiableVoteEntity> findAllConfirmedByVerificationCardSetId(final String verificationCardSetId);

}
