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

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.validations.FailedValidationException;
import ch.post.it.evoting.domain.configuration.SetupComponentCMTablePayload;

/**
 * Saves and retrieves the return codes mapping table.
 */
@Service
public class ReturnCodesMappingTableService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ReturnCodesMappingTableService.class);

	private final ObjectMapper objectMapper;
	private final ReturnCodesMappingTableRepository returnCodesMappingTableRepository;

	public ReturnCodesMappingTableService(
			final ObjectMapper objectMapper,
			final ReturnCodesMappingTableRepository returnCodesMappingTableRepository) {
		this.objectMapper = objectMapper;
		this.returnCodesMappingTableRepository = returnCodesMappingTableRepository;
	}

	/**
	 * Saves the return codes mapping table.
	 *
	 * @param setupComponentCMTablePayload the request payload. Must be non-null.
	 * @throws UncheckedIOException if an error occurs while serializing the return code mapping table.
	 */
	public void saveReturnCodesMappingTable(final SetupComponentCMTablePayload setupComponentCMTablePayload) {
		checkNotNull(setupComponentCMTablePayload);

		final ReturnCodesMappingTableEntity returnCodesMappingTableEntity = new ReturnCodesMappingTableEntity();

		returnCodesMappingTableEntity.setVerificationCardSetId(setupComponentCMTablePayload.getVerificationCardSetId());
		returnCodesMappingTableEntity.setElectionEventId(setupComponentCMTablePayload.getElectionEventId());

		final byte[] serializedReturnCodesMappingTable;
		try {
			serializedReturnCodesMappingTable = objectMapper.writeValueAsBytes(
					new TreeMap<>(setupComponentCMTablePayload.getReturnCodesMappingTable()));
		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException("Failed to serialize return codes mapping table.", e);
		}
		returnCodesMappingTableEntity.setMappingTable(serializedReturnCodesMappingTable);

		// save return codes mapping table in vote verification
		returnCodesMappingTableRepository.save(returnCodesMappingTableEntity);
		LOGGER.info("Return codes mapping table successfully saved in vote verification. [electionEventId: {}, verificationCardSetId: {}]",
				returnCodesMappingTableEntity.getElectionEventId(), returnCodesMappingTableEntity.getVerificationCardSetId());
	}

	/**
	 * Retrieves the return codes mapping table for given a verification card set id.
	 *
	 * @param verificationCardSetId the verification card set id. Must be non-null and a valid UUID.
	 * @return the return codes mapping table.
	 * @throws FailedValidationException if {@code verificationCardSetId} is invalid.
	 */
	public SortedMap<String, String> retrieveReturnCodesMappingTable(final String verificationCardSetId) {
		validateUUID(verificationCardSetId);

		final ReturnCodesMappingTableEntity returnCodesMappingTableEntity = returnCodesMappingTableRepository.findById(verificationCardSetId)
				.orElseThrow(() -> new IllegalStateException(
						String.format("No return codes mapping table found. [verificationCardSetId: %s]", verificationCardSetId)));

		try {
			return objectMapper.readValue(returnCodesMappingTableEntity.getMappingTable(), new TypeReference<TreeMap<String, String>>() {
			});
		} catch (final IOException e) {
			throw new UncheckedIOException(
					String.format("Cannot deserialize the return codes mapping table. [electionEventId: %s, verificationCardSetId: %s]",
							returnCodesMappingTableEntity.getElectionEventId(), returnCodesMappingTableEntity.getVerificationCardSetId()), e);
		}
	}

}
