/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballot.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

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

import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotLockService;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotRepository;

/**
 * The Class BallotLockServiceImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class BallotLockServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final BallotLockService classUnderTest = new BallotLockServiceImpl();

	/**
	 * The mock ballot repository.
	 */
	@Mock
	private BallotRepository mockBallotRepository;

	/**
	 * Test lock ballot boxes happy path.
	 */
	@Test
	public void testLockBallotsHappyPath() {

		/* Preparation */
		String electionEventId = "1";
		List<String> ballotsToLock = new ArrayList<String>();
		ballotsToLock.add("a");

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		Ballot ballot = new Ballot();
		ballot.setId("1");
		ballot.setElectionEvent(electionEvent);

		List<Ballot> ballots = new ArrayList<Ballot>();
		ballots.add(ballot);

		/* Expectations */
		Mockito.when(mockBallotRepository.findById("a")).thenReturn(Optional.of(ballot));

		Mockito.when(mockBallotRepository.findAllById(ballotsToLock)).thenReturn(ballots);

		/* Execution */
		LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockBallots(electionEventId, ballotsToLock);

		/* Verification */
		Mockito.verify(mockBallotRepository).findById("a");
		Mockito.verify(mockBallotRepository).findAllById(ballotsToLock);
		Mockito.verify(mockBallotRepository).save(ballot);

		assertNotNull(lockEntitiesResponse);
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(0, lockEntitiesResponse.getErrors().size());
		assertEquals(1, lockEntitiesResponse.getNumberOfEntitiesLocked());
		assertEquals("Ballot", lockEntitiesResponse.getResourceType());
	}

	/**
	 * Test lock ballot boxes happy path.
	 */
	@Test
	public void testLockBallotsAlreadyLocked() {

		/* Preparation */
		String electionEventId = "1";
		List<String> ballotsToLock = new ArrayList<String>();
		ballotsToLock.add("a");

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		Ballot ballot = new Ballot();
		ballot.setId("1");
		ballot.setStatus(Status.LOCKED);
		ballot.setElectionEvent(electionEvent);

		List<Ballot> ballots = new ArrayList<Ballot>();
		ballots.add(ballot);

		Mockito.when(mockBallotRepository.findById("a")).thenReturn(Optional.of(ballot));

		Mockito.when(mockBallotRepository.findAllById(ballotsToLock)).thenReturn(ballots);

		/* Execution */
		LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockBallots(electionEventId, ballotsToLock);

		/* Verification */
		Mockito.verify(mockBallotRepository).findById("a");
		Mockito.verify(mockBallotRepository).findAllById(ballotsToLock);

		assertNotNull(lockEntitiesResponse);
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(0, lockEntitiesResponse.getErrors().size());
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesLocked());
		assertEquals("Ballot", lockEntitiesResponse.getResourceType());
	}

	/**
	 * Test lock ballot boxes not found.
	 */
	@Test
	public void testLockBallotsNotFound() {

		/* Preparation */
		String electionEventId = "1";
		List<String> ballotsToLock = new ArrayList<String>();
		ballotsToLock.add("a");

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		Ballot ballot = new Ballot();
		ballot.setId("1");
		ballot.setElectionEvent(electionEvent);

		List<Ballot> ballots = new ArrayList<Ballot>();
		ballots.add(ballot);

		/* Expectations */
		Mockito.when(mockBallotRepository.findById("a")).thenReturn(Optional.empty());

		Mockito.when(mockBallotRepository.findAllById(ballotsToLock)).thenReturn(ballots);

		/* Execution */
		LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockBallots(electionEventId, ballotsToLock);

		/* Verification */
		Mockito.verify(mockBallotRepository).findById("a");
		Mockito.verify(mockBallotRepository).findAllById(ballotsToLock);
		Mockito.verify(mockBallotRepository).save(ballot);

		assertNotNull(lockEntitiesResponse);
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(0, lockEntitiesResponse.getErrors().size());
		assertEquals("Ballot", lockEntitiesResponse.getResourceType());
	}

	/**
	 * Test lock ballot boxes different election event id.
	 */
	@Test
	public void testLockBallotsDifferentElectionEventId() {

		/* Preparation */
		String electionEventId = "2";
		List<String> ballotsToLock = new ArrayList<String>();
		ballotsToLock.add("a");

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		Ballot ballot = new Ballot();
		ballot.setId("1");
		ballot.setElectionEvent(electionEvent);

		List<Ballot> ballots = new ArrayList<Ballot>();
		ballots.add(ballot);

		/* Expectations */
		Mockito.when(mockBallotRepository.findById("a")).thenReturn(Optional.of(ballot));

		/* Execution */
		LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockBallots(electionEventId, ballotsToLock);

		/* Verification */
		Mockito.verify(mockBallotRepository).findById("a");

		assertNotNull(lockEntitiesResponse);
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(1, lockEntitiesResponse.getErrors().size());
		assertEquals("Ballot", lockEntitiesResponse.getErrors().get(0).getResource());
		assertEquals("id", lockEntitiesResponse.getErrors().get(0).getField());
		assertEquals("a", lockEntitiesResponse.getErrors().get(0).getValue());
		assertEquals("system.invalid.election.event.id.for.ballot", lockEntitiesResponse.getErrors().get(0).getCode());
		assertEquals(null, lockEntitiesResponse.getResourceType());
	}

}
