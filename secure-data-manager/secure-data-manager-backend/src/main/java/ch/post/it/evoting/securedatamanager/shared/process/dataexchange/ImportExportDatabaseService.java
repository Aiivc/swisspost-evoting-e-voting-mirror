/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.dataexchange;

import static com.google.common.base.Preconditions.checkNotNull;
import static java.nio.file.Files.readAllBytes;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.securedatamanager.shared.Constants.DBDUMP_FILE_NAME;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.domain.tally.BallotBoxStatus;
import ch.post.it.evoting.evotinglibraries.domain.caching.GqGroupCacheWarmer;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.caching.GqGroupCacheWarmUpProperties;
import ch.post.it.evoting.securedatamanager.shared.Constants;
import ch.post.it.evoting.securedatamanager.shared.process.BallotBoxEntity;
import ch.post.it.evoting.securedatamanager.shared.process.BallotBoxStateEntity;
import ch.post.it.evoting.securedatamanager.shared.process.BallotBoxStateRepository;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventEntity;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventRepository;
import ch.post.it.evoting.securedatamanager.shared.process.ElectoralBoardEntity;
import ch.post.it.evoting.securedatamanager.shared.process.ElectoralBoardRepository;
import ch.post.it.evoting.securedatamanager.shared.process.Status;
import ch.post.it.evoting.securedatamanager.shared.process.VerificationCardSetEntity;
import ch.post.it.evoting.securedatamanager.shared.process.VerificationCardSetRepository;
import ch.post.it.evoting.securedatamanager.shared.process.VerificationCardSetStateEntity;
import ch.post.it.evoting.securedatamanager.shared.process.VerificationCardSetStateRepository;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowLog;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowLogRepository;

@Service
public class ImportExportDatabaseService {

	public static final String SDM = "sdm_";

	private static final Logger LOGGER = LoggerFactory.getLogger(ImportExportDatabaseService.class);

	private final JsonMapper jsonMapper;
	private final WorkflowLogRepository workflowLogRepository;
	private final ElectionEventRepository electionEventRepository;
	private final BallotBoxStateRepository ballotBoxStateRepository;
	private final ElectoralBoardRepository electoralBoardRepository;
	private final GqGroupCacheWarmUpProperties gqGroupCacheWarmUpProperties;
	private final VerificationCardSetRepository verificationCardSetRepository;
	private final VerificationCardSetStateRepository verificationCardSetStateRepository;

	@PersistenceContext
	private EntityManager entityManager;

	@SuppressWarnings("java:S107")
	public ImportExportDatabaseService(
			final JsonMapper jsonMapper,
			final WorkflowLogRepository workflowLogRepository,
			final ElectionEventRepository electionEventRepository,
			final BallotBoxStateRepository ballotBoxStateRepository,
			final ElectoralBoardRepository electoralBoardRepository,
			final GqGroupCacheWarmUpProperties gqGroupCacheWarmUpProperties,
			final VerificationCardSetRepository verificationCardSetRepository,
			final VerificationCardSetStateRepository verificationCardSetStateRepository) {
		this.jsonMapper = jsonMapper;
		this.workflowLogRepository = workflowLogRepository;
		this.electionEventRepository = electionEventRepository;
		this.ballotBoxStateRepository = ballotBoxStateRepository;
		this.electoralBoardRepository = electoralBoardRepository;
		this.gqGroupCacheWarmUpProperties = gqGroupCacheWarmUpProperties;
		this.verificationCardSetRepository = verificationCardSetRepository;
		this.verificationCardSetStateRepository = verificationCardSetStateRepository;
	}

