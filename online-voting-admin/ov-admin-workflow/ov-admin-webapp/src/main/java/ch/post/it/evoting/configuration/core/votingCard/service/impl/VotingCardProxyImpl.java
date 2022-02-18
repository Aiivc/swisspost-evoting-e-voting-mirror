/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCard.service.impl;

import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.io.IOUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.security.sign.KeyStoreService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.configuration.core.commons.application.ActionOnResource;
import ch.post.it.evoting.configuration.core.commons.error.ErrorResults;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;
import ch.post.it.evoting.configuration.core.votingCard.rest.resource.VotingCard;
import ch.post.it.evoting.configuration.core.votingCard.rest.resource.VotingCardList;
import ch.post.it.evoting.configuration.core.votingCard.rest.resource.VotingCardListResourceWithPagination;
import ch.post.it.evoting.configuration.core.votingCard.rest.resource.VotingCardResource;
import ch.post.it.evoting.configuration.core.votingCard.rest.resource.VotingCardStatus;
import ch.post.it.evoting.configuration.core.votingCard.rest.resource.VotingCardStatusRequest;
import ch.post.it.evoting.configuration.core.votingCard.service.VotingCardProxy;
import ch.post.it.evoting.configuration.core.votingCard.service.rest.client.VoterMaterialVotingClient;
import ch.post.it.evoting.configuration.core.votingCard.service.rest.client.VotingWorkflowVotingClient;
import ch.post.it.evoting.cryptolib.stores.keystore.configuration.NodeIdentifier;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RestClientConnectionManager;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RetrofitConsumer;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RetrofitException;

import okhttp3.ResponseBody;
import retrofit2.Retrofit;

/**
 * The Class VotingCardProxyImpl.
 */
@Service
public class VotingCardProxyImpl implements VotingCardProxy {

	private static final String CHOICE_CODES_FAILED = "CHOICE_CODES_FAILED";
	private static final String WRONG_BALLOT_CASTING_KEY = "WRONG_BALLOT_CASTING_KEY";
	private static final String NOT_SENT = "NOT_SENT";
	private static final String SENT_BUT_NOT_CAST = "SENT_BUT_NOT_CAST";
	/**
	 * The Constant VOTING_CARD_RESOURSE_TYPE.
	 */
	private static final String VOTING_CARD_RESOURCE_TYPE = "VotingCard";
	/**
	 * The election event service.
	 */
	@Autowired
	private ElectionEventService electionEventService;
	/**
	 * The voting cards context url builder.
	 */
	@Autowired
	private VotingCardsContextUrlBuilder votingCardsContextUrlBuilder;
	/**
	 * The pagination info validator.
	 */
	@Autowired
	private PaginationInfoValidator paginationInfoValidator;
	@Autowired
	private KeyStoreService keyStoreService;

	/**
	 * Search voting cards.
	 *
	 * @param electionEventId the election event id
	 * @param idSearchTerm    the id search Term
	 * @param paginationInfo  the pagination info
	 * @return the voting card resources
	 */
	@Override
	public VotingCardListResourceWithPagination searchVotingCards(final String electionEventId, final String idSearchTerm,
			final PaginationInfo paginationInfo) {

		String searchTerm = idSearchTerm;
		paginationInfoValidator.validateOffsetAndLimit(paginationInfo, ErrorResults.createAbstractBindingResult());

		LogUtil.info(ActionOnResource.READ,
				"Searching voting cards with id term: " + searchTerm + ", pagination offset " + paginationInfo.getFinalOffset() + " and size "
						+ paginationInfo.getFinalLimit());

		final VotingCardListResourceWithPagination votingCardListResource = new VotingCardListResourceWithPagination();

		if (searchTerm == null) {
			searchTerm = "";
		}

		final ElectionEventData electionEventData = electionEventService.getElectionEventById(electionEventId);

		if (!electionEventData.getErrors().isEmpty()) {
			votingCardListResource.setErrors(electionEventData.getErrors());
			return votingCardListResource;
		}

		performSearchOfVotingCardsAndHandleResults(electionEventData, votingCardListResource, searchTerm, paginationInfo);

		return votingCardListResource;
	}

