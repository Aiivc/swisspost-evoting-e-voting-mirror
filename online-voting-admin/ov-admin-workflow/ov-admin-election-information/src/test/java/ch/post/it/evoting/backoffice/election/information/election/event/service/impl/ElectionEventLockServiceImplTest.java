/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.event.service.impl;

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

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventLockService;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;

/**
 * The Class ElectionEventLockServiceImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class ElectionEventLockServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ElectionEventLockService classUnderTest = new ElectionEventLockServiceImpl();

	/**
	 * The mock election event repository.
	 */
	@Mock
	private ElectionEventRepository mockElectionEventRepository;

	/**
	 * Test lock election events happy path.
	 */
	@Test
	public void testLockElectionEventsHappyPath() {

		/* Preparation */
		final List<String> electionEventsToLock = new ArrayList<String>();
		electionEventsToLock.add("a");

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final List<ElectionEvent> electionEvents = new ArrayList<ElectionEvent>();
		electionEvents.add(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findAllById(electionEventsToLock)).thenReturn(electionEvents);

		/* Execution */
		final LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockElectionEvents(electionEventsToLock);

		/* Verification */
		Mockito.verify(mockElectionEventRepository).findAllById(electionEventsToLock);
		Mockito.verify(mockElectionEventRepository).save(electionEvent);

		assertNotNull(lockEntitiesResponse);
		assertEquals(1, lockEntitiesResponse.getNumberOfEntitiesLocked());
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(0, lockEntitiesResponse.getErrors().size());
		assertEquals("ElectionEvent", lockEntitiesResponse.getResourceType());
	}

	public void testLockElectionEventsAlreadyLocked() {

		/* Preparation */
		final List<String> electionEventsToLock = new ArrayList<String>();
		electionEventsToLock.add("a");

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final List<ElectionEvent> electionEvents = new ArrayList<ElectionEvent>();
		electionEvents.add(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findAllById(electionEventsToLock)).thenReturn(electionEvents);

		/* Execution */
		final LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockElectionEvents(electionEventsToLock);

		/* Verification */
		Mockito.verify(mockElectionEventRepository).findAllById(electionEventsToLock);

		assertNotNull(lockEntitiesResponse);
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesLocked());
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(0, lockEntitiesResponse.getErrors().size());
		assertEquals("ElectionEvent", lockEntitiesResponse.getResourceType());
	}

}
