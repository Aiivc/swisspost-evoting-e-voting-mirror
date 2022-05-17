/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballotBox.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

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
@RunWith(MockitoJUnitRunner.class)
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
	 * Test lock ballot boxes happy path.
	 */
	@Test
	public void testLockBallotBoxesHappyPath() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> ballotBoxesToLock = new ArrayList<String>();
		ballotBoxesToLock.add("a");

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId("1");
		ballotBox.setElectionEvent(electionEvent);

		final List<BallotBox> ballotBoxes = new ArrayList<BallotBox>();
		ballotBoxes.add(ballotBox);

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findById("a")).thenReturn(Optional.of(ballotBox));

		Mockito.when(mockBallotBoxRepository.findAllById(ballotBoxesToLock)).thenReturn(ballotBoxes);

		/* Execution */
		final LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockBallotBoxes(electionEventId, ballotBoxesToLock);

		/* Verification */
		Mockito.verify(mockBallotBoxRepository).findById("a");
		Mockito.verify(mockBallotBoxRepository).findAllById(ballotBoxesToLock);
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
		final String electionEventId = "1";
		final List<String> ballotBoxesToLock = new ArrayList<String>();
		ballotBoxesToLock.add("a");

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId("1");
		ballotBox.setStatus(Status.LOCKED);
		ballotBox.setElectionEvent(electionEvent);

		final List<BallotBox> ballotBoxes = new ArrayList<BallotBox>();
		ballotBoxes.add(ballotBox);

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findById("a")).thenReturn(Optional.of(ballotBox));

		Mockito.when(mockBallotBoxRepository.findAllById(ballotBoxesToLock)).thenReturn(ballotBoxes);

		/* Execution */
		final LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockBallotBoxes(electionEventId, ballotBoxesToLock);

		/* Verification */
		Mockito.verify(mockBallotBoxRepository).findById("a");
		Mockito.verify(mockBallotBoxRepository).findAllById(ballotBoxesToLock);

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
		final String electionEventId = "1";
		final List<String> ballotBoxesToLock = new ArrayList<String>();
		ballotBoxesToLock.add("a");

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId("1");
		ballotBox.setElectionEvent(electionEvent);

		final List<BallotBox> ballotBoxes = new ArrayList<BallotBox>();
		ballotBoxes.add(ballotBox);

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findById("a")).thenReturn(Optional.empty());

		Mockito.when(mockBallotBoxRepository.findAllById(ballotBoxesToLock)).thenReturn(ballotBoxes);

		/* Execution */
		final LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockBallotBoxes(electionEventId, ballotBoxesToLock);

		/* Verification */
		Mockito.verify(mockBallotBoxRepository).findById("a");
		Mockito.verify(mockBallotBoxRepository).findAllById(ballotBoxesToLock);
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
		final String electionEventId = "2";
		final List<String> ballotBoxesToLock = new ArrayList<String>();
		ballotBoxesToLock.add("a");

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId("1");
		ballotBox.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findById("a")).thenReturn(Optional.of(ballotBox));

		/* Execution */
		final LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockBallotBoxes(electionEventId, ballotBoxesToLock);

		/* Verification */
		Mockito.verify(mockBallotBoxRepository).findById("a");

		assertNotNull(lockEntitiesResponse);
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(1, lockEntitiesResponse.getErrors().size());
		assertEquals("BallotBox", lockEntitiesResponse.getErrors().get(0).getResource());
		assertEquals("id", lockEntitiesResponse.getErrors().get(0).getField());
		assertEquals("a", lockEntitiesResponse.getErrors().get(0).getValue());
		assertEquals("system.invalid.election.event.id.for.ballotBox", lockEntitiesResponse.getErrors().get(0).getCode());
		assertNull(lockEntitiesResponse.getResourceType());
	}

	/**
	 * Test unlock ballot boxes happy path.
	 */
	@Test
	public void testUnlockBallotBoxesHappyPath() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> ballotBoxesToUnlock = new ArrayList<String>();
		ballotBoxesToUnlock.add("a");

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId("1");
		ballotBox.setElectionEvent(electionEvent);

		final List<BallotBox> ballotBoxes = new ArrayList<BallotBox>();
		ballotBoxes.add(ballotBox);

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findById("a")).thenReturn(Optional.of(ballotBox));

		Mockito.when(mockBallotBoxRepository.findAllById(ballotBoxesToUnlock)).thenReturn(ballotBoxes);

		/* Execution */
		final UnlockEntitiesResponse unlockEntitiesResponse = classUnderTest.unlockBallotBoxes(electionEventId, ballotBoxesToUnlock);

		/* Verification */
		Mockito.verify(mockBallotBoxRepository).findById("a");
		Mockito.verify(mockBallotBoxRepository).findAllById(ballotBoxesToUnlock);
		Mockito.verify(mockBallotBoxRepository).save(ballotBox);

		assertNotNull(unlockEntitiesResponse);
		assertNull(unlockEntitiesResponse.getEntitiesNotUnlocked());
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
		final String electionEventId = "1";
		final List<String> ballotBoxesToUnlock = new ArrayList<String>();
		ballotBoxesToUnlock.add("a");

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId("1");
		ballotBox.setElectionEvent(electionEvent);

		final List<BallotBox> ballotBoxes = new ArrayList<BallotBox>();
		ballotBoxes.add(ballotBox);

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findById("a")).thenReturn(Optional.empty());

		Mockito.when(mockBallotBoxRepository.findAllById(ballotBoxesToUnlock)).thenReturn(ballotBoxes);

		/* Execution */
		final UnlockEntitiesResponse unlockEntitiesResponse = classUnderTest.unlockBallotBoxes(electionEventId, ballotBoxesToUnlock);

		/* Verification */
		Mockito.verify(mockBallotBoxRepository).findById("a");
		Mockito.verify(mockBallotBoxRepository).findAllById(ballotBoxesToUnlock);
		Mockito.verify(mockBallotBoxRepository).save(ballotBox);

		assertNotNull(unlockEntitiesResponse);
		assertNull(unlockEntitiesResponse.getEntitiesNotUnlocked());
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
		final String electionEventId = "2";
		final List<String> ballotBoxesToUnlock = new ArrayList<String>();
		ballotBoxesToUnlock.add("a");

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId("1");
		ballotBox.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findById("a")).thenReturn(Optional.of(ballotBox));

		/* Execution */
		final UnlockEntitiesResponse unlockEntitiesResponse = classUnderTest.unlockBallotBoxes(electionEventId, ballotBoxesToUnlock);

		/* Verification */
		Mockito.verify(mockBallotBoxRepository).findById("a");

		assertNotNull(unlockEntitiesResponse);
		assertNull(unlockEntitiesResponse.getEntitiesNotUnlocked());
		assertEquals(0, unlockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(1, unlockEntitiesResponse.getErrors().size());
		assertEquals("BallotBox", unlockEntitiesResponse.getErrors().get(0).getResource());
		assertEquals("id", unlockEntitiesResponse.getErrors().get(0).getField());
		assertEquals("a", unlockEntitiesResponse.getErrors().get(0).getValue());
		assertEquals("system.invalid.election.event.id.for.ballotBox", unlockEntitiesResponse.getErrors().get(0).getCode());
		assertEquals("BallotBox", unlockEntitiesResponse.getResourceType());
	}

}
