/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.rest.controller;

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

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.CreateBallotBoxResponse;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.CreateUpdateBallotBoxRequest;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.MixDecryptEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBoxType;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxListResource;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxListResourceWithPagination;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.ExcludedBallotBoxes;
import ch.post.it.evoting.configuration.core.ballotBox.service.BallotBoxLockProxy;
import ch.post.it.evoting.configuration.core.ballotBox.service.BallotBoxMixDecryptProxy;
import ch.post.it.evoting.configuration.core.ballotBox.service.BallotBoxProxy;
import ch.post.it.evoting.configuration.core.ballotBox.service.BallotBoxRemoveProxy;
import ch.post.it.evoting.configuration.core.binding.service.BallotAndBallotBoxesBindingProxyService;
import ch.post.it.evoting.configuration.core.binding.service.ElectoralAuthorityAndBallotBoxesBindingProxyService;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToMixDecrypt;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.bean.HasBindingsResponse;
import ch.post.it.evoting.configuration.core.commons.http.HttpHelper;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * The Class BallotBoxController.
 */
@Controller
@RequestMapping("/api")
@Api(value = "/ballot_boxes")
public class BallotBoxController {

	/**
	 * The ballot box proxy.
	 */
	@Autowired
	private BallotBoxProxy ballotBoxProxy;

	/**
	 * The ballot to ballot boxes binding proxy service.
	 */
	@Autowired
	private BallotAndBallotBoxesBindingProxyService ballotToBallotBoxesBindingProxyService;

	/**
	 * The electoral authority to ballot boxes binding proxy service.
	 */
	@Autowired
	private ElectoralAuthorityAndBallotBoxesBindingProxyService electoralAuthorityToBallotBoxesBindingProxyService;

	/**
	 * The ballot box remove proxy.
	 */
	@Autowired
	private BallotBoxRemoveProxy ballotBoxRemoveProxy;

	/**
	 * The ballot box lock proxy.
	 */
	@Autowired
	private BallotBoxLockProxy ballotBoxLockProxy;

	/**
	 * The ballot box mix and decrypt proxy.
	 */
	@Autowired
	private BallotBoxMixDecryptProxy ballotBoxMixDecryptProxy;

	/**
	 * Gets the ballot box list.
	 *
	 * @param electionEventId the election event id
	 * @param offset          the offset
	 * @param orderDirections the order directions
	 * @param orderFieldNames the order field names
	 * @param size            the size
	 * @return the ballot box list
	 */
	@ApiOperation(value = "Get all ballot boxes with pagination", response = BallotBoxListResourceWithPagination.class)
	@RequestMapping(value = "/election_events/{electionEventId}/ballot_boxes", method = RequestMethod.GET)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<BallotBoxListResourceWithPagination> getBallotBoxList(
			@PathVariable
			final String electionEventId,
			@RequestParam(value = "offset", required = false)
			final String offset,
			@RequestParam(value = "orderDirection", required = false)
			final String orderDirections,
			@RequestParam(value = "orderFieldName", required = false)
			final String orderFieldNames,
			@RequestParam(value = "size", required = false)
			final String size,
			@RequestParam(value = "status", required = false)
			final String status,
			@RequestParam(value = "type", required = false)
			final String type) {

		final PaginationInfo paginationInfo = new PaginationInfo(offset, size, orderFieldNames, orderDirections);

		final BallotBoxListResourceWithPagination ballotBoxListResourceWithPagination = ballotBoxProxy
				.getBallotBoxesWithPagination(electionEventId, Status.fromString(status), BallotBoxType.fromString(type), paginationInfo);

		HttpStatus httpStatus = HttpStatus.OK;
		final List<ResponseError> errors = ballotBoxListResourceWithPagination.getErrors();

		if (errors != null && !errors.isEmpty()) {
			httpStatus = HttpHelper.resolveError(errors);
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Getting the ballot box list.");

		return new ResponseEntity<BallotBoxListResourceWithPagination>(ballotBoxListResourceWithPagination, httpStatus);
	}

	/**
	 * Gets the ballot box list not bound to ballot.
	 *
	 * @param ballotId            the ballot id
	 * @param excludedBallotBoxes the excluded ballot boxes
	 * @return the ballot box list not bound to ballot
	 */
	@ApiOperation(value = "Get all unrelated ballot boxes with ballot boxes with pagination", response = BallotBoxListResourceWithPagination.class)
	@RequestMapping(value = "/ballots/{ballotId}/unbound_ballot_boxes", method = RequestMethod.POST)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<BallotBoxListResourceWithPagination> getBallotBoxListNotBoundToBallot(
			@PathVariable
			final String ballotId,
			@RequestBody
			final ExcludedBallotBoxes excludedBallotBoxes) {

		final PaginationInfo paginationInfo = new PaginationInfo(excludedBallotBoxes.getOffset(), excludedBallotBoxes.getSize(),
				excludedBallotBoxes.getOrderFieldName(), excludedBallotBoxes.getOrderDirection());

		final BallotBoxListResourceWithPagination ballotBoxListResourceWithPagination = ballotToBallotBoxesBindingProxyService
				.getNotBoundBallotBoxesWithPaginationForBallot(ballotId, excludedBallotBoxes.getExcludedBallotBoxIds(), paginationInfo);

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + HttpStatus.OK + "Getting ballot box list not bound to ballot.");

		return new ResponseEntity<BallotBoxListResourceWithPagination>(ballotBoxListResourceWithPagination, HttpStatus.OK);
	}

