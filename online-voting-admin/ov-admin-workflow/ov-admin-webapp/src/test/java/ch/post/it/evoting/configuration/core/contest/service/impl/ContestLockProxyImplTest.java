/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.contest.service.ContestLockService;
import ch.post.it.evoting.backoffice.election.information.contest.service.ContestService;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.ContestData;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Option;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.ContestRepository;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;
import ch.post.it.evoting.configuration.core.contest.service.ContestLockProxy;

/**
 * The Class ContestLockProxyImplTest.
 */
public class ContestLockProxyImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private ContestLockProxy classUnderTest;

	/**
	 * The mock election event service.
	 */
	@Mock
	private ElectionEventService mockElectionEventService;

	/**
	 * The mock ballot box service.
	 */
	@Mock
	private ContestService mockContestService;

	/**
	 * The mock ballot box lock service.
	 */
	@Mock
	private ContestLockService mockContestLockService;

	/**
	 * The mock contest repository.
	 */
	@Mock
	private ContestRepository mockContestRepository;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		classUnderTest = new ContestLockProxyImpl();
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test lock contests happy path.
	 */
	@Test
	public void testLockContestsHappyPath() {

		/* Preparations */
		final LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("Contest");

		final String electionEventId = "1";
		final EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("a");

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getElectionEvents().add(electionEvent);

		final Ballot b1 = new Ballot();
		b1.setStatus(Status.LOCKED);

		final Attribute blankAttribute = new Attribute();
		blankAttribute.setId("blank");
		final Attribute nonBlankAttribute = new Attribute();
		nonBlankAttribute.setId("nonBlank");
		final Attribute questionAttribute = new Attribute();
		questionAttribute.setId("questionAttribute");

		final Option blankOption = new Option();
		blankOption.setAttribute(blankAttribute);
		final Option nonBlankOption = new Option();
		nonBlankOption.setAttribute(nonBlankAttribute);

		final Set<Option> options = new LinkedHashSet<>();
		options.add(nonBlankOption);
		options.add(blankOption);

		final Question q1 = new Question();
		q1.setMax(1);
		q1.setMin(1);
		q1.setBlankAttribute(blankAttribute);
		q1.addOptions(options);
		q1.setAttribute(questionAttribute);

		final Contest c1 = new Contest();
		c1.setId("a");
		c1.setStatus(Status.LOCKED);
		c1.setFullBlank(true);
		c1.setElectionEvent(electionEvent);
		c1.setQuestions(Collections.singleton(q1));

		final ContestData contestData = new ContestData();
		contestData.getContests().add(c1);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockContestService.getContestById("a")).thenReturn(contestData);

		Mockito.when(mockContestLockService.lockContests(electionEventId, entitiesToLock.getIdsToLock())).thenReturn(lockEntitiesResponse);

		/* Execution */
		final LockEntitiesResponse result = classUnderTest.lockContests(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockContestService, Mockito.atLeastOnce()).getContestById("a");

		Mockito.verify(mockContestLockService).lockContests(electionEventId, entitiesToLock.getIdsToLock());

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(0, result.getErrors().size());
		assertEquals("Contest", result.getResourceType());
	}

	// TODO:Create new tests based on new questions and attributes
	// /**
	// * Test lock contests no questions.
	// */
	// @Test
	// public void testLockContestsNoQuestionsDontIgnore() {
	//
	// /* Preparations */
	// LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
	// lockEntitiesResponse.setResourceType("Contest");
	//
	// String electionEventId = "1";
	// EntitiesToLock entitiesToLock = new EntitiesToLock();
	// entitiesToLock.getIdsToLock().add("a");
	// entitiesToLock.setIgnoreMissingFields(false);
	//
	// ElectionEvent electionEvent = new ElectionEvent();
	// electionEvent.setId("1");
	//
	// ElectionEventData electionEventData = new ElectionEventData();
	// electionEventData.getElectionEvents().add(electionEvent);
	//
	// Ballot b1 = new Ballot();
	// b1.setStatus(Status.LOCKED);
	//
	// Contest c1 = new Contest();
	// c1.setId("a");
	// c1.setStatus(Status.LOCKED);
	// c1.setElectionEvent(electionEvent);
	//
	// ContestData contestData = new ContestData();
	// contestData.getContests().add(c1);
	//
	// /* Expectations */
	// Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
	//
	// Mockito.when(mockContestService.getContestById("a")).thenReturn(contestData);
	//
	// /* Execution */
	// LockEntitiesResponse result =
	// classUnderTest.lockContests(electionEventId, entitiesToLock);
	//
	// /* Verification */
	// Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);
	//
	// Mockito.verify(mockContestService,
	// Mockito.atLeastOnce()).getContestById("a");
	//
	// assertNotNull(result);
	// assertEquals(1, result.getErrors().size());
	// assertEquals(1, result.getNumberOfEntitiesNotReady());
	// assertEquals("Contest", result.getErrors().get(0).getResource());
	// assertEquals("id", result.getErrors().get(0).getField());
	// assertEquals("contest.cannot.lock.without.questions.or.anwsers",
	// result.getErrors().get(0).getCode());
	// }
	//
	// /**
	// * Test lock contests no questions ignore.
	// */
	// @Test
	// public void testLockContestsNoQuestionsIgnore() {
	//
	// /* Preparations */
	// LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
	// lockEntitiesResponse.setResourceType("Contest");
	//
	// String electionEventId = "1";
	// EntitiesToLock entitiesToLock = new EntitiesToLock();
	// entitiesToLock.getIdsToLock().add("a");
	// entitiesToLock.setIgnoreMissingFields(true);
	//
	// ElectionEvent electionEvent = new ElectionEvent();
	// electionEvent.setId("1");
	//
	// ElectionEventData electionEventData = new ElectionEventData();
	// electionEventData.getElectionEvents().add(electionEvent);
	//
	// Ballot b1 = new Ballot();
	// b1.setStatus(Status.LOCKED);
	//
	// Contest c1 = new Contest();
	// c1.setId("a");
	// c1.setStatus(Status.NEW);
	// c1.setElectionEvent(electionEvent);
	//
	// ContestData contestData = new ContestData();
	// contestData.getContests().add(c1);
	//
	// /* Expectations */
	// Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
	//
	// Mockito.when(mockContestService.getContestById("a")).thenReturn(contestData);
	//
	// Mockito.when(mockContestLockService.lockContests(electionEventId,
	// entitiesToLock.getIdsToLock()))
	// .thenReturn(lockEntitiesResponse);
	//
	// /* Execution */
	// LockEntitiesResponse result =
	// classUnderTest.lockContests(electionEventId, entitiesToLock);
	//
	// /* Verification */
	// Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);
	//
	// Mockito.verify(mockContestService,
	// Mockito.atLeastOnce()).getContestById("a");
	//
	// Mockito.verify(mockContestLockService).lockContests(electionEventId,
	// entitiesToLock.getIdsToLock());
	//
	// assertNotNull(result);
	// assertEquals(0, result.getNumberOfEntitiesNotFound());
	// assertEquals(1, result.getNumberOfEntitiesNotReady());
	// assertEquals(0, result.getErrors().size());
	// assertEquals("Contest", result.getResourceType());
	// }

	/**
	 * Test lock contests election event does not exist.
	 */
	@Test
	public void testLockContestsElectionEventDoesNotExist() {

		/* Preparations */
		final String electionEventId = "1";
		final EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("a");

		final ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getErrors().add(ResponseError.createError("test1", "test2", "test3"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		/* Execution */
		final LockEntitiesResponse result = classUnderTest.lockContests(electionEventId, entitiesToLock);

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
	 * Test lock contests invalid contest id.
	 */
	@Test
	public void testLockContestsInvalidContestId() {

		/* Preparations */
		final String electionEventId = "1";
		final EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("a");

		final ElectionEventData electionEventData = new ElectionEventData();

		final ContestData contestData = new ContestData();
		contestData.getErrors().add(ResponseError.createError("test1", "test2", "test3"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockContestService.getContestById("a")).thenReturn(contestData);

		/* Execution */
		final LockEntitiesResponse result = classUnderTest.lockContests(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockContestService, Mockito.atLeastOnce()).getContestById("a");

		assertNotNull(result);
		assertEquals(1, result.getNumberOfEntitiesNotFound());
		assertEquals(1, result.getErrors().size());
		assertEquals("Contest", result.getErrors().get(0).getResource());
		assertEquals("id", result.getErrors().get(0).getField());
		assertEquals("contest.cannot.lock.invalid.id", result.getErrors().get(0).getCode());
		assertEquals(null, result.getResourceType());
	}

	/**
	 * Test lock contests invalid id ignore true.
	 */
	@Test
	public void testLockContestsInvalidIdIgnoreTrue() {

		/* Preparations */
		final LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("Contest");

		final String electionEventId = "1";
		final EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("a");
		entitiesToLock.setIgnoreDeleted(true);

		final ElectionEventData electionEventData = new ElectionEventData();

		final ContestData contestData = new ContestData();
		contestData.getErrors().add(ResponseError.createError("test1", "test2", "test3"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockContestService.getContestById("a")).thenReturn(contestData);

		Mockito.when(mockContestLockService.lockContests(electionEventId, entitiesToLock.getIdsToLock())).thenReturn(lockEntitiesResponse);

		/* Execution */
		final LockEntitiesResponse result = classUnderTest.lockContests(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockContestService, Mockito.atLeastOnce()).getContestById("a");

		Mockito.verify(mockContestLockService).lockContests(electionEventId, entitiesToLock.getIdsToLock());

		assertNotNull(result);
		assertEquals(1, result.getNumberOfEntitiesNotFound());
		assertEquals(0, result.getErrors().size());
		assertEquals("Contest", result.getResourceType());
	}

	/**
	 * Test lock all contests happy path.
	 */
	@Test
	public void testLockAllContestsHappyPath() {

		/* Preparations */
		final LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("Contest");

		final String electionEventId = "1";

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getElectionEvents().add(electionEvent);

		final Ballot b1 = new Ballot();
		b1.setStatus(Status.LOCKED);

		final Contest c1 = new Contest();
		c1.setId("a");
		c1.setStatus(Status.LOCKED);
		c1.setElectionEvent(electionEvent);
		// TODO add new code
		// OptionsAttributes optionsAttributes = new OptionsAttributes();
		// c1.getOptionsAttributes().add(optionsAttributes);

		final ContestData contestData = new ContestData();
		contestData.getContests().add(c1);

		final List<String> idsToLock = new ArrayList<>();
		idsToLock.add("a");

		/* Expectations */
		Mockito.when(mockContestRepository.findContestIdsForElectionEvent(electionEventId)).thenReturn(idsToLock);
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockContestService.getContestById("a")).thenReturn(contestData);

		Mockito.when(mockContestLockService.lockContests(Mockito.anyString(), Mockito.anyListOf(String.class))).thenReturn(lockEntitiesResponse);

		/* Execution */
		final LockEntitiesResponse result = classUnderTest.lockAllContests(electionEventId);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockContestService, Mockito.atLeastOnce()).getContestById("a");

		Mockito.verify(mockContestLockService).lockContests(Mockito.anyString(), Mockito.anyListOf(String.class));

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(0, result.getErrors().size());
		assertEquals("Contest", result.getResourceType());
	}

}
