/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballot.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotLockService;
import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotService;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ContestRepository;
import ch.post.it.evoting.configuration.core.ballot.service.BallotLockProxy;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;

/**
 * The Class BallotLockProxyImplTest.
 */
public class BallotLockProxyImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private BallotLockProxy classUnderTest;

	/**
	 * The mock election event service.
	 */
	@Mock
	private ElectionEventService mockElectionEventService;

	/**
	 * The mock ballot service.
	 */
	@Mock
	private BallotService mockBallotService;

	/**
	 * The mock ballot lock service.
	 */
	@Mock
	private BallotLockService mockBallotLockService;

	/**
	 * The mock contest repository.
	 */
	@Mock
	private ContestRepository mockContestRepository;

	/**
	 * The mock field strictness validator.
	 */
	@Mock
	private FieldStrictnessValidator mockFieldStrictnessValidator;

	/**
	 * The mock ballot repository.
	 */
	@Mock
	private BallotRepository mockBallotRepository;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		classUnderTest = new BallotLockProxyImpl();
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test lock ballots happy path.
	 */
	@Test
	public void testLockBallotsHappyPath() {

		/* Preparations */
		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("Ballot");

		String electionEventId = "1";
		EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("bId1");

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getElectionEvents().add(electionEvent);

		Ballot b1 = new Ballot();
		b1.setId("bId1");
		b1.setElectionEvent(electionEvent);

		BallotData ballotData = new BallotData();
		ballotData.getBallots().add(b1);

		Contest c1 = new Contest();
		c1.setStatus(Status.LOCKED);
		Contest c2 = new Contest();
		c2.setStatus(Status.LOCKED);

		List<Contest> boundContests = new ArrayList<Contest>();
		boundContests.add(c1);
		boundContests.add(c2);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
		Mockito.when(mockBallotService.getBallotById("bId1")).thenReturn(ballotData);
		Mockito.when(mockBallotLockService.lockBallots(electionEventId, entitiesToLock.getIdsToLock())).thenReturn(lockEntitiesResponse);
		Mockito.when(mockContestRepository.findBoundToSpecificBallotContests("bId1")).thenReturn(boundContests);

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockBallots(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);
		Mockito.verify(mockBallotService, Mockito.atLeastOnce()).getBallotById("bId1");
		Mockito.verify(mockBallotLockService).lockBallots(electionEventId, entitiesToLock.getIdsToLock());
		Mockito.verify(mockContestRepository).findBoundToSpecificBallotContests("bId1");

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(0, result.getNumberOfEntitiesNotReady());
		assertEquals(0, result.getErrors().size());
		assertEquals("Ballot", result.getResourceType());
	}

	/**
	 * Test lock ballots election event does not exist.
	 */
	@Test
	public void testLockBallotsElectionEventDoesNotExist() {

		/* Preparations */
		String electionEventId = "1";
		EntitiesToLock entitiesToLock = new EntitiesToLock();

		ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getErrors().add(ResponseError.createError("resource", "field", "code"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockBallots(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);
		Mockito.verify(mockBallotLockService, Mockito.never()).lockBallots(electionEventId, entitiesToLock.getIdsToLock());

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(0, result.getNumberOfEntitiesNotReady());
		assertEquals(1, result.getErrors().size());
		assertEquals("resource", result.getErrors().get(0).getResource());
		assertEquals("field", result.getErrors().get(0).getField());
		assertEquals("code", result.getErrors().get(0).getCode());
		assertEquals(null, result.getResourceType());
	}

	/**
	 * Test lock ballots from different election event.
	 */
	@Test
	public void testLockBallotsFromDifferentElectionEvent() {

		/* Preparations */
		EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("bId1");

		String electionEventId = "1";

		ElectionEventData electionEventData = new ElectionEventData();

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("differentId");

		Ballot b1 = new Ballot();
		b1.setId("bId1");
		b1.setElectionEvent(electionEvent);

		BallotData ballotData = new BallotData();
		ballotData.getBallots().add(b1);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotService.getBallotById("bId1")).thenReturn(ballotData);

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockBallots(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);
		Mockito.verify(mockBallotLockService, Mockito.never()).lockBallots(electionEventId, entitiesToLock.getIdsToLock());

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(0, result.getNumberOfEntitiesNotReady());
		assertEquals(1, result.getErrors().size());
		assertEquals("Ballot", result.getErrors().get(0).getResource());
		assertEquals("id", result.getErrors().get(0).getField());
		assertEquals("bId1", result.getErrors().get(0).getValue());
		assertEquals("system.invalid.election.event.id.for.ballot", result.getErrors().get(0).getCode());
		assertEquals(null, result.getResourceType());
	}

	/**
	 * Test lock ballots invalid ballot id.
	 */
	@Test
	public void testLockBallotsInvalidBallotId() {

		/* Preparations */
		String electionEventId = "1";
		EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("a");

		ElectionEventData electionEventData = new ElectionEventData();

		BallotData ballotData = new BallotData();
		ballotData.getErrors().add(ResponseError.createError("test1", "test2", "test3"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
		Mockito.when(mockBallotService.getBallotById("a")).thenReturn(ballotData);

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockBallots(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);
		Mockito.verify(mockBallotService, Mockito.atLeastOnce()).getBallotById("a");
		Mockito.verify(mockBallotLockService, Mockito.never()).lockBallots(electionEventId, entitiesToLock.getIdsToLock());

		assertNotNull(result);
		assertEquals(1, result.getNumberOfEntitiesNotFound());
		assertEquals(0, result.getNumberOfEntitiesNotReady());
		assertEquals(1, result.getErrors().size());
		assertEquals("Ballot", result.getErrors().get(0).getResource());
		assertEquals("id", result.getErrors().get(0).getField());
		assertEquals("ballot.cannot.lock.invalid.id", result.getErrors().get(0).getCode());
		assertEquals(null, result.getResourceType());
	}

	/**
	 * Test lock ballots invalid id ignore true.
	 */
	@Test
	public void testLockBallotsInvalidIdIgnoreTrue() {

		/* Preparations */
		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("Ballot");

		String electionEventId = "1";
		EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("a");
		entitiesToLock.setIgnoreDeleted(true);

		ElectionEventData electionEventData = new ElectionEventData();

		BallotData ballotData = new BallotData();
		ballotData.getErrors().add(ResponseError.createError("test1", "test2", "test3"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
		Mockito.when(mockBallotService.getBallotById("a")).thenReturn(ballotData);
		Mockito.verify(mockBallotLockService, Mockito.never()).lockBallots(electionEventId, entitiesToLock.getIdsToLock());

		Mockito.when(mockBallotLockService.lockBallots(electionEventId, entitiesToLock.getIdsToLock())).thenReturn(lockEntitiesResponse);

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockBallots(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockBallotService, Mockito.atLeastOnce()).getBallotById("a");

		Mockito.verify(mockBallotLockService).lockBallots(electionEventId, entitiesToLock.getIdsToLock());

		assertNotNull(result);
		assertEquals(1, result.getNumberOfEntitiesNotFound());
		assertEquals(0, result.getNumberOfEntitiesNotReady());
		assertEquals(0, result.getErrors().size());
		assertEquals("Ballot", result.getResourceType());
	}

	/**
	 * Test lock ballots not bound to any locked contest.
	 */
	@Test
	public void testLockBallotsNotBoundToAnyLockedContest() {

		/* Preparations */
		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("Ballot");

		String electionEventId = "1";
		EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("bId1");

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getElectionEvents().add(electionEvent);

		Ballot b1 = new Ballot();
		b1.setId("bId1");
		b1.setElectionEvent(electionEvent);

		BallotData ballotData = new BallotData();
		ballotData.getBallots().add(b1);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
		Mockito.when(mockBallotService.getBallotById("bId1")).thenReturn(ballotData);
		Mockito.when(mockBallotLockService.lockBallots(electionEventId, entitiesToLock.getIdsToLock())).thenReturn(lockEntitiesResponse);
		Mockito.when(mockContestRepository.findBoundToSpecificBallotContests("bId1")).thenReturn(null);

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockBallots(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);
		Mockito.verify(mockBallotService, Mockito.atLeastOnce()).getBallotById("bId1");
		Mockito.verify(mockBallotLockService, Mockito.never()).lockBallots(electionEventId, entitiesToLock.getIdsToLock());
		Mockito.verify(mockContestRepository).findBoundToSpecificBallotContests("bId1");

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(1, result.getNumberOfEntitiesNotReady());
		assertEquals(1, result.getErrors().size());
		assertEquals("Ballot", result.getErrors().get(0).getResource());
		assertEquals("id", result.getErrors().get(0).getField());
		assertEquals("ballot.cannot.lock.not.bound.to.any.locked.contest", result.getErrors().get(0).getCode());
		assertEquals(null, result.getResourceType());
	}

	/**
	 * Test lock ballots bound to unlocked contest.
	 */
	@Test
	public void testLockBallotsBoundToUnlockedContest() {

		/* Preparations */
		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("Ballot");

		String electionEventId = "1";
		EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("bId1");

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getElectionEvents().add(electionEvent);

		Ballot b1 = new Ballot();
		b1.setId("bId1");
		b1.setElectionEvent(electionEvent);

		BallotData ballotData = new BallotData();
		ballotData.getBallots().add(b1);

		Contest c1 = new Contest();
		c1.setStatus(Status.NEW);
		Contest c2 = new Contest();
		c2.setStatus(Status.LOCKED);

		List<Contest> boundContests = new ArrayList<Contest>();
		boundContests.add(c1);
		boundContests.add(c2);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
		Mockito.when(mockBallotService.getBallotById("bId1")).thenReturn(ballotData);
		Mockito.when(mockBallotLockService.lockBallots(electionEventId, entitiesToLock.getIdsToLock())).thenReturn(lockEntitiesResponse);
		Mockito.when(mockContestRepository.findBoundToSpecificBallotContests("bId1")).thenReturn(boundContests);

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockBallots(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);
		Mockito.verify(mockBallotService, Mockito.atLeastOnce()).getBallotById("bId1");
		Mockito.verify(mockBallotLockService, Mockito.never()).lockBallots(electionEventId, entitiesToLock.getIdsToLock());
		Mockito.verify(mockContestRepository).findBoundToSpecificBallotContests("bId1");

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(1, result.getNumberOfEntitiesNotReady());
		assertEquals(1, result.getErrors().size());
		assertEquals("Ballot", result.getErrors().get(0).getResource());
		assertEquals("id", result.getErrors().get(0).getField());
		assertEquals("ballot.cannot.lock.bound.to.unlocked.contest", result.getErrors().get(0).getCode());
		assertEquals(null, result.getResourceType());
	}

	/**
	 * Test lock all ballots happy path.
	 */
	@Test
	public void testLockAllBallotsHappyPath() {

		/* Preparations */
		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("Ballot");

		String electionEventId = "1";
		EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("bId1");

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getElectionEvents().add(electionEvent);

		Ballot b1 = new Ballot();
		b1.setId("bId1");
		b1.setElectionEvent(electionEvent);

		BallotData ballotData = new BallotData();
		ballotData.getBallots().add(b1);

		Contest c1 = new Contest();
		c1.setStatus(Status.LOCKED);
		Contest c2 = new Contest();
		c2.setStatus(Status.LOCKED);

		List<Contest> boundContests = new ArrayList<Contest>();
		boundContests.add(c1);
		boundContests.add(c2);

		List<String> idsToLock = new ArrayList<String>();
		idsToLock.add("bId1");

		/* Expectations */
		Mockito.when(mockBallotRepository.findBallotIdsForElectionEvent(electionEventId)).thenReturn(idsToLock);
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
		Mockito.when(mockBallotService.getBallotById("bId1")).thenReturn(ballotData);
		Mockito.when(mockBallotLockService.lockBallots(Mockito.anyString(), Mockito.anyListOf(String.class))).thenReturn(lockEntitiesResponse);
		Mockito.when(mockContestRepository.findBoundToSpecificBallotContests("bId1")).thenReturn(boundContests);

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockAllBallots(electionEventId);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);
		Mockito.verify(mockBallotService, Mockito.atLeastOnce()).getBallotById("bId1");
		Mockito.verify(mockBallotLockService).lockBallots(Mockito.anyString(), Mockito.anyListOf(String.class));
		Mockito.verify(mockContestRepository).findBoundToSpecificBallotContests("bId1");

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(0, result.getNumberOfEntitiesNotReady());
		assertEquals(0, result.getErrors().size());
		assertEquals("Ballot", result.getResourceType());
	}

}
