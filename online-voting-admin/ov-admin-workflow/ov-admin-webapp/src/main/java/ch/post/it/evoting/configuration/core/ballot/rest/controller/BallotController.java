/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballot.rest.controller;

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

import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.CreateBallotResponse;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.CreateUpdateBallotRequest;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.BallotListResource;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.BallotListResourceWithPagination;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.ExcludedBallots;
import ch.post.it.evoting.configuration.core.ballot.service.BallotLockProxy;
import ch.post.it.evoting.configuration.core.ballot.service.BallotProxy;
import ch.post.it.evoting.configuration.core.ballot.service.BallotRemoveProxy;
import ch.post.it.evoting.configuration.core.binding.service.BallotsAndContestsBindingProxyService;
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
 * The Class BallotController.
 */
@Controller
@RequestMapping("/api")
@Api(value = "/ballots")
public class BallotController {

	/**
	 * The ballot proxy.
	 */
	@Autowired
	private BallotProxy ballotProxy;

	/**
	 * The ballots contests binding service.
	 */
	@Autowired
	private BallotsAndContestsBindingProxyService ballotsContestsBindingService;

	/**
	 * The ballot remove proxy.
	 */
	@Autowired
	private BallotRemoveProxy ballotRemoveProxy;

	/**
	 * The ballot lock proxy.
	 */
	@Autowired
	private BallotLockProxy ballotLockProxy;

	/**
	 * Gets the ballot list.
	 *
	 * @param electionEventId the election event id
	 * @param offset          the offset
	 * @param orderDirections the order directions
	 * @param orderFieldNames the order field names
	 * @param size            the size
	 * @return the ballot list
	 */
	@ApiOperation(value = "Get all ballots with pagination", response = BallotListResourceWithPagination.class)
	@RequestMapping(value = "/election_events/{electionEventId}/ballots", method = RequestMethod.GET)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<BallotListResourceWithPagination> getBallotList(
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

		final BallotListResourceWithPagination ballotListResourceWithPagination = ballotProxy.getBallotsWithPagination(electionEventId, paginationInfo);

		HttpStatus httpStatus = HttpStatus.OK;
		final List<ResponseError> errors = ballotListResourceWithPagination.getErrors();

		if (errors != null && !errors.isEmpty()) {
			httpStatus = HttpHelper.resolveError(errors);
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Getting the ballot list.");

		return new ResponseEntity<BallotListResourceWithPagination>(ballotListResourceWithPagination, httpStatus);
	}

	/**
	 * Gets the ballot list not bound to contest.
	 *
	 * @param electionEventId the election event id
	 * @param excludedBallots the excluded ballots
	 * @return the ballot list not bound to contest
	 */
	@ApiOperation(value = "Get all unrelated ballots with contests with pagination", response = BallotListResourceWithPagination.class)
	@RequestMapping(value = "/election_events/{electionEventId}/contests/unbound_ballots", method = RequestMethod.POST)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<BallotListResourceWithPagination> getBallotListNotBoundToContest(
			@PathVariable
			final String electionEventId,
			@RequestBody
			final ExcludedBallots excludedBallots) {

		final PaginationInfo paginationInfo = new PaginationInfo(excludedBallots.getOffset(), excludedBallots.getSize(),
				excludedBallots.getOrderFieldName(), excludedBallots.getOrderDirection());

		final BallotListResourceWithPagination ballotListResourceWithPagination = ballotsContestsBindingService
				.getNotBoundBallotsWithPaginationForContest(electionEventId, excludedBallots.getExcludedBallotIds(), paginationInfo);

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + HttpStatus.OK + "Getting ballot list not bound to contest.");

		return new ResponseEntity<BallotListResourceWithPagination>(ballotListResourceWithPagination, HttpStatus.OK);
	}

