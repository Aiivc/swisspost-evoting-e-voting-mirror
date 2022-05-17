/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.service.impl;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.contrib.java.lang.system.EnvironmentVariables;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.validation.AbstractBindingResult;

import ch.post.it.evoting.backoffice.election.information.authority.service.AdministrationAuthorityService;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.AdministrationAuthorityData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.commons.error.CustomAbstractBindingResult;

/**
 * The Class AdministrationAuthorityBindingsValidatorTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class AdministrationAuthorityBindingsValidatorTest {

	@ClassRule
	public static EnvironmentVariables ENVIRONMENT_VARIABLES = new EnvironmentVariables();
	/**
	 * The class under test.
	 */
	@InjectMocks
	private final AdministrationAuthorityBindingsValidator classUnderTest = new AdministrationAuthorityBindingsValidator();
	/**
	 * The mock administration authority service.
	 */
	@Mock
	private AdministrationAuthorityService mockAdministrationAuthorityService;
	/**
	 * The custom abstract binding result.
	 */
	private AbstractBindingResult customAbstractBindingResult;
	/**
	 * The mock election event service.
	 */
	@Mock
	private ElectionEventService mockElectionEventService;

	@BeforeClass
	public static void setupALL() {
		ENVIRONMENT_VARIABLES.set("LOCKED_IGNORE_STRATEGY", "false");
	}

	/**
	 * Test check if bound election event ids contain locked entity happy path.
	 */
	@Test
	public void testCheckIfBoundElectionEventIdsContainLockedEntityHappyPath() {

		/* Preparation */
		final String administrationAuthorityId = "aa1";
		final List<String> boundElectionEventIds = new ArrayList<String>();
		boundElectionEventIds.add("ee1");

		final ElectionEvent ee1 = new ElectionEvent();
		ee1.setId("ee1");
		ee1.setStatus(Status.NEW);

		final ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getElectionEvents().add(ee1);

		final AdministrationAuthority aa1 = new AdministrationAuthority();
		aa1.setId(administrationAuthorityId);
		final AdministrationAuthorityData administrationAuthorityData = new AdministrationAuthorityData();
		administrationAuthorityData.getAdministrationAuthorities().add(aa1);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityService.getAdministrationAuthorityById(administrationAuthorityId))
				.thenReturn(administrationAuthorityData);
		Mockito.when(mockElectionEventService.getElectionEventById("ee1")).thenReturn(electionEventData);

		/* Execution */
		classUnderTest.validateThatBoundAdministrationAuthorityIdsContainLockedEntity(administrationAuthorityId, boundElectionEventIds,
				customAbstractBindingResult);

		/* Verifications */
		Mockito.verify(mockAdministrationAuthorityService).getAdministrationAuthorityById(administrationAuthorityId);
		Mockito.verify(mockElectionEventService).getElectionEventById("ee1");

		assertEquals(0, customAbstractBindingResult.getFieldErrors().size());
	}

	/**
	 * Test check if bound election event ids contain locked entity invalid administration authority.
	 */
	@Test
	public void testCheckIfBoundElectionEventIdsContainLockedEntityInvalidAdministrationAuthority() {

		/* Preparation */
		final String administrationAuthorityId = "aa1";
		final List<String> boundElectionEventIds = new ArrayList<String>();
		boundElectionEventIds.add("ee1");

		final AdministrationAuthorityData administrationAuthorityData = new AdministrationAuthorityData();
		administrationAuthorityData.getErrors().add(new ResponseError());

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityService.getAdministrationAuthorityById(administrationAuthorityId))
				.thenReturn(administrationAuthorityData);

		/* Execution */
		classUnderTest.validateThatBoundAdministrationAuthorityIdsContainLockedEntity(administrationAuthorityId, boundElectionEventIds,
				customAbstractBindingResult);

		/* Verifications */
		Mockito.verify(mockAdministrationAuthorityService).getAdministrationAuthorityById(administrationAuthorityId);
		Mockito.verify(mockElectionEventService, Mockito.never()).getElectionEventById("ee1");

		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("entity.not.found", customAbstractBindingResult.getFieldError("N/A").getCode());
	}

	/**
	 * Test check if bound election event ids contain locked entity invalid ballot box.
	 */
	@Test
	public void testCheckIfBoundElectionEventIdsContainLockedEntityInvalidElectionEvent() {

		/* Preparation */
		final String administrationAuthorityId = "aa1";
		final List<String> boundElectionEventIds = new ArrayList<String>();
		boundElectionEventIds.add("ee1");

		final ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getErrors().add(new ResponseError());

		final AdministrationAuthority aa1 = new AdministrationAuthority();
		aa1.setId(administrationAuthorityId);
		final AdministrationAuthorityData administrationAuthorityData = new AdministrationAuthorityData();
		administrationAuthorityData.getAdministrationAuthorities().add(aa1);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityService.getAdministrationAuthorityById(administrationAuthorityId))
				.thenReturn(administrationAuthorityData);
		Mockito.when(mockElectionEventService.getElectionEventById("ee1")).thenReturn(electionEventData);

		/* Execution */
		classUnderTest.validateThatBoundAdministrationAuthorityIdsContainLockedEntity(administrationAuthorityId, boundElectionEventIds,
				customAbstractBindingResult);

		/* Verifications */
		Mockito.verify(mockAdministrationAuthorityService).getAdministrationAuthorityById(administrationAuthorityId);
		Mockito.verify(mockElectionEventService).getElectionEventById("ee1");

		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("entity.not.found", customAbstractBindingResult.getFieldError("electionEvent").getCode());
	}

	/**
	 * Test check if bound election event ids contain locked entity locked ballot box.
	 */
	@Test
	public void testCheckIfBoundElectionEventIdsContainLockedEntityLockedElectionEvent() {

		/* Preparation */
		final String administrationAuthorityId = "aa1";
		final List<String> boundElectionEventIds = new ArrayList<String>();
		boundElectionEventIds.add("ee1");

		final ElectionEvent ee1 = new ElectionEvent();
		ee1.setId("ee1");
		ee1.setStatus(Status.LOCKED);

		final ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getElectionEvents().add(ee1);

		final AdministrationAuthority aa1 = new AdministrationAuthority();
		aa1.setId(administrationAuthorityId);
		final AdministrationAuthorityData administrationAuthorityData = new AdministrationAuthorityData();
		administrationAuthorityData.getAdministrationAuthorities().add(aa1);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityService.getAdministrationAuthorityById(administrationAuthorityId))
				.thenReturn(administrationAuthorityData);
		Mockito.when(mockElectionEventService.getElectionEventById("ee1")).thenReturn(electionEventData);

		/* Execution */
		classUnderTest.validateThatBoundAdministrationAuthorityIdsContainLockedEntity(administrationAuthorityId, boundElectionEventIds,
				customAbstractBindingResult);

		/* Verifications */
		Mockito.verify(mockAdministrationAuthorityService).getAdministrationAuthorityById(administrationAuthorityId);
		Mockito.verify(mockElectionEventService).getElectionEventById("ee1");

		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("boundElectionEventIds.contain.locked.entity", customAbstractBindingResult.getFieldError("boundElectionEventIds").getCode());
	}
}
