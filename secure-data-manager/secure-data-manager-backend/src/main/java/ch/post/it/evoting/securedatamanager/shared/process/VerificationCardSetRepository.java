/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.UncheckedIOException;
import java.util.stream.StreamSupport;

import jakarta.annotation.PostConstruct;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonString;

import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.orientechnologies.common.exception.OException;
import com.orientechnologies.orient.core.record.impl.ODocument;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSet;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.shared.JsonConstants;
import ch.post.it.evoting.securedatamanager.shared.database.DatabaseException;
import ch.post.it.evoting.securedatamanager.shared.database.DatabaseManager;

/**
 * Implementation of operations on verification card sets.
 */
@Repository
public class VerificationCardSetRepository extends AbstractEntityRepository {

	private static final ObjectMapper objectMapper = DomainObjectMapper.getNewInstance();

	BallotBoxRepository ballotBoxRepository;

	public VerificationCardSetRepository(
			final DatabaseManager databaseManager,
			final BallotBoxRepository ballotBoxRepository) {
		super(databaseManager);
		this.ballotBoxRepository = ballotBoxRepository;
	}

	@PostConstruct
	@Override
	public void initialize() {
		super.initialize();
	}

	/**
	 * Returns the ballot box id from the verification card set identified by the given id.
	 *
	 * @param verificationCardSetId identifies the verification card set where to search. Must be non-null and a valid UUID.
	 * @return the ballot box identifier.
	 * @throws FailedValidationException if {@code verificationCardSetId} is null or not a valid UUID.
	 */
	public String getBallotBoxId(final String verificationCardSetId) {
		validateUUID(verificationCardSetId);

		final String verificationCardSetAsJson = find(verificationCardSetId);
		// simple check if there is a verification card set data returned
		if (JsonConstants.EMPTY_OBJECT.equals(verificationCardSetAsJson)) {
			return "";
		}

		final JsonObject verificationCardSet = JsonUtils.getJsonObject(verificationCardSetAsJson);
		final JsonObject ballotBox = verificationCardSet.getJsonObject(JsonConstants.BALLOT_BOX);

		return ballotBox.getString(JsonConstants.ID);
	}

	/**
	 * Updates the related ballot box for the given verification card ids
	 *
	 * @param verificationCardIds for which to update the related ballot box.
	 */
	public void updateRelatedBallotBox(final ImmutableList<String> verificationCardIds) {
		try {
			for (final String id : verificationCardIds) {
				final String ballotBoxId = getBallotBoxId(id);
				final JsonObject ballotBoxObject = JsonUtils.getJsonObject(ballotBoxRepository.find(ballotBoxId));
				final String ballotBoxAlias = ballotBoxObject.getString(JsonConstants.ALIAS, "");

				final ODocument set = getDocument(id);
				set.field(JsonConstants.BALLOT_BOX_ALIAS, ballotBoxAlias);
				saveDocument(set);
			}
		} catch (final OException e) {
			throw new DatabaseException("Failed to update related ballot box.", e);
		}
	}

	/**
	 * Lists the verification cards sets corresponding to a specific election event ID.
	 *
	 * @param electionEventId the election event identifier
	 * @return the verification card sets in JSON format
	 * @throws DatabaseException if the operation failed to list the verification card sets
	 */
	public String listByElectionEvent(final String electionEventId) {
		validateUUID(electionEventId);

		return list(ImmutableMap.of("electionEvent.id", electionEventId));
	}

	/**
	 * Finds all verification card set ids related to the given election event id.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @return a list of all verification card set ids related to the given election event id.
	 * @throws FailedValidationException if {@code electionEventId} is null or not a valid UUID.
	 */
	public ImmutableList<String> findAllVerificationCardSetIds(final String electionEventId) {
		validateUUID(electionEventId);

		final String json = listByElectionEvent(electionEventId);
		final JsonArray array = JsonUtils.getJsonObject(json).getJsonArray(JsonConstants.RESULT);

		return array.stream()
				.map(JsonObject.class::cast)
				.map(verificationCardSet -> verificationCardSet.getJsonString(JsonConstants.ID))
				.map(JsonString::getString)
				.collect(toImmutableList());
	}

	/**
	 * Finds all verification card set ids related to the given election event id and {@link Status}.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @param status          the status for which to retrieve the verification card sets ids.
	 * @return a list of all verification card set ids related to the {@code electionEventId} and {@code status}.
	 * @throws NullPointerException      if either parameter is null.
	 * @throws FailedValidationException if {@code electionEventId} is not a valid UUID.
	 */
	public ImmutableList<String> findAllVerificationCardSetIdsByStatus(final String electionEventId, final Status status) {
		validateUUID(electionEventId);
		checkNotNull(status);

		final String json = listByElectionEvent(electionEventId);
		final JsonArray array = JsonUtils.getJsonObject(json).getJsonArray(JsonConstants.RESULT);

		return array.stream()
				.map(JsonObject.class::cast)
				.filter(verificationCardSet -> status.toString().equals(verificationCardSet.getJsonString(JsonConstants.STATUS).getString()))
				.map(verificationCardSet -> verificationCardSet.getJsonString(JsonConstants.ID))
				.map(JsonString::getString)
				.collect(toImmutableList());
	}

