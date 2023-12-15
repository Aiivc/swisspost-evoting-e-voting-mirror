/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.controller;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Locale;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import ch.post.it.evoting.securedatamanager.shared.domain.VerifierExportType;
import ch.post.it.evoting.securedatamanager.shared.service.VerifierCollectorService;

import io.swagger.v3.oas.annotations.Parameter;

@RestController
@RequestMapping("/sdm-backend/verifier")
public class VerifierController {

	private final VerifierCollectorService verifierCollectorService;

	public VerifierController(final VerifierCollectorService verifierCollectorService) {
		this.verifierCollectorService = verifierCollectorService;
	}

	@GetMapping(value = "/collect/{verifierExportTypeName}/{electionEventId}")
	public ResponseEntity<StreamingResponseBody> collect(
			@Parameter(ref = "String", required = true)
			@PathVariable
			final String verifierExportTypeName,
			@Parameter(ref = "String", required = true)
			@PathVariable
			final String electionEventId) {

		checkNotNull(verifierExportTypeName);
		validateUUID(electionEventId);

		final VerifierExportType verifierExportType = VerifierExportType.valueOf(verifierExportTypeName.toUpperCase(Locale.ENGLISH));

		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_TYPE, "application/octet-stream")
				.header(HttpHeaders.CONTENT_DISPOSITION,
						"attachment;filename=" + String.format("dataset-%s-%s.zip", verifierExportTypeName, electionEventId))
				.body(outputStream -> verifierCollectorService.collect(outputStream, verifierExportType, electionEventId));
	}

}
