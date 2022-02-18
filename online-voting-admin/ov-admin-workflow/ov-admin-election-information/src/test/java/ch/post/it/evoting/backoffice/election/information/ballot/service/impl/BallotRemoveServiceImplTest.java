/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballot.service.impl;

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

import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotRemoveService;
import ch.post.it.evoting.backoffice.election.information.binding.service.BallotAndBallotBoxesBindingService;
import ch.post.it.evoting.backoffice.election.information.binding.service.BallotsAndContestsBindingService;
import ch.post.it.evoting.backoffice.election.information.binding.service.BindingsResolverService;
import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventCountersService;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventCountersRepository;

/**
 * The Class BallotRemoveServiceImplTest.
 */
public class BallotRemoveServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final BallotRemoveService classUnderTest = new BallotRemoveServiceImpl();

	/**
	 * The mock election event counters service.
	 */
	@Mock
	private ElectionEventCountersService mockElectionEventCountersService;

	/**
	 * The mock ballot repository.
	 */
	@Mock
	private BallotRepository mockBallotRepository;

	/**
	 * The mock election event counters repository.
	 */
	@Mock
	private ElectionEventCountersRepository mockElectionEventCountersRepository;

	/**
	 * The mock ballot and ballot boxes binding service.
	 */
	@Mock
	private BallotAndBallotBoxesBindingService mockBallotAndBallotBoxesBindingService;

	/**
	 * The mock ballots and contests binding service.
	 */
	@Mock
	private BallotsAndContestsBindingService mockBallotsAndContestsBindingService;

	/**
	 * The mock bindings resolver service.
	 */
	@Mock
	private BindingsResolverService mockBindingsResolverService;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test delete ballots happy path.
	 */
	@Test
	public void testDeleteBallotsHappyPath() {
		/* Preparation */
		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		List<String> electoralAuthoritiesToDelete = new ArrayList<String>();
		electoralAuthoritiesToDelete.add("a");

		ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setId("x");

		Ballot ballot = new Ballot();
		ballot.setId("100");
		ballot.setElectionEvent(electionEvent);

		RemoveEntitiesResponse removeEntitiesResponse = new RemoveEntitiesResponse();

		/* Expectations */
		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);

		Mockito.when(mockBallotRepository.findOne("a")).thenReturn(ballot);

		/* Execution */
		removeEntitiesResponse = classUnderTest.deleteBallots(electionEventId, electoralAuthoritiesToDelete);

		/* Verification */
		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);

		Mockito.verify(mockBallotRepository, Mockito.times(2)).findOne("a");

		Mockito.verify(mockBallotRepository).delete("a");

		Mockito.verify(mockElectionEventCountersService).updateCount(electionEventCounters, ballot);

		assertNotNull(removeEntitiesResponse.getErrors());
		assertEquals(0, removeEntitiesResponse.getErrors().size());
	}

	/**
	 * Test delete ballots not found.
	 */
	@Test
	public void testDeleteBallotsNotFound() {

		/* Preparation */
		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		List<String> electoralAuthoritiesToDelete = new ArrayList<String>();
		electoralAuthoritiesToDelete.add("a");

		ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setId("x");

		Ballot ballot = new Ballot();
		ballot.setId("100");
		ballot.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);

		Mockito.when(mockBallotRepository.findOne("a")).thenReturn(null);

		/* Execution */
		RemoveEntitiesResponse removeEntitiesResponse = classUnderTest.deleteBallots(electionEventId, electoralAuthoritiesToDelete);

		/* Verification */
		Mockito.verify(mockBallotRepository, Mockito.never()).delete("a");
		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);

		Mockito.verify(mockBallotRepository, Mockito.times(2)).findOne("a");

		assertNotNull(removeEntitiesResponse.getErrors());
		assertEquals(0, removeEntitiesResponse.getErrors().size());
	}

	/**
	 * Test delete ballots election event ids not equal.
	 */
	@Test
	public void testDeleteBallotsElectionEventIdsNotEqual() {

		/* Preparation */
		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("2");

		List<String> electoralAuthoritiesToDelete = new ArrayList<String>();
		electoralAuthoritiesToDelete.add("a");

		ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setId("x");

		Ballot ballot = new Ballot();
		ballot.setId("100");
		ballot.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);

		Mockito.when(mockBallotRepository.findOne("a")).thenReturn(ballot);

		/* Execution */
		RemoveEntitiesResponse removeEntitiesResponse = classUnderTest.deleteBallots(electionEventId, electoralAuthoritiesToDelete);

		/* Verification */
		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);

		Mockito.verify(mockBallotRepository).findOne("a");
		Mockito.verify(mockBallotRepository, Mockito.never()).delete("a");

		assertNotNull(removeEntitiesResponse.getErrors());
		assertEquals(1, removeEntitiesResponse.getErrors().size());
		assertEquals("Ballot", removeEntitiesResponse.getErrors().get(0).getResource());
		assertEquals("id", removeEntitiesResponse.getErrors().get(0).getField());
		assertEquals("a", removeEntitiesResponse.getErrors().get(0).getValue());
		assertEquals("system.invalid.election.event.id.for.ballot", removeEntitiesResponse.getErrors().get(0).getCode());
		assertEquals("Ballot is from election event with id: 2", removeEntitiesResponse.getErrors().get(0).getMessage());
	}

	/**
	 * Test has bindings happy path with binding.
	 */
	@Test
	public void testHasBindingsHappyPathWithBinding() {

		/* Preparation */
		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		List<String> ballotIds = new ArrayList<String>();
		ballotIds.add("a");

		Ballot ballot = new Ballot();
		ballot.setId("100");
		ballot.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockBindingsResolverService.hasTheBallotBindings("a")).thenReturn(true);

		Mockito.when(mockBallotRepository.findOne("a")).thenReturn(ballot);

		/* Execution */
		HasBindingsData hasBindingsData = classUnderTest.hasBindings(electionEventId, ballotIds);

		/* Verification */
		Mockito.verify(mockBallotRepository).findOne("a");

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
		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		List<String> ballotIds = new ArrayList<String>();
		ballotIds.add("a");

		Ballot ballot = new Ballot();
		ballot.setId("100");
		ballot.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockBindingsResolverService.hasTheBallotBindings("a")).thenReturn(false);

		Mockito.when(mockBallotRepository.findOne("a")).thenReturn(ballot);

		/* Execution */
		HasBindingsData hasBindingsData = classUnderTest.hasBindings(electionEventId, ballotIds);

		/* Verification */
		Mockito.verify(mockBallotRepository).findOne("a");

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
		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		List<String> ballotIds = new ArrayList<String>();
		ballotIds.add("a");

		Ballot ballot = new Ballot();
		ballot.setId("100");
		ElectionEvent electionEventOther = new ElectionEvent();
		electionEventOther.setId("otherID");
		ballot.setElectionEvent(electionEventOther);

		/* Expectations */
		Mockito.when(mockBindingsResolverService.hasTheBallotBindings("a")).thenReturn(true);

		Mockito.when(mockBallotRepository.findOne("a")).thenReturn(ballot);

		/* Execution */
		HasBindingsData hasBindingsData = classUnderTest.hasBindings(electionEventId, ballotIds);

		/* Verification */
		Mockito.verify(mockBallotRepository).findOne("a");

		assertNotNull(hasBindingsData);
		assertEquals(1, hasBindingsData.getErrors().size());
		assertEquals(false, hasBindingsData.getHasBindings());
		assertEquals("Ballot", hasBindingsData.getErrors().get(0).getResource());
		assertEquals("id", hasBindingsData.getErrors().get(0).getField());
		assertEquals("a", hasBindingsData.getErrors().get(0).getValue());
		assertEquals("system.invalid.election.event.id.for.ballot", hasBindingsData.getErrors().get(0).getCode());
		assertEquals("Ballot is from different election event.", hasBindingsData.getErrors().get(0).getMessage());
	}
}
