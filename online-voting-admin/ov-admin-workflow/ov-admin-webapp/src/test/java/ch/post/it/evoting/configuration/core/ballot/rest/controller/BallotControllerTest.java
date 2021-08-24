/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballot.rest.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.CreateBallotResponse;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.CreateUpdateBallotRequest;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.BallotListResource;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.BallotListResourceWithPagination;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.BallotResource;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.ExcludedBallots;
import ch.post.it.evoting.configuration.core.ballot.service.BallotLockProxy;
import ch.post.it.evoting.configuration.core.ballot.service.BallotProxy;
import ch.post.it.evoting.configuration.core.ballot.service.BallotRemoveProxy;
import ch.post.it.evoting.configuration.core.binding.service.BallotsAndContestsBindingProxyService;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.bean.HasBindingsResponse;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;

/**
 * The Class BallotControllerTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(BallotController.class)
public class BallotControllerTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final BallotController classUnderTest = new BallotController();

	/**
	 * The mock ballot proxy.
	 */
	@Mock
	private BallotProxy mockBallotProxy;

	/**
	 * The mocked ballots contests binding proxy service.
	 */
	@Mock
	private BallotsAndContestsBindingProxyService mockedBallotsContestsBindingProxyService;

	/**
	 * The mock ballot list resource with pagination.
	 */
	@Mock
	private BallotListResourceWithPagination mockBallotListResourceWithPagination;

	/**
	 * The mocked pagination info.
	 */
	@Mock
	private PaginationInfo mockedPaginationInfo;

	/**
	 * The mock ballot remove proxy.
	 */
	@Mock
	private BallotRemoveProxy mockBallotRemoveProxy;

	/**
	 * The mock ballot lock proxy.
	 */
	@Mock
	private BallotLockProxy mockBallotLockProxy;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test get ballots list happy path.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testGetBallotsListHappyPath() throws Exception {

		// Preparation
		String electionEventId = "1";
		String offset = "0";
		String orderDirections = "ASC";
		String orderFieldNames = "title";
		String size = "10";

		PaginationInfo paginationInfo = new PaginationInfo(offset, size, orderFieldNames, orderDirections);

		// Expectations
		PowerMockito.whenNew(PaginationInfo.class).withArguments(offset, size, orderFieldNames, orderDirections).thenReturn(paginationInfo);

		when(mockBallotProxy.getBallotsWithPagination(electionEventId, paginationInfo)).thenReturn(mockBallotListResourceWithPagination);

		// Execution
		ResponseEntity<BallotListResourceWithPagination> result = classUnderTest
				.getBallotList(electionEventId, offset, orderDirections, orderFieldNames, size);

		// Verifications
		PowerMockito.verifyNew(PaginationInfo.class).withArguments(offset, size, orderFieldNames, orderDirections);

		verify(mockBallotProxy).getBallotsWithPagination(electionEventId, paginationInfo);

		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test create ballot happy path.
	 */
	@Test
	public void testCreateBallotHappyPath() {
		// Preparation
		String electionEventId = "1";

		CreateUpdateBallotRequest requestData = new CreateUpdateBallotRequest();
		requestData.setTitle("Title 1");
		requestData.setAlias("Alias 1");
		requestData.setDescription("Description 1");

		CreateBallotResponse response = new CreateBallotResponse();
		response.setId("1");

		// Expectations
		when(mockBallotProxy.createBallot(requestData)).thenReturn(response);

		// Execution
		ResponseEntity<CreateBallotResponse> responseEntity = classUnderTest.createBallot(requestData, electionEventId);

		// Verifications
		assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
		assertEquals("1", responseEntity.getBody().getId());
	}

	/**
	 * Test create ballot with errors.
	 */
	@Test
	public void testCreateBallotWithErrors() {
		// Preparation
		List<ResponseError> errors = new ArrayList<ResponseError>();
		ResponseError error = new ResponseError();
		error.setCode("code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		CreateUpdateBallotRequest createUpdateBallotRequest = new CreateUpdateBallotRequest();
		createUpdateBallotRequest.setElectionEventId("1");

		CreateBallotResponse response = new CreateBallotResponse();
		response.setId("1");

		List<ResponseError> responseErrors = response.getErrors();

		for (ResponseError responseError : errors) {
			responseErrors.add(responseError);
		}

		// Expectations
		when(mockBallotProxy.createBallot(createUpdateBallotRequest)).thenReturn(response);

		// Execution
		ResponseEntity<CreateBallotResponse> responseEntity = classUnderTest.createBallot(createUpdateBallotRequest, "1");

		// Verifications
		assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
		assertEquals("code", responseEntity.getBody().getErrors().get(0).getCode());
		assertEquals("field", responseEntity.getBody().getErrors().get(0).getField());
		assertEquals("resource", responseEntity.getBody().getErrors().get(0).getResource());
		assertEquals("1", responseEntity.getBody().getId());
	}

	/**
	 * Test create ballot not found.
	 */
	@Test
	public void testCreateBallotNotFound() {
		// Preparation
		List<ResponseError> errors = new ArrayList<ResponseError>();
		ResponseError error = new ResponseError();
		error.setCode("system.code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		CreateUpdateBallotRequest createUpdateBallotRequest = new CreateUpdateBallotRequest();
		createUpdateBallotRequest.setElectionEventId("1");

		CreateBallotResponse response = new CreateBallotResponse();
		response.setId("1");

		List<ResponseError> responseErrors = response.getErrors();

		for (ResponseError responseError : errors) {
			responseErrors.add(responseError);
		}

		// Expectations
		when(mockBallotProxy.createBallot(createUpdateBallotRequest)).thenReturn(response);

		// Execution
		ResponseEntity<CreateBallotResponse> responseEntity = classUnderTest.createBallot(createUpdateBallotRequest, "1");

		// Verifications
		assertEquals("system.code", responseEntity.getBody().getErrors().get(0).getCode());
		assertEquals("field", responseEntity.getBody().getErrors().get(0).getField());
		assertEquals("resource", responseEntity.getBody().getErrors().get(0).getResource());
		assertEquals("1", responseEntity.getBody().getId());
		assertEquals(HttpStatus.NOT_FOUND, responseEntity.getStatusCode());
	}

	/**
	 * Test get ballots happy path.
	 */
	@Test
	public void testGetBallotsHappyPath() {
		/* Prepare Data */
		String electionEventId = "1";

		BallotListResource ballotListResource = new BallotListResource();
		ballotListResource.setElectionEventTitle("EE Title");

		/* Expectations */
		Mockito.when(mockBallotProxy.getBallots("id", "100", electionEventId)).thenReturn(ballotListResource);

		/* Execute */
		ResponseEntity<BallotListResource> result = classUnderTest.getBallots("id", "100", electionEventId);

		/* Verify */
		Mockito.verify(mockBallotProxy).getBallots("id", "100", electionEventId);

		/* Assertions */
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test get ballots happy with errors404.
	 */
	@Test
	public void testGetBallotsHappyWithErrors404() {
		/* Prepare Data */
		String electionEventId = "1";
		List<ResponseError> errors = new ArrayList<ResponseError>();
		ResponseError error = new ResponseError();
		error.setCode("system.code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		BallotListResource ballotListResource = new BallotListResource();

		List<ResponseError> responseErrors = ballotListResource.getErrors();

		for (ResponseError responseError : errors) {
			responseErrors.add(responseError);
		}

		/* Expectations */
		Mockito.when(mockBallotProxy.getBallots("id", "100", electionEventId)).thenReturn(ballotListResource);

		/* Execute */
		ResponseEntity<BallotListResource> result = classUnderTest.getBallots("id", "100", electionEventId);

		/* Verify */
		Mockito.verify(mockBallotProxy).getBallots("id", "100", electionEventId);

		/* Assertions */
		assertNotNull(result);
		assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
		assertEquals("system.code", result.getBody().getErrors().get(0).getCode());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
	}

	/**
	 * Test get ballots happy with errors400.
	 */
	@Test
	public void testGetBallotsHappyWithErrors400() {
		/* Prepare Data */
		String electionEventId = "1";
		List<ResponseError> errors = new ArrayList<ResponseError>();
		ResponseError error = new ResponseError();
		error.setCode("code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		BallotListResource ballotListResource = new BallotListResource();
		List<ResponseError> responseErrors = ballotListResource.getErrors();

		for (ResponseError responseError : errors) {
			responseErrors.add(responseError);
		}

		/* Expectations */
		Mockito.when(mockBallotProxy.getBallots("id", "100", electionEventId)).thenReturn(ballotListResource);

		/* Execute */
		ResponseEntity<BallotListResource> result = classUnderTest.getBallots("id", "100", electionEventId);

		/* Verify */
		Mockito.verify(mockBallotProxy).getBallots("id", "100", electionEventId);

		/* Assertions */
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
	}

	/**
	 * Test update ballots happy path1.
	 */
	@Test
	public void testUpdateBallotsHappyPath1() {

		/* Prepare Data */
		CreateUpdateBallotRequest request = new CreateUpdateBallotRequest();
		request.setTitle("title");
		request.setAlias("alias");
		request.setDescription("Description 1");

		BallotListResource ballotListResource = new BallotListResource();
		BallotResource ballotResource = new BallotResource();
		ballotResource.setAlias("alias");
		ballotResource.setTitle("title");
		ballotResource.setDescription("desc");
		ballotResource.setResourceId("100");
		ballotResource.setStatus("NEW");
		ballotListResource.getEntities().add(ballotResource);

		/* Expectations */
		Mockito.when(mockBallotProxy.updateBallots(request, "id", "100")).thenReturn(ballotListResource);

		/* Execute */
		ResponseEntity<BallotListResource> result = classUnderTest.updateBallots(request, "id", "100", "1");

		assertNotNull(result.getBody());
		assertEquals("alias", result.getBody().getEntities().get(0).getAlias());
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test update ballots errors404.
	 */
	@Test
	public void testUpdateBallotsErrors404() {

		/* Prepare Data */
		CreateUpdateBallotRequest request = new CreateUpdateBallotRequest();
		request.setTitle("title");
		request.setAlias("alias");
		request.setDescription("Description 1");
		List<ResponseError> errors = new ArrayList<ResponseError>();
		ResponseError error = new ResponseError();
		error.setCode("system.code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		BallotListResource ballotListResource = new BallotListResource();
		ballotListResource.getErrors().add(error);

		/* Expectations */
		Mockito.when(mockBallotProxy.updateBallots(request, "id", "100")).thenReturn(ballotListResource);

		/* Execute */
		ResponseEntity<BallotListResource> result = classUnderTest.updateBallots(request, "id", "100", "1");

		/* Verify */
		assertNotNull(result);
		assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
		assertEquals("system.code", result.getBody().getErrors().get(0).getCode());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
	}

	/**
	 * Test update ballots errors400.
	 */
	@Test
	public void testUpdateBallotsErrors400() {

		/* Prepare Data */
		CreateUpdateBallotRequest request = new CreateUpdateBallotRequest();
		request.setTitle("title");
		request.setAlias("alias");
		request.setDescription("Description 1");
		List<ResponseError> errors = new ArrayList<ResponseError>();
		ResponseError error = new ResponseError();
		error.setCode("code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		BallotListResource ballotListResource = new BallotListResource();
		ballotListResource.getErrors().add(error);

		/* Expectations */
		Mockito.when(mockBallotProxy.updateBallots(request, "id", "100")).thenReturn(ballotListResource);

		/* Execute */
		ResponseEntity<BallotListResource> result = classUnderTest.updateBallots(request, "id", "100", "1");

		/* Verify */
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
	}

	/**
	 * Test get ballot list not bound to contest.
	 */
	@Test
	public void testGetBallotListNotBoundToContest() {

		List<String> excludedBallotList = new ArrayList<String>();
		excludedBallotList.add("2");
		excludedBallotList.add("3");

		ExcludedBallots excludedBallots = new ExcludedBallots();
		excludedBallots.setExcludedBallotIds(excludedBallotList);

		// Preparation
		String electionEventId = "1";
		excludedBallots.setExcludedBallotIds(excludedBallotList);

		// Expectations
		when(mockedBallotsContestsBindingProxyService
				.getNotBoundBallotsWithPaginationForContest(Mockito.anyString(), Mockito.anyListOf(String.class), Mockito.any(PaginationInfo.class)))
				.thenReturn(mockBallotListResourceWithPagination);

		// Execution
		ResponseEntity<BallotListResourceWithPagination> result = classUnderTest.getBallotListNotBoundToContest(electionEventId, excludedBallots);

		// Verifications
		verify(mockedBallotsContestsBindingProxyService)
				.getNotBoundBallotsWithPaginationForContest(Mockito.anyString(), Mockito.anyListOf(String.class), Mockito.any(PaginationInfo.class));

		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test remove ballots happy path.
	 */
	@Test
	public void testRemoveBallotsHappyPath() {

		/* Prepare Data */
		String electionEventId = "1";
		EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		List<String> idsToRemove = new ArrayList<String>();
		idsToRemove.add("x");
		entitiesToRemove.setIdsToRemove(idsToRemove);

		RemoveEntitiesResponse removeBallotsResponse = new RemoveEntitiesResponse();
		removeBallotsResponse.setResourceType("Ballot");

		/* Expectations */
		Mockito.when(mockBallotRemoveProxy.removeBallots(electionEventId, entitiesToRemove)).thenReturn(removeBallotsResponse);

		/* Execution */
		ResponseEntity<RemoveEntitiesResponse> result = classUnderTest.removeBallots(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test remove ballots with errors.
	 */
	@Test
	public void testRemoveBallotsWithErrors() {

		/* Prepare Data */
		String electionEventId = "1";
		EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		List<String> idsToRemove = new ArrayList<String>();
		idsToRemove.add("x");
		entitiesToRemove.setIdsToRemove(idsToRemove);

		RemoveEntitiesResponse removeBallotsResponse = new RemoveEntitiesResponse();
		removeBallotsResponse.getErrors().add(ResponseError.createError("test", "test", "test"));

		/* Expectations */
		Mockito.when(mockBallotRemoveProxy.removeBallots(electionEventId, entitiesToRemove)).thenReturn(removeBallotsResponse);

		/* Execution */
		ResponseEntity<RemoveEntitiesResponse> result = classUnderTest.removeBallots(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
	}

	/**
	 * Test has bindings happy path.
	 */
	@Test
	public void testHasBindingsHappyPath() {

		/* Prepare Data */
		String electionEventId = "1";
		EntitiesToRemove entitiesToRemove = new EntitiesToRemove();

		HasBindingsResponse hasBindingsResponse = new HasBindingsResponse();
		hasBindingsResponse.setResourceType("Ballot");
		hasBindingsResponse.setHasBindings(true);

		/* Expectations */
		Mockito.when(mockBallotRemoveProxy.hasBindings(electionEventId, entitiesToRemove)).thenReturn(hasBindingsResponse);

		/* Execution */
		ResponseEntity<HasBindingsResponse> result = classUnderTest.hasBindings(electionEventId, entitiesToRemove);

		/* Verification */
		Mockito.verify(mockBallotRemoveProxy).hasBindings(electionEventId, entitiesToRemove);
		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("Ballot", result.getBody().getResourceType());
		assertEquals(true, result.getBody().getHasBindings());
		assertEquals(0, result.getBody().getErrors().size());
	}

	/**
	 * Test has bindings with errors.
	 */
	@Test
	public void testHasBindingsWithErrors() {

		/* Prepare Data */
		String electionEventId = "1";
		EntitiesToRemove entitiesToRemove = new EntitiesToRemove();

		HasBindingsResponse hasBindingsResponse = new HasBindingsResponse();
		hasBindingsResponse.setResourceType("Ballot");
		hasBindingsResponse.setHasBindings(false);
		hasBindingsResponse.getErrors().add(ResponseError.createError("resource", "field", "code"));

		/* Expectations */
		Mockito.when(mockBallotRemoveProxy.hasBindings(electionEventId, entitiesToRemove)).thenReturn(hasBindingsResponse);

		/* Execution */
		ResponseEntity<HasBindingsResponse> result = classUnderTest.hasBindings(electionEventId, entitiesToRemove);

		/* Verification */
		Mockito.verify(mockBallotRemoveProxy).hasBindings(electionEventId, entitiesToRemove);
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("Ballot", result.getBody().getResourceType());
		assertEquals(false, result.getBody().getHasBindings());
		assertEquals(1, result.getBody().getErrors().size());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
	}

	/**
	 * Test lock ballots happy path.
	 */
	@Test
	public void testLockBallotsHappyPath() {
		/* Prepare Data */
		String electionEventId = "1";
		EntitiesToLock entitiesToLock = new EntitiesToLock();

		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("Ballot");

		/* Expectations */
		Mockito.when(mockBallotLockProxy.lockBallots(electionEventId, entitiesToLock)).thenReturn(lockEntitiesResponse);

		/* Execution */
		ResponseEntity<LockEntitiesResponse> result = classUnderTest.lockBallots(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockBallotLockProxy).lockBallots(electionEventId, entitiesToLock);

		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("Ballot", result.getBody().getResourceType());
		assertEquals(0, result.getBody().getErrors().size());
	}

	/**
	 * Test lock ballot with errors.
	 */
	@Test
	public void testLockBallotsWithErrors() {
		/* Prepare Data */
		String electionEventId = "1";
		EntitiesToLock entitiesToLock = new EntitiesToLock();

		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("Ballot");
		lockEntitiesResponse.setNumberOfEntitiesNotFound(1);
		lockEntitiesResponse.getErrors().add(ResponseError.createError("resource", "field", "code"));

		/* Expectations */
		Mockito.when(mockBallotLockProxy.lockBallots(electionEventId, entitiesToLock)).thenReturn(lockEntitiesResponse);

		/* Execution */
		ResponseEntity<LockEntitiesResponse> result = classUnderTest.lockBallots(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockBallotLockProxy).lockBallots(electionEventId, entitiesToLock);

		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("Ballot", result.getBody().getResourceType());
		assertEquals(1, result.getBody().getNumberOfEntitiesNotFound());
		assertEquals(1, result.getBody().getErrors().size());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
	}

	/**
	 * Test remove all ballots happy path.
	 */
	@Test
	public void testRemoveAllBallotsHappyPath() {

		/* Prepare Data */
		String electionEventId = "1";
		RemoveEntitiesResponse removeBallotsResponse = new RemoveEntitiesResponse();
		removeBallotsResponse.setResourceType("Ballot");

		/* Expectations */
		Mockito.when(mockBallotRemoveProxy.removeAllBallots(electionEventId)).thenReturn(removeBallotsResponse);

		/* Execution */
		ResponseEntity<RemoveEntitiesResponse> result = classUnderTest.removeAllBallots(electionEventId);

		/* Verification */
		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test remove all ballots with errors.
	 */
	@Test
	public void testRemoveAllBallotsWithErrors() {

		/* Prepare Data */
		String electionEventId = "1";
		RemoveEntitiesResponse removeBallotsResponse = new RemoveEntitiesResponse();
		removeBallotsResponse.getErrors().add(ResponseError.createError("test", "test", "test"));

		/* Expectations */
		Mockito.when(mockBallotRemoveProxy.removeAllBallots(electionEventId)).thenReturn(removeBallotsResponse);

		/* Execution */
		ResponseEntity<RemoveEntitiesResponse> result = classUnderTest.removeAllBallots(electionEventId);

		/* Verification */
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
	}

	/**
	 * Test has bindings all happy path.
	 */
	@Test
	public void testHasBindingsAllHappyPath() {

		/* Prepare Data */
		String electionEventId = "1";

		HasBindingsResponse hasBindingsResponse = new HasBindingsResponse();
		hasBindingsResponse.setResourceType("Ballot");
		hasBindingsResponse.setHasBindings(true);

		/* Expectations */
		Mockito.when(mockBallotRemoveProxy.hasBindingsAll(electionEventId)).thenReturn(hasBindingsResponse);

		/* Execution */
		ResponseEntity<HasBindingsResponse> result = classUnderTest.hasBindingsAll(electionEventId);

		/* Verification */
		Mockito.verify(mockBallotRemoveProxy).hasBindingsAll(electionEventId);
		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("Ballot", result.getBody().getResourceType());
		assertEquals(true, result.getBody().getHasBindings());
		assertEquals(0, result.getBody().getErrors().size());
	}

	/**
	 * Test has bindings all with errors.
	 */
	@Test
	public void testHasBindingsAllWithErrors() {

		/* Prepare Data */
		String electionEventId = "1";

		HasBindingsResponse hasBindingsResponse = new HasBindingsResponse();
		hasBindingsResponse.setResourceType("Ballot");
		hasBindingsResponse.setHasBindings(false);
		hasBindingsResponse.getErrors().add(ResponseError.createError("resource", "field", "code"));

		/* Expectations */
		Mockito.when(mockBallotRemoveProxy.hasBindingsAll(electionEventId)).thenReturn(hasBindingsResponse);

		/* Execution */
		ResponseEntity<HasBindingsResponse> result = classUnderTest.hasBindingsAll(electionEventId);

		/* Verification */
		Mockito.verify(mockBallotRemoveProxy).hasBindingsAll(electionEventId);
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("Ballot", result.getBody().getResourceType());
		assertEquals(false, result.getBody().getHasBindings());
		assertEquals(1, result.getBody().getErrors().size());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
	}

	/**
	 * Test lock all ballots happy path.
	 */
	@Test
	public void testLockAllBallotsHappyPath() {

		/* Prepare Data */
		String electionEventId = "1";

		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("Ballot");

		/* Expectations */
		Mockito.when(mockBallotLockProxy.lockAllBallots(electionEventId)).thenReturn(lockEntitiesResponse);

		/* Execution */
		ResponseEntity<LockEntitiesResponse> result = classUnderTest.lockAllBallots(electionEventId);

		/* Verification */
		Mockito.verify(mockBallotLockProxy).lockAllBallots(electionEventId);

		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("Ballot", result.getBody().getResourceType());
		assertEquals(0, result.getBody().getErrors().size());
	}

	/**
	 * Test lock all ballot with errors.
	 */
	@Test
	public void testLockAllBallotsWithErrors() {

		/* Prepare Data */
		String electionEventId = "1";

		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("Ballot");
		lockEntitiesResponse.setNumberOfEntitiesNotFound(1);
		lockEntitiesResponse.getErrors().add(ResponseError.createError("resource", "field", "code"));

		/* Expectations */
		Mockito.when(mockBallotLockProxy.lockAllBallots(electionEventId)).thenReturn(lockEntitiesResponse);

		/* Execution */
		ResponseEntity<LockEntitiesResponse> result = classUnderTest.lockAllBallots(electionEventId);

		/* Verification */
		Mockito.verify(mockBallotLockProxy).lockAllBallots(electionEventId);

		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("Ballot", result.getBody().getResourceType());
		assertEquals(1, result.getBody().getNumberOfEntitiesNotFound());
		assertEquals(1, result.getBody().getErrors().size());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
	}

}
