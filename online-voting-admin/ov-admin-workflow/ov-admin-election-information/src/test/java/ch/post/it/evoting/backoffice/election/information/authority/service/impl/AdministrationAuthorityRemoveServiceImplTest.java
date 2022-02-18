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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import ch.post.it.evoting.backoffice.election.information.authority.service.AdministrationAuthorityRemoveService;
import ch.post.it.evoting.backoffice.election.information.binding.service.AdministrationAuthorityAndElectionEventsBindingService;
import ch.post.it.evoting.backoffice.election.information.binding.service.BindingsResolverService;
import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.AdministrationAuthorityRepository;

/**
 * The Class AdministrationAuthorityRemoveServiceImplTest.
 */
public class AdministrationAuthorityRemoveServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final AdministrationAuthorityRemoveService classUnderTest = new AdministrationAuthorityRemoveServiceImpl();

	/**
	 * The mock bindings resolver service.
	 */
	@Mock
	private BindingsResolverService mockBindingsResolverService;

	/**
	 * The mock administration authority repository.
	 */
	@Mock
	private AdministrationAuthorityRepository mockAdministrationAuthorityRepository;

	/**
	 * The mock administration authority and election events binding service.
	 */
	@Mock
	private AdministrationAuthorityAndElectionEventsBindingService mockAdministrationAuthorityAndElectionEventsBindingService;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test has bindings positive.
	 */
	@Test
	public void testHasBindingsPositive() {

		/* Preparation */
		final List<String> administrationAuthorityIds = new ArrayList<String>();
		administrationAuthorityIds.add("a");

		/* Expectations */
		Mockito.when(mockBindingsResolverService.hasTheAdministrationAuthorityBindings("a")).thenReturn(true);

		/* Execution */
		final HasBindingsData hasBindingsData = classUnderTest.hasBindings(administrationAuthorityIds);

		/* Verification */
		Mockito.verify(mockBindingsResolverService).hasTheAdministrationAuthorityBindings("a");

		assertNotNull(hasBindingsData);
		assertEquals(0, hasBindingsData.getErrors().size());
		assertEquals(true, hasBindingsData.getHasBindings());
	}

	/**
	 * Test has bindings negative.
	 */
	@Test
	public void testHasBindingsNegative() {

		/* Preparation */
		final List<String> administrationAuthorityIds = new ArrayList<String>();
		administrationAuthorityIds.add("a");

		/* Expectations */
		Mockito.when(mockBindingsResolverService.hasTheAdministrationAuthorityBindings("a")).thenReturn(false);

		/* Execution */
		final HasBindingsData hasBindingsData = classUnderTest.hasBindings(administrationAuthorityIds);

		/* Verification */
		Mockito.verify(mockBindingsResolverService).hasTheAdministrationAuthorityBindings("a");

		assertNotNull(hasBindingsData);
		assertEquals(0, hasBindingsData.getErrors().size());
		assertEquals(false, hasBindingsData.getHasBindings());
	}

	/**
	 * Test delete administration authorities happy path.
	 */
	@Test
	public void testDeleteAdministrationAuthoritiesHappyPath() {

		/* Preparation */
		final List<String> administrationAuthoritiesToDelete = new ArrayList<String>();
		administrationAuthoritiesToDelete.add("a");

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setId("x");

		final AdministrationAuthority administrationAuthority = new AdministrationAuthority();
		administrationAuthority.setId("100");
		administrationAuthority.setStatus(Status.NEW);

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRepository.findOne("a")).thenReturn(administrationAuthority);

		/* Execution */
		final RemoveEntitiesResponse removeAdministrationAuthoritiesResponse = classUnderTest
				.deleteAdministrationAuthorities(administrationAuthoritiesToDelete);

		/* Verification */
		Mockito.verify(mockAdministrationAuthorityRepository).findOne("a");
		Mockito.verify(mockAdministrationAuthorityRepository).delete("a");

		assertNotNull(removeAdministrationAuthoritiesResponse.getErrors());
		assertEquals(0, removeAdministrationAuthoritiesResponse.getErrors().size());
	}

	/**
	 * Test delete administration authorities happy path with locked.
	 */
	@Test
	public void testDeleteAdministrationAuthoritiesHappyPathWithLocked() {

		/* Preparation */
		final List<String> administrationAuthoritiesToDelete = new ArrayList<String>();
		administrationAuthoritiesToDelete.add("a");

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setId("x");

		final AdministrationAuthority administrationAuthority = new AdministrationAuthority();
		administrationAuthority.setId("100");
		administrationAuthority.setStatus(Status.LOCKED);

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRepository.findOne("a")).thenReturn(administrationAuthority);

		/* Execution */
		final RemoveEntitiesResponse removeAdministrationAuthoritiesResponse = classUnderTest
				.deleteAdministrationAuthorities(administrationAuthoritiesToDelete);

		/* Verification */
		Mockito.verify(mockAdministrationAuthorityRepository).findOne("a");

		assertNotNull(removeAdministrationAuthoritiesResponse.getErrors());
		assertEquals(0, removeAdministrationAuthoritiesResponse.getErrors().size());
	}

	/**
	 * Test delete administration authorities not found.
	 */
	@Test
	public void testDeleteAdministrationAuthoritiesNotFound() {

		/* Preparation */
		final List<String> administrationAuthoritiesToDelete = new ArrayList<String>();
		administrationAuthoritiesToDelete.add("a");

		final AdministrationAuthority administrationAuthority = new AdministrationAuthority();
		administrationAuthority.setId("100");

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRepository.findOne("a")).thenReturn(null);

		/* Execution */
		final RemoveEntitiesResponse removeAdministrationAuthoritiesResponse = classUnderTest
				.deleteAdministrationAuthorities(administrationAuthoritiesToDelete);

		/* Verification */
		Mockito.verify(mockAdministrationAuthorityRepository).findOne("a");
		Mockito.verify(mockAdministrationAuthorityRepository, Mockito.never()).delete("a");

		assertNotNull(removeAdministrationAuthoritiesResponse.getErrors());
		assertEquals(0, removeAdministrationAuthoritiesResponse.getErrors().size());
	}
}
