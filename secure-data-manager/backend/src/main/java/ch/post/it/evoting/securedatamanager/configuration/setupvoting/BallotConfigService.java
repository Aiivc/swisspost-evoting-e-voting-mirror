/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import javax.json.Json;
import javax.json.JsonArray;
import javax.json.JsonObject;
import javax.json.JsonObjectBuilder;
import javax.json.JsonValue;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.election.Ballot;
import ch.post.it.evoting.domain.tally.BallotBoxStatus;
import ch.post.it.evoting.securedatamanager.commons.JsonUtils;
import ch.post.it.evoting.securedatamanager.services.application.exception.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.services.domain.model.status.SynchronizeStatus;
import ch.post.it.evoting.securedatamanager.services.infrastructure.JsonConstants;
import ch.post.it.evoting.securedatamanager.services.infrastructure.ballot.BallotRepository;
import ch.post.it.evoting.securedatamanager.services.infrastructure.service.ConfigurationEntityStatusService;

/**
 * Service for operates with ballots.
 */
@Service
@ConditionalOnProperty("role.isSetup")
public class BallotConfigService {

	private static final Logger LOGGER = LoggerFactory.getLogger(BallotConfigService.class);

	private final ObjectMapper objectMapper;
	private final BallotRepository ballotRepository;
	private final BallotUpdateService ballotUpdateService;
	private final ConfigurationEntityStatusService configurationEntityStatusService;

	public BallotConfigService(
			final ObjectMapper objectMapper,
			final BallotRepository ballotRepository,
			final BallotUpdateService ballotUpdateService,
			final ConfigurationEntityStatusService configurationEntityStatusService) {
		this.objectMapper = objectMapper;
		this.ballotRepository = ballotRepository;
		this.ballotUpdateService = ballotUpdateService;
		this.configurationEntityStatusService = configurationEntityStatusService;
	}

	/**
	 * Updates the given ballot and related ballot texts, and change the state of the ballot from locked to {@code BallotBoxStatus.UPDATED} for a
	 * given election event and ballot id.
	 *
	 * @param electionEventId the election event id.
	 * @param ballotId        the ballot id.
	 * @throws ResourceNotFoundException if the ballot is not found.
	 */
	public void updateBallot(final String electionEventId, final String ballotId) throws ResourceNotFoundException {

		final JsonObject ballot = getValidBallot(electionEventId, ballotId);
		final JsonObject modifiedBallot = removeBallotMetaData(ballot);

		JsonObject updatedBallot = ballotUpdateService.updateOptionsRepresentation(electionEventId, modifiedBallot);
		updatedBallot = ballotUpdateService.updateBlankVotingOptionsAlias(electionEventId, updatedBallot);
		ballotRepository.updateBallotContests(ballotId, updatedBallot.getJsonArray(JsonConstants.CONTESTS).toString());
		LOGGER.debug("Ballot options representation updated. [electionEventId: {}, ballotId:{}]", electionEventId, ballotId);

		configurationEntityStatusService.updateWithSynchronizedStatus(BallotBoxStatus.UPDATED.name(), ballotId, ballotRepository,
				SynchronizeStatus.PENDING);
		LOGGER.debug("Ballot status updated. [electionEventId: {}, ballotId:{}, status:{}]", electionEventId, ballotId, BallotBoxStatus.UPDATED);

		LOGGER.info("The ballot was successfully updated. [electionEventId: {}, ballotId:{}]", electionEventId, ballotId);
	}

	private JsonObject removeBallotMetaData(final JsonObject ballot) {
		JsonObject modifiedBallot = removeField(JsonConstants.STATUS, ballot);
		modifiedBallot = removeField(JsonConstants.DETAILS, modifiedBallot);
		return removeField(JsonConstants.SYNCHRONIZED, modifiedBallot);
	}

	private JsonObject removeField(final String field, final JsonObject obj) {

		final JsonObjectBuilder builder = Json.createObjectBuilder();

		for (final Map.Entry<String, JsonValue> e : obj.entrySet()) {
			final String key = e.getKey();
			final JsonValue value = e.getValue();
			if (!key.equals(field)) {
				builder.add(key, value);
			}

		}
		return builder.build();
	}

	private JsonObject getValidBallot(final String electionEventId, final String ballotId) throws ResourceNotFoundException {

		final Optional<JsonObject> possibleBallot = getPossibleValidBallot(electionEventId, ballotId);

		if (possibleBallot.isEmpty()) {
			throw new ResourceNotFoundException("Ballot not found");
		}

		return possibleBallot.get();
	}

	/**
	 * Pre: there is just one matching element
	 *
	 * @return single {@link BallotBoxStatus#LOCKED} ballot in json object format
	 */
	private Optional<JsonObject> getPossibleValidBallot(final String electionEventId, final String ballotId) {

		Optional<JsonObject> ballot = Optional.empty();
		final Map<String, Object> attributeValueMap = new HashMap<>();

		attributeValueMap.put(JsonConstants.ELECTION_EVENT_DOT_ID, electionEventId);
		attributeValueMap.put(JsonConstants.ID, ballotId);
		attributeValueMap.put(JsonConstants.STATUS, BallotBoxStatus.LOCKED.name());
		final String ballotResultListAsJson = ballotRepository.list(attributeValueMap);

		if (StringUtils.isEmpty(ballotResultListAsJson)) {
			return ballot;
		} else {
			final JsonArray ballotResultList = JsonUtils.getJsonObject(ballotResultListAsJson).getJsonArray(JsonConstants.RESULT);

			if (ballotResultList != null && !ballotResultList.isEmpty()) {
				ballot = Optional.of(ballotResultList.getJsonObject(0));
			} else {
				return ballot;
			}
		}
		return ballot;
	}

	public Ballot getBallot(final String electionEventId, final String ballotId) {
		final Map<String, Object> attributeValueMap = new HashMap<>();
		attributeValueMap.put(JsonConstants.ELECTION_EVENT_DOT_ID, electionEventId);
		attributeValueMap.put(JsonConstants.ID, ballotId);
		final String ballotAsJson = ballotRepository.find(attributeValueMap);
		try {
			return objectMapper.readValue(ballotAsJson, Ballot.class);
		} catch (final IOException e) {
			throw new UncheckedIOException("Cannot deserialize the ballot box json string to a valid Ballot object.", e);
		}
	}
}
