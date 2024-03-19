/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.summary;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint to get a summary of the election event.
 */
@RestController
@RequestMapping("/sdm-shared/summary")
public class SummaryController {

	private final SummaryService summaryService;

	public SummaryController(final SummaryService summaryService) {
		this.summaryService = summaryService;
	}

	@GetMapping(produces = "application/json")
	public ContestSummary getSummary() {
		return summaryService.getContestSummary();
	}
}
