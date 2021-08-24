/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.votingCardSet.service.impl;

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

import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventCountersService;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventCountersRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.VotingCardSetRepository;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetRemoveService;

/**
 * The Class VotingCardSetRemoveServiceImplTest.
 */
public class VotingCardSetRemoveServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final VotingCardSetRemoveService classUnderTest = new VotingCardSetRemoveServiceImpl();

	/**
	 * The mock election event repository.
	 */
	@Mock
	private ElectionEventRepository mockElectionEventRepository;

	/**
	 * The mock election event counters service.
	 */
	@Mock
	private ElectionEventCountersService mockElectionEventCountersService;

	/**
	 * The mock voting card set repository.
	 */
	@Mock
	private VotingCardSetRepository mockVotingCardSetRepository;

	/**
	 * The mock election event counters repository.
	 */
	@Mock
	private ElectionEventCountersRepository mockElectionEventCountersRepository;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test delete voting card sets happy path.
	 */
	@Test
	public void testDeleteVotingCardSetsHappyPath() {

		/* Preparation */
		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		List<String> votingCardSetsToDelete = new ArrayList<String>();
		votingCardSetsToDelete.add("a");

		ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setId("x");

		VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId("100");
		votingCardSet.setElectionEvent(electionEvent);
		votingCardSet.setStatus(Status.NEW);

		/* Expectations */
		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);

		Mockito.when(mockVotingCardSetRepository.findOne("a")).thenReturn(votingCardSet);

		/* Execution */
		RemoveEntitiesResponse removeEntitiesResponse = classUnderTest.deleteVotingCardSets(electionEventId, votingCardSetsToDelete);

		/* Verification */
		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);

		Mockito.verify(mockVotingCardSetRepository, Mockito.times(2)).findOne("a");

		Mockito.verify(mockVotingCardSetRepository).delete("a");

		Mockito.verify(mockElectionEventCountersService).updateCount(electionEventCounters, votingCardSet);

		assertNotNull(removeEntitiesResponse.getErrors());
		assertEquals(0, removeEntitiesResponse.getErrors().size());

	}

	/**
	 * Test delete voting card sets locked.
	 */
	@Test
	public void testDeleteVotingCardSetsLocked() {

		/* Preparation */
		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		List<String> votingCardSetsToDelete = new ArrayList<String>();
		votingCardSetsToDelete.add("a");

		ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setId("x");

		VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId("100");
		votingCardSet.setElectionEvent(electionEvent);
		votingCardSet.setStatus(Status.LOCKED);

		/* Expectations */
		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);

		Mockito.when(mockVotingCardSetRepository.findOne("a")).thenReturn(votingCardSet);

		/* Execution */
		RemoveEntitiesResponse removeEntitiesResponse = classUnderTest.deleteVotingCardSets(electionEventId, votingCardSetsToDelete);

		/* Verification */
		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);

		Mockito.verify(mockVotingCardSetRepository, Mockito.times(2)).findOne("a");

		Mockito.verify(mockVotingCardSetRepository, Mockito.never()).delete("a");

		assertNotNull(removeEntitiesResponse.getErrors());
		assertEquals(0, removeEntitiesResponse.getErrors().size());

	}

	/**
	 * Test delete voting card sets not found.
	 */
	@Test
	public void testDeleteVotingCardSetsNotFound() {

		/* Preparation */
		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		List<String> votingCardSetsToDelete = new ArrayList<String>();
		votingCardSetsToDelete.add("a");

		ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setId("x");

		VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId("100");
		votingCardSet.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);

		Mockito.when(mockVotingCardSetRepository.findOne("a")).thenReturn(null);

		/* Execution */
		RemoveEntitiesResponse removeEntitiesResponse = classUnderTest.deleteVotingCardSets(electionEventId, votingCardSetsToDelete);

		/* Verification */
		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);

		Mockito.verify(mockVotingCardSetRepository, Mockito.times(2)).findOne("a");
		Mockito.verify(mockVotingCardSetRepository, Mockito.never()).delete("a");

		assertNotNull(removeEntitiesResponse.getErrors());
		assertEquals(0, removeEntitiesResponse.getErrors().size());
	}

	/**
	 * Test delete voting card sets election event ids not equal.
	 */
	@Test
	public void testDeleteVotingCardSetsElectionEventIdsNotEqual() {

		/* Preparation */
		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("2");

		List<String> votingCardSetsToDelete = new ArrayList<String>();
		votingCardSetsToDelete.add("a");

		ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setId("x");

		VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId("100");
		votingCardSet.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);

		Mockito.when(mockVotingCardSetRepository.findOne("a")).thenReturn(votingCardSet);

		/* Execution */
		RemoveEntitiesResponse removeEntitiesResponse = classUnderTest.deleteVotingCardSets(electionEventId, votingCardSetsToDelete);

		/* Verification */
		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);

		Mockito.verify(mockVotingCardSetRepository).findOne("a");
		Mockito.verify(mockVotingCardSetRepository, Mockito.never()).delete("a");

		assertNotNull(removeEntitiesResponse.getErrors());
		assertEquals(1, removeEntitiesResponse.getErrors().size());
		assertEquals("VotingCardSet", removeEntitiesResponse.getErrors().get(0).getResource());
		assertEquals("id", removeEntitiesResponse.getErrors().get(0).getField());
		assertEquals("a", removeEntitiesResponse.getErrors().get(0).getValue());
		assertEquals("system.invalid.election.event.id.for.votingCardSet", removeEntitiesResponse.getErrors().get(0).getCode());
		assertEquals("Voting card set is from different election event.", removeEntitiesResponse.getErrors().get(0).getMessage());
	}
}
