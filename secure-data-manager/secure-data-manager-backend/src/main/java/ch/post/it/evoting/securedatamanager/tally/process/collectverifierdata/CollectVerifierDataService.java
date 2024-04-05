/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.process.collectverifierdata;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowStep.TALLY_DATA_COLLECTION;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;
import ch.post.it.evoting.securedatamanager.shared.process.PathResolver;
import ch.post.it.evoting.securedatamanager.shared.process.VerifierExportType;
import ch.post.it.evoting.securedatamanager.shared.process.DatasetInfo;
import ch.post.it.evoting.securedatamanager.shared.process.VerifierCollectorService;
import ch.post.it.evoting.securedatamanager.shared.workflow.WorkflowCompletableFutureRunner;

@Service
@ConditionalOnProperty("role.isTally")
public class CollectVerifierDataService {
	private static final Logger LOGGER = LoggerFactory.getLogger(CollectVerifierDataService.class);

	private final PathResolver pathResolver;
	private final ElectionEventService electionEventService;
	private final VerifierCollectorService verifierCollectorService;
	private final TallyComponentFilesService tallyComponentFilesService;
	private final WorkflowCompletableFutureRunner workflowCompletableFutureRunner;

	public CollectVerifierDataService(
			final PathResolver pathResolver,
			final ElectionEventService electionEventService,
			final VerifierCollectorService verifierCollectorService,
			final TallyComponentFilesService tallyComponentFilesService,
			final WorkflowCompletableFutureRunner workflowCompletableFutureRunner) {
		this.pathResolver = pathResolver;
		this.electionEventService = electionEventService;
		this.verifierCollectorService = verifierCollectorService;
		this.tallyComponentFilesService = tallyComponentFilesService;
		this.workflowCompletableFutureRunner = workflowCompletableFutureRunner;
	}

	public void collectVerifierData(final String electionEventId) {
		validateUUID(electionEventId);

		LOGGER.debug("Collecting the tally data... [electionEventId: {}]", electionEventId);

		workflowCompletableFutureRunner.run(TALLY_DATA_COLLECTION, () -> {
			tallyComponentFilesService.generate(electionEventId);
			List.of(VerifierExportType.TALLY)
					.forEach(verifierExportType -> verifierCollectorService.collectDataset(verifierExportType, electionEventId));
		});
	}

	public DatasetInfo getDatasetFilenameList() {
		final String electionEventId = electionEventService.findElectionEventId();
		final String verifierOutputFolderPath = pathResolver.resolveVerifierOutputPath().toString();
		return new DatasetInfo(verifierOutputFolderPath,
				List.of(verifierCollectorService.getExportFilename(VerifierExportType.TALLY, electionEventId)));
	}

}
