/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.repository;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;
import static java.util.Collections.singletonMap;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.annotation.PostConstruct;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonString;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.orientechnologies.common.exception.OException;
import com.orientechnologies.orient.core.record.impl.ODocument;

import ch.post.it.evoting.evotinglibraries.domain.election.VotingCardSet;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.shared.JsonConstants;
import ch.post.it.evoting.securedatamanager.shared.domain.DatabaseException;
import ch.post.it.evoting.securedatamanager.shared.domain.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.shared.domain.Status;
import ch.post.it.evoting.securedatamanager.shared.service.DatabaseManager;
import ch.post.it.evoting.securedatamanager.shared.service.JsonUtils;

/**
 * Implementation of operations on voting card sets.
 */
@Repository
public class VotingCardSetRepository extends AbstractEntityRepository {

	@Autowired
	BallotBoxRepository ballotBoxRepository;

	@Autowired
	BallotRepository ballotRepository;

	public VotingCardSetRepository(final DatabaseManager databaseManager) {
		super(databaseManager);
	}

	@PostConstruct
	@Override
	public void initialize() {
		super.initialize();
	}

	/**
	 * Returns the ballot box id from the voting card set identified by the given id.
	 *
	 * @param votingCardSetId identifies the voting card set where to search. Must be non-null and a valid UUID.
	 * @return the ballot box identifier.
	 * @throws FailedValidationException if {@code votingCardSetId} is null or not a valid UUID.
	 */
	public String getBallotBoxId(final String votingCardSetId) {
		validateUUID(votingCardSetId);

		final String votingCardSetAsJson = find(votingCardSetId);
		// simple check if there is a voting card set data returned
		if (JsonConstants.EMPTY_OBJECT.equals(votingCardSetAsJson)) {
			return "";
		}

		final JsonObject votingCardSet = JsonUtils.getJsonObject(votingCardSetAsJson);
		final JsonObject ballotBox = votingCardSet.getJsonObject(JsonConstants.BALLOT_BOX);

		return ballotBox.getString(JsonConstants.ID);
	}

	/**
	 * Updates the related ballot for the given voting card ids
	 *
	 * @param votingCardIds for which to update the related ballot.
	 */
	public void updateRelatedBallot(final List<String> votingCardIds) {
		try {
			for (final String id : votingCardIds) {
				final String ballotBoxId = getBallotBoxId(id);
				final JsonObject ballotBoxObject = JsonUtils.getJsonObject(ballotBoxRepository.find(ballotBoxId));
				final String ballotBoxAlias = ballotBoxObject.getString(JsonConstants.ALIAS, "");
				final String ballotId = ballotBoxObject.getJsonObject(JsonConstants.BALLOT).getString(JsonConstants.ID);
				final JsonObject ballotObject = JsonUtils.getJsonObject(ballotRepository.find(ballotId));
				final String ballotAlias = ballotObject.getString(JsonConstants.ALIAS, "");

				final ODocument set = getDocument(id);
				set.field(JsonConstants.BALLOT_ALIAS, ballotAlias);
				set.field(JsonConstants.BALLOT_BOX_ALIAS, ballotBoxAlias);
				saveDocument(set);
			}
		} catch (final OException e) {
			throw new DatabaseException("Failed to update related ballot.", e);
		}
	}

	/**
	 * Update the related verification card set id for the given voting cards id.
	 *
	 * @param votingCardSetId       for which to update the verification card set id.
	 * @param verificationCardSetId for the corresponding verification card set to be updated.
	 */
	public void updateRelatedVerificationCardSet(final String votingCardSetId, final String verificationCardSetId) {
		try {
			final ODocument set = getDocument(votingCardSetId);
			set.field(JsonConstants.VERIFICATION_CARD_SET_ID, verificationCardSetId);
			saveDocument(set);
		} catch (final OException e) {
			throw new DatabaseException("Failed to update related verification card set.", e);
		}
	}

	/**
	 * Lists the voting cards sets corresponding to a specific election event ID.
	 *
	 * @param electionEventId the election event identifier
	 * @return the voting card sets in JSON format
	 * @throws DatabaseException if the operation failed to list the voting card sets
	 */
	public String listByElectionEvent(final String electionEventId) {
		validateUUID(electionEventId);

		return list(singletonMap("electionEvent.id", electionEventId));
	}

