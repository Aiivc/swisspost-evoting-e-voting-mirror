/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.rest.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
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

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.CreateBallotBoxResponse;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.CreateUpdateBallotBoxRequest;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.MixDecryptEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBoxType;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxListResource;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxListResourceWithPagination;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxResource;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.ExcludedBallotBoxes;
import ch.post.it.evoting.configuration.core.ballotBox.service.BallotBoxLockProxy;
import ch.post.it.evoting.configuration.core.ballotBox.service.BallotBoxMixDecryptProxy;
import ch.post.it.evoting.configuration.core.ballotBox.service.BallotBoxProxy;
import ch.post.it.evoting.configuration.core.ballotBox.service.BallotBoxRemoveProxy;
import ch.post.it.evoting.configuration.core.binding.service.BallotAndBallotBoxesBindingProxyService;
import ch.post.it.evoting.configuration.core.binding.service.ElectoralAuthorityAndBallotBoxesBindingProxyService;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToMixDecrypt;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.bean.HasBindingsResponse;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;

/**
 * The Class BallotBoxControllerTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class BallotBoxControllerTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final BallotBoxController classUnderTest = new BallotBoxController();

	/**
	 * The mock ballotBox proxy.
	 */
	@Mock
	private BallotBoxProxy mockBallotBoxProxy;

	/**
	 * The mock ballotBox list resource with pagination.
	 */
	@Mock
	private BallotBoxListResourceWithPagination mockBallotBoxListResourceWithPagination;

	/**
	 * The mock ballot to ballot boxes binding proxy service.
	 */
	@Mock
	private BallotAndBallotBoxesBindingProxyService mockBallotToBallotBoxesBindingProxyService;

	/**
	 * The mock electoral authority and ballot boxes binding proxy service.
	 */
	@Mock
	private ElectoralAuthorityAndBallotBoxesBindingProxyService mockElectoralAuthorityAndBallotBoxesBindingProxyService;

	/**
	 * The mock ballot box remove proxy.
	 */
	@Mock
	private BallotBoxRemoveProxy mockBallotBoxRemoveProxy;

	/**
	 * The mock ballot box lock proxy.
	 */
	@Mock
	private BallotBoxLockProxy mockBallotBoxLockProxy;

	/**
	 * The mock ballot box mix decrypt proxy.
	 */
	@Mock
	private BallotBoxMixDecryptProxy mockBallotBoxMixDecryptProxy;

	/**
	 * Test get ballotBoxes list happy path.
	 */
	@Test
	public void testGetBallotBoxesListHappyPath() {

		// Preparation
		String electionEventId = "1";
		String offset = "0";
		String orderDirections = "ASC";
		String orderFieldNames = "title";
		String size = "10";
		String status = "New";
		String type = "Regular";

		// Expectations
		when(mockBallotBoxProxy.getBallotBoxesWithPagination(Mockito.anyString(), any(Status.class), any(BallotBoxType.class),
				any(PaginationInfo.class))).thenReturn(mockBallotBoxListResourceWithPagination);

		// Execution
		ResponseEntity<BallotBoxListResourceWithPagination> result = classUnderTest
				.getBallotBoxList(electionEventId, offset, orderDirections, orderFieldNames, size, status, type);

		// Verifications
		verify(mockBallotBoxProxy).getBallotBoxesWithPagination(Mockito.anyString(), any(Status.class), any(BallotBoxType.class),
				any(PaginationInfo.class));

		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test get ballot box list not bound to ballot.
	 */
	@Test
	public void testGetBallotBoxListNotBoundToBallot() {

		// Preparation
		String ballotId = "bID";
		String offset = "0";
		String orderDirection = "ASC";
		String orderFieldName = "title";
		String size = "10";

		ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		List<String> excludedBallotBoxIds = new ArrayList<String>();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedBallotBoxIds);
		excludedBallotBoxes.setOffset(offset);
		excludedBallotBoxes.setOrderDirection(orderDirection);
		excludedBallotBoxes.setOrderFieldName(orderFieldName);
		excludedBallotBoxes.setSize(size);

		// Expectations
		when(mockBallotToBallotBoxesBindingProxyService
				.getNotBoundBallotBoxesWithPaginationForBallot(eq(ballotId), eq(excludedBallotBoxes.getExcludedBallotBoxIds()), argThat(
						argument -> argument.getOffset().equals(offset) && argument.getOrderDirections().equals(orderDirection) &&
								argument.getOrderFieldNames().equals(orderFieldName) && argument.getLimit().equals(size))))
				.thenReturn(mockBallotBoxListResourceWithPagination);

		// Execution
		ResponseEntity<BallotBoxListResourceWithPagination> result = classUnderTest.getBallotBoxListNotBoundToBallot(ballotId, excludedBallotBoxes);

		// Verifications
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test get ballot box list not bound to electoral authority.
	 */
	@Test
	public void testGetBallotBoxListNotBoundToElectoralAuthority() {

		// Preparation
		String electoralAuthorityId = "bID";
		String offset = "0";
		String orderDirection = "ASC";
		String orderFieldName = "title";
		String size = "10";

		ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		List<String> excludedBallotBoxIds = new ArrayList<String>();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedBallotBoxIds);
		excludedBallotBoxes.setOffset(offset);
		excludedBallotBoxes.setOrderDirection(orderDirection);
		excludedBallotBoxes.setOrderFieldName(orderFieldName);
		excludedBallotBoxes.setSize(size);

		PaginationInfo paginationInfo = new PaginationInfo(excludedBallotBoxes.getOffset(), excludedBallotBoxes.getSize(),
				excludedBallotBoxes.getOrderFieldName(), excludedBallotBoxes.getOrderDirection());

		// Expectations
		when(mockElectoralAuthorityAndBallotBoxesBindingProxyService
				.getNotBoundBallotBoxesWithPaginationForElectoralAuthority(eq(electoralAuthorityId), eq(excludedBallotBoxes.getExcludedBallotBoxIds()),
						any(PaginationInfo.class))).thenReturn(mockBallotBoxListResourceWithPagination);

		// Execution
		ResponseEntity<BallotBoxListResourceWithPagination> result = classUnderTest
				.getBallotBoxListNotBoundToElectoralAuthority(electoralAuthorityId, excludedBallotBoxes);

		// Verifications
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals(mockBallotBoxListResourceWithPagination, result.getBody());
	}

	/**
	 * Test create ballot box happy path.
	 */
	@Test
	public void testCreateBallotBoxHappyPath() {
		// Preparation
		String electionEventId = "1";

		CreateUpdateBallotBoxRequest requestData = new CreateUpdateBallotBoxRequest();

		CreateBallotBoxResponse response = new CreateBallotBoxResponse();
		response.setId("1");

		// Expectations
		when(mockBallotBoxProxy.createBallotBox(requestData)).thenReturn(response);

		// Execution
		ResponseEntity<CreateBallotBoxResponse> responseEntity = classUnderTest.createBallotBox(requestData, electionEventId);

		// Verifications
		assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
		assertEquals("1", responseEntity.getBody().getId());
	}

	/**
	 * Test create ballot box with errors.
	 */
	@Test
	public void testCreateBallotBoxWithErrors() {
		// Preparation
		String electionEventId = "1";

		CreateUpdateBallotBoxRequest requestData = new CreateUpdateBallotBoxRequest();

		ResponseError error = new ResponseError();
		error.setCode("code");
		error.setField("field");
		error.setResource("resource");

		CreateBallotBoxResponse response = new CreateBallotBoxResponse();
		response.setId("1");

		response.getErrors().add(error);

		// Expectations
		when(mockBallotBoxProxy.createBallotBox(requestData)).thenReturn(response);

		// Execution
		ResponseEntity<CreateBallotBoxResponse> responseEntity = classUnderTest.createBallotBox(requestData, electionEventId);

		// Verifications
		assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
		assertEquals("code", responseEntity.getBody().getErrors().get(0).getCode());
		assertEquals("field", responseEntity.getBody().getErrors().get(0).getField());
		assertEquals("resource", responseEntity.getBody().getErrors().get(0).getResource());
		assertEquals("1", responseEntity.getBody().getId());
	}

	/**
	 * Test create ballot box not found.
	 */
	@Test
	public void testCreateBallotBoxNotFound() {
		// Preparation
		String electionEventId = "1";

		CreateUpdateBallotBoxRequest requestData = new CreateUpdateBallotBoxRequest();

		ResponseError error = new ResponseError();
		error.setCode("system.code");
		error.setField("field");
		error.setResource("resource");

		CreateBallotBoxResponse response = new CreateBallotBoxResponse();
		response.setId("1");

		response.getErrors().add(error);

		// Expectations
		when(mockBallotBoxProxy.createBallotBox(requestData)).thenReturn(response);

		// Execution
		ResponseEntity<CreateBallotBoxResponse> responseEntity = classUnderTest.createBallotBox(requestData, electionEventId);

		// Verifications
		assertEquals("system.code", responseEntity.getBody().getErrors().get(0).getCode());
		assertEquals("field", responseEntity.getBody().getErrors().get(0).getField());
		assertEquals("resource", responseEntity.getBody().getErrors().get(0).getResource());
		assertEquals("1", responseEntity.getBody().getId());
		assertEquals(HttpStatus.NOT_FOUND, responseEntity.getStatusCode());
	}

	/**
	 * Test get ballot boxes happy path.
	 */
	@Test
	public void testGetBallotesHappyPath() {
		/* Prepare Data */
		String electionEventId = "1";

		BallotBoxListResource ballotBoxListResource = new BallotBoxListResource();
		ballotBoxListResource.setElectionEventTitle("EE Title");

		/* Expectations */
		Mockito.when(mockBallotBoxProxy.getBallotBoxes("id", "100", electionEventId)).thenReturn(ballotBoxListResource);

		/* Execute */
		ResponseEntity<BallotBoxListResource> result = classUnderTest.getBallotBoxes("id", "100", electionEventId);

		/* Verify */
		Mockito.verify(mockBallotBoxProxy).getBallotBoxes("id", "100", electionEventId);

		/* Assertions */
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test get ballot boxes happy with errors404.
	 */
	@Test
	public void testGetBallotBoxesHappyWithErrors404() {
		/* Prepare Data */
		String electionEventId = "1";
		List<ResponseError> errors = new ArrayList<ResponseError>();
		ResponseError error = new ResponseError();
		error.setCode("system.code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		BallotBoxListResource ballotBoxListResource = new BallotBoxListResource();

		List<ResponseError> responseErrors = ballotBoxListResource.getErrors();

		for (ResponseError responseError : errors) {
			responseErrors.add(responseError);
		}

		/* Expectations */
		Mockito.when(mockBallotBoxProxy.getBallotBoxes("id", "100", electionEventId)).thenReturn(ballotBoxListResource);

		/* Execute */
		ResponseEntity<BallotBoxListResource> result = classUnderTest.getBallotBoxes("id", "100", electionEventId);

		/* Verify */
		Mockito.verify(mockBallotBoxProxy).getBallotBoxes("id", "100", electionEventId);

		/* Assertions */
		assertNotNull(result);
		assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
		assertEquals("system.code", result.getBody().getErrors().get(0).getCode());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
	}

	/**
	 * Test get ballot boxes happy with errors400.
	 */
	@Test
	public void testGetBallotBoxesHappyWithErrors400() {
		/* Prepare Data */
		String electionEventId = "1";
		List<ResponseError> errors = new ArrayList<ResponseError>();
		ResponseError error = new ResponseError();
		error.setCode("code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		BallotBoxListResource ballotBoxListResource = new BallotBoxListResource();
		List<ResponseError> responseErrors = ballotBoxListResource.getErrors();

		for (ResponseError responseError : errors) {
			responseErrors.add(responseError);
		}

		/* Expectations */
		Mockito.when(mockBallotBoxProxy.getBallotBoxes("id", "100", electionEventId)).thenReturn(ballotBoxListResource);

		/* Execute */
		ResponseEntity<BallotBoxListResource> result = classUnderTest.getBallotBoxes("id", "100", electionEventId);

		/* Verify */
		Mockito.verify(mockBallotBoxProxy).getBallotBoxes("id", "100", electionEventId);

		/* Assertions */
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
	}

	/**
	 * Test update ballot boxes happy path1.
	 */
	@Test
	public void testUpdateBallotBoxesHappyPath1() {

		/* Prepare Data */
		CreateUpdateBallotBoxRequest request = new CreateUpdateBallotBoxRequest();
		request.setTitle("title");
		request.setAlias("alias");
		request.setDescription("Description 1");

		BallotBoxListResource ballotBoxListResource = new BallotBoxListResource();
		BallotBoxResource ballotBoxResource = new BallotBoxResource();
		ballotBoxResource.setAlias("alias");
		ballotBoxResource.setTitle("title");
		ballotBoxResource.setDescription("desc");
		ballotBoxResource.setResourceId("100");
		ballotBoxResource.setStatus("NEW");
		ballotBoxListResource.getEntities().add(ballotBoxResource);

		/* Expectations */
		Mockito.when(mockBallotBoxProxy.updateBallotBoxes(request, "id", "1", "100")).thenReturn(ballotBoxListResource);

		/* Execute */
		ResponseEntity<BallotBoxListResource> result = classUnderTest.updateBallotBoxes(request, "id", "1", "100");

		assertNotNull(result.getBody());
		assertEquals("alias", result.getBody().getEntities().get(0).getAlias());
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test update ballot boxes errors404.
	 */
	@Test
	public void testUpdateBallotBoxesErrors404() {

		/* Prepare Data */
		CreateUpdateBallotBoxRequest request = new CreateUpdateBallotBoxRequest();
		request.setTitle("title");
		request.setAlias("alias");
		request.setDescription("Description 1");
		List<ResponseError> errors = new ArrayList<ResponseError>();
		ResponseError error = new ResponseError();
		error.setCode("system.code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		BallotBoxListResource ballotBoxListResource = new BallotBoxListResource();
		ballotBoxListResource.getErrors().add(error);

		/* Expectations */
		Mockito.when(mockBallotBoxProxy.updateBallotBoxes(request, "id", "1", "100")).thenReturn(ballotBoxListResource);

		/* Execute */
		ResponseEntity<BallotBoxListResource> result = classUnderTest.updateBallotBoxes(request, "id", "1", "100");

		/* Verify */
		assertNotNull(result);
		assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
		assertEquals("system.code", result.getBody().getErrors().get(0).getCode());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
	}

	/**
	 * Test update ballot boxes errors400.
	 */
	@Test
	public void testUpdateBallotBoxesErrors400() {

		/* Prepare Data */
		CreateUpdateBallotBoxRequest request = new CreateUpdateBallotBoxRequest();
		request.setTitle("title");
		request.setAlias("alias");
		request.setDescription("Description 1");
		List<ResponseError> errors = new ArrayList<ResponseError>();
		ResponseError error = new ResponseError();
		error.setCode("code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		BallotBoxListResource ballotBoxListResource = new BallotBoxListResource();
		ballotBoxListResource.getErrors().add(error);

		/* Expectations */
		Mockito.when(mockBallotBoxProxy.updateBallotBoxes(request, "id", "1", "100")).thenReturn(ballotBoxListResource);

		/* Execute */
		ResponseEntity<BallotBoxListResource> result = classUnderTest.updateBallotBoxes(request, "id", "1", "100");

		/* Verify */
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
	}

	/**
	 * Test remove ballot boxes happy path.
	 */
	@Test
	public void testRemoveBallotBoxesHappyPath() {

		/* Prepare Data */
		String electionEventId = "1";
		EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		List<String> idsToRemove = new ArrayList<String>();
		idsToRemove.add("x");
		entitiesToRemove.setIdsToRemove(idsToRemove);

		RemoveEntitiesResponse removeBallotBoxesResponse = new RemoveEntitiesResponse();
		removeBallotBoxesResponse.setResourceType("BallotBox");

		/* Expectations */
		Mockito.when(mockBallotBoxRemoveProxy.removeBallotBoxes(electionEventId, entitiesToRemove)).thenReturn(removeBallotBoxesResponse);

		/* Execution */
		ResponseEntity<RemoveEntitiesResponse> result = classUnderTest.removeBallotBoxes(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test remove ballot boxes with errors.
	 */
	@Test
	public void testRemoveBallotBoxesWithErrors() {

		/* Prepare Data */
		String electionEventId = "1";
		EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		List<String> idsToRemove = new ArrayList<String>();
		idsToRemove.add("x");
		entitiesToRemove.setIdsToRemove(idsToRemove);

		RemoveEntitiesResponse removeBallotBoxesResponse = new RemoveEntitiesResponse();
		removeBallotBoxesResponse.getErrors().add(ResponseError.createError("test", "test", "test"));

		/* Expectations */
		Mockito.when(mockBallotBoxRemoveProxy.removeBallotBoxes(electionEventId, entitiesToRemove)).thenReturn(removeBallotBoxesResponse);

		/* Execution */
		ResponseEntity<RemoveEntitiesResponse> result = classUnderTest.removeBallotBoxes(electionEventId, entitiesToRemove);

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
		hasBindingsResponse.setResourceType("BallotBox");
		hasBindingsResponse.setHasBindings(true);

		/* Expectations */
		Mockito.when(mockBallotBoxRemoveProxy.hasBindings(electionEventId, entitiesToRemove)).thenReturn(hasBindingsResponse);

		/* Execution */
		ResponseEntity<HasBindingsResponse> result = classUnderTest.hasBindings(electionEventId, entitiesToRemove);

		/* Verification */
		Mockito.verify(mockBallotBoxRemoveProxy).hasBindings(electionEventId, entitiesToRemove);
		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("BallotBox", result.getBody().getResourceType());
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
		hasBindingsResponse.setResourceType("BallotBox");
		hasBindingsResponse.setHasBindings(false);
		hasBindingsResponse.getErrors().add(ResponseError.createError("resource", "field", "code"));

		/* Expectations */
		Mockito.when(mockBallotBoxRemoveProxy.hasBindings(electionEventId, entitiesToRemove)).thenReturn(hasBindingsResponse);

		/* Execution */
		ResponseEntity<HasBindingsResponse> result = classUnderTest.hasBindings(electionEventId, entitiesToRemove);

		/* Verification */
		Mockito.verify(mockBallotBoxRemoveProxy).hasBindings(electionEventId, entitiesToRemove);
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("BallotBox", result.getBody().getResourceType());
		assertEquals(false, result.getBody().getHasBindings());
		assertEquals(1, result.getBody().getErrors().size());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
	}

	/**
	 * Test lock ballot boxes happy path.
	 */
	@Test
	public void testLockBallotBoxesHappyPath() {
		/* Prepare Data */
		String electionEventId = "1";
		EntitiesToLock entitiesToLock = new EntitiesToLock();

		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("BallotBox");

		/* Expectations */
		Mockito.when(mockBallotBoxLockProxy.lockBallotBoxes(electionEventId, entitiesToLock)).thenReturn(lockEntitiesResponse);

		/* Execution */
		ResponseEntity<LockEntitiesResponse> result = classUnderTest.lockBallotBoxes(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockBallotBoxLockProxy).lockBallotBoxes(electionEventId, entitiesToLock);

		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("BallotBox", result.getBody().getResourceType());
		assertEquals(0, result.getBody().getErrors().size());
	}

	/**
	 * Test lock ballot boxes with errors.
	 */
	@Test
	public void testLockBallotBoxesWithErrors() {
		/* Prepare Data */
		String electionEventId = "1";
		EntitiesToLock entitiesToLock = new EntitiesToLock();

		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("BallotBox");
		lockEntitiesResponse.setNumberOfEntitiesNotFound(1);
		lockEntitiesResponse.getErrors().add(ResponseError.createError("resource", "field", "code"));

		/* Expectations */
		Mockito.when(mockBallotBoxLockProxy.lockBallotBoxes(electionEventId, entitiesToLock)).thenReturn(lockEntitiesResponse);

		/* Execution */
		ResponseEntity<LockEntitiesResponse> result = classUnderTest.lockBallotBoxes(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockBallotBoxLockProxy).lockBallotBoxes(electionEventId, entitiesToLock);

		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("BallotBox", result.getBody().getResourceType());
		assertEquals(1, result.getBody().getNumberOfEntitiesNotFound());
		assertEquals(1, result.getBody().getErrors().size());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
	}

	/**
	 * Test remove all ballot boxes happy path.
	 */
	@Test
	public void testRemoveAllBallotBoxesHappyPath() {

		/* Prepare Data */
		String electionEventId = "1";

		RemoveEntitiesResponse removeBallotBoxesResponse = new RemoveEntitiesResponse();
		removeBallotBoxesResponse.setResourceType("BallotBox");

		/* Expectations */
		Mockito.when(mockBallotBoxRemoveProxy.removeAllBallotBoxes(electionEventId)).thenReturn(removeBallotBoxesResponse);

		/* Execution */
		ResponseEntity<RemoveEntitiesResponse> result = classUnderTest.removeAllBallotBoxes(electionEventId);

		/* Verification */
		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test remove all ballot boxes with errors.
	 */
	@Test
	public void testRemoveAllBallotBoxesWithErrors() {

		/* Prepare Data */
		String electionEventId = "1";
		EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		List<String> idsToRemove = new ArrayList<String>();
		idsToRemove.add("x");
		entitiesToRemove.setIdsToRemove(idsToRemove);

		RemoveEntitiesResponse removeBallotBoxesResponse = new RemoveEntitiesResponse();
		removeBallotBoxesResponse.getErrors().add(ResponseError.createError("test", "test", "test"));

		/* Expectations */
		Mockito.when(mockBallotBoxRemoveProxy.removeAllBallotBoxes(electionEventId)).thenReturn(removeBallotBoxesResponse);

		/* Execution */
		ResponseEntity<RemoveEntitiesResponse> result = classUnderTest.removeAllBallotBoxes(electionEventId);

		/* Verification */
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
	}

	@Test
	public void testHasBindingsAllHappyPath() {

		/* Prepare Data */
		String electionEventId = "1";

		HasBindingsResponse hasBindingsResponse = new HasBindingsResponse();
		hasBindingsResponse.setResourceType("BallotBox");
		hasBindingsResponse.setHasBindings(true);

		/* Expectations */
		Mockito.when(mockBallotBoxRemoveProxy.hasBindingsAll(electionEventId)).thenReturn(hasBindingsResponse);

		/* Execution */
		ResponseEntity<HasBindingsResponse> result = classUnderTest.hasBindingsAll(electionEventId);

		/* Verification */
		Mockito.verify(mockBallotBoxRemoveProxy).hasBindingsAll(electionEventId);
		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("BallotBox", result.getBody().getResourceType());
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
		hasBindingsResponse.setResourceType("BallotBox");
		hasBindingsResponse.setHasBindings(false);
		hasBindingsResponse.getErrors().add(ResponseError.createError("resource", "field", "code"));

		/* Expectations */

		/* Expectations */
		Mockito.when(mockBallotBoxRemoveProxy.hasBindingsAll(electionEventId)).thenReturn(hasBindingsResponse);

		/* Execution */
		ResponseEntity<HasBindingsResponse> result = classUnderTest.hasBindingsAll(electionEventId);

		/* Verification */
		Mockito.verify(mockBallotBoxRemoveProxy).hasBindingsAll(electionEventId);
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("BallotBox", result.getBody().getResourceType());
		assertEquals(false, result.getBody().getHasBindings());
		assertEquals(1, result.getBody().getErrors().size());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
	}

	/**
	 * Test lock all ballot boxes happy path.
	 */
	@Test
	public void testLockAllBallotBoxesHappyPath() {

		/* Prepare Data */
		String electionEventId = "1";

		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("BallotBox");

		/* Expectations */
		Mockito.when(mockBallotBoxLockProxy.lockAllBallotBoxes(electionEventId)).thenReturn(lockEntitiesResponse);

		/* Execution */
		ResponseEntity<LockEntitiesResponse> result = classUnderTest.lockAllBallotBoxes(electionEventId);

		/* Verification */
		Mockito.verify(mockBallotBoxLockProxy).lockAllBallotBoxes(electionEventId);

		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("BallotBox", result.getBody().getResourceType());
		assertEquals(0, result.getBody().getErrors().size());
	}

	/**
	 * Test lock all ballot boxes with errors.
	 */
	@Test
	public void testAllLockBallotBoxesWithErrors() {

		/* Prepare Data */
		String electionEventId = "1";

		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("BallotBox");
		lockEntitiesResponse.setNumberOfEntitiesNotFound(1);
		lockEntitiesResponse.getErrors().add(ResponseError.createError("resource", "field", "code"));

		/* Expectations */
		Mockito.when(mockBallotBoxLockProxy.lockAllBallotBoxes(electionEventId)).thenReturn(lockEntitiesResponse);

		/* Execution */
		ResponseEntity<LockEntitiesResponse> result = classUnderTest.lockAllBallotBoxes(electionEventId);

		/* Verification */
		Mockito.verify(mockBallotBoxLockProxy).lockAllBallotBoxes(electionEventId);

		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("BallotBox", result.getBody().getResourceType());
		assertEquals(1, result.getBody().getNumberOfEntitiesNotFound());
		assertEquals(1, result.getBody().getErrors().size());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
	}

	/**
	 * Test mixing and decrypting ballot boxes happy path.
	 */
	@Test
	public void testMixDecryptBallotBoxesHappyPath() {
		/* Prepare Data */
		String electionEventId = "1";
		EntitiesToMixDecrypt entitiesToMixDecrypt = new EntitiesToMixDecrypt();

		MixDecryptEntitiesResponse mixDecryptEntitiesResponse = new MixDecryptEntitiesResponse();
		mixDecryptEntitiesResponse.setResourceType("BallotBox");

		/* Expectations */
		Mockito.when(mockBallotBoxMixDecryptProxy.mixDecryptBallotBoxes(electionEventId, entitiesToMixDecrypt))
				.thenReturn(mixDecryptEntitiesResponse);

		/* Execution */
		ResponseEntity<MixDecryptEntitiesResponse> result = classUnderTest.mixDecryptBallotBoxes(electionEventId, entitiesToMixDecrypt);

		/* Verification */
		Mockito.verify(mockBallotBoxMixDecryptProxy).mixDecryptBallotBoxes(electionEventId, entitiesToMixDecrypt);

		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("BallotBox", result.getBody().getResourceType());
		assertEquals(0, result.getBody().getErrors().size());
	}

	/**
	 * Test mixing and decrypting ballot boxes with errors.
	 */
	@Test
	public void testMixDecryptBallotBoxesWithErrors() {
		/* Prepare Data */
		String electionEventId = "1";
		EntitiesToMixDecrypt entitiesToMixDecrypt = new EntitiesToMixDecrypt();

		MixDecryptEntitiesResponse mixDecryptEntitiesResponse = new MixDecryptEntitiesResponse();
		mixDecryptEntitiesResponse.setResourceType("BallotBox");
		mixDecryptEntitiesResponse.getIdsNotFound().add("a");
		mixDecryptEntitiesResponse.getErrors().add(ResponseError.createError("resource", "field", "code"));

		/* Expectations */
		Mockito.when(mockBallotBoxMixDecryptProxy.mixDecryptBallotBoxes(electionEventId, entitiesToMixDecrypt))
				.thenReturn(mixDecryptEntitiesResponse);

		/* Execution */
		ResponseEntity<MixDecryptEntitiesResponse> result = classUnderTest.mixDecryptBallotBoxes(electionEventId, entitiesToMixDecrypt);

		/* Verification */
		Mockito.verify(mockBallotBoxMixDecryptProxy).mixDecryptBallotBoxes(electionEventId, entitiesToMixDecrypt);

		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("BallotBox", result.getBody().getResourceType());
		assertEquals(1, result.getBody().getIdsNotFound().size());
		assertEquals(1, result.getBody().getErrors().size());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
	}
}
