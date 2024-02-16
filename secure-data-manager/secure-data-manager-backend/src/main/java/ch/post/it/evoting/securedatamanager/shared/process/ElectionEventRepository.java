/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkState;
import static java.util.Collections.emptyMap;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jakarta.annotation.PostConstruct;

import org.springframework.stereotype.Repository;

import com.orientechnologies.common.exception.OException;
import com.orientechnologies.orient.core.record.impl.ODocument;

import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEvent;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.shared.JsonConstants;
import ch.post.it.evoting.securedatamanager.shared.database.DatabaseManager;
import ch.post.it.evoting.securedatamanager.shared.database.DatabaseException;

/**
 * Implementation of operations with election event.
 */
@Repository
public class ElectionEventRepository extends AbstractEntityRepository {

	public ElectionEventRepository(final DatabaseManager databaseManager) {
		super(databaseManager);
	}

	@PostConstruct
	@Override
	public void initialize() {
		super.initialize();
	}

	/**
	 * Lists all the identifiers.
	 *
	 * @return the identifiers
	 * @throws DatabaseException failed to list the identifier
	 */
	public List<String> listIds() {
		final String sql = "select id from " + entityName();
		final Map<String, Object> parameters = emptyMap();
		final List<ODocument> documents;
		try {
			documents = selectDocuments(sql, parameters, -1);
		} catch (final OException e) {
			throw new DatabaseException("Failed to list identifiers.", e);
		}
		final List<String> ids = new ArrayList<>(documents.size());
		for (final ODocument document : documents) {
			ids.add(document.field(JsonConstants.ID, String.class));
		}
		return ids;
	}

	@Override
	protected String entityName() {
		return ElectionEvent.class.getSimpleName();
	}

	/**
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @return the election event alias.
	 * @throws FailedValidationException if {@code electionEventId} is null or not a valid UUID.
	 */
	public String getElectionEventAlias(final String electionEventId) {
		validateUUID(electionEventId);

		return JsonUtils.getJsonObject(getElectionEventJson(electionEventId)).getString(JsonConstants.ALIAS);
	}

	/**
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @return the election event default description.
	 * @throws FailedValidationException if {@code electionEventId} is null or not a valid UUID.
	 */
	public String getElectionEventDescription(final String electionEventId) {
		validateUUID(electionEventId);

		return JsonUtils.getJsonObject(getElectionEventJson(electionEventId)).getString(JsonConstants.DEFAULT_DESCRIPTION);
	}

	/**
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @return the dateFrom field value related to the corresponding election event.
	 * @throws FailedValidationException if {@code electionEventId} is null or not a valid UUID.
	 */
	public String getDateFrom(final String electionEventId) {
		validateUUID(electionEventId);

		return JsonUtils.getJsonObject(getElectionEventJson(electionEventId)).getString(JsonConstants.DATE_FROM);
	}

	/**
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @return the dateTo field value related to the corresponding election event.
	 * @throws FailedValidationException if {@code electionEventId} is null or not a valid UUID.
	 */
	public String getDateTo(final String electionEventId) {
		validateUUID(electionEventId);

		return JsonUtils.getJsonObject(getElectionEventJson(electionEventId)).getString(JsonConstants.DATE_TO);
	}

	public boolean exists(final String electionEventId) {
		validateUUID(electionEventId);
		return listIds().contains(electionEventId);
	}

	/**
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @return the related administration board id.
	 * @throws FailedValidationException if {@code electionEventId} is null or not a valid UUID.
	 */
	public String getAdministrationBoardId(final String electionEventId) {
		validateUUID(electionEventId);

		return JsonUtils.getJsonObject(getElectionEventJson(electionEventId)).getJsonObject(JsonConstants.ADMINISTRATION_BOARD)
				.getString(JsonConstants.ID);
	}

	private String getElectionEventJson(final String electionEventId) {
		final String electionEventJson = find(electionEventId);
		checkState(electionEventJson != null, "Could not find any election event object. [electionEventId: %s]", electionEventId);
		checkState(!electionEventJson.isBlank() && !JsonConstants.EMPTY_OBJECT.equals(electionEventJson),
				"Found an empty election event object. [electionEventId: %s]", electionEventId);

		return electionEventJson;
	}
}