	/**
	 * The verification card set identifier which belongs to the specified ballot box.
	 *
	 * @param ballotBoxId the ballot box identifier.
	 * @return the verification card set identifier.
	 * @throws DatabaseException failed to find the identifier.
	 */
	public String getVerificationCardSetIdByBallotBox(final String ballotBoxId) {
		validateUUID(ballotBoxId);

		final String sql = "select id from " + entityName() + " where ballotBox.id = :ballotBoxId";
		final Map<String, Object> parameters = singletonMap("ballotBoxId", ballotBoxId);
		final List<ODocument> documents;
		try {
			documents = selectDocuments(sql, parameters, -1);
		} catch (final OException e) {
			throw new DatabaseException("Failed to list ids.", e);
		}
		final List<String> ids = new ArrayList<>(documents.size());
		for (final ODocument document : documents) {
			ids.add(document.field("id", String.class));
		}

		return getVerificationCardSetId(ids.get(0));
	}

	/**
	 * Finds all voting card set ids related to the given election event id.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @return a list of all voting card set ids related to the given election event id.
	 * @throws FailedValidationException if {@code electionEventId} is null or not a valid UUID.
	 */
	public List<String> findAllVotingCardSetIds(final String electionEventId) {
		validateUUID(electionEventId);

		final String json = listByElectionEvent(electionEventId);
		final JsonArray array = JsonUtils.getJsonObject(json).getJsonArray(JsonConstants.RESULT);

		return array.stream()
				.map(JsonObject.class::cast)
				.map(votingCardSet -> votingCardSet.getJsonString(JsonConstants.ID))
				.map(JsonString::getString)
				.toList();
	}

	/**
	 * Finds all voting card set ids related to the given election event id and {@link Status}.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @param status          the status for which to retrieve the voting card sets ids.
	 * @return a list of all voting card set ids related to the {@code electionEventId} and {@code status}.
	 * @throws NullPointerException      if either parameter is null.
	 * @throws FailedValidationException if {@code electionEventId} is not a valid UUID.
	 */
	public List<String> findAllVotingCardSetIdsByStatus(final String electionEventId, final Status status) {
		validateUUID(electionEventId);
		checkNotNull(status);

		final String json = listByElectionEvent(electionEventId);
		final JsonArray array = JsonUtils.getJsonObject(json).getJsonArray(JsonConstants.RESULT);

		return array.stream()
				.map(JsonObject.class::cast)
				.filter(votingCardSet -> status.toString().equals(votingCardSet.getJsonString(JsonConstants.STATUS).getString()))
				.map(votingCardSet -> votingCardSet.getJsonString(JsonConstants.ID))
				.map(JsonString::getString)
				.toList();
	}

	/**
	 * Checks if for the given election event id, the given voting card set id exists.
	 *
	 * @param electionEventId the election event id for which to check. Must be non-null.
	 * @param votingCardSetId the voting card set id for which to check. Must be non-null.
	 * @return {@code true} if the given voting card set id exists for the election event id, {@code false} otherwise.
	 */
	public boolean exists(final String electionEventId, final String votingCardSetId) {
		validateUUID(electionEventId);
		validateUUID(votingCardSetId);
		return findAllVotingCardSetIds(electionEventId).contains(votingCardSetId);
	}

	/**
	 * @see AbstractEntityRepository#entityName()
	 */
	@Override
	protected String entityName() {
		return VotingCardSet.class.getSimpleName();
	}

	/**
	 * Returns the verification card set id related to the given voting card set id
	 *
	 * @param votingCardSetId identifies the voting card set where to search. Must be non-null and a valid UUID.
	 * @return the verification card set id
	 * @throws FailedValidationException if {@code votingCardSetId} is null or not a valid UUID.
	 */
	public String getVerificationCardSetId(final String votingCardSetId) {
		validateUUID(votingCardSetId);

		final String votingCardSetAsJson = find(votingCardSetId);
		if (JsonConstants.EMPTY_OBJECT.equals(votingCardSetAsJson)) {
			return "";
		}

		final JsonObject votingCardSet = JsonUtils.getJsonObject(votingCardSetAsJson);

		return votingCardSet.getString(JsonConstants.VERIFICATION_CARD_SET_ID);
	}

	/**
	 * Returns the voting card set id related to the given verification card set id
	 *
	 * @param verificationCardSetId idientifies the verification card set where to search. Must be non-null and a valid UUID.
	 * @return the voting card set id
	 * @throws FailedValidationException if {@code votingCardSetId} is null or not a valid UUID.
	 */
	public String getVotingCardSetId(final String verificationCardSetId) {
		validateUUID(verificationCardSetId);

		final Map<String, Object> attributes = singletonMap(JsonConstants.VERIFICATION_CARD_SET_ID, verificationCardSetId);
		final String votingCardSetAsJson = find(attributes);
		if (JsonConstants.EMPTY_OBJECT.equals(votingCardSetAsJson)) {
			return "";
		}

		final JsonObject votingCardSet = JsonUtils.getJsonObject(votingCardSetAsJson);

		return votingCardSet.getString(JsonConstants.ID);
	}

