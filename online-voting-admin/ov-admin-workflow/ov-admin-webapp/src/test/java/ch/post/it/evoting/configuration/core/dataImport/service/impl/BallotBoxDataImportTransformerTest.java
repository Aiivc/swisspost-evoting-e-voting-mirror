/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import static org.junit.Assert.assertEquals;

import java.util.HashMap;
import java.util.Map;

import org.junit.Test;

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.CreateUpdateBallotBoxRequest;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.BallotBoxImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ImportedObjectRelation;

/**
 * The Class BallotBoxDataImportTransformerTest.
 */
public class BallotBoxDataImportTransformerTest {

	/**
	 * The class under test.
	 */
	private final BallotBoxDataImportTransformer classUnderTest = new BallotBoxDataImportTransformer();

	/**
	 * Test from import to ballot box create request.
	 */
	@Test
	public void testFromImportToBallotBoxCreateRequest() {

		/* Preparation */
		String electionEventId = "eeID";

		BallotBoxImport ballotBoxImport = new BallotBoxImport();
		ballotBoxImport.setTitle("title");
		ballotBoxImport.setAlias("alias");
		ballotBoxImport.setDescription("description");
		ballotBoxImport.setDateFrom("dateFrom");
		ballotBoxImport.setDateTo("dateTo");
		ballotBoxImport.setTest("true");

		/* Execution */
		CreateUpdateBallotBoxRequest createUpdateBallotBoxRequest = classUnderTest
				.fromImportToBallotBoxCreateRequest(ballotBoxImport, electionEventId);

		/* Verifications */
		assertEquals(ballotBoxImport.getTitle(), createUpdateBallotBoxRequest.getTitle());
		assertEquals(ballotBoxImport.getAlias(), createUpdateBallotBoxRequest.getAlias());
		assertEquals(ballotBoxImport.getDescription(), createUpdateBallotBoxRequest.getDescription());
		assertEquals(ballotBoxImport.getDateFrom(), createUpdateBallotBoxRequest.getDateFrom());
		assertEquals(ballotBoxImport.getDateTo(), createUpdateBallotBoxRequest.getDateTo());
		assertEquals(ballotBoxImport.getTest(), "true");

		assertEquals("create", createUpdateBallotBoxRequest.getMode());
		assertEquals(electionEventId, createUpdateBallotBoxRequest.getElectionEventId());
	}

	/**
	 * Test from import to ballot box update request.
	 */
	@Test
	public void testFromImportToBallotBoxUpdateRequest() {

		/* Preparation */
		String electionEventId = "eeID";

		BallotBoxImport ballotBoxImport = new BallotBoxImport();
		ballotBoxImport.setTitle("title");
		ballotBoxImport.setAlias("alias");
		ballotBoxImport.setDescription("description");
		ballotBoxImport.setDateFrom("dateFrom");
		ballotBoxImport.setDateTo("dateTo");

		ImportedObjectRelation ballot = new ImportedObjectRelation();
		ballot.setEntityId("ballotEntityId");
		ballotBoxImport.setBallot(ballot);

		ImportedObjectRelation electoralAuthority = new ImportedObjectRelation();
		electoralAuthority.setEntityId("electoralAuthorityEntityId");
		ballotBoxImport.setElectoralAuthority(electoralAuthority);

		Map<String, String> ballotIdsAliasCreated = new HashMap<String, String>();
		ballotIdsAliasCreated.put("ballotEntityId", "boundBallotId");

		Map<String, String> electoralAuthoritiesIdsAliasCreated = new HashMap<String, String>();
		electoralAuthoritiesIdsAliasCreated.put("electoralAuthorityEntityId", "boundElectoralAuthorityId");

		/* Execution */
		CreateUpdateBallotBoxRequest updateBallotBoxRequest = classUnderTest
				.fromImportToBallotBoxUpdateRequest(ballotBoxImport, ballotIdsAliasCreated, electoralAuthoritiesIdsAliasCreated, electionEventId);

		/* Verifications */
		assertEquals(ballotBoxImport.getTitle(), updateBallotBoxRequest.getTitle());
		assertEquals(ballotBoxImport.getAlias(), updateBallotBoxRequest.getAlias());
		assertEquals(ballotBoxImport.getDescription(), updateBallotBoxRequest.getDescription());
		assertEquals(ballotBoxImport.getDateFrom(), updateBallotBoxRequest.getDateFrom());
		assertEquals(ballotBoxImport.getDateTo(), updateBallotBoxRequest.getDateTo());
		assertEquals(updateBallotBoxRequest.getTest(), "false");

		assertEquals("update", updateBallotBoxRequest.getMode());
		assertEquals(electionEventId, updateBallotBoxRequest.getElectionEventId());

		assertEquals("boundBallotId", updateBallotBoxRequest.getBoundBallotId());
		assertEquals("boundElectoralAuthorityId", updateBallotBoxRequest.getBoundElectoralAuthorityId());
	}

}
