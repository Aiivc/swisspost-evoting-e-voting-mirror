/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCardSet.service.impl;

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

import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.model.repository.VotingCardSetRepository;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetRemoveService;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetService;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.VotingCardSetData;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;
import ch.post.it.evoting.configuration.core.votingCardSet.service.VotingCardSetRemoveProxy;

/**
 * The Class VotingCardSetRemoveProxyServiceImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class VotingCardSetRemoveProxyImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final VotingCardSetRemoveProxy classUnderTest = new VotingCardSetRemoveProxyImpl();

	/**
	 * The mock voting card set remove service.
	 */
	@Mock
	private VotingCardSetRemoveService mockVotingCardSetRemoveService;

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
	 * Test remove voting card sets happy path.
	 */
	@Test
	public void testRemoveVotingCardSetsHappyPath() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> votingCardSetsToRemove = new ArrayList<String>();
		votingCardSetsToRemove.add("a");
		votingCardSetsToRemove.add("b");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(votingCardSetsToRemove);

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeEntitiesResponse = new RemoveEntitiesResponse();
		removeEntitiesResponse.setErrors(errors);
		removeEntitiesResponse.setResourceType("VotingCardSet");

		final ElectionEventData electionEventData = new ElectionEventData();

		final VotingCardSetData votingCardSetDataA = new VotingCardSetData();
		final VotingCardSet votingCardSetA = new VotingCardSet();
		votingCardSetA.setId("a");
		votingCardSetA.setStatus(Status.NEW);
		final VotingCardSetData votingCardSetDatB = new VotingCardSetData();
		final VotingCardSet votingCardSetB = new VotingCardSet();
		votingCardSetB.setId("b");
		votingCardSetB.setStatus(Status.NEW);
		votingCardSetDataA.getVotingCardSets().add(votingCardSetA);
		votingCardSetDatB.getVotingCardSets().add(votingCardSetB);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockVotingCardSetService.getVotingCardSetById("a")).thenReturn(votingCardSetDataA);

		Mockito.when(mockVotingCardSetService.getVotingCardSetById("b")).thenReturn(votingCardSetDatB);

		Mockito.when(mockVotingCardSetRemoveService.deleteVotingCardSets(electionEventId, votingCardSetsToRemove)).thenReturn(removeEntitiesResponse);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeVotingCardSets(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(0, result.getErrors().size());
		assertEquals("VotingCardSet", result.getResourceType());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockVotingCardSetRemoveService).deleteVotingCardSets(electionEventId, votingCardSetsToRemove);

		Mockito.verify(mockVotingCardSetService).getVotingCardSetById("a");

		Mockito.verify(mockVotingCardSetService).getVotingCardSetById("b");
	}

	/**
	 * Test remove voting card sets election event does not exist.
	 */
	@Test
	public void testRemoveVotingCardSetsElectionEventDoesNotExist() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> votingCardSetsToRemove = new ArrayList<String>();
		votingCardSetsToRemove.add("a");
		votingCardSetsToRemove.add("b");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(votingCardSetsToRemove);

		final ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getErrors().add(ResponseError.createError("VotingCardSet", "test", "test"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeVotingCardSets(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(1, result.getErrors().size());
		assertEquals("test", result.getErrors().get(0).getCode());
		assertEquals("test", result.getErrors().get(0).getField());
		assertEquals("VotingCardSet", result.getErrors().get(0).getResource());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

	}

	/**
	 * Test remove voting card sets service error.
	 */
	@Test
	public void testRemoveVotingCardSetsServiceError() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> votingCardSetsToRemove = new ArrayList<String>();
		votingCardSetsToRemove.add("a");
		votingCardSetsToRemove.add("b");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(votingCardSetsToRemove);

		final List<ResponseError> errors = new ArrayList<ResponseError>();

		final ElectionEventData electionEventData = new ElectionEventData();
		errors.add(ResponseError.createError("VotingCardSet", "test", "code"));
		final RemoveEntitiesResponse removeEntitiesResponse = new RemoveEntitiesResponse();
		removeEntitiesResponse.setErrors(errors);
		removeEntitiesResponse.setResourceType("VotingCardSet");

		final VotingCardSetData votingCardSetDataA = new VotingCardSetData();
		final VotingCardSet votingCardSetA = new VotingCardSet();
		votingCardSetA.setId("a");
		votingCardSetA.setStatus(Status.NEW);
		final VotingCardSetData votingCardSetDatB = new VotingCardSetData();
		final VotingCardSet votingCardSetB = new VotingCardSet();
		votingCardSetB.setId("b");
		votingCardSetB.setStatus(Status.NEW);
		votingCardSetDataA.getVotingCardSets().add(votingCardSetA);
		votingCardSetDatB.getVotingCardSets().add(votingCardSetB);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockVotingCardSetService.getVotingCardSetById("a")).thenReturn(votingCardSetDataA);

		Mockito.when(mockVotingCardSetService.getVotingCardSetById("b")).thenReturn(votingCardSetDatB);

		Mockito.when(mockVotingCardSetRemoveService.deleteVotingCardSets(electionEventId, votingCardSetsToRemove)).thenReturn(removeEntitiesResponse);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeVotingCardSets(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(1, result.getErrors().size());
		assertEquals("VotingCardSet", result.getResourceType());
		assertEquals("VotingCardSet", result.getErrors().get(0).getResource());
		assertEquals("test", result.getErrors().get(0).getField());
		assertEquals("code", result.getErrors().get(0).getCode());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockVotingCardSetRemoveService).deleteVotingCardSets(electionEventId, votingCardSetsToRemove);

		Mockito.verify(mockVotingCardSetService).getVotingCardSetById("a");

		Mockito.verify(mockVotingCardSetService).getVotingCardSetById("b");
	}

	/**
	 * Test remove voting card sets with lock and ignore false.
	 */
	@Test
	public void testRemoveVotingCardSetsWithLockAndIgnoreFalse() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> votingCardSetsToRemove = new ArrayList<String>();
		votingCardSetsToRemove.add("a");
		votingCardSetsToRemove.add("b");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(votingCardSetsToRemove);

		final VotingCardSetData votingCardSetDataA = new VotingCardSetData();
		final VotingCardSet votingCardSetA = new VotingCardSet();
		votingCardSetA.setId("a");
		votingCardSetA.setStatus(Status.NEW);
		final VotingCardSetData votingCardSetDatB = new VotingCardSetData();
		final VotingCardSet votingCardSetB = new VotingCardSet();
		votingCardSetB.setId("b");
		votingCardSetB.setStatus(Status.LOCKED);
		votingCardSetDataA.getVotingCardSets().add(votingCardSetA);
		votingCardSetDatB.getVotingCardSets().add(votingCardSetB);

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeBallotBoxesResponse = new RemoveEntitiesResponse();
		removeBallotBoxesResponse.setErrors(errors);
		removeBallotBoxesResponse.setResourceType("VotingCardSet");

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockVotingCardSetService.getVotingCardSetById("a")).thenReturn(votingCardSetDataA);

		Mockito.when(mockVotingCardSetService.getVotingCardSetById("b")).thenReturn(votingCardSetDatB);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeVotingCardSets(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(1, result.getErrors().size());
		assertEquals("VotingCardSet", result.getResourceType());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockVotingCardSetService).getVotingCardSetById("a");

		Mockito.verify(mockVotingCardSetService).getVotingCardSetById("b");

	}

	/**
	 * Test remove all voting card sets happy path.
	 */
	@Test
	public void testRemoveAllVotingCardSetsHappyPath() {

		/* Preparation */
		final String electionEventId = "1";
		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeVotingCardSetsResponse = new RemoveEntitiesResponse();
		removeVotingCardSetsResponse.setErrors(errors);
		removeVotingCardSetsResponse.setResourceType("VotingCardSet");

		final VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId("a");
		votingCardSet.setStatus(Status.NEW);

		final List<VotingCardSet> electoralAuthorities = new ArrayList<VotingCardSet>();
		electoralAuthorities.add(votingCardSet);

		final List<String> electoralAuthoritiesToRemove = new ArrayList<String>();
		electoralAuthoritiesToRemove.add("a");
		electoralAuthoritiesToRemove.add("b");

		final VotingCardSetData votingCardSetDataA = new VotingCardSetData();
		final VotingCardSet votingCardSetA = new VotingCardSet();
		votingCardSetA.setId("a");
		votingCardSetA.setStatus(Status.NEW);
		final VotingCardSetData votingCardSetDataB = new VotingCardSetData();
		final VotingCardSet votingCardSetB = new VotingCardSet();
		votingCardSetB.setId("b");
		votingCardSetB.setStatus(Status.NEW);

		votingCardSetDataA.getVotingCardSets().add(votingCardSetA);
		votingCardSetDataB.getVotingCardSets().add(votingCardSetB);

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockVotingCardSetRepository.findVotingCardSetIdsForElectionEvent(electionEventId)).thenReturn(electoralAuthoritiesToRemove);

		Mockito.when(mockVotingCardSetRemoveService.deleteVotingCardSets(electionEventId, electoralAuthoritiesToRemove))
				.thenReturn(removeVotingCardSetsResponse);

		Mockito.when(mockVotingCardSetService.getVotingCardSetById("a")).thenReturn(votingCardSetDataA);

		Mockito.when(mockVotingCardSetService.getVotingCardSetById("b")).thenReturn(votingCardSetDataB);

		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeAllVotingCardSets(electionEventId);

		/* Verification */
		Mockito.verify(mockVotingCardSetRemoveService).deleteVotingCardSets(electionEventId, electoralAuthoritiesToRemove);

		Mockito.verify(mockVotingCardSetService).getVotingCardSetById("a");

		Mockito.verify(mockVotingCardSetService).getVotingCardSetById("b");

		assertNotNull(result);
		assertEquals(0, result.getErrors().size());
		assertEquals("VotingCardSet", result.getResourceType());
		assertEquals(0, result.getIdsNotDeleted().size());
		assertEquals(0, result.getNumberOfEntitiesWithLockedChildren());
		assertEquals(0, result.getNumberOfLockedEntities());
	}

}
