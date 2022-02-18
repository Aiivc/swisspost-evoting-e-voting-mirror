/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.rest.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.contrib.java.lang.system.EnvironmentVariables;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateAdministrationAuthorityResponse;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateAdministrationAuthorityRequest;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.configuration.core.authority.rest.resource.AdministrationAuthorityListResource;
import ch.post.it.evoting.configuration.core.authority.rest.resource.AdministrationAuthorityListResourceWithPagination;
import ch.post.it.evoting.configuration.core.authority.rest.resource.AdministrationAuthorityResource;
import ch.post.it.evoting.configuration.core.authority.service.AdministrationAuthorityLockProxy;
import ch.post.it.evoting.configuration.core.authority.service.AdministrationAuthorityProxy;
import ch.post.it.evoting.configuration.core.authority.service.AdministrationAuthorityRemoveProxy;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.bean.HasBindingsResponse;

/**
 * The Class AdministrationAuthorityControllerTest.
 */
@PrepareForTest(AdministrationAuthorityController.class)
public class AdministrationAuthorityControllerTest {

	@ClassRule
	public static EnvironmentVariables ENVIRONMENT_VARIABLES = new EnvironmentVariables();
	/**
	 * The class under test.
	 */
	@InjectMocks
	private final AdministrationAuthorityController classUnderTest = new AdministrationAuthorityController();
	/**
	 * The mock administration authority proxy.
	 */
	@Mock
	private AdministrationAuthorityProxy mockAdministrationAuthorityProxy;
	/**
	 * The mock administration authority remove proxy.
	 */
	@Mock
	private AdministrationAuthorityRemoveProxy mockAdministrationAuthorityRemoveProxy;
	/**
	 * The mock administration authority list resource with pagination.
	 */
	@Mock
	private AdministrationAuthorityListResourceWithPagination mockAdministrationAuthorityListResourceWithPagination;
	/**
	 * The mock administration authority lock proxy.
	 */
	@Mock
	private AdministrationAuthorityLockProxy mockAdministrationAuthorityLockProxy;

	@BeforeClass
	public static void setupAll() {
		ENVIRONMENT_VARIABLES.set("TENANT_ID", "100");
	}

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test create administration authority happy path.
	 */
	@Test
	public void testCreateAdministrationAuthorityHappyPath() {
		// Preparation
		final CreateUpdateAdministrationAuthorityRequest requestData = new CreateUpdateAdministrationAuthorityRequest();
		requestData.setTitle("Title 1");
		requestData.setAlias("Alias 1");
		requestData.setDescription("Description 1");

		final CreateAdministrationAuthorityResponse response = new CreateAdministrationAuthorityResponse();
		response.setId("1");

		// Expectations
		when(mockAdministrationAuthorityProxy.createAdministrationAuthority(requestData)).thenReturn(response);

		// Execution
		final ResponseEntity<CreateAdministrationAuthorityResponse> responseEntity = classUnderTest.createAdministrationAuthority(requestData);

		// Verifications
		assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
		assertEquals("1", responseEntity.getBody().getId());
	}

