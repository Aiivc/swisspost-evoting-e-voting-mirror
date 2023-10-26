/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.sdmonline.configuration;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.io.UncheckedIOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import javax.json.Json;
import javax.json.JsonArray;
import javax.json.JsonObject;
import javax.json.JsonObjectBuilder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.election.Ballot;
import ch.post.it.evoting.domain.configuration.BallotDataPayload;
import ch.post.it.evoting.domain.tally.BallotBoxStatus;
import ch.post.it.evoting.securedatamanager.commons.ChunkedRequestBodyCreator;
import ch.post.it.evoting.securedatamanager.commons.JsonUtils;
import ch.post.it.evoting.securedatamanager.commons.RemoteService;
import ch.post.it.evoting.securedatamanager.services.application.exception.DatabaseException;
import ch.post.it.evoting.securedatamanager.services.domain.model.status.SynchronizeStatus;
import ch.post.it.evoting.securedatamanager.services.infrastructure.JsonConstants;
import ch.post.it.evoting.securedatamanager.services.infrastructure.ballot.BallotRepository;
import ch.post.it.evoting.securedatamanager.services.infrastructure.ballottext.BallotTextRepository;
import ch.post.it.evoting.securedatamanager.services.infrastructure.clients.VoteVerificationClient;

import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Response;

/**
 * Service responsible for uploading ballots and ballot texts
 */
@Service
public class BallotUploadService {

	private static final Logger LOGGER = LoggerFactory.getLogger(BallotUploadService.class);

	private final ObjectMapper objectMapper;
	private final BallotRepository ballotRepository;
	private final BallotTextRepository ballotTextRepository;
	private final VoteVerificationClient voteVerificationClient;
	private final boolean isVotingPortalEnabled;

	public BallotUploadService(
			final ObjectMapper objectMapper,
			final BallotRepository ballotRepository,
			final BallotTextRepository ballotTextRepository,
			final VoteVerificationClient voteVerificationClient,
			@Value("${voting.portal.enabled}")
			final boolean isVotingPortalEnabled) {
		this.objectMapper = objectMapper;
		this.ballotRepository = ballotRepository;
		this.ballotTextRepository = ballotTextRepository;
		this.voteVerificationClient = voteVerificationClient;
		this.isVotingPortalEnabled = isVotingPortalEnabled;
	}

	/**
	 * Uploads the available ballots and ballot texts to the voter portal.
	 */
	public void uploadSynchronizableBallots(final String electionEventId) {
		validateUUID(electionEventId);
		checkState(isVotingPortalEnabled, "The voting-portal connection is not enabled.");

		// Get the synchronizable ballots
		final Map<String, Object> ballotParams = new HashMap<>();
		ballotParams.put(JsonConstants.STATUS, BallotBoxStatus.UPDATED.name());
		ballotParams.put(JsonConstants.SYNCHRONIZED, SynchronizeStatus.PENDING.getIsSynchronized().toString());
		ballotParams.put(JsonConstants.ELECTION_EVENT_DOT_ID, electionEventId);
		final String ballotDocuments = ballotRepository.list(ballotParams);

		// Upload each ballot and its ballotTexts, then update status.
		final JsonArray ballotsJson = JsonUtils.getJsonObject(ballotDocuments).getJsonArray(JsonConstants.RESULT);
		for (int i = 0; i < ballotsJson.size(); i++) {
			final JsonObject ballotJson = ballotsJson.getJsonObject(i);

			final Ballot ballot;
			try {
				ballot = objectMapper.readValue(ballotJson.toString(), Ballot.class);
			} catch (JsonProcessingException e) {
				throw new UncheckedIOException("Failed to deserialized Ballot", e);
			}
			checkArgument(electionEventId.equals(ballotJson.getJsonObject(JsonConstants.ELECTION_EVENT).getString(JsonConstants.ID)));
			final String ballotId = ballotJson.getString(JsonConstants.ID);

			final String ballotTextsString = ballotTextRepository.list(Collections.singletonMap(JsonConstants.BALLOT_DOT_ID, ballot.id()));
			final JsonArray ballotTexts = JsonUtils.getJsonObject(ballotTextsString).getJsonArray(JsonConstants.RESULT);

			final BallotDataPayload ballotDataPayload = new BallotDataPayload(electionEventId, ballotId, ballot, ballotTexts.toString());
			final boolean result = uploadBallotDataPayload(ballotDataPayload);

			// Update status
			final JsonObjectBuilder jsonObjectBuilder = Json.createObjectBuilder();
			if (result) {
				LOGGER.info("Ballot and ballot texts uploaded. [electionEventId: {}, ballotId: {}]", electionEventId, ballotId);
				jsonObjectBuilder.add(JsonConstants.ID, ballotId);
				jsonObjectBuilder.add(JsonConstants.SYNCHRONIZED, SynchronizeStatus.SYNCHRONIZED.getIsSynchronized().toString());
				jsonObjectBuilder.add(JsonConstants.DETAILS, SynchronizeStatus.SYNCHRONIZED.getStatus());
			} else {
				LOGGER.error("An error occurred while uploading the ballot and ballotTexts");
				jsonObjectBuilder.add(JsonConstants.ID, ballotId);
				jsonObjectBuilder.add(JsonConstants.DETAILS, SynchronizeStatus.FAILED.getStatus());
			}

			try {
				ballotRepository.update(jsonObjectBuilder.build().toString());
			} catch (final DatabaseException ex) {
				LOGGER.error("An error occurred while updating the signed ballot", ex);
			}
		}
	}

	private boolean uploadBallotDataPayload(final BallotDataPayload ballotDataPayload) {
		checkNotNull(ballotDataPayload);

		final String electionEventId = ballotDataPayload.electionEventId();
		final String ballotId = ballotDataPayload.ballotId();
		final RequestBody requestBody;
		try {
			requestBody = ChunkedRequestBodyCreator.forJsonPayload(objectMapper.writeValueAsBytes(ballotDataPayload));
		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException(
					String.format("Failed to serialize ballotDataPayload. [electionEventId: %s, ballotId: %s]", electionEventId, ballotId), e);
		}

		final Response<ResponseBody> response = RemoteService.call(voteVerificationClient.uploadBallotData(electionEventId, ballotId, requestBody))
				.networkErrorMessage("Failed to communicate with vote verification.")
				.doNotThrowOnUnsuccessfulResponse()
				.execute();

		return response.isSuccessful();
	}
}
