/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.messaging;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableSet;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;

@Service
public class InProgressMessageService {
	private final InProgressMessageRepository inProgressMessageRepository;

	public InProgressMessageService(final InProgressMessageRepository inProgressMessageRepository) {
		this.inProgressMessageRepository = inProgressMessageRepository;
	}

	public void storeRequests(final String correlationId, final ImmutableSet<Integer> nodes, final String requestMessageType,
			final String contextId) {
		checkNotNull(correlationId);
		checkArgument(ControlComponentNode.ids().containsAll(nodes));
		checkNotNull(requestMessageType);
		checkNotNull(contextId);

		final ImmutableList<InProgressMessage> inProgressMessages = nodes.stream()
				.map(nodeId -> new InProgressMessage(correlationId, nodeId, requestMessageType, contextId))
				.collect(toImmutableList());

		inProgressMessageRepository.saveAll(inProgressMessages);
	}

	public void storeResponse(final String correlationId, final int nodeId, final ImmutableByteArray payload, final String responseMessageType) {
		checkNotNull(correlationId);
		checkArgument(ControlComponentNode.ids().contains(nodeId));
		checkNotNull(payload);
		checkNotNull(responseMessageType);

		final InProgressMessage inProgressMessage = inProgressMessageRepository.findById(new InProgressMessageId(correlationId, nodeId))
				.orElseThrow(() -> new IllegalArgumentException(
						String.format("Unable to find the InProgressMessage. [correlationId: %s, nodeId: %s]", correlationId, nodeId)));

		inProgressMessage.setResponsePayload(payload);
		inProgressMessage.setResponseMessageType(responseMessageType);
		inProgressMessageRepository.save(inProgressMessage);
	}

	public int countAllInProgressMessagesWithResponsePayload(final String correlationId) {
		checkNotNull(correlationId);
		return inProgressMessageRepository.countByCorrelationIdAndResponsePayloadIsNotNull(correlationId);
	}

	public ImmutableList<InProgressMessage> getAllNodesResponses(final String correlationId) {
		checkNotNull(correlationId);
		return ImmutableList.from(inProgressMessageRepository.findAllByCorrelationIdAndResponsePayloadIsNotNull(correlationId));
	}

	public void removeInProgressMessage(final String correlationId, final int nodeId) {
		checkNotNull(correlationId);
		checkArgument(ControlComponentNode.ids().contains(nodeId));

		final InProgressMessageId inProgressMessageId = new InProgressMessageId(correlationId, nodeId);
		inProgressMessageRepository.deleteById(inProgressMessageId);
	}

	public void removeInProgressMessages(final String correlationId) {
		checkNotNull(correlationId);
		inProgressMessageRepository.deleteAllByCorrelationId(correlationId);
	}

	@Transactional // Required otherwise foreign entity is detached during the save operation.
	public void setDetectedForAggregation(final String correlationId) {
		checkNotNull(correlationId);

		final List<InProgressMessage> inProgressMessages = inProgressMessageRepository.findAllByCorrelationIdAndResponsePayloadIsNotNull(
				correlationId);

		inProgressMessages.forEach(InProgressMessage::setDetectedForAggregation);

		inProgressMessageRepository.saveAll(inProgressMessages);
	}

	public ImmutableList<InProgressMessage> findAggregateReadyMessages() {
		return ImmutableList.from(inProgressMessageRepository.findAggregateReadyMessages(ControlComponentNode.ids().size()));
	}
}
