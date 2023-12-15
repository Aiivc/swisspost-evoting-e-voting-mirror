/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.orchestrator.configuration.setupvoting;

import static ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants.NODE_IDS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.domain.configuration.setupvoting.ComputingStatus;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.ControlComponentCodeSharesPayload;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.SetupComponentVerificationDataPayload;
import ch.post.it.evoting.votingserver.orchestrator.messaging.MessageHandler;
import ch.post.it.evoting.votingserver.orchestrator.messaging.Serializer;

@Service
public class EncryptedLongReturnCodeSharesService {

	private static final Logger LOGGER = LoggerFactory.getLogger(EncryptedLongReturnCodeSharesService.class);

	private final MessageHandler messageHandler;
	private final EncLongCodeShareRepository encLongCodeShareRepository;
	private final Serializer serializer;

	public EncryptedLongReturnCodeSharesService(
			final MessageHandler messageHandler,
			final EncLongCodeShareRepository encLongCodeShareRepository,
			final Serializer serializer) {
		this.messageHandler = messageHandler;
		this.encLongCodeShareRepository = encLongCodeShareRepository;
		this.serializer = serializer;
	}

	@Transactional
	public List<ControlComponentCodeSharesPayload> getEncLongCodeShares(final String electionEventId, final String verificationCardSetId,
			final int chunkId) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);
		checkArgument(chunkId >= 0);

		final List<EncLongCodeShareEntity> encLongCodeShareEntities = encLongCodeShareRepository.findByElectionEventIdAndVerificationCardSetIdAndChunkId(
				electionEventId, verificationCardSetId, chunkId);

		final int numberOfEncLongCodeShares = encLongCodeShareEntities.size();
		final int numberOfControlComponents = NODE_IDS.size();

		if (numberOfEncLongCodeShares % numberOfControlComponents != 0) {
			throw new IllegalStateException(String.format(
					"The number of enc long code shares doesn't match the number of nodes. [numberOfEncLongCodeShares: %s, numberOfControlComponents: %s]",
					numberOfEncLongCodeShares, numberOfControlComponents));
		}

		return encLongCodeShareEntities.stream()
				.map(encLongCodeShareEntity -> {
					final byte[] bytes = encLongCodeShareEntity.getEncLongCodeShare();
					return serializer.deserialize(bytes, ControlComponentCodeSharesPayload.class);
				})
				.toList();
	}

	@Transactional
	public ComputingStatus getEncLongCodeSharesComputingStatus(final String electionEventId, final String verificationCardSetId,
			final int chunkCount) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);
		checkArgument(chunkCount >= 0);

		final int expectedCount = NODE_IDS.size() * chunkCount;
		final long actualCount = encLongCodeShareRepository.countByElectionEventIdAndVerificationCardSetId(electionEventId, verificationCardSetId);

		LOGGER.debug("Asked for computing status. [electionEventId: {}, verificationCardSetId: {}, expectedCount: {}, actualCount: {}]",
				electionEventId, verificationCardSetId, expectedCount, actualCount);

		if (actualCount < expectedCount) {
			return ComputingStatus.COMPUTING;
		} else if (actualCount == expectedCount) {
			return ComputingStatus.COMPUTED;
		} else {
			return ComputingStatus.COMPUTING_ERROR;
		}
	}

	@Transactional
	public void saveControlComponentCodeSharesPayload(final ControlComponentCodeSharesPayload controlComponentCodeSharesPayload) {
		checkNotNull(controlComponentCodeSharesPayload);

		final String electionEventId = controlComponentCodeSharesPayload.getElectionEventId();
		final String verificationCardSetId = controlComponentCodeSharesPayload.getVerificationCardSetId();
		final int chunkId = controlComponentCodeSharesPayload.getChunkId();
		final int nodeId = controlComponentCodeSharesPayload.getNodeId();

		final byte[] encLongCodeShare = serializer.serialize(controlComponentCodeSharesPayload);

		final EncLongCodeShareEntity encLongCodeShareEntity = new EncLongCodeShareEntity(electionEventId, verificationCardSetId, chunkId, nodeId,
				encLongCodeShare);
		encLongCodeShareRepository.save(encLongCodeShareEntity);

		LOGGER.debug("Saved enc long code share entity. [electionEventId: {}, verificationCardSetId: {}, chunkId: {}, nodeId: {}]",
				electionEventId, verificationCardSetId, chunkId, nodeId);
	}

	@Transactional
	public void onRequest(final SetupComponentVerificationDataPayload setupComponentVerificationDataPayload) {
		checkNotNull(setupComponentVerificationDataPayload);

		messageHandler.sendMessage(setupComponentVerificationDataPayload);
	}

	@Transactional
	public void onResponse(final String correlationId, final ControlComponentCodeSharesPayload controlComponentCodeSharesPayload) {
		checkNotNull(correlationId);
		checkNotNull(controlComponentCodeSharesPayload);

		saveControlComponentCodeSharesPayload(controlComponentCodeSharesPayload);

		final String contextId = getContextId(controlComponentCodeSharesPayload);

		LOGGER.info("Received and saved EncLongCodeShares calculation response. [contextId: {}, correlationId: {}]", contextId, correlationId);
	}

	public MessageHandler.ResponseMessageData extractMessageData(final ControlComponentCodeSharesPayload controlComponentCodeSharesPayload) {
		checkNotNull(controlComponentCodeSharesPayload);

		final int nodeId = controlComponentCodeSharesPayload.getNodeId();
		final String contextId = getContextId(controlComponentCodeSharesPayload);

		return new MessageHandler.ResponseMessageData(controlComponentCodeSharesPayload.getElectionEventId(), nodeId, contextId);
	}

	public ControlComponentCodeSharesPayload deserialize(final byte[] messageBytes) {
		checkNotNull(messageBytes);
		final byte[] messageBytesCopy = Arrays.copyOf(messageBytes, messageBytes.length);

		return serializer.deserialize(messageBytesCopy, ControlComponentCodeSharesPayload.class);
	}

	private String getContextId(final ControlComponentCodeSharesPayload controlComponentCodeSharesPayload) {
		checkNotNull(controlComponentCodeSharesPayload);

		final String electionEventId = controlComponentCodeSharesPayload.getElectionEventId();
		final String verificationCardSetId = controlComponentCodeSharesPayload.getVerificationCardSetId();
		final int chunkId = controlComponentCodeSharesPayload.getChunkId();

		return String.join("-", Arrays.asList(electionEventId, verificationCardSetId, String.valueOf(chunkId)));
	}
}
