/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCardSet.rest.controller;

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

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.CreateUpdateVotingCardSetRequest;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.CreateVotingCardSetResponse;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxListResource;
import ch.post.it.evoting.configuration.core.binding.service.VotingCardSetsAndBallotBoxesBindingProxyService;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.http.HttpHelper;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.votingCardSet.rest.resource.VotingCardSetListResource;
import ch.post.it.evoting.configuration.core.votingCardSet.rest.resource.VotingCardSetListResourceWithPagination;
import ch.post.it.evoting.configuration.core.votingCardSet.service.VotingCardSetLockProxy;
import ch.post.it.evoting.configuration.core.votingCardSet.service.VotingCardSetProxy;
import ch.post.it.evoting.configuration.core.votingCardSet.service.VotingCardSetRemoveProxy;
import ch.post.it.evoting.configuration.core.votingCardSet.service.impl.ExcludedVotingCardSets;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * The Class VotingCardSetController.
 */
@Controller
@Api(value = "/voting_card_sets")
public class VotingCardSetController {

	/**
	 * The voting card set proxy.
	 */
	@Autowired
	private VotingCardSetProxy votingCardSetProxy;

	/**
	 * The voting card set remove proxy service.
	 */
	@Autowired
	private VotingCardSetRemoveProxy votingCardSetRemoveProxyService;

	/**
	 * The voting card sets ballot boxes binding proxy service.
	 */
	@Autowired
	private VotingCardSetsAndBallotBoxesBindingProxyService votingCardSetsAndBallotBoxesBindingProxyService;

	/**
	 * The voting card set lock proxy.
	 */
	@Autowired
	private VotingCardSetLockProxy votingCardSetLockProxy;

