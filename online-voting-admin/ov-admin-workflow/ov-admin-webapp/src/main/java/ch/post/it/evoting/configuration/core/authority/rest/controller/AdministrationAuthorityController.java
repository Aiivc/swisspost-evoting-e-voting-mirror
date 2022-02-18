/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.rest.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateAdministrationAuthorityResponse;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateAdministrationAuthorityRequest;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.configuration.core.authority.rest.resource.AdministrationAuthorityListResource;
import ch.post.it.evoting.configuration.core.authority.rest.resource.AdministrationAuthorityListResourceWithPagination;
import ch.post.it.evoting.configuration.core.authority.service.AdministrationAuthorityLockProxy;
import ch.post.it.evoting.configuration.core.authority.service.AdministrationAuthorityProxy;
import ch.post.it.evoting.configuration.core.authority.service.AdministrationAuthorityRemoveProxy;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.application.properties.ConfigPropertiesNames;
import ch.post.it.evoting.configuration.core.commons.application.properties.PropertiesLoader;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.bean.HasBindingsResponse;
import ch.post.it.evoting.configuration.core.commons.http.HttpHelper;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * The Class AdministrationAuthorityController.
 */
@Controller
@Api(value = "/administration_authorities")
public class AdministrationAuthorityController {

	/**
	 * The administration authority proxy.
	 */
	@Autowired
	private AdministrationAuthorityProxy administrationAuthorityProxy;

	/**
	 * The administration authority remove proxy.
	 */
	@Autowired
	private AdministrationAuthorityRemoveProxy administrationAuthorityRemoveProxy;

	/**
	 * The administration authority lock proxy.
	 */
	@Autowired
	private AdministrationAuthorityLockProxy administrationAuthorityLockProxy;

