/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import static org.junit.Assert.assertEquals;

import java.util.HashMap;
import java.util.Map;

import org.junit.Test;

import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.CreateUpdateVotingCardSetRequest;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ImportedObjectRelation;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.VotingCardSetImport;

/**
 * The Class VotingCardSetDataImportTransformerTest.
 */
public class VotingCardSetDataImportTransformerTest {

	/**
	 * The class under test.
	 */
	private final VotingCardSetDataImportTransformer classUnderTest = new VotingCardSetDataImportTransformer();

	/**
	 * Test from import to ballot box create request.
	 */
	@Test
	public void testFromImportToBallotBoxCreateRequest() {

		/* Preparation */
		final String electionEventId = "eeID";

		final VotingCardSetImport votingCardSetImport = new VotingCardSetImport();
		votingCardSetImport.setTitle("title");
		votingCardSetImport.setAlias("alias");
		votingCardSetImport.setDescription("description");
		votingCardSetImport.setNumberOfVotingCardsToGenerate("23");

		/* Execution */
		final CreateUpdateVotingCardSetRequest createUpdateVotingCardSetRequest = classUnderTest
				.fromImportToBallotBoxCreateRequest(votingCardSetImport, electionEventId);

		/* Verifications */
		assertEquals(votingCardSetImport.getTitle(), createUpdateVotingCardSetRequest.getTitle());
		assertEquals(votingCardSetImport.getAlias(), createUpdateVotingCardSetRequest.getAlias());
		assertEquals(votingCardSetImport.getDescription(), createUpdateVotingCardSetRequest.getDescription());
		assertEquals(votingCardSetImport.getNumberOfVotingCardsToGenerate(), createUpdateVotingCardSetRequest.getRequestedVotingCardsNumber());

		assertEquals("create", createUpdateVotingCardSetRequest.getMode());
		assertEquals(electionEventId, createUpdateVotingCardSetRequest.getElectionEventId());
	}

	/**
	 * Test from import to ballot box update request.
	 */
	@Test
	public void testFromImportToBallotBoxUpdateRequest() {

		/* Preparation */
		final String electionEventId = "eeID";

		final VotingCardSetImport votingCardSetImport = new VotingCardSetImport();
		votingCardSetImport.setTitle("title");
		votingCardSetImport.setAlias("alias");
		votingCardSetImport.setDescription("description");
		votingCardSetImport.setNumberOfVotingCardsToGenerate("23");

		final ImportedObjectRelation importedObjectRelation = new ImportedObjectRelation();
		importedObjectRelation.setEntityId("entityId");
		votingCardSetImport.setBallotBox(importedObjectRelation);

		final Map<String, String> ballotBoxIdsAliasCreated = new HashMap<String, String>();
		ballotBoxIdsAliasCreated.put("entityId", "boundBallotBoxId");

		/* Execution */
		final CreateUpdateVotingCardSetRequest updateVotingCardSetRequest = classUnderTest
				.fromImportToBallotBoxUpdateRequest(votingCardSetImport, ballotBoxIdsAliasCreated, electionEventId);

		/* Verifications */
		assertEquals(votingCardSetImport.getTitle(), updateVotingCardSetRequest.getTitle());
		assertEquals(votingCardSetImport.getAlias(), updateVotingCardSetRequest.getAlias());
		assertEquals(votingCardSetImport.getDescription(), updateVotingCardSetRequest.getDescription());
		assertEquals(votingCardSetImport.getNumberOfVotingCardsToGenerate(), updateVotingCardSetRequest.getRequestedVotingCardsNumber());

		assertEquals("update", updateVotingCardSetRequest.getMode());
		assertEquals(electionEventId, updateVotingCardSetRequest.getElectionEventId());

		assertEquals("boundBallotBoxId", updateVotingCardSetRequest.getBoundBallotBoxId());
	}
}