	/**
	 * Gets the voting card set list.
	 *
	 * @param electionEventId the election event id
	 * @param offset          the offset
	 * @param orderDirections the order directions
	 * @param orderFieldNames the order field names
	 * @param size            the size
	 * @return the voting card set list
	 */
	@ApiOperation(value = "Get all voting card sets with pagination", response = VotingCardSetListResourceWithPagination.class)
	@RequestMapping(value = "/api/election_events/{electionEventId}/voting_card_sets", method = RequestMethod.GET)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<VotingCardSetListResourceWithPagination> getVotingCardSetList(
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

		final VotingCardSetListResourceWithPagination votingCardSetListResourceWithPagination = votingCardSetProxy
				.getVotingCardSetsWithPagination(electionEventId, paginationInfo);

		HttpStatus httpStatus = HttpStatus.OK;
		final List<ResponseError> errors = votingCardSetListResourceWithPagination.getErrors();

		if (errors != null && !errors.isEmpty()) {
			httpStatus = HttpHelper.resolveError(errors);
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Getting the voting card set list.");

		return new ResponseEntity<VotingCardSetListResourceWithPagination>(votingCardSetListResourceWithPagination, httpStatus);
	}

	/**
	 * Gets the voting card sets.
	 *
	 * @param fieldName       the field name
	 * @param fieldValue      the field value
	 * @param electionEventId the election event id
	 * @return the voting card sets
	 */
	@ApiOperation(value = "Get voting card sets by fieldName and value. Use as fieldName the \"id\"", response = BallotBoxListResource.class)
	@RequestMapping(value = "/api/election_events/{electionEventId}/voting_card_sets/{fieldName}/{fieldValue}", method = RequestMethod.GET)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<VotingCardSetListResource> getVotingCardSets(
			@PathVariable
			final String fieldName,
			@PathVariable
			final String fieldValue,
			@PathVariable
			final String electionEventId) {

		final VotingCardSetListResource votingCardSetListResource = votingCardSetProxy.getVotingCardSets(fieldName, fieldValue, electionEventId);

		HttpStatus httpStatus = HttpStatus.OK;

		if (votingCardSetListResource.getErrors() != null && !votingCardSetListResource.getErrors().isEmpty()) {
			httpStatus = HttpHelper.resolveError(votingCardSetListResource.getErrors());
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Getting voting card sets by  " + fieldName + "/" + fieldValue);

		return new ResponseEntity<VotingCardSetListResource>(votingCardSetListResource, httpStatus);
	}

	/**
	 * Creates the voting card set.
	 *
	 * @param requestData     the request data
	 * @param electionEventId the election event id
	 * @return the response entity
	 */
	@ApiOperation(value = "Creates a new voting card set", response = CreateVotingCardSetResponse.class)
	@RequestMapping(value = "/api/election_events/{electionEventId}/voting_card_sets", method = RequestMethod.POST)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<CreateVotingCardSetResponse> createVotingCardSet(
			@RequestBody
			final CreateUpdateVotingCardSetRequest requestData,
			@PathVariable
			final String electionEventId) {

		requestData.setElectionEventId(electionEventId);

		final CreateVotingCardSetResponse createVotingCardSetResponse = votingCardSetProxy.createVotingCardSet(requestData);

		HttpStatus httpStatus = HttpStatus.OK;

		if (createVotingCardSetResponse.getErrors() != null && !createVotingCardSetResponse.getErrors().isEmpty()) {
			httpStatus = HttpHelper.resolveError(createVotingCardSetResponse.getErrors());
		}

		LogUtil.info(ActionOnResource.CREATE, "OUTCOME=" + httpStatus + "Creating voting card set.");

		return new ResponseEntity<CreateVotingCardSetResponse>(createVotingCardSetResponse, httpStatus);
	}

	/**
	 * Update voting card sets.
	 *
	 * @param updateVotingCardSetRequest the update voting card set request
	 * @param fieldName                  the field name
	 * @param fieldValue                 the field value
	 * @param electionEventId            the election event id
	 * @return the response entity
	 */
	@ApiOperation(value = "Updates a voting card set by fieldName and values. Use as fieldName the \"id\"", response = VotingCardSetListResource.class)
	@RequestMapping(value = "/api/election_events/{electionEventId}/voting_card_sets/{fieldName}/{fieldValue}", method = RequestMethod.PUT)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<VotingCardSetListResource> updateVotingCardSets(
			@RequestBody
			final CreateUpdateVotingCardSetRequest updateVotingCardSetRequest,
			@PathVariable
			final String fieldName,
			@PathVariable
			final String fieldValue,
			@PathVariable
			final String electionEventId) {

		VotingCardSetListResource votingCardSetListResource = new VotingCardSetListResource();
		HttpStatus httpStatus = HttpStatus.OK;
		try {
			votingCardSetListResource = votingCardSetProxy.updateVotingCardSets(updateVotingCardSetRequest, fieldName, fieldValue, electionEventId);

			if (votingCardSetListResource.getErrors() != null && !votingCardSetListResource.getErrors().isEmpty()) {
				httpStatus = HttpHelper.resolveError(votingCardSetListResource.getErrors());
				return new ResponseEntity<VotingCardSetListResource>(votingCardSetListResource, httpStatus);
			}
		} catch (final TransactionSystemException rbe) {
			LogUtil.warn(rbe, "Error trying to update voting card sets.");
			httpStatus = HttpStatus.BAD_REQUEST;
			votingCardSetListResource.getErrors().add(ResponseError.createError("VotingCardSet", "N/A", "system.votingCardSet.could.not.update"));
		}

		LogUtil.info(ActionOnResource.UPDATE, "OUTCOME=" + httpStatus + "Updating voting card sets by  " + fieldName + "/" + fieldValue);

		return new ResponseEntity<VotingCardSetListResource>(votingCardSetListResource, httpStatus);
	}

	/**
	 * Gets the voting card set list not bound to ballot box.
	 *
	 * @param ballotBoxId            the ballot box id
	 * @param excludedVotingCardSets the excluded voting card sets
	 * @return the voting card set list not bound to ballot box
	 */
	@ApiOperation(value = "Get all unrelated voting card sets with ballot boxes with pagination", response = VotingCardSetListResourceWithPagination.class)
	@RequestMapping(value = "/api/ballot_boxes/{ballotBoxId}/unbound_voting_card_sets", method = RequestMethod.POST)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<VotingCardSetListResourceWithPagination> getVotingCardSetListNotBoundToBallotBox(
			@PathVariable
			final String ballotBoxId,
			@RequestBody
			final ExcludedVotingCardSets excludedVotingCardSets) {

		final PaginationInfo paginationInfo = new PaginationInfo(excludedVotingCardSets.getOffset(), excludedVotingCardSets.getSize(),
				excludedVotingCardSets.getOrderFieldName(), excludedVotingCardSets.getOrderDirection());

		final VotingCardSetListResourceWithPagination votingCardSetListResourceWithPagination = votingCardSetsAndBallotBoxesBindingProxyService
				.getNotBoundVotingCardSetsForBallotBox(ballotBoxId, excludedVotingCardSets.getExcludedVotingCardSetIds(), paginationInfo);

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + HttpStatus.OK + "Getting voting card set list not bound to ballot box.");

		return new ResponseEntity<VotingCardSetListResourceWithPagination>(votingCardSetListResourceWithPagination, HttpStatus.OK);
	}

	/**
	 * Removes the voting card sets.
	 *
	 * @param electionEventId  the election event id
	 * @param entitiesToRemove the entities to remove
	 * @return the response entity
	 */
	@ApiOperation(value = "Removes voting card sets by passing the ids", response = RemoveEntitiesResponse.class)
	@RequestMapping(value = "/api/election_events/{electionEventId}/voting_card_sets", method = RequestMethod.DELETE)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<RemoveEntitiesResponse> removeVotingCardSets(
			@PathVariable
			final String electionEventId,
			@RequestBody
			final EntitiesToRemove entitiesToRemove) {

		final RemoveEntitiesResponse removeVotingCardSetsResponse = votingCardSetRemoveProxyService.removeVotingCardSets(electionEventId, entitiesToRemove);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (removeVotingCardSetsResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.DELETE, "OUTCOME=" + httpStatus + "Removing voting card sets.");

		return new ResponseEntity<RemoveEntitiesResponse>(removeVotingCardSetsResponse, httpStatus);
	}

	/**
	 * Lock ballot boxes.
	 *
	 * @param electionEventId the election event id
	 * @param entitiesToLock  the entities to lock
	 * @return the response entity
	 */
	@ApiOperation(value = "Locks the voting card sets given by ids", response = LockEntitiesResponse.class)
	@RequestMapping(value = "/api/election_events/{electionEventId}/voting_card_sets/lock", method = RequestMethod.PUT)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<LockEntitiesResponse> lockVotingCardSets(
			@PathVariable
			final String electionEventId,
			@RequestBody
			final EntitiesToLock entitiesToLock) {

		final LockEntitiesResponse lockVotingCardSetsResponse = votingCardSetLockProxy.lockVotingCardSets(electionEventId, entitiesToLock);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (lockVotingCardSetsResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.LOCK, "OUTCOME=" + httpStatus + "Locking voting card sets.");

		return new ResponseEntity<LockEntitiesResponse>(lockVotingCardSetsResponse, httpStatus);
	}

	/**
	 * Removes the all voting card sets.
	 *
	 * @param electionEventId the election event id
	 * @return the response entity
	 */
	@ApiOperation(value = "Removes all voting card sets  of the election event", response = RemoveEntitiesResponse.class)
	@RequestMapping(value = "/api/election_events/{electionEventId}/voting_card_sets/all", method = RequestMethod.DELETE)
	@PreAuthorize(value = "hasAnyRole('USER','ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<RemoveEntitiesResponse> removeAllVotingCardSets(
			@PathVariable
			final String electionEventId) {

		final RemoveEntitiesResponse removeVotingCardSetsResponse = votingCardSetRemoveProxyService.removeAllVotingCardSets(electionEventId);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (removeVotingCardSetsResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.DELETE, "OUTCOME=" + httpStatus + "Removing all voting card sets of the election event.");

		return new ResponseEntity<RemoveEntitiesResponse>(removeVotingCardSetsResponse, httpStatus);
	}

	/**
	 * Lock all voting card sets.
	 *
	 * @param electionEventId the election event id
	 * @return the response entity
	 */
	@ApiOperation(value = "Locks all voting card sets of the election event", response = LockEntitiesResponse.class)
	@RequestMapping(value = "/api/election_events/{electionEventId}/voting_card_sets/lock/all", method = RequestMethod.PUT)
	@PreAuthorize(value = "hasAnyRole('USER','ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<LockEntitiesResponse> lockAllVotingCardSets(
			@PathVariable
			final String electionEventId) {

		final LockEntitiesResponse lockVotingCardSetsResponse = votingCardSetLockProxy.lockAllVotingCardSets(electionEventId);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (lockVotingCardSetsResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.LOCK, "OUTCOME=" + httpStatus + "Locking all voting card sets of the election event.");

		return new ResponseEntity<LockEntitiesResponse>(lockVotingCardSetsResponse, httpStatus);
	}

}
