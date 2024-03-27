/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.dataexchange;

import static ch.post.it.evoting.securedatamanager.shared.Constants.DATE_TIME_FORMAT_PATTERN;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode.*;

import java.io.InputStream;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import ch.post.it.evoting.securedatamanager.shared.process.PathResolver;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionCode;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowExceptionHandler;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowService;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep;

@Service
public class DataExchangeService {
	private static final Logger LOGGER = LoggerFactory.getLogger(DataExchangeService.class);

	private final PathResolver pathResolver;
	private final ExecutorService executorService;
	private final WorkflowService workflowService;
	private final ImportExportService importExportService;
	private final WorkflowExceptionHandler workflowExceptionHandler;

	public DataExchangeService(
			final PathResolver pathResolver,
			final ExecutorService executorService,
			final WorkflowService workflowService,
			final ImportExportService importExportService,
			final WorkflowExceptionHandler workflowExceptionHandler) {
		this.pathResolver = pathResolver;
		this.executorService = executorService;
		this.workflowService = workflowService;
		this.importExportService = importExportService;
		this.workflowExceptionHandler = workflowExceptionHandler;
	}

	public void exportSDMData(final String electionEventId, final int exchangeIndex) {

		LOGGER.debug("Exporting SDM data... [electionEventId: {}, exchangeIndex: {}]", electionEventId, exchangeIndex);

		final WorkflowStep exportWorkflowStep = WorkflowStep.getExportStep(exchangeIndex);
		workflowService.notifyInProgress(exportWorkflowStep);

		CompletableFuture.runAsync(
				() -> importExportService.exportElectionEventData(electionEventId, exchangeIndex),
				executorService
		).thenRun(() -> {
			LOGGER.info("SDM data successfully exported. [electionEventId: {}, workflowStep: {}]", electionEventId, exportWorkflowStep);
			workflowService.notifyComplete(exportWorkflowStep);
		}).exceptionally(throwable -> {
			LOGGER.info("SDM data export failed. [electionEventId: {}, workflowStep: {}]", electionEventId, exportWorkflowStep);
			final WorkflowExceptionCode exceptionCode = workflowExceptionHandler.handleException(exportWorkflowStep, throwable);
			workflowService.notifyError(exportWorkflowStep, exceptionCode);
			throw new IllegalStateException(String.format("The workflow step [%s] failed.", exportWorkflowStep.name()), throwable);
		});

	}

	public void importSDMData(final int exchangeIndex, final MultipartFile zip) {
		final WorkflowStep importWorkflowStep = WorkflowStep.getImportStep(exchangeIndex);

		LOGGER.debug("Importing SDM data... [exchangeIndex: {}, workflowStep: {}]", exchangeIndex, importWorkflowStep);
		workflowService.notifyInProgress(importWorkflowStep);

		CompletableFuture.runAsync(
				() -> {
					try (final InputStream inputStream = zip.getInputStream()) {
			importExportService.importElectionEventData(inputStream);
					} catch (final Throwable e) {
			final WorkflowExceptionCode exceptionCode = workflowExceptionHandler.handleException(importWorkflowStep, e);
						if (!exceptionCode.equals(NONE)) {
				workflowService.notifyError(importWorkflowStep, exceptionCode);
				throw new IllegalStateException("The import of the election event failed.", e);
			}
					}
				}, executorService
		).thenRun(() -> {
			workflowService.notifyComplete(importWorkflowStep);
			LOGGER.info("SDM data successfully imported. [exchangeIndex: {}, workflowStep: {}]", exchangeIndex, importWorkflowStep);
		}).exceptionally(throwable -> {
			LOGGER.info("SDM data import failed. [exchangeIndex: {}, workflowStep: {}]", exchangeIndex, importWorkflowStep);
			workflowService.notifyError(importWorkflowStep, DEFAULT);
			throw new IllegalStateException(String.format("The workflow step [%s] failed.", importWorkflowStep.name()), throwable);
		});
	}

	public ExportInfo getExportInfo(final String electionEventId, final int exchangeIndex) {
		return new ExportInfo(pathResolver.resolveOutputPath().toString(),
				importExportService.getExportFilename(electionEventId, exchangeIndex, DATE_TIME_FORMAT_PATTERN));
	}
}