	/**
	 * Gets the administration authority list.
	 *
	 * @param offset          the offset
	 * @param orderDirections the order directions
	 * @param orderFieldNames the order field names
	 * @param size            the size
	 * @return the administration authority list
	 */
	@ApiOperation(value = "Get administration authorities list with pagination", response = AdministrationAuthorityListResourceWithPagination.class)
	@RequestMapping(value = "/api/administration_authorities", method = RequestMethod.GET)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<AdministrationAuthorityListResourceWithPagination> getAdministrationAuthorityList(
			@RequestParam(value = "offset", required = false)
			final String offset,
			@RequestParam(value = "orderDirection", required = false)
			final String orderDirections,
			@RequestParam(value = "orderFieldName", required = false)
			final String orderFieldNames,
			@RequestParam(value = "size", required = false)
			final String size) {

		final PaginationInfo paginationInfo = new PaginationInfo(offset, size, orderFieldNames, orderDirections);

		final AdministrationAuthorityListResourceWithPagination administrationAuthorityListResourceWithPagination = administrationAuthorityProxy
				.getAdministrationAuthoritiesWithPagination(paginationInfo);

		HttpStatus httpStatus = HttpStatus.OK;
		final List<ResponseError> errors = administrationAuthorityListResourceWithPagination.getErrors();

		if (errors != null && !errors.isEmpty()) {
			httpStatus = HttpHelper.resolveError(errors);
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Getting the administration authority list.");

		return new ResponseEntity<AdministrationAuthorityListResourceWithPagination>(administrationAuthorityListResourceWithPagination, httpStatus);
	}

	/**
	 * Creates the administration authority.
	 *
	 * @param requestData the request data
	 * @return the response entity
	 */
	@ApiOperation(value = "Create a new administration authority by posting its fields", response = CreateAdministrationAuthorityResponse.class)
	@RequestMapping(value = "/api/administration_authorities", method = RequestMethod.POST)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<CreateAdministrationAuthorityResponse> createAdministrationAuthority(
			@RequestBody
			final CreateUpdateAdministrationAuthorityRequest requestData) {

		updateRequestDataToAddTenantId(requestData);

		final CreateAdministrationAuthorityResponse createAdministrationAuthorityResponse = administrationAuthorityProxy
				.createAdministrationAuthority(requestData);

		HttpStatus httpStatus = HttpStatus.OK;

		if (createAdministrationAuthorityResponse.getErrors() != null && !createAdministrationAuthorityResponse.getErrors().isEmpty()) {
			httpStatus = HttpHelper.resolveError(createAdministrationAuthorityResponse.getErrors());
		}

		LogUtil.info(ActionOnResource.CREATE, "OUTCOME=" + httpStatus + "Creating administration authority.");

		return new ResponseEntity<CreateAdministrationAuthorityResponse>(createAdministrationAuthorityResponse, httpStatus);
	}

	/**
	 * Update administration authorities.
	 *
	 * @param updateAdministrationAuthorityRequest the update administration authority request
	 * @param fieldName                            the field name
	 * @param fieldValue                           the field value
	 * @return the response entity
	 */
	@ApiOperation(value = "Update an administration authority by passing all its fields. Use fieldName the \"id\"", response = AdministrationAuthorityListResource.class)
	@RequestMapping(value = "/api/administration_authorities/{fieldName}/{fieldValue}", method = RequestMethod.PUT)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<AdministrationAuthorityListResource> updateAdministrationAuthorities(
			@RequestBody
			final CreateUpdateAdministrationAuthorityRequest updateAdministrationAuthorityRequest,
			@PathVariable
			final String fieldName,
			@PathVariable
			final String fieldValue) {

		updateRequestDataToAddTenantId(updateAdministrationAuthorityRequest);

		AdministrationAuthorityListResource administrationAuthorityListResource = new AdministrationAuthorityListResource();
		HttpStatus httpStatus = HttpStatus.OK;
		try {
			administrationAuthorityListResource = administrationAuthorityProxy
					.updateAdministrationAuthorities(updateAdministrationAuthorityRequest, fieldName, fieldValue);

			if (administrationAuthorityListResource.getErrors() != null && !administrationAuthorityListResource.getErrors().isEmpty()) {
				httpStatus = HttpHelper.resolveError(administrationAuthorityListResource.getErrors());
				return new ResponseEntity<AdministrationAuthorityListResource>(administrationAuthorityListResource, httpStatus);
			}

			LogUtil.info(ActionOnResource.UPDATE, "OUTCOME=" + httpStatus + "Updating administration authorities by " + fieldName + "/" + fieldValue);

		} catch (final TransactionSystemException rbe) {
			LogUtil.warn(rbe, "Error trying to update administration authorities.");
			httpStatus = HttpStatus.BAD_REQUEST;
			administrationAuthorityListResource.getErrors()
					.add(ResponseError.createError("AdministrationAuthority", "N/A", "system.administrationAuthority.could.not.update"));
		}

		return new ResponseEntity<AdministrationAuthorityListResource>(administrationAuthorityListResource, httpStatus);
	}

	/**
	 * Gets the administration authorities.
	 *
	 * @param fieldName  the field name
	 * @param fieldValue the field value
	 * @return the administration authorities
	 */
	@ApiOperation(value = "Get an administration authority by field and value. Use fieldName the \"id\"", response = AdministrationAuthorityListResource.class)
	@RequestMapping(value = "/api/administration_authorities/{fieldName}/{fieldValue}", method = RequestMethod.GET)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<AdministrationAuthorityListResource> getAdministrationAuthorities(
			@PathVariable
			final String fieldName,
			@PathVariable
			final String fieldValue) {

		final AdministrationAuthorityListResource administrationAuthorityListResource = administrationAuthorityProxy
				.getAdministrationAuthorities(fieldName, fieldValue);

		HttpStatus httpStatus = HttpStatus.OK;

		if (administrationAuthorityListResource.getErrors() != null && !administrationAuthorityListResource.getErrors().isEmpty()) {
			httpStatus = HttpHelper.resolveError(administrationAuthorityListResource.getErrors());
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Getting administration authorities by  " + fieldName + "/" + fieldValue);

		return new ResponseEntity<AdministrationAuthorityListResource>(administrationAuthorityListResource, httpStatus);
	}

	/**
	 * Removes the administration authorities.
	 *
	 * @param entitiesToRemove the entities to remove
	 * @return the response entity
	 */
	@ApiOperation(value = "Remove administration authorities by passing the ids", response = RemoveEntitiesResponse.class)
	@RequestMapping(value = "/api/administration_authorities", method = RequestMethod.DELETE)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<RemoveEntitiesResponse> removeAdministrationAuthorities(
			@RequestBody
			final EntitiesToRemove entitiesToRemove) {

		final RemoveEntitiesResponse removeAdministrationAuthoritiesResponse = administrationAuthorityRemoveProxy
				.removeAdministrationAuthorities(entitiesToRemove);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (removeAdministrationAuthoritiesResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.DELETE, "OUTCOME=" + httpStatus + "Removing administration authorities.");

		return new ResponseEntity<RemoveEntitiesResponse>(removeAdministrationAuthoritiesResponse, httpStatus);
	}

	/**
	 * Checks for bindings.
	 *
	 * @param entitiesToRemove the entities to remove
	 * @return the response entity
	 */
	@ApiOperation(value = "Returns if the administration authority is related with another entity", response = HasBindingsResponse.class)
	@RequestMapping(value = "/api/administration_authorities/has_bindings", method = RequestMethod.POST)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<HasBindingsResponse> hasBindings(
			@RequestBody
			final EntitiesToRemove entitiesToRemove) {

		final HasBindingsResponse hasBindingsResponse = administrationAuthorityRemoveProxy.hasBindings(entitiesToRemove);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (hasBindingsResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Checking administration authorities for bindings.");

		return new ResponseEntity<HasBindingsResponse>(hasBindingsResponse, httpStatus);
	}

	/**
	 * Lock administration authorities.
	 *
	 * @param entitiesToLock the entities to lock
	 * @return the response entity
	 */
	@ApiOperation(value = "Locks the administration authorities given by ids", response = LockEntitiesResponse.class)
	@RequestMapping(value = "/api/administration_authorities/lock", method = RequestMethod.PUT)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<LockEntitiesResponse> lockAdministrationAuthorities(
			@RequestBody
			final EntitiesToLock entitiesToLock) {

		final LockEntitiesResponse lockAdministrationAuthoritiesResponse = administrationAuthorityLockProxy.lockAdministrationAuthorities(entitiesToLock);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (lockAdministrationAuthoritiesResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.LOCK, "OUTCOME=" + httpStatus + "Locking administration authorities.");

		return new ResponseEntity<LockEntitiesResponse>(lockAdministrationAuthoritiesResponse, httpStatus);
	}

	/**
	 * If the requests does not contain the Tenant Id, it is retrieved from the properties file.
	 *
	 * @param requestData
	 */
	private void updateRequestDataToAddTenantId(final CreateUpdateAdministrationAuthorityRequest requestData) {
		if (requestData.getTenantId() == null || requestData.getTenantId().isEmpty()) {
			requestData.setTenantId(PropertiesLoader.getProperty(ConfigPropertiesNames.TENANT_ID.getNameKeyword()));
		}
	}

}
