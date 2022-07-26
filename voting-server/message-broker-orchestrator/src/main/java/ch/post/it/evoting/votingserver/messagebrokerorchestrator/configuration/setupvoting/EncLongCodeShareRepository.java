/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.messagebrokerorchestrator.configuration.setupvoting;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(propagation = Propagation.MANDATORY)
public interface EncLongCodeShareRepository extends CrudRepository<EncLongCodeShareEntity, Long> {

	List<EncLongCodeShareEntity> findAllByElectionEventIdAndVerificationCardSetId(final String electionEventId, final String verificationCardSetId);

	List<EncLongCodeShareEntity> findAllByElectionEventIdAndVerificationCardSetIdAndChunkId(final String electionEventId,
			final String verificationCardSetId, int chunkId);

}
