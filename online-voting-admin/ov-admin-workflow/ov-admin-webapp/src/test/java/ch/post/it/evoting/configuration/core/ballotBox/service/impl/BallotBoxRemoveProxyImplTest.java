/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.service.impl;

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

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxRemoveService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotBoxRepository;
import ch.post.it.evoting.configuration.core.ballotBox.service.BallotBoxRemoveProxy;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.bean.HasBindingsResponse;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;

/**
 * The Class BallotBoxRemoveProxyServiceImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class BallotBoxRemoveProxyImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final BallotBoxRemoveProxy classUnderTest = new BallotBoxRemoveProxyImpl();

	/**
	 * The mock ballot box remove service.
	 */
	@Mock
	private BallotBoxRemoveService mockBallotBoxRemoveService;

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
	 * Test remove ballot boxes happy path.
	 */
	@Test
	public void testRemoveBallotBoxesHappyPath() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> ballotBoxesToRemove = new ArrayList<String>();
		ballotBoxesToRemove.add("a");
		ballotBoxesToRemove.add("b");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(ballotBoxesToRemove);

		final BallotBoxData ballotBoxDataA = new BallotBoxData();
		final BallotBox ballotBoxA = new BallotBox();
		ballotBoxA.setId("a");
		ballotBoxA.setStatus(Status.NEW);
		final BallotBoxData ballotBoxDataB = new BallotBoxData();
		final BallotBox ballotBoxB = new BallotBox();
		ballotBoxB.setId("b");
		ballotBoxB.setStatus(Status.NEW);

		ballotBoxDataA.getBallotBoxes().add(ballotBoxA);
		ballotBoxDataB.getBallotBoxes().add(ballotBoxB);

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeBallotBoxesResponse = new RemoveEntitiesResponse();
		removeBallotBoxesResponse.setErrors(errors);
		removeBallotBoxesResponse.setResourceType("BallotBox");

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotBoxRemoveService.deleteBallotBoxes(electionEventId, ballotBoxesToRemove)).thenReturn(removeBallotBoxesResponse);

		Mockito.when(mockBallotBoxService.getBallotBoxById("a")).thenReturn(ballotBoxDataA);

		Mockito.when(mockBallotBoxService.getBallotBoxById("b")).thenReturn(ballotBoxDataB);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeBallotBoxes(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(0, result.getErrors().size());
		assertEquals("BallotBox", result.getResourceType());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockBallotBoxRemoveService).deleteBallotBoxes(electionEventId, ballotBoxesToRemove);

		Mockito.verify(mockBallotBoxService).getBallotBoxById("a");

		Mockito.verify(mockBallotBoxService).getBallotBoxById("b");

	}

	/**
	 * Test remove ballot boxes with locked voting card sets from list.
	 */
	@Test
	public void testRemoveBallotBoxesWithLockedVotingCardSetsFromList() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> ballotBoxesToRemove = new ArrayList<String>();
		ballotBoxesToRemove.add("a");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(ballotBoxesToRemove);
		entitiesToRemove.setIgnoreLocked(true);

		final BallotBoxData ballotBoxDataA = new BallotBoxData();

		final VotingCardSet vcsA = new VotingCardSet();
		vcsA.setStatus(Status.LOCKED);
		final BallotBox ballotBoxA = new BallotBox();
		ballotBoxA.setId("a");
		ballotBoxA.setStatus(Status.NEW);
		ballotBoxA.getVotingCardSets().add(vcsA);

		ballotBoxDataA.getBallotBoxes().add(ballotBoxA);

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeBallotBoxesResponse = new RemoveEntitiesResponse();
		removeBallotBoxesResponse.setErrors(errors);
		removeBallotBoxesResponse.setResourceType("BallotBox");

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotBoxRemoveService.deleteBallotBoxes(electionEventId, ballotBoxesToRemove)).thenReturn(removeBallotBoxesResponse);

		Mockito.when(mockBallotBoxService.getBallotBoxById("a")).thenReturn(ballotBoxDataA);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeBallotBoxes(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(0, result.getErrors().size());
		assertEquals("BallotBox", result.getResourceType());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockBallotBoxRemoveService).deleteBallotBoxes(electionEventId, ballotBoxesToRemove);

		Mockito.verify(mockBallotBoxService).getBallotBoxById("a");

	}

	/**
	 * Test remove ballot boxes with and without locked voting card sets from list.
	 */
	@Test
	public void testRemoveBallotBoxesWithAndWithoutLockedVotingCardSetsFromList() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> ballotBoxesToRemove = new ArrayList<String>();
		ballotBoxesToRemove.add("a");
		ballotBoxesToRemove.add("b");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(ballotBoxesToRemove);
		entitiesToRemove.setIgnoreLocked(true);

		final BallotBoxData ballotBoxDataA = new BallotBoxData();

		final VotingCardSet vcsA = new VotingCardSet();
		vcsA.setStatus(Status.LOCKED);
		final BallotBox ballotBoxA = new BallotBox();
		ballotBoxA.setId("a");
		ballotBoxA.setStatus(Status.NEW);
		ballotBoxA.getVotingCardSets().add(vcsA);

		ballotBoxDataA.getBallotBoxes().add(ballotBoxA);

		final BallotBoxData ballotBoxDataB = new BallotBoxData();

		final VotingCardSet vcsB = new VotingCardSet();
		vcsB.setStatus(Status.NEW);
		final BallotBox ballotBoxB = new BallotBox();
		ballotBoxB.setId("b");
		ballotBoxB.setStatus(Status.NEW);
		ballotBoxB.getVotingCardSets().add(vcsB);

		ballotBoxDataB.getBallotBoxes().add(ballotBoxB);

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeBallotBoxesResponse = new RemoveEntitiesResponse();
		removeBallotBoxesResponse.setErrors(errors);
		removeBallotBoxesResponse.setResourceType("BallotBox");

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotBoxRemoveService.deleteBallotBoxes(electionEventId, ballotBoxesToRemove)).thenReturn(removeBallotBoxesResponse);

		Mockito.when(mockBallotBoxService.getBallotBoxById("a")).thenReturn(ballotBoxDataA);

		Mockito.when(mockBallotBoxService.getBallotBoxById("b")).thenReturn(ballotBoxDataB);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeBallotBoxes(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(0, result.getErrors().size());
		assertEquals("BallotBox", result.getResourceType());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockBallotBoxRemoveService).deleteBallotBoxes(electionEventId, ballotBoxesToRemove);

		Mockito.verify(mockBallotBoxService).getBallotBoxById("a");

		Mockito.verify(mockBallotBoxService).getBallotBoxById("b");

	}

	/**
	 * Test remove ballot boxes with locked voting card sets from form.
	 */
	@Test
	public void testRemoveBallotBoxesWithLockedVotingCardSetsFromForm() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> ballotBoxesToRemove = new ArrayList<String>();
		ballotBoxesToRemove.add("a");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(ballotBoxesToRemove);
		entitiesToRemove.setIgnoreLocked(false);

		final VotingCardSet vcsA = new VotingCardSet();
		vcsA.setStatus(Status.LOCKED);

		final BallotBoxData ballotBoxDataA = new BallotBoxData();
		final BallotBox ballotBoxA = new BallotBox();
		ballotBoxA.setId("a");
		ballotBoxA.setStatus(Status.NEW);
		ballotBoxA.getVotingCardSets().add(vcsA);

		ballotBoxDataA.getBallotBoxes().add(ballotBoxA);

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeBallotBoxesResponse = new RemoveEntitiesResponse();
		removeBallotBoxesResponse.setErrors(errors);
		removeBallotBoxesResponse.setResourceType("BallotBox");

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotBoxService.getBallotBoxById("a")).thenReturn(ballotBoxDataA);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeBallotBoxes(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(1, result.getErrors().size());
		assertEquals("BallotBox", result.getResourceType());
		assertEquals("BallotBox", result.getErrors().get(0).getResource());
		assertEquals("id", result.getErrors().get(0).getField());
		assertEquals("a", result.getErrors().get(0).getValue());
		assertEquals("ballotBox.cannot.delete.locked.votingCardSets", result.getErrors().get(0).getCode());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockBallotBoxRemoveService, Mockito.never()).deleteBallotBoxes(electionEventId, ballotBoxesToRemove);

		Mockito.verify(mockBallotBoxService).getBallotBoxById("a");

	}

	/**
	 * Test remove ballot boxes with lock and ignore false.
	 */
	@Test
	public void testRemoveBallotBoxesWithLockAndIgnoreFalse() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> ballotBoxesToRemove = new ArrayList<String>();
		ballotBoxesToRemove.add("a");
		ballotBoxesToRemove.add("b");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(ballotBoxesToRemove);

		final BallotBoxData ballotBoxDataA = new BallotBoxData();
		final BallotBox ballotBoxA = new BallotBox();
		ballotBoxA.setId("a");
		ballotBoxA.setStatus(Status.NEW);
		final BallotBoxData ballotBoxDataB = new BallotBoxData();
		final BallotBox ballotBoxB = new BallotBox();
		ballotBoxB.setId("b");
		ballotBoxB.setStatus(Status.LOCKED);

		ballotBoxDataA.getBallotBoxes().add(ballotBoxA);
		ballotBoxDataB.getBallotBoxes().add(ballotBoxB);

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeBallotBoxesResponse = new RemoveEntitiesResponse();
		removeBallotBoxesResponse.setErrors(errors);
		removeBallotBoxesResponse.setResourceType("BallotBox");

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotBoxService.getBallotBoxById("a")).thenReturn(ballotBoxDataA);

		Mockito.when(mockBallotBoxService.getBallotBoxById("b")).thenReturn(ballotBoxDataB);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeBallotBoxes(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(1, result.getErrors().size());
		assertEquals("BallotBox", result.getResourceType());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockBallotBoxService).getBallotBoxById("a");

		Mockito.verify(mockBallotBoxService).getBallotBoxById("b");

	}

	/**
	 * Test remove ballot boxes election event does not exist.
	 */
	@Test
	public void testRemoveBallotBoxesElectionEventDoesNotExist() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> ballotBoxesToRemove = new ArrayList<String>();
		ballotBoxesToRemove.add("a");
		ballotBoxesToRemove.add("b");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(ballotBoxesToRemove);

		final ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getErrors().add(ResponseError.createError("BallotBox", "test", "test"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeBallotBoxes(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(1, result.getErrors().size());
		assertEquals("test", result.getErrors().get(0).getCode());
		assertEquals("test", result.getErrors().get(0).getField());
		assertEquals("BallotBox", result.getErrors().get(0).getResource());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);
	}

	/**
	 * Test remove ballot boxes service error.
	 */
	@Test
	public void testRemoveBallotBoxesServiceError() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> ballotBoxesToRemove = new ArrayList<String>();
		ballotBoxesToRemove.add("a");
		ballotBoxesToRemove.add("b");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(ballotBoxesToRemove);

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeBallotBoxesResponse = new RemoveEntitiesResponse();
		removeBallotBoxesResponse.setErrors(errors);
		removeBallotBoxesResponse.setResourceType("BallotBox");

		final ElectionEventData electionEventData = new ElectionEventData();
		errors.add(ResponseError.createError("BallotBox", "test", "code"));

		final BallotBoxData ballotBoxDataA = new BallotBoxData();
		final BallotBox ballotBoxA = new BallotBox();
		ballotBoxA.setId("a");
		ballotBoxA.setStatus(Status.NEW);
		final BallotBoxData ballotBoxDataB = new BallotBoxData();
		final BallotBox ballotBoxB = new BallotBox();
		ballotBoxB.setId("b");
		ballotBoxB.setStatus(Status.NEW);

		ballotBoxDataA.getBallotBoxes().add(ballotBoxA);
		ballotBoxDataB.getBallotBoxes().add(ballotBoxB);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotBoxRemoveService.deleteBallotBoxes(electionEventId, ballotBoxesToRemove)).thenReturn(removeBallotBoxesResponse);

		Mockito.when(mockBallotBoxService.getBallotBoxById("a")).thenReturn(ballotBoxDataA);

		Mockito.when(mockBallotBoxService.getBallotBoxById("b")).thenReturn(ballotBoxDataB);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeBallotBoxes(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(1, result.getErrors().size());
		assertEquals("BallotBox", result.getResourceType());
		assertEquals("BallotBox", result.getErrors().get(0).getResource());
		assertEquals("test", result.getErrors().get(0).getField());
		assertEquals("code", result.getErrors().get(0).getCode());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockBallotBoxRemoveService).deleteBallotBoxes(electionEventId, ballotBoxesToRemove);

		Mockito.verify(mockBallotBoxService).getBallotBoxById("a");

		Mockito.verify(mockBallotBoxService).getBallotBoxById("b");
	}

	/**
	 * Test has bindings happy path.
	 */
	@Test
	public void testHasBindingsHappyPath() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> ballotBoxesToRemove = new ArrayList<String>();
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(ballotBoxesToRemove);

		final HasBindingsData hasBindingsData = new HasBindingsData();
		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockBallotBoxRemoveService.hasBindings(electionEventId, ballotBoxesToRemove)).thenReturn(hasBindingsData);

		/* Execution */
		final HasBindingsResponse result = classUnderTest.hasBindings(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(0, result.getErrors().size());
		assertEquals("BallotBox", result.getResourceType());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);
		Mockito.verify(mockBallotBoxRemoveService).hasBindings(electionEventId, ballotBoxesToRemove);
	}

	/**
	 * Test has bindings with errors.
	 */
	@Test
	public void testHasBindingsWithErrors() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> ballotBoxesToRemove = new ArrayList<String>();
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(ballotBoxesToRemove);

		final HasBindingsData hasBindingsData = new HasBindingsData();
		hasBindingsData.getErrors().add(ResponseError.createError("resource", "field", "code"));
		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
		Mockito.when(mockBallotBoxRemoveService.hasBindings(electionEventId, ballotBoxesToRemove)).thenReturn(hasBindingsData);

		/* Execution */
		final HasBindingsResponse result = classUnderTest.hasBindings(electionEventId, entitiesToRemove);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);
		Mockito.verify(mockBallotBoxRemoveService).hasBindings(electionEventId, ballotBoxesToRemove);

		assertNotNull(result);
		assertEquals(1, result.getErrors().size());
		assertEquals("BallotBox", result.getResourceType());
		assertEquals("resource", result.getErrors().get(0).getResource());
		assertEquals("field", result.getErrors().get(0).getField());
		assertEquals("code", result.getErrors().get(0).getCode());
	}

	/**
	 * Test remove all ballot boxes happy path.
	 */
	@Test
	public void testRemoveAllBallotBoxesHappyPath() {

		/* Preparation */
		final String electionEventId = "1";
		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeBallotBoxesResponse = new RemoveEntitiesResponse();
		removeBallotBoxesResponse.setErrors(errors);
		removeBallotBoxesResponse.setResourceType("BallotBox");

		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId("a");
		ballotBox.setStatus(Status.NEW);

		final List<BallotBox> electoralAuthorities = new ArrayList<BallotBox>();
		electoralAuthorities.add(ballotBox);

		final List<String> electoralAuthoritiesToRemove = new ArrayList<String>();
		electoralAuthoritiesToRemove.add("a");
		electoralAuthoritiesToRemove.add("b");

		final BallotBoxData ballotBoxDataA = new BallotBoxData();
		final BallotBox ballotBoxA = new BallotBox();
		ballotBoxA.setId("a");
		ballotBoxA.setStatus(Status.NEW);
		final BallotBoxData ballotBoxDataB = new BallotBoxData();
		final BallotBox ballotBoxB = new BallotBox();
		ballotBoxB.setId("b");
		ballotBoxB.setStatus(Status.NEW);

		ballotBoxDataA.getBallotBoxes().add(ballotBoxA);
		ballotBoxDataB.getBallotBoxes().add(ballotBoxB);

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findBallotBoxIdsForElectionEvent(electionEventId)).thenReturn(electoralAuthoritiesToRemove);

		Mockito.when(mockBallotBoxRemoveService.deleteBallotBoxes(electionEventId, electoralAuthoritiesToRemove))
				.thenReturn(removeBallotBoxesResponse);

		Mockito.when(mockBallotBoxService.getBallotBoxById("a")).thenReturn(ballotBoxDataA);

		Mockito.when(mockBallotBoxService.getBallotBoxById("b")).thenReturn(ballotBoxDataB);

		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeAllBallotBoxes(electionEventId);

		/* Verification */
		Mockito.verify(mockBallotBoxRemoveService).deleteBallotBoxes(electionEventId, electoralAuthoritiesToRemove);

		Mockito.verify(mockBallotBoxService).getBallotBoxById("a");

		Mockito.verify(mockBallotBoxService).getBallotBoxById("b");

		assertNotNull(result);
		assertEquals(0, result.getErrors().size());
		assertEquals("BallotBox", result.getResourceType());
		assertEquals(0, result.getIdsNotDeleted().size());
		assertEquals(0, result.getNumberOfEntitiesWithLockedChildren());
		assertEquals(0, result.getNumberOfLockedEntities());
	}

}
