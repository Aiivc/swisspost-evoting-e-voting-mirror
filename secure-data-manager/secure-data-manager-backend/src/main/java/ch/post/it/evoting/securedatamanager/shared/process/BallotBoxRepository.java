/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import jakarta.annotation.PostConstruct;
import jakarta.json.JsonObject;

import org.springframework.stereotype.Repository;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.evotinglibraries.domain.election.BallotBox;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.shared.JsonConstants;
import ch.post.it.evoting.securedatamanager.shared.database.DatabaseException;
import ch.post.it.evoting.securedatamanager.shared.database.DatabaseManager;

/**
 * Implementation of operations on ballot boxes.
 */
@Repository
public class BallotBoxRepository extends AbstractEntityRepository {

	private static final String EMPTY_BALLOT_BOX_FOUND = "Found an empty ballot box object. [ballotBoxId: %s]";

	public BallotBoxRepository(final DatabaseManager databaseManager) {
		super(databaseManager);
	}

	@PostConstruct
	@Override
	public void initialize() {
		super.initialize();
	}

	/**
	 * Returns the date from which the ballot box identified by the given ballotBoxId is valid.
	 *
	 * @param ballotBoxId identifies the ballot box where to search. Must be non-null and a valid UUID.
	 * @return the ballot box start date.
	 * @throws FailedValidationException if the given ballot box is null or not a valid UUID.
	 * @throws IllegalArgumentException  if the found ballot box is a {@link JsonConstants#EMPTY_OBJECT}.
	 * @throws DatabaseException         if no ballot box is found.
	 */
	public LocalDateTime getDateFrom(final String ballotBoxId) {
		validateUUID(ballotBoxId);

		final String ballotBoxAsJson = find(ballotBoxId);
		checkArgument(!ballotBoxAsJson.equals(JsonConstants.EMPTY_OBJECT), EMPTY_BALLOT_BOX_FOUND, ballotBoxId);

		final JsonObject ballotBox = JsonUtils.getJsonObject(ballotBoxAsJson);
		return LocalDateTime.parse(ballotBox.getString(JsonConstants.DATE_FROM), DateTimeFormatter.ISO_DATE_TIME);
	}

	/**
	 * Returns the date until which the ballot box identified by the given ballotBoxId is valid.
	 *
	 * @param ballotBoxId identifies the ballot box where to search. Must be non-null and a valid UUID.
	 * @return the ballot box finish date.
	 * @throws FailedValidationException if the given ballot box is null or not a valid UUID.
	 * @throws IllegalArgumentException  if the found ballot box is a {@link JsonConstants#EMPTY_OBJECT}.
	 * @throws DatabaseException         if no ballot box is found.
	 */
	public LocalDateTime getDateTo(final String ballotBoxId) {
		validateUUID(ballotBoxId);

		final String ballotBoxAsJson = find(ballotBoxId);
		checkArgument(!ballotBoxAsJson.equals(JsonConstants.EMPTY_OBJECT), EMPTY_BALLOT_BOX_FOUND, ballotBoxId);

		final JsonObject ballotBox = JsonUtils.getJsonObject(ballotBoxAsJson);
		return LocalDateTime.parse(ballotBox.getString(JsonConstants.DATE_TO), DateTimeFormatter.ISO_DATE_TIME);
	}

	/**
	 * Returns the grace period of the ballot box identified by the given ballotBoxId.
	 *
	 * @param ballotBoxId identifies the ballot box where to search. Must be non-null and a valid UUID.
	 * @return the grace period.
	 * @throws FailedValidationException if the given ballot box is null or not a valid UUID.
	 * @throws IllegalArgumentException  if the found ballot box is a {@link JsonConstants#EMPTY_OBJECT}.
	 * @throws DatabaseException         if no ballot box is found.
	 */
	public int getGracePeriod(final String ballotBoxId) {
		validateUUID(ballotBoxId);

		final String ballotBoxAsJson = find(ballotBoxId);
		checkArgument(!ballotBoxAsJson.equals(JsonConstants.EMPTY_OBJECT), EMPTY_BALLOT_BOX_FOUND, ballotBoxId);

		final JsonObject ballotBox = JsonUtils.getJsonObject(ballotBoxAsJson);
		return ballotBox.getInt(JsonConstants.GRACE_PERIOD);
	}

	/**
	 * Indicates if the ballot box corresponding to the given ballot box id is a test ballot box.
	 *
	 * @param ballotBoxId the ballot box id. Must be non-null and a valid UUID.
	 * @return true if the corresponding ballot box is a test ballot box, false otherwise.
	 * @throws FailedValidationException if the given ballot box is null or not a valid UUID.
	 * @throws IllegalArgumentException  if the found ballot box is a {@link JsonConstants#EMPTY_OBJECT}.
	 * @throws DatabaseException         if no ballot box is found.
	 */
	public boolean isTestBallotBox(final String ballotBoxId) {
		validateUUID(ballotBoxId);

		final String ballotBoxAsJson = find(ballotBoxId);
		checkArgument(!ballotBoxAsJson.equals(JsonConstants.EMPTY_OBJECT), EMPTY_BALLOT_BOX_FOUND, ballotBoxId);

		final JsonObject ballotBox = JsonUtils.getJsonObject(ballotBoxAsJson);
		return ballotBox.getBoolean(JsonConstants.TEST);
	}

	/**
	 * Returns the ballot boxes corresponding to a specific electoral board ID.
	 *
	 * @param electoralBoardId the electoral board identifier.
	 * @return the ballot boxes in JSON format.
	 */
	public String findByElectoralBoard(final String electoralBoardId) {
		validateUUID(electoralBoardId);

		final ImmutableMap<String, Object> attributes = ImmutableMap.of(JsonConstants.ELECTORAL_BOARD_DOT_ID, electoralBoardId);
		return list(attributes);
	}

	/**
	 * Lists the ballot boxes corresponding to a specific election event ID.
	 *
	 * @param electionEventId the election event identifier.
	 * @return the ballot boxes in JSON format.
	 * @throws DatabaseException failed to list the ballot boxes.
	 */
	public String listByElectionEvent(final String electionEventId) {
		validateUUID(electionEventId);

		return list(ImmutableMap.of("electionEvent.id", electionEventId));
	}

	@Override
	protected String entityName() {
		return BallotBox.class.getSimpleName();
	}
}
