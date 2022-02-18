/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;

import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.CreateUpdateBallotRequest;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.BallotImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ImportedObjectRelation;

/**
 * The Class BallotDataImportTransformerTest.
 */
public class BallotDataImportTransformerTest {

	/**
	 * The class under test.
	 */
	private final BallotDataImportTransformer classUnderTest = new BallotDataImportTransformer();

	/**
	 * Test from import to ballot create request.
	 */
	@Test
	public void testFromImportToBallotCreateRequest() {

		/* Preparation */
		final String electionEventId = "eeID";

		final BallotImport ballotImport = new BallotImport();
		ballotImport.setTitle("title");
		ballotImport.setAlias("alias");
		ballotImport.setDescription("description");

		/* Execution */
		final CreateUpdateBallotRequest createUpdateBallotRequest = classUnderTest.fromImportToBallotCreateRequest(ballotImport, electionEventId);

		/* Verifications */
		assertEquals(ballotImport.getTitle(), createUpdateBallotRequest.getTitle());
		assertEquals(ballotImport.getAlias(), createUpdateBallotRequest.getAlias());
		assertEquals(ballotImport.getDescription(), createUpdateBallotRequest.getDescription());

		assertEquals("create", createUpdateBallotRequest.getMode());
		assertEquals(electionEventId, createUpdateBallotRequest.getElectionEventId());
	}

	/**
	 * Test from import to ballot update request.
	 */
	@Test
	public void testFromImportToBallotUpdateRequest() {

		/* Preparation */
		final String electionEventId = "eeID";

		final BallotImport ballotImport = new BallotImport();
		ballotImport.setTitle("title");
		ballotImport.setAlias("alias");
		ballotImport.setDescription("description");

		final ImportedObjectRelation contest = new ImportedObjectRelation();
		contest.setEntityId("entityId");

		final List<ImportedObjectRelation> contests = new ArrayList<ImportedObjectRelation>();
		contests.add(contest);
		ballotImport.setContests(contests);

		final Map<String, String> contestIdsAliasCreated = new HashMap<String, String>();
		contestIdsAliasCreated.put("entityId", "boundContestId");

		/* Execution */
		final CreateUpdateBallotRequest updateBallotRequest = classUnderTest
				.fromImportToBallotUpdateRequest(ballotImport, contestIdsAliasCreated, electionEventId);

		/* Verifications */
		assertEquals(ballotImport.getTitle(), updateBallotRequest.getTitle());
		assertEquals(ballotImport.getAlias(), updateBallotRequest.getAlias());
		assertEquals(ballotImport.getDescription(), updateBallotRequest.getDescription());

		assertEquals("update", updateBallotRequest.getMode());
		assertEquals(electionEventId, updateBallotRequest.getElectionEventId());

		assertEquals("boundContestId", updateBallotRequest.getBoundContestIds().get(0));
	}

}