	/**
	 * Perform search of voting cards and handle results.
	 *
	 * @param electionEventData      the election event data
	 * @param votingCardListResource the voting card list resource
	 * @param idSearchTerm           the id search term
	 * @param paginationInfo         the pagination info
	 */
	private void performSearchOfVotingCardsAndHandleResults(final ElectionEventData electionEventData,
			final VotingCardListResourceWithPagination votingCardListResource, final String idSearchTerm, final PaginationInfo paginationInfo) {
		try {
			final String searchTerm = encodeUnreservedCharacters(idSearchTerm);

			doSearchForVotingCards(electionEventData.getElectionEvents().get(0).getId(), votingCardListResource, electionEventData, searchTerm,
					paginationInfo.getFinalOffset(), paginationInfo.getFinalLimit());

			doSearchForStatusOfVotingCards(votingCardListResource, electionEventData);

			votingCardListResource.setResourceType(VOTING_CARD_RESOURCE_TYPE);

		} catch (final IllegalArgumentException | IOException | RestClientException ex) {
			handleExceptions(ex, votingCardListResource.getErrors());
		}
	}

	/**
	 * Builds the status request data.
	 *
	 * @param votingCardIds the voting card ids
	 * @return the list
	 */
	private List<VotingCardStatusRequest> buildStatusRequestData(final List<String> votingCardIds) {

		final List<VotingCardStatusRequest> votingCardStatusRequests = new ArrayList<>();

		for (final String votingCardResourceId : votingCardIds) {
			final VotingCardStatusRequest votingCardStatusRequest = new VotingCardStatusRequest();
			votingCardStatusRequest.setId(votingCardResourceId);
			votingCardStatusRequests.add(votingCardStatusRequest);
		}

		return votingCardStatusRequests;
	}

	/**
	 * Extract id from voting card resources.
	 *
	 * @param VotingCardResources the voting card resources
	 * @return the list
	 */
	private List<String> extractIdFromVotingCardResources(final List<VotingCardResource> VotingCardResources) {

		final List<String> ids = new ArrayList<>();

		for (final VotingCardResource votingCardResource : VotingCardResources) {
			ids.add(votingCardResource.getResourceId());
		}

		return ids;
	}

	/**
	 * Encode unreserved characters.
	 *
	 * @param idSearchTerm the id search term
	 * @return the string
	 * @throws UnsupportedEncodingException the unsupported encoding exception
	 */
	private String encodeUnreservedCharacters(final String idSearchTerm) throws UnsupportedEncodingException {

		String searchTerm = idSearchTerm;

		searchTerm = searchTerm.replaceAll("\\+", "%20");
		searchTerm = searchTerm.replaceAll("_", "%5F");
		searchTerm = searchTerm.replaceAll("-", "%2D");
		searchTerm = searchTerm.replaceAll("\"", "%22");
		searchTerm = searchTerm.replaceAll("\\.", "%2E");
		searchTerm = searchTerm.replaceAll("<", "%3C");
		searchTerm = searchTerm.replaceAll(">", "%3E");
		searchTerm = searchTerm.replaceAll("\\\\", "%5C");
		searchTerm = searchTerm.replaceAll("\\^", "%5E");
		searchTerm = searchTerm.replaceAll("`", "%60");
		searchTerm = searchTerm.replaceAll("\\|", "%7C");
		searchTerm = searchTerm.replaceAll("}", "%7D");
		searchTerm = searchTerm.replaceAll("\\{", "%7B");
		searchTerm = searchTerm.replaceAll("~", "%7E");
		searchTerm = searchTerm.replaceAll("%25", "percentage");

		return searchTerm;
	}

	/**
	 * Handle exceptions.
	 *
	 * @param e      the e
	 * @param errors the errors
	 */
	private void handleExceptions(final Exception e, final List<ResponseError> errors) {
		LogUtil.error(e, "Failed to connect to voting portal: " + e.getMessage());
		errors.add(ResponseError.createError(VOTING_CARD_RESOURCE_TYPE, "N/A", "error.connecting.to.voting.portal"));
	}