	/**
	 * Checks if for the given election event id, the given verification card set id exists.
	 *
	 * @param electionEventId       the election event id for which to check. Must be non-null.
	 * @param verificationCardSetId the verification card set id for which to check. Must be non-null.
	 * @return {@code true} if the given verification card set id exists for the election event id, {@code false} otherwise.
	 */
	public boolean exists(final String electionEventId, final String verificationCardSetId) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);
		return findAllVerificationCardSetIds(electionEventId).contains(verificationCardSetId);
	}

	/**
	 * @see AbstractEntityRepository#entityName()
	 */
	@Override
	protected String entityName() {
		return VerificationCardSet.class.getSimpleName();
	}

	/**
	 * Returns the specified verification card set in JSON form
	 *
	 * @param electionEventId       the election event identifier
	 * @param verificationCardSetId identifies the verification card set where to search.
	 * @return the verification card set.
	 */
	public JsonObject getVerificationCardSetJson(final String electionEventId, final String verificationCardSetId) throws ResourceNotFoundException {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		final JsonObject verificationCardSet;
		final ImmutableMap<String, Object> attributeValueMap = ImmutableMap.of(
				JsonConstants.ELECTION_EVENT_DOT_ID, electionEventId,
				JsonConstants.ID, verificationCardSetId
		);
		final String verificationCardSetResultListAsJson = list(attributeValueMap);
		if (verificationCardSetResultListAsJson == null || verificationCardSetResultListAsJson.isEmpty()) {
			throw new ResourceNotFoundException("verification card set not found");
		} else {
			final JsonArray verificationCardSetResultList = JsonUtils.getJsonObject(verificationCardSetResultListAsJson)
					.getJsonArray(JsonConstants.RESULT);

			// Searching for a specific electionEventId and verificationCardSetId returns just one element in the JsonArray
			if (verificationCardSetResultList != null && !verificationCardSetResultList.isEmpty()) {
				verificationCardSet = verificationCardSetResultList.getJsonObject(0);
			} else {
				throw new ResourceNotFoundException("verification card set not found");
			}
		}

		return verificationCardSet;
	}

	/**
	 * Returns the verification card set alias related to the given verification card set id.
	 *
	 * @param verificationCardSetId identifies the verification card set where to search. Must be non-null and a valid UUID.
	 * @return the verification card set alias
	 * @throws FailedValidationException if {@code verificationCardSetId} is null or not a valid UUID.
	 */
	public String getVerificationCardSetAlias(final String verificationCardSetId) {
		validateUUID(verificationCardSetId);

		final String sql = String.format("select alias from %s where id = :id", entityName());
		final ImmutableMap<String, Object> parameters = ImmutableMap.of(JsonConstants.ID, verificationCardSetId);
		final ImmutableList<ODocument> documents;
		try {
			documents = selectDocuments(sql, parameters, 1);
		} catch (final OException e) {
			throw new DatabaseException("Failed to get verification card set alias.", e);
		}
		return documents.isEmpty() ? "" : documents.get(0).field(JsonConstants.ALIAS, String.class);
	}

	public ImmutableList<String> getVerificationCardSetDomainsOfInfluence(final String verificationCardSetId) {
		validateUUID(verificationCardSetId);

		final String sql = String.format("select domainsOfInfluence from %s where id = :id", entityName());
		final ImmutableMap<String, Object> parameters = ImmutableMap.of(JsonConstants.ID, verificationCardSetId);
		final ImmutableList<ODocument> documents;
		try {
			documents = selectDocuments(sql, parameters, 1);
		} catch (final OException e) {
			throw new DatabaseException("Failed to get verification card set domainsOfInfluence.", e);
		}

		final String json = documents.get(0).toJSON();
		try {
			return StreamSupport.stream(objectMapper.readTree(json).get("domainsOfInfluence").spliterator(), false)
					.map(JsonNode::textValue)
					.collect(toImmutableList());
		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException(e);
		}
	}

	/**
	 * Returns the verification card set default description related to the given verification card set id.
	 *
	 * @param verificationCardSetId identifies the verification card set where to search. Must be non-null and a valid UUID.
	 * @return the verification card set default description
	 * @throws FailedValidationException if {@code verificationCardSetId} is null or not a valid UUID.
	 */
	public String getVerificationCardSetDefaultDescription(final String verificationCardSetId) {
		validateUUID(verificationCardSetId);

		final String sql = String.format("select defaultDescription from %s where id = :id", entityName());
		final ImmutableMap<String, Object> parameters = ImmutableMap.of(JsonConstants.ID, verificationCardSetId);
		final ImmutableList<ODocument> documents;
		try {
			documents = selectDocuments(sql, parameters, 1);
		} catch (final OException e) {
			throw new DatabaseException("Failed to get verification card set default description.", e);
		}
		return documents.isEmpty() ? "" : documents.get(0).field(JsonConstants.DEFAULT_DESCRIPTION, String.class);
	}

	/**
	 * Returns the number of voting cards in the specified verification card set for an election event id.
	 *
	 * @param electionEventId       the election event identifier
	 * @param verificationCardSetId identifies the verification card set where to search.
	 * @return the number of voting cards in the set
	 */
	public int getNumberOfVotingCards(final String electionEventId, final String verificationCardSetId) throws ResourceNotFoundException {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		final JsonObject verificationCardSet = this.getVerificationCardSetJson(electionEventId, verificationCardSetId);
		// Extract the number of voting cards in the set, which corresponds to the number of eligible voters for that verification card set.
		return verificationCardSet.getInt(JsonConstants.NUMBER_OF_VOTING_CARDS_TO_GENERATE);
	}

}
