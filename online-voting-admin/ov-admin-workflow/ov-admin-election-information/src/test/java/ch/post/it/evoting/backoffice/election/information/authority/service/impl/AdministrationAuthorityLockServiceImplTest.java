/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service.impl;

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

import ch.post.it.evoting.backoffice.election.information.authority.service.AdministrationAuthorityLockService;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.repository.AdministrationAuthorityRepository;

/**
 * The Class AdministrationAuthorityLockServiceImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class AdministrationAuthorityLockServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final AdministrationAuthorityLockService classUnderTest = new AdministrationAuthorityLockServiceImpl();

	/**
	 * The mock administration authority repository.
	 */
	@Mock
	private AdministrationAuthorityRepository mockAdministrationAuthorityRepository;

	/**
	 * Test lock administration authorities happy path.
	 */
	@Test
	public void testLockAdministrationAuthoritiesHappyPath() {

		/* Preparation */
		final List<String> administrationAuthoritiesToLock = new ArrayList<String>();
		administrationAuthoritiesToLock.add("a");

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final AdministrationAuthority electoralAuthority = new AdministrationAuthority();
		electoralAuthority.setId("1");

		final List<AdministrationAuthority> administrationAuthorities = new ArrayList<AdministrationAuthority>();
		administrationAuthorities.add(electoralAuthority);

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRepository.findAllById(administrationAuthoritiesToLock)).thenReturn(administrationAuthorities);

		/* Execution */
		final LockEntitiesResponse lockEntitiesResponse = classUnderTest.lockAdministrationAuthorities(administrationAuthoritiesToLock);

		/* Verification */
		Mockito.verify(mockAdministrationAuthorityRepository).findAllById(administrationAuthoritiesToLock);
		Mockito.verify(mockAdministrationAuthorityRepository).save(electoralAuthority);

		assertNotNull(lockEntitiesResponse);
		assertEquals(1, lockEntitiesResponse.getNumberOfEntitiesLocked());
		assertEquals(0, lockEntitiesResponse.getNumberOfEntitiesNotFound());
		assertEquals(0, lockEntitiesResponse.getErrors().size());
		assertEquals("AdministrationAuthority", lockEntitiesResponse.getResourceType());
	}
}
