/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.service.impl;

import static java.util.Arrays.asList;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Matchers.anyString;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import ch.post.it.evoting.backoffice.election.information.binding.service.BallotsAndContestsBindingService;
import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.contest.service.ContestRemoveService;
import ch.post.it.evoting.backoffice.election.information.contest.service.ContestService;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.ContestData;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestsBallots;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.ContestRepository;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.bean.HasBindingsResponse;

/**
 * The Class ContestRemoveProxyImplTest.
 */
public class ContestRemoveProxyImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ContestRemoveProxyImpl classUnderTest = new ContestRemoveProxyImpl();

	/**
	 * The mock contest remove service.
	 */
	@Mock
	private ContestRemoveService mockContestRemoveService;

	/**
	 * The mock election event service.
	 */
	@Mock
	private ElectionEventService mockElectionEventService;

	/**
	 * The mock contest service.
	 */
	@Mock
	private ContestService mockContestService;

	/**
	 * The mock contest repository.
	 */
	@Mock
	private ContestRepository mockContestRepository;

	/**
	 * The mock ballots and contests binding service
	 */
	@Mock
	private BallotsAndContestsBindingService ballotsAndContestsBindingService;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test remove contests happy path.
	 */
	@Test
	public void testRemoveContestsHappyPath() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> contestsIdsToRemove = new ArrayList<>();
		contestsIdsToRemove.add("a");
		contestsIdsToRemove.add("b");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(contestsIdsToRemove);

		final List<ResponseError> errors = new ArrayList<>();
		final RemoveEntitiesResponse removeContestsResponse = new RemoveEntitiesResponse();
		removeContestsResponse.setResourceType("Contest");
		removeContestsResponse.setErrors(errors);

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final ContestData contestData = new ContestData();
		final Contest contest1 = new Contest();
		contest1.setId("a");
		contest1.setStatus(Status.NEW);
		contest1.setElectionEvent(electionEvent);
		final Contest contest2 = new Contest();
		contest2.setId("b");
		contest2.setStatus(Status.NEW);
		contest2.setElectionEvent(electionEvent);
		contestData.getContests().add(contest1);
		contestData.getContests().add(contest2);

		final List<Contest> contestsToDelete = asList(contest1, contest2);

		/* Expectations */
		Mockito.when(mockContestService.getContestById(anyString())).thenReturn(contestData);

		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockContestRemoveService.getContestsToDelete(electionEventId, contestsIdsToRemove)).thenReturn(contestsToDelete);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeContests(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(0, result.getErrors().size());
		assertEquals("Contest", result.getResourceType());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockContestRemoveService).getContestsToDelete(electionEventId, contestsIdsToRemove);
	}

	/**
	 * Test remove contests election event does not exist.
	 */
	@Test
	public void testRemoveContestsElectionEventDoesNotExist() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> contestsToRemove = new ArrayList<>();
		contestsToRemove.add("a");
		contestsToRemove.add("b");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(contestsToRemove);

		final ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getErrors().add(ResponseError.createError("Contest", "test", "test"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeContests(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(1, result.getErrors().size());
		assertEquals("test", result.getErrors().get(0).getCode());
		assertEquals("test", result.getErrors().get(0).getField());
		assertEquals("Contest", result.getErrors().get(0).getResource());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);
	}

	/**
	 * Test delete contests election event ids not equal.
	 */
	@Test
	public void testRemoveContestElectionEventIdsNotEqual() {

		/* Preparation */
		final String electionEventId = "55";
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final ElectionEvent secondElectionEvent = new ElectionEvent();
		secondElectionEvent.setId("2");

		final List<String> contestsIdsToDelete = new ArrayList<>();
		contestsIdsToDelete.add("100");
		contestsIdsToDelete.add("200");

		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(contestsIdsToDelete);

		final Contest contest = new Contest();
		contest.setId("100");
		contest.setElectionEvent(electionEvent);
		contest.setStatus(Status.NEW);

		final Contest contest2 = new Contest();
		contest.setId("200");
		contest.setElectionEvent(electionEvent);
		contest.setStatus(Status.NEW);

		final ContestData contestData = new ContestData();
		contestData.setElectionEventTitle("TITLE");
		contestData.getContests().add(contest);
		contestData.getContests().add(contest2);

		RemoveEntitiesResponse removeContestsResponse = new RemoveEntitiesResponse();

		final ElectionEventData electionEventData = new ElectionEventData();

		Mockito.when(mockContestService.getContestById(anyString())).thenReturn(contestData);
		Mockito.when(mockContestService.getContestById(anyString())).thenReturn(contestData);
		Mockito.when(mockElectionEventService.getElectionEventById(anyString())).thenReturn(electionEventData);

		/* Execution */
		removeContestsResponse = classUnderTest.removeContests(electionEventId, entitiesToRemove);

		/* Verification */

		assertNotNull(removeContestsResponse.getErrors());
		assertEquals(2, removeContestsResponse.getErrors().size());
		assertEquals("Contest", removeContestsResponse.getErrors().get(0).getResource());
		assertEquals("id", removeContestsResponse.getErrors().get(0).getField());
		assertEquals("200", removeContestsResponse.getErrors().get(0).getValue());
		assertEquals("system.invalid.election.event.id.for.contest", removeContestsResponse.getErrors().get(0).getCode());
	}

	/**
	 * Test remove contests service locked error.
	 */
	@Test
	public void testRemoveContestsServiceLockedError() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> contestsToRemove = new ArrayList<>();
		contestsToRemove.add("a");
		contestsToRemove.add("b");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(contestsToRemove);

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		final List<ResponseError> errors = new ArrayList<>();
		final RemoveEntitiesResponse removeContestsResponse = new RemoveEntitiesResponse();
		removeContestsResponse.setResourceType("Contest");
		removeContestsResponse.setErrors(errors);

		final ElectionEventData electionEventData = new ElectionEventData();

		errors.add(ResponseError.createError("Contest", "test", "code"));

		final ContestData contestData = new ContestData();
		final Contest contest1 = new Contest();
		contest1.setId("a");
		contest1.setStatus(Status.LOCKED);
		contest1.setElectionEvent(electionEvent);

		final Contest contest2 = new Contest();
		contest2.setId("b");
		contest2.setStatus(Status.NEW);
		contestData.getContests().add(contest1);
		contestData.getContests().add(contest2);
		contest2.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockContestService.getContestById(anyString())).thenReturn(contestData);

		Mockito.when(ballotsAndContestsBindingService.getDatabaseBoundBallotsToContest(contest2)).thenReturn(new HashSet<>());

		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeContests(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(2, result.getErrors().size());
		assertEquals("Contest", result.getResourceType());
		assertEquals("Contest", result.getErrors().get(0).getResource());
		assertEquals("id", result.getErrors().get(0).getField());
		assertEquals("contest.cannot.delete.locked", result.getErrors().get(0).getCode());
		assertEquals("id", result.getErrors().get(1).getField());
		assertEquals("contest.cannot.delete.locked", result.getErrors().get(1).getCode());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);
	}

	/**
	 * Test remove contests service locked ballot.
	 */
	@Test
	public void testRemoveContestsServiceLockedBallot() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> contestsToRemove = new ArrayList<>();
		contestsToRemove.add("a");
		contestsToRemove.add("b");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(contestsToRemove);

		final List<ResponseError> errors = new ArrayList<>();
		final RemoveEntitiesResponse removeContestsResponse = new RemoveEntitiesResponse();
		removeContestsResponse.setResourceType("Contest");
		removeContestsResponse.setErrors(errors);

		final ElectionEventData electionEventData = new ElectionEventData();

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		errors.add(ResponseError.createError("Contest", "test", "code"));

		final Ballot ballot = new Ballot();
		ballot.setId("b1");
		ballot.setStatus(Status.LOCKED);

		final ContestData contestData = new ContestData();
		final Contest contest1 = new Contest();
		contest1.setId("a");
		contest1.setStatus(Status.NEW);
		contest1.setElectionEvent(electionEvent);

		final ContestsBallots contestsBallot = new ContestsBallots();
		contestsBallot.getPrimaryKey().setContest(contest1);
		contestsBallot.getPrimaryKey().setBallot(ballot);
		contest1.getContestsBallots().add(contestsBallot);

		final Contest contest2 = new Contest();
		contest2.setId("b");
		contest2.setStatus(Status.NEW);
		contest2.setElectionEvent(electionEvent);
		contestData.getContests().add(contest1);
		contestData.getContests().add(contest2);

		/* Expectations */
		Mockito.when(mockContestService.getContestById(anyString())).thenReturn(contestData);

		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeContests(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(2, result.getErrors().size());
		assertEquals("Contest", result.getResourceType());
		assertEquals("Contest", result.getErrors().get(0).getResource());
		assertEquals("id", result.getErrors().get(0).getField());
		assertEquals("contest.cannot.delete.locked.ballots", result.getErrors().get(0).getCode());
		assertEquals("id", result.getErrors().get(1).getField());
		assertEquals("contest.cannot.delete.locked.ballots", result.getErrors().get(1).getCode());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);
	}

	/**
	 * Test has bindings happy path.
	 */
	@Test
	public void testHasBindingsHappyPath() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> contestsToRemove = new ArrayList<String>();
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(contestsToRemove);

		final HasBindingsData hasBindingsData = new HasBindingsData();
		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockContestRemoveService.hasBindings(electionEventId, contestsToRemove)).thenReturn(hasBindingsData);

		/* Execution */
		final HasBindingsResponse result = classUnderTest.hasBindings(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(0, result.getErrors().size());
		assertEquals("Contest", result.getResourceType());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);
		Mockito.verify(mockContestRemoveService).hasBindings(electionEventId, contestsToRemove);
	}

	/**
	 * Test has bindings with errors.
	 */
	@Test
	public void testHasBindingsWithErrors() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> contestsToRemove = new ArrayList<>();
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(contestsToRemove);

		final HasBindingsData hasBindingsData = new HasBindingsData();
		hasBindingsData.getErrors().add(ResponseError.createError("resource", "field", "code"));
		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
		Mockito.when(mockContestRemoveService.hasBindings(electionEventId, contestsToRemove)).thenReturn(hasBindingsData);

		/* Execution */
		final HasBindingsResponse result = classUnderTest.hasBindings(electionEventId, entitiesToRemove);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);
		Mockito.verify(mockContestRemoveService).hasBindings(electionEventId, contestsToRemove);

		assertNotNull(result);
		assertEquals(1, result.getErrors().size());
		assertEquals("Contest", result.getResourceType());
		assertEquals("resource", result.getErrors().get(0).getResource());
		assertEquals("field", result.getErrors().get(0).getField());
		assertEquals("code", result.getErrors().get(0).getCode());
	}

	/**
	 * Test remove all contests happy path.
	 */
	@Test
	public void testRemoveAllContestsHappyPath() {

		/* Preparation */
		final String electionEventId = "1";
		final List<ResponseError> errors = new ArrayList<>();
		final RemoveEntitiesResponse removeContestsResponse = new RemoveEntitiesResponse();
		removeContestsResponse.setErrors(errors);
		removeContestsResponse.setResourceType("Contest");

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final Contest ballotBox = new Contest();
		ballotBox.setId("a");
		ballotBox.setStatus(Status.NEW);
		ballotBox.setElectionEvent(electionEvent);

		final List<Contest> contests = new ArrayList<>();
		contests.add(ballotBox);

		final List<String> electoralAuthoritiesToRemove = new ArrayList<>();
		electoralAuthoritiesToRemove.add("a");
		electoralAuthoritiesToRemove.add("b");

		final ContestData contestDataA = new ContestData();
		final Contest contestA = new Contest();
		contestA.setId("a");
		contestA.setStatus(Status.NEW);
		contestA.setElectionEvent(electionEvent);

		final ContestData contestDataB = new ContestData();
		final Contest contestB = new Contest();
		contestB.setId("b");
		contestB.setStatus(Status.NEW);
		contestB.setElectionEvent(electionEvent);

		contestDataA.getContests().add(contestA);
		contestDataB.getContests().add(contestB);

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockContestRepository.findContestIdsForElectionEvent(electionEventId)).thenReturn(electoralAuthoritiesToRemove);

		Mockito.when(mockContestService.getContestById("a")).thenReturn(contestDataA);

		Mockito.when(mockContestService.getContestById("b")).thenReturn(contestDataB);

		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeAllContests(electionEventId);

		/* Verification */
		Mockito.verify(mockContestService).getContestById("a");

		Mockito.verify(mockContestService).getContestById("b");

		assertNotNull(result);
		assertEquals(0, result.getErrors().size());
		assertEquals("Contest", result.getResourceType());
		assertEquals(0, result.getIdsNotDeleted().size());
		assertEquals(0, result.getNumberOfEntitiesWithLockedChildren());
		assertEquals(0, result.getNumberOfLockedEntities());
	}

}