	/**
	 * Execute search for voting cards.
	 *
	 * @param electionEventId        the election event id
	 * @param votingCardListResource the voting card list resource
	 * @param electionEventData      the election event data
	 * @param idSearchTerm           the search term
	 * @param offset                 the offset
	 * @param limit                  the limit
	 * @throws JsonParseException   the json parse exception
	 * @throws JsonMappingException the json mapping exception
	 * @throws IOException          Signals that an I/O exception has occurred.
	 */
	private void doSearchForVotingCards(final String electionEventId, final VotingCardListResourceWithPagination votingCardListResource,
			final ElectionEventData electionEventData, final String idSearchTerm, final int offset, final int limit)
			throws JsonParseException, JsonMappingException, IOException {

		final String url = votingCardsContextUrlBuilder.getPathVoterMaterialVotes();
		final String tenantId = electionEventData.getElectionEvents().get(0).getTenant().getId();

		LogUtil.debug("Retrieving PrivateKey for signing the request...");

		final PrivateKey privateKey = keyStoreService.getPrivateKey();

		LogUtil.debug("URL (pathVotes) to be called: " + url);

		final Retrofit client = RestClientConnectionManager.getInstance().getRestClientWithInterceptor(url, privateKey, NodeIdentifier.ADMIN_PORTAL);

		final VoterMaterialVotingClient voterMaterialVotingClient = client.create(VoterMaterialVotingClient.class);

		LogUtil.debug("Calling destination end point for getting status of Voting Cards...");

		try (final ResponseBody processResponse = RetrofitConsumer
				.processResponse(voterMaterialVotingClient.searchVotingCards(tenantId, electionEventId, idSearchTerm, offset, limit))) {

			castToVotingCards(electionEventId, processResponse.byteStream(), votingCardListResource);

		} catch (final RetrofitException e) {
			throw new IOException(e);
		}
	}

	/**
	 * Execute search for status of voting cards.
	 *
	 * @param votingCardListResource ObjectMapper mapper = new ObjectMapper(); VotingCardStatus votingCardStatus = mapper.readValue(
	 *                               votingCardsStatusResponse.getBody(), VotingCardStatus.class); the voting card list resource
	 * @param electionEventData      the election event data
	 * @throws JsonParseException   the json parse exception
	 * @throws JsonMappingException the json mapping exception
	 * @throws IOException          Signals that an I/O exception has occurred.
	 */
	private void doSearchForStatusOfVotingCards(final VotingCardListResourceWithPagination votingCardListResource,
			final ElectionEventData electionEventData) throws JsonParseException, JsonMappingException, IOException {

		if (votingCardListResource.getEntities().isEmpty()) {
			return;
		}

		final String pathVotes = votingCardsContextUrlBuilder.getPathVotingWorkflowVotes();
		final String tenantId = electionEventData.getElectionEvents().get(0).getTenant().getId();
		final String electionEventId = electionEventData.getElectionEvents().get(0).getId();

		LogUtil.debug("Retrieving PrivateKey for signing the request...");

		final PrivateKey privateKey = keyStoreService.getPrivateKey();

		LogUtil.debug("URL (pathVotes) to be called: " + pathVotes);

		final Retrofit client = RestClientConnectionManager.getInstance().getRestClientWithInterceptor(pathVotes, privateKey, NodeIdentifier.ADMIN_PORTAL);

		final VotingWorkflowVotingClient votingWorkflowVotingClient = client.create(VotingWorkflowVotingClient.class);

		LogUtil.debug("Calling destination end point for getting status of Voting Cards...");
		final List<String> extractIdFromVotingCardResources = extractIdFromVotingCardResources(votingCardListResource.getEntities());
		final List<VotingCardStatusRequest> buildStatusRequestData = buildStatusRequestData(extractIdFromVotingCardResources);

		try (final ResponseBody processResponse = RetrofitConsumer
				.processResponse(votingWorkflowVotingClient.getVotingCardStatus(tenantId, electionEventId, buildStatusRequestData))) {

			final StringWriter writer = new StringWriter();
			IOUtils.copy(processResponse.byteStream(), writer, StandardCharsets.UTF_8);

			final String responseBody = writer.toString();
			final Object votingCardsStatusJson = new JSONTokener(responseBody).nextValue();
			if (votingCardsStatusJson instanceof JSONObject) {
				castToSingleVotingCardStatus(responseBody, votingCardListResource);
			} else if (votingCardsStatusJson instanceof JSONArray) {
				castToMultipleVotingCardsStatus(responseBody, votingCardListResource);
			}
		} catch (final RetrofitException e) {
			throw new IOException(e);
		}

	}