	/**
	 * Gets the ballot box list not bound to electoral authority.
	 *
	 * @param electoralAuthorityId the electoral authority id
	 * @param excludedBallotBoxes  the excluded ballot boxes
	 * @return the ballot box list not bound to electoral authority
	 */
	@ApiOperation(value = "Get all unrelated ballot boxes with electoral authorities with pagination", response = BallotBoxListResourceWithPagination.class)
	@RequestMapping(value = "/electoral_authorities/{electoralAuthorityId}/unbound_ballot_boxes", method = RequestMethod.POST)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<BallotBoxListResourceWithPagination> getBallotBoxListNotBoundToElectoralAuthority(
			@PathVariable
			final String electoralAuthorityId,
			@RequestBody
			final ExcludedBallotBoxes excludedBallotBoxes) {

		final PaginationInfo paginationInfo = new PaginationInfo(excludedBallotBoxes.getOffset(), excludedBallotBoxes.getSize(),
				excludedBallotBoxes.getOrderFieldName(), excludedBallotBoxes.getOrderDirection());

		final BallotBoxListResourceWithPagination ballotBoxListResourceWithPagination = electoralAuthorityToBallotBoxesBindingProxyService
				.getNotBoundBallotBoxesWithPaginationForElectoralAuthority(electoralAuthorityId, excludedBallotBoxes.getExcludedBallotBoxIds(),
						paginationInfo);

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + HttpStatus.OK + "Getting ballot box list not bound to electoral authority.");

