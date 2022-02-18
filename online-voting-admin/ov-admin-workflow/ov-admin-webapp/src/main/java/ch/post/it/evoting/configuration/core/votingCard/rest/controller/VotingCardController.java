/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCard.rest.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.http.HttpHelper;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.votingCard.rest.resource.BlockEntitiesResponse;
import ch.post.it.evoting.configuration.core.votingCard.rest.resource.EntitiesToBlock;
import ch.post.it.evoting.configuration.core.votingCard.rest.resource.VotingCardListResourceWithPagination;
import ch.post.it.evoting.configuration.core.votingCard.service.VotingCardBlockProxy;
import ch.post.it.evoting.configuration.core.votingCard.service.VotingCardDownloadProxy;
import ch.post.it.evoting.configuration.core.votingCard.service.VotingCardProxy;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * The Class VotingCardController.
 */
@Controller
@RequestMapping("/api")
@Api(value = "/voting_cards")
public class VotingCardController {

	/**
	 * The voting card proxy.
	 */
	@Autowired
	private VotingCardProxy votingCardProxy;

	/**
	 * The voting card block proxy.
	 */
	@Autowired
	private VotingCardBlockProxy votingCardBlockProxy;

	/**
	 * The voting card download proxy.
	 */
	@Autowired
	private VotingCardDownloadProxy votingCardDownloadProxy;

	/**
	 * Gets the voting card set list.
	 *
	 * @param electionEventId the election event id
	 * @param idSearchTerm    the id Search Term
	 * @param offset          the offset
	 * @param size            the size
	 * @return the voting card set list
	 */
	@ApiOperation(value = "Get all voting cards with pagination", response = VotingCardListResourceWithPagination.class)
	@RequestMapping(value = "/election_events/{electionEventId}/voting_cards/query", method = RequestMethod.GET)
	@PreAuthorize(value = "hasAnyRole('BLOCKER', 'ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<VotingCardListResourceWithPagination> getVotingCardSetList(
			@PathVariable
			final String electionEventId,
			@RequestParam(value = "id", required = false)
			final String idSearchTerm,
			@RequestParam(value = "offset", required = false)
			final String offset,
			@RequestParam(value = "size", required = false)
			final String size) {

		final VotingCardListResourceWithPagination votingCardListResource = votingCardProxy
				.searchVotingCards(electionEventId, idSearchTerm, new PaginationInfo(offset, size));

		HttpStatus httpStatus = HttpStatus.OK;

		final List<ResponseError> errors = votingCardListResource.getErrors();

		if (errors != null && !errors.isEmpty()) {
			httpStatus = HttpHelper.resolveError(errors);
		}

		LogUtil.info(ActionOnResource.READ, "OUTCOME=" + httpStatus + "Getting the voting cards list.");

		return new ResponseEntity<VotingCardListResourceWithPagination>(votingCardListResource, httpStatus);
	}

	/**
	 * Download a list of all inactive voting cards.
	 *
	 * @param electionEventId the election event id.
	 * @return the result of performing the download of all inactive voting cards.
	 */
	@ApiOperation(value = "Download all inactive voting cards", notes = "Service to download all inactive voting cards.")
	@RequestMapping(value = "/election_events/{electionEventId}/voting_cards/download_inactive", method = RequestMethod.GET)
	@PreAuthorize(value = "hasAnyRole('BLOCKER', 'ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<InputStreamResource> downloadInactiveVotingCards(
			@PathVariable
			final String electionEventId) {

		final ResponseEntity<InputStreamResource> response = votingCardDownloadProxy.downloadInactiveVotingCards(electionEventId);

		LogUtil.info(ActionOnResource.DOWNLOAD, "OUTCOME=" + response.getStatusCode() + "Downloading inactive voting cards.");

		return response;
	}

	/**
	 * Block voting cards.
	 *
	 * @param electionEventId the election event id
	 * @param entitiesToBlock the entities to block
	 * @return the response entity
	 */
	@ApiOperation(value = "Change status to BLOCKED of the given voting card ids", response = BlockEntitiesResponse.class)
	@RequestMapping(value = "/election_events/{electionEventId}/voting_cards/block", method = RequestMethod.PUT)
	@PreAuthorize(value = "hasAnyRole('BLOCKER', 'ADMIN', 'ELECTORALOFFICER')")
	public ResponseEntity<BlockEntitiesResponse> blockVotingCards(
			@PathVariable
			final String electionEventId,
			@RequestBody
			final EntitiesToBlock entitiesToBlock) {

		final BlockEntitiesResponse blockEntitiesResponse = votingCardBlockProxy.blockVotingCards(electionEventId, entitiesToBlock);

		HttpStatus httpStatus = HttpStatus.OK;

		final List<ResponseError> errors = blockEntitiesResponse.getErrors();

		if (errors != null && !errors.isEmpty()) {
			httpStatus = HttpHelper.resolveError(errors);
		}

		LogUtil.info(ActionOnResource.BLOCK, "OUTCOME=" + httpStatus + "Blocking voting cards.");

		return new ResponseEntity<BlockEntitiesResponse>(blockEntitiesResponse, httpStatus);
	}
}
