/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballotBox.service.impl;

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

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxLockService;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.UnlockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotBoxRepository;

/**
 * The Class BallotBoxLockServiceImplTest.
 */
public class BallotBoxLockServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final BallotBoxLockService classUnderTest = new BallotBoxLockServiceImpl();

	/**
	 * The mock ballot repository.
	 */
	@Mock
	private BallotBoxRepository mockBallotBoxRepository;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test lock ballot boxes happy path.
	 */
	@Test
	public void testLockBallotBoxesHappyPath() {

		/* Preparation */
		String electionEventId = "1";
		List<String> ballotBoxesToLock = new ArrayList<String>();
		ballotBoxesToLock.add("a");

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		BallotBox ballotBox = new BallotBox();
		ballotBox.setId("1");
		ballotBox.setElectionEvent(electionEvent);

		List<BallotBox> ballotBoxes = new ArrayList<BallotBox>();
		ballotBoxes.add(ballotBox);

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne("a")).thenReturn(ballotBox);

		Mockito.when(mockBallotBoxRepository.findAll(ballotBoxesToLock)).thenReturn(ballotBoxes);

		/* Execution */
		LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockBallotBoxes(electionEventId, ballotBoxesToLock);

		/* Verification */
		Mockito.verify(mockBallotBoxRepository).findOne("a");
		Mockito.verify(mockBallotBoxRepository).findAll(ballotBoxesToLock);
		Mockito.verify(mockBallotBoxRepository).save(ballotBox);

		assertNotNull(lockEntitiesResponse);
		assertEquals(1, lockEntitiesResponse.getNumberOfEntitiesLocked());
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(0, lockEntitiesResponse.getErrors().size());
		assertEquals("BallotBox", lockEntitiesResponse.getResourceType());
	}

	/**
	 * Test lock ballot boxes happy path.
	 */
	@Test
	public void testLockBallotBoxesAlreadyLocked() {

		/* Preparation */
		String electionEventId = "1";
		List<String> ballotBoxesToLock = new ArrayList<String>();
		ballotBoxesToLock.add("a");

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		BallotBox ballotBox = new BallotBox();
		ballotBox.setId("1");
		ballotBox.setStatus(Status.LOCKED);
		ballotBox.setElectionEvent(electionEvent);

		List<BallotBox> ballotBoxes = new ArrayList<BallotBox>();
		ballotBoxes.add(ballotBox);

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne("a")).thenReturn(ballotBox);

		Mockito.when(mockBallotBoxRepository.findAll(ballotBoxesToLock)).thenReturn(ballotBoxes);

		/* Execution */
		LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockBallotBoxes(electionEventId, ballotBoxesToLock);

		/* Verification */
		Mockito.verify(mockBallotBoxRepository).findOne("a");
		Mockito.verify(mockBallotBoxRepository).findAll(ballotBoxesToLock);

		assertNotNull(lockEntitiesResponse);
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesLocked());
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(0, lockEntitiesResponse.getErrors().size());
		assertEquals("BallotBox", lockEntitiesResponse.getResourceType());
	}

	/**
	 * Test lock ballot boxes not found.
	 */
	@Test
	public void testLockBallotBoxesNotFound() {

		/* Preparation */
		String electionEventId = "1";
		List<String> ballotBoxesToLock = new ArrayList<String>();
		ballotBoxesToLock.add("a");

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		BallotBox ballotBox = new BallotBox();
		ballotBox.setId("1");
		ballotBox.setElectionEvent(electionEvent);

		List<BallotBox> ballotBoxes = new ArrayList<BallotBox>();
		ballotBoxes.add(ballotBox);

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne("a")).thenReturn(null);

		Mockito.when(mockBallotBoxRepository.findAll(ballotBoxesToLock)).thenReturn(ballotBoxes);

		/* Execution */
		LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockBallotBoxes(electionEventId, ballotBoxesToLock);

		/* Verification */
		Mockito.verify(mockBallotBoxRepository).findOne("a");
		Mockito.verify(mockBallotBoxRepository).findAll(ballotBoxesToLock);
		Mockito.verify(mockBallotBoxRepository).save(ballotBox);

		assertNotNull(lockEntitiesResponse);
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(0, lockEntitiesResponse.getErrors().size());
		assertEquals("BallotBox", lockEntitiesResponse.getResourceType());
	}

	/**
	 * Test lock ballot boxes different election event id.
	 */
	@Test
	public void testLockBallotBoxesDifferentElectionEventId() {

		/* Preparation */
		String electionEventId = "2";
		List<String> ballotBoxesToLock = new ArrayList<String>();
		ballotBoxesToLock.add("a");

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		BallotBox ballotBox = new BallotBox();
		ballotBox.setId("1");
		ballotBox.setElectionEvent(electionEvent);

		List<BallotBox> ballotBoxes = new ArrayList<BallotBox>();
		ballotBoxes.add(ballotBox);

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne("a")).thenReturn(ballotBox);

		/* Execution */
		LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockBallotBoxes(electionEventId, ballotBoxesToLock);

		/* Verification */
		Mockito.verify(mockBallotBoxRepository).findOne("a");

		assertNotNull(lockEntitiesResponse);
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(1, lockEntitiesResponse.getErrors().size());
		assertEquals("BallotBox", lockEntitiesResponse.getErrors().get(0).getResource());
		assertEquals("id", lockEntitiesResponse.getErrors().get(0).getField());
		assertEquals("a", lockEntitiesResponse.getErrors().get(0).getValue());
		assertEquals("system.invalid.election.event.id.for.ballotBox", lockEntitiesResponse.getErrors().get(0).getCode());
		assertEquals(null, lockEntitiesResponse.getResourceType());
	}

	/**
	 * Test unlock ballot boxes happy path.
	 */
	@Test
	public void testUnlockBallotBoxesHappyPath() {

		/* Preparation */
		String electionEventId = "1";
		List<String> ballotBoxesToUnlock = new ArrayList<String>();
		ballotBoxesToUnlock.add("a");

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		BallotBox ballotBox = new BallotBox();
		ballotBox.setId("1");
		ballotBox.setElectionEvent(electionEvent);

		List<BallotBox> ballotBoxes = new ArrayList<BallotBox>();
		ballotBoxes.add(ballotBox);

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne("a")).thenReturn(ballotBox);

		Mockito.when(mockBallotBoxRepository.findAll(ballotBoxesToUnlock)).thenReturn(ballotBoxes);

		/* Execution */
		UnlockEntitiesResponse unlockEntitiesResponse = classUnderTest.unlockBallotBoxes(electionEventId, ballotBoxesToUnlock);

		/* Verification */
		Mockito.verify(mockBallotBoxRepository).findOne("a");
		Mockito.verify(mockBallotBoxRepository).findAll(ballotBoxesToUnlock);
		Mockito.verify(mockBallotBoxRepository).save(ballotBox);

		assertNotNull(unlockEntitiesResponse);
		assertEquals(null, unlockEntitiesResponse.getEntitiesNotUnlocked());
		assertEquals(0, unlockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(0, unlockEntitiesResponse.getErrors().size());
		assertEquals("BallotBox", unlockEntitiesResponse.getResourceType());
	}

	/**
	 * Test unlock ballot boxes not found.
	 */
	@Test
	public void testUnlockBallotBoxesNotFound() {

		/* Preparation */
		String electionEventId = "1";
		List<String> ballotBoxesToUnlock = new ArrayList<String>();
		ballotBoxesToUnlock.add("a");

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		BallotBox ballotBox = new BallotBox();
		ballotBox.setId("1");
		ballotBox.setElectionEvent(electionEvent);

		List<BallotBox> ballotBoxes = new ArrayList<BallotBox>();
		ballotBoxes.add(ballotBox);

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne("a")).thenReturn(null);

		Mockito.when(mockBallotBoxRepository.findAll(ballotBoxesToUnlock)).thenReturn(ballotBoxes);

		/* Execution */
		UnlockEntitiesResponse unlockEntitiesResponse = classUnderTest.unlockBallotBoxes(electionEventId, ballotBoxesToUnlock);

		/* Verification */
		Mockito.verify(mockBallotBoxRepository).findOne("a");
		Mockito.verify(mockBallotBoxRepository).findAll(ballotBoxesToUnlock);
		Mockito.verify(mockBallotBoxRepository).save(ballotBox);

		assertNotNull(unlockEntitiesResponse);
		assertEquals(null, unlockEntitiesResponse.getEntitiesNotUnlocked());
		assertEquals(0, unlockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(0, unlockEntitiesResponse.getErrors().size());
		assertEquals("BallotBox", unlockEntitiesResponse.getResourceType());
	}

	/**
	 * Test unlock ballot boxes different election event id.
	 */
	@Test
	public void testUnlockBallotBoxesDifferentElectionEventId() {

		/* Preparation */
		String electionEventId = "2";
		List<String> ballotBoxesToUnlock = new ArrayList<String>();
		ballotBoxesToUnlock.add("a");

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		BallotBox ballotBox = new BallotBox();
		ballotBox.setId("1");
		ballotBox.setElectionEvent(electionEvent);

		List<BallotBox> ballotBoxes = new ArrayList<BallotBox>();
		ballotBoxes.add(ballotBox);

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne("a")).thenReturn(ballotBox);

		/* Execution */
		UnlockEntitiesResponse unlockEntitiesResponse = classUnderTest.unlockBallotBoxes(electionEventId, ballotBoxesToUnlock);

		/* Verification */
		Mockito.verify(mockBallotBoxRepository).findOne("a");

		assertNotNull(unlockEntitiesResponse);
		assertEquals(null, unlockEntitiesResponse.getEntitiesNotUnlocked());
		assertEquals(0, unlockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(1, unlockEntitiesResponse.getErrors().size());
		assertEquals("BallotBox", unlockEntitiesResponse.getErrors().get(0).getResource());
		assertEquals("id", unlockEntitiesResponse.getErrors().get(0).getField());
		assertEquals("a", unlockEntitiesResponse.getErrors().get(0).getValue());
		assertEquals("system.invalid.election.event.id.for.ballotBox", unlockEntitiesResponse.getErrors().get(0).getCode());
		assertEquals("BallotBox", unlockEntitiesResponse.getResourceType());
	}

}
