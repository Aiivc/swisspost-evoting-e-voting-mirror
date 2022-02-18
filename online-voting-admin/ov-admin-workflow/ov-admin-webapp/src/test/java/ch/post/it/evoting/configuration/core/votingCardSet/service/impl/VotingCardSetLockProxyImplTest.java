/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCardSet.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.model.repository.VotingCardSetRepository;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetLockService;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetService;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.VotingCardSetData;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;
import ch.post.it.evoting.configuration.core.votingCardSet.service.VotingCardSetLockProxy;

/**
 * The Class VotingCardSetLockProxyImplTest.
 */
public class VotingCardSetLockProxyImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private VotingCardSetLockProxy classUnderTest;

	/**
	 * The mock election event service.
	 */
	@Mock
	private ElectionEventService mockElectionEventService;

	/**
	 * The mock voting card set service.
	 */
	@Mock
	private VotingCardSetService mockVotingCardSetService;

	/**
	 * The mock voting card set lock service.
	 */
	@Mock
	private VotingCardSetLockService mockVotingCardSetLockService;

	/**
	 * The mock field strictness validator.
	 */
	@Mock
	private FieldStrictnessValidator mockFieldStrictnessValidator;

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
		classUnderTest = new VotingCardSetLockProxyImpl();
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test lock voting card sets happy path.
	 */
	@Test
	public void testLockVotingCardSetsHappyPath() {

		/* Preparations */
		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("VotingCardSet");

		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("a");

		ElectionEventData electionEventData = new ElectionEventData();

		BallotBox bb1 = new BallotBox();
		bb1.setStatus(Status.LOCKED);

		VotingCardSet vcs1 = new VotingCardSet();
		vcs1.setId("a");
		vcs1.setBallotBox(bb1);
		vcs1.setElectionEvent(electionEvent);

		VotingCardSetData votingCardSetData = new VotingCardSetData();
		votingCardSetData.getVotingCardSets().add(vcs1);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockVotingCardSetService.getVotingCardSetById("a")).thenReturn(votingCardSetData);

		List<String> list = new ArrayList<>();
		list.add("a");

		Mockito.when(mockVotingCardSetLockService.lockVotingCardSets(electionEventId, list)).thenReturn(lockEntitiesResponse);

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockVotingCardSets(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockVotingCardSetService, Mockito.times(2)).getVotingCardSetById("a");

		Mockito.verify(mockVotingCardSetLockService).lockVotingCardSets(electionEventId, list);

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(0, result.getErrors().size());
		assertEquals("VotingCardSet", result.getResourceType());
	}

	/**
	 * Test lock voting card sets different election event.
	 */
	@Test
	public void testLockVotingCardSetsDifferentElectionEvent() {

		/* Preparations */
		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("VotingCardSet");

		String electionEventId = "1";
		EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("a");

		ElectionEventData electionEventData = new ElectionEventData();

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("differentID");

		VotingCardSet vcs1 = new VotingCardSet();
		vcs1.setBallotBox(new BallotBox());
		vcs1.setElectionEvent(electionEvent);

		VotingCardSetData votingCardSetData = new VotingCardSetData();
		votingCardSetData.getVotingCardSets().add(vcs1);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockVotingCardSetService.getVotingCardSetById("a")).thenReturn(votingCardSetData);

		List<String> list = new ArrayList<>();
		list.add("a");

		Mockito.when(mockVotingCardSetLockService.lockVotingCardSets(electionEventId, list)).thenReturn(lockEntitiesResponse);

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockVotingCardSets(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockVotingCardSetService).getVotingCardSetById("a");

		Mockito.verify(mockVotingCardSetLockService, Mockito.never()).lockVotingCardSets(electionEventId, list);

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(null, result.getResourceType());
		assertEquals(1, result.getErrors().size());
		assertEquals("VotingCardSet", result.getErrors().get(0).getResource());
		assertEquals("id", result.getErrors().get(0).getField());
		assertEquals("system.invalid.election.event.id.for.votingCardSet", result.getErrors().get(0).getCode());
	}

	/**
	 * Test lock voting card sets no ballot box from form.
	 */
	@Test
	public void testLockVotingCardSetsNoBallotBoxFromForm() {

		/* Preparations */
		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("VotingCardSet");

		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("a");

		ElectionEventData electionEventData = new ElectionEventData();

		VotingCardSet vcs1 = new VotingCardSet();
		vcs1.setElectionEvent(electionEvent);

		VotingCardSetData votingCardSetData = new VotingCardSetData();
		votingCardSetData.getVotingCardSets().add(vcs1);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockVotingCardSetService.getVotingCardSetById("a")).thenReturn(votingCardSetData);

		List<String> list = new ArrayList<>();
		list.add("a");

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockVotingCardSets(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockVotingCardSetService, Mockito.times(2)).getVotingCardSetById("a");

		Mockito.verify(mockVotingCardSetLockService, Mockito.never()).lockVotingCardSets(electionEventId, list);

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(1, result.getNumberOfEntitiesNotReady());
		assertEquals("VotingCardSet", result.getResourceType());
		assertEquals(1, result.getErrors().size());
		assertEquals("VotingCardSet", result.getErrors().get(0).getResource());
		assertEquals("ballotBox", result.getErrors().get(0).getField());
		assertEquals("cannot.lock.votingCardSet.without.locked.bound.ballotBox", result.getErrors().get(0).getCode());
	}

	/**
	 * Test lock voting card sets ballot box not locked from form.
	 */
	@Test
	public void testLockVotingCardSetsBallotBoxNotLockedFromForm() {

		/* Preparations */
		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("VotingCardSet");

		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("a");

		ElectionEventData electionEventData = new ElectionEventData();

		BallotBox bb1 = new BallotBox();
		bb1.setStatus(Status.NEW);

		VotingCardSet vcs1 = new VotingCardSet();
		vcs1.setElectionEvent(electionEvent);
		vcs1.setBallotBox(bb1);

		VotingCardSetData votingCardSetData = new VotingCardSetData();
		votingCardSetData.getVotingCardSets().add(vcs1);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockVotingCardSetService.getVotingCardSetById("a")).thenReturn(votingCardSetData);

		List<String> list = new ArrayList<>();
		list.add("a");

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockVotingCardSets(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockVotingCardSetService, Mockito.times(2)).getVotingCardSetById("a");

		Mockito.verify(mockVotingCardSetLockService, Mockito.never()).lockVotingCardSets(electionEventId, list);

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(1, result.getNumberOfEntitiesNotReady());
		assertEquals("VotingCardSet", result.getResourceType());
		assertEquals(1, result.getErrors().size());
		assertEquals("VotingCardSet", result.getErrors().get(0).getResource());
		assertEquals("ballotBox", result.getErrors().get(0).getField());
		assertEquals("cannot.lock.votingCardSet.without.locked.bound.ballotBox", result.getErrors().get(0).getCode());
	}

	/**
	 * Test lock voting card sets no ballot box from list.
	 */
	@Test
	public void testLockVotingCardSetsNoBallotBoxFromList() {

		/* Preparations */
		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("VotingCardSet");

		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("a");
		entitiesToLock.setIgnoreNotBoundToLockedEntities(true);

		ElectionEventData electionEventData = new ElectionEventData();

		VotingCardSet vcs1 = new VotingCardSet();
		vcs1.setElectionEvent(electionEvent);

		VotingCardSetData votingCardSetData = new VotingCardSetData();
		votingCardSetData.getVotingCardSets().add(vcs1);

		List<String> list = new ArrayList<>();
		list.add("a");

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockVotingCardSetService.getVotingCardSetById("a")).thenReturn(votingCardSetData);

		Mockito.when(mockVotingCardSetLockService.lockVotingCardSets(electionEventId, list)).thenReturn(lockEntitiesResponse);

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockVotingCardSets(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockVotingCardSetService, Mockito.times(2)).getVotingCardSetById("a");

		Mockito.verify(mockVotingCardSetLockService).lockVotingCardSets(electionEventId, list);

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(1, result.getNumberOfEntitiesNotReady());
		assertEquals("VotingCardSet", result.getResourceType());
		assertEquals(0, result.getErrors().size());
	}

	/**
	 * Test lock voting card sets some with and others without locked ballot box from list.
	 */
	@Test
	public void testLockVotingCardSetsSomeWithAndOthersWithoutLockedBallotBoxFromList() {

		/* Preparations */
		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("VotingCardSet");

		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("vcs1");
		entitiesToLock.getIdsToLock().add("vcs2");
		entitiesToLock.setIgnoreNotBoundToLockedEntities(true);

		ElectionEventData electionEventData = new ElectionEventData();

		VotingCardSet vcs1 = new VotingCardSet();
		vcs1.setElectionEvent(electionEvent);
		VotingCardSetData votingCardSetData1 = new VotingCardSetData();
		votingCardSetData1.getVotingCardSets().add(vcs1);

		BallotBox bb2 = new BallotBox();
		bb2.setStatus(Status.LOCKED);

		VotingCardSet vcs2 = new VotingCardSet();
		vcs2.setElectionEvent(electionEvent);
		vcs2.setBallotBox(bb2);
		VotingCardSetData votingCardSetData2 = new VotingCardSetData();
		votingCardSetData2.getVotingCardSets().add(vcs2);

		List<String> list = new ArrayList<>();
		list.add("vcs1");
		list.add("vcs2");

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockVotingCardSetService.getVotingCardSetById("vcs1")).thenReturn(votingCardSetData1);

		Mockito.when(mockVotingCardSetService.getVotingCardSetById("vcs2")).thenReturn(votingCardSetData2);

		Mockito.when(mockVotingCardSetLockService.lockVotingCardSets(electionEventId, list)).thenReturn(lockEntitiesResponse);

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockVotingCardSets(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockVotingCardSetService, Mockito.times(2)).getVotingCardSetById("vcs1");

		Mockito.verify(mockVotingCardSetService, Mockito.times(2)).getVotingCardSetById("vcs2");

		Mockito.verify(mockVotingCardSetLockService).lockVotingCardSets(electionEventId, list);

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(1, result.getNumberOfEntitiesNotReady());
		assertEquals("VotingCardSet", result.getResourceType());
		assertEquals(0, result.getErrors().size());
	}

	/**
	 * Test lock voting card sets election event does not exist.
	 */
	@Test
	public void testLockVotingCardSetsElectionEventDoesNotExist() {

		/* Preparations */
		String electionEventId = "1";
		EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("a");

		ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getErrors().add(ResponseError.createError("test1", "test2", "test3"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockVotingCardSets(electionEventId, entitiesToLock);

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
	 * Test lock voting card sets invalid voting card set id.
	 */
	@Test
	public void testLockVotingCardSetsInvalidVotingCardSetId() {

		/* Preparations */
		String electionEventId = "1";
		EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("a");

		ElectionEventData electionEventData = new ElectionEventData();

		VotingCardSetData votingCardSetData = new VotingCardSetData();
		votingCardSetData.getErrors().add(ResponseError.createError("test1", "test2", "test3"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockVotingCardSetService.getVotingCardSetById("a")).thenReturn(votingCardSetData);

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockVotingCardSets(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockVotingCardSetService, Mockito.times(2)).getVotingCardSetById("a");

		assertNotNull(result);
		assertEquals(1, result.getNumberOfEntitiesNotFound());
		assertEquals(1, result.getErrors().size());
		assertEquals("VotingCardSet", result.getErrors().get(0).getResource());
		assertEquals("id", result.getErrors().get(0).getField());
		assertEquals("votingCardSet.cannot.lock.invalid.id", result.getErrors().get(0).getCode());
		assertEquals("VotingCardSet", result.getResourceType());
	}

	/**
	 * Test lock voting card sets invalid id ignore true.
	 */
	@Test
	public void testLockVotingCardSetsInvalidIdIgnoreTrue() {

		/* Preparations */
		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("VotingCardSet");

		String electionEventId = "1";
		EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("a");
		entitiesToLock.setIgnoreDeleted(true);

		ElectionEventData electionEventData = new ElectionEventData();

		VotingCardSetData votingCardSetData = new VotingCardSetData();
		votingCardSetData.getErrors().add(ResponseError.createError("test1", "test2", "test3"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockVotingCardSetService.getVotingCardSetById("a")).thenReturn(votingCardSetData);

		Mockito.when(mockVotingCardSetLockService.lockVotingCardSets(electionEventId, Arrays.asList("a"))).thenReturn(lockEntitiesResponse);

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockVotingCardSets(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockVotingCardSetService, Mockito.times(2)).getVotingCardSetById("a");

		// Mockito.verify(mockVotingCardSetLockService).lockVotingCardSets(electionEventId,
		// mapVotingCardSetIdsToChoiceCodesKey);

		assertNotNull(result);
		assertEquals(1, result.getNumberOfEntitiesNotFound());
		assertEquals(1, result.getErrors().size());
		assertEquals("VotingCardSet", result.getResourceType());
	}

	/**
	 * Test lock all voting card sets happy path.
	 */
	@Test
	public void testLockAllVotingCardSetsHappyPath() {

		/* Preparations */
		LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("VotingCardSet");

		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		ElectionEventData electionEventData = new ElectionEventData();

		BallotBox bb1 = new BallotBox();
		bb1.setStatus(Status.LOCKED);

		VotingCardSet vcs1 = new VotingCardSet();
		vcs1.setId("a");
		vcs1.setBallotBox(bb1);
		vcs1.setElectionEvent(electionEvent);

		VotingCardSetData votingCardSetData = new VotingCardSetData();
		votingCardSetData.getVotingCardSets().add(vcs1);

		List<String> idsToLock = new ArrayList<String>();
		idsToLock.add("a");

		List<String> list = new ArrayList<>();
		list.add("a");

		/* Expectations */
		Mockito.when(mockVotingCardSetRepository.findVotingCardSetIdsForElectionEvent(electionEventId)).thenReturn(idsToLock);
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockVotingCardSetService.getVotingCardSetById("a")).thenReturn(votingCardSetData);

		Mockito.when(mockVotingCardSetLockService.lockVotingCardSets(electionEventId, list)).thenReturn(lockEntitiesResponse);

		/* Execution */
		LockEntitiesResponse result = classUnderTest.lockAllVotingCardSets(electionEventId);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockVotingCardSetService, Mockito.times(2)).getVotingCardSetById("a");

		Mockito.verify(mockVotingCardSetLockService).lockVotingCardSets(electionEventId, list);

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(0, result.getErrors().size());
		assertEquals("VotingCardSet", result.getResourceType());
	}

}
