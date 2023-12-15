/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.controller;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.securedatamanager.shared.domain.SdmConfigData;
import ch.post.it.evoting.securedatamanager.shared.service.SdmConfigService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/sdm-backend/sdm-config")
@Tag(name = "SDM Configurations REST API")
public class SdmConfigController {

	private static final Logger LOGGER = LoggerFactory.getLogger(SdmConfigController.class);

	@Autowired
	private SdmConfigService sdmConfigService;

	@GetMapping(produces = "application/json")
	@Operation(summary = "Get SDM configuration service")
	@ApiResponse(responseCode = "500", description = "Internal Server Error")
	public ResponseEntity<Object> getSdmConfig() {
		final SdmConfigData config = new SdmConfigData();
		try {
			config.setConfig(sdmConfigService.getConfig());
		} catch (final IOException e) {
			LOGGER.error("Error trying to get SDM configuration.", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
		}
		return ResponseEntity.ok(config);
	}

	@GetMapping(produces = "application/json", value = "/langs/{langCode}")
	@Operation(summary = "Get SDM language")
	@ApiResponse(responseCode = "500", description = "Internal Server Error")
	public ResponseEntity<Object> loadLanguage(
			@PathVariable(value = "langCode")
			final
			String languageCode) {

		try {
			final FileSystemResource languageFile = sdmConfigService.loadLanguage(languageCode);
			if (languageFile.exists()) {
				return ResponseEntity.ok(languageFile);
			} else {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
			}
		} catch (final IllegalArgumentException e) {
			LOGGER.info("Error trying to get SDM language.", e);
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.toString());
		}
	}
}
