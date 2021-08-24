/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.binding.service.impl;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import ch.post.it.evoting.backoffice.election.information.binding.service.BindingsResolverService;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.model.repository.AdministrationAuthorityRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotBoxRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ContestRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ContestsBallotsRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectoralAuthorityRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.VotingCardSetRepository;

/**
 * The Class BindingsResolverServiceImplTest.
 */
public class BindingsResolverServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final BindingsResolverService classUnderTest = new BindingsResolverServiceImpl();

	/**
	 * The mock ballot box repository.
	 */
	@Mock
	private BallotBoxRepository mockBallotBoxRepository;

	/**
	 * The mock electoral authority repository.
	 */
	@Mock
	private ElectoralAuthorityRepository mockElectoralAuthorityRepository;

	/**
	 * The mock administration authority repository.
	 */
	@Mock
	private AdministrationAuthorityRepository mockAdministrationAuthorityRepository;

	/**
	 * The mock ballot repository.
	 */
	@Mock
	private BallotRepository mockBallotRepository;

	/**
	 * The mock contest repository.
	 */
	@Mock
	private ContestRepository mockContestRepository;

	/**
	 * The mock contests ballots repository.
	 */
	@Mock
	private ContestsBallotsRepository mockContestsBallotsRepository;

	/**
	 * The mock voting card set repository.
	 */
	@Mock
	private VotingCardSetRepository mockVotingCardSetRepository;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test has the election event bindings with ballots.
	 */
	@Test
	public void testHasTheElectionEventBindingsWithBallots() {

		/* Expectations */
		Mockito.when(mockBallotRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(3l);

		/* Execution */
		boolean has = classUnderTest.hasTheElectionEventBindings("a");

		/* Verifications */
		Mockito.verify(mockBallotRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockBallotBoxRepository, Mockito.never()).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockVotingCardSetRepository, Mockito.never()).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockContestRepository, Mockito.never()).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockElectoralAuthorityRepository, Mockito.never()).countByElectionEvent(Mockito.any(ElectionEvent.class));

		assertTrue(has);
	}

	/**
	 * Test has the election event bindings no ballots with ballot boxes.
	 */
	@Test
	public void testHasTheElectionEventBindingsNoBallotsWithBallotBoxes() {

		/* Expectations */
		Mockito.when(mockBallotRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(0l);
		Mockito.when(mockBallotBoxRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(5l);

		/* Execution */
		boolean has = classUnderTest.hasTheElectionEventBindings("a");

		/* Verifications */
		Mockito.verify(mockBallotRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockBallotBoxRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockVotingCardSetRepository, Mockito.never()).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockContestRepository, Mockito.never()).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockElectoralAuthorityRepository, Mockito.never()).countByElectionEvent(Mockito.any(ElectionEvent.class));

		assertTrue(has);
	}

	/**
	 * Test has the election event bindings no ballots no ballot boxes.
	 */
	@Test
	public void testHasTheElectionEventBindingsNoBallotsNoBallotBoxes() {

		/* Expectations */
		Mockito.when(mockBallotRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(0l);
		Mockito.when(mockBallotBoxRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(0l);

		/* Execution */
		boolean has = classUnderTest.hasTheElectionEventBindings("a");

		/* Verifications */
		Mockito.verify(mockBallotRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockBallotBoxRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockVotingCardSetRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockContestRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockElectoralAuthorityRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));

		assertFalse(has);
	}

	/**
	 * Test has the election event bindings no ballots no ballot boxes with voting card sets.
	 */
	@Test
	public void testHasTheElectionEventBindingsNoBallotsNoBallotBoxesWithVotingCardSets() {

		/* Expectations */
		Mockito.when(mockBallotRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(0l);
		Mockito.when(mockBallotBoxRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(0l);
		Mockito.when(mockVotingCardSetRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(1l);

		/* Execution */
		boolean has = classUnderTest.hasTheElectionEventBindings("a");

		/* Verifications */
		Mockito.verify(mockBallotRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockBallotBoxRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockBallotBoxRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockVotingCardSetRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockContestRepository, Mockito.never()).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockElectoralAuthorityRepository, Mockito.never()).countByElectionEvent(Mockito.any(ElectionEvent.class));

		assertTrue(has);
	}

	/**
	 * Test has the election event bindings no ballots no ballot boxes no voting card sets.
	 */
	@Test
	public void testHasTheElectionEventBindingsNoBallotsNoBallotBoxesNoVotingCardSets() {

		/* Expectations */
		Mockito.when(mockBallotRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(0l);
		Mockito.when(mockBallotBoxRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(0l);
		Mockito.when(mockVotingCardSetRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(0l);

		/* Execution */
		boolean has = classUnderTest.hasTheElectionEventBindings("a");

		/* Verifications */
		Mockito.verify(mockBallotRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockBallotBoxRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockBallotBoxRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockVotingCardSetRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockContestRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockElectoralAuthorityRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));

		assertFalse(has);
	}

	/**
	 * Test has the election event bindings no ballots no ballot boxes no voting card sets with
	 * contests.
	 */
	@Test
	public void testHasTheElectionEventBindingsNoBallotsNoBallotBoxesNoVotingCardSetsWithContests() {

		/* Expectations */
		Mockito.when(mockBallotRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(0l);
		Mockito.when(mockBallotBoxRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(0l);
		Mockito.when(mockVotingCardSetRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(0l);
		Mockito.when(mockContestRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(5l);

		/* Execution */
		boolean has = classUnderTest.hasTheElectionEventBindings("a");

		/* Verifications */
		Mockito.verify(mockBallotRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockBallotBoxRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockBallotBoxRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockVotingCardSetRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockContestRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockElectoralAuthorityRepository, Mockito.never()).countByElectionEvent(Mockito.any(ElectionEvent.class));

		assertTrue(has);
	}

	/**
	 * Test has the election event bindings no ballots no ballot boxes no voting card sets no
	 * contests.
	 */
	@Test
	public void testHasTheElectionEventBindingsNoBallotsNoBallotBoxesNoVotingCardSetsNoContests() {

		/* Expectations */
		Mockito.when(mockBallotRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(0l);
		Mockito.when(mockBallotBoxRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(0l);
		Mockito.when(mockVotingCardSetRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(0l);
		Mockito.when(mockContestRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(0l);

		/* Execution */
		boolean has = classUnderTest.hasTheElectionEventBindings("a");

		/* Verifications */
		Mockito.verify(mockBallotRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockBallotBoxRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockBallotBoxRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockVotingCardSetRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockContestRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockElectoralAuthorityRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));

		assertFalse(has);
	}

	/**
	 * Test has the election event bindings no ballots no ballot boxes no voting card sets no contests
	 * with electoral authorities.
	 */
	@Test
	public void testHasTheElectionEventBindingsNoBallotsNoBallotBoxesNoVotingCardSetsNoContestsWithElectoralAuthorities() {

		/* Expectations */
		Mockito.when(mockBallotRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(0l);
		Mockito.when(mockBallotBoxRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(0l);
		Mockito.when(mockVotingCardSetRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(0l);
		Mockito.when(mockContestRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(0l);
		Mockito.when(mockElectoralAuthorityRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(5l);

		/* Execution */
		boolean has = classUnderTest.hasTheElectionEventBindings("a");

		/* Verifications */
		Mockito.verify(mockBallotRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockBallotBoxRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockBallotBoxRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockVotingCardSetRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockContestRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockElectoralAuthorityRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));

		assertTrue(has);
	}

	/**
	 * Test has the election event bindings no ballots no ballot boxes no voting card sets no contests
	 * no electoral authorities.
	 */
	@Test
	public void testHasTheElectionEventBindingsNoBallotsNoBallotBoxesNoVotingCardSetsNoContestsNoElectoralAuthorities() {

		/* Expectations */
		Mockito.when(mockBallotRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(0l);
		Mockito.when(mockBallotBoxRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(0l);
		Mockito.when(mockVotingCardSetRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(0l);
		Mockito.when(mockContestRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(0l);
		Mockito.when(mockElectoralAuthorityRepository.countByElectionEvent(Mockito.any(ElectionEvent.class))).thenReturn(0l);

		/* Execution */
		boolean has = classUnderTest.hasTheElectionEventBindings("a");

		/* Verifications */
		Mockito.verify(mockBallotRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockBallotBoxRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockBallotBoxRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockVotingCardSetRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockContestRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));
		Mockito.verify(mockElectoralAuthorityRepository).countByElectionEvent(Mockito.any(ElectionEvent.class));

		assertFalse(has);
	}

	/**
	 * Test has the ballot bindings with ballot boxes.
	 */
	@Test
	public void testHasTheBallotBindingsWithBallotBoxes() {

		/* Preparation */
		Ballot ballot = new Ballot();

		BallotBox ballotBox = new BallotBox();
		ballot.getBallotBoxes().add(ballotBox);

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne("a")).thenReturn(ballot);

		/* Execution */
		boolean has = classUnderTest.hasTheBallotBindings("a");

		/* Verifications */
		Mockito.verify(mockBallotRepository).findOne("a");
		Mockito.verify(mockContestsBallotsRepository, Mockito.never()).countByPrimaryKeyBallot(ballot);

		assertTrue(has);
	}

	/**
	 * Test has the ballot bindings no ballot boxes with contests.
	 */
	@Test
	public void testHasTheBallotBindingsNoBallotBoxesWithContests() {

		/* Preparation */
		Ballot ballot = new Ballot();

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne("a")).thenReturn(ballot);
		Mockito.when(mockContestsBallotsRepository.countByPrimaryKeyBallot(ballot)).thenReturn(5l);

		/* Execution */
		boolean has = classUnderTest.hasTheBallotBindings("a");

		/* Verifications */
		Mockito.verify(mockBallotRepository, Mockito.times(2)).findOne("a");
		Mockito.verify(mockContestsBallotsRepository).countByPrimaryKeyBallot(ballot);

		assertTrue(has);
	}

	/**
	 * Test has the ballot box bindings no voting card sets.
	 */
	@Test
	public void testHasTheBallotBoxBindingsNoVotingCardSets() {

		/* Preparation */
		BallotBox ballotBox = new BallotBox();

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne("a")).thenReturn(ballotBox);

		/* Execution */
		boolean has = classUnderTest.hasTheBallotBoxBindings("a");

		/* Verifications */
		Mockito.verify(mockBallotBoxRepository).findOne("a");

		assertFalse(has);
	}

	/**
	 * Test has the ballot box bindings with voting card sets.
	 */
	@Test
	public void testHasTheBallotBoxBindingsWithVotingCardSets() {

		/* Preparation */
		BallotBox ballotBox = new BallotBox();

		VotingCardSet votingCardSet = new VotingCardSet();
		ballotBox.getVotingCardSets().add(votingCardSet);

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne("a")).thenReturn(ballotBox);

		/* Execution */
		boolean has = classUnderTest.hasTheBallotBoxBindings("a");

		/* Verifications */
		Mockito.verify(mockBallotBoxRepository).findOne("a");

		assertTrue(has);
	}

	/**
	 * Test has the ballot bindings no ballot boxes no contests.
	 */
	@Test
	public void testHasTheBallotBindingsNoBallotBoxesNoContests() {

		/* Preparation */
		Ballot ballot = new Ballot();

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne("a")).thenReturn(ballot);
		Mockito.when(mockContestsBallotsRepository.countByPrimaryKeyBallot(ballot)).thenReturn(0l);

		/* Execution */
		boolean has = classUnderTest.hasTheBallotBindings("a");

		/* Verifications */
		Mockito.verify(mockBallotRepository, Mockito.times(2)).findOne("a");
		Mockito.verify(mockContestsBallotsRepository).countByPrimaryKeyBallot(ballot);

		assertFalse(has);
	}

	/**
	 * Test has the contest event bindings with ballots.
	 */
	@Test
	public void testHasTheContestEventBindingsWithBallots() {

		/* Preparation */
		Contest contest = new Contest();

		/* Expectations */
		Mockito.when(mockContestRepository.findOne("a")).thenReturn(contest);
		Mockito.when(mockContestsBallotsRepository.countByPrimaryKeyContest(contest)).thenReturn(5l);

		/* Execution */
		boolean has = classUnderTest.hasTheContestBindings("a");

		/* Verifications */
		Mockito.verify(mockContestRepository).findOne("a");
		Mockito.verify(mockContestsBallotsRepository).countByPrimaryKeyContest(contest);

		assertTrue(has);
	}

	/**
	 * Test has the electoral authority event bindings no ballot boxes.
	 */
	@Test
	public void testHasTheElectoralAuthorityEventBindingsNoBallotBoxes() {

		/* Preparation */
		ElectoralAuthority electoralAuthority = new ElectoralAuthority();

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findOne("a")).thenReturn(electoralAuthority);

		/* Execution */
		boolean has = classUnderTest.hasTheElectoralAuthorityBindings("a");

		/* Verifications */
		Mockito.verify(mockElectoralAuthorityRepository).findOne("a");

		assertFalse(has);
	}

	/**
	 * Test has the electoral authority event bindings with ballot boxes.
	 */
	@Test
	public void testHasTheElectoralAuthorityEventBindingsWithBallotBoxes() {

		/* Preparation */
		ElectoralAuthority electoralAuthority = new ElectoralAuthority();

		BallotBox ballotBox = new BallotBox();
		electoralAuthority.getBallotBoxes().add(ballotBox);

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findOne("a")).thenReturn(electoralAuthority);

		/* Execution */
		boolean has = classUnderTest.hasTheElectoralAuthorityBindings("a");

		/* Verifications */
		Mockito.verify(mockElectoralAuthorityRepository).findOne("a");

		assertTrue(has);
	}

	/**
	 * Checks for the administration authority bindings no election events.
	 */
	@Test
	public void hasTheAdministrationAuthorityBindingsNoElectionEvents() {

		/* Preparation */
		AdministrationAuthority administrationAuthority = new AdministrationAuthority();

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRepository.findOne("a")).thenReturn(administrationAuthority);

		/* Execution */
		boolean has = classUnderTest.hasTheAdministrationAuthorityBindings("a");

		/* Verifications */
		Mockito.verify(mockAdministrationAuthorityRepository).findOne("a");

		assertFalse(has);
	}

	/**
	 * Checks for the administration authority bindings with election events.
	 */
	@Test
	public void hasTheAdministrationAuthorityBindingsWithElectionEvents() {

		/* Preparation */
		AdministrationAuthority administrationAuthority = new AdministrationAuthority();

		ElectionEvent electionEvent = new ElectionEvent();
		administrationAuthority.getElectionEvents().add(electionEvent);

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRepository.findOne("a")).thenReturn(administrationAuthority);

		/* Execution */
		boolean has = classUnderTest.hasTheAdministrationAuthorityBindings("a");

		/* Verifications */
		Mockito.verify(mockAdministrationAuthorityRepository).findOne("a");

		assertTrue(has);
	}
}
