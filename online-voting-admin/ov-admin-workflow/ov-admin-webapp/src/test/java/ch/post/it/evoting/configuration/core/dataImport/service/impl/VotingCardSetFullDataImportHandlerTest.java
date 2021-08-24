/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
/*
 *
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.CreateUpdateVotingCardSetRequest;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.CreateVotingCardSetResponse;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectionEventImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.VotingCardSetImport;
import ch.post.it.evoting.configuration.core.votingCardSet.rest.resource.VotingCardSetListResource;
import ch.post.it.evoting.configuration.core.votingCardSet.service.VotingCardSetProxy;

/**
 * The Class VotingCardSetFullDataImportHandlerTest.
 */
public class VotingCardSetFullDataImportHandlerTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private VotingCardSetFullDataImportHandler classUnderTest;

	/**
	 * The mock voting card set data import transformer.
	 */
	@Mock
	private VotingCardSetDataImportTransformer mockVotingCardSetDataImportTransformer;

	/**
	 * The mock voting card set proxy.
	 */
	@Mock
	private VotingCardSetProxy mockVotingCardSetProxy;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test do voting card set create happy path.
	 */
	@Test
	public void testDoVotingCardSetCreateHappyPath() {

		/* Preparation */
		ElectionEventImport electionEventImport = new ElectionEventImport();
		VotingCardSetImport votingCardSetImport = new VotingCardSetImport();
		votingCardSetImport.setAlias("aias");
		votingCardSetImport.setDescription("descr");
		votingCardSetImport.setEntityId("extId1");
		votingCardSetImport.setNumberOfVotingCardsToGenerate("10");
		votingCardSetImport.setTitle("title");

		List<VotingCardSetImport> votingCardSets = new ArrayList<VotingCardSetImport>();
		votingCardSets.add(votingCardSetImport);
		electionEventImport.setVotingCardSets(votingCardSets);

		Map<String, String> ballotBoxIdsAndExternalIdsRelations = new HashMap<String, String>();
		ballotBoxIdsAndExternalIdsRelations.put("extId1", "id1");

		Map<String, String> votingCardSetIdsAndExternalIdsRelations = new HashMap<String, String>();
		ballotBoxIdsAndExternalIdsRelations.put("extId1", "id1");

		List<ResponseError> errors = new ArrayList<ResponseError>();

		String electionEventId = "1";

		CreateVotingCardSetResponse createVotingCardSetResponse = new CreateVotingCardSetResponse();
		createVotingCardSetResponse.setId("id1");

		VotingCardSetListResource votingCardSetListResource = new VotingCardSetListResource();

		CreateUpdateVotingCardSetRequest updateVotingCardSetRequest = new CreateUpdateVotingCardSetRequest();

		/* Expectations */
		Mockito.when(mockVotingCardSetProxy.createVotingCardSet(Mockito.any(CreateUpdateVotingCardSetRequest.class)))
				.thenReturn(createVotingCardSetResponse);

		Mockito.when(mockVotingCardSetDataImportTransformer
				.fromImportToBallotBoxUpdateRequest(votingCardSetImport, ballotBoxIdsAndExternalIdsRelations, electionEventId))
				.thenReturn(updateVotingCardSetRequest);

		Mockito.when(mockVotingCardSetProxy.updateVotingCardSets(updateVotingCardSetRequest, "id", "id1", electionEventId))
				.thenReturn(votingCardSetListResource);

		/* Execution */
		classUnderTest.doVotingCardSetCreate(electionEventImport, electionEventId, votingCardSetIdsAndExternalIdsRelations,
				ballotBoxIdsAndExternalIdsRelations, errors);

		/* Verification */
		Mockito.verify(mockVotingCardSetProxy).updateVotingCardSets(updateVotingCardSetRequest, "id", "id1", electionEventId);

		assertEquals(0, errors.size());
	}

	/**
	 * Test do voting card set create with errors1.
	 */
	@Test
	public void testDoVotingCardSetCreateWithErrors1() {

		/* Preparation */
		ElectionEventImport electionEventImport = new ElectionEventImport();
		VotingCardSetImport votingCardSetImport = new VotingCardSetImport();
		votingCardSetImport.setAlias("aias");
		votingCardSetImport.setDescription("descr");
		votingCardSetImport.setEntityId("extId1");
		votingCardSetImport.setNumberOfVotingCardsToGenerate("10");
		votingCardSetImport.setTitle("title");

		List<VotingCardSetImport> votingCardSets = new ArrayList<VotingCardSetImport>();
		votingCardSets.add(votingCardSetImport);
		electionEventImport.setVotingCardSets(votingCardSets);

		Map<String, String> ballotBoxIdsAndExternalIdsRelations = new HashMap<String, String>();
		ballotBoxIdsAndExternalIdsRelations.put("extId1", "id1");

		Map<String, String> votingCardSetIdsAndExternalIdsRelations = new HashMap<String, String>();
		ballotBoxIdsAndExternalIdsRelations.put("extId1", "id1");

		List<ResponseError> errors = new ArrayList<ResponseError>();

		String electionEventId = "1";

		CreateVotingCardSetResponse createVotingCardSetResponse = new CreateVotingCardSetResponse();
		createVotingCardSetResponse.getErrors().add(ResponseError.createError("test", "test", "test"));

		/* Expectations */
		Mockito.when(mockVotingCardSetProxy.createVotingCardSet(Mockito.any(CreateUpdateVotingCardSetRequest.class)))
				.thenReturn(createVotingCardSetResponse);

		/* Execution */
		classUnderTest.doVotingCardSetCreate(electionEventImport, electionEventId, votingCardSetIdsAndExternalIdsRelations,
				ballotBoxIdsAndExternalIdsRelations, errors);

		assertEquals(1, errors.size());
	}

	/**
	 * Test do voting card set create with error2.
	 */
	@Test
	public void testDoVotingCardSetCreateWithError2() {

		/* Preparation */
		ElectionEventImport electionEventImport = new ElectionEventImport();
		VotingCardSetImport votingCardSetImport = new VotingCardSetImport();
		votingCardSetImport.setAlias("aias");
		votingCardSetImport.setDescription("descr");
		votingCardSetImport.setEntityId("extId1");
		votingCardSetImport.setNumberOfVotingCardsToGenerate("10");
		votingCardSetImport.setTitle("title");

		List<VotingCardSetImport> votingCardSets = new ArrayList<VotingCardSetImport>();
		votingCardSets.add(votingCardSetImport);
		electionEventImport.setVotingCardSets(votingCardSets);

		Map<String, String> ballotBoxIdsAndExternalIdsRelations = new HashMap<String, String>();
		ballotBoxIdsAndExternalIdsRelations.put("extId1", "id1");

		Map<String, String> votingCardSetIdsAndExternalIdsRelations = new HashMap<String, String>();
		ballotBoxIdsAndExternalIdsRelations.put("extId1", "id1");

		List<ResponseError> errors = new ArrayList<ResponseError>();

		String electionEventId = "1";

		CreateVotingCardSetResponse createVotingCardSetResponse = new CreateVotingCardSetResponse();
		createVotingCardSetResponse.setId("id1");

		VotingCardSetListResource votingCardSetListResource = new VotingCardSetListResource();
		votingCardSetListResource.getErrors().add(ResponseError.createError("test", "test", "test"));

		CreateUpdateVotingCardSetRequest updateVotingCardSetRequest = new CreateUpdateVotingCardSetRequest();

		/* Expectations */
		Mockito.when(mockVotingCardSetProxy.createVotingCardSet(Mockito.any(CreateUpdateVotingCardSetRequest.class)))
				.thenReturn(createVotingCardSetResponse);

		Mockito.when(mockVotingCardSetDataImportTransformer
				.fromImportToBallotBoxUpdateRequest(votingCardSetImport, ballotBoxIdsAndExternalIdsRelations, electionEventId))
				.thenReturn(updateVotingCardSetRequest);

		Mockito.when(mockVotingCardSetProxy.updateVotingCardSets(updateVotingCardSetRequest, "id", "id1", electionEventId))
				.thenReturn(votingCardSetListResource);

		/* Execution */
		classUnderTest.doVotingCardSetCreate(electionEventImport, electionEventId, votingCardSetIdsAndExternalIdsRelations,
				ballotBoxIdsAndExternalIdsRelations, errors);

		/* Verification */
		Mockito.verify(mockVotingCardSetProxy).updateVotingCardSets(updateVotingCardSetRequest, "id", "id1", electionEventId);

		assertEquals(1, errors.size());
	}

	/**
	 * Test do voting card set create no voting cards.
	 */
	@Test
	public void testDoVotingCardSetCreateNoVotingCards() {

		/* Preparation */
		ElectionEventImport electionEventImport = new ElectionEventImport();

		Map<String, String> ballotBoxIdsAndExternalIdsRelations = new HashMap<String, String>();
		ballotBoxIdsAndExternalIdsRelations.put("extId1", "id1");

		Map<String, String> votingCardSetIdsAndExternalIdsRelations = new HashMap<String, String>();
		ballotBoxIdsAndExternalIdsRelations.put("extId1", "id1");

		List<ResponseError> errors = new ArrayList<ResponseError>();

		String electionEventId = "1";

		/* Execution */
		classUnderTest.doVotingCardSetCreate(electionEventImport, electionEventId, votingCardSetIdsAndExternalIdsRelations,
				ballotBoxIdsAndExternalIdsRelations, errors);

		assertEquals(0, errors.size());
	}

}
