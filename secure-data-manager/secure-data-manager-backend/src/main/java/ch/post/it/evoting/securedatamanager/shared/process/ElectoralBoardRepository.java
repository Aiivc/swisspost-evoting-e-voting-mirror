/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import java.util.stream.IntStream;

import jakarta.annotation.PostConstruct;
import jakarta.json.JsonArray;

import org.springframework.stereotype.Repository;

import com.orientechnologies.common.exception.OException;
import com.orientechnologies.orient.core.record.impl.ODocument;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectoralBoard;
import ch.post.it.evoting.securedatamanager.shared.JsonConstants;
import ch.post.it.evoting.securedatamanager.shared.database.DatabaseException;
import ch.post.it.evoting.securedatamanager.shared.database.DatabaseManager;

/**
 * Implementation of the interface which offers operations on the repository of electoral repository.
 */
@Repository
public class ElectoralBoardRepository extends AbstractEntityRepository {

	BallotBoxRepository ballotBoxRepository;

	public ElectoralBoardRepository(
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
	 * Updates the related ballot box(es).
	 *
	 * @param electoralBoardsIds The list of identifiers of the electoral board where to update the identifiers of the related ballot boxes.
	 */
	public void updateRelatedBallotBox(final ImmutableList<String> electoralBoardsIds) {
		try {
			for (final String id : electoralBoardsIds) {
				final ODocument board = getDocument(id);
				final ImmutableList<String> aliases = getBallotBoxAliases(id);
				board.field(JsonConstants.BALLOT_BOX_ALIAS, aliases.asList());
				saveDocument(board);
			}
		} catch (final OException e) {
			throw new DatabaseException("Failed to update related ballot box.", e);
		}
	}

	/**
	 * Lists the electoral boards matching a specific election event ID.
	 *
	 * @param electionEventId the election event identifier
	 * @return the electoral boards in JSON format
	 * @throws DatabaseException failed to list the electoral boards
	 */
	public String listByElectionEvent(final String electionEventId) {
		validateUUID(electionEventId);
		return list(ImmutableMap.of("electionEvent.id", electionEventId));
	}

	@Override
	protected String entityName() {
		return ElectoralBoard.class.getSimpleName();
	}

	// Return the aliases of all the ballot boxes for the electoral board
	// identified by electoralBoardId.
	private ImmutableList<String> getBallotBoxAliases(final String electoralBoardId) {
		final JsonArray ballotBoxesResult = JsonUtils.getJsonObject(ballotBoxRepository.findByElectoralBoard(electoralBoardId))
				.getJsonArray(JsonConstants.RESULT);

		return IntStream.range(0, ballotBoxesResult.size())
				.mapToObj(index -> ballotBoxesResult.getJsonObject(index).getString(JsonConstants.ALIAS))
				.collect(toImmutableList());
	}
}
