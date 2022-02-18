/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.binding.service.impl;

import static org.hamcrest.CoreMatchers.hasItems;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.beans.HasPropertyWithValue.hasProperty;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Set;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.domain.Sort.Order;

import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotPage;
import ch.post.it.evoting.backoffice.election.information.binding.service.exception.ContestsBallotsBindingException;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.ContestPage;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestsBallots;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ContestRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ContestsBallotsRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;

/**
 * The Class BallotServiceImplTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(BallotsAndContestsBindingServiceImpl.class)
public class BallotsAndContestsBindingServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final BallotsAndContestsBindingServiceImpl classUnderTest = new BallotsAndContestsBindingServiceImpl();
	/**
	 * The ballots.
	 */
	private final List<Ballot> ballots = new ArrayList<Ballot>();
	/**
	 * The contests.
	 */
	private final List<Contest> contests = new ArrayList<Contest>();
	/**
	 * The contest.
	 */
	private final Contest contest = new Contest();
	/**
	 * The mock ballot repository.
	 */
	@Mock
	private BallotRepository mockBallotRepository;
	/**
	 * The mock election event repository.
	 */
	@Mock
	private ElectionEventRepository mockElectionEventRepository;
	/**
	 * The mock contest repository.
	 */
	@Mock
	private ContestRepository mockContestRepository;
	/**
	 * The mocked contests ballots repository.
	 */
	@Mock
	private ContestsBallotsRepository mockedContestsBallotsRepository;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
		prepareBallots();
		prepareContests();
	}

	/**
	 * Test get not bound ballots for contest happy path.
	 */
	@SuppressWarnings("unchecked")
	@Test
	public void testGetNotBoundBallotsForContestHappyPath() {

		/* Preparation */
		int pageNumber = 0;
		int pageSize = 5;
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		List<Order> orders = new ArrayList<Order>();
		orders.add(new Order(Direction.ASC, orderFieldNames[0]).ignoreCase());
		orders.add(new Order(Direction.ASC, "id").ignoreCase());

		Sort sort = new Sort(orders);
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize, sort);
		Page<Ballot> page = new PageImpl<Ballot>(ballots, pageRequest, 2);

		String electionEventId = "51";
		List<String> excludedBallotIds = new ArrayList<String>();

		/* Expectations */
		Mockito.when(mockBallotRepository.findUnlockedBallots(electionEventId, pageRequest)).thenReturn(page);

		/* Execution */
		BallotPage result = classUnderTest
				.getNotBoundBallotsForContest(electionEventId, excludedBallotIds, pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(2, result.getTotalElements());
		assertEquals(5, result.getSize());
		assertEquals(2, result.getBallots().size());
		assertEquals(1, result.getTotalPages());
		assertEquals(2, result.getNumberOfElements());
		assertThat(result.getBallots(), hasItems(hasProperty("id", is("1"))));
	}

	/**
	 * Test get not bound ballots for contest null page.
	 */
	@Test
	public void testGetNotBoundBallotsForContestNullPage() {

		/* Preparation */
		int pageNumber = 0;
		int pageSize = 5;
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		Sort sort = new Sort(new Order(Direction.ASC, orderFieldNames[0]).ignoreCase());
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize, sort);

		String electionEventId = "51";
		List<String> excludedBallotIds = new ArrayList<String>();

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(null);

		Mockito.when(mockBallotRepository.findByElectionEvent(electionEvent, pageRequest)).thenReturn(null);

		/* Execution */
		BallotPage result = classUnderTest
				.getNotBoundBallotsForContest(electionEventId, excludedBallotIds, pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getBallots().size());
	}

	/**
	 * Test get not bound contests for ballot happy path.
	 */
	@SuppressWarnings("unchecked")
	@Test
	public void testGetNotBoundContestsForBallotHappyPath() {

		/* Preparation */
		int pageNumber = 0;
		int pageSize = 5;
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		List<Order> orders = new ArrayList<Order>();
		orders.add(new Order(Direction.ASC, orderFieldNames[0]).ignoreCase());
		orders.add(new Order(Direction.ASC, "id").ignoreCase());

		Sort sort = new Sort(orders);
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize, sort);
		Page<Contest> page = new PageImpl<Contest>(contests, pageRequest, 2);

		String electionEventId = "51";
		List<String> excludedContestIds = new ArrayList<String>();

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(electionEvent);

		Mockito.when(mockContestRepository.findByElectionEvent(electionEvent, pageRequest)).thenReturn(page);

		/* Execution */
		ContestPage result = classUnderTest
				.getNotBoundContestsForBallot(electionEventId, excludedContestIds, pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(2, result.getTotalElements());
		assertEquals(5, result.getSize());
		assertEquals(2, result.getContests().size());
		assertEquals(1, result.getTotalPages());
		assertEquals(2, result.getNumberOfElements());
		assertThat(result.getContests(), hasItems(hasProperty("id", is("1"))));
	}

	/**
	 * Test get not bound ballots for contest null page.
	 */
	@Test
	public void testGetNotBoundContestsForBallotNullPage() {

		/* Preparation */
		int pageNumber = 0;
		int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		Sort sort = new Sort(new Order(Direction.ASC, orderFieldNames[0]).ignoreCase());
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize, sort);

		String electionEventId = "51";
		List<String> excludedContestIds = new ArrayList<String>();

		/* Expectations */
		Mockito.when(mockContestRepository

				.findNotBoundToBallotContests(electionEventId, excludedContestIds, pageRequest)).thenReturn(null);

		/* Execution */
		ContestPage result = classUnderTest
				.getNotBoundContestsForBallot(electionEventId, excludedContestIds, pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getContests().size());
	}

	/**
	 * Test unbind ballot contests happy path1.
	 */
	@Test
	public void testUnbindBallotContestsHappyPath1() {
		/* Preparation */
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		String ballotId = "1";
		Ballot ballot = new Ballot();
		ballot.setId("1");

		Contest contest1 = new Contest();
		contest1.setId("1");
		contest1.setAlias("Alias");
		contest1.setCreated(new Date());
		contest1.setLastModified(new Date());
		contest1.setDescription("Descr");
		contest1.setStatus(Status.NEW);
		contest1.setTitle("Title");
		contest1.setElectionEvent(electionEvent);

		Contest contest2 = new Contest();
		contest2.setId("2");
		contest2.setAlias("Alias");
		contest2.setCreated(new Date());
		contest2.setLastModified(new Date());
		contest2.setDescription("Descr");
		contest2.setStatus(Status.NEW);
		contest2.setTitle("Title");
		contest2.setElectionEvent(electionEvent);

		ContestsBallots contestsBallots1 = new ContestsBallots();
		contestsBallots1.getPrimaryKey().setBallot(ballot);
		contestsBallots1.getPrimaryKey().setContest(contest1);

		ContestsBallots contestsBallots2 = new ContestsBallots();
		contestsBallots2.getPrimaryKey().setBallot(ballot);
		contestsBallots2.getPrimaryKey().setContest(contest2);

		ballot.getContestsBallots().add(contestsBallots1);
		ballot.getContestsBallots().add(contestsBallots2);

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne(ballotId)).thenReturn(ballot);

		Mockito.when(mockBallotRepository.saveAndFlush(ballot)).thenReturn(ballot);

		/* Execution */
		classUnderTest.unbindAllContestsFromBallot(ballotId);

		/* Verification */
		Mockito.verify(mockBallotRepository).findOne(ballotId);

		Mockito.verify(mockedContestsBallotsRepository).delete(ballot.getContestsBallots());

		Mockito.verify(mockBallotRepository).saveAndFlush(ballot);
	}

	/**
	 * Test unbind ballot contests not found ballot.
	 */
	@Test(expected = ContestsBallotsBindingException.class)
	public void testUnbindBallotContestsNotFoundBallot() {
		/* Preparation */
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		String ballotId = "1";

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne(ballotId)).thenReturn(null);

		/* Execution */
		classUnderTest.unbindAllContestsFromBallot(ballotId);

		/* Verification */
		Mockito.verify(mockBallotRepository).findOne(ballotId);
	}

	/**
	 * Test unbind ballot contests empty contests ballots.
	 */
	@Test
	public void testUnbindBallotContestsEmptyContestsBallots() {
		/* Preparation */
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		String ballotId = "1";
		Ballot ballot = new Ballot();
		ballot.setId("1");

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne(ballotId)).thenReturn(ballot);

		/* Execution */
		classUnderTest.unbindAllContestsFromBallot(ballotId);

		/* Verification */
		Mockito.verify(mockBallotRepository).findOne(ballotId);
	}

	/**
	 * Test bind contests ballots happy path1.
	 */
	@Test
	public void testBindContestsBallotsHappyPath1() {

		/* Preparation */
		List<String> ballotIds = new ArrayList<String>();
		ballotIds.add("1");
		ballotIds.add("2");

		Ballot ballot1 = new Ballot();
		ballot1.setId("1");
		Ballot ballot2 = new Ballot();
		ballot2.setId("2");

		Contest contest1 = new Contest();
		contest1.setId("1");

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne(Mockito.anyString())).thenReturn(ballot1).thenReturn(ballot2);

		/* Execution */
		classUnderTest.bindBallotsToContest(contest, ballotIds);

		/* Verification */
		Mockito.verify(mockBallotRepository, Mockito.times(2)).findOne(Mockito.anyString());

	}

	/**
	 * Test bind ballot contests happy path1.
	 */
	@Test
	public void testBindBallotContestsHappyPath1() {

		/* Preparation */
		List<String> contestIds = new ArrayList<String>();
		contestIds.add("1");
		contestIds.add("2");

		Contest contest1 = new Contest();
		contest1.setId("1");
		Contest contest2 = new Contest();
		contest2.setId("2");

		String ballotId = "1";
		Ballot ballot1 = new Ballot();
		ballot1.setId("1");

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne(Mockito.anyString())).thenReturn(ballot1);

		Mockito.when(mockContestRepository.findOne(Mockito.anyString())).thenReturn(contest1).thenReturn(contest2);

		/* Execution */
		Set<ContestsBallots> bindedCbs = classUnderTest.bindContestsToBallot(ballotId, contestIds);

		/* Verification */
		Mockito.verify(mockBallotRepository, Mockito.times(1)).findOne(Mockito.anyString());

		Mockito.verify(mockContestRepository, Mockito.times(2)).findOne(Mockito.anyString());

		assertNotNull(bindedCbs);
		assertEquals(2, bindedCbs.size());

		for (ContestsBallots cb : bindedCbs) {

			String contestId = cb.getPrimaryKey().getContest().getId();

			if (contestId.equals(contest1.getId())) {
				assertEquals(new Integer(0), cb.getContestOrder());
			} else if (contestId.equals(contest2.getId())) {
				assertEquals(new Integer(1), cb.getContestOrder());
			}
		}
	}

	/**
	 * Test bind ballot contests no ballot found.
	 */
	@Test(expected = ContestsBallotsBindingException.class)
	public void testBindBallotContestsNoBallotFound() {

		/* Preparation */
		List<String> contestIds = new ArrayList<String>();
		contestIds.add("1");
		contestIds.add("2");

		Contest contest1 = new Contest();
		contest1.setId("1");
		Contest contest2 = new Contest();
		contest2.setId("2");

		String ballotId = "1";
		Ballot ballot1 = new Ballot();
		ballot1.setId("1");

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne(Mockito.anyString())).thenReturn(null);

		/* Execution */
		classUnderTest.bindContestsToBallot(ballotId, contestIds);

		/* Verification */
		Mockito.verify(mockBallotRepository, Mockito.times(1)).findOne(Mockito.anyString());
	}

	/**
	 * Test bind ballot contests no contest found.
	 */
	@Test(expected = ContestsBallotsBindingException.class)
	public void testBindBallotContestsNoContestFound() {

		/* Preparation */
		List<String> contestIds = new ArrayList<String>();
		contestIds.add("1");
		contestIds.add("2");

		Contest contest1 = new Contest();
		contest1.setId("1");
		Contest contest2 = new Contest();
		contest2.setId("2");

		String ballotId = "1";
		Ballot ballot1 = new Ballot();
		ballot1.setId("1");

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne(Mockito.anyString())).thenReturn(ballot1);

		Mockito.when(mockContestRepository.findOne(Mockito.anyString())).thenReturn(null);

		/* Execution */
		classUnderTest.bindContestsToBallot(ballotId, contestIds);

		/* Verification */
		Mockito.verify(mockBallotRepository, Mockito.times(1)).findOne(Mockito.anyString());

		Mockito.verify(mockContestRepository, Mockito.times(2)).findOne(Mockito.anyString());
	}

	/**
	 * Prepare ballots.
	 */
	private void prepareBallots() {
		Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1);

		Ballot b1 = new Ballot();
		b1.setId("1");

		Ballot b2 = new Ballot();
		b2.setId("2");

		ballots.add(b1);
		ballots.add(b2);
	}

	/**
	 * Prepare contests.
	 */
	private void prepareContests() {
		Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1);

		Contest c1 = new Contest();
		c1.setId("1");

		Contest c2 = new Contest();
		c2.setId("2");

		contests.add(c1);
		contests.add(c2);
	}
}
