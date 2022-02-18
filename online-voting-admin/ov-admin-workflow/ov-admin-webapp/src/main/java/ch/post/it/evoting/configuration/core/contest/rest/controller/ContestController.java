/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.rest.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.CreateContestResponse;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.ExcludedContests;
import ch.post.it.evoting.configuration.core.binding.service.BallotsAndContestsBindingProxyService;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.bean.HasBindingsResponse;
import ch.post.it.evoting.configuration.core.commons.http.HttpHelper;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ContestListRESTResource;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ContestListRESTResourceWithPagination;
import ch.post.it.evoting.configuration.core.contest.rest.resource.CreateUpdateContestRESTRequest;
import ch.post.it.evoting.configuration.core.contest.service.ContestLockProxy;
import ch.post.it.evoting.configuration.core.contest.service.ContestProxy;
import ch.post.it.evoting.configuration.core.contest.service.ContestRemoveProxy;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * The Class ContestController.
 */
@Controller
@RequestMapping("/api")
@Api(value = "/contests")
public class ContestController {

	/**
	 * The contest proxy.
	 */
	@Autowired
	private ContestProxy contestProxy;

	/**
	 * The ballots contests binding service.
	 */
	@Autowired
	private BallotsAndContestsBindingProxyService ballotsContestsBindingService;

	/**
	 * The contest remove proxy.
	 */
	@Autowired
	private ContestRemoveProxy contestRemoveProxy;

	/**
	 * The contest lock proxy.
	 */
	@Autowired
	private ContestLockProxy contestLockProxy;

