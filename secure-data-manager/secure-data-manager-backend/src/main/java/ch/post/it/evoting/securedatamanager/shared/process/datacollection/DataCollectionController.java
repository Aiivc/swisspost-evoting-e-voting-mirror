/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.datacollection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sdm-shared/data-collect")
public class DataCollectionController {
	private static final Logger LOGGER = LoggerFactory.getLogger(DataCollectionController.class);
	private final DataCollectionService dataCollectionService;

	public DataCollectionController(final DataCollectionService dataCollectionService) {
		this.dataCollectionService = dataCollectionService;
	}

	@PostMapping
	@ResponseStatus(value = HttpStatus.CREATED)
	public void collectData() {
		LOGGER.debug("Starting dataset collection...");
		dataCollectionService.collectData();
		LOGGER.info("Dataset collection has been started.");
	}

	@GetMapping()
	public DatasetInfo getFilenames() {
		return dataCollectionService.getDatasetFilenameList();
	}

}
