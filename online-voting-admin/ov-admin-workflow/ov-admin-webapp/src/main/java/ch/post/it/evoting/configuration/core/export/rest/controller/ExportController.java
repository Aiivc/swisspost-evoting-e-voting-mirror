/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.error.CommonErrorResponse;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.export.rest.exception.SDMExportException;
import ch.post.it.evoting.configuration.core.export.rest.resource.SDMTenantExportResource;
import ch.post.it.evoting.configuration.core.export.service.ExportProxy;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * The Class BallotBoxController.
 */
@Controller
@Api(value = "/export")
public class ExportController {

	/**
	 * The export proxy.
	 */
	@Autowired
	private ExportProxy exportProxy;

	/**
	 * Gets the export of election events.
	 *
	 * @param tenantId the tenant id
	 * @return the export of election events
	 */
	@ApiOperation(value = "Get export of electionEvents for SDM by tenant id", response = SDMTenantExportResource.class)
	@RequestMapping(value = "/api/export/tenants/{tenantId}", method = RequestMethod.GET)
	@PreAuthorize(value = "permitAll()")
	public ResponseEntity<?> getExportOfElectionEvents(
			@PathVariable
			final String tenantId) {

		LogUtil.info("REST call to get export of election events for tenant with id: " + tenantId);

		SDMTenantExportResource sDMTenantExportResource = null;
		CommonErrorResponse commonErrorResponse = null;
		try {
			sDMTenantExportResource = exportProxy.getExportOfElectionEvents(tenantId);
		} catch (final SDMExportException sDMExportException) {
			LogUtil.error(sDMExportException, sDMExportException.getMessage());
			commonErrorResponse = new CommonErrorResponse();
			commonErrorResponse.setMessage(sDMExportException.getMessage());
			commonErrorResponse.setErrorCode(sDMExportException.getCode());
		}

		if (sDMTenantExportResource == null) {
			LogUtil.info(ActionOnResource.READ, "OUTCOME=" + HttpStatus.INTERNAL_SERVER_ERROR + "Getting export of election events.");

			return new ResponseEntity<>(commonErrorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
		} else {
			LogUtil.info(ActionOnResource.READ, "OUTCOME=" + HttpStatus.OK + "Getting export of election events.");

			return new ResponseEntity<>(sDMTenantExportResource, HttpStatus.OK);
		}
	}
}
