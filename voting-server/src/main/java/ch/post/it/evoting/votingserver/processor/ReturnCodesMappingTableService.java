/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.UncheckedIOException;
import java.util.List;
import java.util.Optional;
import java.util.SortedMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.domain.configuration.SetupComponentCMTablePayload;

@Service
public class ReturnCodesMappingTableService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ReturnCodesMappingTableService.class);

	private final VerificationCardSetService verificationCardSetService;
	private final ReturnCodesMappingTableRepository returnCodesMappingTableRepository;

	public ReturnCodesMappingTableService(
			final VerificationCardSetService verificationCardSetService,
			final ReturnCodesMappingTableRepository returnCodesMappingTableRepository) {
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

		final SortedMap<String, String> returnCodesMappingTable = setupComponentCMTablePayload.getReturnCodesMappingTable();

		final List<ReturnCodesMappingTableEntryEntity> returnCodesMappingTableEntryEntities = returnCodesMappingTable.entrySet().stream()
				.map(entry -> new ReturnCodesMappingTableEntryEntity(verificationCardSetEntity, entry.getKey(), entry.getValue()))
				.toList();

		returnCodesMappingTableRepository.saveAll(returnCodesMappingTableEntryEntities);
		LOGGER.info("Return codes mapping table successfully saved. [electionEventId: {}, verificationCardSetId: {}]", electionEventId,
				verificationCardSetId);
	}

	@Transactional
	public Optional<String> getEncryptedShortReturnCode(final String verificationCardSetId, final String hashLongReturnCode) {
		validateUUID(verificationCardSetId);
		checkNotNull(hashLongReturnCode);

		return returnCodesMappingTableRepository.findByHashedLongReturnCode(verificationCardSetId, hashLongReturnCode);
	}

}
