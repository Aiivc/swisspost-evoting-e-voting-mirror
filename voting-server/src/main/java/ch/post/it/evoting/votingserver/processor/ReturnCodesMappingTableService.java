/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.domain.configuration.SetupComponentCMTablePayload;

@Service
public class ReturnCodesMappingTableService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ReturnCodesMappingTableService.class);

	private final VerificationCardSetService verificationCardSetService;
	private final ReturnCodesMappingTableRepository returnCodesMappingTableRepository;
	private final int batchSize;

	@PersistenceContext
	private EntityManager entityManager;

	public ReturnCodesMappingTableService(
			final VerificationCardSetService verificationCardSetService,
			final ReturnCodesMappingTableRepository returnCodesMappingTableRepository,
			@Value("${spring.jpa.properties.hibernate.jdbc.batch_size}")
			final int batchSize) {
		this.verificationCardSetService = verificationCardSetService;
		this.returnCodesMappingTableRepository = returnCodesMappingTableRepository;
		this.batchSize = batchSize;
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
		final Iterator<Map.Entry<String, String>> iterator = returnCodesMappingTable.entrySet().iterator();

		// Save the CMTable in batches
		List<ReturnCodesMappingTableEntryEntity> entities = new ArrayList<>(batchSize);
		for (int i = 0; i < returnCodesMappingTable.size(); i++) {
			final Map.Entry<String, String> entry = iterator.next();
			entities.add(new ReturnCodesMappingTableEntryEntity(verificationCardSetEntity, entry.getKey(), entry.getValue()));
			if (entities.size() == batchSize || !iterator.hasNext()) {
				returnCodesMappingTableRepository.saveAll(entities);
				entityManager.flush();
				entityManager.clear();
				entities = new ArrayList<>(batchSize);
			}
		}
		entityManager.flush();
		entityManager.clear();

		LOGGER.info("Return codes mapping table successfully saved. [electionEventId: {}, verificationCardSetId: {}, chunkId: {}]", electionEventId,
				verificationCardSetId, setupComponentCMTablePayload.getChunkId());
	}

	@Transactional
	public Optional<String> getEncryptedShortReturnCode(final String verificationCardSetId, final String hashLongReturnCode) {
		validateUUID(verificationCardSetId);
		checkNotNull(hashLongReturnCode);

		return returnCodesMappingTableRepository.findByHashedLongReturnCode(verificationCardSetId, hashLongReturnCode);
	}

}
