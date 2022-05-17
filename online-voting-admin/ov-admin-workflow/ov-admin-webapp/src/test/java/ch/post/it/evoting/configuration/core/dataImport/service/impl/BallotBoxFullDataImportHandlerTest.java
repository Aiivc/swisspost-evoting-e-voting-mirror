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

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.CreateBallotBoxResponse;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.CreateUpdateBallotBoxRequest;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxListResource;
import ch.post.it.evoting.configuration.core.ballotBox.service.BallotBoxProxy;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.BallotBoxImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectionEventImport;

/**
 * The Class BallotBoxFullDataImportHandlerTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class BallotBoxFullDataImportHandlerTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final BallotBoxFullDataImportHandler classUnderTest = new BallotBoxFullDataImportHandler();

	/**
	 * The mock ballot box data import transformer.
	 */
	@Mock
	private BallotBoxDataImportTransformer mockBallotBoxDataImportTransformer;

	/**
	 * The mock ballot box proxy.
	 */
	@Mock
	private BallotBoxProxy mockBallotBoxProxy;

	/**
	 * Test do ballot box create no ballox boxes.
	 */
	@Test
	public void testDoBallotBoxCreateNoBalloxBoxes() {

		/* Preparation */
		final ElectionEventImport electionEventImport = new ElectionEventImport();

		final String electionEventId = "1";

		final Map<String, String> ballotBoxIdsAndExternalIdsRelations = new HashMap<String, String>();
		final Map<String, String> ballotIdsAndExternalIdsRelations = new HashMap<String, String>();
		ballotIdsAndExternalIdsRelations.put("extId1", "id1");
		final Map<String, String> electoralAuthoritiesIdsAndExternalIdsRelations = new HashMap<String, String>();
		electoralAuthoritiesIdsAndExternalIdsRelations.put("extId1", "id1");

		final List<ResponseError> errors = new ArrayList<ResponseError>();

		/* Execution */
		classUnderTest.doBallotBoxCreate(electionEventImport, electionEventId, ballotBoxIdsAndExternalIdsRelations, ballotIdsAndExternalIdsRelations,
				electoralAuthoritiesIdsAndExternalIdsRelations, errors);

		/* Verification */
		assertEquals(0, errors.size());
	}

	/**
	 * Test do ballot box create happy path.
	 */
	@Test
	public void testDoBallotBoxCreateHappyPath() {

		/* Preparation */
		final ElectionEventImport electionEventImport = new ElectionEventImport();

		final BallotBoxImport ballotBoxImport = new BallotBoxImport();
		final List<BallotBoxImport> ballotBoxImports = new ArrayList<BallotBoxImport>();
		ballotBoxImports.add(ballotBoxImport);
		electionEventImport.setBallotBoxes(ballotBoxImports);

		final String electionEventId = "1";

		final Map<String, String> ballotBoxIdsAndExternalIdsRelations = new HashMap<String, String>();
		final Map<String, String> ballotIdsAndExternalIdsRelations = new HashMap<String, String>();
		ballotIdsAndExternalIdsRelations.put("extId1", "id1");
		final Map<String, String> electoralAuthoritiesIdsAndExternalIdsRelations = new HashMap<String, String>();
		electoralAuthoritiesIdsAndExternalIdsRelations.put("extId1", "id1");

		final List<ResponseError> errors = new ArrayList<ResponseError>();

		final CreateUpdateBallotBoxRequest createBallotBoxRequest = new CreateUpdateBallotBoxRequest();

		final CreateBallotBoxResponse createBallotBoxResponse = new CreateBallotBoxResponse();
		createBallotBoxResponse.setId("id1");

		final CreateUpdateBallotBoxRequest updateBallotBoxRequest = new CreateUpdateBallotBoxRequest();

		final BallotBoxListResource ballotBoxListResource = new BallotBoxListResource();

		/* Expectations */
		Mockito.when(mockBallotBoxDataImportTransformer.fromImportToBallotBoxCreateRequest(ballotBoxImport, electionEventId))
				.thenReturn(createBallotBoxRequest);

		Mockito.when(mockBallotBoxProxy.createBallotBox(createBallotBoxRequest)).thenReturn(createBallotBoxResponse);

		Mockito.when(mockBallotBoxDataImportTransformer
				.fromImportToBallotBoxUpdateRequest(ballotBoxImport, ballotIdsAndExternalIdsRelations, electoralAuthoritiesIdsAndExternalIdsRelations,
						electionEventId)).thenReturn(updateBallotBoxRequest);

		Mockito.when(mockBallotBoxProxy.updateBallotBoxes(updateBallotBoxRequest, "id", createBallotBoxResponse.getId(), electionEventId))
				.thenReturn(ballotBoxListResource);

		/* Execution */
		classUnderTest.doBallotBoxCreate(electionEventImport, electionEventId, ballotBoxIdsAndExternalIdsRelations, ballotIdsAndExternalIdsRelations,
				electoralAuthoritiesIdsAndExternalIdsRelations, errors);

		/* Verification */
		Mockito.verify(mockBallotBoxDataImportTransformer).fromImportToBallotBoxCreateRequest(ballotBoxImport, electionEventId);

		Mockito.verify(mockBallotBoxProxy).createBallotBox(createBallotBoxRequest);

		Mockito.verify(mockBallotBoxDataImportTransformer)
				.fromImportToBallotBoxUpdateRequest(ballotBoxImport, ballotIdsAndExternalIdsRelations, electoralAuthoritiesIdsAndExternalIdsRelations,
						electionEventId);

		Mockito.verify(mockBallotBoxProxy).updateBallotBoxes(updateBallotBoxRequest, "id", createBallotBoxResponse.getId(), electionEventId);

		assertEquals(0, errors.size());
		assertEquals(1, ballotBoxIdsAndExternalIdsRelations.size());
	}

	/**
	 * Test do ballot box create error1.
	 */
	@Test
	public void testDoBallotBoxCreateError1() {

		/* Preparation */
		final ElectionEventImport electionEventImport = new ElectionEventImport();

		final BallotBoxImport ballotBoxImport = new BallotBoxImport();
		final List<BallotBoxImport> ballotBoxImports = new ArrayList<BallotBoxImport>();
		ballotBoxImports.add(ballotBoxImport);
		electionEventImport.setBallotBoxes(ballotBoxImports);

		final String electionEventId = "1";

		final Map<String, String> ballotBoxIdsAndExternalIdsRelations = new HashMap<String, String>();
		final Map<String, String> ballotIdsAndExternalIdsRelations = new HashMap<String, String>();
		ballotIdsAndExternalIdsRelations.put("extId1", "id1");
		final Map<String, String> electoralAuthoritiesIdsAndExternalIdsRelations = new HashMap<String, String>();
		electoralAuthoritiesIdsAndExternalIdsRelations.put("extId1", "id1");

		final List<ResponseError> errors = new ArrayList<ResponseError>();

		final CreateUpdateBallotBoxRequest createBallotBoxRequest = new CreateUpdateBallotBoxRequest();

		final CreateBallotBoxResponse createBallotBoxResponse = new CreateBallotBoxResponse();
		createBallotBoxResponse.getErrors().add(ResponseError.createError("test", "test", "test"));

		/* Expectations */
		Mockito.when(mockBallotBoxDataImportTransformer.fromImportToBallotBoxCreateRequest(ballotBoxImport, electionEventId))
				.thenReturn(createBallotBoxRequest);

		Mockito.when(mockBallotBoxProxy.createBallotBox(createBallotBoxRequest)).thenReturn(createBallotBoxResponse);

		/* Execution */
		classUnderTest.doBallotBoxCreate(electionEventImport, electionEventId, ballotBoxIdsAndExternalIdsRelations, ballotIdsAndExternalIdsRelations,
				electoralAuthoritiesIdsAndExternalIdsRelations, errors);

		/* Verification */
		Mockito.verify(mockBallotBoxDataImportTransformer).fromImportToBallotBoxCreateRequest(ballotBoxImport, electionEventId);

		Mockito.verify(mockBallotBoxProxy).createBallotBox(createBallotBoxRequest);

		assertEquals(1, errors.size());
		assertEquals(0, ballotBoxIdsAndExternalIdsRelations.size());
	}

	/**
	 * Test do ballot box create error2.
	 */
	@Test
	public void testDoBallotBoxCreateError2() {

		/* Preparation */
		final ElectionEventImport electionEventImport = new ElectionEventImport();

		final BallotBoxImport ballotBoxImport = new BallotBoxImport();
		final List<BallotBoxImport> ballotBoxImports = new ArrayList<BallotBoxImport>();
		ballotBoxImports.add(ballotBoxImport);
		electionEventImport.setBallotBoxes(ballotBoxImports);

		final String electionEventId = "1";

		final Map<String, String> ballotBoxIdsAndExternalIdsRelations = new HashMap<String, String>();
		final Map<String, String> ballotIdsAndExternalIdsRelations = new HashMap<String, String>();
		ballotIdsAndExternalIdsRelations.put("extId1", "id1");
		final Map<String, String> electoralAuthoritiesIdsAndExternalIdsRelations = new HashMap<String, String>();
		electoralAuthoritiesIdsAndExternalIdsRelations.put("extId1", "id1");

		final List<ResponseError> errors = new ArrayList<ResponseError>();

		final CreateUpdateBallotBoxRequest createBallotBoxRequest = new CreateUpdateBallotBoxRequest();

		final CreateBallotBoxResponse createBallotBoxResponse = new CreateBallotBoxResponse();
		createBallotBoxResponse.setId("id1");

		final CreateUpdateBallotBoxRequest updateBallotBoxRequest = new CreateUpdateBallotBoxRequest();

		final BallotBoxListResource ballotBoxListResource = new BallotBoxListResource();
		ballotBoxListResource.getErrors().add(ResponseError.createError("test", "test", "test"));

		/* Expectations */
		Mockito.when(mockBallotBoxDataImportTransformer.fromImportToBallotBoxCreateRequest(ballotBoxImport, electionEventId))
				.thenReturn(createBallotBoxRequest);

		Mockito.when(mockBallotBoxProxy.createBallotBox(createBallotBoxRequest)).thenReturn(createBallotBoxResponse);

		Mockito.when(mockBallotBoxDataImportTransformer
				.fromImportToBallotBoxUpdateRequest(ballotBoxImport, ballotIdsAndExternalIdsRelations, electoralAuthoritiesIdsAndExternalIdsRelations,
						electionEventId)).thenReturn(updateBallotBoxRequest);

		Mockito.when(mockBallotBoxProxy.updateBallotBoxes(updateBallotBoxRequest, "id", createBallotBoxResponse.getId(), electionEventId))
				.thenReturn(ballotBoxListResource);

		/* Execution */
		classUnderTest.doBallotBoxCreate(electionEventImport, electionEventId, ballotBoxIdsAndExternalIdsRelations, ballotIdsAndExternalIdsRelations,
				electoralAuthoritiesIdsAndExternalIdsRelations, errors);

		/* Verification */
		Mockito.verify(mockBallotBoxDataImportTransformer).fromImportToBallotBoxCreateRequest(ballotBoxImport, electionEventId);

		Mockito.verify(mockBallotBoxProxy).createBallotBox(createBallotBoxRequest);

		Mockito.verify(mockBallotBoxDataImportTransformer)
				.fromImportToBallotBoxUpdateRequest(ballotBoxImport, ballotIdsAndExternalIdsRelations, electoralAuthoritiesIdsAndExternalIdsRelations,
						electionEventId);

		Mockito.verify(mockBallotBoxProxy).updateBallotBoxes(updateBallotBoxRequest, "id", createBallotBoxResponse.getId(), electionEventId);

		assertEquals(1, errors.size());
		assertEquals(1, ballotBoxIdsAndExternalIdsRelations.size());
	}
}
