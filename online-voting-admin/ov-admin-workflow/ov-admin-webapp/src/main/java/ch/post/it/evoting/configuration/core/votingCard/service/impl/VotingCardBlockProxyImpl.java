/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCard.service.impl;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.security.PrivateKey;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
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
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.votingCard.rest.resource.BlockEntitiesResponse;
import ch.post.it.evoting.configuration.core.votingCard.rest.resource.EntitiesToBlock;
import ch.post.it.evoting.configuration.core.votingCard.rest.resource.VotingCardStatus;
import ch.post.it.evoting.configuration.core.votingCard.rest.resource.VotingCardStatusRequest;
import ch.post.it.evoting.configuration.core.votingCard.service.VotingCardBlockProxy;
import ch.post.it.evoting.configuration.core.votingCard.service.rest.client.VotingWorkflowVotingClient;
import ch.post.it.evoting.cryptolib.stores.keystore.configuration.NodeIdentifier;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RestClientConnectionManager;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RetrofitConsumer;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RetrofitException;

import okhttp3.ResponseBody;
import retrofit2.Retrofit;

/**
 * The Class VotingCardBlockProxyImpl.
 */
@Component
public class VotingCardBlockProxyImpl implements VotingCardBlockProxy {

	/**
	 * The Constant VOTING_CARD_RESOURSE_TYPE.
	 */
	private static final String VOTING_CARD_RESOURSE_TYPE = "VotingCard";

	/**
	 * The election event service.
	 */
	@Autowired
	private ElectionEventService electionEventService;

	@Autowired
	private KeyStoreService keyStoreService;

	/**
	 * The voting cards context url builder.
	 */
	@Autowired
	private VotingCardsContextUrlBuilder votingCardsContextUrlBuilder;

	/**
	 * Block voting cards.
	 *
	 * @param electionEventId the election event id
	 * @param entitiesToBlock the entities to block
	 * @return the block entities response
	 */
	@Override
	public BlockEntitiesResponse blockVotingCards(final String electionEventId, final EntitiesToBlock entitiesToBlock) {

		LogUtil.debug(ActionOnResource.UPDATE, "Blocking voting cards...");

		final ElectionEventData electionEventData = electionEventService.getElectionEventById(electionEventId);

		BlockEntitiesResponse blockEntitiesResponse = new BlockEntitiesResponse();

		if (!electionEventData.getErrors().isEmpty()) {
			blockEntitiesResponse.setErrors(electionEventData.getErrors());
			LogUtil.info(ActionOnResource.UPDATE, "Error blocking voting cards. Election event not found: " + electionEventId);
			return blockEntitiesResponse;
		}

		blockEntitiesResponse = performBlockOfVotingCards(electionEventData, entitiesToBlock);

		return blockEntitiesResponse;
	}

	/**
	 * Perform block of voting cards.
	 *
	 * @param electionEventData the election event data
	 * @param entitiesToBlock   the entities to block
	 * @return the block entities response
	 */
	private BlockEntitiesResponse performBlockOfVotingCards(final ElectionEventData electionEventData, final EntitiesToBlock entitiesToBlock) {

		LogUtil.debug("Performing the Voting Card block... ");

		BlockEntitiesResponse blockEntitiesResponse = new BlockEntitiesResponse();

		try {

			final String pathVotes = votingCardsContextUrlBuilder.getPathVotingWorkflowVotes();
			final String tenantId = electionEventData.getElectionEvents().get(0).getTenant().getId();
			final String electionEventId = electionEventData.getElectionEvents().get(0).getId();

			final List<VotingCardStatusRequest> votingCardStatusRequests = buildStatusRequestData(entitiesToBlock.getIdsToBlock());

			LogUtil.debug("Retrieving PrivateKey for signing the request...");

			final PrivateKey privateKey = keyStoreService.getPrivateKey();

			LogUtil.debug("URL (pathVotes) to be called: " + pathVotes);

			final Retrofit client = RestClientConnectionManager.getInstance()
					.getRestClientWithInterceptor(pathVotes, privateKey, NodeIdentifier.ADMIN_PORTAL);

			final VotingWorkflowVotingClient votingWorkflowVotingClient = client.create(VotingWorkflowVotingClient.class);

			LogUtil.debug("Calling destination end point for blocking Voting Cards...");

			final ResponseBody processResponse = RetrofitConsumer
					.processResponse(votingWorkflowVotingClient.blockVotingCards(tenantId, electionEventId, votingCardStatusRequests));

			blockEntitiesResponse = buildBlockEntitiesResponse(processResponse);

		} catch (final IllegalArgumentException | IOException | RestClientException | RetrofitException e) {
			handleExceptions(e, blockEntitiesResponse.getErrors());
		}

		LogUtil.debug("Voting Cards blocked.");

		return blockEntitiesResponse;
	}

