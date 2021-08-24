/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.event.service.impl;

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

import ch.post.it.evoting.backoffice.election.information.binding.service.BindingsResolverService;
import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventRemoveService;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;

/**
 * The Class ElectionEventRemoveServiceImplTest.
 */
public class ElectionEventRemoveServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ElectionEventRemoveService classUnderTest = new ElectionEventRemoveServiceImpl();

	/**
	 * The mock bindings resolver service.
	 */
	@Mock
	private BindingsResolverService mockBindingsResolverService;

	/**
	 * The mock election event repository.
	 */
	@Mock
	private ElectionEventRepository mockElectionEventRepository;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test has bindings happy path with binding.
	 */
	@Test
	public void testHasBindingsHappyPathWithBinding() {

		/* Preparation */
		List<String> electionEventIds = new ArrayList<String>();
		electionEventIds.add("a");

		/* Expectations */
		Mockito.when(mockBindingsResolverService.hasTheElectionEventBindings("a")).thenReturn(true);

		/* Execution */
		HasBindingsData hasBindingsData = classUnderTest.hasBindings(electionEventIds);

		/* Verification */
		Mockito.verify(mockBindingsResolverService).hasTheElectionEventBindings("a");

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
		List<String> electionEventIds = new ArrayList<String>();
		electionEventIds.add("a");

		/* Expectations */
		Mockito.when(mockBindingsResolverService.hasTheElectionEventBindings("a")).thenReturn(false);
		/* Execution */
		HasBindingsData hasBindingsData = classUnderTest.hasBindings(electionEventIds);

		/* Verification */
		Mockito.verify(mockBindingsResolverService).hasTheElectionEventBindings("a");

		assertNotNull(hasBindingsData);
		assertEquals(0, hasBindingsData.getErrors().size());
		assertEquals(false, hasBindingsData.getHasBindings());
	}

	/**
	 * Test delete election events happy path no bindings.
	 */
	@Test
	public void testDeleteElectionEventsHappyPathNoBindings() {

		/* Preparation */
		List<String> electionEventsToDelete = new ArrayList<String>();
		electionEventsToDelete.add("x");

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("x");
		electionEvent.setStatus(Status.NEW);

		/* Expectations */
		Mockito.when(mockBindingsResolverService.hasTheElectionEventBindings("x")).thenReturn(false);

		Mockito.when(mockElectionEventRepository.findOne("x")).thenReturn(electionEvent);

		/* Execution */
		List<String> notDeleted = classUnderTest.deleteElectionEvents(electionEventsToDelete);

		/* Verification */
		Mockito.verify(mockBindingsResolverService).hasTheElectionEventBindings("x");

		Mockito.verify(mockElectionEventRepository).findOne("x");

		Mockito.verify(mockElectionEventRepository).delete("x");

		assertNotNull(notDeleted);
	}

	/**
	 * Test delete election events happy path with locked.
	 */
	@Test
	public void testDeleteElectionEventsHappyPathWithLocked() {

		/* Preparation */
		List<String> electionEventsToDelete = new ArrayList<String>();
		electionEventsToDelete.add("x");

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("x");
		electionEvent.setStatus(Status.LOCKED);

		/* Expectations */
		Mockito.when(mockBindingsResolverService.hasTheElectionEventBindings("x")).thenReturn(false);

		Mockito.when(mockElectionEventRepository.findOne("x")).thenReturn(electionEvent);

		/* Execution */
		List<String> notDeleted = classUnderTest.deleteElectionEvents(electionEventsToDelete);

		/* Verification */
		Mockito.verify(mockBindingsResolverService).hasTheElectionEventBindings("x");

		Mockito.verify(mockElectionEventRepository).findOne("x");

		assertNotNull(notDeleted);
		assertEquals(1, notDeleted.size());
	}

	/**
	 * Test delete election events happy path with bindings.
	 */
	@Test
	public void testDeleteElectionEventsHappyPathWithBindings() {

		/* Preparation */
		List<String> electionEventsToDelete = new ArrayList<String>();
		electionEventsToDelete.add("x");

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("x");

		/* Expectations */
		Mockito.when(mockBindingsResolverService.hasTheElectionEventBindings("x")).thenReturn(true);

		Mockito.when(mockElectionEventRepository.findOne("x")).thenReturn(electionEvent);

		/* Execution */
		List<String> notDeleted = classUnderTest.deleteElectionEvents(electionEventsToDelete);

		/* Verification */
		Mockito.verify(mockBindingsResolverService).hasTheElectionEventBindings("x");

		assertNotNull(notDeleted);
		assertEquals(1, notDeleted.size());
		assertEquals("x", notDeleted.get(0));
	}

	/**
	 * Test delete election events null id.
	 */
	@Test
	public void testDeleteElectionEventsNullId() {

		/* Preparation */
		List<String> electionEventsToDelete = new ArrayList<String>();
		electionEventsToDelete.add(null);

		/* Execution */
		List<String> notDeleted = classUnderTest.deleteElectionEvents(electionEventsToDelete);

		/* Verification */
		assertNotNull(notDeleted);
	}

	/**
	 * Test delete election events null list.
	 */
	@Test
	public void testDeleteElectionEventsNullList() {

		/* Execution */
		List<String> notDeleted = classUnderTest.deleteElectionEvents(null);

		/* Verification */
		assertNotNull(notDeleted);
	}

}
