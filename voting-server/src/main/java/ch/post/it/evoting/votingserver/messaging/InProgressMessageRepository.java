/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.messaging;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface InProgressMessageRepository extends CrudRepository<InProgressMessage, InProgressMessageId> {

	@Transactional(isolation = Isolation.SERIALIZABLE)
	Integer countByCorrelationIdAndResponsePayloadIsNotNull(final String correlationId);

	@Transactional(isolation = Isolation.SERIALIZABLE)
	List<InProgressMessage> findAllByCorrelationIdAndResponsePayloadIsNotNull(final String correlationId);

	@Transactional(isolation = Isolation.SERIALIZABLE)
	void deleteAllByCorrelationId(final String correlationId);
}
