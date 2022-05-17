/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.service.impl;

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

import ch.post.it.evoting.backoffice.election.information.authority.service.ElectoralAuthorityRemoveService;
import ch.post.it.evoting.backoffice.election.information.authority.service.ElectoralAuthorityService;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.ElectoralAuthorityData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectoralAuthorityRepository;
import ch.post.it.evoting.configuration.core.authority.service.ElectoralAuthorityRemoveProxy;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.bean.HasBindingsResponse;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;

/**
 * The Class ElectoralAuthorityRemoveProxyServiceImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class ElectoralAuthorityRemoveProxyImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ElectoralAuthorityRemoveProxy classUnderTest = new ElectoralAuthorityRemoveProxyImpl();

	/**
	 * The mock electoral authority remove service.
	 */
	@Mock
	private ElectoralAuthorityRemoveService mockElectoralAuthorityRemoveService;

	/**
	 * The mock election event service.
	 */
	@Mock
	private ElectionEventService mockElectionEventService;

	/**
	 * The mock ballot box service.
	 */
	@Mock
	private ElectoralAuthorityService mockElectoralAuthorityService;

	/**
	 * The mock field strictness validator.
	 */
	@Mock
	private FieldStrictnessValidator mockFieldStrictnessValidator;

	/**
	 * The mock electoral authority repository.
	 */
	@Mock
	private ElectoralAuthorityRepository mockElectoralAuthorityRepository;

	/**
	 * Test remove electoral authorities happy path.
	 */
	@Test
	public void testRemoveElectoralAuthoritiesHappyPath() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> electoralAuthoritiesToRemove = new ArrayList<String>();
		electoralAuthoritiesToRemove.add("a");
		electoralAuthoritiesToRemove.add("b");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(electoralAuthoritiesToRemove);

		final ElectoralAuthorityData electoralAuthorityDataA = new ElectoralAuthorityData();
		final ElectoralAuthority electoralAuthorityA = new ElectoralAuthority();
		electoralAuthorityA.setId("a");
		electoralAuthorityA.setStatus(Status.NEW);
		final ElectoralAuthorityData electoralAuthorityDataB = new ElectoralAuthorityData();
		final ElectoralAuthority electoralAuthorityB = new ElectoralAuthority();
		electoralAuthorityB.setId("b");
		electoralAuthorityB.setStatus(Status.NEW);

		electoralAuthorityDataA.getElectoralAuthorities().add(electoralAuthorityA);
		electoralAuthorityDataB.getElectoralAuthorities().add(electoralAuthorityB);

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeElectoralAuthoritiesResponse = new RemoveEntitiesResponse();
		removeElectoralAuthoritiesResponse.setErrors(errors);
		removeElectoralAuthoritiesResponse.setResourceType("ElectoralAuthority");

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockElectoralAuthorityRemoveService.deleteElectoralAuthorities(electionEventId, electoralAuthoritiesToRemove))
				.thenReturn(removeElectoralAuthoritiesResponse);

		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById("a")).thenReturn(electoralAuthorityDataA);

		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById("b")).thenReturn(electoralAuthorityDataB);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeElectoralAuthorities(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(0, result.getErrors().size());
		assertEquals("ElectoralAuthority", result.getResourceType());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockElectoralAuthorityRemoveService).deleteElectoralAuthorities(electionEventId, electoralAuthoritiesToRemove);

		Mockito.verify(mockElectoralAuthorityService).getElectoralAuthorityById("a");

		Mockito.verify(mockElectoralAuthorityService).getElectoralAuthorityById("b");

	}

	/**
	 * Test remove electoral authorities with locked ballot boxes from list.
	 */
	@Test
	public void testRemoveElectoralAuthoritiesWithLockedBallotBoxesFromList() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> electoralAuthoritiesToRemove = new ArrayList<String>();
		electoralAuthoritiesToRemove.add("a");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(electoralAuthoritiesToRemove);
		entitiesToRemove.setIgnoreLocked(true);

		final ElectoralAuthorityData electoralAuthorityDataA = new ElectoralAuthorityData();

		final BallotBox bbA = new BallotBox();
		bbA.setStatus(Status.LOCKED);
		final ElectoralAuthority electoralAuthorityA = new ElectoralAuthority();
		electoralAuthorityA.setId("a");
		electoralAuthorityA.setStatus(Status.NEW);
		electoralAuthorityA.getBallotBoxes().add(bbA);

		electoralAuthorityDataA.getElectoralAuthorities().add(electoralAuthorityA);

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeElectoralAuthoritiesResponse = new RemoveEntitiesResponse();
		removeElectoralAuthoritiesResponse.setErrors(errors);
		removeElectoralAuthoritiesResponse.setResourceType("ElectoralAuthority");

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockElectoralAuthorityRemoveService.deleteElectoralAuthorities(electionEventId, electoralAuthoritiesToRemove))
				.thenReturn(removeElectoralAuthoritiesResponse);

		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById("a")).thenReturn(electoralAuthorityDataA);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeElectoralAuthorities(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(0, result.getErrors().size());
		assertEquals("ElectoralAuthority", result.getResourceType());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockElectoralAuthorityRemoveService).deleteElectoralAuthorities(electionEventId, electoralAuthoritiesToRemove);

		Mockito.verify(mockElectoralAuthorityService).getElectoralAuthorityById("a");

	}

	/**
	 * Test remove electoral authorities with and without locked ballot boxes from list.
	 */
	@Test
	public void testRemoveElectoralAuthoritiesWithAndWithoutLockedBallotBoxesFromList() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> electoralAuthoritiesToRemove = new ArrayList<String>();
		electoralAuthoritiesToRemove.add("a");
		electoralAuthoritiesToRemove.add("b");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(electoralAuthoritiesToRemove);
		entitiesToRemove.setIgnoreLocked(true);

		final ElectoralAuthorityData electoralAuthorityDataA = new ElectoralAuthorityData();

		final BallotBox bbA = new BallotBox();
		bbA.setStatus(Status.LOCKED);
		final ElectoralAuthority electoralAuthorityA = new ElectoralAuthority();
		electoralAuthorityA.setId("a");
		electoralAuthorityA.setStatus(Status.NEW);
		electoralAuthorityA.getBallotBoxes().add(bbA);

		electoralAuthorityDataA.getElectoralAuthorities().add(electoralAuthorityA);

		final ElectoralAuthorityData electoralAuthorityDataB = new ElectoralAuthorityData();

		final BallotBox bbB = new BallotBox();
		bbB.setStatus(Status.NEW);
		final ElectoralAuthority electoralAuthorityB = new ElectoralAuthority();
		electoralAuthorityB.setId("b");
		electoralAuthorityB.setStatus(Status.NEW);
		electoralAuthorityB.getBallotBoxes().add(bbB);

		electoralAuthorityDataB.getElectoralAuthorities().add(electoralAuthorityB);

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeElectoralAuthoritiesResponse = new RemoveEntitiesResponse();
		removeElectoralAuthoritiesResponse.setErrors(errors);
		removeElectoralAuthoritiesResponse.setResourceType("ElectoralAuthority");

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockElectoralAuthorityRemoveService.deleteElectoralAuthorities(electionEventId, electoralAuthoritiesToRemove))
				.thenReturn(removeElectoralAuthoritiesResponse);

		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById("a")).thenReturn(electoralAuthorityDataA);

		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById("b")).thenReturn(electoralAuthorityDataB);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeElectoralAuthorities(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(0, result.getErrors().size());
		assertEquals("ElectoralAuthority", result.getResourceType());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockElectoralAuthorityRemoveService).deleteElectoralAuthorities(electionEventId, electoralAuthoritiesToRemove);

		Mockito.verify(mockElectoralAuthorityService).getElectoralAuthorityById("a");

		Mockito.verify(mockElectoralAuthorityService).getElectoralAuthorityById("b");

	}

	/**
	 * Test remove electoral authorities with locked ballot boxes from form.
	 */
	@Test
	public void testRemoveElectoralAuthoritiesWithLockedBallotBoxesFromForm() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> electoralAuthoritiesToRemove = new ArrayList<String>();
		electoralAuthoritiesToRemove.add("a");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(electoralAuthoritiesToRemove);
		entitiesToRemove.setIgnoreLocked(false);

		final BallotBox bbA = new BallotBox();
		bbA.setStatus(Status.LOCKED);

		final ElectoralAuthorityData electoralAuthorityDataA = new ElectoralAuthorityData();
		final ElectoralAuthority electoralAuthorityA = new ElectoralAuthority();
		electoralAuthorityA.setId("a");
		electoralAuthorityA.setStatus(Status.NEW);
		electoralAuthorityA.getBallotBoxes().add(bbA);

		electoralAuthorityDataA.getElectoralAuthorities().add(electoralAuthorityA);

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeElectoralAuthoritiesResponse = new RemoveEntitiesResponse();
		removeElectoralAuthoritiesResponse.setErrors(errors);
		removeElectoralAuthoritiesResponse.setResourceType("ElectoralAuthority");

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById("a")).thenReturn(electoralAuthorityDataA);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeElectoralAuthorities(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(1, result.getErrors().size());
		assertEquals("ElectoralAuthority", result.getResourceType());
		assertEquals("ElectoralAuthority", result.getErrors().get(0).getResource());
		assertEquals("id", result.getErrors().get(0).getField());
		assertEquals("a", result.getErrors().get(0).getValue());
		assertEquals("electoralAuthority.cannot.delete.locked.ballotBoxes", result.getErrors().get(0).getCode());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockElectoralAuthorityRemoveService, Mockito.never())
				.deleteElectoralAuthorities(electionEventId, electoralAuthoritiesToRemove);

		Mockito.verify(mockElectoralAuthorityService).getElectoralAuthorityById("a");

	}

	/**
	 * Test remove electoral authorities with lock and ignore false.
	 */
	@Test
	public void testRemoveElectoralAuthoritiesWithLockAndIgnoreFalse() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> electoralAuthoritiesToRemove = new ArrayList<String>();
		electoralAuthoritiesToRemove.add("a");
		electoralAuthoritiesToRemove.add("b");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(electoralAuthoritiesToRemove);

		final ElectoralAuthorityData electoralAuthorityDataA = new ElectoralAuthorityData();
		final ElectoralAuthority electoralAuthorityA = new ElectoralAuthority();
		electoralAuthorityA.setId("a");
		electoralAuthorityA.setStatus(Status.NEW);
		final ElectoralAuthorityData electoralAuthorityDataB = new ElectoralAuthorityData();
		final ElectoralAuthority electoralAuthorityB = new ElectoralAuthority();
		electoralAuthorityB.setId("b");
		electoralAuthorityB.setStatus(Status.LOCKED);

		electoralAuthorityDataA.getElectoralAuthorities().add(electoralAuthorityA);
		electoralAuthorityDataB.getElectoralAuthorities().add(electoralAuthorityB);

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeElectoralAuthoritiesResponse = new RemoveEntitiesResponse();
		removeElectoralAuthoritiesResponse.setErrors(errors);
		removeElectoralAuthoritiesResponse.setResourceType("ElectoralAuthority");

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById("a")).thenReturn(electoralAuthorityDataA);

		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById("b")).thenReturn(electoralAuthorityDataB);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeElectoralAuthorities(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(1, result.getErrors().size());
		assertEquals("ElectoralAuthority", result.getResourceType());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockElectoralAuthorityService).getElectoralAuthorityById("a");

		Mockito.verify(mockElectoralAuthorityService).getElectoralAuthorityById("b");

	}

	/**
	 * Test remove electoral authorities election event does not exist.
	 */
	@Test
	public void testRemoveElectoralAuthoritiesElectionEventDoesNotExist() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> electoralAuthoritiesToRemove = new ArrayList<String>();
		electoralAuthoritiesToRemove.add("a");
		electoralAuthoritiesToRemove.add("b");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(electoralAuthoritiesToRemove);

		final ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getErrors().add(ResponseError.createError("ElectoralAuthority", "test", "test"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeElectoralAuthorities(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(1, result.getErrors().size());
		assertEquals("test", result.getErrors().get(0).getCode());
		assertEquals("test", result.getErrors().get(0).getField());
		assertEquals("ElectoralAuthority", result.getErrors().get(0).getResource());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);
	}

	/**
	 * Test remove electoral authorities service error.
	 */
	@Test
	public void testRemoveElectoralAuthoritiesServiceError() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> electoralAuthoritiesToRemove = new ArrayList<String>();
		electoralAuthoritiesToRemove.add("a");
		electoralAuthoritiesToRemove.add("b");
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(electoralAuthoritiesToRemove);

		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeElectoralAuthoritiesResponse = new RemoveEntitiesResponse();
		removeElectoralAuthoritiesResponse.setErrors(errors);
		removeElectoralAuthoritiesResponse.setResourceType("ElectoralAuthority");

		final ElectionEventData electionEventData = new ElectionEventData();
		errors.add(ResponseError.createError("ElectoralAuthority", "test", "code"));

		final ElectoralAuthorityData electoralAuthorityDataA = new ElectoralAuthorityData();
		final ElectoralAuthority electoralAuthorityA = new ElectoralAuthority();
		electoralAuthorityA.setId("a");
		electoralAuthorityA.setStatus(Status.NEW);
		final ElectoralAuthorityData electoralAuthorityDataB = new ElectoralAuthorityData();
		final ElectoralAuthority electoralAuthorityB = new ElectoralAuthority();
		electoralAuthorityB.setId("b");
		electoralAuthorityB.setStatus(Status.NEW);

		electoralAuthorityDataA.getElectoralAuthorities().add(electoralAuthorityA);
		electoralAuthorityDataB.getElectoralAuthorities().add(electoralAuthorityB);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockElectoralAuthorityRemoveService.deleteElectoralAuthorities(electionEventId, electoralAuthoritiesToRemove))
				.thenReturn(removeElectoralAuthoritiesResponse);

		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById("a")).thenReturn(electoralAuthorityDataA);

		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById("b")).thenReturn(electoralAuthorityDataB);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeElectoralAuthorities(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(1, result.getErrors().size());
		assertEquals("ElectoralAuthority", result.getResourceType());
		assertEquals("ElectoralAuthority", result.getErrors().get(0).getResource());
		assertEquals("test", result.getErrors().get(0).getField());
		assertEquals("code", result.getErrors().get(0).getCode());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockElectoralAuthorityRemoveService).deleteElectoralAuthorities(electionEventId, electoralAuthoritiesToRemove);

		Mockito.verify(mockElectoralAuthorityService).getElectoralAuthorityById("a");

		Mockito.verify(mockElectoralAuthorityService).getElectoralAuthorityById("b");
	}

	/**
	 * Test has bindings happy path.
	 */
	@Test
	public void testHasBindingsHappyPath() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> electoralAuthoritiesToRemove = new ArrayList<String>();
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(electoralAuthoritiesToRemove);

		final HasBindingsData hasBindingsData = new HasBindingsData();
		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockElectoralAuthorityRemoveService.hasBindings(electionEventId, electoralAuthoritiesToRemove)).thenReturn(hasBindingsData);

		/* Execution */
		final HasBindingsResponse result = classUnderTest.hasBindings(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(0, result.getErrors().size());
		assertEquals("ElectoralAuthority", result.getResourceType());

		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);
		Mockito.verify(mockElectoralAuthorityRemoveService).hasBindings(electionEventId, electoralAuthoritiesToRemove);
	}

	/**
	 * Test has bindings with errors.
	 */
	@Test
	public void testHasBindingsWithErrors() {

		/* Preparation */
		final String electionEventId = "1";
		final List<String> electoralAuthoritiesToRemove = new ArrayList<String>();
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		entitiesToRemove.setIdsToRemove(electoralAuthoritiesToRemove);

		final HasBindingsData hasBindingsData = new HasBindingsData();
		hasBindingsData.getErrors().add(ResponseError.createError("resource", "field", "code"));
		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
		Mockito.when(mockElectoralAuthorityRemoveService.hasBindings(electionEventId, electoralAuthoritiesToRemove)).thenReturn(hasBindingsData);

		/* Execution */
		final HasBindingsResponse result = classUnderTest.hasBindings(electionEventId, entitiesToRemove);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);
		Mockito.verify(mockElectoralAuthorityRemoveService).hasBindings(electionEventId, electoralAuthoritiesToRemove);

		assertNotNull(result);
		assertEquals(1, result.getErrors().size());
		assertEquals("ElectoralAuthority", result.getResourceType());
		assertEquals("resource", result.getErrors().get(0).getResource());
		assertEquals("field", result.getErrors().get(0).getField());
		assertEquals("code", result.getErrors().get(0).getCode());
	}

	/**
	 * Test remove all electoral authorities happy path.
	 */
	@Test
	public void testRemoveAllElectoralAuthoritiesHappyPath() {

		/* Preparation */
		final String electionEventId = "1";
		final List<ResponseError> errors = new ArrayList<ResponseError>();
		final RemoveEntitiesResponse removeElectoralAuthoritiesResponse = new RemoveEntitiesResponse();
		removeElectoralAuthoritiesResponse.setErrors(errors);
		removeElectoralAuthoritiesResponse.setResourceType("ElectoralAuthority");

		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		electoralAuthority.setId("a");
		electoralAuthority.setStatus(Status.NEW);

		final List<ElectoralAuthority> electoralAuthorities = new ArrayList<ElectoralAuthority>();
		electoralAuthorities.add(electoralAuthority);

		final List<String> electoralAuthoritiesToRemove = new ArrayList<String>();
		electoralAuthoritiesToRemove.add("a");
		electoralAuthoritiesToRemove.add("b");

		final ElectoralAuthorityData electoralAuthorityDataA = new ElectoralAuthorityData();
		final ElectoralAuthority electoralAuthorityA = new ElectoralAuthority();
		electoralAuthorityA.setId("a");
		electoralAuthorityA.setStatus(Status.NEW);
		final ElectoralAuthorityData electoralAuthorityDataB = new ElectoralAuthorityData();
		final ElectoralAuthority electoralAuthorityB = new ElectoralAuthority();
		electoralAuthorityB.setId("b");
		electoralAuthorityB.setStatus(Status.NEW);

		electoralAuthorityDataA.getElectoralAuthorities().add(electoralAuthorityA);
		electoralAuthorityDataB.getElectoralAuthorities().add(electoralAuthorityB);

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findElectoralAuthorityIdsForElectionEvent(electionEventId))
				.thenReturn(electoralAuthoritiesToRemove);

		Mockito.when(mockElectoralAuthorityRemoveService.deleteElectoralAuthorities(electionEventId, electoralAuthoritiesToRemove))
				.thenReturn(removeElectoralAuthoritiesResponse);

		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById("a")).thenReturn(electoralAuthorityDataA);

		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById("b")).thenReturn(electoralAuthorityDataB);

		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		/* Execution */
		final RemoveEntitiesResponse result = classUnderTest.removeAllElectoralAuthorities(electionEventId);

		/* Verification */
		Mockito.verify(mockElectoralAuthorityRemoveService).deleteElectoralAuthorities(electionEventId, electoralAuthoritiesToRemove);

		Mockito.verify(mockElectoralAuthorityService).getElectoralAuthorityById("a");

		Mockito.verify(mockElectoralAuthorityService).getElectoralAuthorityById("b");

		assertNotNull(result);
		assertEquals(0, result.getErrors().size());
		assertEquals("ElectoralAuthority", result.getResourceType());
		assertEquals(0, result.getIdsNotDeleted().size());
		assertEquals(0, result.getNumberOfEntitiesWithLockedChildren());
		assertEquals(0, result.getNumberOfLockedEntities());
	}

}