		return new ResponseEntity<BallotBoxListResourceWithPagination>(ballotBoxListResourceWithPagination, HttpStatus.OK);
	}

	/**
	 * Gets the ballot boxes.
	 *
	 * @param fieldName       the field name
	 * @param fieldValue      the field value
	 * @param electionEventId the election event id
	 * @return the ballot boxes
	 */
	@ApiOperation(value = "Get ballot boxes by fieldName and value. Use as fieldName the \"id\"", response = BallotBoxListResource.class)
	@RequestMapping(value = "/election_events/{electionEventId}/ballot_boxes/{fieldName}/{fieldValue}", method = RequestMethod.GET)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<BallotBoxListResource> getBallotBoxes(
			@PathVariable
			final String fieldName,
			@PathVariable
			final String fieldValue,
			@PathVariable
			final String electionEventId) {

		final BallotBoxListResource ballotBoxListResource = ballotBoxProxy.getBallotBoxes(fieldName, fieldValue, electionEventId);

		HttpStatus httpStatus = HttpStatus.OK;

		if (ballotBoxListResource.getErrors() != null && !ballotBoxListResource.getErrors().isEmpty()) {
			httpStatus = HttpHelper.resolveError(ballotBoxListResource.getErrors());
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Getting ballot boxes by  " + fieldName + "/" + fieldValue);

		return new ResponseEntity<BallotBoxListResource>(ballotBoxListResource, httpStatus);
	}

	/**
	 * Creates the ballot box.
	 *
	 * @param requestData     the request data
	 * @param electionEventId the election event id
	 * @return the response entity
	 */
	@ApiOperation(value = "Creates a new ballot box", response = CreateBallotBoxResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/ballot_boxes", method = RequestMethod.POST)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<CreateBallotBoxResponse> createBallotBox(
			@RequestBody
			final CreateUpdateBallotBoxRequest requestData,
			@PathVariable
			final String electionEventId) {

		requestData.setElectionEventId(electionEventId);

		final CreateBallotBoxResponse createBallotBoxResponse = ballotBoxProxy.createBallotBox(requestData);

		HttpStatus httpStatus = HttpStatus.OK;

		if (createBallotBoxResponse.getErrors() != null && !createBallotBoxResponse.getErrors().isEmpty()) {
			httpStatus = HttpHelper.resolveError(createBallotBoxResponse.getErrors());
		}

		LogUtil.info(ActionOnResource.CREATE, "OUTCOME=" + httpStatus + "Creating ballot boxes.");

		return new ResponseEntity<CreateBallotBoxResponse>(createBallotBoxResponse, httpStatus);
	}

	/**
	 * Update ballot boxes.
	 *
	 * @param updateBallotBoxRequest the update ballot box request
	 * @param fieldName              the field name
	 * @param fieldValue             the field value
	 * @param electionEventId        the election event id
	 * @return the response entity
	 */
	@ApiOperation(value = "Updates a ballot box by fieldName and values. Use as fieldName the \"id\"", response = BallotBoxListResource.class)
	@RequestMapping(value = "/election_events/{electionEventId}/ballot_boxes/{fieldName}/{fieldValue}", method = RequestMethod.PUT)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<BallotBoxListResource> updateBallotBoxes(
			@RequestBody
			final CreateUpdateBallotBoxRequest updateBallotBoxRequest,
			@PathVariable
			final String fieldName,
			@PathVariable
			final String fieldValue,
			@PathVariable
			final String electionEventId) {

		BallotBoxListResource ballotBoxListResource = new BallotBoxListResource();
		HttpStatus httpStatus = HttpStatus.OK;
		try {
			ballotBoxListResource = ballotBoxProxy.updateBallotBoxes(updateBallotBoxRequest, fieldName, fieldValue, electionEventId);

			if (ballotBoxListResource.getErrors() != null && !ballotBoxListResource.getErrors().isEmpty()) {
				httpStatus = HttpHelper.resolveError(ballotBoxListResource.getErrors());
				return new ResponseEntity<BallotBoxListResource>(ballotBoxListResource, httpStatus);
			}
		} catch (final TransactionSystemException rbe) {
			LogUtil.warn(rbe, "Error trying to update ballot boxes.");
			httpStatus = HttpStatus.BAD_REQUEST;
			ballotBoxListResource.getErrors().add(ResponseError.createError("BallotBox", "N/A", "system.ballotbox.could.not.update"));
		}

		LogUtil.info(ActionOnResource.UPDATE, "OUTCOME=" + httpStatus + "Updating ballot boxes by  " + fieldName + "/" + fieldValue);

		return new ResponseEntity<BallotBoxListResource>(ballotBoxListResource, httpStatus);
	}

	/**
	 * Removes the ballot boxes.
	 *
	 * @param electionEventId  the election event id
	 * @param entitiesToRemove the entities to remove
	 * @return the response entity
	 */
	@ApiOperation(value = "Remove ballot boxes by passing the ids", response = RemoveEntitiesResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/ballot_boxes", method = RequestMethod.DELETE)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<RemoveEntitiesResponse> removeBallotBoxes(
			@PathVariable
			final String electionEventId,
			@RequestBody
			final EntitiesToRemove entitiesToRemove) {

		final RemoveEntitiesResponse removeBallotBoxesResponse = ballotBoxRemoveProxy.removeBallotBoxes(electionEventId, entitiesToRemove);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (removeBallotBoxesResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.DELETE, "OUTCOME=" + httpStatus + "Removing ballot boxes.");

		return new ResponseEntity<RemoveEntitiesResponse>(removeBallotBoxesResponse, httpStatus);
	}

	/**
	 * Checks for bindings.
	 *
	 * @param electionEventId  the election event id
	 * @param entitiesToRemove the entities to remove
	 * @return the response entity
	 */
	@ApiOperation(value = "Returns if the ballot is related with another entity", response = HasBindingsResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/ballot_boxes/has_bindings", method = RequestMethod.POST)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<HasBindingsResponse> hasBindings(
			@PathVariable
			final String electionEventId,
			@RequestBody
			final EntitiesToRemove entitiesToRemove) {

		final HasBindingsResponse hasBindingsResponse = ballotBoxRemoveProxy.hasBindings(electionEventId, entitiesToRemove);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (hasBindingsResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Checking ballot boxes for bindings.");

		return new ResponseEntity<HasBindingsResponse>(hasBindingsResponse, httpStatus);
	}

	/**
	 * Lock ballot boxes.
	 *
	 * @param electionEventId the election event id
	 * @param entitiesToLock  the entities to lock
	 * @return the response entity
	 */
	@ApiOperation(value = "Locks the ballot boxes given by ids", response = LockEntitiesResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/ballot_boxes/lock", method = RequestMethod.PUT)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<LockEntitiesResponse> lockBallotBoxes(
			@PathVariable
			final String electionEventId,
			@RequestBody
			final EntitiesToLock entitiesToLock) {

		final LockEntitiesResponse lockBallotBoxesResponse = ballotBoxLockProxy.lockBallotBoxes(electionEventId, entitiesToLock);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (lockBallotBoxesResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.LOCK, "OUTCOME=" + httpStatus + "Locking ballot boxes.");

		return new ResponseEntity<LockEntitiesResponse>(lockBallotBoxesResponse, httpStatus);
	}

	/**
	 * Removes the all ballot boxes.
	 *
	 * @param electionEventId the election event id
	 * @return the response entity
	 */
	@ApiOperation(value = "Removes all ballot boxes of the election event", response = RemoveEntitiesResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/ballot_boxes/all", method = RequestMethod.DELETE)
	@PreAuthorize(value = "hasAnyRole('USER','ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<RemoveEntitiesResponse> removeAllBallotBoxes(
			@PathVariable
			final String electionEventId) {

		final RemoveEntitiesResponse removeBallotBoxesResponse = ballotBoxRemoveProxy.removeAllBallotBoxes(electionEventId);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (removeBallotBoxesResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.DELETE, "OUTCOME=" + httpStatus + "Removing all ballot boxes of the election event.");

		return new ResponseEntity<RemoveEntitiesResponse>(removeBallotBoxesResponse, httpStatus);
	}

	/**
	 * Checks for bindings all.
	 *
	 * @param electionEventId the election event id
	 * @return the response entity
	 */
	@ApiOperation(value = "Checks all ballot boxes for bindings with another entity", response = HasBindingsResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/ballot_boxes/has_bindings/all", method = RequestMethod.POST)
	@PreAuthorize(value = "hasAnyRole('USER','ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<HasBindingsResponse> hasBindingsAll(
			@PathVariable
			final String electionEventId) {

		final HasBindingsResponse hasBindingsResponse = ballotBoxRemoveProxy.hasBindingsAll(electionEventId);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (hasBindingsResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Checking all ballot boxes for bindings with another entity.");

		return new ResponseEntity<HasBindingsResponse>(hasBindingsResponse, httpStatus);
	}

	/**
	 * Lock all ballot boxes.
	 *
	 * @param electionEventId the election event id
	 * @return the response entity
	 */
	@ApiOperation(value = "Locks all ballot boxes of the election event", response = LockEntitiesResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/ballot_boxes/lock/all", method = RequestMethod.PUT)
	@PreAuthorize(value = "hasAnyRole('USER','ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<LockEntitiesResponse> lockAllBallotBoxes(
			@PathVariable
			final String electionEventId) {

		final LockEntitiesResponse lockBallotBoxesResponse = ballotBoxLockProxy.lockAllBallotBoxes(electionEventId);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (lockBallotBoxesResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.LOCK, "OUTCOME=" + httpStatus + "Locking all ballot boxes of the election event.");

		return new ResponseEntity<LockEntitiesResponse>(lockBallotBoxesResponse, httpStatus);
	}

	@ApiOperation(value = "Starts the mixing and decrypting process for the ballot boxes given by ids", response = MixDecryptEntitiesResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/ballot_boxes/mix_decrypt", method = RequestMethod.PUT)
	@PreAuthorize(value = "hasAnyRole('ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<MixDecryptEntitiesResponse> mixDecryptBallotBoxes(
			@PathVariable
			final String electionEventId,
			@RequestBody
			final EntitiesToMixDecrypt entitiesToMixDecrypt) {

		final MixDecryptEntitiesResponse mixDecryptEntitiesResponse = ballotBoxMixDecryptProxy.mixDecryptBallotBoxes(electionEventId, entitiesToMixDecrypt);

		HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

		if (mixDecryptEntitiesResponse.getErrors().isEmpty()) {
			httpStatus = HttpStatus.OK;
		}

		LogUtil.info(ActionOnResource.MIX_DECRYPT, "OUTCOME=" + httpStatus + " Mixing and decrypting ballot boxes.");

		return new ResponseEntity<MixDecryptEntitiesResponse>(mixDecryptEntitiesResponse, httpStatus);
	}

}
