/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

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

import ch.post.it.evoting.backoffice.election.information.authority.service.AdministrationAuthorityRemoveService;
import ch.post.it.evoting.backoffice.election.information.authority.service.AdministrationAuthorityService;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.AdministrationAuthorityData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.AdministrationAuthorityRepository;
import ch.post.it.evoting.configuration.core.authority.service.AdministrationAuthorityRemoveProxy;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.bean.HasBindingsResponse;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;

/**
 * The Class AdministrationAuthorityRemoveProxyImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class AdministrationAuthorityRemoveProxyImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final AdministrationAuthorityRemoveProxy classUnderTest = new AdministrationAuthorityRemoveProxyImpl();

	/**
	 * The mock administration authority remove service.
	 */
	@Mock
	private AdministrationAuthorityRemoveService mockAdministrationAuthorityRemoveService;

	/**
	 * The mock election event service.
	 */
	@Mock
	private ElectionEventService mockElectionEventService;

	/**
	 * The mock election event service.
	 */
	@Mock
	private AdministrationAuthorityService mockAdministrationAuthorityService;

	/**
	 * The mock field strictness validator.
	 */
	@Mock
	private FieldStrictnessValidator mockFieldStrictnessValidator;

	/**
	 * The mock administration authority repository.
	 */
	@Mock
	private AdministrationAuthorityRepository mockAdministrationAuthorityRepository;

	/**
	 * Test remove election events happy path.
	 */
	@Test
	public void testRemoveAdministrationAuthoritiesHappyPath() {

		/* Preparation */
		final List<String> administrationAuthoritiesToRemove = new ArrayList<String>();
		administrationAuthoritiesToRemove.add("a");
		administrationAuthoritiesToRemove.add("b");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(administrationAuthoritiesToRemove);

		final AdministrationAuthorityData administrationAuthorityDataA = new AdministrationAuthorityData();
		final AdministrationAuthority administrationAuthorityA = new AdministrationAuthority();
		administrationAuthorityA.setId("a");
		administrationAuthorityA.setStatus(Status.NEW);
		final AdministrationAuthorityData administrationAuthorityDataB = new AdministrationAuthorityData();
		final AdministrationAuthority administrationAuthorityB = new AdministrationAuthority();
		administrationAuthorityB.setId("b");
		administrationAuthorityB.setStatus(Status.NEW);

		administrationAuthorityDataA.getAdministrationAuthorities().add(administrationAuthorityA);
		administrationAuthorityDataB.getAdministrationAuthorities().add(administrationAuthorityB);

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeAdministrationAuthoritiesResponse = new RemoveEntitiesResponse();
		removeAdministrationAuthoritiesResponse.setErrors(errors);
		removeAdministrationAuthoritiesResponse.setResourceType("AdministrationAuthority");

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRemoveService.deleteAdministrationAuthorities(administrationAuthoritiesToRemove))
				.thenReturn(removeAdministrationAuthoritiesResponse);

		Mockito.when(mockAdministrationAuthorityService.getAdministrationAuthorityById("a")).thenReturn(administrationAuthorityDataA);

		Mockito.when(mockAdministrationAuthorityService.getAdministrationAuthorityById("b")).thenReturn(administrationAuthorityDataB);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeAdministrationAuthorities(entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(0, result.getErrors().size());
		assertEquals("AdministrationAuthority", result.getResourceType());

		Mockito.verify(mockAdministrationAuthorityRemoveService).deleteAdministrationAuthorities(administrationAuthoritiesToRemove);

		Mockito.verify(mockAdministrationAuthorityService).getAdministrationAuthorityById("a");

		Mockito.verify(mockAdministrationAuthorityService).getAdministrationAuthorityById("b");

	}

	/**
	 * Test remove election events with locked election events from list.
	 */
	@Test
	public void testRemoveAdministrationAuthoritiesWithLockedElectionEventsFromList() {

		/* Preparation */
		final List<String> administrationAuthoritiesToRemove = new ArrayList<String>();
		administrationAuthoritiesToRemove.add("a");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(administrationAuthoritiesToRemove);
		entitiesToRemove.setIgnoreLocked(true);

		final AdministrationAuthorityData administrationAuthorityDataA = new AdministrationAuthorityData();

		final ElectionEvent eeA = new ElectionEvent();
		eeA.setStatus(Status.LOCKED);
		final AdministrationAuthority administrationAuthorityA = new AdministrationAuthority();
		administrationAuthorityA.setId("a");
		administrationAuthorityA.setStatus(Status.NEW);
		administrationAuthorityA.getElectionEvents().add(eeA);

		administrationAuthorityDataA.getAdministrationAuthorities().add(administrationAuthorityA);

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeAdministrationAuthoritiesResponse = new RemoveEntitiesResponse();
		removeAdministrationAuthoritiesResponse.setErrors(errors);
		removeAdministrationAuthoritiesResponse.setResourceType("AdministrationAuthority");

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRemoveService.deleteAdministrationAuthorities(administrationAuthoritiesToRemove))
				.thenReturn(removeAdministrationAuthoritiesResponse);

		Mockito.when(mockAdministrationAuthorityService.getAdministrationAuthorityById("a")).thenReturn(administrationAuthorityDataA);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeAdministrationAuthorities(entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(0, result.getErrors().size());
		assertEquals("AdministrationAuthority", result.getResourceType());

		Mockito.verify(mockAdministrationAuthorityRemoveService).deleteAdministrationAuthorities(administrationAuthoritiesToRemove);

		Mockito.verify(mockAdministrationAuthorityService).getAdministrationAuthorityById("a");

	}

	/**
	 * Test remove election events with and without locked election events from list.
	 */
	@Test
	public void testRemoveAdministrationAuthoritiesWithAndWithoutLockedElectionEventsFromList() {

		/* Preparation */
		final List<String> administrationAuthoritiesToRemove = new ArrayList<String>();
		administrationAuthoritiesToRemove.add("a");
		administrationAuthoritiesToRemove.add("b");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(administrationAuthoritiesToRemove);
		entitiesToRemove.setIgnoreLocked(true);

		final AdministrationAuthorityData administrationAuthorityDataA = new AdministrationAuthorityData();

		final ElectionEvent eeA = new ElectionEvent();
		eeA.setStatus(Status.LOCKED);
		final AdministrationAuthority administrationAuthorityA = new AdministrationAuthority();
		administrationAuthorityA.setId("a");
		administrationAuthorityA.setStatus(Status.NEW);
		administrationAuthorityA.getElectionEvents().add(eeA);

		administrationAuthorityDataA.getAdministrationAuthorities().add(administrationAuthorityA);

		final AdministrationAuthorityData administrationAuthorityDataB = new AdministrationAuthorityData();

		final ElectionEvent eeB = new ElectionEvent();
		eeB.setStatus(Status.NEW);
		final AdministrationAuthority administrationAuthorityB = new AdministrationAuthority();
		administrationAuthorityB.setId("b");
		administrationAuthorityB.setStatus(Status.NEW);
		administrationAuthorityB.getElectionEvents().add(eeB);

		administrationAuthorityDataB.getAdministrationAuthorities().add(administrationAuthorityB);

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeAdministrationAuthoritiesResponse = new RemoveEntitiesResponse();
		removeAdministrationAuthoritiesResponse.setErrors(errors);
		removeAdministrationAuthoritiesResponse.setResourceType("AdministrationAuthority");

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRemoveService.deleteAdministrationAuthorities(administrationAuthoritiesToRemove))
				.thenReturn(removeAdministrationAuthoritiesResponse);

		Mockito.when(mockAdministrationAuthorityService.getAdministrationAuthorityById("a")).thenReturn(administrationAuthorityDataA);

		Mockito.when(mockAdministrationAuthorityService.getAdministrationAuthorityById("b")).thenReturn(administrationAuthorityDataB);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeAdministrationAuthorities(entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(0, result.getErrors().size());
		assertEquals("AdministrationAuthority", result.getResourceType());

		Mockito.verify(mockAdministrationAuthorityRemoveService).deleteAdministrationAuthorities(administrationAuthoritiesToRemove);

		Mockito.verify(mockAdministrationAuthorityService).getAdministrationAuthorityById("a");

		Mockito.verify(mockAdministrationAuthorityService).getAdministrationAuthorityById("b");

	}

	/**
	 * Test remove election events with locked election events from form.
	 */
	@Test
	public void testRemoveAdministrationAuthoritiesWithLockedElectionEventsFromForm() {

		/* Preparation */
		final List<String> administrationAuthoritiesToRemove = new ArrayList<String>();
		administrationAuthoritiesToRemove.add("a");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(administrationAuthoritiesToRemove);
		entitiesToRemove.setIgnoreLocked(false);

		final ElectionEvent eeA = new ElectionEvent();
		eeA.setStatus(Status.LOCKED);

		final AdministrationAuthorityData administrationAuthorityDataA = new AdministrationAuthorityData();
		final AdministrationAuthority administrationAuthorityA = new AdministrationAuthority();
		administrationAuthorityA.setId("a");
		administrationAuthorityA.setStatus(Status.NEW);
		administrationAuthorityA.getElectionEvents().add(eeA);

		administrationAuthorityDataA.getAdministrationAuthorities().add(administrationAuthorityA);

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeAdministrationAuthoritiesResponse = new RemoveEntitiesResponse();
		removeAdministrationAuthoritiesResponse.setErrors(errors);
		removeAdministrationAuthoritiesResponse.setResourceType("AdministrationAuthority");

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityService.getAdministrationAuthorityById("a")).thenReturn(administrationAuthorityDataA);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeAdministrationAuthorities(entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(1, result.getErrors().size());
		assertEquals("AdministrationAuthority", result.getResourceType());
		assertEquals("AdministrationAuthority", result.getErrors().get(0).getResource());
		assertEquals("id", result.getErrors().get(0).getField());
		assertEquals("a", result.getErrors().get(0).getValue());
		assertEquals("administrationAuthority.cannot.delete.locked.electionEvents", result.getErrors().get(0).getCode());

		Mockito.verify(mockAdministrationAuthorityRemoveService, Mockito.never()).deleteAdministrationAuthorities(administrationAuthoritiesToRemove);

		Mockito.verify(mockAdministrationAuthorityService).getAdministrationAuthorityById("a");

	}

	/**
	 * Test remove election events with lock and ignore false.
	 */
	@Test
	public void testRemoveAdministrationAuthoritiesWithLockAndIgnoreFalse() {

		/* Preparation */
		final List<String> administrationAuthoritiesToRemove = new ArrayList<String>();
		administrationAuthoritiesToRemove.add("a");
		administrationAuthoritiesToRemove.add("b");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(administrationAuthoritiesToRemove);

		final AdministrationAuthorityData administrationAuthorityDataA = new AdministrationAuthorityData();
		final AdministrationAuthority administrationAuthorityA = new AdministrationAuthority();
		administrationAuthorityA.setId("a");
		administrationAuthorityA.setStatus(Status.NEW);
		final AdministrationAuthorityData administrationAuthorityDataB = new AdministrationAuthorityData();
		final AdministrationAuthority administrationAuthorityB = new AdministrationAuthority();
		administrationAuthorityB.setId("b");
		administrationAuthorityB.setStatus(Status.LOCKED);

		administrationAuthorityDataA.getAdministrationAuthorities().add(administrationAuthorityA);
		administrationAuthorityDataB.getAdministrationAuthorities().add(administrationAuthorityB);

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeAdministrationAuthoritiesResponse = new RemoveEntitiesResponse();
		removeAdministrationAuthoritiesResponse.setErrors(errors);
		removeAdministrationAuthoritiesResponse.setResourceType("AdministrationAuthority");

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityService.getAdministrationAuthorityById("a")).thenReturn(administrationAuthorityDataA);

		Mockito.when(mockAdministrationAuthorityService.getAdministrationAuthorityById("b")).thenReturn(administrationAuthorityDataB);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeAdministrationAuthorities(entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(1, result.getErrors().size());
		assertEquals("AdministrationAuthority", result.getResourceType());

		Mockito.verify(mockAdministrationAuthorityService).getAdministrationAuthorityById("a");

		Mockito.verify(mockAdministrationAuthorityService).getAdministrationAuthorityById("b");

	}

	/**
	 * Test has bindings happy path.
	 */
	@Test
	public void testHasBindingsHappyPath() {

		/* Preparation */
		final List<String> administrationAuthoritiesToRemove = new ArrayList<String>();
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(administrationAuthoritiesToRemove);

		final HasBindingsData hasBindingsData = new HasBindingsData();

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRemoveService.hasBindings(administrationAuthoritiesToRemove)).thenReturn(hasBindingsData);

		/* Execution */
		final HasBindingsResponse result = classUnderTest.hasBindings(entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(0, result.getErrors().size());
		assertEquals("AdministrationAuthority", result.getResourceType());

		Mockito.verify(mockAdministrationAuthorityRemoveService).hasBindings(administrationAuthoritiesToRemove);
	}

	/**
	 * Test has bindings with errors.
	 */
	@Test
	public void testHasBindingsWithErrors() {

		/* Preparation */
		final List<String> administrationAuthoritiesToRemove = new ArrayList<String>();
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(administrationAuthoritiesToRemove);

		final HasBindingsData hasBindingsData = new HasBindingsData();
		hasBindingsData.getErrors().add(ResponseError.createError("resource", "field", "code"));

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRemoveService.hasBindings(administrationAuthoritiesToRemove)).thenReturn(hasBindingsData);

		/* Execution */
		final HasBindingsResponse result = classUnderTest.hasBindings(entitiesToRemove);

		/* Verification */
		Mockito.verify(mockAdministrationAuthorityRemoveService).hasBindings(administrationAuthoritiesToRemove);

		assertNotNull(result);
		assertEquals(1, result.getErrors().size());
		assertEquals("AdministrationAuthority", result.getResourceType());
		assertEquals("resource", result.getErrors().get(0).getResource());
		assertEquals("field", result.getErrors().get(0).getField());
		assertEquals("code", result.getErrors().get(0).getCode());
	}

}
