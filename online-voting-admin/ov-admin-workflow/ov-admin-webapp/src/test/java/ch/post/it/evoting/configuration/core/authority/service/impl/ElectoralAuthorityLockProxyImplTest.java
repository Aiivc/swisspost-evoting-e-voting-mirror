/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.service.impl;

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

import ch.post.it.evoting.backoffice.election.information.authority.service.ElectoralAuthorityLockService;
import ch.post.it.evoting.backoffice.election.information.authority.service.ElectoralAuthorityService;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.ElectoralAuthorityData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectoralAuthorityRepository;
import ch.post.it.evoting.configuration.core.authority.service.ElectoralAuthorityLockProxy;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;

/**
 * The Class ElectoralAuthorityLockProxyImplTest.
 */
public class ElectoralAuthorityLockProxyImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private ElectoralAuthorityLockProxy classUnderTest;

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
	 * The mock ballot box lock service.
	 */
	@Mock
	private ElectoralAuthorityLockService mockElectoralAuthorityLockService;

	/**
	 * The mock electoral authority repository.
	 */
	@Mock
	private ElectoralAuthorityRepository mockElectoralAuthorityRepository;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		classUnderTest = new ElectoralAuthorityLockProxyImpl();
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test lock electoral authorities happy path.
	 */
	@Test
	public void testLockElectoralAuthoritiesHappyPath() {

		/* Preparations */
		final LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("ElectoralAuthority");

		final String electionEventId = "1";
		final String electoralAuthorityId = "EA";
		final List<String> electoralAuthorityIds = Arrays.asList(electoralAuthorityId);
		final EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add(electoralAuthorityId);

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final ElectionEventData electionEventData = new ElectionEventData();

		final ElectoralAuthority ea1 = new ElectoralAuthority();
		ea1.setElectionEvent(electionEvent);

		final ElectoralAuthorityData electoralAuthorityData = new ElectoralAuthorityData();
		electoralAuthorityData.getElectoralAuthorities().add(ea1);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById(electoralAuthorityId)).thenReturn(electoralAuthorityData);

		Mockito.when(mockElectoralAuthorityLockService.lockElectoralAuthorities(electionEventId, electoralAuthorityIds))
				.thenReturn(lockEntitiesResponse);

		/* Execution */
		final LockEntitiesResponse result = classUnderTest.lockElectoralAuthorities(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockElectoralAuthorityService, Mockito.times(2)).getElectoralAuthorityById(electoralAuthorityId);

		Mockito.verify(mockElectoralAuthorityLockService).lockElectoralAuthorities(electionEventId, electoralAuthorityIds);

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(0, result.getErrors().size());
		assertEquals("ElectoralAuthority", result.getResourceType());
	}

	/**
	 * Test lock electoral authorities election event does not exist.
	 */
	@Test
	public void testLockElectoralAuthoritiesElectionEventDoesNotExist() {

		/* Preparations */
		final String electionEventId = "1";
		final EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("a");

		final ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getErrors().add(ResponseError.createError("test1", "test2", "test3"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		/* Execution */
		final LockEntitiesResponse result = classUnderTest.lockElectoralAuthorities(electionEventId, entitiesToLock);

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
	 * Test lock electoral authorities invalid electoral authority id.
	 */
	@Test
	public void testLockElectoralAuthoritiesInvalidElectoralAuthorityId() {

		/* Preparations */
		final String electionEventId = "1";
		final EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("a");

		final ElectionEventData electionEventData = new ElectionEventData();

		final ElectoralAuthorityData electoralAuthorityData = new ElectoralAuthorityData();
		electoralAuthorityData.getErrors().add(ResponseError.createError("test1", "test2", "test3"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById("a")).thenReturn(electoralAuthorityData);

		/* Execution */
		final LockEntitiesResponse result = classUnderTest.lockElectoralAuthorities(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockElectoralAuthorityService, Mockito.times(2)).getElectoralAuthorityById("a");

		assertNotNull(result);
		assertEquals(1, result.getNumberOfEntitiesNotFound());
		assertEquals(1, result.getErrors().size());
		assertEquals("The id is invalid or the corresponding electoral authority has been deleted.", result.getErrors().get(0).getMessage());
		assertEquals("ElectoralAuthority", result.getResourceType());
	}

	/**
	 * Test lock electoral authorities invalid id ignore deleted true.
	 */
	@Test
	public void testLockElectoralAuthoritiesInvalidIdIgnoreTrue() {

		/* Preparations */
		final LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("ElectoralAuthority");

		final String electionEventId = "1";
		final String electoralAuthority = "EA";
		final EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add(electoralAuthority);
		entitiesToLock.setIgnoreDeleted(true);

		final ElectionEventData electionEventData = new ElectionEventData();

		final ElectoralAuthorityData electoralAuthorityData = new ElectoralAuthorityData();
		electoralAuthorityData.getErrors().add(ResponseError.createError("test1", "test2", "test3"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById(electoralAuthority)).thenReturn(electoralAuthorityData);

		/* No need to mock electoralAuthorityLockService as should not be called */

		/* No need to mock mixDecryptKeysService as should not be called */

		/* Execution */
		final LockEntitiesResponse result = classUnderTest.lockElectoralAuthorities(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		/* No need to verify electoralAuthorityLockService as should not be called */

		/* No need to verify mixDecryptKeysService as should not be called */

		assertNotNull(result);
		assertEquals(1, result.getNumberOfEntitiesNotFound());
		assertEquals(0, result.getErrors().size());
		assertEquals("ElectoralAuthority", result.getResourceType());
	}

	/**
	 * Test lock electoral authorities invalid id ignore deleted false.
	 */
	@Test
	public void testLockElectoralAuthoritiesInvalidIdIgnoreFalse() {

		/* Preparations */
		final LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("ElectoralAuthority");

		final String electionEventId = "1";
		final String electoralAuthority = "EA";
		final EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add(electoralAuthority);
		entitiesToLock.setIgnoreDeleted(false);

		final ElectionEventData electionEventData = new ElectionEventData();

		final ElectoralAuthorityData electoralAuthorityData = new ElectoralAuthorityData();
		electoralAuthorityData.getErrors().add(ResponseError.createError("test1", "test2", "test3"));

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById(electoralAuthority)).thenReturn(electoralAuthorityData);

		/* No need to mock electoralAuthorityLockService as should not be called */

		/* No need to mock mixDecryptKeysService as should not be called */

		/* Execution */
		final LockEntitiesResponse result = classUnderTest.lockElectoralAuthorities(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		/* No need to verify electoralAuthorityLockService as should not be called */

		/* No need to verify mixDecryptKeysService as should not be called */

		assertNotNull(result);
		assertEquals(1, result.getNumberOfEntitiesNotFound());
		assertEquals(1, result.getErrors().size());
		assertEquals("ElectoralAuthority", result.getResourceType());
	}

	/**
	 * Test lock electoral authorities no mix decrypt key
	 */
	@Test
	public void testLockElectoralAuthoritiesNoMixDecryptKey() {

		/* Preparations */
		final LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("ElectoralAuthority");

		final String electionEventId = "1";
		final String electoralAuthorityId = "EA";

		lockEntitiesResponse.setNumberOfEntitiesNotReady(1);
		lockEntitiesResponse.setIdsNotReady(Arrays.asList(electoralAuthorityId));

		final List<String> electoralAuthorityIds = Arrays.asList(electoralAuthorityId);
		final EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add(electoralAuthorityId);

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final ElectionEventData electionEventData = new ElectionEventData();

		final ElectoralAuthority ea1 = new ElectoralAuthority();
		ea1.setElectionEvent(electionEvent);

		final ElectoralAuthorityData electoralAuthorityData = new ElectoralAuthorityData();
		electoralAuthorityData.getElectoralAuthorities().add(ea1);


		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById(electoralAuthorityId)).thenReturn(electoralAuthorityData);

		Mockito.when(mockElectoralAuthorityLockService.lockElectoralAuthorities(electionEventId, electoralAuthorityIds))
				.thenReturn(lockEntitiesResponse);

		/* Execution */
		final LockEntitiesResponse result = classUnderTest.lockElectoralAuthorities(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockElectoralAuthorityService, Mockito.times(2)).getElectoralAuthorityById(electoralAuthorityId);

		Mockito.verify(mockElectoralAuthorityLockService).lockElectoralAuthorities(electionEventId, electoralAuthorityIds);

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(0, result.getErrors().size());
		assertEquals(1, result.getIdsNotReady().size());
		assertEquals(electoralAuthorityId, result.getIdsNotReady().get(0));
		assertEquals("ElectoralAuthority", result.getResourceType());
	}

	/**
	 * Test lock all electoral authorities happy path.
	 */
	@Test
	public void testLockAllElectoralAuthoritiesHappyPath() {

		/* Preparations */
		final LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("ElectoralAuthority");

		final String electionEventId = "1";

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final ElectionEventData electionEventData = new ElectionEventData();

		final ElectoralAuthority ea1 = new ElectoralAuthority();
		ea1.setElectionEvent(electionEvent);
		ea1.setStatus(Status.NEW);

		final ElectoralAuthorityData electoralAuthorityData = new ElectoralAuthorityData();
		electoralAuthorityData.getElectoralAuthorities().add(ea1);

		final List<String> idsToLock = new ArrayList<>();
		idsToLock.add("a");

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findElectoralAuthorityIdsForElectionEvent(electionEventId)).thenReturn(idsToLock);
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById("a")).thenReturn(electoralAuthorityData);

		Mockito.when(mockElectoralAuthorityLockService.lockElectoralAuthorities(Mockito.anyString(), Mockito.anyObject()))
				.thenReturn(lockEntitiesResponse);

		/* Execution */
		final LockEntitiesResponse result = classUnderTest.lockAllElectoralAuthorities(electionEventId);

		/* Verification */
		Mockito.verify(mockElectionEventService).getElectionEventById(electionEventId);

		Mockito.verify(mockElectoralAuthorityService, Mockito.times(2)).getElectoralAuthorityById("a");

		Mockito.verify(mockElectoralAuthorityLockService).lockElectoralAuthorities(Mockito.anyString(), Mockito.anyObject());

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(0, result.getErrors().size());
		assertEquals("ElectoralAuthority", result.getResourceType());
	}

}
