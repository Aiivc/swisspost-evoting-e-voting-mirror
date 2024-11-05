/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.messaging;

import java.util.List;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
public interface InProgressMessageRepository extends CrudRepository<InProgressMessage, InProgressMessageId> {

	Integer countByCorrelationIdAndResponsePayloadIsNotNull(final String correlationId);

	List<InProgressMessage> findAllByCorrelationIdAndResponsePayloadIsNotNull(final String correlationId);

	@Transactional
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	List<InProgressMessage> findAllByCorrelationIdOrderByNodeId(final String correlationId);

	@Transactional
	void deleteAllByCorrelationId(final String correlationId);
}
