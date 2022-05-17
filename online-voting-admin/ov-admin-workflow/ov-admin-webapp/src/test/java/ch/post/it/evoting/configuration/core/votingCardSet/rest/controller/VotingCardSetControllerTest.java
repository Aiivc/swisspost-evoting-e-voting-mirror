/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCardSet.rest.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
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
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.CreateUpdateVotingCardSetRequest;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.CreateVotingCardSetResponse;
import ch.post.it.evoting.configuration.core.binding.service.VotingCardSetsAndBallotBoxesBindingProxyService;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.votingCardSet.rest.resource.VotingCardSetListResource;
import ch.post.it.evoting.configuration.core.votingCardSet.rest.resource.VotingCardSetListResourceWithPagination;
import ch.post.it.evoting.configuration.core.votingCardSet.rest.resource.VotingCardSetResource;
import ch.post.it.evoting.configuration.core.votingCardSet.service.VotingCardSetLockProxy;
import ch.post.it.evoting.configuration.core.votingCardSet.service.VotingCardSetProxy;
import ch.post.it.evoting.configuration.core.votingCardSet.service.VotingCardSetRemoveProxy;
import ch.post.it.evoting.configuration.core.votingCardSet.service.impl.ExcludedVotingCardSets;

/**
 * The Class VotingCardSetControllerTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class VotingCardSetControllerTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final VotingCardSetController classUnderTest = new VotingCardSetController();

	/**
	 * The mock votingCardSet proxy.
	 */
	@Mock
	private VotingCardSetProxy mockVotingCardSetProxy;

	/**
	 * The mock votingCardSet list resource with pagination.
	 */
	@Mock
	private VotingCardSetListResourceWithPagination mockVotingCardSetListResourceWithPagination;

	/**
	 * The mock voting card sets ballot boxes binding proxy service.
	 */
	@Mock
	private VotingCardSetsAndBallotBoxesBindingProxyService mockVotingCardSetsAndBallotBoxesBindingProxyService;

	/**
	 * The mock voting card set remove proxy service.
	 */
	@Mock
	private VotingCardSetRemoveProxy mockVotingCardSetRemoveProxyService;

	/**
	 * The mock voting card set lock proxy.
	 */
	@Mock
	private VotingCardSetLockProxy mockVotingCardSetLockProxy;

	/**
	 * Test get votingCardSets list happy path.
	 */
	@Test
	public void testGetVotingCardSetsListHappyPath() {

		// Preparation
		String electionEventId = "1";
		String offset = "0";
		String orderDirections = "ASC";
		String orderFieldNames = "title";
		String size = "10";

		// Expectations
		when(mockVotingCardSetProxy.getVotingCardSetsWithPagination(Mockito.anyString(), Mockito.any(PaginationInfo.class)))
				.thenReturn(mockVotingCardSetListResourceWithPagination);

		// Execution
		ResponseEntity<VotingCardSetListResourceWithPagination> result = classUnderTest
				.getVotingCardSetList(electionEventId, offset, orderDirections, orderFieldNames, size);

		// Verifications
		verify(mockVotingCardSetProxy).getVotingCardSetsWithPagination(Mockito.anyString(), Mockito.any(PaginationInfo.class));

		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test create voting card set happy path.
	 */
	@Test
	public void testCreateVotingCardSetHappyPath() {

		// Preparation
		String electionEventId = "1";

		CreateUpdateVotingCardSetRequest requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setTitle("Title 1");
		requestData.setAlias("Alias 1");
		requestData.setDescription("Description 1");
		requestData.setElectionEventId(electionEventId);

		CreateVotingCardSetResponse response = new CreateVotingCardSetResponse();
		response.setId("1");

		// Expectations
		when(mockVotingCardSetProxy.createVotingCardSet(requestData)).thenReturn(response);

		// Execution
		ResponseEntity<CreateVotingCardSetResponse> responseEntity = classUnderTest.createVotingCardSet(requestData, electionEventId);

		// Verifications
		assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
		assertEquals("1", responseEntity.getBody().getId());
	}

	/**
	 * Test create voting card set with errors.
	 */
	@Test
	public void testCreateVotingCardSetWithErrors() {

		// Preparation
		String electionEventId = "1";

		CreateUpdateVotingCardSetRequest requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setTitle("Title 1");
		requestData.setAlias("Alias 1");
		requestData.setDescription("Description 1");
		requestData.setElectionEventId(electionEventId);

		List<ResponseError> errors = new ArrayList<ResponseError>();
		ResponseError error = new ResponseError();
		error.setCode("code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		CreateVotingCardSetResponse response = new CreateVotingCardSetResponse();
		response.setId("1");

		List<ResponseError> responseErrors = response.getErrors();

		for (ResponseError responseError : errors) {
			responseErrors.add(responseError);
		}

		// Expectations
		when(mockVotingCardSetProxy.createVotingCardSet(any(CreateUpdateVotingCardSetRequest.class))).thenReturn(response);

		// Execution
		ResponseEntity<CreateVotingCardSetResponse> responseEntity = classUnderTest.createVotingCardSet(requestData, electionEventId);

		// Verifications
		assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
		assertEquals("code", responseEntity.getBody().getErrors().get(0).getCode());
		assertEquals("field", responseEntity.getBody().getErrors().get(0).getField());
		assertEquals("resource", responseEntity.getBody().getErrors().get(0).getResource());
		assertEquals("1", responseEntity.getBody().getId());
	}

	/**
	 * Test create voting card set not found.
	 */
	@Test
	public void testCreateVotingCardSetNotFound() {

		// Preparation
		String electionEventId = "1";

		CreateUpdateVotingCardSetRequest requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setTitle("Title 1");
		requestData.setAlias("Alias 1");
		requestData.setDescription("Description 1");
		requestData.setElectionEventId(electionEventId);

		List<ResponseError> errors = new ArrayList<ResponseError>();
		ResponseError error = new ResponseError();
		error.setCode("system.code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		CreateVotingCardSetResponse response = new CreateVotingCardSetResponse();
		response.setId("1");

		List<ResponseError> responseErrors = response.getErrors();

		for (ResponseError responseError : errors) {
			responseErrors.add(responseError);
		}

		// Expectations
		when(mockVotingCardSetProxy.createVotingCardSet(any(CreateUpdateVotingCardSetRequest.class))).thenReturn(response);

		// Execution
		ResponseEntity<CreateVotingCardSetResponse> responseEntity = classUnderTest.createVotingCardSet(requestData, electionEventId);

		// Verifications
		assertEquals("system.code", responseEntity.getBody().getErrors().get(0).getCode());
		assertEquals("field", responseEntity.getBody().getErrors().get(0).getField());
		assertEquals("resource", responseEntity.getBody().getErrors().get(0).getResource());
		assertEquals("1", responseEntity.getBody().getId());
		assertEquals(HttpStatus.NOT_FOUND, responseEntity.getStatusCode());
	}

	/**
	 * Test get ballotes happy path.
	 */
	@Test
	public void testGetBallotesHappyPath() {
		/* Prepare Data */
		String electionEventId = "1";

		VotingCardSetListResource votingCardSetListResource = new VotingCardSetListResource();
		votingCardSetListResource.setElectionEventTitle("EE Title");

		/* Expectations */
		Mockito.when(mockVotingCardSetProxy.getVotingCardSets("id", "100", electionEventId)).thenReturn(votingCardSetListResource);

		/* Execute */
		ResponseEntity<VotingCardSetListResource> result = classUnderTest.getVotingCardSets("id", "100", electionEventId);

		/* Verify */
		Mockito.verify(mockVotingCardSetProxy).getVotingCardSets("id", "100", electionEventId);

		/* Assertions */
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test get voting card sets happy with errors404.
	 */
	@Test
	public void testGetVotingCardSetsHappyWithErrors404() {
		/* Prepare Data */
		String electionEventId = "1";
		List<ResponseError> errors = new ArrayList<ResponseError>();
		ResponseError error = new ResponseError();
		error.setCode("system.code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		VotingCardSetListResource votingCardSetListResource = new VotingCardSetListResource();

		List<ResponseError> responseErrors = votingCardSetListResource.getErrors();

		for (ResponseError responseError : errors) {
			responseErrors.add(responseError);
		}

		/* Expectations */
		Mockito.when(mockVotingCardSetProxy.getVotingCardSets("id", "100", electionEventId)).thenReturn(votingCardSetListResource);

		/* Execute */
		ResponseEntity<VotingCardSetListResource> result = classUnderTest.getVotingCardSets("id", "100", electionEventId);

		/* Verify */
		Mockito.verify(mockVotingCardSetProxy).getVotingCardSets("id", "100", electionEventId);

		/* Assertions */
		assertNotNull(result);
		assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
		assertEquals("system.code", result.getBody().getErrors().get(0).getCode());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
	}

	/**
	 * Test get voting card sets happy with errors400.
	 */
	@Test
	public void testGetVotingCardSetsHappyWithErrors400() {
		/* Prepare Data */
		String electionEventId = "1";
		List<ResponseError> errors = new ArrayList<ResponseError>();
		ResponseError error = new ResponseError();
		error.setCode("code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		VotingCardSetListResource votingCardSetListResource = new VotingCardSetListResource();
		List<ResponseError> responseErrors = votingCardSetListResource.getErrors();

		for (ResponseError responseError : errors) {
			responseErrors.add(responseError);
		}

		/* Expectations */
		Mockito.when(mockVotingCardSetProxy.getVotingCardSets("id", "100", electionEventId)).thenReturn(votingCardSetListResource);

		/* Execute */
		ResponseEntity<VotingCardSetListResource> result = classUnderTest.getVotingCardSets("id", "100", electionEventId);

		/* Verify */
		Mockito.verify(mockVotingCardSetProxy).getVotingCardSets("id", "100", electionEventId);

		/* Assertions */
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
	}

	/**
	 * Test update voting card sets happy path1.
	 */
	@Test
	public void testUpdateVotingCardSetsHappyPath1() {

		/* Prepare Data */
		CreateUpdateVotingCardSetRequest request = new CreateUpdateVotingCardSetRequest();
		request.setTitle("title");
		request.setAlias("alias");
		request.setDescription("Description 1");

		VotingCardSetListResource VotingCardSetListResource = new VotingCardSetListResource();
		VotingCardSetResource VotingCardSetResource = new VotingCardSetResource();
		VotingCardSetResource.setAlias("alias");
		VotingCardSetResource.setTitle("title");
		VotingCardSetResource.setDescription("desc");
		VotingCardSetResource.setResourceId("100");
		VotingCardSetResource.setStatus("NEW");
		VotingCardSetListResource.getEntities().add(VotingCardSetResource);

		/* Expectations */
		Mockito.when(mockVotingCardSetProxy.updateVotingCardSets(request, "id", "1", "100")).thenReturn(VotingCardSetListResource);

		/* Execute */
		ResponseEntity<VotingCardSetListResource> result = classUnderTest.updateVotingCardSets(request, "id", "1", "100");

		assertNotNull(result.getBody());
		assertEquals("alias", result.getBody().getEntities().get(0).getAlias());
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test update voting card sets errors404.
	 */
	@Test
	public void testUpdateVotingCardSetsErrors404() {

		/* Prepare Data */
		CreateUpdateVotingCardSetRequest request = new CreateUpdateVotingCardSetRequest();
		request.setTitle("title");
		request.setAlias("alias");
		request.setDescription("Description 1");
		List<ResponseError> errors = new ArrayList<ResponseError>();
		ResponseError error = new ResponseError();
		error.setCode("system.code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		VotingCardSetListResource VotingCardSetListResource = new VotingCardSetListResource();
		VotingCardSetListResource.getErrors().add(error);

		/* Expectations */
		Mockito.when(mockVotingCardSetProxy.updateVotingCardSets(request, "id", "1", "100")).thenReturn(VotingCardSetListResource);

		/* Execute */
		ResponseEntity<VotingCardSetListResource> result = classUnderTest.updateVotingCardSets(request, "id", "1", "100");

		/* Verify */
		assertNotNull(result);
		assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
		assertEquals("system.code", result.getBody().getErrors().get(0).getCode());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
	}

	/**
	 * Test update voting card sets errors400.
	 */
	@Test
	public void testUpdateVotingCardSetsErrors400() {

		/* Prepare Data */
		CreateUpdateVotingCardSetRequest request = new CreateUpdateVotingCardSetRequest();
		request.setTitle("title");
		request.setAlias("alias");
		request.setDescription("Description 1");
		List<ResponseError> errors = new ArrayList<ResponseError>();
		ResponseError error = new ResponseError();
		error.setCode("code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		VotingCardSetListResource VotingCardSetListResource = new VotingCardSetListResource();
		VotingCardSetListResource.getErrors().add(error);

		/* Expectations */
		Mockito.when(mockVotingCardSetProxy.updateVotingCardSets(request, "id", "1", "100")).thenReturn(VotingCardSetListResource);

		/* Execute */
		ResponseEntity<VotingCardSetListResource> result = classUnderTest.updateVotingCardSets(request, "id", "1", "100");

		/* Verify */
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
	}

	/**
	 * Test get voting card set list not bound to ballot box happy path.
	 */
	@Test
	public void testGetVotingCardSetListNotBoundToBallotBoxHappyPath() {

		/* Prepare Data */
		String ballotBoxId = "1";
		VotingCardSetResource votingCardSetResource = new VotingCardSetResource();
		votingCardSetResource.setResourceId("2");
		ExcludedVotingCardSets excludedVotingCardSets = new ExcludedVotingCardSets();
		excludedVotingCardSets.getExcludedVotingCardSetIds().add("2");
		VotingCardSetListResourceWithPagination votingCardSetListResourceWithPagination = new VotingCardSetListResourceWithPagination();
		votingCardSetListResourceWithPagination.setElectionEventTitle("Title");
		votingCardSetListResourceWithPagination.setResourceType("VotingCardSet");
		votingCardSetListResourceWithPagination.getEntities().add(votingCardSetResource);

		/* Expectations */
		Mockito.when(mockVotingCardSetsAndBallotBoxesBindingProxyService
				.getNotBoundVotingCardSetsForBallotBox(Mockito.anyString(), Mockito.anyList(), Mockito.any()))
				.thenReturn(votingCardSetListResourceWithPagination);

		/* Execute */
		ResponseEntity<VotingCardSetListResourceWithPagination> result = classUnderTest
				.getVotingCardSetListNotBoundToBallotBox(ballotBoxId, excludedVotingCardSets);

		/* Assertions */
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("Title", result.getBody().getElectionEventTitle());
		assertEquals("VotingCardSet", result.getBody().getResourceType());
	}

	/**
	 * Test remove voting card sets happy path.
	 */
	@Test
	public void testRemoveVotingCardSetsHappyPath() {

		/* Prepare Data */
		String electionEventId = "1";
		EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		List<String> idsToRemove = new ArrayList<String>();
		idsToRemove.add("x");
		entitiesToRemove.setIdsToRemove(idsToRemove);

		RemoveEntitiesResponse removeVotingCardSetsResponse = new RemoveEntitiesResponse();
		removeVotingCardSetsResponse.setResourceType("VotingCardSet");

		/* Expectations */
		Mockito.when(mockVotingCardSetRemoveProxyService.removeVotingCardSets(electionEventId, entitiesToRemove))
				.thenReturn(removeVotingCardSetsResponse);

		/* Execution */
		ResponseEntity<RemoveEntitiesResponse> result = classUnderTest.removeVotingCardSets(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test remove voting card sets with errors.
	 */
	@Test
	public void testRemoveVotingCardSetsWithErrors() {

		/* Prepare Data */
		String electionEventId = "1";
		EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		List<String> idsToRemove = new ArrayList<String>();
		idsToRemove.add("x");
		entitiesToRemove.setIdsToRemove(idsToRemove);

		RemoveEntitiesResponse removeVotingCardSetsResponse = new RemoveEntitiesResponse();
		removeVotingCardSetsResponse.getErrors().add(ResponseError.createError("test", "test", "test"));

		/* Expectations */
		Mockito.when(mockVotingCardSetRemoveProxyService.removeVotingCardSets(electionEventId, entitiesToRemove))
				.thenReturn(removeVotingCardSetsResponse);

		/* Execution */
		ResponseEntity<RemoveEntitiesResponse> result = classUnderTest.removeVotingCardSets(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
	}

	/**
	 * Test lock voting card sets happy path.
	 */
	@Test
	public void testLockVotingCardSetsHappyPath() {
		/* Prepare Data */
		String electionEventId = "1";
		EntitiesToLock entitiesToLock = new EntitiesToLock();

		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("VotingCardSet");

		/* Expectations */
		Mockito.when(mockVotingCardSetLockProxy.lockVotingCardSets(electionEventId, entitiesToLock)).thenReturn(lockEntitiesResponse);

		/* Execution */
		ResponseEntity<LockEntitiesResponse> result = classUnderTest.lockVotingCardSets(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockVotingCardSetLockProxy).lockVotingCardSets(electionEventId, entitiesToLock);

		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("VotingCardSet", result.getBody().getResourceType());
		assertEquals(0, result.getBody().getErrors().size());
	}

	/**
	 * Test lock ballot boxes with errors.
	 */
	@Test
	public void testLockVotingCardSetsWithErrors() {
		/* Prepare Data */
		String electionEventId = "1";
		EntitiesToLock entitiesToLock = new EntitiesToLock();

		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("VotingCardSet");
		lockEntitiesResponse.setNumberOfEntitiesNotFound(1);
		lockEntitiesResponse.getErrors().add(ResponseError.createError("resource", "field", "code"));

		/* Expectations */
		Mockito.when(mockVotingCardSetLockProxy.lockVotingCardSets(electionEventId, entitiesToLock)).thenReturn(lockEntitiesResponse);

		/* Execution */
		ResponseEntity<LockEntitiesResponse> result = classUnderTest.lockVotingCardSets(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockVotingCardSetLockProxy).lockVotingCardSets(electionEventId, entitiesToLock);

		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("VotingCardSet", result.getBody().getResourceType());
		assertEquals(1, result.getBody().getNumberOfEntitiesNotFound());
		assertEquals(1, result.getBody().getErrors().size());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
	}

	/**
	 * Test remove all voting card sets happy path.
	 */
	@Test
	public void testRemoveAllVotingCardSetsHappyPath() {

		/* Prepare Data */
		String electionEventId = "1";
		RemoveEntitiesResponse removeVotingCardSetsResponse = new RemoveEntitiesResponse();
		removeVotingCardSetsResponse.setResourceType("VotingCardSet");

		/* Expectations */
		Mockito.when(mockVotingCardSetRemoveProxyService.removeAllVotingCardSets(electionEventId)).thenReturn(removeVotingCardSetsResponse);

		/* Execution */
		ResponseEntity<RemoveEntitiesResponse> result = classUnderTest.removeAllVotingCardSets(electionEventId);

		/* Verification */
		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test remove all voting card sets with errors.
	 */
	@Test
	public void testRemoveAllVotingCardSetsWithErrors() {

		/* Prepare Data */
		String electionEventId = "1";
		RemoveEntitiesResponse removeVotingCardSetsResponse = new RemoveEntitiesResponse();
		removeVotingCardSetsResponse.getErrors().add(ResponseError.createError("test", "test", "test"));

		/* Expectations */
		Mockito.when(mockVotingCardSetRemoveProxyService.removeAllVotingCardSets(electionEventId)).thenReturn(removeVotingCardSetsResponse);

		/* Execution */
		ResponseEntity<RemoveEntitiesResponse> result = classUnderTest.removeAllVotingCardSets(electionEventId);

		/* Verification */
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
	}

	/**
	 * Test lock all voting card sets happy path.
	 */
	@Test
	public void testLockAllVotingCardSetsHappyPath() {

		/* Prepare Data */
		String electionEventId = "1";

		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("VotingCardSet");

		/* Expectations */
		Mockito.when(mockVotingCardSetLockProxy.lockAllVotingCardSets(electionEventId)).thenReturn(lockEntitiesResponse);

		/* Execution */
		ResponseEntity<LockEntitiesResponse> result = classUnderTest.lockAllVotingCardSets(electionEventId);

		/* Verification */
		Mockito.verify(mockVotingCardSetLockProxy).lockAllVotingCardSets(electionEventId);

		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("VotingCardSet", result.getBody().getResourceType());
		assertEquals(0, result.getBody().getErrors().size());
	}

	/**
	 * Test lock all ballot boxes with errors.
	 */
	@Test
	public void testLockAllVotingCardSetsWithErrors() {

		/* Prepare Data */
		String electionEventId = "1";

		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("VotingCardSet");
		lockEntitiesResponse.setNumberOfEntitiesNotFound(1);
		lockEntitiesResponse.getErrors().add(ResponseError.createError("resource", "field", "code"));

		/* Expectations */
		Mockito.when(mockVotingCardSetLockProxy.lockAllVotingCardSets(electionEventId)).thenReturn(lockEntitiesResponse);

		/* Execution */
		ResponseEntity<LockEntitiesResponse> result = classUnderTest.lockAllVotingCardSets(electionEventId);

		/* Verification */
		Mockito.verify(mockVotingCardSetLockProxy).lockAllVotingCardSets(electionEventId);

		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("VotingCardSet", result.getBody().getResourceType());
		assertEquals(1, result.getBody().getNumberOfEntitiesNotFound());
		assertEquals(1, result.getBody().getErrors().size());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
	}

}
