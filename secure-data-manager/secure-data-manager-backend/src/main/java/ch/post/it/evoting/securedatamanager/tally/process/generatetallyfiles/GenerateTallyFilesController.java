/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.process.generatetallyfiles;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;

@RestController
@RequestMapping("/sdm-tally/generate-tally-files")
@ConditionalOnProperty("role.isTally")
public class GenerateTallyFilesController {

	private static final Logger LOGGER = LoggerFactory.getLogger(GenerateTallyFilesController.class);
	private final GenerateTallyFilesService generateTallyFilesService;
	private final ElectionEventService electionEventService;

	public GenerateTallyFilesController(
			final GenerateTallyFilesService generateTallyFilesService,
			final ElectionEventService electionEventService) {
		this.generateTallyFilesService = generateTallyFilesService;
		this.electionEventService = electionEventService;
	}

	@PostMapping()
	public void generateTallyFiles() {

		final String electionEventId = electionEventService.findElectionEventId();

		LOGGER.debug("Received request to generate tally files. [electionEventId: {}]", electionEventId);

		generateTallyFilesService.generateTallyFiles(electionEventId);

		LOGGER.info("The tally files generation has been started. [electionEventId: {}]", electionEventId);
	}

}
