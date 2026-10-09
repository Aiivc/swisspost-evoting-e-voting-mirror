/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.verifyproofs;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
public interface CCRExponentiationProofsVerificationResultRepository
		extends CrudRepository<CCRExponentiationProofsVerificationResultEntity, CCRExponentiationProofsVerificationResultEntityKey> {

	List<CCRExponentiationProofsVerificationResultEntity> findByElectionEventId(String electionEventId);

	List<CCRExponentiationProofsVerificationResultEntity> findByElectionEventIdAndVerificationCardSetId(String electionEventId,
			String verificationCardSetId);

}