	/**
	 * Exports the database entities related to the specified election event ID into a dump file located in the provided temporary target directory
	 * path.
	 *
	 * @param temporaryTargetDirectoryPath the path to the temporary directory where the database dump file will be created, must not be null.
	 * @param electionEventId              the ID of the election event for which the database entities are being exported, must be a valid UUID.
	 * @throws NullPointerException      if the temporary target directory path is null.
	 * @throws FailedValidationException if the election event ID is not a valid UUID.
	 */
	public void exportDatabase(final Path temporaryTargetDirectoryPath, final String electionEventId) {
		checkNotNull(temporaryTargetDirectoryPath);
		validateUUID(electionEventId);

		final Path databaseDumpPath = temporaryTargetDirectoryPath.resolve(Constants.DBDUMP_FILE_NAME);

		LOGGER.debug("Exporting database... [databaseDumpPath: {}]", databaseDumpPath);

		// Serialize DB entities.

		final ElectionEventEntity electionEventEntity = electionEventRepository.findById(electionEventId)
				.orElseThrow(() -> new IllegalStateException("Election Event not found"));
		final ImmutableByteArray electionEvent = ImmutableByteArray.of(jsonMapper.writeValueAsBytes(electionEventEntity));

		final List<VerificationCardSetEntity> verificationCardSetEntities = verificationCardSetRepository.findByElectionEventId(electionEventId);
		final ImmutableByteArray verificationCardSets = ImmutableByteArray.of(jsonMapper.writeValueAsBytes(verificationCardSetEntities));

		final List<BallotBoxStateEntity> ballotBoxStateEntities = ballotBoxStateRepository.findAll();
		final ImmutableByteArray ballotBoxStates = ImmutableByteArray.of(jsonMapper.writeValueAsBytes(ballotBoxStateEntities));

		final List<VerificationCardSetStateEntity> verificationCardSetStateEntities = verificationCardSetStateRepository.findAll();
		final ImmutableByteArray verificationCardSetStates = ImmutableByteArray.of(
				jsonMapper.writeValueAsBytes(verificationCardSetStateEntities));

		final ElectoralBoardEntity electoralBoardEntity = electoralBoardRepository.findAll().getFirst();
		final ImmutableByteArray electoralBoard = ImmutableByteArray.of(jsonMapper.writeValueAsBytes(electoralBoardEntity));

		final List<WorkflowLog> workflowLogEntities = workflowLogRepository.findAll();
		final ImmutableByteArray workflowLogs = ImmutableByteArray.of(jsonMapper.writeValueAsBytes(workflowLogEntities));

		final DatabaseDump databaseDump = new DatabaseDump(electionEvent, verificationCardSets, ballotBoxStates, verificationCardSetStates,
				electoralBoard,
				workflowLogs);

		// Write to dump file.
		try {
			Files.write(databaseDumpPath, jsonMapper.writeValueAsBytes(databaseDump));
			LOGGER.info("Database export successful. [databaseDumpPath: {}]", databaseDumpPath);
		} catch (final IOException e) {
			LOGGER.error("An error occurred writing database dump. [databaseDumpPath: {}]", databaseDumpPath, e);
		}
	}

	/**
	 * Imports the database entities from the dump file located in the provided temporary source directory path and merges them into the database.
	 *
	 * @param temporarySourceDirectoryPath the path to the temporary directory where the database dump file is located, must not be null.
	 * @throws NullPointerException if the temporary source directory path is null.
	 */
	@Transactional
	public void importDatabase(final Path temporarySourceDirectoryPath) throws IOException {
		checkNotNull(temporarySourceDirectoryPath);

		// Check if the dump file exists before trying to read it, to avoid creating empty entities in the database if the file is missing.
		final Path databaseDumpPath = temporarySourceDirectoryPath.resolve(DBDUMP_FILE_NAME);
		if (Files.notExists(databaseDumpPath)) {
			LOGGER.warn("There is no dump database to import.");
			return;
		}

		LOGGER.debug("Importing database... [databaseDumpPath: {}]", databaseDumpPath);

		final DatabaseDump databaseDump = readDatabaseDump(databaseDumpPath);

		// Election event.
		final ElectionEventEntity electionEventEntity = jsonMapper.readValue(databaseDump.electionEvent().elements(), ElectionEventEntity.class);
		entityManager.merge(electionEventEntity);

		// Put Gq group in the caches.
		final GqGroup encryptionGroup = electionEventEntity.getEncryptionGroup();
		final boolean deserializationCacheEnabled = gqGroupCacheWarmUpProperties.deserializationCacheEnabled();
		final boolean vmgjCacheEnabled = gqGroupCacheWarmUpProperties.vmgjCacheEnabled();

		GqGroupCacheWarmer.warmUpCaches(encryptionGroup, deserializationCacheEnabled, vmgjCacheEnabled);
		LOGGER.info("Warmed up Gq group caches if needed.");

		// Verification card sets and ballot boxes.
		final List<VerificationCardSetEntity> verificationCardSetEntities = Arrays.asList(
				jsonMapper.readValue(databaseDump.verificationCardSets().elements(), VerificationCardSetEntity[].class));
		verificationCardSetEntities.forEach(verificationCardSetEntity -> {
			final BallotBoxEntity merged = entityManager.merge(verificationCardSetEntity.getBallotBoxEntity());
			verificationCardSetEntity.setBallotBoxEntity(merged);
			entityManager.merge(verificationCardSetEntity);
		});

		// Ballot box states and verification card set states.
		importStates(databaseDump);

		// Electoral board.
		final ElectoralBoardEntity electoralBoardEntity = jsonMapper.readValue(databaseDump.electoralBoard().elements(),
				ElectoralBoardEntity.class);
		// Get the state from the database to check if it is after the dump state.
		final Optional<ElectoralBoardEntity> databaseState = electoralBoardRepository.findById(electoralBoardEntity.getElectoralBoardId());
		if (databaseState.isPresent()) {
			final Status dumpStatus = Status.valueOf(electoralBoardEntity.getStatus());
			final Status databaseStatus = Status.valueOf(databaseState.get().getStatus());
			if (dumpStatus.isAfter(databaseStatus)) {
				entityManager.merge(electoralBoardEntity);
			}
		} else {
			entityManager.merge(electoralBoardEntity);
		}

		// Workflow logs.
		Arrays.stream(jsonMapper.readValue(databaseDump.workflowLogs().elements(), WorkflowLog[].class))
				.forEach(workflowLogEntity -> entityManager.merge(workflowLogEntity));

		LOGGER.info("Database import successful. [databaseDumpPath: {}]", databaseDumpPath);
	}

