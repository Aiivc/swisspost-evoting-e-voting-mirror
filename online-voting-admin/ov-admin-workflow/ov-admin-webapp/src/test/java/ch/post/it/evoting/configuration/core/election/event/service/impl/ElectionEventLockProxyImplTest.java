/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.election.event.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.contrib.java.lang.system.EnvironmentVariables;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventLockService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;
import ch.post.it.evoting.configuration.core.election.event.service.ElectionEventLockProxy;

/**
 * The Class ElectionEventLockProxyImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class ElectionEventLockProxyImplTest {

	@ClassRule
	public static EnvironmentVariables ENVIRONMENT_VARIABLES = new EnvironmentVariables();
	/**
	 * The class under test.
	 */
	@InjectMocks
	private ElectionEventLockProxyImpl classUnderTest;
	/**
	 * The mock election event service.
	 */
	@Mock
	private ElectionEventService mockElectionEventService;
	/**
	 * The mock election event lock service.
	 */
	@Mock
	private ElectionEventLockService mockElectionEventLockService;
	/**
	 * The mock election event repository.
	 */
	@Mock
	private ElectionEventRepository mockElectionEventRepository;

	/**
	 * Setup.
	 */
	@BeforeClass
	public static void setupOnce() {
		ENVIRONMENT_VARIABLES.set("LOCKED_IGNORE_STRATEGY", "false");
	}

	/**
	 * Test lock election events happy path.
	 */
	@Test
	public void testLockElectionEventsHappyPath() {

		/* Preparations */
		final LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("ElectionEvent");

		final String electionEventId = "1";
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("1");

		final AdministrationAuthority aa1 = new AdministrationAuthority();
		aa1.setStatus(Status.LOCKED);

		final ElectionEvent ee1 = new ElectionEvent();
		ee1.setAdministrationAuthority(aa1);

		final ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getElectionEvents().add(ee1);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockElectionEventService.getElectionEventById("1")).thenReturn(electionEventData);

		Mockito.when(mockElectionEventLockService.lockElectionEvents(entitiesToLock.getIdsToLock())).thenReturn(lockEntitiesResponse);

		/* Execution */
		final LockEntitiesResponse result = classUnderTest.lockElectionEvents(entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockElectionEventService).getElectionEventById("1");

		Mockito.verify(mockElectionEventLockService).lockElectionEvents(entitiesToLock.getIdsToLock());

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(0, result.getErrors().size());
		assertEquals("ElectionEvent", result.getResourceType());
	}

	/**
	 * Test lock election events administration authority not locked from form.
	 */
	@Test
	public void testLockElectionEventsAdministrationAuthorityNotLockedFromForm() {

		/* Preparations */
		final LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("ElectionEvent");

		final String electionEventId = "1";
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("1");

		final ElectionEventData electionEventData = new ElectionEventData();

		final AdministrationAuthority aa1 = new AdministrationAuthority();
		aa1.setStatus(Status.NEW);

		final ElectionEvent ee1 = new ElectionEvent();
		ee1.setAdministrationAuthority(aa1);

		final ElectionEventData ElectionEventData = new ElectionEventData();
		ElectionEventData.getElectionEvents().add(ee1);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockElectionEventService.getElectionEventById("1")).thenReturn(ElectionEventData);

		/* Execution */
		final LockEntitiesResponse result = classUnderTest.lockElectionEvents(entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockElectionEventService).getElectionEventById("1");

		Mockito.verify(mockElectionEventLockService, Mockito.never()).lockElectionEvents(entitiesToLock.getIdsToLock());

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(1, result.getNumberOfEntitiesNotReady());
		assertEquals(null, result.getResourceType());
		assertEquals(1, result.getErrors().size());
		assertEquals("ElectionEvent", result.getErrors().get(0).getResource());
		assertEquals("administrationAuthority", result.getErrors().get(0).getField());
		assertEquals("cannot.lock.electionEvent.without.locked.bound.administrationAuthority", result.getErrors().get(0).getCode());
	}

	/**
	 * Test lock election events invalid id ignore true.
	 */
	@Test
	public void testLockElectionEventsInvalidIdIgnoreTrue() {

		/* Preparations */
		final LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("ElectionEvent");

		final String electionEventId = "1";
		final EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("1");
		entitiesToLock.setIgnoreDeleted(true);

		final ElectionEventData electionEventData = new ElectionEventData();

		electionEventData.getErrors().add(ResponseError.createError("test1", "test2", "test3"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockElectionEventService.getElectionEventById("1")).thenReturn(electionEventData);

		Mockito.when(mockElectionEventLockService.lockElectionEvents(entitiesToLock.getIdsToLock())).thenReturn(lockEntitiesResponse);

		/* Execution */
		final LockEntitiesResponse result = classUnderTest.lockElectionEvents(entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockElectionEventService).getElectionEventById("1");

		Mockito.verify(mockElectionEventLockService).lockElectionEvents(entitiesToLock.getIdsToLock());

		assertNotNull(result);
		assertEquals(1, result.getNumberOfEntitiesNotFound());
		assertEquals(0, result.getErrors().size());
		assertEquals("ElectionEvent", result.getResourceType());
	}

	/**
	 * Test lock election events invalid election event id.
	 */
	@Test
	public void testLockElectionEventsInvalidElectionEventId() {

		/* Preparations */
		final String electionEventId = "1";
		final EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("1");

		final ElectionEventData electionEventData = new ElectionEventData();

		electionEventData.getErrors().add(ResponseError.createError("test1", "test2", "test3"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockElectionEventService.getElectionEventById("1")).thenReturn(electionEventData);

		/* Execution */
		final LockEntitiesResponse result = classUnderTest.lockElectionEvents(entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockElectionEventService).getElectionEventById("1");

		assertNotNull(result);
		assertEquals(1, result.getNumberOfEntitiesNotFound());
		assertEquals(1, result.getErrors().size());
		assertEquals("ElectionEvent", result.getErrors().get(0).getResource());
		assertEquals("id", result.getErrors().get(0).getField());
		assertEquals("electionEvent.cannot.lock.invalid.id", result.getErrors().get(0).getCode());
		assertEquals(null, result.getResourceType());
	}

}
