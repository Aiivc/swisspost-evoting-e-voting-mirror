/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.controlcomponent.domain.LongVoteCastReturnCodesShareEntity;
import ch.post.it.evoting.controlcomponent.domain.LongVoteCastReturnCodesShareEntityKey;

@Repository
@Transactional(readOnly = true)
public interface LongVoteCastReturnCodesShareRepository extends CrudRepository<LongVoteCastReturnCodesShareEntity, LongVoteCastReturnCodesShareEntityKey> {

	List<LongVoteCastReturnCodesShareEntity> findAllByVerificationCardIdAndConfirmationKey(final String verificationCardId,
			final String confirmationKey);

	boolean existsByVerificationCardIdAndConfirmationKey(final String verificationCardId, final String confirmationKey);

}
