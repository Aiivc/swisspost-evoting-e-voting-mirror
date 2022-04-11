/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.votingCardSet.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.UnlockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.model.repository.VotingCardSetRepository;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetLockService;

/**
 * The Class VotingCardSetLockServiceImplTest.
 */
public class VotingCardSetLockServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final VotingCardSetLockService classUnderTest = new VotingCardSetLockServiceImpl();

	/**
	 * The mock voting card set repository.
	 */
	@Mock
	private VotingCardSetRepository mockVotingCardSetRepository;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test lock voting card sets happy path.
	 */
	@Test
	public void testLockVotingCardSetsHappyPath() {

		/* Preparation */
		final String electionEventId = "1";
		final String vcsId = "1";
		final String verificationCardSetId = "verCardSet1";

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final List<String> votingCardSetsToLock = new ArrayList<>();
		votingCardSetsToLock.add(vcsId);

		final VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId(vcsId);
		votingCardSet.setElectionEvent(electionEvent);
		votingCardSet.setStatus(Status.NEW);
		votingCardSet.setVerificationCardSetId(verificationCardSetId);

		final List<VotingCardSet> votingCardSets = new ArrayList<>();
		votingCardSets.add(votingCardSet);

		/* Expectations */
		Mockito.when(mockVotingCardSetRepository.findOne(vcsId)).thenReturn(votingCardSet);

		Mockito.when(mockVotingCardSetRepository.findAll(votingCardSetsToLock)).thenReturn(votingCardSets);

		/* Execution */
		final LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockVotingCardSets(electionEventId, votingCardSetsToLock);

		/* Verification */
		Mockito.verify(mockVotingCardSetRepository).findOne(vcsId);
		Mockito.verify(mockVotingCardSetRepository).findAll(votingCardSetsToLock);
		Mockito.verify(mockVotingCardSetRepository).save(votingCardSet);

		assertNotNull(lockEntitiesResponse);
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(1, lockEntitiesResponse.getNumberOfEntitiesLocked());
		assertEquals(0, lockEntitiesResponse.getErrors().size());
		assertEquals("VotingCardSet", lockEntitiesResponse.getResourceType());
	}

	@Test
	public void testLockVotingCardSetsAlreadyLocked() {

		/* Preparation */
		final String electionEventId = "1";
		final String vcsId = "1";
		final String verificationCardSetId = "verCardSet1";

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final List<String> votingCardSetsToLock = new ArrayList<>();
		votingCardSetsToLock.add(vcsId);

		final VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId(vcsId);
		votingCardSet.setElectionEvent(electionEvent);
		votingCardSet.setStatus(Status.LOCKED);
		votingCardSet.setVerificationCardSetId(verificationCardSetId);

		final List<VotingCardSet> votingCardSets = new ArrayList<>();
		votingCardSets.add(votingCardSet);

		/* Expectations */
		Mockito.when(mockVotingCardSetRepository.findOne(vcsId)).thenReturn(votingCardSet);
		Mockito.when(mockVotingCardSetRepository.findAll(votingCardSetsToLock)).thenReturn(votingCardSets);

		/* Execution */
		final LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockVotingCardSets(electionEventId, votingCardSetsToLock);

		/* Verification */
		Mockito.verify(mockVotingCardSetRepository).findOne(vcsId);
		Mockito.verify(mockVotingCardSetRepository).findAll(votingCardSetsToLock);

		assertNotNull(lockEntitiesResponse);
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesLocked());
		assertEquals(0, lockEntitiesResponse.getErrors().size());
		assertEquals("VotingCardSet", lockEntitiesResponse.getResourceType());
	}

	/**
	 * Test lock voting card set not found.
	 */
	@Test
	public void testLockVotingCardSetNotFound() {

		/* Preparation */
		final String electionEventId = "1";

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final String vcsId = "1";
		final List<String> votingCardSetsToLock = new ArrayList<>();
		votingCardSetsToLock.add(vcsId);

		/* Expectations */
		Mockito.when(mockVotingCardSetRepository.findOne(vcsId)).thenReturn(null);

		Mockito.when(mockVotingCardSetRepository.findAll(votingCardSetsToLock)).thenReturn(null);

		/* Execution */
		final LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockVotingCardSets(electionEventId, votingCardSetsToLock);

		/* Verification */
		Mockito.verify(mockVotingCardSetRepository).findOne(vcsId);
		Mockito.verify(mockVotingCardSetRepository).findAll(votingCardSetsToLock);

		assertNotNull(lockEntitiesResponse);
		assertEquals(1, lockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(0, lockEntitiesResponse.getErrors().size());
		assertEquals("VotingCardSet", lockEntitiesResponse.getResourceType());
	}

	/**
	 * Test lock voting card sets different election event id.
	 */
	@Test
	public void testLockVotingCardSetsDifferentElectionEventId() {

		/* Preparation */
		final String electionEventId = "2";

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final String vcsId = "1";
		final List<String> votingCardSetsToLock = new ArrayList<>();
		votingCardSetsToLock.add(vcsId);

		final VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId(vcsId);
		votingCardSet.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockVotingCardSetRepository.findOne(vcsId)).thenReturn(votingCardSet);

		/* Execution */
		final LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockVotingCardSets(electionEventId, votingCardSetsToLock);

		/* Verification */
		Mockito.verify(mockVotingCardSetRepository).findOne(vcsId);

		assertNotNull(lockEntitiesResponse);
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(1, lockEntitiesResponse.getErrors().size());
		assertEquals("VotingCardSet", lockEntitiesResponse.getErrors().get(0).getResource());
		assertEquals("id", lockEntitiesResponse.getErrors().get(0).getField());
		assertEquals(vcsId, lockEntitiesResponse.getErrors().get(0).getValue());
		assertEquals("system.invalid.election.event.id.for.votingCardSet", lockEntitiesResponse.getErrors().get(0).getCode());
		assertNull(lockEntitiesResponse.getResourceType());
	}

	/**
	 * Test unlock voting card sets happy path.
	 */
	@Test
	public void testUnlockVotingCardSetsHappyPath() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> votingCardSetToUnlock = new ArrayList<>();
		votingCardSetToUnlock.add("a");

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId("1");
		votingCardSet.setElectionEvent(electionEvent);

		final List<VotingCardSet> votingCardSets = new ArrayList<>();
		votingCardSets.add(votingCardSet);

		/* Expectations */
		Mockito.when(mockVotingCardSetRepository.findOne("a")).thenReturn(votingCardSet);

		Mockito.when(mockVotingCardSetRepository.findAll(votingCardSetToUnlock)).thenReturn(votingCardSets);

		/* Execution */
		final UnlockEntitiesResponse unlockEntitiesResponse = classUnderTest.unlockVotingCardSets(electionEventId, votingCardSetToUnlock);

		/* Verification */
		Mockito.verify(mockVotingCardSetRepository).findOne("a");
		Mockito.verify(mockVotingCardSetRepository).findAll(votingCardSetToUnlock);
		Mockito.verify(mockVotingCardSetRepository).save(votingCardSet);

		assertNotNull(unlockEntitiesResponse);
		assertNull(unlockEntitiesResponse.getEntitiesNotUnlocked());
		assertEquals(0, unlockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(0, unlockEntitiesResponse.getErrors().size());
		assertEquals("VotingCardSet", unlockEntitiesResponse.getResourceType());
	}

	/**
	 * Test unlock voting card sets not found.
	 */
	@Test
	public void testUnlockVotingCardSetsNotFound() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> votingCardSetsToUnlock = new ArrayList<>();
		votingCardSetsToUnlock.add("a");

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId("1");
		votingCardSet.setElectionEvent(electionEvent);

		final List<VotingCardSet> votingCardSets = new ArrayList<>();
		votingCardSets.add(votingCardSet);

		/* Expectations */
		Mockito.when(mockVotingCardSetRepository.findOne("a")).thenReturn(null);

		Mockito.when(mockVotingCardSetRepository.findAll(votingCardSetsToUnlock)).thenReturn(votingCardSets);

		/* Execution */
		final UnlockEntitiesResponse unlockEntitiesResponse = classUnderTest.unlockVotingCardSets(electionEventId, votingCardSetsToUnlock);

		/* Verification */
		Mockito.verify(mockVotingCardSetRepository).findOne("a");
		Mockito.verify(mockVotingCardSetRepository).findAll(votingCardSetsToUnlock);
		Mockito.verify(mockVotingCardSetRepository).save(votingCardSet);

		assertNotNull(unlockEntitiesResponse);
		assertNull(unlockEntitiesResponse.getEntitiesNotUnlocked());
		assertEquals(0, unlockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(0, unlockEntitiesResponse.getErrors().size());
		assertEquals("VotingCardSet", unlockEntitiesResponse.getResourceType());
	}

	/**
	 * Test unlock voting card sets different election event id.
	 */
	@Test
	public void testUnlockVotingCardSetsDifferentElectionEventId() {

		/* Preparation */
		final String electionEventId = "2";
		final List<String> votingCardSetsToUnlock = new ArrayList<>();
		votingCardSetsToUnlock.add("a");

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId("1");
		votingCardSet.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockVotingCardSetRepository.findOne("a")).thenReturn(votingCardSet);

		/* Execution */
		final UnlockEntitiesResponse unlockEntitiesResponse = classUnderTest.unlockVotingCardSets(electionEventId, votingCardSetsToUnlock);

		/* Verification */
		Mockito.verify(mockVotingCardSetRepository).findOne("a");

		assertNotNull(unlockEntitiesResponse);
		assertNull(unlockEntitiesResponse.getEntitiesNotUnlocked());
		assertEquals(0, unlockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(1, unlockEntitiesResponse.getErrors().size());
		assertEquals("VotingCardSet", unlockEntitiesResponse.getErrors().get(0).getResource());
		assertEquals("id", unlockEntitiesResponse.getErrors().get(0).getField());
		assertEquals("a", unlockEntitiesResponse.getErrors().get(0).getValue());
		assertEquals("system.invalid.election.event.id.for.votingCardSet", unlockEntitiesResponse.getErrors().get(0).getCode());
		assertEquals("VotingCardSet", unlockEntitiesResponse.getResourceType());
	}
}
