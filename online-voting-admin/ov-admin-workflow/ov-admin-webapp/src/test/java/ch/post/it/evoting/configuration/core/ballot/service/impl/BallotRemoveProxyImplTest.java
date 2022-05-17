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
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotRemoveService;
import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotService;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotRepository;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.bean.HasBindingsResponse;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;

/**
 * The Class BallotRemoveProxyImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class BallotRemoveProxyImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final BallotRemoveProxyImpl classUnderTest = new BallotRemoveProxyImpl();

	/**
	 * The mock ballot remove service.
	 */
	@Mock
	private BallotRemoveService mockBallotRemoveService;

	/**
	 * The mock election event service.
	 */
	@Mock
	private ElectionEventService mockElectionEventService;

	/**
	 * The mock ballot box service.
	 */
	@Mock
	private BallotService mockBallotService;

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
	 * Test remove ballots happy path.
	 */
	@Test
	public void testRemoveBallotsHappyPath() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> ballotsToRemove = new ArrayList<String>();
		ballotsToRemove.add("a");
		ballotsToRemove.add("b");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(ballotsToRemove);

		final BallotData ballotDataA = new BallotData();
		final Ballot ballotA = new Ballot();
		ballotA.setId("a");
		ballotA.setStatus(Status.NEW);
		final BallotData ballotDataB = new BallotData();
		final Ballot ballotB = new Ballot();
		ballotB.setId("b");
		ballotB.setStatus(Status.NEW);

		ballotDataA.getBallots().add(ballotA);
		ballotDataB.getBallots().add(ballotB);

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeBallotsResponse = new RemoveEntitiesResponse();
		removeBallotsResponse.setErrors(errors);
		removeBallotsResponse.setResourceType("Ballot");

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotRemoveService.deleteBallots(electionEventId, ballotsToRemove)).thenReturn(removeBallotsResponse);

		Mockito.when(mockBallotService.getBallotById("a")).thenReturn(ballotDataA);

		Mockito.when(mockBallotService.getBallotById("b")).thenReturn(ballotDataB);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeBallots(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(0, result.getErrors().size());
		assertEquals("Ballot", result.getResourceType());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockBallotRemoveService).deleteBallots(electionEventId, ballotsToRemove);

		Mockito.verify(mockBallotService).getBallotById("a");

		Mockito.verify(mockBallotService).getBallotById("b");

	}

	/**
	 * Test remove ballots with locked ballot boxes from list.
	 */
	@Test
	public void testRemoveBallotsWithLockedBallotBoxesFromList() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> ballotsToRemove = new ArrayList<String>();
		ballotsToRemove.add("a");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(ballotsToRemove);
		entitiesToRemove.setIgnoreLocked(true);

		final BallotData ballotDataA = new BallotData();

		final BallotBox bbA = new BallotBox();
		bbA.setStatus(Status.LOCKED);
		final Ballot ballotA = new Ballot();
		ballotA.setId("a");
		ballotA.setStatus(Status.NEW);
		ballotA.getBallotBoxes().add(bbA);

		ballotDataA.getBallots().add(ballotA);

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeBallotsResponse = new RemoveEntitiesResponse();
		removeBallotsResponse.setErrors(errors);
		removeBallotsResponse.setResourceType("Ballot");

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotRemoveService.deleteBallots(electionEventId, ballotsToRemove)).thenReturn(removeBallotsResponse);

		Mockito.when(mockBallotService.getBallotById("a")).thenReturn(ballotDataA);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeBallots(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(0, result.getErrors().size());
		assertEquals("Ballot", result.getResourceType());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockBallotRemoveService).deleteBallots(electionEventId, ballotsToRemove);

		Mockito.verify(mockBallotService).getBallotById("a");

	}

	/**
	 * Test remove ballots with and without locked ballot boxes from list.
	 */
	@Test
	public void testRemoveBallotsWithAndWithoutLockedBallotBoxesFromList() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> ballotsToRemove = new ArrayList<String>();
		ballotsToRemove.add("a");
		ballotsToRemove.add("b");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(ballotsToRemove);
		entitiesToRemove.setIgnoreLocked(true);

		final BallotData ballotDataA = new BallotData();

		final BallotBox bbA = new BallotBox();
		bbA.setStatus(Status.LOCKED);
		final Ballot ballotA = new Ballot();
		ballotA.setId("a");
		ballotA.setStatus(Status.NEW);
		ballotA.getBallotBoxes().add(bbA);

		ballotDataA.getBallots().add(ballotA);

		final BallotData ballotDataB = new BallotData();

		final BallotBox bbB = new BallotBox();
		bbB.setStatus(Status.NEW);
		final Ballot ballotB = new Ballot();
		ballotB.setId("b");
		ballotB.setStatus(Status.NEW);
		ballotB.getBallotBoxes().add(bbB);

		ballotDataB.getBallots().add(ballotB);

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeBallotsResponse = new RemoveEntitiesResponse();
		removeBallotsResponse.setErrors(errors);
		removeBallotsResponse.setResourceType("Ballot");

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotRemoveService.deleteBallots(electionEventId, ballotsToRemove)).thenReturn(removeBallotsResponse);

		Mockito.when(mockBallotService.getBallotById("a")).thenReturn(ballotDataA);

		Mockito.when(mockBallotService.getBallotById("b")).thenReturn(ballotDataB);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeBallots(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(0, result.getErrors().size());
		assertEquals("Ballot", result.getResourceType());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockBallotRemoveService).deleteBallots(electionEventId, ballotsToRemove);

		Mockito.verify(mockBallotService).getBallotById("a");

		Mockito.verify(mockBallotService).getBallotById("b");

	}

	/**
	 * Test remove ballots with locked ballot boxes from form.
	 */
	@Test
	public void testRemoveBallotsWithLockedBallotBoxesFromForm() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> ballotsToRemove = new ArrayList<String>();
		ballotsToRemove.add("a");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(ballotsToRemove);
		entitiesToRemove.setIgnoreLocked(false);

		final BallotBox bbA = new BallotBox();
		bbA.setStatus(Status.LOCKED);

		final BallotData ballotDataA = new BallotData();
		final Ballot ballotA = new Ballot();
		ballotA.setId("a");
		ballotA.setStatus(Status.NEW);
		ballotA.getBallotBoxes().add(bbA);

		ballotDataA.getBallots().add(ballotA);

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeBallotsResponse = new RemoveEntitiesResponse();
		removeBallotsResponse.setErrors(errors);
		removeBallotsResponse.setResourceType("Ballot");

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotService.getBallotById("a")).thenReturn(ballotDataA);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeBallots(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(1, result.getErrors().size());
		assertEquals("Ballot", result.getResourceType());
		assertEquals("Ballot", result.getErrors().get(0).getResource());
		assertEquals("id", result.getErrors().get(0).getField());
		assertEquals("a", result.getErrors().get(0).getValue());
		assertEquals("ballot.cannot.delete.locked.ballotBoxes", result.getErrors().get(0).getCode());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockBallotRemoveService, Mockito.never()).deleteBallots(electionEventId, ballotsToRemove);

		Mockito.verify(mockBallotService).getBallotById("a");

	}

	/**
	 * Test remove ballots with lock and ignore false.
	 */
	@Test
	public void testRemoveBallotsWithLockAndIgnoreFalse() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> ballotsToRemove = new ArrayList<String>();
		ballotsToRemove.add("a");
		ballotsToRemove.add("b");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(ballotsToRemove);

		final BallotData ballotDataA = new BallotData();
		final Ballot ballotA = new Ballot();
		ballotA.setId("a");
		ballotA.setStatus(Status.NEW);
		final BallotData ballotDataB = new BallotData();
		final Ballot ballotB = new Ballot();
		ballotB.setId("b");
		ballotB.setStatus(Status.LOCKED);

		ballotDataA.getBallots().add(ballotA);
		ballotDataB.getBallots().add(ballotB);

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeBallotsResponse = new RemoveEntitiesResponse();
		removeBallotsResponse.setErrors(errors);
		removeBallotsResponse.setResourceType("Ballot");

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotService.getBallotById("a")).thenReturn(ballotDataA);

		Mockito.when(mockBallotService.getBallotById("b")).thenReturn(ballotDataB);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeBallots(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(1, result.getErrors().size());
		assertEquals("Ballot", result.getResourceType());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockBallotService).getBallotById("a");

		Mockito.verify(mockBallotService).getBallotById("b");

	}

	/**
	 * Test remove ballots election event does not exist.
	 */
	@Test
	public void testRemoveBallotsElectionEventDoesNotExist() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> ballotsToRemove = new ArrayList<String>();
		ballotsToRemove.add("a");
		ballotsToRemove.add("b");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(ballotsToRemove);

		final ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getErrors().add(ResponseError.createError("Ballot", "test", "test"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeBallots(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(1, result.getErrors().size());
		assertEquals("test", result.getErrors().get(0).getCode());
		assertEquals("test", result.getErrors().get(0).getField());
		assertEquals("Ballot", result.getErrors().get(0).getResource());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

	}

	/**
	 * Test remove ballots service error.
	 */
	@Test
	public void testRemoveBallotsServiceError() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> ballotsToRemove = new ArrayList<String>();
		ballotsToRemove.add("a");
		ballotsToRemove.add("b");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(ballotsToRemove);

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeBallotsResponse = new RemoveEntitiesResponse();
		removeBallotsResponse.setErrors(errors);
		removeBallotsResponse.setResourceType("Ballot");

		final ElectionEventData electionEventData = new ElectionEventData();
		errors.add(ResponseError.createError("Ballot", "test", "code"));

		final BallotData ballotDataA = new BallotData();
		final Ballot ballotA = new Ballot();
		ballotA.setId("a");
		ballotA.setStatus(Status.NEW);
		final BallotData ballotDataB = new BallotData();
		final Ballot ballotB = new Ballot();
		ballotB.setId("b");
		ballotB.setStatus(Status.NEW);

		ballotDataA.getBallots().add(ballotA);
		ballotDataB.getBallots().add(ballotB);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotRemoveService.deleteBallots(electionEventId, ballotsToRemove)).thenReturn(removeBallotsResponse);

		Mockito.when(mockBallotService.getBallotById("a")).thenReturn(ballotDataA);

		Mockito.when(mockBallotService.getBallotById("b")).thenReturn(ballotDataB);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeBallots(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(1, result.getErrors().size());
		assertEquals("Ballot", result.getResourceType());
		assertEquals("Ballot", result.getErrors().get(0).getResource());
		assertEquals("test", result.getErrors().get(0).getField());
		assertEquals("code", result.getErrors().get(0).getCode());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockBallotRemoveService).deleteBallots(electionEventId, ballotsToRemove);

		Mockito.verify(mockBallotService).getBallotById("a");

		Mockito.verify(mockBallotService).getBallotById("b");
	}

	/**
	 * Test has bindings happy path.
	 */
	@Test
	public void testHasBindingsHappyPath() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> ballotsToRemove = new ArrayList<String>();
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(ballotsToRemove);

		final HasBindingsData hasBindingsData = new HasBindingsData();
		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotRemoveService.hasBindings(electionEventId, ballotsToRemove)).thenReturn(hasBindingsData);

		/* Execution */
		final HasBindingsResponse result = classUnderTest.hasBindings(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(0, result.getErrors().size());
		assertEquals("Ballot", result.getResourceType());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);
		Mockito.verify(mockBallotRemoveService).hasBindings(electionEventId, ballotsToRemove);
	}

	/**
	 * Test has bindings with errors.
	 */
	@Test
	public void testHasBindingsWithErrors() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> ballotsToRemove = new ArrayList<String>();
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(ballotsToRemove);

		final HasBindingsData hasBindingsData = new HasBindingsData();
		hasBindingsData.getErrors().add(ResponseError.createError("resource", "field", "code"));
		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
		Mockito.when(mockBallotRemoveService.hasBindings(electionEventId, ballotsToRemove)).thenReturn(hasBindingsData);

		/* Execution */
		final HasBindingsResponse result = classUnderTest.hasBindings(electionEventId, entitiesToRemove);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);
		Mockito.verify(mockBallotRemoveService).hasBindings(electionEventId, ballotsToRemove);

		assertNotNull(result);
		assertEquals(1, result.getErrors().size());
		assertEquals("Ballot", result.getResourceType());
		assertEquals("resource", result.getErrors().get(0).getResource());
		assertEquals("field", result.getErrors().get(0).getField());
		assertEquals("code", result.getErrors().get(0).getCode());
	}

	/**
	 * Test remove all ballots happy path.
	 */
	@Test
	public void testRemoveAllBallotsHappyPath() {

		/* Preparation */
		final String electionEventId = "1";
		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeBallotsResponse = new RemoveEntitiesResponse();
		removeBallotsResponse.setErrors(errors);
		removeBallotsResponse.setResourceType("Ballot");

		final Ballot ballot = new Ballot();
		ballot.setId("a");
		ballot.setStatus(Status.NEW);

		final List<Ballot> ballots = new ArrayList<Ballot>();
		ballots.add(ballot);

		final List<String> ballotsToRemove = new ArrayList<String>();
		ballotsToRemove.add("a");
		ballotsToRemove.add("b");

		final BallotData ballotDataA = new BallotData();
		final Ballot ballotA = new Ballot();
		ballotA.setId("a");
		ballotA.setStatus(Status.NEW);
		final BallotData ballotDataB = new BallotData();
		final Ballot ballotB = new Ballot();
		ballotB.setId("b");
		ballotB.setStatus(Status.NEW);

		ballotDataA.getBallots().add(ballotA);
		ballotDataB.getBallots().add(ballotB);

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockBallotRepository.findBallotIdsForElectionEvent(electionEventId)).thenReturn(ballotsToRemove);

		Mockito.when(mockBallotRemoveService.deleteBallots(electionEventId, ballotsToRemove)).thenReturn(removeBallotsResponse);

		Mockito.when(mockBallotService.getBallotById("a")).thenReturn(ballotDataA);

		Mockito.when(mockBallotService.getBallotById("b")).thenReturn(ballotDataB);

		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeAllBallots(electionEventId);

		/* Verification */
		Mockito.verify(mockBallotRemoveService).deleteBallots(electionEventId, ballotsToRemove);

		Mockito.verify(mockBallotService).getBallotById("a");

		Mockito.verify(mockBallotService).getBallotById("b");

		assertNotNull(result);
		assertEquals(0, result.getErrors().size());
		assertEquals("Ballot", result.getResourceType());
		assertEquals(0, result.getIdsNotDeleted().size());
		assertEquals(0, result.getNumberOfEntitiesWithLockedChildren());
		assertEquals(0, result.getNumberOfLockedEntities());
	}

}