	/**
	 * Gets the ballots.
	 *
	 * @param fieldName       the field name
	 * @param fieldValue      the field value
	 * @param electionEventId the election event id
	 * @return the ballots
	 */
	@ApiOperation(value = "Get ballots by fieldName and value. Use as fieldName the \"id\"", response = BallotListResource.class)
	@RequestMapping(value = "/election_events/{electionEventId}/ballots/{fieldName}/{fieldValue}", method = RequestMethod.GET)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<BallotListResource> getBallots(
			@PathVariable
			final String fieldName,
			@PathVariable
			final String fieldValue,
			@PathVariable
			final String electionEventId) {

		final BallotListResource ballotListResource = ballotProxy.getBallots(fieldName, fieldValue, electionEventId);

		HttpStatus httpStatus = HttpStatus.OK;

		if (ballotListResource.getErrors() != null && !ballotListResource.getErrors().isEmpty()) {
			httpStatus = HttpHelper.resolveError(ballotListResource.getErrors());
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Getting ballots by  " + fieldName + "/" + fieldValue);

		return new ResponseEntity<BallotListResource>(ballotListResource, httpStatus);
	}

	/**
	 * Creates the ballot.
	 *
	 * @param requestData     the request data
	 * @param electionEventId the election event id
	 * @return the response entity
	 */
	@ApiOperation(value = "Creates a new ballot", response = CreateBallotResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/ballots", method = RequestMethod.POST)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<CreateBallotResponse> createBallot(
			@RequestBody
			final CreateUpdateBallotRequest requestData,
			@PathVariable
			final String electionEventId) {

		requestData.setElectionEventId(electionEventId);
		final CreateBallotResponse createBallotResponse = ballotProxy.createBallot(requestData);

		HttpStatus httpStatus = HttpStatus.OK;

		if (createBallotResponse.getErrors() != null && !createBallotResponse.getErrors().isEmpty()) {
			httpStatus = HttpHelper.resolveError(createBallotResponse.getErrors());
		}

		LogUtil.info(ActionOnResource.CREATE, "OUTCOME=" + httpStatus + "Creating ballot.");

		return new ResponseEntity<CreateBallotResponse>(createBallotResponse, httpStatus);
	}

	/*
	 */

	/**
	 * Update ballots.
	 *
	 * @param updateBallotRequest the update ballot request
	 * @param fieldName           the field name
	 * @param fieldValue          the field value
	 * @param electionEventId     the election event id
	 * @return the response entity
	 */
	@ApiOperation(value = "Updates a ballot by fieldName and values. Use as fieldName the \"id\"", response = BallotListResource.class)
	@RequestMapping(value = "/election_events/{electionEventId}/ballots/{fieldName}/{fieldValue}", method = RequestMethod.PUT)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<BallotListResource> updateBallots(
			@RequestBody
			final CreateUpdateBallotRequest updateBallotRequest,
			@PathVariable
			final String fieldName,
			@PathVariable
			final String fieldValue,
			@PathVariable
			final String electionEventId) {

		BallotListResource ballotListResource = new BallotListResource();
		HttpStatus httpStatus = HttpStatus.OK;
		try {
			updateBallotRequest.setElectionEventId(electionEventId);

			ballotListResource = ballotProxy.updateBallots(updateBallotRequest, fieldName, fieldValue);

			if (ballotListResource.getErrors() != null && !ballotListResource.getErrors().isEmpty()) {
				httpStatus = HttpHelper.resolveError(ballotListResource.getErrors());
				return new ResponseEntity<BallotListResource>(ballotListResource, httpStatus);
			}

			LogUtil.info(ActionOnResource.UPDATE, "OUTCOME=" + httpStatus + "Updating ballots by  " + fieldName + "/" + fieldValue);

		} catch (final TransactionSystemException rbe) {
			LogUtil.warn(rbe, "Error trying to update ballots.");
			httpStatus = HttpStatus.BAD_REQUEST;
			ballotListResource.getErrors().add(ResponseError.createError("Ballot", "N/A", "system.ballot.could.not.update"));
		}

		return new ResponseEntity<BallotListResource>(ballotListResource, httpStatus);
	}

	/**
	 * Removes the ballots.
	 *
	 * @param electionEventId  the election event id
	 * @param entitiesToRemove the entities to remove
	 * @return the response entity
	 */
	@ApiOperation(value = "Remove ballots by passing the ids", response = RemoveEntitiesResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/ballots", method = RequestMethod.DELETE)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<RemoveEntitiesResponse> removeBallots(
			@PathVariable
			final String electionEventId,
			@RequestBody
			final EntitiesToRemove entitiesToRemove) {

		final RemoveEntitiesResponse removeBallotsResponse = ballotRemoveProxy.removeBallots(electionEventId, entitiesToRemove);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (removeBallotsResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.DELETE, "OUTCOME=" + httpStatus + "Removing ballots.");

		return new ResponseEntity<RemoveEntitiesResponse>(removeBallotsResponse, httpStatus);
	}

	/**
	 * Checks for bindings.
	 *
	 * @param electionEventId  the election event id
	 * @param entitiesToRemove the entities to remove
	 * @return the response entity
	 */
	@ApiOperation(value = "Returns if the ballot is related with another entity", response = HasBindingsResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/ballots/has_bindings", method = RequestMethod.POST)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<HasBindingsResponse> hasBindings(
			@PathVariable
			final String electionEventId,
			@RequestBody
			final EntitiesToRemove entitiesToRemove) {

		final HasBindingsResponse hasBindingsResponse = ballotRemoveProxy.hasBindings(electionEventId, entitiesToRemove);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (hasBindingsResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Checking ballot for bindings.");

		return new ResponseEntity<HasBindingsResponse>(hasBindingsResponse, httpStatus);
	}

	/**
	 * Lock ballots.
	 *
	 * @param electionEventId the election event id
	 * @param entitiesToLock  the entities to lock
	 * @return the response entity
	 */
	@ApiOperation(value = "Locks the ballots given by ids", response = LockEntitiesResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/ballots/lock", method = RequestMethod.PUT)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<LockEntitiesResponse> lockBallots(
			@PathVariable
			final String electionEventId,
			@RequestBody
			final EntitiesToLock entitiesToLock) {

		final LockEntitiesResponse lockBallotsResponse = ballotLockProxy.lockBallots(electionEventId, entitiesToLock);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (lockBallotsResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.LOCK, "OUTCOME=" + httpStatus + "Locking ballots.");

		return new ResponseEntity<LockEntitiesResponse>(lockBallotsResponse, httpStatus);
	}

	/**
	 * Removes the all ballots.
	 *
	 * @param electionEventId the election event id
	 * @return the response entity
	 */
	@ApiOperation(value = "Removes all ballots of the election event", response = RemoveEntitiesResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/ballots/all", method = RequestMethod.DELETE)
	@PreAuthorize(value = "hasAnyRole('USER','ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<RemoveEntitiesResponse> removeAllBallots(
			@PathVariable
			final String electionEventId) {

		final RemoveEntitiesResponse removeBallotsResponse = ballotRemoveProxy.removeAllBallots(electionEventId);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (removeBallotsResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.DELETE, "OUTCOME=" + httpStatus + "Removing all ballots of the election event.");

		return new ResponseEntity<RemoveEntitiesResponse>(removeBallotsResponse, httpStatus);
	}

	/**
	 * Checks for bindings all.
	 *
	 * @param electionEventId the election event id
	 * @return the response entity
	 */
	@ApiOperation(value = "Checks all ballots for bindings with another entity", response = HasBindingsResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/ballots/has_bindings/all", method = RequestMethod.POST)
	@PreAuthorize(value = "hasAnyRole('USER','ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<HasBindingsResponse> hasBindingsAll(
			@PathVariable
			final String electionEventId) {

		final HasBindingsResponse hasBindingsResponse = ballotRemoveProxy.hasBindingsAll(electionEventId);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (hasBindingsResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Checking all ballots of the election event for bindings.");

		return new ResponseEntity<HasBindingsResponse>(hasBindingsResponse, httpStatus);
	}

	/**
	 * Lock all ballots.
	 *
	 * @param electionEventId the election event id
	 * @return the response entity
	 */
	@ApiOperation(value = "Locks all ballots of the election event", response = LockEntitiesResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/ballots/lock/all", method = RequestMethod.PUT)
	@PreAuthorize(value = "hasAnyRole('USER','ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<LockEntitiesResponse> lockAllBallots(
			@PathVariable
			final String electionEventId) {

		final LockEntitiesResponse lockBallotsResponse = ballotLockProxy.lockAllBallots(electionEventId);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (lockBallotsResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.LOCK, "OUTCOME=" + httpStatus + "Locking all ballots of the election event.");

		return new ResponseEntity<LockEntitiesResponse>(lockBallotsResponse, httpStatus);
	}

}
