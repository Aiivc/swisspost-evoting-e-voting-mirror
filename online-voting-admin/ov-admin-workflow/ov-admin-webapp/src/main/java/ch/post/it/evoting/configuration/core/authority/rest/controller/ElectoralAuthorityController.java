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

import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateElectoralAuthorityResponse;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateElectoralAuthorityRequest;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.configuration.core.authority.rest.resource.ElectoralAuthorityListResource;
import ch.post.it.evoting.configuration.core.authority.rest.resource.ElectoralAuthorityListResourceWithPagination;
import ch.post.it.evoting.configuration.core.authority.service.ElectoralAuthorityLockProxy;
import ch.post.it.evoting.configuration.core.authority.service.ElectoralAuthorityProxy;
import ch.post.it.evoting.configuration.core.authority.service.ElectoralAuthorityRemoveProxy;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.bean.HasBindingsResponse;
import ch.post.it.evoting.configuration.core.commons.http.HttpHelper;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * The Class ElectoralAuthorityController.
 */
@Controller
@RequestMapping("/api")
@Api(value = "/electoral_authorities")
public class ElectoralAuthorityController {

	/**
	 * The electoral authority proxy.
	 */
	@Autowired
	private ElectoralAuthorityProxy electoralAuthorityProxy;

	/**
	 * The electoral authority remove proxy.
	 */
	@Autowired
	private ElectoralAuthorityRemoveProxy electoralAuthorityRemoveProxy;

	/**
	 * The electoral authority lock proxy.
	 */
	@Autowired
	private ElectoralAuthorityLockProxy electoralAuthorityLockProxy;