	/**
	 * Cast to voting cards.
	 *
	 * @param electionEventId        the election event id
	 * @param votingCardsResponse    the voting cards response
	 * @param votingCardListResource the voting card list resource
	 * @throws JsonParseException   the json parse exception
	 * @throws JsonMappingException the json mapping exception
	 * @throws IOException          Signals that an I/O exception has occurred.
	 */
	private void castToVotingCards(final String electionEventId, final InputStream votingCardsResponse,
			final VotingCardListResourceWithPagination votingCardListResource) throws JsonParseException, JsonMappingException, IOException {

		final ObjectMapper mapper = new ObjectMapper();
		mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		final VotingCardList votingCardList = mapper.readValue(votingCardsResponse, VotingCardList.class);

		if (votingCardList.getVotingCards() == null) {
			return;
		}

		for (final VotingCard votingCard : votingCardList.getVotingCards()) {
			final VotingCardResource votingCardResource = new VotingCardResource();
			votingCardResource.setResourceId(votingCard.getId());
			votingCardResource.setElectionEventId(electionEventId);
			votingCardResource.setVotingCardSetId(votingCard.getVotingCardSetId());
			votingCardListResource.getEntities().add(votingCardResource);
		}

		votingCardListResource.setPagination(votingCardList.getPagination());

		LogUtil.info(ActionOnResource.READ, "Voting cards search succeed. Number: " + votingCardList.getVotingCards().size());

	}

	/**
	 * Cast to single voting card status.
	 *
	 * @param votingCardsStatusResponse the voting cards status response
	 * @param votingCardListResource    the voting card list resource
	 * @throws JsonParseException   the json parse exception
	 * @throws JsonMappingException the json mapping exception
	 * @throws IOException          Signals that an I/O exception has occurred.
	 */
	private void castToSingleVotingCardStatus(final String votingCardsStatusResponse,
			final VotingCardListResourceWithPagination votingCardListResource) throws IOException {

		final ObjectMapper mapper = new ObjectMapper();
		mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

		final VotingCardStatus votingCardStatus = mapper.readValue(votingCardsStatusResponse, VotingCardStatus.class);

		if (votingCardStatus == null) {
			return;
		}

		LogUtil.info(ActionOnResource.READ, "Voting cards status get succeed. Number 1");

		for (final VotingCardResource votingCardResource : votingCardListResource.getEntities()) {
			if (votingCardResource.getResourceId().equals(votingCardStatus.getVotingCardId())) {
				mapToRealStatus(votingCardResource, votingCardStatus.getStatus());
			}
		}

	}

	/**
	 * Cast to multiple voting cards status.
	 *
	 * @param votingCardsStatusResponse the voting cards status response
	 * @param votingCardListResource    the voting card list resource
	 * @throws JsonParseException   the json parse exception
	 * @throws JsonMappingException the json mapping exception
	 * @throws IOException          Signals that an I/O exception has occurred.
	 */
	private void castToMultipleVotingCardsStatus(final String votingCardsStatusResponse,
			final VotingCardListResourceWithPagination votingCardListResource) throws IOException {

		final ObjectMapper mapper = new ObjectMapper();
		mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

		final List<VotingCardStatus> votingCardStatuses = Arrays.asList(mapper.readValue(votingCardsStatusResponse, VotingCardStatus[].class));

		LogUtil.info(ActionOnResource.READ, "Voting cards search succeed. Number " + votingCardStatuses.size());

		for (final VotingCardResource votingCardResource : votingCardListResource.getEntities()) {

			for (final VotingCardStatus votingCardStatus : votingCardStatuses) {

				if (votingCardResource.getResourceId().equals(votingCardStatus.getVotingCardId())) {
					mapToRealStatus(votingCardResource, votingCardStatus.getStatus());
				}
			}
		}
	}

	/**
	 * Map from VW status to FE status. CHOICE_CODES_FAILED and WRONG_BALLOT_CASTING_KEY and not exactly VC status, they are closer to reasonf for a
	 * specific VC status, so convert them here, until we refactor all this.
	 *
	 * @param votingCardResource the VotingCardResource being returned
	 * @param status             the received status from the remote service
	 */
	private void mapToRealStatus(final VotingCardResource votingCardResource, final String status) {
		if (CHOICE_CODES_FAILED.equalsIgnoreCase(status)) {
			votingCardResource.setStatus(NOT_SENT);
			votingCardResource.setStatusDetails(status);
		} else if (WRONG_BALLOT_CASTING_KEY.equalsIgnoreCase(status)) {
			votingCardResource.setStatus(SENT_BUT_NOT_CAST);
			votingCardResource.setStatusDetails(status);
		} else {
			votingCardResource.setStatus(status);
		}
	}
}
