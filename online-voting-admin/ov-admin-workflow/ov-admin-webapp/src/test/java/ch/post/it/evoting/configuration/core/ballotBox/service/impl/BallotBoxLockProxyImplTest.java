/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.contrib.java.lang.system.EnvironmentVariables;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxLockService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.bean.UnlockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotBoxRepository;
import ch.post.it.evoting.configuration.core.ballotBox.service.BallotBoxLockProxy;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToUnlock;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;

/**
 * The Class BallotBoxLockProxyImplTest.
 */
public class BallotBoxLockProxyImplTest {

	@ClassRule
	public static EnvironmentVariables ENVIRONMENT_VARIABLES = new EnvironmentVariables();
	/**
	 * The class under test.
	 */
	@InjectMocks
	private BallotBoxLockProxy classUnderTest;
	/**
	 * The mock election event service.
	 */
	@Mock
	private ElectionEventService mockElectionEventService;
	/**
	 * The mock ballot box service.
	 */
	@Mock
	private BallotBoxService mockBallotBoxService;
	/**
	 * The mock ballot box lock service.
	 */
	@Mock
	private BallotBoxLockService mockBallotBoxLockService;
	/**
	 * The mock field strictness validator.
	 */
	@Mock
	private FieldStrictnessValidator mockFieldStrictnessValidator;
	/**
	 * The mock ballot box repository.
	 */
	@Mock
	private BallotBoxRepository mockBallotBoxRepository;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		ENVIRONMENT_VARIABLES.set("LOCKED_IGNORE_STRATEGY", "false");
		classUnderTest = new BallotBoxLockProxyImpl();
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test lock ballot boxes happy path.
	 */
	@Test
	public void testLockBallotBoxesHappyPath() {



		/* Preparations */
		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("BallotBox");

		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("a");

		ElectionEventData electionEventData = new ElectionEventData();

		Ballot b1 = new Ballot();
		b1.setStatus(Status.LOCKED);

		ElectoralAuthority ea1 = new ElectoralAuthority();
		ea1.setStatus(Status.LOCKED);

		BallotBox bb1 = new BallotBox();
		bb1.setBallot(b1);
		bb1.setElectoralAuthority(ea1);
		bb1.setElectionEvent(electionEvent);

		BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb1);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotBoxService.getBallotBoxById("a")).thenReturn(ballotBoxData);

		Mockito.when(mockBallotBoxLockService.lockBallotBoxes(electionEventId, entitiesToLock.getIdsToLock())).thenReturn(lockEntitiesResponse);

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockBallotBoxes(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockBallotBoxService, Mockito.times(2)).getBallotBoxById("a");

		Mockito.verify(mockBallotBoxLockService).lockBallotBoxes(electionEventId, entitiesToLock.getIdsToLock());

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(0, result.getErrors().size());
		assertEquals("BallotBox", result.getResourceType());
	}

	/**
	 * Test lock ballot boxes different election event.
	 */
	@Test
	public void testLockBallotBoxesDifferentElectionEvent() {

		/* Preparations */
		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("BallotBox");

		String electionEventId = "1";
		EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("a");

		ElectionEventData electionEventData = new ElectionEventData();

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("differentID");

		BallotBox bb1 = new BallotBox();
		bb1.setBallot(new Ballot());
		bb1.setElectoralAuthority(new ElectoralAuthority());
		bb1.setElectionEvent(electionEvent);

		BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb1);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotBoxService.getBallotBoxById("a")).thenReturn(ballotBoxData);

		Mockito.when(mockBallotBoxLockService.lockBallotBoxes(electionEventId, entitiesToLock.getIdsToLock())).thenReturn(lockEntitiesResponse);

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockBallotBoxes(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockBallotBoxService).getBallotBoxById("a");

		Mockito.verify(mockBallotBoxLockService, Mockito.never()).lockBallotBoxes(electionEventId, entitiesToLock.getIdsToLock());

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(null, result.getResourceType());
		assertEquals(1, result.getErrors().size());
		assertEquals("BallotBox", result.getErrors().get(0).getResource());
		assertEquals("id", result.getErrors().get(0).getField());
		assertEquals("system.invalid.election.event.id.for.ballotBox", result.getErrors().get(0).getCode());
	}

	/**
	 * Test lock ballot boxes no ballot no electoral authority from form. The flag
	 * isIgnoreNotBoundToParents is false
	 */
	@Test
	public void testLockBallotBoxesNoBallotNoElectoralAuthorityFromForm() {

		/* Preparations */
		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("BallotBox");

		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("a");

		ElectionEventData electionEventData = new ElectionEventData();

		BallotBox bb1 = new BallotBox();
		bb1.setElectionEvent(electionEvent);

		BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb1);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotBoxService.getBallotBoxById("a")).thenReturn(ballotBoxData);

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockBallotBoxes(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockBallotBoxService, Mockito.times(2)).getBallotBoxById("a");

		Mockito.verify(mockBallotBoxLockService, Mockito.never()).lockBallotBoxes(electionEventId, entitiesToLock.getIdsToLock());

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(1, result.getNumberOfEntitiesNotReady());
		assertEquals(null, result.getResourceType());
		assertEquals(2, result.getErrors().size());
		assertEquals("BallotBox", result.getErrors().get(0).getResource());
		assertEquals("ballot", result.getErrors().get(0).getField());
		assertEquals("cannot.lock.ballotBox.without.locked.bound.ballot", result.getErrors().get(0).getCode());
		assertEquals("BallotBox", result.getErrors().get(1).getResource());
		assertEquals("electoralAuthority", result.getErrors().get(1).getField());
		assertEquals("cannot.lock.ballotBox.without.locked.bound.electoralAuthority", result.getErrors().get(1).getCode());
	}

	/**
	 * Test lock ballot boxes ballot not locked electoral authority not locked from form.
	 */
	@Test
	public void testLockBallotBoxesBallotNotLockedElectoralAuthorityNotLockedFromForm() {

		/* Preparations */
		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("BallotBox");

		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("a");

		ElectionEventData electionEventData = new ElectionEventData();

		Ballot b1 = new Ballot();
		b1.setStatus(Status.NEW);
		ElectoralAuthority ea1 = new ElectoralAuthority();
		ea1.setStatus(Status.NEW);

		BallotBox bb1 = new BallotBox();
		bb1.setElectionEvent(electionEvent);
		bb1.setBallot(b1);
		bb1.setElectoralAuthority(ea1);

		BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb1);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotBoxService.getBallotBoxById("a")).thenReturn(ballotBoxData);

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockBallotBoxes(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockBallotBoxService, Mockito.times(2)).getBallotBoxById("a");

		Mockito.verify(mockBallotBoxLockService, Mockito.never()).lockBallotBoxes(electionEventId, entitiesToLock.getIdsToLock());

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(1, result.getNumberOfEntitiesNotReady());
		assertEquals(null, result.getResourceType());
		assertEquals(2, result.getErrors().size());
		assertEquals("BallotBox", result.getErrors().get(0).getResource());
		assertEquals("ballot", result.getErrors().get(0).getField());
		assertEquals("cannot.lock.ballotBox.without.locked.bound.ballot", result.getErrors().get(0).getCode());
		assertEquals("BallotBox", result.getErrors().get(1).getResource());
		assertEquals("electoralAuthority", result.getErrors().get(1).getField());
		assertEquals("cannot.lock.ballotBox.without.locked.bound.electoralAuthority", result.getErrors().get(1).getCode());
	}

	/**
	 * Test lock ballot boxes no ballot no electoral authority from list. The flag
	 * isIgnoreNotBoundToParents is true
	 */
	@Test
	public void testLockBallotBoxesNoBallotNoElectoralAuthorityFromList() {

		/* Preparations */
		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("BallotBox");

		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("a");
		entitiesToLock.setIgnoreNotBoundToLockedEntities(true);

		ElectionEventData electionEventData = new ElectionEventData();

		BallotBox bb1 = new BallotBox();
		bb1.setElectionEvent(electionEvent);

		BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb1);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotBoxService.getBallotBoxById("a")).thenReturn(ballotBoxData);

		Mockito.when(mockBallotBoxLockService.lockBallotBoxes(electionEventId, entitiesToLock.getIdsToLock())).thenReturn(lockEntitiesResponse);

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockBallotBoxes(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockBallotBoxService, Mockito.times(2)).getBallotBoxById("a");

		Mockito.verify(mockBallotBoxLockService).lockBallotBoxes(electionEventId, entitiesToLock.getIdsToLock());

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(1, result.getNumberOfEntitiesNotReady());
		assertEquals("BallotBox", result.getResourceType());
		assertEquals(0, result.getErrors().size());
	}

	/**
	 * Test lock ballot boxes some with and others without locked parents from list.
	 */
	@Test
	public void testLockBallotBoxesSomeWithAndOthersWithoutLockedParentsFromList() {

		/* Preparations */
		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("BallotBox");

		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("bb1");
		entitiesToLock.getIdsToLock().add("bb2");
		entitiesToLock.setIgnoreNotBoundToLockedEntities(true);

		ElectionEventData electionEventData = new ElectionEventData();

		BallotBox bb1 = new BallotBox();
		bb1.setElectionEvent(electionEvent);
		BallotBoxData ballotBoxData1 = new BallotBoxData();
		ballotBoxData1.getBallotBoxes().add(bb1);

		Ballot b2 = new Ballot();
		b2.setStatus(Status.LOCKED);
		ElectoralAuthority ea2 = new ElectoralAuthority();
		ea2.setStatus(Status.LOCKED);

		BallotBox bb2 = new BallotBox();
		bb2.setElectionEvent(electionEvent);
		bb2.setBallot(b2);
		bb2.setElectoralAuthority(ea2);

		BallotBoxData ballotBoxData2 = new BallotBoxData();
		ballotBoxData2.getBallotBoxes().add(bb2);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotBoxService.getBallotBoxById("bb1")).thenReturn(ballotBoxData1);

		Mockito.when(mockBallotBoxService.getBallotBoxById("bb2")).thenReturn(ballotBoxData2);

		Mockito.when(mockBallotBoxLockService.lockBallotBoxes(electionEventId, entitiesToLock.getIdsToLock())).thenReturn(lockEntitiesResponse);

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockBallotBoxes(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockBallotBoxService, Mockito.times(2)).getBallotBoxById("bb1");
		Mockito.verify(mockBallotBoxService, Mockito.times(2)).getBallotBoxById("bb2");

		Mockito.verify(mockBallotBoxLockService).lockBallotBoxes(electionEventId, entitiesToLock.getIdsToLock());

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(1, result.getNumberOfEntitiesNotReady());
		assertEquals(0, result.getErrors().size());
	}

	/**
	 * Test lock ballot boxes with unlocked parents from list.
	 */
	@Test
	public void testLockBallotBoxesWithtUnlockedParentsFromList() {

		/* Preparations */
		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("BallotBox");

		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("bb2");
		entitiesToLock.setIgnoreNotBoundToLockedEntities(true);

		ElectionEventData electionEventData = new ElectionEventData();

		Ballot b2 = new Ballot();
		b2.setStatus(Status.NEW);
		ElectoralAuthority ea2 = new ElectoralAuthority();
		ea2.setStatus(Status.NEW);

		BallotBox bb2 = new BallotBox();
		bb2.setElectionEvent(electionEvent);
		bb2.setBallot(b2);
		bb2.setElectoralAuthority(ea2);

		BallotBoxData ballotBoxData2 = new BallotBoxData();
		ballotBoxData2.getBallotBoxes().add(bb2);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotBoxService.getBallotBoxById("bb2")).thenReturn(ballotBoxData2);

		Mockito.when(mockBallotBoxLockService.lockBallotBoxes(electionEventId, entitiesToLock.getIdsToLock())).thenReturn(lockEntitiesResponse);

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockBallotBoxes(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockBallotBoxService, Mockito.times(2)).getBallotBoxById("bb2");

		Mockito.verify(mockBallotBoxLockService).lockBallotBoxes(electionEventId, entitiesToLock.getIdsToLock());

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(1, result.getNumberOfEntitiesNotReady());
		assertEquals("BallotBox", result.getResourceType());
		assertEquals(0, result.getErrors().size());
	}

	/**
	 * Test lock ballot boxes election event does not exist.
	 */
	@Test
	public void testLockBallotBoxesElectionEventDoesNotExist() {

		/* Preparations */
		String electionEventId = "1";
		EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("a");

		ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getErrors().add(ResponseError.createError("test1", "test2", "test3"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockBallotBoxes(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(1, result.getErrors().size());
		assertEquals("test1", result.getErrors().get(0).getResource());
		assertEquals("test2", result.getErrors().get(0).getField());
		assertEquals("test3", result.getErrors().get(0).getCode());
		assertEquals(null, result.getResourceType());
	}

	/**
	 * Test lock ballot boxes invalid ballot box id.
	 */
	@Test
	public void testLockBallotBoxesInvalidBallotBoxId() {

		/* Preparations */
		String electionEventId = "1";
		EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("a");

		ElectionEventData electionEventData = new ElectionEventData();

		BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getErrors().add(ResponseError.createError("test1", "test2", "test3"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotBoxService.getBallotBoxById("a")).thenReturn(ballotBoxData);

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockBallotBoxes(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockBallotBoxService, Mockito.times(2)).getBallotBoxById("a");

		assertNotNull(result);
		assertEquals(1, result.getNumberOfEntitiesNotFound());
		assertEquals(1, result.getErrors().size());
		assertEquals("BallotBox", result.getErrors().get(0).getResource());
		assertEquals("id", result.getErrors().get(0).getField());
		assertEquals("ballotBox.cannot.lock.invalid.id", result.getErrors().get(0).getCode());
		assertEquals(null, result.getResourceType());
	}

	/**
	 * Test lock ballot boxes invalid id ignore true.
	 */
	@Test
	public void testLockBallotBoxesInvalidIdIgnoreTrue() {

		/* Preparations */
		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("BallotBox");

		String electionEventId = "1";
		EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("a");
		entitiesToLock.setIgnoreDeleted(true);

		ElectionEventData electionEventData = new ElectionEventData();

		BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getErrors().add(ResponseError.createError("test1", "test2", "test3"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotBoxService.getBallotBoxById("a")).thenReturn(ballotBoxData);

		Mockito.when(mockBallotBoxLockService.lockBallotBoxes(electionEventId, entitiesToLock.getIdsToLock())).thenReturn(lockEntitiesResponse);

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockBallotBoxes(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockBallotBoxService, Mockito.times(2)).getBallotBoxById("a");

		Mockito.verify(mockBallotBoxLockService).lockBallotBoxes(electionEventId, entitiesToLock.getIdsToLock());

		assertNotNull(result);
		assertEquals(1, result.getNumberOfEntitiesNotFound());
		assertEquals(0, result.getErrors().size());
		assertEquals("BallotBox", result.getResourceType());
	}

	/**
	 * Test un lock ballot boxes happy path.
	 */
	@Test
	public void testUnLockBallotBoxesHappyPath() {

		/* Preparations */
		UnlockEntitiesResponse unlockEntitiesResponse = new UnlockEntitiesResponse();
		unlockEntitiesResponse.setResourceType("BallotBox");

		String electionEventId = "1";
		EntitiesToUnlock entitiesToUnlock = new EntitiesToUnlock();
		entitiesToUnlock.getIdsToUnlock().add("a");

		ElectionEventData electionEventData = new ElectionEventData();

		BallotBoxData ballotBoxData = new BallotBoxData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotBoxService.getBallotBoxById("a")).thenReturn(ballotBoxData);

		Mockito.when(mockBallotBoxLockService.unlockBallotBoxes(electionEventId, entitiesToUnlock.getIdsToUnlock()))
				.thenReturn(unlockEntitiesResponse);

		/* Execution */
		UnlockEntitiesResponse result = classUnderTest.unlockBallotBoxes(electionEventId, entitiesToUnlock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockBallotBoxService).getBallotBoxById("a");

		Mockito.verify(mockBallotBoxLockService).unlockBallotBoxes(electionEventId, entitiesToUnlock.getIdsToUnlock());

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(0, result.getErrors().size());
		assertEquals(null, result.getEntitiesNotUnlocked());
		assertEquals("BallotBox", result.getResourceType());
	}

	/**
	 * Test un lock ballot boxes election event does not exist.
	 */
	@Test
	public void testUnLockBallotBoxesElectionEventDoesNotExist() {

		/* Preparations */
		String electionEventId = "1";
		EntitiesToUnlock entitiesToUnlock = new EntitiesToUnlock();
		entitiesToUnlock.getIdsToUnlock().add("a");

		ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getErrors().add(ResponseError.createError("test1", "test2", "test3"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		/* Execution */
		UnlockEntitiesResponse result = classUnderTest.unlockBallotBoxes(electionEventId, entitiesToUnlock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(1, result.getErrors().size());
		assertEquals("test1", result.getErrors().get(0).getResource());
		assertEquals("test2", result.getErrors().get(0).getField());
		assertEquals("test3", result.getErrors().get(0).getCode());
		assertEquals(null, result.getEntitiesNotUnlocked());
		assertEquals("BallotBox", result.getResourceType());
	}

	/**
	 * Test unlock ballot boxes invalid ballot box id.
	 */
	@Test
	public void testUnlockBallotBoxesInvalidBallotBoxId() {

		/* Preparations */
		String electionEventId = "1";
		EntitiesToUnlock entitiesToUnlock = new EntitiesToUnlock();
		entitiesToUnlock.getIdsToUnlock().add("a");

		ElectionEventData electionEventData = new ElectionEventData();

		BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getErrors().add(ResponseError.createError("test1", "test2", "test3"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotBoxService.getBallotBoxById("a")).thenReturn(ballotBoxData);

		/* Execution */
		UnlockEntitiesResponse result = classUnderTest.unlockBallotBoxes(electionEventId, entitiesToUnlock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockBallotBoxService).getBallotBoxById("a");

		assertNotNull(result);
		assertEquals(1, result.getNumberOfEntitiesNotFound());
		assertEquals(1, result.getErrors().size());
		assertEquals("BallotBox", result.getErrors().get(0).getResource());
		assertEquals("id", result.getErrors().get(0).getField());
		assertEquals("ballotBox.cannot.unlock.invalid.id", result.getErrors().get(0).getCode());
		assertEquals(null, result.getEntitiesNotUnlocked());
		assertEquals("BallotBox", result.getResourceType());
	}

	/**
	 * Test unlock ballot boxes invalid id ignore true.
	 */
	@Test
	public void testUnlockBallotBoxesInvalidIdIgnoreTrue() {

		/* Preparations */
		UnlockEntitiesResponse unlockEntitiesResponse = new UnlockEntitiesResponse();
		unlockEntitiesResponse.setResourceType("BallotBox");

		String electionEventId = "1";
		EntitiesToUnlock entitiesToUnlock = new EntitiesToUnlock();
		entitiesToUnlock.getIdsToUnlock().add("a");
		entitiesToUnlock.setIgnoreDeleted(true);

		ElectionEventData electionEventData = new ElectionEventData();

		BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getErrors().add(ResponseError.createError("test1", "test2", "test3"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotBoxService.getBallotBoxById("a")).thenReturn(ballotBoxData);

		Mockito.when(mockBallotBoxLockService.unlockBallotBoxes(electionEventId, entitiesToUnlock.getIdsToUnlock()))
				.thenReturn(unlockEntitiesResponse);

		/* Execution */
		UnlockEntitiesResponse result = classUnderTest.unlockBallotBoxes(electionEventId, entitiesToUnlock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockBallotBoxService).getBallotBoxById("a");

		Mockito.verify(mockBallotBoxLockService).unlockBallotBoxes(electionEventId, entitiesToUnlock.getIdsToUnlock());

		assertNotNull(result);
		assertEquals(1, result.getNumberOfEntitiesNotFound());
		assertEquals(0, result.getErrors().size());
		assertEquals(null, result.getEntitiesNotUnlocked());
		assertEquals("BallotBox", result.getResourceType());
	}

	/**
	 * Test lock all ballot boxes happy path.
	 */
	@Test
	public void testLockAllBallotBoxesHappyPath() {

		/* Preparations */
		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("BallotBox");

		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		ElectionEventData electionEventData = new ElectionEventData();

		Ballot b1 = new Ballot();
		b1.setStatus(Status.LOCKED);

		ElectoralAuthority ea1 = new ElectoralAuthority();
		ea1.setStatus(Status.LOCKED);

		BallotBox bb1 = new BallotBox();
		bb1.setBallot(b1);
		bb1.setElectoralAuthority(ea1);
		bb1.setElectionEvent(electionEvent);

		BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb1);

		List<String> idsToLock = new ArrayList<String>();
		idsToLock.add("a");

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findBallotBoxIdsForElectionEvent(electionEventId)).thenReturn(idsToLock);
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotBoxService.getBallotBoxById("a")).thenReturn(ballotBoxData);

		Mockito.when(mockBallotBoxLockService.lockBallotBoxes(Mockito.anyString(), Mockito.anyListOf(String.class))).thenReturn(lockEntitiesResponse);

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockAllBallotBoxes(electionEventId);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockBallotBoxService, Mockito.times(2)).getBallotBoxById("a");

		Mockito.verify(mockBallotBoxLockService).lockBallotBoxes(Mockito.anyString(), Mockito.anyListOf(String.class));

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(0, result.getErrors().size());
		assertEquals("BallotBox", result.getResourceType());
	}

}