	private void importStates(final DatabaseDump databaseDump) {
		// Verification card set states.
		final List<VerificationCardSetStateEntity> verificationCardSetStateEntities = Arrays.asList(
				jsonMapper.readValue(databaseDump.verificationCardSetStates().elements(), VerificationCardSetStateEntity[].class));
		verificationCardSetStateEntities.forEach(verificationCardSetStateEntity -> {
			// Get the state from the database to check if it is after the dump state.
			final Optional<VerificationCardSetStateEntity> databaseState = verificationCardSetStateRepository.findById(
					verificationCardSetStateEntity.getVerificationCardSetStateId());
			if (databaseState.isPresent()) {
				final Status dumpStatus = Status.valueOf(verificationCardSetStateEntity.getStatus());
				final Status databaseStatus = Status.valueOf(databaseState.get().getStatus());
				if (dumpStatus.isAfter(databaseStatus)) {
					entityManager.merge(verificationCardSetStateEntity);
				}
			} else {
				entityManager.merge(verificationCardSetStateEntity);
			}
		});

		// Ballot box states.
		final List<BallotBoxStateEntity> ballotBoxStateEntities = Arrays.asList(
				jsonMapper.readValue(databaseDump.ballotBoxStates().elements(), BallotBoxStateEntity[].class));
		ballotBoxStateEntities.forEach(ballotBoxStateEntity -> {
			// Get the state from the database to check if it is after the dump state.
			final Optional<BallotBoxStateEntity> databaseState = ballotBoxStateRepository.findById(ballotBoxStateEntity.getBallotBoxStateId());
			if (databaseState.isPresent()) {
				final BallotBoxStatus dumpStatus = BallotBoxStatus.valueOf(ballotBoxStateEntity.getStatus());
				final BallotBoxStatus databaseStatus = BallotBoxStatus.valueOf(databaseState.get().getStatus());
				if (dumpStatus.isAfter(databaseStatus)) {
					entityManager.merge(ballotBoxStateEntity);
				}
			} else {
				entityManager.merge(ballotBoxStateEntity);
			}
		});
	}

	private DatabaseDump readDatabaseDump(final Path databaseDumpPath) throws IOException {
		final byte[] dump;
		try {
			dump = readAllBytes(databaseDumpPath);
			return jsonMapper.readValue(dump, DatabaseDump.class);
		} catch (final IOException e) {
			throw new IOException("Error reading import file ", e);
		}
	}

	private record DatabaseDump(ImmutableByteArray electionEvent, ImmutableByteArray verificationCardSets, ImmutableByteArray ballotBoxStates,
	                            ImmutableByteArray verificationCardSetStates, ImmutableByteArray electoralBoard,
	                            ImmutableByteArray workflowLogs) {
	}
}
