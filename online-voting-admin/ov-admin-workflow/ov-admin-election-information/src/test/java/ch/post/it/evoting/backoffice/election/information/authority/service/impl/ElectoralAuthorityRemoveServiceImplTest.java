/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.authority.service.ElectoralAuthorityRemoveService;
import ch.post.it.evoting.backoffice.election.information.binding.service.BindingsResolverService;
import ch.post.it.evoting.backoffice.election.information.binding.service.ElectoralAuthorityAndBallotBoxesBindingService;
import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventCountersService;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventCountersRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectoralAuthorityRepository;

/**
 * The Class ElectoralAuthorityRemoveServiceImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class ElectoralAuthorityRemoveServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ElectoralAuthorityRemoveService classUnderTest = new ElectoralAuthorityRemoveServiceImpl();

	/**
	 * The mock election event repository.
	 */
	@Mock
	private ElectionEventRepository mockElectionEventRepository;

	/**
	 * The mock electoralAuthority repository.
	 */
	@Mock
	private ElectoralAuthorityRepository mockElectoralAuthorityRepository;

	/**
	 * The mock election event counters repository.
	 */
	@Mock
	private ElectionEventCountersRepository mockElectionEventCountersRepository;

	/**
	 * The mock election event counters.
	 */
	@Mock
	private ElectionEventCounters mockElectionEventCounters;

	/**
	 * The mock electoralAuthority.
	 */
	@Mock
	private ElectoralAuthority mockElectoralAuthority;

	/**
	 * The mock election event counters service.
	 */
	@Mock
	private ElectionEventCountersService mockElectionEventCountersService;

	/**
	 * The mock electoral authority and ballot boxes binding service.
	 */
	@Mock
	private ElectoralAuthorityAndBallotBoxesBindingService mockElectoralAuthorityAndBallotBoxesBindingService;

	/**
	 * The mock bindings resolver service.
	 */
	@Mock
	private BindingsResolverService mockBindingsResolverService;

	/**
	 * Test delete electoral authorities happy path.
	 */
	@Test
	public void testDeleteElectoralAuthoritiesHappyPath() {
		/* Preparation */
		final String electionEventId = "1";
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final List<String> electoralAuthoritiesToDelete = new ArrayList<String>();
		electoralAuthoritiesToDelete.add("a");

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setId("x");

		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		electoralAuthority.setId("100");
		electoralAuthority.setElectionEvent(electionEvent);
		electoralAuthority.setStatus(Status.NEW);

		/* Expectations */
		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);

		Mockito.when(mockElectoralAuthorityRepository.findById("a")).thenReturn(Optional.of(electoralAuthority));

		/* Execution */
		final RemoveEntitiesResponse removeElectoralAuthoritiesResponse = classUnderTest
				.deleteElectoralAuthorities(electionEventId, electoralAuthoritiesToDelete);

		/* Verification */
		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);

		Mockito.verify(mockElectoralAuthorityRepository, Mockito.times(2)).findById("a");

		Mockito.verify(mockElectoralAuthorityRepository).deleteById("a");

		Mockito.verify(mockElectionEventCountersService).updateCount(electionEventCounters, electoralAuthority);

		assertNotNull(removeElectoralAuthoritiesResponse.getErrors());
		assertEquals(0, removeElectoralAuthoritiesResponse.getErrors().size());
	}

	/**
	 * Test delete electoral authorities happy path with locked.
	 */
	@Test
	public void testDeleteElectoralAuthoritiesHappyPathWithLocked() {
		/* Preparation */
		final String electionEventId = "1";
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final List<String> electoralAuthoritiesToDelete = new ArrayList<String>();
		electoralAuthoritiesToDelete.add("a");

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setId("x");

		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		electoralAuthority.setId("100");
		electoralAuthority.setElectionEvent(electionEvent);
		electoralAuthority.setStatus(Status.LOCKED);

		/* Expectations */
		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);

		Mockito.when(mockElectoralAuthorityRepository.findById("a")).thenReturn(Optional.of(electoralAuthority));

		/* Execution */
		classUnderTest.deleteElectoralAuthorities(electionEventId, electoralAuthoritiesToDelete);

		/* Verification */
		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);

		Mockito.verify(mockElectoralAuthorityRepository, Mockito.times(2)).findById("a");
	}

	/**
	 * Test delete electoral authorities not found.
	 */
	@Test
	public void testDeleteElectoralAuthoritiesNotFound() {

		/* Preparation */
		final String electionEventId = "1";
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final List<String> electoralAuthoritiesToDelete = new ArrayList<String>();
		electoralAuthoritiesToDelete.add("a");

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setId("x");

		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		electoralAuthority.setId("100");
		electoralAuthority.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);

		Mockito.when(mockElectoralAuthorityRepository.findById("a")).thenReturn(Optional.empty());

		/* Execution */
		final RemoveEntitiesResponse removeElectoralAuthoritiesResponse = classUnderTest
				.deleteElectoralAuthorities(electionEventId, electoralAuthoritiesToDelete);

		/* Verification */
		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);

		Mockito.verify(mockElectoralAuthorityRepository, Mockito.times(2)).findById("a");

		Mockito.verify(mockElectoralAuthorityRepository, Mockito.never()).deleteById("a");

		assertNotNull(removeElectoralAuthoritiesResponse.getErrors());
		assertEquals(0, removeElectoralAuthoritiesResponse.getErrors().size());
	}

	/**
	 * Test delete electoral authorities election event ids not equal.
	 */
	@Test
	public void testDeleteElectoralAuthoritiesElectionEventIdsNotEqual() {

		/* Preparation */
		final String electionEventId = "1";
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("2");

		final List<String> electoralAuthoritiesToDelete = new ArrayList<String>();
		electoralAuthoritiesToDelete.add("a");

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setId("x");

		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		electoralAuthority.setId("100");
		electoralAuthority.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);

		Mockito.when(mockElectoralAuthorityRepository.findById("a")).thenReturn(Optional.of(electoralAuthority));

		/* Execution */
		final RemoveEntitiesResponse removeElectoralAuthoritiesResponse = classUnderTest
				.deleteElectoralAuthorities(electionEventId, electoralAuthoritiesToDelete);

		/* Verification */
		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);

		Mockito.verify(mockElectoralAuthorityRepository).findById("a");

		Mockito.verify(mockElectoralAuthorityRepository, Mockito.never()).deleteById("a");

		assertNotNull(removeElectoralAuthoritiesResponse.getErrors());
		assertEquals(1, removeElectoralAuthoritiesResponse.getErrors().size());
		assertEquals("ElectoralAuthority", removeElectoralAuthoritiesResponse.getErrors().get(0).getResource());
		assertEquals("id", removeElectoralAuthoritiesResponse.getErrors().get(0).getField());
		assertEquals("a", removeElectoralAuthoritiesResponse.getErrors().get(0).getValue());
		assertEquals("system.invalid.election.event.id.for.electoralAuthority", removeElectoralAuthoritiesResponse.getErrors().get(0).getCode());
		assertEquals("Electoral authority is from election event with id: 2", removeElectoralAuthoritiesResponse.getErrors().get(0).getMessage());
	}

	/**
	 * Test has bindings happy path with binding.
	 */
	@Test
	public void testHasBindingsHappyPathWithBinding() {

		/* Preparation */
		final String electionEventId = "1";
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		final List<String> electoralAuthorityIds = new ArrayList<String>();
		electoralAuthorityIds.add("a");

		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		electoralAuthority.setId("100");
		electoralAuthority.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockBindingsResolverService.hasTheElectoralAuthorityBindings("a")).thenReturn(true);

		Mockito.when(mockElectoralAuthorityRepository.findById("a")).thenReturn(Optional.of(electoralAuthority));

		/* Execution */
		final HasBindingsData hasBindingsData = classUnderTest.hasBindings(electionEventId, electoralAuthorityIds);

		/* Verification */
		Mockito.verify(mockElectoralAuthorityRepository).findById("a");

		Mockito.verify(mockElectoralAuthorityRepository, Mockito.never()).deleteById("a");

		assertNotNull(hasBindingsData);
		assertEquals(0, hasBindingsData.getErrors().size());
		assertEquals(true, hasBindingsData.getHasBindings());
	}

	/**
	 * Test has bindings happy path without binding.
	 */
	@Test
	public void testHasBindingsHappyPathWithoutBinding() {

		/* Preparation */
		final String electionEventId = "1";
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		final List<String> electoralAuthorityIds = new ArrayList<String>();
		electoralAuthorityIds.add("a");

		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		electoralAuthority.setId("100");
		electoralAuthority.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockBindingsResolverService.hasTheElectoralAuthorityBindings("a")).thenReturn(false);

		Mockito.when(mockElectoralAuthorityRepository.findById("a")).thenReturn(Optional.of(electoralAuthority));

		/* Execution */
		final HasBindingsData hasBindingsData = classUnderTest.hasBindings(electionEventId, electoralAuthorityIds);

		/* Verification */
		Mockito.verify(mockElectoralAuthorityRepository).findById("a");

		assertNotNull(hasBindingsData);
		assertEquals(0, hasBindingsData.getErrors().size());
		assertEquals(false, hasBindingsData.getHasBindings());
	}

	/**
	 * Test has bindings happy path with error.
	 */
	@Test
	public void testHasBindingsHappyPathWithError() {

		/* Preparation */
		final String electionEventId = "1";
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		final List<String> electoralAuthorityIds = new ArrayList<String>();
		electoralAuthorityIds.add("a");

		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		electoralAuthority.setId("100");
		final ElectionEvent electionEventOther = new ElectionEvent();
		electionEventOther.setId("otherID");
		electoralAuthority.setElectionEvent(electionEventOther);

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findById("a")).thenReturn(Optional.of(electoralAuthority));

		/* Execution */
		final HasBindingsData hasBindingsData = classUnderTest.hasBindings(electionEventId, electoralAuthorityIds);

		/* Verification */
		Mockito.verify(mockElectoralAuthorityRepository).findById("a");

		assertNotNull(hasBindingsData);
		assertEquals(1, hasBindingsData.getErrors().size());
		assertEquals(false, hasBindingsData.getHasBindings());
		assertEquals("ElectoralAuthority", hasBindingsData.getErrors().get(0).getResource());
		assertEquals("id", hasBindingsData.getErrors().get(0).getField());
		assertEquals("a", hasBindingsData.getErrors().get(0).getValue());
		assertEquals("system.invalid.election.event.id.for.electoralAuthority", hasBindingsData.getErrors().get(0).getCode());
		assertEquals("Electoral authority is from different election event.", hasBindingsData.getErrors().get(0).getMessage());
	}
}
