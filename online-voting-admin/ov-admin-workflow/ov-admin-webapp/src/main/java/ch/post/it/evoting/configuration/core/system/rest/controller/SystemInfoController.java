/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.system.rest.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import ch.post.it.evoting.configuration.core.commons.application.ApplicationVersion;
import ch.post.it.evoting.configuration.core.system.rest.resource.SystemInformationResource;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * The Class VersionController.
 */
@Controller
@Api(value = "/system_info")
public class SystemInfoController {

	/**
	 * Gets the system information.
	 *
	 * @param request the request
	 * @return the system version
	 */
	@ApiOperation(value = "Open endpoint to get system information", response = String.class)
	@RequestMapping(value = "/system_info", method = RequestMethod.GET)
	@PreAuthorize("permitAll")
	public ResponseEntity<SystemInformationResource> getSystemVersion() {

		final String systemVersion = ApplicationVersion.getVersion();
		final SystemInformationResource systemInformationResource = new SystemInformationResource();
		systemInformationResource.setSystemVersion(systemVersion);

		return new ResponseEntity<SystemInformationResource>(systemInformationResource, HttpStatus.OK);
	}
}
