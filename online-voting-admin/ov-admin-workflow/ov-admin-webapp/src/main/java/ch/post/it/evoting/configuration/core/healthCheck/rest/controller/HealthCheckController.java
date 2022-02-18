/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.healthCheck.rest.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import ch.post.it.evoting.configuration.core.healthCheck.service.HealthCheckService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * The Class HealthCheckController.
 */
@Controller
@Api(value = "/health_check")
public class HealthCheckController {

	/**
	 * The health check service.
	 */
	@Autowired
	private HealthCheckService healthCheckService;

	/**
	 * Health check.
	 *
	 * @return the response entity
	 */
	@ApiOperation(value = "Open endpoint to check if the system is alive", response = String.class)
	@RequestMapping(value = "/health_check", method = RequestMethod.GET)
	@PreAuthorize("permitAll")
	public ResponseEntity<String> healthCheck() {

		healthCheckService.healthCheck();

		return new ResponseEntity<String>("OK", HttpStatus.OK);
	}

}
