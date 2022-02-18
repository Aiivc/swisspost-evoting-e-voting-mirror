/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.rest.controller;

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

import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateElectoralAuthorityResponse;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateElectoralAuthorityRequest;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.configuration.core.authority.rest.resource.ElectoralAuthorityListResource;
import ch.post.it.evoting.configuration.core.authority.rest.resource.ElectoralAuthorityListResourceWithPagination;
import ch.post.it.evoting.configuration.core.authority.rest.resource.ElectoralAuthorityResource;
import ch.post.it.evoting.configuration.core.authority.service.ElectoralAuthorityLockProxy;
import ch.post.it.evoting.configuration.core.authority.service.ElectoralAuthorityProxy;
import ch.post.it.evoting.configuration.core.authority.service.ElectoralAuthorityRemoveProxy;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.bean.HasBindingsResponse;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;

/**
 * The Class ElectoralAuthorityControllerTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(ElectoralAuthorityController.class)
public class ElectoralAuthorityControllerTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ElectoralAuthorityController classUnderTest = new ElectoralAuthorityController();

	/**
	 * The mock electoralAuthority proxy.
	 */
	@Mock
	private ElectoralAuthorityProxy mockElectoralAuthorityProxy;

	/**
	 * The mock electoralAuthority list resource with pagination.
	 */
	@Mock
	private ElectoralAuthorityListResourceWithPagination mockElectoralAuthorityListResourceWithPagination;

	/**
	 * The mock electoral authority remove proxy.
	 */
	@Mock
	private ElectoralAuthorityRemoveProxy mockElectoralAuthorityRemoveProxy;

	/**
	 * The mock electoral authority lock proxy.
	 */
	@Mock
	private ElectoralAuthorityLockProxy mockElectoralAuthorityLockProxy;

	/**
	 * The mocked pagination info.
	 */
	@Mock
	private PaginationInfo mockedPaginationInfo;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test get electoralAuthorities list happy path.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testGetElectoralAuthoritiesListHappyPath() throws Exception {

		// Preparation
		final String electionEventId = "1";
		final String offset = "0";
		final String orderDirections = "ASC";
		final String orderFieldNames = "title";
		final String size = "10";

		final PaginationInfo paginationInfo = new PaginationInfo(offset, size, orderFieldNames, orderDirections);

		// Expectations
		PowerMockito.whenNew(PaginationInfo.class).withArguments(offset, size, orderFieldNames, orderDirections).thenReturn(paginationInfo);

		when(mockElectoralAuthorityProxy.getElectoralAuthoritiesWithPagination(electionEventId, paginationInfo))
				.thenReturn(mockElectoralAuthorityListResourceWithPagination);

		// Execution
		final ResponseEntity<ElectoralAuthorityListResourceWithPagination> result = classUnderTest
				.getElectoralAuthorityList(electionEventId, offset, orderDirections, orderFieldNames, size);

		// Verifications
		PowerMockito.verifyNew(PaginationInfo.class).withArguments(offset, size, orderFieldNames, orderDirections);

		verify(mockElectoralAuthorityProxy).getElectoralAuthoritiesWithPagination(electionEventId, paginationInfo);

		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test create electoralAuthority happy path.
	 */
	@Test
	public void testCreateElectoralAuthorityHappyPath() {
		// Preparation
		final String electionEventId = "1";

		final CreateUpdateElectoralAuthorityRequest requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setTitle("Title 1");
		requestData.setAlias("Alias 1");
		requestData.setDescription("Description 1");

		final CreateElectoralAuthorityResponse response = new CreateElectoralAuthorityResponse();
		response.setId("1");

		// Expectations
		when(mockElectoralAuthorityProxy.createElectoralAuthority(requestData)).thenReturn(response);

		// Execution
		final ResponseEntity<CreateElectoralAuthorityResponse> responseEntity = classUnderTest.createElectoralAuthority(requestData, electionEventId);

		// Verifications
		assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
		assertEquals("1", responseEntity.getBody().getId());
	}

	/**
	 * Test create electoralAuthority with errors.
	 */
	@Test
	public void testCreateElectoralAuthorityWithErrors() {
		// Preparation
		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final ResponseError error = new ResponseError();
		error.setCode("code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		final CreateUpdateElectoralAuthorityRequest createUpdateElectoralAuthorityRequest = new CreateUpdateElectoralAuthorityRequest();
		createUpdateElectoralAuthorityRequest.setElectionEventId("1");

		final CreateElectoralAuthorityResponse response = new CreateElectoralAuthorityResponse();
		response.setId("1");

		final List<ResponseError> responseErrors = response.getErrors();

		for (final ResponseError responseError : errors) {
			responseErrors.add(responseError);
		}

		// Expectations
		when(mockElectoralAuthorityProxy.createElectoralAuthority(createUpdateElectoralAuthorityRequest)).thenReturn(response);

		// Execution
		final ResponseEntity<CreateElectoralAuthorityResponse> responseEntity = classUnderTest
				.createElectoralAuthority(createUpdateElectoralAuthorityRequest, "1");

		// Verifications
		assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
		assertEquals("code", responseEntity.getBody().getErrors().get(0).getCode());
		assertEquals("field", responseEntity.getBody().getErrors().get(0).getField());
		assertEquals("resource", responseEntity.getBody().getErrors().get(0).getResource());
		assertEquals("1", responseEntity.getBody().getId());
	}

	/**
	 * Test create electoralAuthority not found.
	 */
	@Test
	public void testCreateElectoralAuthorityNotFound() {
		// Preparation
		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final ResponseError error = new ResponseError();
		error.setCode("system.code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		final CreateUpdateElectoralAuthorityRequest createUpdateElectoralAuthorityRequest = new CreateUpdateElectoralAuthorityRequest();
		createUpdateElectoralAuthorityRequest.setElectionEventId("1");

		final CreateElectoralAuthorityResponse response = new CreateElectoralAuthorityResponse();
		response.setId("1");

		final List<ResponseError> responseErrors = response.getErrors();

		for (final ResponseError responseError : errors) {
			responseErrors.add(responseError);
		}

		// Expectations
		when(mockElectoralAuthorityProxy.createElectoralAuthority(createUpdateElectoralAuthorityRequest)).thenReturn(response);

		// Execution
		final ResponseEntity<CreateElectoralAuthorityResponse> responseEntity = classUnderTest
				.createElectoralAuthority(createUpdateElectoralAuthorityRequest, "1");

		// Verifications
		assertEquals("system.code", responseEntity.getBody().getErrors().get(0).getCode());
		assertEquals("field", responseEntity.getBody().getErrors().get(0).getField());
		assertEquals("resource", responseEntity.getBody().getErrors().get(0).getResource());
		assertEquals("1", responseEntity.getBody().getId());
		assertEquals(HttpStatus.NOT_FOUND, responseEntity.getStatusCode());
	}

	/**
	 * Test get electoralAuthorities happy path.
	 */
	@Test
	public void testGetElectoralAuthoritiesHappyPath() {
		/* Prepare Data */
		final String electionEventId = "1";

		final ElectoralAuthorityListResource electoralAuthorityListResource = new ElectoralAuthorityListResource();
		electoralAuthorityListResource.setElectionEventTitle("EE Title");

		/* Expectations */
		Mockito.when(mockElectoralAuthorityProxy.getElectoralAuthorities("id", "100", electionEventId)).thenReturn(electoralAuthorityListResource);

		/* Execute */
		final ResponseEntity<ElectoralAuthorityListResource> result = classUnderTest.getElectoralAuthorities("id", "100", electionEventId);

		/* Verify */
		Mockito.verify(mockElectoralAuthorityProxy).getElectoralAuthorities("id", "100", electionEventId);

		/* Assertions */
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test get electoralAuthorities happy with errors404.
	 */
	@Test
	public void testGetElectoralAuthoritiesHappyWithErrors404() {
		/* Prepare Data */
		final String electionEventId = "1";
		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final ResponseError error = new ResponseError();
		error.setCode("system.code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		final ElectoralAuthorityListResource electoralAuthorityListResource = new ElectoralAuthorityListResource();

		final List<ResponseError> responseErrors = electoralAuthorityListResource.getErrors();

		for (final ResponseError responseError : errors) {
			responseErrors.add(responseError);
		}

		/* Expectations */
		Mockito.when(mockElectoralAuthorityProxy.getElectoralAuthorities("id", "100", electionEventId)).thenReturn(electoralAuthorityListResource);

		/* Execute */
		final ResponseEntity<ElectoralAuthorityListResource> result = classUnderTest.getElectoralAuthorities("id", "100", electionEventId);

		/* Verify */
		Mockito.verify(mockElectoralAuthorityProxy).getElectoralAuthorities("id", "100", electionEventId);

		/* Assertions */
		assertNotNull(result);
		assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
		assertEquals("system.code", result.getBody().getErrors().get(0).getCode());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
	}

	/**
	 * Test get electoralAuthorities happy with errors400.
	 */
	@Test
	public void testGetElectoralAuthoritiesHappyWithErrors400() {
		/* Prepare Data */
		final String electionEventId = "1";
		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final ResponseError error = new ResponseError();
		error.setCode("code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		final ElectoralAuthorityListResource electoralAuthorityListResource = new ElectoralAuthorityListResource();
		final List<ResponseError> responseErrors = electoralAuthorityListResource.getErrors();

		for (final ResponseError responseError : errors) {
			responseErrors.add(responseError);
		}

		/* Expectations */
		Mockito.when(mockElectoralAuthorityProxy.getElectoralAuthorities("id", "100", electionEventId)).thenReturn(electoralAuthorityListResource);

		/* Execute */
		final ResponseEntity<ElectoralAuthorityListResource> result = classUnderTest.getElectoralAuthorities("id", "100", electionEventId);

		/* Verify */
		Mockito.verify(mockElectoralAuthorityProxy).getElectoralAuthorities("id", "100", electionEventId);

		/* Assertions */
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
	}

	/**
	 * Test update electoralAuthorities happy path1.
	 */
	@Test
	public void testUpdateElectoralAuthoritiesHappyPath1() {

		/* Prepare Data */
		final CreateUpdateElectoralAuthorityRequest request = new CreateUpdateElectoralAuthorityRequest();
		request.setTitle("title");
		request.setAlias("alias");
		request.setDescription("Description 1");

		final ElectoralAuthorityListResource electoralAuthorityListResource = new ElectoralAuthorityListResource();
		final ElectoralAuthorityResource electoralAuthorityResource = new ElectoralAuthorityResource();
		electoralAuthorityResource.setAlias("alias");
		electoralAuthorityResource.setTitle("title");
		electoralAuthorityResource.setDescription("desc");
		electoralAuthorityResource.setResourceId("100");
		electoralAuthorityResource.setStatus("NEW");
		electoralAuthorityListResource.getEntities().add(electoralAuthorityResource);

		/* Expectations */
		Mockito.when(mockElectoralAuthorityProxy.updateElectoralAuthorities(request, "id", "100")).thenReturn(electoralAuthorityListResource);

		/* Execute */
		final ResponseEntity<ElectoralAuthorityListResource> result = classUnderTest.updateElectoralAuthorities(request, "id", "100", "1");

		assertNotNull(result.getBody());
		assertEquals("alias", result.getBody().getEntities().get(0).getAlias());
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test update electoralAuthorities errors404.
	 */
	@Test
	public void testUpdateElectoralAuthoritiesErrors404() {

		/* Prepare Data */
		final CreateUpdateElectoralAuthorityRequest request = new CreateUpdateElectoralAuthorityRequest();
		request.setTitle("title");
		request.setAlias("alias");
		request.setDescription("Description 1");
		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final ResponseError error = new ResponseError();
		error.setCode("system.code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		final ElectoralAuthorityListResource electoralAuthorityListResource = new ElectoralAuthorityListResource();
		electoralAuthorityListResource.getErrors().add(error);

		/* Expectations */
		Mockito.when(mockElectoralAuthorityProxy.updateElectoralAuthorities(request, "id", "100")).thenReturn(electoralAuthorityListResource);

		/* Execute */
		final ResponseEntity<ElectoralAuthorityListResource> result = classUnderTest.updateElectoralAuthorities(request, "id", "100", "1");

		/* Verify */
		assertNotNull(result);
		assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
		assertEquals("system.code", result.getBody().getErrors().get(0).getCode());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
	}

	/**
	 * Test update electoralAuthorities errors400.
	 */
	@Test
	public void testUpdateElectoralAuthoritiesErrors400() {

		/* Prepare Data */
		final CreateUpdateElectoralAuthorityRequest request = new CreateUpdateElectoralAuthorityRequest();
		request.setTitle("title");
		request.setAlias("alias");
		request.setDescription("Description 1");
		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final ResponseError error = new ResponseError();
		error.setCode("code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		final ElectoralAuthorityListResource electoralAuthorityListResource = new ElectoralAuthorityListResource();
		electoralAuthorityListResource.getErrors().add(error);

		/* Expectations */
		Mockito.when(mockElectoralAuthorityProxy.updateElectoralAuthorities(request, "id", "100")).thenReturn(electoralAuthorityListResource);

		/* Execute */
		final ResponseEntity<ElectoralAuthorityListResource> result = classUnderTest.updateElectoralAuthorities(request, "id", "100", "1");

		/* Verify */
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
	}

	/**
	 * Test remove electoral authorities happy path.
	 */
	@Test
	public void testRemoveElectoralAuthoritiesHappyPath() {

		/* Prepare Data */
		final String electionEventId = "1";
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		final List<String> idsToRemove = new ArrayList<String>();
		idsToRemove.add("x");
		entitiesToRemove.setIdsToRemove(idsToRemove);

		final RemoveEntitiesResponse removeElectoralAuthoritiesResponse = new RemoveEntitiesResponse();
		removeElectoralAuthoritiesResponse.setResourceType("ElectoralAuthority");

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRemoveProxy.removeElectoralAuthorities(electionEventId, entitiesToRemove))
				.thenReturn(removeElectoralAuthoritiesResponse);

		/* Execution */
		final ResponseEntity<RemoveEntitiesResponse> result = classUnderTest.removeElectoralAuthorities(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test remove electoral authorities with errors.
	 */
	@Test
	public void testRemoveElectoralAuthoritiesWithErrors() {

		/* Prepare Data */
		final String electionEventId = "1";
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		final List<String> idsToRemove = new ArrayList<String>();
		idsToRemove.add("x");
		entitiesToRemove.setIdsToRemove(idsToRemove);

		final RemoveEntitiesResponse removeElectoralAuthoritiesResponse = new RemoveEntitiesResponse();
		removeElectoralAuthoritiesResponse.getErrors().add(ResponseError.createError("test", "test", "test"));

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRemoveProxy.removeElectoralAuthorities(electionEventId, entitiesToRemove))
				.thenReturn(removeElectoralAuthoritiesResponse);

		/* Execution */
		final ResponseEntity<RemoveEntitiesResponse> result = classUnderTest.removeElectoralAuthorities(electionEventId, entitiesToRemove);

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
		final String electionEventId = "1";
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();

		final HasBindingsResponse hasBindingsResponse = new HasBindingsResponse();
		hasBindingsResponse.setResourceType("ElectoralAuthority");
		hasBindingsResponse.setHasBindings(true);

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRemoveProxy.hasBindings(electionEventId, entitiesToRemove)).thenReturn(hasBindingsResponse);

		/* Execution */
		final ResponseEntity<HasBindingsResponse> result = classUnderTest.hasBindings(electionEventId, entitiesToRemove);

		/* Verification */
		Mockito.verify(mockElectoralAuthorityRemoveProxy).hasBindings(electionEventId, entitiesToRemove);
		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("ElectoralAuthority", result.getBody().getResourceType());
		assertEquals(true, result.getBody().getHasBindings());
		assertEquals(0, result.getBody().getErrors().size());
	}

	/**
	 * Test has bindings with errors.
	 */
	@Test
	public void testHasBindingsWithErrors() {

		/* Prepare Data */
		final String electionEventId = "1";
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();

		final HasBindingsResponse hasBindingsResponse = new HasBindingsResponse();
		hasBindingsResponse.setResourceType("ElectoralAuthority");
		hasBindingsResponse.setHasBindings(false);
		hasBindingsResponse.getErrors().add(ResponseError.createError("resource", "field", "code"));

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRemoveProxy.hasBindings(electionEventId, entitiesToRemove)).thenReturn(hasBindingsResponse);

		/* Execution */
		final ResponseEntity<HasBindingsResponse> result = classUnderTest.hasBindings(electionEventId, entitiesToRemove);

		/* Verification */
		Mockito.verify(mockElectoralAuthorityRemoveProxy).hasBindings(electionEventId, entitiesToRemove);
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("ElectoralAuthority", result.getBody().getResourceType());
		assertEquals(false, result.getBody().getHasBindings());
		assertEquals(1, result.getBody().getErrors().size());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
	}

	/**
	 * Test lock electoral authorities happy path.
	 */
	@Test
	public void testLockElectoralAuthoritiesHappyPath() {
		/* Prepare Data */
		final String electionEventId = "1";
		final EntitiesToLock entitiesToLock = new EntitiesToLock();

		final LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("ElectoralAuthority");

		/* Expectations */
		Mockito.when(mockElectoralAuthorityLockProxy.lockElectoralAuthorities(electionEventId, entitiesToLock)).thenReturn(lockEntitiesResponse);

		/* Execution */
		final ResponseEntity<LockEntitiesResponse> result = classUnderTest.lockElectoralAuthorities(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectoralAuthorityLockProxy).lockElectoralAuthorities(electionEventId, entitiesToLock);

		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("ElectoralAuthority", result.getBody().getResourceType());
		assertEquals(0, result.getBody().getErrors().size());
	}

	/**
	 * Test lock electoral authorities with errors.
	 */
	@Test
	public void testLockElectoralAuthoritiesWithErrors() {
		/* Prepare Data */
		final String electionEventId = "1";
		final EntitiesToLock entitiesToLock = new EntitiesToLock();

		final LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("ElectoralAuthority");
		lockEntitiesResponse.setNumberOfEntitiesNotFound(1);
		lockEntitiesResponse.getErrors().add(ResponseError.createError("resource", "field", "code"));

		/* Expectations */
		Mockito.when(mockElectoralAuthorityLockProxy.lockElectoralAuthorities(electionEventId, entitiesToLock)).thenReturn(lockEntitiesResponse);

		/* Execution */
		final ResponseEntity<LockEntitiesResponse> result = classUnderTest.lockElectoralAuthorities(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectoralAuthorityLockProxy).lockElectoralAuthorities(electionEventId, entitiesToLock);

		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("ElectoralAuthority", result.getBody().getResourceType());
		assertEquals(1, result.getBody().getNumberOfEntitiesNotFound());
		assertEquals(1, result.getBody().getErrors().size());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
	}

	/**
	 * Test remove all electoral authorities happy path.
	 */
	@Test
	public void testRemoveAllElectoralAuthoritiesHappyPath() {

		/* Prepare Data */
		final String electionEventId = "1";
		final RemoveEntitiesResponse removeElectoralAuthoritiesResponse = new RemoveEntitiesResponse();
		removeElectoralAuthoritiesResponse.setResourceType("ElectoralAuthority");

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRemoveProxy.removeAllElectoralAuthorities(electionEventId)).thenReturn(removeElectoralAuthoritiesResponse);

		/* Execution */
		final ResponseEntity<RemoveEntitiesResponse> result = classUnderTest.removeAllElectoralAuthorities(electionEventId);

		/* Verification */
		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test remove all electoral authorities with errors.
	 */
	@Test
	public void testRemoveAllElectoralAuthoritiesWithErrors() {

		/* Prepare Data */
		final String electionEventId = "1";
		final RemoveEntitiesResponse removeElectoralAuthoritiesResponse = new RemoveEntitiesResponse();
		removeElectoralAuthoritiesResponse.getErrors().add(ResponseError.createError("test", "test", "test"));

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRemoveProxy.removeAllElectoralAuthorities(electionEventId)).thenReturn(removeElectoralAuthoritiesResponse);

		/* Execution */
		final ResponseEntity<RemoveEntitiesResponse> result = classUnderTest.removeAllElectoralAuthorities(electionEventId);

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
		final String electionEventId = "1";

		final HasBindingsResponse hasBindingsResponse = new HasBindingsResponse();
		hasBindingsResponse.setResourceType("ElectoralAuthority");
		hasBindingsResponse.setHasBindings(true);

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRemoveProxy.hasBindingsAll(electionEventId)).thenReturn(hasBindingsResponse);

		/* Execution */
		final ResponseEntity<HasBindingsResponse> result = classUnderTest.hasBindingsAll(electionEventId);

		/* Verification */
		Mockito.verify(mockElectoralAuthorityRemoveProxy).hasBindingsAll(electionEventId);
		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("ElectoralAuthority", result.getBody().getResourceType());
		assertEquals(true, result.getBody().getHasBindings());
		assertEquals(0, result.getBody().getErrors().size());
	}

	/**
	 * Test has bindings all with errors.
	 */
	@Test
	public void testHasBindingsAllWithErrors() {

		/* Prepare Data */
		final String electionEventId = "1";

		final HasBindingsResponse hasBindingsResponse = new HasBindingsResponse();
		hasBindingsResponse.setResourceType("ElectoralAuthority");
		hasBindingsResponse.setHasBindings(false);
		hasBindingsResponse.getErrors().add(ResponseError.createError("resource", "field", "code"));

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRemoveProxy.hasBindingsAll(electionEventId)).thenReturn(hasBindingsResponse);

		/* Execution */
		final ResponseEntity<HasBindingsResponse> result = classUnderTest.hasBindingsAll(electionEventId);

		/* Verification */
		Mockito.verify(mockElectoralAuthorityRemoveProxy).hasBindingsAll(electionEventId);
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("ElectoralAuthority", result.getBody().getResourceType());
		assertEquals(false, result.getBody().getHasBindings());
		assertEquals(1, result.getBody().getErrors().size());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
	}

	/**
	 * Test all lock electoral authorities happy path.
	 */
	@Test
	public void testAllLockElectoralAuthoritiesHappyPath() {

		/* Prepare Data */
		final String electionEventId = "1";
		final LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("ElectoralAuthority");

		/* Expectations */
		Mockito.when(mockElectoralAuthorityLockProxy.lockAllElectoralAuthorities(electionEventId)).thenReturn(lockEntitiesResponse);

		/* Execution */
		final ResponseEntity<LockEntitiesResponse> result = classUnderTest.lockAllElectoralAuthorities(electionEventId);

		/* Verification */
		Mockito.verify(mockElectoralAuthorityLockProxy).lockAllElectoralAuthorities(electionEventId);

		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("ElectoralAuthority", result.getBody().getResourceType());
		assertEquals(0, result.getBody().getErrors().size());
	}

	/**
	 * Test lock all electoral authorities with errors.
	 */
	@Test
	public void testLockAllElectoralAuthoritiesWithErrors() {

		/* Prepare Data */
		final String electionEventId = "1";
		final LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("ElectoralAuthority");
		lockEntitiesResponse.setNumberOfEntitiesNotFound(1);
		lockEntitiesResponse.getErrors().add(ResponseError.createError("resource", "field", "code"));

		/* Expectations */
		Mockito.when(mockElectoralAuthorityLockProxy.lockAllElectoralAuthorities(electionEventId)).thenReturn(lockEntitiesResponse);

		/* Execution */
		final ResponseEntity<LockEntitiesResponse> result = classUnderTest.lockAllElectoralAuthorities(electionEventId);

		/* Verification */
		Mockito.verify(mockElectoralAuthorityLockProxy).lockAllElectoralAuthorities(electionEventId);

		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("ElectoralAuthority", result.getBody().getResourceType());
		assertEquals(1, result.getBody().getNumberOfEntitiesNotFound());
		assertEquals(1, result.getBody().getErrors().size());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
	}

}
