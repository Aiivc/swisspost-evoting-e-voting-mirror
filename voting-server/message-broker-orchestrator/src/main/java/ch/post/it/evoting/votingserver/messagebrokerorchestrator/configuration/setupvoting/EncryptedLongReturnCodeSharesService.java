/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.messagebrokerorchestrator.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.ControlComponentConstants.NODE_IDS;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.returncodes.ControlComponentCodeSharesPayload;
import ch.post.it.evoting.domain.configuration.setupvoting.ComputingStatus;

@Service
public class EncryptedLongReturnCodeSharesService {

	private final EncLongCodeShareRepository encLongCodeShareRepository;

	private final ObjectMapper objectMapper;

	public EncryptedLongReturnCodeSharesService(EncLongCodeShareRepository encLongCodeShareRepository, ObjectMapper objectMapper) {
		this.encLongCodeShareRepository = encLongCodeShareRepository;
		this.objectMapper = objectMapper;
	}

	@Transactional
	public List<ControlComponentCodeSharesPayload> getEncLongCodeShares(String electionEventId, String verificationCardSetId, int chunkId) {

		List<EncLongCodeShareEntity> encLongCodeShareEntities = encLongCodeShareRepository.findAllByElectionEventIdAndVerificationCardSetIdAndChunkId(
				electionEventId, verificationCardSetId, chunkId);

		int numberOfEncLongCodeShares = encLongCodeShareEntities.size();
		int numberOfControlComponents = NODE_IDS.size();

		if(numberOfEncLongCodeShares % numberOfControlComponents != 0 ) {
			throw new IllegalStateException(String.format("The number of enc long code shares doesn't match the number of nodes. [numberOfEncLongCodeShares: %s, numberOfControlComponents: %s]", numberOfEncLongCodeShares, numberOfControlComponents));
		}

		return encLongCodeShareEntities.stream().map(e -> {
			byte[] bytes = e.getEncLongCodeShare();
			try {
				return objectMapper.readValue(bytes, ControlComponentCodeSharesPayload.class);
			} catch (IOException ex) {
				throw new UncheckedIOException(ex);
			}
		}).toList();
	}

	@Transactional
	public ComputingStatus getEncLongCodeSharesComputingStatus(String electionEventId, String verificationCardSetId, int chunkCount) {

		int actualCount = encLongCodeShareRepository.findAllByElectionEventIdAndVerificationCardSetId(
				electionEventId, verificationCardSetId).size();

		int expectedCount = NODE_IDS.size() * chunkCount;

		if (actualCount < expectedCount) {
			return ComputingStatus.COMPUTING;
		} else if (actualCount == expectedCount) {
			return ComputingStatus.COMPUTED;
		} else {
			return ComputingStatus.COMPUTING_ERROR;
		}
	}

	public void saveControlComponentCodeSharesPayload(ControlComponentCodeSharesPayload controlComponentCodeSharesPayload) {

		String electionEventId = controlComponentCodeSharesPayload.getElectionEventId();
		String verificationCardSetId = controlComponentCodeSharesPayload.getVerificationCardSetId();
		int chunkId = controlComponentCodeSharesPayload.getChunkId();
		int nodeId = controlComponentCodeSharesPayload.getNodeId();

		byte[] bytes;
		try {
			bytes = objectMapper.writeValueAsBytes(controlComponentCodeSharesPayload);
		} catch (JsonProcessingException e) {
			throw new UncheckedIOException(e);
		}

		EncLongCodeShareEntity encLongCodeShareEntity = new EncLongCodeShareEntity(electionEventId, verificationCardSetId, chunkId, nodeId, bytes);
		encLongCodeShareRepository.save(encLongCodeShareEntity);
	}
}
