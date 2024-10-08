/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.process.collectverifierdata;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.TALLY_DATA_COLLECTION;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.securedatamanager.shared.process.DatasetInfo;
import ch.post.it.evoting.securedatamanager.shared.process.PathResolver;
import ch.post.it.evoting.securedatamanager.shared.process.VerifierCollectorService;
import ch.post.it.evoting.securedatamanager.shared.process.VerifierExportType;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStepRunner;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowTask;

@Service
@ConditionalOnProperty("role.isTally")
public class CollectVerifierDataService {

	private static final Logger LOGGER = LoggerFactory.getLogger(CollectVerifierDataService.class);

	private final PathResolver pathResolver;
	private final WorkflowStepRunner workflowStepRunner;
	private final VerifierCollectorService verifierCollectorService;
	private final TallyComponentFilesService tallyComponentFilesService;

	public CollectVerifierDataService(
			final PathResolver pathResolver,
			final WorkflowStepRunner workflowStepRunner,
			final VerifierCollectorService verifierCollectorService,
			final TallyComponentFilesService tallyComponentFilesService) {
		this.pathResolver = pathResolver;
		this.workflowStepRunner = workflowStepRunner;
		this.verifierCollectorService = verifierCollectorService;
		this.tallyComponentFilesService = tallyComponentFilesService;
	}

	public void collectVerifierData(final String electionEventId) {
		validateUUID(electionEventId);

		LOGGER.debug("Collecting the tally data... [electionEventId: {}]", electionEventId);

		final WorkflowTask workflowTask = new WorkflowTask(
				() -> performCollect(electionEventId),
				() -> LOGGER.info("Collection of tally data successful. [electionEventId: {}]", electionEventId),
				throwable -> LOGGER.error("Collection of tally data failed. [electionEventId: {}]", electionEventId, throwable)
		);

		workflowStepRunner.run(TALLY_DATA_COLLECTION, workflowTask);
	}

	public DatasetInfo getDatasetFilenameList() {
		final String verifierOutputFolderPath = pathResolver.resolveVerifierOutputPath().toString();

		return new DatasetInfo(verifierOutputFolderPath,
				ImmutableList.of(verifierCollectorService.getExportFilename(VerifierExportType.TALLY, false)));
	}

	private void performCollect(final String electionEventId) {
		tallyComponentFilesService.generate(electionEventId);
		ImmutableList.of(VerifierExportType.TALLY)
				.forEach(verifierExportType -> verifierCollectorService.collectDataset(verifierExportType, electionEventId));
	}

}
