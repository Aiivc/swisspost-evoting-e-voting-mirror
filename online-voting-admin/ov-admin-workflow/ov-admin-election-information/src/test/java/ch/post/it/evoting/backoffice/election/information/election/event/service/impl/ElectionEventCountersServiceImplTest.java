/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.event.service.impl;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

import java.util.Calendar;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotBoxRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ContestRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventCountersRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectoralAuthorityRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.VotingCardSetRepository;

/**
 * The Class ElectionEventCountersServiceImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class ElectionEventCountersServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private ElectionEventCountersServiceImpl classUnderTest;

	/**
	 * The mock contest repository.
	 */
	@Mock
	private ContestRepository mockContestRepository;

	/**
	 * The mock ballot repository.
	 */
	@Mock
	private BallotRepository mockBallotRepository;

	/**
	 * The mock ballot box repository.
	 */
	@Mock
	private BallotBoxRepository mockBallotBoxRepository;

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
	 * The mock electoral authority repository.
	 */
	@Mock
	private ElectoralAuthorityRepository mockElectoralAuthorityRepository;

	/**
	 * The election event.
	 */
	private ElectionEvent electionEvent;

	/**
	 * The election event counters.
	 */
	private ElectionEventCounters electionEventCounters;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		final Calendar date = Calendar.getInstance();
		date.set(2015, Calendar.JANUARY, 1);

		electionEvent = new ElectionEvent();
		electionEvent.setId("1");
		electionEvent.setAlias("Alias1");
		electionEvent.setStatus(Status.NEW);
		electionEvent.setDescription("dec1");
		electionEvent.setTitle("Title 1");

		electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

	}

	/**
	 * Test initialize.
	 */
	@Test
	public void testInitialize() {

		// Execution
		final ElectionEventCounters electionEventCounters = classUnderTest.initialize(electionEvent);

		// Verifications
		final ElectionEvent ee = electionEventCounters.getElectionEvent();
		assertEquals("1", ee.getId());
		assertEquals("Alias1", ee.getAlias());
		assertEquals(Status.NEW, ee.getStatus());
		assertEquals("dec1", ee.getDescription());
		assertEquals("Title 1", ee.getTitle());
	}

	/**
	 * Test update count votation.
	 */
	@Test
	public void testUpdateCountContest() {

		// Preparation
		final Contest contest = new Contest();
		contest.setElectionEvent(electionEvent);

		final long newContestCount = 1l;

		// Expectations
		when(mockContestRepository.countByElectionEvent(electionEvent)).thenReturn(newContestCount);

		// Execution
		classUnderTest.updateCount(electionEventCounters, contest);

		// Verifications
		assertEquals(newContestCount, electionEventCounters.getContestsCount());
		assertEquals("1", electionEventCounters.getElectionEvent().getId());
	}

	/**
	 * Test update count ballot.
	 */
	@Test
	public void testUpdateCountBallot() {

		// Preparation
		final Ballot ballot = new Ballot();
		ballot.setElectionEvent(electionEvent);

		final long newBallotCount = 1l;

		// Expectations
		when(mockBallotRepository.countByElectionEvent(electionEvent)).thenReturn(newBallotCount);

		// Execution
		classUnderTest.updateCount(electionEventCounters, ballot);

		// Verifications
		assertEquals(newBallotCount, electionEventCounters.getBallotsCount());
		assertEquals("1", electionEventCounters.getElectionEvent().getId());
	}

	/**
	 * Test update count ballot box.
	 */
	@Test
	public void testUpdateCountBallotBox() {

		// Preparation
		final BallotBox ballotBox = new BallotBox();
		ballotBox.setElectionEvent(electionEvent);

		final long newBallotBoxCount = 1l;

		// Expectations
		when(mockBallotBoxRepository.countByElectionEvent(electionEvent)).thenReturn(newBallotBoxCount);

		// Execution
		classUnderTest.updateCount(electionEventCounters, ballotBox);

		// Verifications
		assertEquals(newBallotBoxCount, electionEventCounters.getBallotBoxesCount());
		assertEquals("1", electionEventCounters.getElectionEvent().getId());
	}

	/**
	 * Test update count voting card set.
	 */
	@Test
	public void testUpdateCountVotingCardSet() {

		// Preparation
		final VotingCardSet votingsCardSet = new VotingCardSet();
		votingsCardSet.setElectionEvent(electionEvent);

		final long newBallotBoxCount = 1l;

		// Expectations
		when(mockVotingCardSetRepository.countByElectionEvent(electionEvent)).thenReturn(newBallotBoxCount);

		// Execution
		classUnderTest.updateCount(electionEventCounters, votingsCardSet);

		// Verifications
		assertEquals(newBallotBoxCount, electionEventCounters.getVotingCardSetsCount());
		assertEquals("1", electionEventCounters.getElectionEvent().getId());
	}

	/**
	 * Test update count electoral authority.
	 */
	@Test
	public void testUpdateCountElectoralAuthority() {

		// Preparation
		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		electoralAuthority.setElectionEvent(electionEvent);

		final long newElectoralAuthorityCount = 1l;

		// Expectations
		when(mockElectoralAuthorityRepository.countByElectionEvent(electionEvent)).thenReturn(newElectoralAuthorityCount);

		// Execution
		classUnderTest.updateCount(electionEventCounters, electoralAuthority);

		// Verifications
		assertEquals(newElectoralAuthorityCount, electionEventCounters.getElectionAuthoritiesCount());
		assertEquals("1", electionEventCounters.getElectionEvent().getId());
	}
}
