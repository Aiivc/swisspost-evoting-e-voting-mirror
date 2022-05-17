/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.contest.service.impl;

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

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.contest.service.ContestLockService;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.ContestRepository;

/**
 * The Class ContestLockServiceImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class ContestLockServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ContestLockService classUnderTest = new ContestLockServiceImpl();

	/**
	 * The mock ballot repository.
	 */
	@Mock
	private ContestRepository mockContestRepository;

	/**
	 * Test lock electoral authorities happy path.
	 */
	@Test
	public void testLockContestsHappyPath() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> contestsToLock = new ArrayList<String>();
		contestsToLock.add("a");

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final Contest contest = new Contest();
		contest.setId("1");
		contest.setElectionEvent(electionEvent);

		final List<Contest> contests = new ArrayList<Contest>();
		contests.add(contest);

		/* Expectations */
		Mockito.when(mockContestRepository.findById("a")).thenReturn(Optional.of(contest));

		Mockito.when(mockContestRepository.findAllById(contestsToLock)).thenReturn(contests);

		/* Execution */
		final LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockContests(electionEventId, contestsToLock);

		/* Verification */
		Mockito.verify(mockContestRepository).findById("a");
		Mockito.verify(mockContestRepository).findAllById(contestsToLock);
		Mockito.verify(mockContestRepository).save(contest);

		assertNotNull(lockEntitiesResponse);
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(1, lockEntitiesResponse.getNumberOfEntitiesLocked());
		assertEquals(0, lockEntitiesResponse.getErrors().size());
		assertEquals("Contest", lockEntitiesResponse.getResourceType());
	}

	@Test
	public void testLockContestsAlreadyLocked() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> contestsToLock = new ArrayList<String>();
		contestsToLock.add("a");

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final Contest contest = new Contest();
		contest.setId("1");
		contest.setStatus(Status.LOCKED);
		contest.setElectionEvent(electionEvent);

		final List<Contest> contests = new ArrayList<Contest>();
		contests.add(contest);

		/* Expectations */
		Mockito.when(mockContestRepository.findById("a")).thenReturn(Optional.of(contest));

		Mockito.when(mockContestRepository.findAllById(contestsToLock)).thenReturn(contests);

		/* Execution */
		final LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockContests(electionEventId, contestsToLock);

		/* Verification */
		Mockito.verify(mockContestRepository).findById("a");
		Mockito.verify(mockContestRepository).findAllById(contestsToLock);

		assertNotNull(lockEntitiesResponse);
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesLocked());
		assertEquals(0, lockEntitiesResponse.getErrors().size());
		assertEquals("Contest", lockEntitiesResponse.getResourceType());
	}

	/**
	 * Test lock electoral authorities not found.
	 */
	@Test
	public void testLockContestsNotFound() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> contestsToLock = new ArrayList<String>();
		contestsToLock.add("a");

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final Contest contest = new Contest();
		contest.setId("1");
		contest.setElectionEvent(electionEvent);

		final List<Contest> contests = new ArrayList<Contest>();
		contests.add(contest);

		/* Expectations */
		Mockito.when(mockContestRepository.findById("a")).thenReturn(Optional.empty());

		Mockito.when(mockContestRepository.findAllById(contestsToLock)).thenReturn(contests);

		/* Execution */
		final LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockContests(electionEventId, contestsToLock);

		/* Verification */
		Mockito.verify(mockContestRepository).findById("a");
		Mockito.verify(mockContestRepository).findAllById(contestsToLock);
		Mockito.verify(mockContestRepository).save(contest);

		assertNotNull(lockEntitiesResponse);
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(0, lockEntitiesResponse.getErrors().size());
		assertEquals("Contest", lockEntitiesResponse.getResourceType());
	}

	/**
	 * Test lock electoral authorities different election event id.
	 */
	@Test
	public void testLockContestsDifferentElectionEventId() {

		/* Preparation */
		final String electionEventId = "2";
		final List<String> contestsToLock = new ArrayList<String>();
		contestsToLock.add("a");

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final Contest contest = new Contest();
		contest.setId("1");
		contest.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockContestRepository.findById("a")).thenReturn(Optional.of(contest));

		/* Execution */
		final LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockContests(electionEventId, contestsToLock);

		/* Verification */
		Mockito.verify(mockContestRepository).findById("a");

		assertNotNull(lockEntitiesResponse);
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(1, lockEntitiesResponse.getErrors().size());
		assertEquals("Contest", lockEntitiesResponse.getErrors().get(0).getResource());
		assertEquals("id", lockEntitiesResponse.getErrors().get(0).getField());
		assertEquals("a", lockEntitiesResponse.getErrors().get(0).getValue());
		assertEquals("system.invalid.election.event.id.for.contest", lockEntitiesResponse.getErrors().get(0).getCode());
		assertNull(lockEntitiesResponse.getResourceType());
	}

}
