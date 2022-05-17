/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballotBox.service.impl;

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

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxRemoveService;
import ch.post.it.evoting.backoffice.election.information.binding.service.BindingsResolverService;
import ch.post.it.evoting.backoffice.election.information.binding.service.VotingCardSetsAndBallotBoxesBindingService;
import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventCountersService;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotBoxRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventCountersRepository;

/**
 * The Class BallotBoxRemoveServiceImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class BallotBoxRemoveServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final BallotBoxRemoveService classUnderTest = new BallotBoxRemoveServiceImpl();

	/**
	 * The mock election event counters service.
	 */
	@Mock
	private ElectionEventCountersService mockElectionEventCountersService;

	/**
	 * The mock ballot repository.
	 */
	@Mock
	private BallotBoxRepository mockBallotBoxRepository;

	/**
	 * The mock election event counters repository.
	 */
	@Mock
	private ElectionEventCountersRepository mockElectionEventCountersRepository;

	/**
	 * The mock voting card sets ballot boxes binding service.
	 */
	@Mock
	private VotingCardSetsAndBallotBoxesBindingService mockVotingCardSetsBallotBoxesBindingService;

	/**
	 * The mock bindings resolver service.
	 */
	@Mock
	private BindingsResolverService mockBindingsResolverService;

	/**
	 * Test delete ballot boxes happy path.
	 */
	@Test
	public void testDeleteBallotBoxesHappyPath() {
		/* Preparation */
		final String electionEventId = "1";
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final List<String> ballotBoxesToDelete = new ArrayList<String>();
		ballotBoxesToDelete.add("a");

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setId("x");

		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId("100");
		ballotBox.setElectionEvent(electionEvent);
		ballotBox.setStatus(Status.NEW);

		/* Expectations */
		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);
		Mockito.when(mockBallotBoxRepository.findById("a")).thenReturn(Optional.of(ballotBox));

		/* Execution */
		final RemoveEntitiesResponse removeBallotBoxesResponse = classUnderTest.deleteBallotBoxes(electionEventId, ballotBoxesToDelete);

		/* Verification */
		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);

		Mockito.verify(mockBallotBoxRepository, Mockito.times(2)).findById("a");

		Mockito.verify(mockBallotBoxRepository).deleteById("a");

		Mockito.verify(mockElectionEventCountersService).updateCount(electionEventCounters, ballotBox);

		assertNotNull(removeBallotBoxesResponse.getErrors());
		assertEquals(0, removeBallotBoxesResponse.getErrors().size());
	}

	/**
	 * Test delete ballot boxes locked.
	 */
	@Test
	public void testDeleteBallotBoxesLocked() {
		/* Preparation */
		final String electionEventId = "1";
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final List<String> ballotBoxesToDelete = new ArrayList<String>();
		ballotBoxesToDelete.add("a");

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setId("x");

		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId("100");
		ballotBox.setElectionEvent(electionEvent);
		ballotBox.setStatus(Status.LOCKED);

		/* Expectations */
		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);

		Mockito.when(mockBallotBoxRepository.findById("a")).thenReturn(Optional.of(ballotBox));

		/* Execution */
		final RemoveEntitiesResponse removeBallotBoxesResponse = classUnderTest.deleteBallotBoxes(electionEventId, ballotBoxesToDelete);

		/* Verification */
		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);

		Mockito.verify(mockBallotBoxRepository, Mockito.never()).deleteById("a");

		Mockito.verify(mockBallotBoxRepository, Mockito.times(2)).findById("a");

		assertNotNull(removeBallotBoxesResponse.getErrors());
		assertEquals(0, removeBallotBoxesResponse.getErrors().size());
	}

	/**
	 * Test delete ballot boxes not found.
	 */
	@Test
	public void testDeleteBallotBoxesNotFound() {

		/* Preparation */
		final String electionEventId = "1";
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		final List<String> ballotBoxesToDelete = new ArrayList<String>();
		ballotBoxesToDelete.add("a");

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setId("x");

		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId("100");
		ballotBox.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);

		Mockito.when(mockBallotBoxRepository.findById("a")).thenReturn(Optional.empty());

		/* Execution */
		final RemoveEntitiesResponse removeBallotBoxesResponse = classUnderTest.deleteBallotBoxes(electionEventId, ballotBoxesToDelete);

		/* Verification */
		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);
		Mockito.verify(mockBallotBoxRepository, Mockito.never()).deleteById("a");

		Mockito.verify(mockBallotBoxRepository, Mockito.times(2)).findById("a");

		assertNotNull(removeBallotBoxesResponse.getErrors());
		assertEquals(0, removeBallotBoxesResponse.getErrors().size());
	}

	/**
	 * Test delete ballot boxes election event ids not equal.
	 */
	@Test
	public void testDeleteBallotBoxesElectionEventIdsNotEqual() {

		/* Preparation */
		final String electionEventId = "1";
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("2");

		final List<String> ballotBoxesToDelete = new ArrayList<String>();
		ballotBoxesToDelete.add("a");

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setId("x");

		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId("100");
		ballotBox.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);

		Mockito.when(mockBallotBoxRepository.findById("a")).thenReturn(Optional.of(ballotBox));

		/* Execution */
		final RemoveEntitiesResponse removeBallotBoxesResponse = classUnderTest.deleteBallotBoxes(electionEventId, ballotBoxesToDelete);

		/* Verification */
		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);

		Mockito.verify(mockBallotBoxRepository).findById("a");
		Mockito.verify(mockBallotBoxRepository, Mockito.never()).deleteById("a");

		assertNotNull(removeBallotBoxesResponse.getErrors());
		assertEquals(1, removeBallotBoxesResponse.getErrors().size());
		assertEquals("BallotBox", removeBallotBoxesResponse.getErrors().get(0).getResource());
		assertEquals("id", removeBallotBoxesResponse.getErrors().get(0).getField());
		assertEquals("a", removeBallotBoxesResponse.getErrors().get(0).getValue());
		assertEquals("system.invalid.election.event.id.for.ballotBox", removeBallotBoxesResponse.getErrors().get(0).getCode());
		assertEquals("Invalid election event ID", removeBallotBoxesResponse.getErrors().get(0).getMessage());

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

		final List<String> ballotBoxIds = new ArrayList<String>();
		ballotBoxIds.add("a");

		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId("100");
		ballotBox.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockBindingsResolverService.hasTheBallotBoxBindings("a")).thenReturn(true);

		Mockito.when(mockBallotBoxRepository.findById("a")).thenReturn(Optional.of(ballotBox));

		/* Execution */
		final HasBindingsData hasBindingsData = classUnderTest.hasBindings(electionEventId, ballotBoxIds);

		/* Verification */
		Mockito.verify(mockBallotBoxRepository).findById("a");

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

		final List<String> ballotBoxIds = new ArrayList<String>();
		ballotBoxIds.add("a");

		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId("100");
		ballotBox.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockBindingsResolverService.hasTheBallotBoxBindings("a")).thenReturn(false);

		Mockito.when(mockBallotBoxRepository.findById("a")).thenReturn(Optional.of(ballotBox));

		/* Execution */
		final HasBindingsData hasBindingsData = classUnderTest.hasBindings(electionEventId, ballotBoxIds);

		/* Verification */
		Mockito.verify(mockBallotBoxRepository).findById("a");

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

		final List<String> ballotBoxIds = new ArrayList<String>();
		ballotBoxIds.add("a");

		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId("100");
		final ElectionEvent electionEventOther = new ElectionEvent();
		electionEventOther.setId("otherID");
		ballotBox.setElectionEvent(electionEventOther);

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findById("a")).thenReturn(Optional.of(ballotBox));

		/* Execution */
		final HasBindingsData hasBindingsData = classUnderTest.hasBindings(electionEventId, ballotBoxIds);

		/* Verification */
		Mockito.verify(mockBallotBoxRepository).findById("a");

		assertNotNull(hasBindingsData);
		assertEquals(1, hasBindingsData.getErrors().size());
		assertEquals(false, hasBindingsData.getHasBindings());
		assertEquals("BallotBox", hasBindingsData.getErrors().get(0).getResource());
		assertEquals("id", hasBindingsData.getErrors().get(0).getField());
		assertEquals("a", hasBindingsData.getErrors().get(0).getValue());
		assertEquals("system.invalid.election.event.id.for.ballotBox", hasBindingsData.getErrors().get(0).getCode());
		assertEquals("Ballot box is from different election event.", hasBindingsData.getErrors().get(0).getMessage());
	}

}
