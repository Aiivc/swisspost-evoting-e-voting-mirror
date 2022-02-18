/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateElectoralAuthorityRequest;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectoralAuthorityImport;

public class ElectoralAuthorityDataImportTransformerTest {

	/**
	 * The class under test.
	 */
	private final ElectoralAuthorityDataImportTransformer classUnderTest = new ElectoralAuthorityDataImportTransformer();

	@Test
	public void testFromImportToElectoralAuthorityCreateRequest() {

		/* Preparation */
		final String electionEventId = "eeID";

		final ElectoralAuthorityImport electoralAuthorityImport = new ElectoralAuthorityImport();
		electoralAuthorityImport.setTitle("title");
		electoralAuthorityImport.setAlias("alias");
		electoralAuthorityImport.setDescription("description");
		electoralAuthorityImport.setMinimumThreshold("minimumThreshold");

		final List<String> electoralBoard = new ArrayList<String>();
		electoralBoard.add("memberName");

		electoralAuthorityImport.setElectoralBoard(electoralBoard);

		/* Execution */
		final CreateUpdateElectoralAuthorityRequest createUpdateElectoralAuthorityRequest = classUnderTest
				.fromImportToElectoralAuthorityCreateRequest(electoralAuthorityImport, electionEventId);

		/* Verifications */
		assertEquals(electoralAuthorityImport.getTitle(), createUpdateElectoralAuthorityRequest.getTitle());
		assertEquals(electoralAuthorityImport.getAlias(), createUpdateElectoralAuthorityRequest.getAlias());
		assertEquals(electoralAuthorityImport.getDescription(), createUpdateElectoralAuthorityRequest.getDescription());
		assertEquals(electoralAuthorityImport.getMinimumThreshold(), createUpdateElectoralAuthorityRequest.getMinimumThreshold());

		assertEquals("create", createUpdateElectoralAuthorityRequest.getMode());
		assertEquals(electionEventId, createUpdateElectoralAuthorityRequest.getElectionEventId());

		assertEquals(electoralAuthorityImport.getElectoralBoard().get(0),
				createUpdateElectoralAuthorityRequest.getElectoralBoardMembers().get(0).getMemberName());
		assertEquals(new Integer(0), createUpdateElectoralAuthorityRequest.getElectoralBoardMembers().get(0).getOrder());
	}

}
