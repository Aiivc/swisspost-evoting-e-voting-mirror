/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.authority.service.AdministrationAuthorityLockService;
import ch.post.it.evoting.backoffice.election.information.authority.service.AdministrationAuthorityService;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.AdministrationAuthorityData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.authority.service.AdministrationAuthorityLockProxy;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;

/**
 * The Class AdministrationAuthorityLockProxyImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class AdministrationAuthorityLockProxyImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final AdministrationAuthorityLockProxy classUnderTest = new AdministrationAuthorityLockProxyImpl();

	/**
	 * The mock election event service.
	 */
	@Mock
	private ElectionEventService mockElectionEventService;

	/**
	 * The mock administration authority service.
	 */
	@Mock
	private AdministrationAuthorityService mockAdministrationAuthorityService;

	/**
	 * The mock administration authority lock service.
	 */
	@Mock
	private AdministrationAuthorityLockService mockAdministrationAuthorityLockService;

	/**
	 * The mock field strictness validator.
	 */
	@Mock
	private FieldStrictnessValidator mockFieldStrictnessValidator;

	/**
	 * Test lock administration authorities happy path.
	 */
	@Test
	public void testLockAdministrationAuthoritiesHappyPath() {

		/* Preparations */
		final LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("AdministrationAuthority");

		final EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("a");

		final Ballot b1 = new Ballot();
		b1.setStatus(Status.LOCKED);

		final AdministrationAuthority ea1 = new AdministrationAuthority();
		ea1.setStatus(Status.LOCKED);

		final AdministrationAuthority bb1 = new AdministrationAuthority();

		final AdministrationAuthorityData administrationAuthorityData = new AdministrationAuthorityData();
		administrationAuthorityData.getAdministrationAuthorities().add(bb1);

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityService.getAdministrationAuthorityById("a")).thenReturn(administrationAuthorityData);

		Mockito.when(mockAdministrationAuthorityLockService.lockAdministrationAuthorities(entitiesToLock.getIdsToLock()))
				.thenReturn(lockEntitiesResponse);

		/* Execution */
		final LockEntitiesResponse result = classUnderTest.lockAdministrationAuthorities(entitiesToLock);

		/* Verification */
		Mockito.verify(mockAdministrationAuthorityService).getAdministrationAuthorityById("a");

		Mockito.verify(mockAdministrationAuthorityLockService).lockAdministrationAuthorities(entitiesToLock.getIdsToLock());

		assertNotNull(result);
		assertEquals(0, result.getNumberOfEntitiesNotFound());
		assertEquals(0, result.getErrors().size());
		assertEquals("AdministrationAuthority", result.getResourceType());
	}

	/**
	 * Test lock administration authorities invalid id ignore true.
	 */
	@Test
	public void testLockAdministrationAuthoritiesInvalidIdIgnoreTrue() {

		/* Preparations */
		final LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();

		lockEntitiesResponse.setResourceType("AdministrationAuthority");
		final EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("a");
		entitiesToLock.setIgnoreDeleted(true);

		final AdministrationAuthorityData administrationAuthorityData = new AdministrationAuthorityData();
		administrationAuthorityData.getErrors().add(ResponseError.createError("test1", "test2", "test3"));

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityService.getAdministrationAuthorityById("a")).thenReturn(administrationAuthorityData);

		Mockito.when(mockAdministrationAuthorityLockService.lockAdministrationAuthorities(entitiesToLock.getIdsToLock()))
				.thenReturn(lockEntitiesResponse);

		/* Execution */
		final LockEntitiesResponse result = classUnderTest.lockAdministrationAuthorities(entitiesToLock);

		/* Verification */
		Mockito.verify(mockAdministrationAuthorityService).getAdministrationAuthorityById("a");

		Mockito.verify(mockAdministrationAuthorityLockService).lockAdministrationAuthorities(entitiesToLock.getIdsToLock());

		assertNotNull(result);
		assertEquals(1, result.getNumberOfEntitiesNotFound());
		assertEquals(0, result.getErrors().size());
		assertEquals("AdministrationAuthority", result.getResourceType());
	}

	/**
	 * Test lock administration authorities invalid administration authority id.
	 */
	@Test
	public void testLockAdministrationAuthoritiesInvalidAdministrationAuthorityId() {

		/* Preparations */
		final EntitiesToLock entitiesToLock = new EntitiesToLock();
		entitiesToLock.getIdsToLock().add("a");

		final AdministrationAuthorityData administrationAuthorityData = new AdministrationAuthorityData();
		administrationAuthorityData.getErrors().add(ResponseError.createError("test1", "test2", "test3"));

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityService.getAdministrationAuthorityById("a")).thenReturn(administrationAuthorityData);

		/* Execution */
		final LockEntitiesResponse result = classUnderTest.lockAdministrationAuthorities(entitiesToLock);

		/* Verification */
		Mockito.verify(mockAdministrationAuthorityService).getAdministrationAuthorityById("a");

		assertNotNull(result);
		assertEquals(1, result.getNumberOfEntitiesNotFound());
		assertEquals(1, result.getErrors().size());
		assertEquals("AdministrationAuthority", result.getErrors().get(0).getResource());
		assertEquals("id", result.getErrors().get(0).getField());
		assertEquals("administrationAuthority.cannot.lock.invalid.id", result.getErrors().get(0).getCode());
		assertEquals(null, result.getResourceType());
	}

}