	/**
	 * Returns the specified voting card set in JSON form
	 *
	 * @param electionEventId the election event identifier
	 * @param votingCardSetId identifies the voting card set where to search.
	 * @return the verification card set id
	 */
	public JsonObject getVotingCardSetJson(final String electionEventId, final String votingCardSetId) throws ResourceNotFoundException {
		validateUUID(electionEventId);
		validateUUID(votingCardSetId);

		final JsonObject votingCardSet;
		final Map<String, Object> attributeValueMap = new HashMap<>();
		attributeValueMap.put(JsonConstants.ELECTION_EVENT_DOT_ID, electionEventId);
		attributeValueMap.put(JsonConstants.ID, votingCardSetId);
		final String votingCardSetResultListAsJson = list(attributeValueMap);
		if (StringUtils.isEmpty(votingCardSetResultListAsJson)) {
			throw new ResourceNotFoundException("Voting card set not found");
		} else {
			final JsonArray votingCardSetResultList = JsonUtils.getJsonObject(votingCardSetResultListAsJson).getJsonArray(JsonConstants.RESULT);

			// Searching for a specific electionEventId and votingCardSetId returns just one element in the JsonArray
			if (votingCardSetResultList != null && !votingCardSetResultList.isEmpty()) {
				votingCardSet = votingCardSetResultList.getJsonObject(0);
			} else {
				throw new ResourceNotFoundException("Voting card set not found");
			}
		}

		return votingCardSet;
	}

	/**
	 * Returns the voting card set alias related to the given voting card set id.
	 *
	 * @param votingCardSetId identifies the voting card set where to search. Must be non-null and a valid UUID.
	 * @return the voting card set alias
	 * @throws FailedValidationException if {@code votingCardSetId} is null or not a valid UUID.
	 */
	public String getVotingCardSetAlias(final String votingCardSetId) {
		validateUUID(votingCardSetId);

		final String sql = "select alias from " + entityName() + " where id = :id";
		final Map<String, Object> parameters = singletonMap(JsonConstants.ID, votingCardSetId);
		final List<ODocument> documents;
		try {
			documents = selectDocuments(sql, parameters, 1);
		} catch (final OException e) {
			throw new DatabaseException("Failed to get voting card set alias.", e);
		}
		return documents.isEmpty() ? "" : documents.get(0).field(JsonConstants.ALIAS, String.class);
	}

	/**
	 * Returns the voting card set default description related to the given voting card set id.
	 *
	 * @param votingCardSetId identifies the voting card set where to search. Must be non-null and a valid UUID.
	 * @return the voting card set default description
	 * @throws FailedValidationException if {@code votingCardSetId} is null or not a valid UUID.
	 */
	public String getVotingCardSetDefaultDescription(final String votingCardSetId) {
		validateUUID(votingCardSetId);

		final String sql = "select defaultDescription from " + entityName() + " where id = :id";
		final Map<String, Object> parameters = singletonMap(JsonConstants.ID, votingCardSetId);
		final List<ODocument> documents;
		try {
			documents = selectDocuments(sql, parameters, 1);
		} catch (final OException e) {
			throw new DatabaseException("Failed to get voting card set default description.", e);
		}
		return documents.isEmpty() ? "" : documents.get(0).field(JsonConstants.DEFAULT_DESCRIPTION, String.class);
	}

	/**
	 * Returns the number of voting cards in the specified voting card set for an election event id.
	 *
	 * @param electionEventId the election event identifier
	 * @param votingCardSetId identifies the voting card set where to search.
	 * @return the number of voting cards in the set
	 */
	public int getNumberOfVotingCards(final String electionEventId, final String votingCardSetId) throws ResourceNotFoundException {
		validateUUID(electionEventId);
		validateUUID(votingCardSetId);

		final JsonObject votingCardSet = this.getVotingCardSetJson(electionEventId, votingCardSetId);
		// Extract the number of voting cards in the set, which corresponds to the number of eligible voters for that voting card set.
		return votingCardSet.getInt(JsonConstants.NUMBER_OF_VOTING_CARDS_TO_GENERATE);
	}

}