	/**
	 * Test create administration authority with errors.
	 */
	@Test
	public void testCreateAdministrationAuthorityWithErrors() {
		// Preparation
		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final ResponseError error = new ResponseError();
		error.setCode("code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		final CreateUpdateAdministrationAuthorityRequest createUpdateAdministrationAuthorityRequest = new CreateUpdateAdministrationAuthorityRequest();

		final CreateAdministrationAuthorityResponse response = new CreateAdministrationAuthorityResponse();
		response.setId("1");

		final List<ResponseError> responseErrors = response.getErrors();

		for (final ResponseError responseError : errors) {
			responseErrors.add(responseError);
		}

		// Expectations
		when(mockAdministrationAuthorityProxy.createAdministrationAuthority(createUpdateAdministrationAuthorityRequest)).thenReturn(response);

		// Execution
		final ResponseEntity<CreateAdministrationAuthorityResponse> responseEntity = classUnderTest
				.createAdministrationAuthority(createUpdateAdministrationAuthorityRequest);

		// Verifications
		assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
		assertEquals("code", responseEntity.getBody().getErrors().get(0).getCode());
		assertEquals("field", responseEntity.getBody().getErrors().get(0).getField());
		assertEquals("resource", responseEntity.getBody().getErrors().get(0).getResource());
		assertEquals("1", responseEntity.getBody().getId());
	}

	/**
	 * Test create administration authority not found.
	 */
	@Test
	public void testCreateAdministrationAuthorityNotFound() {
		// Preparation
		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final ResponseError error = new ResponseError();
		error.setCode("system.code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		final CreateUpdateAdministrationAuthorityRequest createUpdateAdministrationAuthorityRequest = new CreateUpdateAdministrationAuthorityRequest();

		final CreateAdministrationAuthorityResponse response = new CreateAdministrationAuthorityResponse();
		response.setId("1");

		final List<ResponseError> responseErrors = response.getErrors();

		for (final ResponseError responseError : errors) {
			responseErrors.add(responseError);
		}

		// Expectations
		when(mockAdministrationAuthorityProxy.createAdministrationAuthority(createUpdateAdministrationAuthorityRequest)).thenReturn(response);

		// Execution
		final ResponseEntity<CreateAdministrationAuthorityResponse> responseEntity = classUnderTest
				.createAdministrationAuthority(createUpdateAdministrationAuthorityRequest);

		// Verifications
		assertEquals("system.code", responseEntity.getBody().getErrors().get(0).getCode());
		assertEquals("field", responseEntity.getBody().getErrors().get(0).getField());
		assertEquals("resource", responseEntity.getBody().getErrors().get(0).getResource());
		assertEquals("1", responseEntity.getBody().getId());
		assertEquals(HttpStatus.NOT_FOUND, responseEntity.getStatusCode());
	}

	/**
	 * Test update administration authorities errors400.
	 */
	@Test
	public void testUpdateAdministrationAuthoritiesErrors400() {

		/* Prepare Data */
		final CreateUpdateAdministrationAuthorityRequest request = new CreateUpdateAdministrationAuthorityRequest();
		request.setTitle("title");
		request.setAlias("alias");
		request.setDescription("Description 1");
		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final ResponseError error = new ResponseError();
		error.setCode("code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		final AdministrationAuthorityListResource administrationAuthorityListResource = new AdministrationAuthorityListResource();
		administrationAuthorityListResource.getErrors().add(error);

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityProxy.updateAdministrationAuthorities(request, "id", "100"))
				.thenReturn(administrationAuthorityListResource);

		/* Execute */
		final ResponseEntity<AdministrationAuthorityListResource> result = classUnderTest.updateAdministrationAuthorities(request, "id", "100");

		/* Verify */
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
	}

	/**
	 * Test update administration authorities errors404.
	 */
	@Test
	public void testUpdateAdministrationAuthoritiesErrors404() {

		/* Prepare Data */
		final CreateUpdateAdministrationAuthorityRequest request = new CreateUpdateAdministrationAuthorityRequest();
		request.setTitle("title");
		request.setAlias("alias");
		request.setDescription("Description 1");
		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final ResponseError error = new ResponseError();
		error.setCode("system.code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		final AdministrationAuthorityListResource administrationAuthorityListResource = new AdministrationAuthorityListResource();
		administrationAuthorityListResource.getErrors().add(error);

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityProxy.updateAdministrationAuthorities(request, "id", "100"))
				.thenReturn(administrationAuthorityListResource);

		/* Execute */
		final ResponseEntity<AdministrationAuthorityListResource> result = classUnderTest.updateAdministrationAuthorities(request, "id", "100");

		/* Verify */
		assertNotNull(result);
		assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
		assertEquals("system.code", result.getBody().getErrors().get(0).getCode());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
	}

	/**
	 * Test update administration authorities happy path1.
	 */
	@Test
	public void testUpdateAdministrationAuthoritiesHappyPath1() {

		/* Prepare Data */
		final CreateUpdateAdministrationAuthorityRequest request = new CreateUpdateAdministrationAuthorityRequest();
		request.setTitle("title");
		request.setAlias("alias");
		request.setDescription("Description 1");

		final AdministrationAuthorityListResource administrationAuthorityListResource = new AdministrationAuthorityListResource();
		final AdministrationAuthorityResource administrationAuthorityResource = new AdministrationAuthorityResource();
		administrationAuthorityResource.setAlias("alias");
		administrationAuthorityResource.setTitle("title");
		administrationAuthorityResource.setDescription("desc");
		administrationAuthorityResource.setResourceId("100");
		administrationAuthorityResource.setStatus("NEW");
		administrationAuthorityListResource.getEntities().add(administrationAuthorityResource);

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityProxy.updateAdministrationAuthorities(request, "id", "100"))
				.thenReturn(administrationAuthorityListResource);

		/* Execute */
		final ResponseEntity<AdministrationAuthorityListResource> result = classUnderTest.updateAdministrationAuthorities(request, "id", "100");

		assertNotNull(result.getBody());
		assertEquals("alias", result.getBody().getEntities().get(0).getAlias());
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test get administration authorities happy path.
	 */
	@Test
	public void testGetAdministrationAuthoritiesHappyPath() {
		/* Prepare Data */
		final AdministrationAuthorityListResource administrationAuthorityListResource = new AdministrationAuthorityListResource();

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityProxy.getAdministrationAuthorities("id", "100")).thenReturn(administrationAuthorityListResource);

		/* Execute */
		final ResponseEntity<AdministrationAuthorityListResource> result = classUnderTest.getAdministrationAuthorities("id", "100");

		/* Verify */
		Mockito.verify(mockAdministrationAuthorityProxy).getAdministrationAuthorities("id", "100");

		/* Assertions */
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test get administration authorities happy with errors400.
	 */
	@Test
	public void testGetAdministrationAuthoritiesHappyWithErrors400() {
		/* Prepare Data */
		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final ResponseError error = new ResponseError();
		error.setCode("code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		final AdministrationAuthorityListResource administrationAuthorityListResource = new AdministrationAuthorityListResource();
		final List<ResponseError> responseErrors = administrationAuthorityListResource.getErrors();

		for (final ResponseError responseError : errors) {
			responseErrors.add(responseError);
		}

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityProxy.getAdministrationAuthorities("id", "100")).thenReturn(administrationAuthorityListResource);

		/* Execute */
		final ResponseEntity<AdministrationAuthorityListResource> result = classUnderTest.getAdministrationAuthorities("id", "100");

		/* Verify */
		Mockito.verify(mockAdministrationAuthorityProxy).getAdministrationAuthorities("id", "100");

		/* Assertions */
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
	}

	/**
	 * Test get administration authorities happy with errors404.
	 */
	@Test
	public void testGetAdministrationAuthoritiesHappyWithErrors404() {
		/* Prepare Data */
		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final ResponseError error = new ResponseError();
		error.setCode("system.code");
		error.setField("field");
		error.setResource("resource");
		errors.add(error);

		final AdministrationAuthorityListResource administrationAuthorityListResource = new AdministrationAuthorityListResource();

		final List<ResponseError> responseErrors = administrationAuthorityListResource.getErrors();

		for (final ResponseError responseError : errors) {
			responseErrors.add(responseError);
		}

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityProxy.getAdministrationAuthorities("id", "100")).thenReturn(administrationAuthorityListResource);

		/* Execute */
		final ResponseEntity<AdministrationAuthorityListResource> result = classUnderTest.getAdministrationAuthorities("id", "100");

		/* Verify */
		Mockito.verify(mockAdministrationAuthorityProxy).getAdministrationAuthorities("id", "100");

		/* Assertions */
		assertNotNull(result);
		assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
		assertEquals("system.code", result.getBody().getErrors().get(0).getCode());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
	}

	/**
	 * Test remove administration authorities happy path.
	 */
	@Test
	public void testRemoveAdministrationAuthoritiesHappyPath() {

		/* Prepare Data */
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		final List<String> idsToRemove = new ArrayList<String>();
		idsToRemove.add("x");
		entitiesToRemove.setIdsToRemove(idsToRemove);

		final RemoveEntitiesResponse removeAdministrationAuthoritiesResponse = new RemoveEntitiesResponse();
		removeAdministrationAuthoritiesResponse.setResourceType("AdministrationAuthority");

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRemoveProxy.removeAdministrationAuthorities(entitiesToRemove))
				.thenReturn(removeAdministrationAuthoritiesResponse);

		/* Execution */
		final ResponseEntity<RemoveEntitiesResponse> result = classUnderTest.removeAdministrationAuthorities(entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test remove administration authorities with errors.
	 */
	@Test
	public void testRemoveAdministrationAuthoritiesWithErrors() {

		/* Prepare Data */
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		final List<String> idsToRemove = new ArrayList<String>();
		idsToRemove.add("x");
		entitiesToRemove.setIdsToRemove(idsToRemove);

		final RemoveEntitiesResponse removeAdministrationAuthoritiesResponse = new RemoveEntitiesResponse();
		removeAdministrationAuthoritiesResponse.getErrors().add(ResponseError.createError("test", "test", "test"));

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRemoveProxy.removeAdministrationAuthorities(entitiesToRemove))
				.thenReturn(removeAdministrationAuthoritiesResponse);

		/* Execution */
		final ResponseEntity<RemoveEntitiesResponse> result = classUnderTest.removeAdministrationAuthorities(entitiesToRemove);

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
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();

		final HasBindingsResponse hasBindingsResponse = new HasBindingsResponse();
		hasBindingsResponse.setResourceType("AdministrationAuthority");
		hasBindingsResponse.setHasBindings(true);

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRemoveProxy.hasBindings(entitiesToRemove)).thenReturn(hasBindingsResponse);

		/* Execution */
		final ResponseEntity<HasBindingsResponse> result = classUnderTest.hasBindings(entitiesToRemove);

		/* Verification */
		Mockito.verify(mockAdministrationAuthorityRemoveProxy).hasBindings(entitiesToRemove);
		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("AdministrationAuthority", result.getBody().getResourceType());
		assertEquals(true, result.getBody().getHasBindings());
		assertEquals(0, result.getBody().getErrors().size());
	}

