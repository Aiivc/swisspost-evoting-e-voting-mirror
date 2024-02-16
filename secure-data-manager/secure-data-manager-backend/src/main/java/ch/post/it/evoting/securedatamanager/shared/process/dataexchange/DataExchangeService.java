/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.dataexchange;

import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStatus.COMPLETE;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStatus.IN_PROGRESS;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowService;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStatus;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep;

@Service
public class DataExchangeService {
	private static final Logger LOGGER = LoggerFactory.getLogger(DataExchangeService.class);
	private final ExecutorService executorService;
	private final WorkflowService workflowService;
	private final ImportExportService importExportService;

	public DataExchangeService(
			final ExecutorService executorService,
			final WorkflowService workflowService,
			final ImportExportService importExportService) {
		this.executorService = executorService;
		this.workflowService = workflowService;
		this.importExportService = importExportService;
	}

	public void exportSDMData(final String electionEventId, final int exchangeIndex) {

		LOGGER.debug("Exporting SDM data... [electionEventId: {}, exchangeIndex: {}]", electionEventId, exchangeIndex);

		final WorkflowStep exportWorkflowStep = WorkflowStep.getExportStep(exchangeIndex);
		workflowService.notify(exportWorkflowStep, IN_PROGRESS);

		CompletableFuture.runAsync(
				() -> importExportService.exportElectionEventData(electionEventId, exchangeIndex),
				executorService
		).thenRun(() -> {
			LOGGER.info("SDM data successfully exported. [electionEventId: {}, workflowStep: {}]", electionEventId, exportWorkflowStep);
			workflowService.notify(exportWorkflowStep, COMPLETE);
		}).exceptionally(throwable -> {
			LOGGER.info("SDM data export failed. [electionEventId: {}, workflowStep: {}]", electionEventId, exportWorkflowStep);
			workflowService.notify(exportWorkflowStep, WorkflowStatus.ERROR);
			throw new IllegalStateException(String.format("The workflow step [%s] failed.", exportWorkflowStep.name()), throwable);
		});

	}

	public void importSDMData(final int exchangeIndex, final MultipartFile zip) {
		final WorkflowStep importWorkflowStep = WorkflowStep.getImportStep(exchangeIndex);

		LOGGER.debug("Importing SDM data... [exchangeIndex: {}, workflowStep: {}]", exchangeIndex, importWorkflowStep);
		workflowService.notify(importWorkflowStep, WorkflowStatus.IN_PROGRESS);

		try (final InputStream inputStream = zip.getInputStream()) {
			importExportService.importSdmData(inputStream);
		} catch (final IOException e) {
			throw new UncheckedIOException(e);
		}

		workflowService.notify(importWorkflowStep, WorkflowStatus.COMPLETE);
		LOGGER.info("SDM data successfully imported. [exchangeIndex: {}, workflowStep: {}]", exchangeIndex, importWorkflowStep);
	}

	public ExportInfo getExportInfo(final String electionEventId, final int exchangeIndex) {
		return new ExportInfo(importExportService.getSdmOutputFolderPath(),
				importExportService.getExportFilename(electionEventId, exchangeIndex, "yyyyMMdd_HHmm"));
	}
}