	/**
	 * Handle exceptions.
	 *
	 * @param e      the e
	 * @param errors the errors
	 */
	private void handleExceptions(final Exception e, final List<ResponseError> errors) {
		LogUtil.error(e, "Failed to connect to voting portal");
		errors.add(ResponseError.createError(VOTING_CARD_RESOURSE_TYPE, "N/A", "error.connecting.to.voting.portal"));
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
	 * Builds the block entities response.
	 *
	 * @param votingCardsStatusResponse the voting cards status response
	 * @return the block entities response
	 * @throws JsonParseException   the json parse exception
	 * @throws JsonMappingException the json mapping exception
	 * @throws IOException          Signals that an I/O exception has occurred.
	 */
	private BlockEntitiesResponse buildBlockEntitiesResponse(final ResponseBody votingCardsStatusResponse)
			throws JsonParseException, JsonMappingException, IOException {

		final BlockEntitiesResponse blockEntitiesResponse = new BlockEntitiesResponse();
		blockEntitiesResponse.setResourceType(VOTING_CARD_RESOURSE_TYPE);

		final String responseBody = getBodyFromResponse(votingCardsStatusResponse);

		final Object votingCardsStatusJson = new JSONTokener(responseBody).nextValue();

		int notBlockedCounter = 0;
		final ObjectMapper mapper = new ObjectMapper();
		mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

		if (votingCardsStatusJson instanceof JSONObject) {
			final VotingCardStatus votingCardStatus = mapper.readValue(responseBody, VotingCardStatus.class);

			if ("BLOCKED".equals(votingCardStatus.getStatus())) {
				LogUtil.info(ActionOnResource.BLOCK, "OBJECT_ID=" + votingCardStatus.getVotingCardId() + " Voting card was blocked.");
			} else {
				notBlockedCounter++;
				blockEntitiesResponse.getIdsNotBlocked().add(votingCardStatus.getVotingCardId());
				LogUtil.info(ActionOnResource.BLOCK, "OBJECT_ID=" + votingCardStatus.getVotingCardId() + " Voting card was NOT blocked.");
			}

		} else if (votingCardsStatusJson instanceof JSONArray) {
			final VotingCardStatus[] votingCardStatuses = mapper.readValue(responseBody, VotingCardStatus[].class);

			for (final VotingCardStatus votingCardStatus : votingCardStatuses) {

				if ("BLOCKED".equals(votingCardStatus.getStatus())) {
					LogUtil.info(ActionOnResource.BLOCK, "OBJECT_ID=" + votingCardStatus.getVotingCardId() + " Voting card was blocked.");
				} else {
					notBlockedCounter++;
					blockEntitiesResponse.getIdsNotBlocked().add(votingCardStatus.getVotingCardId());
					LogUtil.info(ActionOnResource.BLOCK, "OBJECT_ID=" + votingCardStatus.getVotingCardId() + " Voting card was NOT blocked.");
				}
			}
		}

		blockEntitiesResponse.setNumberOfEntitiesNotBlocked(notBlockedCounter);

		return blockEntitiesResponse;
	}

	private String getBodyFromResponse(final ResponseBody response) {
		String result = "";

		try (final InputStream responseStream = response.byteStream();
				final InputStreamReader responseReader = new InputStreamReader(responseStream);
				final BufferedReader reader = new BufferedReader(responseReader)) {
			final StringBuilder out = new StringBuilder();
			final String newLine = System.getProperty("line.separator");
			String line;
			while ((line = reader.readLine()) != null) {
				out.append(line);
				out.append(newLine);
			}

			result = out.toString();

		} catch (final IOException ex) {
			LogUtil.error(ex, "Error trying to get body from response.");
		}
		return result;
	}

}
