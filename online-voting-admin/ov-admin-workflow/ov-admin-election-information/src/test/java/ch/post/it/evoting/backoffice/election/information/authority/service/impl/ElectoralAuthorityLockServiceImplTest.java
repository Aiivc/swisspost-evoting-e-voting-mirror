/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import ch.post.it.evoting.backoffice.election.information.authority.service.ElectoralAuthorityLockService;
import ch.post.it.evoting.backoffice.election.information.authority.service.MixDecryptKeysService;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.MixDecKeysResponse;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectoralAuthorityRepository;

/**
 * The Class ElectoralAuthorityLockServiceImplTest.
 */
public class ElectoralAuthorityLockServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ElectoralAuthorityLockService classUnderTest = new ElectoralAuthorityLockServiceImpl();

	/**
	 * The mock ballot repository.
	 */
	@Mock
	private ElectoralAuthorityRepository mockElectoralAuthorityRepository;

	@Mock
	private MixDecryptKeysService mixDecryptKeysService;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test lock electoral authorities happy path.
	 */
	@Test
	public void testLockElectoralAuthoritiesHappyPath() {

		/* Preparation */
		final String electionEventId = "1";
		final String electoralAuthorityId = "EA1";

		final List<String> electoralAuthorityIds = Arrays.asList(electoralAuthorityId);
		final List<String> mixDecryptKeys = new ArrayList<>();
		mixDecryptKeys.add("key1");
		mixDecryptKeys.add("key2");
		final Map<String, List<String>> electoralAuthorityToMixDecryptKeys = new HashMap<>();
		electoralAuthorityToMixDecryptKeys.put(electoralAuthorityId, mixDecryptKeys);

		final MixDecKeysResponse mixDecKeysResponse = new MixDecKeysResponse();
		mixDecKeysResponse.setElectoralAuthorityMixDecryptKeys(electoralAuthorityToMixDecryptKeys);

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		electoralAuthority.setId(electoralAuthorityId);
		electoralAuthority.setElectionEvent(electionEvent);
		electoralAuthority.setStatus(Status.NEW);

		final List<ElectoralAuthority> electoralAuthorities = new ArrayList<>();
		electoralAuthorities.add(electoralAuthority);

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findOne(electoralAuthorityId)).thenReturn(electoralAuthority);

		Mockito.when(mixDecryptKeysService.requestMixDecryptKeys(electionEventId, electoralAuthorityIds)).thenReturn(mixDecKeysResponse);

		Mockito.when(mockElectoralAuthorityRepository.findAll(electoralAuthorityIds)).thenReturn(electoralAuthorities);

		/* Execution */
		final LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockElectoralAuthorities(electionEventId, electoralAuthorityIds);

		/* Verification */
		Mockito.verify(mockElectoralAuthorityRepository).findOne(electoralAuthorityId);
		Mockito.verify(mockElectoralAuthorityRepository).findAll(electoralAuthorityIds);
		Mockito.verify(mockElectoralAuthorityRepository).save(electoralAuthority);

		assertNotNull(lockEntitiesResponse);
		assertEquals(1, lockEntitiesResponse.getNumberOfEntitiesLocked());
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(0, lockEntitiesResponse.getErrors().size());
		assertEquals("ElectoralAuthority", lockEntitiesResponse.getResourceType());
	}

	/**
	 * Test lock electoral authorities not found.
	 */
	@Test
	public void testLockElectoralAuthoritiesNotFound() {

		/* Preparation */
		final String electionEventId = "1";
		final String electoralAuthorityId = "EA1";
		final List<String> electoralAuthorityIds = Arrays.asList(electoralAuthorityId);
		final List<String> mixDecryptKeys = new ArrayList<>();
		mixDecryptKeys.add("key1");
		mixDecryptKeys.add("key2");
		final Map<String, List<String>> electoralAuthorityToMixDecryptKeys = new HashMap<>();
		electoralAuthorityToMixDecryptKeys.put(electoralAuthorityId, mixDecryptKeys);

		final MixDecKeysResponse mixDecKeysResponse = new MixDecKeysResponse();
		mixDecKeysResponse.setElectoralAuthorityMixDecryptKeys(electoralAuthorityToMixDecryptKeys);

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		electoralAuthority.setId(electoralAuthorityId);
		electoralAuthority.setElectionEvent(electionEvent);
		electoralAuthority.setStatus(Status.NEW);

		final List<ElectoralAuthority> electoralAuthorities = new ArrayList<>();
		electoralAuthorities.add(electoralAuthority);

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findOne(electoralAuthorityId)).thenReturn(null);

		Mockito.when(mockElectoralAuthorityRepository.findAll(electoralAuthorityIds)).thenReturn(new ArrayList<>());

		/* Execution */
		final LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockElectoralAuthorities(electionEventId, electoralAuthorityIds);

		/* Verification */
		Mockito.verify(mockElectoralAuthorityRepository).findOne(electoralAuthorityId);
		Mockito.verify(mockElectoralAuthorityRepository).findAll(electoralAuthorityIds);

		assertNotNull(lockEntitiesResponse);
		assertEquals(1, lockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(0, lockEntitiesResponse.getErrors().size());
		assertEquals("ElectoralAuthority", lockEntitiesResponse.getResourceType());
	}

	/**
	 * Test lock electoral authorities different election event id.
	 */
	@Test
	public void testLockElectoralAuthoritiesDifferentElectionEventId() {

		/* Preparation */
		final String electionEventId = "2";
		final String electoralAuthorityId = "EA1";
		final List<String> electoralAuthorityIds = Arrays.asList(electoralAuthorityId);
		final List<String> mixDecryptKeys = new ArrayList<>();
		mixDecryptKeys.add("key1");
		mixDecryptKeys.add("key2");
		final Map<String, List<String>> electoralAuthorityToMixDecryptKeys = new HashMap<>();
		electoralAuthorityToMixDecryptKeys.put(electoralAuthorityId, mixDecryptKeys);

		final MixDecKeysResponse mixDecKeysResponse = new MixDecKeysResponse();
		mixDecKeysResponse.setElectoralAuthorityMixDecryptKeys(electoralAuthorityToMixDecryptKeys);

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		electoralAuthority.setId("1");
		electoralAuthority.setElectionEvent(electionEvent);

		final List<ElectoralAuthority> electoralAuthorities = new ArrayList<>();
		electoralAuthorities.add(electoralAuthority);

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findOne(electoralAuthorityId)).thenReturn(electoralAuthority);

		/* Execution */
		final LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockElectoralAuthorities(electionEventId, electoralAuthorityIds);

		/* Verification */
		Mockito.verify(mockElectoralAuthorityRepository).findOne(electoralAuthorityId);

		assertNotNull(lockEntitiesResponse);
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(1, lockEntitiesResponse.getErrors().size());
		assertEquals("ElectoralAuthority", lockEntitiesResponse.getErrors().get(0).getResource());
		assertEquals("id", lockEntitiesResponse.getErrors().get(0).getField());
		assertEquals(electoralAuthorityId, lockEntitiesResponse.getErrors().get(0).getValue());
		assertEquals("system.invalid.election.event.id.for.electoralAuthority", lockEntitiesResponse.getErrors().get(0).getCode());
		assertEquals(null, lockEntitiesResponse.getResourceType());
	}

	/**
	 * Test lock electoral authorities already locked.
	 */
	@Test
	public void testLockElectoralAuthoritiesAlreadyLocked() {

		/* Preparation */
		final String electionEventId = "1";
		final String electoralAuthorityId = "EA1";
		final List<String> electoralAuthorityIds = Arrays.asList(electoralAuthorityId);
		final List<String> mixDecryptKeys = new ArrayList<>();
		mixDecryptKeys.add("key1");
		mixDecryptKeys.add("key2");
		final Map<String, List<String>> electoralAuthorityToMixDecryptKeys = new HashMap<>();
		electoralAuthorityToMixDecryptKeys.put(electoralAuthorityId, mixDecryptKeys);

		final MixDecKeysResponse mixDecKeysResponse = new MixDecKeysResponse();
		mixDecKeysResponse.setElectoralAuthorityMixDecryptKeys(electoralAuthorityToMixDecryptKeys);

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		electoralAuthority.setId(electoralAuthorityId);
		electoralAuthority.setElectionEvent(electionEvent);
		electoralAuthority.setStatus(Status.LOCKED);

		final List<ElectoralAuthority> electoralAuthorities = new ArrayList<>();
		electoralAuthorities.add(electoralAuthority);

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findOne(electoralAuthorityId)).thenReturn(electoralAuthority);

		Mockito.when(mockElectoralAuthorityRepository.findAll(electoralAuthorityIds)).thenReturn(electoralAuthorities);

		/* Execution */
		final LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockElectoralAuthorities(electionEventId, electoralAuthorityIds);

		/* Verification */
		Mockito.verify(mockElectoralAuthorityRepository).findOne(electoralAuthorityId);
		Mockito.verify(mockElectoralAuthorityRepository).findAll(electoralAuthorityIds);

		assertNotNull(lockEntitiesResponse);
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesNotReady());
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesLocked());
		assertEquals(0, lockEntitiesResponse.getErrors().size());
		assertEquals("ElectoralAuthority", lockEntitiesResponse.getResourceType());
	}

}
