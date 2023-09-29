/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.sdmcommon;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import io.swagger.v3.oas.annotations.Parameter;

@RestController
@RequestMapping("/sdm-backend/verifier")
public class VerifierController {

	private final VerifierCollectorService verifierCollectorService;

	public VerifierController(final VerifierCollectorService verifierCollectorService) {
		this.verifierCollectorService = verifierCollectorService;
	}

	@GetMapping(value = "/collect/{electionEventId}")
	public ResponseEntity<StreamingResponseBody> collect(
			@Parameter(ref = "String", required = true)
			@PathVariable
			final String electionEventId) {

		validateUUID(electionEventId);

		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_TYPE, "application/octet-stream")
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=" + String.format("dataset-%s.zip", electionEventId))
				.body(outputStream -> verifierCollectorService.collect(outputStream, electionEventId));
	}

}
