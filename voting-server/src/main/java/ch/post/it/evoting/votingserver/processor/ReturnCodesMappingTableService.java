/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.SortedMap;
import java.util.TreeMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.domain.configuration.SetupComponentCMTablePayload;

@Service
public class ReturnCodesMappingTableService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ReturnCodesMappingTableService.class);

	private final ObjectMapper objectMapper;
	private final VerificationCardSetService verificationCardSetService;
	private final ReturnCodesMappingTableRepository returnCodesMappingTableRepository;

	public ReturnCodesMappingTableService(
			final ObjectMapper objectMapper,
			final VerificationCardSetService verificationCardSetService,
			final ReturnCodesMappingTableRepository returnCodesMappingTableRepository) {
		this.objectMapper = objectMapper;
		this.verificationCardSetService = verificationCardSetService;
		this.returnCodesMappingTableRepository = returnCodesMappingTableRepository;
	}

	/**
	 * Saves the return codes mapping table.
	 *
	 * @param setupComponentCMTablePayload the request payload. Must be non-null.
	 * @throws UncheckedIOException if an error occurs while serializing the return code mapping table.
	 */
	@Transactional
	public void saveReturnCodesMappingTable(final SetupComponentCMTablePayload setupComponentCMTablePayload) {
		checkNotNull(setupComponentCMTablePayload);

		final String electionEventId = setupComponentCMTablePayload.getElectionEventId();
		final String verificationCardSetId = setupComponentCMTablePayload.getVerificationCardSetId();
		final VerificationCardSetEntity verificationCardSetEntity = verificationCardSetService.getVerificationCardSetEntity(verificationCardSetId);

		final byte[] serializedReturnCodesMappingTable;
		try {
			serializedReturnCodesMappingTable = objectMapper.writeValueAsBytes(
					new TreeMap<>(setupComponentCMTablePayload.getReturnCodesMappingTable()));
		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException(
					String.format("Failed to serialize return codes mapping table. [electionEventId: %s, verificationCardSetId: %s]", electionEventId,
							verificationCardSetId), e);
		}
		final ReturnCodesMappingTableEntity returnCodesMappingTableEntity = new ReturnCodesMappingTableEntity(verificationCardSetEntity,
				serializedReturnCodesMappingTable);

		returnCodesMappingTableRepository.save(returnCodesMappingTableEntity);
		LOGGER.info("Return codes mapping table successfully saved. [electionEventId: {}, verificationCardSetId: {}]", electionEventId,
				verificationCardSetId);
	}

	@Transactional
	public SortedMap<String, String> getReturnCodesMappingTable(final String verificationCardSetId) {
		validateUUID(verificationCardSetId);

		final byte[] returnCodesMappingTableBytes = returnCodesMappingTableRepository.findById(verificationCardSetId)
				.orElseThrow(() -> new IllegalStateException(
						String.format("Return codes mapping table not found. [verificationCardSetId: %s]", verificationCardSetId)))
				.getReturnCodesMappingTable();

		final SortedMap<String, String> returnCodesMappingTable;
		try {
			returnCodesMappingTable = objectMapper.readValue(returnCodesMappingTableBytes, new TypeReference<>() {
			});
		} catch (final IOException e) {
			throw new UncheckedIOException(
					String.format("Failed to deserialize return codes mapping table. [verificationCardSetId: %s]", verificationCardSetId), e);
		}

		LOGGER.info("Successfully retrieved return codes mapping table. [verificationCardSetId: {}]", verificationCardSetId);
		return returnCodesMappingTable;
	}

}