	/**
	 * Gets the electoral authority list.
	 *
	 * @param electionEventId the election event id
	 * @param offset          the offset
	 * @param orderDirections the order directions
	 * @param orderFieldNames the order field names
	 * @param size            the size
	 * @return the electoral authority list
	 */
	@ApiOperation(value = "Get electoral authorities list with pagination", response = ElectoralAuthorityListResourceWithPagination.class)
	@RequestMapping(value = "/election_events/{electionEventId}/electoral_authorities", method = RequestMethod.GET)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<ElectoralAuthorityListResourceWithPagination> getElectoralAuthorityList(
			@PathVariable
			final String electionEventId,
			@RequestParam(value = "offset", required = false)
			final String offset,
			@RequestParam(value = "orderDirection", required = false)
			final String orderDirections,
			@RequestParam(value = "orderFieldName", required = false)
			final String orderFieldNames,
			@RequestParam(value = "size", required = false)
			final String size) {

		final PaginationInfo paginationInfo = new PaginationInfo(offset, size, orderFieldNames, orderDirections);

		final ElectoralAuthorityListResourceWithPagination electoralAuthorityListResourceWithPagination = electoralAuthorityProxy
				.getElectoralAuthoritiesWithPagination(electionEventId, paginationInfo);

		HttpStatus httpStatus = HttpStatus.OK;
		final List<ResponseError> errors = electoralAuthorityListResourceWithPagination.getErrors();

		if (errors != null && !errors.isEmpty()) {
			httpStatus = HttpHelper.resolveError(errors);
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Getting the electoral authority list.");

		return new ResponseEntity<ElectoralAuthorityListResourceWithPagination>(electoralAuthorityListResourceWithPagination, httpStatus);
	}

	/**
	 * Creates the electoral authority.
	 *
	 * @param requestData     the request data
	 * @param electionEventId the election event id
	 * @return the response entity
	 */
	@ApiOperation(value = "Create a new electoral authority", response = ElectoralAuthorityListResourceWithPagination.class)
	@RequestMapping(value = "/election_events/{electionEventId}/electoral_authorities", method = RequestMethod.POST)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<CreateElectoralAuthorityResponse> createElectoralAuthority(
			@RequestBody
			final CreateUpdateElectoralAuthorityRequest requestData,
			@PathVariable
			final String electionEventId) {

		requestData.setElectionEventId(electionEventId);
		final CreateElectoralAuthorityResponse createElectoralAuthorityResponse = electoralAuthorityProxy.createElectoralAuthority(requestData);

		HttpStatus httpStatus = HttpStatus.OK;

		if (createElectoralAuthorityResponse.getErrors() != null && !createElectoralAuthorityResponse.getErrors().isEmpty()) {
			httpStatus = HttpHelper.resolveError(createElectoralAuthorityResponse.getErrors());
		}

		LogUtil.info(ActionOnResource.CREATE, "OUTCOME=" + httpStatus + "Creating electoral authority.");

		return new ResponseEntity<CreateElectoralAuthorityResponse>(createElectoralAuthorityResponse, httpStatus);
	}

	/**
	 * Update electoral authorities.
	 *
	 * @param updateElectoralAuthorityRequest the update electoral authority request
	 * @param fieldName                       the field name
	 * @param fieldValue                      the field value
	 * @param electionEventId                 the election event id
	 * @return the response entity
	 */
	@ApiOperation(value = "Updates an electoral authority by fieldName and value. Use as fieldName the \"id\"", response = ElectoralAuthorityListResource.class)
	@RequestMapping(value = "/election_events/{electionEventId}/electoral_authorities/{fieldName}/{fieldValue}", method = RequestMethod.PUT)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<ElectoralAuthorityListResource> updateElectoralAuthorities(
			@RequestBody
			final CreateUpdateElectoralAuthorityRequest updateElectoralAuthorityRequest,
			@PathVariable
			final String fieldName,
			@PathVariable
			final String fieldValue,
			@PathVariable
			final String electionEventId) {

		ElectoralAuthorityListResource electoralAuthorityListResource = new ElectoralAuthorityListResource();
		HttpStatus httpStatus = HttpStatus.OK;
		try {
			updateElectoralAuthorityRequest.setElectionEventId(electionEventId);

			electoralAuthorityListResource = electoralAuthorityProxy
					.updateElectoralAuthorities(updateElectoralAuthorityRequest, fieldName, fieldValue);

			if (electoralAuthorityListResource.getErrors() != null && !electoralAuthorityListResource.getErrors().isEmpty()) {
				httpStatus = HttpHelper.resolveError(electoralAuthorityListResource.getErrors());
				return new ResponseEntity<ElectoralAuthorityListResource>(electoralAuthorityListResource, httpStatus);
			}

			LogUtil.info(ActionOnResource.UPDATE, "OUTCOME=" + httpStatus + "Updating electoral authorities by  " + fieldName + "/" + fieldValue);

		} catch (final TransactionSystemException rbe) {
			LogUtil.warn(rbe, "Error trying to update electoral authorities.");
			httpStatus = HttpStatus.BAD_REQUEST;
			electoralAuthorityListResource.getErrors()
					.add(ResponseError.createError("ElectoralAuthority", "N/A", "system.electoralAuthority.could.not.update"));
		}

		return new ResponseEntity<ElectoralAuthorityListResource>(electoralAuthorityListResource, httpStatus);
	}

	/**
	 * Gets the electoral authorities.
	 *
	 * @param fieldName       the field name
	 * @param fieldValue      the field value
	 * @param electionEventId the election event id
	 * @return the electoral authorities
	 */
	@ApiOperation(value = "Get electoral authorities by fieldName and value. Use as fieldName the \"id\"", response = ElectoralAuthorityListResource.class)
	@RequestMapping(value = "/election_events/{electionEventId}/electoral_authorities/{fieldName}/{fieldValue}", method = RequestMethod.GET)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<ElectoralAuthorityListResource> getElectoralAuthorities(
			@PathVariable
			final String fieldName,
			@PathVariable
			final String fieldValue,
			@PathVariable
			final String electionEventId) {

		final ElectoralAuthorityListResource electoralAuthorityListResource = electoralAuthorityProxy
				.getElectoralAuthorities(fieldName, fieldValue, electionEventId);

		HttpStatus httpStatus = HttpStatus.OK;

		if (electoralAuthorityListResource.getErrors() != null && !electoralAuthorityListResource.getErrors().isEmpty()) {
			httpStatus = HttpHelper.resolveError(electoralAuthorityListResource.getErrors());
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Getting electoral authorities by  " + fieldName + "/" + fieldValue);

		return new ResponseEntity<ElectoralAuthorityListResource>(electoralAuthorityListResource, httpStatus);
	}

	/**
	 * Removes the electoral authorities.
	 *
	 * @param electionEventId  the election event id
	 * @param entitiesToRemove the entities to remove
	 * @return the response entity
	 */
	@ApiOperation(value = "Remove electoral authorities by passing the ids", response = RemoveEntitiesResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/electoral_authorities", method = RequestMethod.DELETE)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<RemoveEntitiesResponse> removeElectoralAuthorities(
			@PathVariable
			final String electionEventId,
			@RequestBody
			final EntitiesToRemove entitiesToRemove) {

		final RemoveEntitiesResponse removeElectoralAuthoritiesResponse = electoralAuthorityRemoveProxy
				.removeElectoralAuthorities(electionEventId, entitiesToRemove);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (removeElectoralAuthoritiesResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.DELETE, "OUTCOME=" + httpStatus + "Removing electoral authorities.");

		return new ResponseEntity<RemoveEntitiesResponse>(removeElectoralAuthoritiesResponse, httpStatus);
	}

	/**
	 * Checks for bindings.
	 *
	 * @param electionEventId  the election event id
	 * @param entitiesToRemove the entities to remove
	 * @return the response entity
	 */
	@ApiOperation(value = "Returns if the electoral authority is related with another entity", response = HasBindingsResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/electoral_authorities/has_bindings", method = RequestMethod.POST)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<HasBindingsResponse> hasBindings(
			@PathVariable
			final String electionEventId,
			@RequestBody
			final EntitiesToRemove entitiesToRemove) {

		final HasBindingsResponse hasBindingsResponse = electoralAuthorityRemoveProxy.hasBindings(electionEventId, entitiesToRemove);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (hasBindingsResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Checking electoral authorities for bindings.");

		return new ResponseEntity<HasBindingsResponse>(hasBindingsResponse, httpStatus);
	}

	/**
	 * Lock electoral authorities.
	 *
	 * @param electionEventId the election event id
	 * @param entitiesToLock  the entities to lock
	 * @return the response entity
	 */
	@ApiOperation(value = "Locks the electoral authorities given by ids", response = LockEntitiesResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/electoral_authorities/lock", method = RequestMethod.PUT)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<LockEntitiesResponse> lockElectoralAuthorities(
			@PathVariable
			final String electionEventId,
			@RequestBody
			final EntitiesToLock entitiesToLock) {

		final LockEntitiesResponse removeElectoralAuthoritiesResponse = electoralAuthorityLockProxy
				.lockElectoralAuthorities(electionEventId, entitiesToLock);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (removeElectoralAuthoritiesResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.LOCK, "OUTCOME=" + httpStatus + "Locking electoral authorities.");

		return new ResponseEntity<LockEntitiesResponse>(removeElectoralAuthoritiesResponse, httpStatus);
	}

	/**
	 * Removes the all electoral authorities.
	 *
	 * @param electionEventId the election event id
	 * @return the response entity
	 */
	@ApiOperation(value = "Remove all electoral authorities of the election event", response = RemoveEntitiesResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/electoral_authorities/all", method = RequestMethod.DELETE)
	@PreAuthorize(value = "hasAnyRole('USER','ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<RemoveEntitiesResponse> removeAllElectoralAuthorities(
			@PathVariable
			final String electionEventId) {

		final RemoveEntitiesResponse removeElectoralAuthoritiesResponse = electoralAuthorityRemoveProxy.removeAllElectoralAuthorities(electionEventId);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (removeElectoralAuthoritiesResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.DELETE, "OUTCOME=" + httpStatus + "Removing all electoral authorities of the election event.");

		return new ResponseEntity<RemoveEntitiesResponse>(removeElectoralAuthoritiesResponse, httpStatus);
	}

	/**
	 * Checks for bindings all.
	 *
	 * @param electionEventId the election event id
	 * @return the response entity
	 */
	@ApiOperation(value = "Checks all electoral authorities for bindings with another entity", response = HasBindingsResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/electoral_authorities/has_bindings/all", method = RequestMethod.POST)
	@PreAuthorize(value = "hasAnyRole('USER','ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<HasBindingsResponse> hasBindingsAll(
			@PathVariable
			final String electionEventId) {

		final HasBindingsResponse hasBindingsResponse = electoralAuthorityRemoveProxy.hasBindingsAll(electionEventId);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (hasBindingsResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Checking all electoral authorities of the election event for bindings.");

		return new ResponseEntity<HasBindingsResponse>(hasBindingsResponse, httpStatus);
	}

	/**
	 * Lock all electoral authorities.
	 *
	 * @param electionEventId the election event id
	 * @return the response entity
	 */
	@ApiOperation(value = "Locks all electoral authorities of the election event", response = LockEntitiesResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/electoral_authorities/lock/all", method = RequestMethod.PUT)
	@PreAuthorize(value = "hasAnyRole('USER','ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<LockEntitiesResponse> lockAllElectoralAuthorities(
			@PathVariable
			final String electionEventId) {

		final LockEntitiesResponse removeElectoralAuthoritiesResponse = electoralAuthorityLockProxy.lockAllElectoralAuthorities(electionEventId);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (removeElectoralAuthoritiesResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.LOCK, "OUTCOME=" + httpStatus + "Locking all electoral authorities of the election event.");

		return new ResponseEntity<LockEntitiesResponse>(removeElectoralAuthoritiesResponse, httpStatus);
	}

}
