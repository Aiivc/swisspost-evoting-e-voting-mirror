/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.CreateBallotResponse;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.CreateUpdateBallotRequest;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.BallotListResource;
import ch.post.it.evoting.configuration.core.ballot.service.BallotProxy;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.BallotImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectionEventImport;

/**
 * The Class BallotFullDataImportHandlerTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class BallotFullDataImportHandlerTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final BallotFullDataImportHandler classUnderTest = new BallotFullDataImportHandler();

	/**
	 * The mock ballot data import transformer.
	 */
	@Mock
	private BallotDataImportTransformer mockBallotDataImportTransformer;

	/**
	 * The mock ballot proxy.
	 */
	@Mock
	private BallotProxy mockBallotProxy;

	/**
	 * Test do ballot create no import.
	 */
	@Test
	public void testDoBallotCreateNoImport() {

		/* Preparation */
		final ElectionEventImport electionEventImport = new ElectionEventImport();

		final String electionEventId = "1";

		final List<ResponseError> errors = new ArrayList<ResponseError>();

		final Map<String, String> ballotIdsAndExternalIdsRelations = new HashMap<String, String>();

		final Map<String, String> contestIdsAndExternalIdsRelations = new HashMap<String, String>();
		contestIdsAndExternalIdsRelations.put("extId1", "id1");

		/* Execution */
		classUnderTest
				.doBallotsCreate(electionEventImport, electionEventId, ballotIdsAndExternalIdsRelations, contestIdsAndExternalIdsRelations, errors);

		/* Verification */
		assertEquals(0, errors.size());
		assertEquals(0, ballotIdsAndExternalIdsRelations.size());
	}

	/**
	 * Test do ballot create happy path.
	 */
	@Test
	public void testDoBallotCreateHappyPath() {

		/* Preparation */
		final ElectionEventImport electionEventImport = new ElectionEventImport();

		final BallotImport ballotImport = new BallotImport();
		ballotImport.setEntityId("extId1");
		ballotImport.setAlias("alias");
		ballotImport.setTitle("title");
		ballotImport.setDescription("descr");
		final List<BallotImport> ballotImports = new ArrayList<BallotImport>();
		ballotImports.add(ballotImport);
		electionEventImport.setBallots(ballotImports);

		final String electionEventId = "1";

		final List<ResponseError> errors = new ArrayList<ResponseError>();

		final Map<String, String> ballotIdsAndExternalIdsRelations = new HashMap<String, String>();

		final Map<String, String> contestIdsAndExternalIdsRelations = new HashMap<String, String>();
		contestIdsAndExternalIdsRelations.put("extId1", "id1");

		final CreateBallotResponse createBallotResponse = new CreateBallotResponse();
		createBallotResponse.setId("id1");

		final CreateUpdateBallotRequest createBallotRequest = new CreateUpdateBallotRequest();

		final CreateUpdateBallotRequest updateBallotRequest = new CreateUpdateBallotRequest();

		final BallotListResource ballotListResource = new BallotListResource();

		/* Expectations */
		Mockito.when(mockBallotDataImportTransformer.fromImportToBallotCreateRequest(ballotImport, electionEventId)).thenReturn(createBallotRequest);

		Mockito.when(mockBallotProxy.createBallot(createBallotRequest)).thenReturn(createBallotResponse);

		Mockito.when(
						mockBallotDataImportTransformer.fromImportToBallotUpdateRequest(ballotImport, contestIdsAndExternalIdsRelations, electionEventId))
				.thenReturn(updateBallotRequest);

		Mockito.when(mockBallotProxy.updateBallots(updateBallotRequest, "id", "id1")).thenReturn(ballotListResource);

		/* Execution */
		classUnderTest
				.doBallotsCreate(electionEventImport, electionEventId, ballotIdsAndExternalIdsRelations, contestIdsAndExternalIdsRelations, errors);

		/* Verification */
		Mockito.verify(mockBallotDataImportTransformer).fromImportToBallotCreateRequest(ballotImport, electionEventId);

		Mockito.verify(mockBallotProxy).createBallot(createBallotRequest);

		Mockito.verify(mockBallotDataImportTransformer)
				.fromImportToBallotUpdateRequest(ballotImport, contestIdsAndExternalIdsRelations, electionEventId);

		Mockito.verify(mockBallotProxy).updateBallots(updateBallotRequest, "id", "id1");

		assertEquals(0, errors.size());
		assertEquals(1, ballotIdsAndExternalIdsRelations.size());
	}

	/**
	 * Test do ballot create with errors1.
	 */
	@Test
	public void testDoBallotCreateWithErrors1() {

		/* Preparation */
		final ElectionEventImport electionEventImport = new ElectionEventImport();

		final BallotImport ballotImport = new BallotImport();
		ballotImport.setEntityId("extId1");
		ballotImport.setAlias("alias");
		ballotImport.setTitle("title");
		ballotImport.setDescription("descr");
		final List<BallotImport> ballotImports = new ArrayList<BallotImport>();
		ballotImports.add(ballotImport);
		electionEventImport.setBallots(ballotImports);

		final String electionEventId = "1";

		final List<ResponseError> errors = new ArrayList<ResponseError>();

		final Map<String, String> ballotIdsAndExternalIdsRelations = new HashMap<String, String>();

		final Map<String, String> contestIdsAndExternalIdsRelations = new HashMap<String, String>();
		contestIdsAndExternalIdsRelations.put("extId1", "id1");

		final CreateBallotResponse createBallotResponse = new CreateBallotResponse();
		createBallotResponse.getErrors().add(ResponseError.createError("test", "test", "test"));

		final CreateUpdateBallotRequest createBallotRequest = new CreateUpdateBallotRequest();

		/* Expectations */
		Mockito.when(mockBallotDataImportTransformer.fromImportToBallotCreateRequest(ballotImport, electionEventId)).thenReturn(createBallotRequest);

		Mockito.when(mockBallotProxy.createBallot(createBallotRequest)).thenReturn(createBallotResponse);

		/* Execution */
		classUnderTest
				.doBallotsCreate(electionEventImport, electionEventId, ballotIdsAndExternalIdsRelations, contestIdsAndExternalIdsRelations, errors);

		/* Verification */
		Mockito.verify(mockBallotDataImportTransformer).fromImportToBallotCreateRequest(ballotImport, electionEventId);

		Mockito.verify(mockBallotProxy).createBallot(createBallotRequest);

		assertEquals(1, errors.size());
		assertEquals(0, ballotIdsAndExternalIdsRelations.size());
	}

	/**
	 * Test do ballot create with errors2.
	 */
	@Test
	public void testDoBallotCreateWithErrors2() {

		/* Preparation */
		final ElectionEventImport electionEventImport = new ElectionEventImport();

		final BallotImport ballotImport = new BallotImport();
		ballotImport.setEntityId("extId1");
		ballotImport.setAlias("alias");
		ballotImport.setTitle("title");
		ballotImport.setDescription("descr");
		final List<BallotImport> ballotImports = new ArrayList<BallotImport>();
		ballotImports.add(ballotImport);
		electionEventImport.setBallots(ballotImports);

		final String electionEventId = "1";

		final List<ResponseError> errors = new ArrayList<ResponseError>();

		final Map<String, String> ballotIdsAndExternalIdsRelations = new HashMap<String, String>();

		final Map<String, String> contestIdsAndExternalIdsRelations = new HashMap<String, String>();
		contestIdsAndExternalIdsRelations.put("extId1", "id1");

		final CreateBallotResponse createBallotResponse = new CreateBallotResponse();
		createBallotResponse.setId("id1");

		final CreateUpdateBallotRequest createBallotRequest = new CreateUpdateBallotRequest();

		final CreateUpdateBallotRequest updateBallotRequest = new CreateUpdateBallotRequest();

		final BallotListResource ballotListResource = new BallotListResource();
		ballotListResource.getErrors().add(ResponseError.createError("test", "test", "test"));

		/* Expectations */
		Mockito.when(mockBallotDataImportTransformer.fromImportToBallotCreateRequest(ballotImport, electionEventId)).thenReturn(createBallotRequest);

		Mockito.when(mockBallotProxy.createBallot(createBallotRequest)).thenReturn(createBallotResponse);

		Mockito.when(
						mockBallotDataImportTransformer.fromImportToBallotUpdateRequest(ballotImport, contestIdsAndExternalIdsRelations, electionEventId))
				.thenReturn(updateBallotRequest);

		Mockito.when(mockBallotProxy.updateBallots(updateBallotRequest, "id", "id1")).thenReturn(ballotListResource);

		/* Execution */
		classUnderTest
				.doBallotsCreate(electionEventImport, electionEventId, ballotIdsAndExternalIdsRelations, contestIdsAndExternalIdsRelations, errors);

		/* Verification */
		Mockito.verify(mockBallotDataImportTransformer).fromImportToBallotCreateRequest(ballotImport, electionEventId);

		Mockito.verify(mockBallotProxy).createBallot(createBallotRequest);

		Mockito.verify(mockBallotDataImportTransformer)
				.fromImportToBallotUpdateRequest(ballotImport, contestIdsAndExternalIdsRelations, electionEventId);

		Mockito.verify(mockBallotProxy).updateBallots(updateBallotRequest, "id", "id1");

		assertEquals(1, errors.size());
		assertEquals(1, ballotIdsAndExternalIdsRelations.size());
	}
}