	/**
	 * Test has bindings with errors.
	 */
	@Test
	public void testHasBindingsWithErrors() {

		/* Prepare Data */
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();

		final HasBindingsResponse hasBindingsResponse = new HasBindingsResponse();
		hasBindingsResponse.setResourceType("AdministrationAuthority");
		hasBindingsResponse.setHasBindings(false);
		hasBindingsResponse.getErrors().add(ResponseError.createError("resource", "field", "code"));

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRemoveProxy.hasBindings(entitiesToRemove)).thenReturn(hasBindingsResponse);

		/* Execution */
		final ResponseEntity<HasBindingsResponse> result = classUnderTest.hasBindings(entitiesToRemove);

		/* Verification */
		Mockito.verify(mockAdministrationAuthorityRemoveProxy).hasBindings(entitiesToRemove);
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("AdministrationAuthority", result.getBody().getResourceType());
		assertEquals(false, result.getBody().getHasBindings());
		assertEquals(1, result.getBody().getErrors().size());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
	}

	/**
	 * Test lock administration authorities happy path.
	 */
	@Test
	public void testLockAdministrationAuthoritiesHappyPath() {
		/* Prepare Data */
		final EntitiesToLock entitiesToLock = new EntitiesToLock();

		final LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("AdministrationAuthority");

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityLockProxy.lockAdministrationAuthorities(entitiesToLock)).thenReturn(lockEntitiesResponse);

		/* Execution */
		final ResponseEntity<LockEntitiesResponse> result = classUnderTest.lockAdministrationAuthorities(entitiesToLock);

		/* Verification */
		Mockito.verify(mockAdministrationAuthorityLockProxy).lockAdministrationAuthorities(entitiesToLock);

		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("AdministrationAuthority", result.getBody().getResourceType());
		assertEquals(0, result.getBody().getErrors().size());
	}

	/**
	 * Test lock administration authorities with errors.
	 */
	@Test
	public void testLockAdministrationAuthoritiesWithErrors() {
		/* Prepare Data */
		final EntitiesToLock entitiesToLock = new EntitiesToLock();

		final LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("AdministrationAuthority");
		lockEntitiesResponse.setNumberOfEntitiesNotFound(1);
		lockEntitiesResponse.getErrors().add(ResponseError.createError("resource", "field", "code"));

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityLockProxy.lockAdministrationAuthorities(entitiesToLock)).thenReturn(lockEntitiesResponse);

		/* Execution */
		final ResponseEntity<LockEntitiesResponse> result = classUnderTest.lockAdministrationAuthorities(entitiesToLock);

		/* Verification */
		Mockito.verify(mockAdministrationAuthorityLockProxy).lockAdministrationAuthorities(entitiesToLock);

		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("AdministrationAuthority", result.getBody().getResourceType());
		assertEquals(1, result.getBody().getNumberOfEntitiesNotFound());
		assertEquals(1, result.getBody().getErrors().size());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
	}

}
