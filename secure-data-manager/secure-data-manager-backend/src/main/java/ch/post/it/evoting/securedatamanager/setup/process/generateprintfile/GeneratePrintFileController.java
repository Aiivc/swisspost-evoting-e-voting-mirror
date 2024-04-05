/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.generateprintfile;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;

@RestController
@RequestMapping("/sdm-setup/generate-print-file")
@ConditionalOnProperty("role.isSetup")
public class GeneratePrintFileController {

	private static final Logger LOGGER = LoggerFactory.getLogger(GeneratePrintFileController.class);
	private final GeneratePrintFileService generatePrintFileService;
	private final ElectionEventService electionEventService;

	public GeneratePrintFileController(
			final GeneratePrintFileService generatePrintFileService,
			final ElectionEventService electionEventService) {
		this.generatePrintFileService = generatePrintFileService;
		this.electionEventService = electionEventService;
	}

	@PostMapping()
	public void generatePrintFile() {

		final String electionEventId = electionEventService.findElectionEventId();

		LOGGER.debug("Received request to generate print file. [electionEventId: {}]", electionEventId);

		generatePrintFileService.generatePrintFile(electionEventId);

		LOGGER.info("The print file generation has been started. [electionEventId: {}]", electionEventId);
	}

	@GetMapping()
	public PrintInfo getPrintInfo() {
		return generatePrintFileService.getPrintInfo();
	}
}