	/**
	 * Gets the contests list.
	 *
	 * @param electionEventId the election event id
	 * @param offset          the offset
	 * @param orderDirections the order directions
	 * @param orderFieldNames the order field names
	 * @param size            the size
	 * @return the contests list
	 */
	@ApiOperation(value = "Get all contests with pagination", response = ContestListRESTResourceWithPagination.class)
	@RequestMapping(value = "/election_events/{electionEventId}/contests", method = RequestMethod.GET)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<ContestListRESTResourceWithPagination> getContestsList(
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

		final ContestListRESTResourceWithPagination contestListResourceWithPagination = contestProxy
				.getContestsWithPagination(electionEventId, paginationInfo);

		HttpStatus httpStatus = HttpStatus.OK;
		final List<ResponseError> errors = contestListResourceWithPagination.getErrors();

		if (errors != null && !errors.isEmpty()) {
			httpStatus = HttpHelper.resolveError(errors);
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Getting the contest list.");

		return new ResponseEntity<>(contestListResourceWithPagination, httpStatus);
	}

	/**
	 * Gets the contest list not bound to ballot.
	 *
	 * @param electionEventId  the election event id
	 * @param excludedContests the excluded contests
	 * @return the contest list not bound to ballot
	 */
	@ApiOperation(value = "Get all unrelated contests with ballots with pagination", response = ContestListRESTResourceWithPagination.class)
	@RequestMapping(value = "/election_events/{electionEventId}/ballots/unbound_contests", method = RequestMethod.POST)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<ContestListRESTResourceWithPagination> getContestListNotBoundToBallot(
			@PathVariable
			final String electionEventId,
			@RequestBody
			final ExcludedContests excludedContests) {

		final PaginationInfo paginationInfo = new PaginationInfo(excludedContests.getOffset(), excludedContests.getSize(),
				excludedContests.getOrderFieldName(), excludedContests.getOrderDirection());

		final ContestListRESTResourceWithPagination contestListResourceWithPagination = ballotsContestsBindingService
				.getNotBoundContestsWithPaginationForBallot(electionEventId, excludedContests.getExcludedContestIds(), paginationInfo);

		HttpStatus httpStatus = HttpStatus.OK;
		final List<ResponseError> errors = contestListResourceWithPagination.getErrors();
		if (errors != null && !errors.isEmpty()) {
			httpStatus = HttpHelper.resolveError(errors);
		}
		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Getting contest list not bound to ballot.");

		return new ResponseEntity<>(contestListResourceWithPagination, httpStatus);
	}

	/**
	 * Removes the contests.
	 *
	 * @param electionEventId  the election event id
	 * @param entitiesToRemove the entities to remove
	 * @return the response entity
	 */
	@ApiOperation(value = "Remove contests by passing the ids", response = RemoveEntitiesResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/contests", method = RequestMethod.DELETE)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<RemoveEntitiesResponse> removeContests(
			@PathVariable
			final String electionEventId,
			@RequestBody
			final EntitiesToRemove entitiesToRemove) {

		final RemoveEntitiesResponse removeContestsResponse = contestRemoveProxy.removeContests(electionEventId, entitiesToRemove);

		HttpStatus httpStatus = HttpStatus.OK;
		final List<ResponseError> errors = removeContestsResponse.getErrors();
		if (errors != null && !errors.isEmpty()) {
			httpStatus = HttpHelper.resolveError(errors);
		}

		LogUtil.info(ActionOnResource.DELETE, "OUTCOME=" + httpStatus + "Removing contests.");

		return new ResponseEntity<>(removeContestsResponse, httpStatus);
	}

	/**
	 * Checks for bindings.
	 *
	 * @param electionEventId  the election event id
	 * @param entitiesToRemove the entities to remove
	 * @return the response entity
	 */
	@ApiOperation(value = "Returns if the contest is related with another entity", response = HasBindingsResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/contests/has_bindings", method = RequestMethod.POST)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<HasBindingsResponse> hasBindings(
			@PathVariable
			final String electionEventId,
			@RequestBody
			final EntitiesToRemove entitiesToRemove) {

		final HasBindingsResponse hasBindingsResponse = contestRemoveProxy.hasBindings(electionEventId, entitiesToRemove);

		HttpStatus httpStatus = HttpStatus.OK;
		final List<ResponseError> errors = hasBindingsResponse.getErrors();
		if (errors != null && !errors.isEmpty()) {
			httpStatus = HttpHelper.resolveError(errors);
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Checking contests for bindings.");

		return new ResponseEntity<>(hasBindingsResponse, httpStatus);
	}

	/**
	 * Lock contests.
	 *
	 * @param electionEventId the election event id
	 * @param entitiesToLock  the entities to lock
	 * @return the response entity
	 */
	@ApiOperation(value = "Locks the contests given by ids", response = LockEntitiesResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/contests/lock", method = RequestMethod.PUT)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<LockEntitiesResponse> lockContests(
			@PathVariable
			final String electionEventId,
			@RequestBody
			final EntitiesToLock entitiesToLock) {

		final LockEntitiesResponse lockContestsResponse = contestLockProxy.lockContests(electionEventId, entitiesToLock);

		HttpStatus httpStatus = HttpStatus.OK;
		final List<ResponseError> errors = lockContestsResponse.getErrors();
		if (errors != null && !errors.isEmpty()) {
			httpStatus = HttpHelper.resolveError(errors);
		}

		LogUtil.info(ActionOnResource.LOCK, "OUTCOME=" + httpStatus + "Locking contests.");

		return new ResponseEntity<>(lockContestsResponse, httpStatus);
	}

	/**
	 * Removes the all contests.
	 *
	 * @param electionEventId the election event id
	 * @return the response entity
	 */
	@ApiOperation(value = "Removes all contests of the election event", response = RemoveEntitiesResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/contests/all", method = RequestMethod.DELETE)
	@PreAuthorize(value = "hasAnyRole('USER','ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<RemoveEntitiesResponse> removeAllContests(
			@PathVariable
			final String electionEventId) {

		final RemoveEntitiesResponse removeContestsResponse = contestRemoveProxy.removeAllContests(electionEventId);

		HttpStatus httpStatus = HttpStatus.OK;
		final List<ResponseError> errors = removeContestsResponse.getErrors();
		if (errors != null && !errors.isEmpty()) {
			httpStatus = HttpHelper.resolveError(errors);
		}

		LogUtil.info(ActionOnResource.DELETE, "OUTCOME=" + httpStatus + "Removing all contests of the election event.");

		return new ResponseEntity<>(removeContestsResponse, httpStatus);
	}

	/**
	 * Checks for bindings all.
	 *
	 * @param electionEventId the election event id
	 * @return the response entity
	 */
	@ApiOperation(value = "Checks all contests for bindings with another entity", response = HasBindingsResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/contests/has_bindings/all", method = RequestMethod.POST)
	@PreAuthorize(value = "hasAnyRole('USER','ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<HasBindingsResponse> hasBindingsAll(
			@PathVariable
			final String electionEventId) {

		final HasBindingsResponse hasBindingsResponse = contestRemoveProxy.hasBindingsAll(electionEventId);

		HttpStatus httpStatus = HttpStatus.OK;
		final List<ResponseError> errors = hasBindingsResponse.getErrors();
		if (errors != null && !errors.isEmpty()) {
			httpStatus = HttpHelper.resolveError(errors);
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Checking all contests for bindings with another entity.");

		return new ResponseEntity<>(hasBindingsResponse, httpStatus);
	}

	/**
	 * Lock all contests.
	 *
	 * @param electionEventId the election event id
	 * @return the response entity
	 */
	@ApiOperation(value = "Locks all contests of the election event", response = LockEntitiesResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/contests/lock/all", method = RequestMethod.PUT)
	@PreAuthorize(value = "hasAnyRole('USER','ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<LockEntitiesResponse> lockAllContests(
			@PathVariable
			final String electionEventId) {

		final LockEntitiesResponse lockContestsResponse = contestLockProxy.lockAllContests(electionEventId);

		HttpStatus httpStatus = HttpStatus.OK;
		final List<ResponseError> errors = lockContestsResponse.getErrors();
		if (errors != null && !errors.isEmpty()) {
			httpStatus = HttpHelper.resolveError(errors);
		}
		LogUtil.info(ActionOnResource.LOCK, "OUTCOME=" + httpStatus + "Locking all contests of the election event.");

		return new ResponseEntity<>(lockContestsResponse, httpStatus);
	}

	/**
	 * Create a new contest
	 *
	 * @return the response entity
	 */
	@ApiOperation(value = "Create a new contest", response = CreateContestResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/contests/create", method = RequestMethod.POST)
	@PreAuthorize(value = "hasAnyRole('USER','ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<CreateContestResponse> createContest(
			@RequestBody
			final CreateUpdateContestRESTRequest requestData,
			@PathVariable
			final String electionEventId) {

		requestData.setElectionEventId(electionEventId);

		LogUtil.info(ActionOnResource.CREATE, "Creating contest");

		final CreateContestResponse createContestResponse = contestProxy.createContest(requestData);

		HttpStatus httpStatus = HttpStatus.OK;
		final List<ResponseError> errors = createContestResponse.getErrors();
		if (errors != null && !errors.isEmpty()) {
			httpStatus = HttpHelper.resolveError(errors);
		}
		LogUtil.info(ActionOnResource.CREATE, "OUTCOME=" + httpStatus + " Creating contest.");

		return new ResponseEntity<>(createContestResponse, httpStatus);

	}

	/**
	 * Create a new contest
	 *
	 * @return the response entity
	 */
	@ApiOperation(value = "Updates a contest", response = CreateContestResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/contests/{fieldName}/{fieldValue}", method = RequestMethod.PUT)
	@PreAuthorize(value = "hasAnyRole('USER','ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<ContestListRESTResource> updateContest(
			@RequestBody
			final CreateUpdateContestRESTRequest requestData,
			@PathVariable
			final String fieldName,
			@PathVariable
			final String fieldValue,
			@PathVariable
			final String electionEventId) {

		requestData.setElectionEventId(electionEventId);

		LogUtil.info(ActionOnResource.CREATE, "Creating contest");

		final ContestListRESTResource contestListRESTResource = contestProxy.updateContests(requestData, fieldName, fieldValue, electionEventId);

		HttpStatus httpStatus = HttpStatus.OK;
		final List<ResponseError> errors = contestListRESTResource.getErrors();
		if (errors != null && !errors.isEmpty()) {
			httpStatus = HttpHelper.resolveError(errors);
		}
		LogUtil.info(ActionOnResource.CREATE, "OUTCOME=" + httpStatus + " Updating contest.");

		return new ResponseEntity<>(contestListRESTResource, httpStatus);

	}

	/**
	 * Gets the contests.
	 *
	 * @param fieldName       the field name
	 * @param fieldValue      the field value
	 * @param electionEventId the election event id
	 * @return the contests
	 */
	@ApiOperation(value = "Get the contests specified by the field value", response = ContestListRESTResource.class)
	@RequestMapping(value = "/election_events/{electionEventId}/contests/{fieldName}/{fieldValue}", method = RequestMethod.GET)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<ContestListRESTResource> getContests(
			@PathVariable
			final String fieldName,
			@PathVariable
			final String fieldValue,
			@PathVariable
			final String electionEventId) {

		final ContestListRESTResource contestListResource = contestProxy.getContests(fieldName, fieldValue, electionEventId);

		HttpStatus httpStatus = HttpStatus.OK;

		if (contestListResource.getErrors() != null && !contestListResource.getErrors().isEmpty()) {
			httpStatus = HttpHelper.resolveError(contestListResource.getErrors());

		}
		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Getting contests by  " + fieldName + "/" + fieldValue);

		return new ResponseEntity<ContestListRESTResource>(contestListResource, httpStatus);
	}
}
