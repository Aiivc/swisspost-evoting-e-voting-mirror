/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.datacollection;

import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.SETUP_DATA_COLLECTION;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.TALLY_DATA_COLLECTION;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;
import ch.post.it.evoting.securedatamanager.shared.process.PathResolver;
import ch.post.it.evoting.securedatamanager.shared.process.VerifierExportType;
import ch.post.it.evoting.securedatamanager.shared.workflow.ServerMode;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionHandler;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowService;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep;

@Service
public class DataCollectionService {
	private static final Logger LOGGER = LoggerFactory.getLogger(DataCollectionService.class);

	private final PathResolver pathResolver;
	private final ExecutorService executorService;
	private final WorkflowService workflowService;
	private final ElectionEventService electionEventService;
	private final VerifierCollectorService verifierCollectorService;
	private final WorkflowExceptionHandler workflowExceptionHandler;

	public DataCollectionService(
			final PathResolver pathResolver,
			final ExecutorService executorService,
			final WorkflowService workflowService,
			final ElectionEventService electionEventService,
			final WorkflowExceptionHandler workflowExceptionHandler,
			final VerifierCollectorService verifierCollectorService) {
		this.pathResolver = pathResolver;
		this.executorService = executorService;
		this.workflowService = workflowService;
		this.electionEventService = electionEventService;
		this.verifierCollectorService = verifierCollectorService;
		this.workflowExceptionHandler = workflowExceptionHandler;
	}

	public void collectData() {
		final String electionEventId = electionEventService.findElectionEventId();
		final ServerMode currentServerMode = workflowService.getServerMode();
		final WorkflowStep collectionWorkflowStep;
		final List<VerifierExportType> datasetList;
		if (ServerMode.SERVER_MODE_SETUP.equals(currentServerMode)) {
			collectionWorkflowStep = SETUP_DATA_COLLECTION;
			datasetList = Arrays.asList(VerifierExportType.CONTEXT, VerifierExportType.SETUP);
		} else {
			collectionWorkflowStep = TALLY_DATA_COLLECTION;
			datasetList = List.of(VerifierExportType.TALLY);
		}

		LOGGER.debug("Collecting dataset... [electionEventId: {}, mode: {}, workflowStep: {}]", electionEventId, currentServerMode,
				collectionWorkflowStep);
		workflowService.notifyInProgress(collectionWorkflowStep);

		CompletableFuture.runAsync(
				() -> datasetList.forEach(verifierExportType -> verifierCollectorService.collectDataset(verifierExportType, electionEventId)),
				executorService
		).thenRun(() -> {
			LOGGER.info("Dataset successfully collected. [electionEventId: {}, mode: {}, workflowStep: {}]", electionEventId, currentServerMode,
					collectionWorkflowStep);
			workflowService.notifyComplete(collectionWorkflowStep);
		}).exceptionally(throwable -> {
			LOGGER.info("Dataset collection failed. [electionEventId: {}, mode: {}, workflowStep: {}]", electionEventId, currentServerMode,
					collectionWorkflowStep);

			final WorkflowExceptionCode exceptionCode = workflowExceptionHandler.handleException(collectionWorkflowStep, throwable);
			workflowService.notifyError(collectionWorkflowStep, exceptionCode);
			throw new IllegalStateException(String.format("The workflow step [%s] failed.", collectionWorkflowStep.name()), throwable);
		});
	}

	public DatasetInfo getDatasetFilenameList() {
		final String electionEventId = electionEventService.findElectionEventId();
		final String verifierOutputFolderPath = pathResolver.resolveVerifierOutputPath().toString();
		if (ServerMode.SERVER_MODE_SETUP.equals(workflowService.getServerMode())) {
			return new DatasetInfo(verifierOutputFolderPath,
					Arrays.asList(verifierCollectorService.getExportFilename(VerifierExportType.CONTEXT, electionEventId),
							verifierCollectorService.getExportFilename(VerifierExportType.SETUP, electionEventId)));
		} else {
			return new DatasetInfo(verifierOutputFolderPath,
					Collections.singletonList(verifierCollectorService.getExportFilename(VerifierExportType.TALLY, electionEventId)));
		}

	}
}
