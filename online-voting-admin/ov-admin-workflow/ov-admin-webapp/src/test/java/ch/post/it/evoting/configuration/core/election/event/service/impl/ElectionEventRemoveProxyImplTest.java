/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.election.event.service.impl;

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

import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventRemoveService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.bean.HasBindingsResponse;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.ElectionEventResource;

/**
 * The Class ElectionEventRemoveProxyImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class ElectionEventRemoveProxyImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ElectionEventRemoveProxyImpl classUnderTest = new ElectionEventRemoveProxyImpl();

	/**
	 * The mock election event remove service.
	 */
	@Mock
	private ElectionEventRemoveService mockElectionEventRemoveService;

	/**
	 * The mock election event service.
	 */
	@Mock
	private ElectionEventService mockElectionEventService;

	/**
	 * The mock election event repository.
	 */
	@Mock
	private ElectionEventRepository mockElectionEventRepository;

	/**
	 * Test has bindings happy path.
	 */
	@Test
	public void testHasBindingsHappyPath() {

		/* Preparation */
		List<String> electionEventsToRemove = new ArrayList<String>();
		EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(electionEventsToRemove);

		HasBindingsData hasBindingsData = new HasBindingsData();

		/* Expectations */
		Mockito.when(mockElectionEventRemoveService.hasBindings(electionEventsToRemove)).thenReturn(hasBindingsData);

		/* Execution */
		HasBindingsResponse result = classUnderTest.hasBindings(entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(0, result.getErrors().size());
		assertEquals("ElectionEvent", result.getResourceType());

		Mockito.verify(mockElectionEventRemoveService).hasBindings(electionEventsToRemove);
	}

	/**
	 * Test has bindings with errors.
	 */
	@Test
	public void testHasBindingsWithErrors() {
		/* Preparation */
		List<String> electionEventsToRemove = new ArrayList<String>();
		EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(electionEventsToRemove);

		HasBindingsData hasBindingsData = new HasBindingsData();
		hasBindingsData.getErrors().add(ResponseError.createError("resource", "field", "code"));

		/* Expectations */
		Mockito.when(mockElectionEventRemoveService.hasBindings(electionEventsToRemove)).thenReturn(hasBindingsData);

		/* Execution */
		HasBindingsResponse result = classUnderTest.hasBindings(entitiesToRemove);

		/* Verification */
		Mockito.verify(mockElectionEventRemoveService).hasBindings(entitiesToRemove.getIdsToRemove());

		assertNotNull(result);
		assertEquals(1, result.getErrors().size());
		assertEquals("ElectionEvent", result.getResourceType());
		assertEquals("resource", result.getErrors().get(0).getResource());
		assertEquals("field", result.getErrors().get(0).getField());
		assertEquals("code", result.getErrors().get(0).getCode());
	}

	/**
	 * Test remove election events happy path.
	 */
	@Test
	public void testRemoveElectionEventsHappyPath() {

		/* Preparation */
		List<String> idsToRemove = new ArrayList<String>();
		idsToRemove.add("x");
		EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(idsToRemove);

		List<String> notDeleted = new ArrayList<String>();

		ElectionEvent ee = new ElectionEvent();
		ee.setId("x");
		ee.setStatus(Status.NEW);

		ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getElectionEvents().add(ee);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById("x")).thenReturn(electionEventData);

		Mockito.when(mockElectionEventRemoveService.deleteElectionEvents(idsToRemove)).thenReturn(notDeleted);

		/* Execution */
		RemoveEntitiesResponse result = classUnderTest.removeElectionEvents(entitiesToRemove);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById("x");

		Mockito.verify(mockElectionEventRemoveService).deleteElectionEvents(idsToRemove);

		assertNotNull(result);
	}

	/**
	 * Test remove election events not removed.
	 */
	@Test
	public void testRemoveElectionEventsNotRemoved() {

		/* Preparation */
		List<String> idsToRemove = new ArrayList<String>();
		idsToRemove.add("x");
		EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(idsToRemove);

		List<String> notDeleted = new ArrayList<String>();
		notDeleted.add("x");

		ElectionEventResource electionEventResource = new ElectionEventResource();
		electionEventResource.setResourceId("x");

		List<ElectionEventResource> electionEventResources = new ArrayList<ElectionEventResource>();
		electionEventResources.add(electionEventResource);

		ElectionEvent ee = new ElectionEvent();
		ee.setId("x");
		ee.setStatus(Status.NEW);

		ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getElectionEvents().add(ee);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById("x")).thenReturn(electionEventData);

		Mockito.when(mockElectionEventRemoveService.deleteElectionEvents(idsToRemove)).thenReturn(notDeleted);

		/* Execution */
		RemoveEntitiesResponse result = classUnderTest.removeElectionEvents(entitiesToRemove);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById("x");

		Mockito.verify(mockElectionEventRemoveService).deleteElectionEvents(idsToRemove);

		assertNotNull(result);
		assertEquals(1, result.getIdsNotDeleted().size());
	}

	/**
	 * Test remove election events not removed because is locked.
	 */
	@Test
	public void testRemoveElectionEventsNotRemovedBecauseIsLocked() {

		/* Preparation */
		List<String> idsToRemove = new ArrayList<String>();
		idsToRemove.add("x");
		EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(idsToRemove);

		List<String> notDeleted = new ArrayList<String>();
		notDeleted.add("x");

		ElectionEventResource electionEventResource = new ElectionEventResource();
		electionEventResource.setResourceId("x");

		List<ElectionEventResource> electionEventResources = new ArrayList<ElectionEventResource>();
		electionEventResources.add(electionEventResource);

		ElectionEvent ee = new ElectionEvent();
		ee.setId("x");
		ee.setStatus(Status.LOCKED);

		ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getElectionEvents().add(ee);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById("x")).thenReturn(electionEventData);

		/* Execution */
		RemoveEntitiesResponse result = classUnderTest.removeElectionEvents(entitiesToRemove);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById("x");

		assertNotNull(result);
		assertEquals(1, result.getIdsNotDeleted().size());
	}

	/**
	 * Test remove election events not removed because is locked and ignore error.
	 */
	@Test
	public void testRemoveElectionEventsNotRemovedBecauseIsLockedAndIgnoreError() {

		/* Preparation */
		List<String> idsToRemove = new ArrayList<String>();
		idsToRemove.add("x");
		EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(idsToRemove);
		entitiesToRemove.setIgnoreLocked(true);

		List<String> notDeleted = new ArrayList<String>();
		notDeleted.add("x");

		ElectionEventResource electionEventResource = new ElectionEventResource();
		electionEventResource.setResourceId("x");

		List<ElectionEventResource> electionEventResources = new ArrayList<ElectionEventResource>();
		electionEventResources.add(electionEventResource);

		ElectionEvent ee = new ElectionEvent();
		ee.setId("x");
		ee.setStatus(Status.LOCKED);

		ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getElectionEvents().add(ee);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById("x")).thenReturn(electionEventData);

		Mockito.when(mockElectionEventRemoveService.deleteElectionEvents(idsToRemove)).thenReturn(notDeleted);

		/* Execution */
		RemoveEntitiesResponse result = classUnderTest.removeElectionEvents(entitiesToRemove);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById("x");

		Mockito.verify(mockElectionEventRemoveService).deleteElectionEvents(idsToRemove);

		assertNotNull(result);
		assertEquals(1, result.getIdsNotDeleted().size());
	}

}
