/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.domain.Sort.Order;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.context.support.DependencyInjectionTestExecutionListener;
import org.springframework.test.context.support.DirtiesContextTestExecutionListener;
import org.springframework.test.context.transaction.TransactionalTestExecutionListener;
import org.springframework.transaction.annotation.Transactional;

import com.github.springtestdbunit.DbUnitTestExecutionListener;
import com.github.springtestdbunit.annotation.DatabaseOperation;
import com.github.springtestdbunit.annotation.DatabaseSetup;
import com.github.springtestdbunit.annotation.DatabaseTearDown;

import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;

/**
 * The Class BallotRepositoryTest.
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = { "classpath:spring/test-config.xml" })
@TestExecutionListeners({ DependencyInjectionTestExecutionListener.class, DirtiesContextTestExecutionListener.class,
		TransactionalTestExecutionListener.class, DbUnitTestExecutionListener.class })
public class BallotRepositoryTest {

	/**
	 * The class under test.
	 */
	@Autowired
	private BallotRepository classUnderTest;

	/**
	 * Gets the ballots.
	 *
	 * @return the ballots
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/BallotRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/BallotRepositoryTest/initial_data.xml", type = DatabaseOperation.DELETE)
	public void getBallots() {

		/* Prepare data */
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("51");

		final PageRequest pageRequest = new PageRequest(0, 10, buildSortBy("title", "ASC"));

		final Page<Ballot> ballots = classUnderTest.findByElectionEvent(electionEvent, pageRequest);
		assertNotNull(ballots);
		assertEquals(3, ballots.getContent().size());
		assertEquals("BAL 51", ballots.getContent().get(0).getAlias());
		assertEquals("desss 51", ballots.getContent().get(0).getDescription());
		assertEquals("New Ballot 51", ballots.getContent().get(0).getTitle());
		assertEquals(3, ballots.getTotalElements());
		assertEquals(1, ballots.getTotalPages());
		assertEquals(0, ballots.getNumber());
		assertEquals(10, ballots.getSize());
	}

	/**
	 * Test get not bound to contest ballots.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/BallotRepositoryTest/get_not_bound_to_contest_ballots.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/BallotRepositoryTest/get_not_bound_to_contest_ballots.xml", type = DatabaseOperation.DELETE)
	public void testGetNotBoundToContestBallots() {

		/* Prepare data */
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("51");
		electionEvent.setGracePeriod(5555);
		final String electionEventId = electionEvent.getId();

		final List<String> excludedBallotIds = new ArrayList<String>();
		excludedBallotIds.add("5");
		excludedBallotIds.add("6");
		excludedBallotIds.add("7");
		excludedBallotIds.add("8");

		final PageRequest pageRequest = new PageRequest(0, 10, buildSortBy("title", "asc"));

		final Page<Ballot> ballots = classUnderTest.findUnlockedNotBoundToContestBallots(electionEventId, excludedBallotIds, pageRequest);

		assertNotNull(ballots);
		assertEquals(4, ballots.getContent().size());
		assertEquals("New Ballot 1", ballots.getContent().get(0).getTitle());
		assertEquals("New Ballot 2", ballots.getContent().get(1).getTitle());
		assertEquals("New Ballot 3", ballots.getContent().get(2).getTitle());
		assertEquals("New Ballot 4", ballots.getContent().get(3).getTitle());
	}

	/**
	 * Test find by election event.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/BallotRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/BallotRepositoryTest/initial_data.xml", type = DatabaseOperation.DELETE)
	public void testFindByElectionEvent() {

		/* Prepare data */
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("51");

		final List<Ballot> ballots = classUnderTest.findByElectionEvent(electionEvent);

		assertNotNull(ballots);
		assertEquals(3, ballots.size());
		assertEquals("New Ballot 51", ballots.get(0).getTitle());
		assertEquals("New Ballot 52", ballots.get(1).getTitle());
		assertEquals("New Ballot 53", ballots.get(2).getTitle());
	}

	/**
	 * Test find ballot ids for election event.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/BallotRepositoryTest/find_ballot_ids_for_election_event.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/BallotRepositoryTest/find_ballot_ids_for_election_event.xml", type = DatabaseOperation.DELETE)
	public void testFindBallotIdsForElectionEvent() {

		/* Prepare data */
		final String electionEventId = "51";

		final List<String> ballotIds = classUnderTest.findBallotIdsForElectionEvent(electionEventId);

		assertNotNull(ballotIds);
		assertEquals(4, ballotIds.size());
		assertEquals("1", ballotIds.get(0));
		assertEquals("2", ballotIds.get(1));
		assertEquals("3", ballotIds.get(2));
		assertEquals("5", ballotIds.get(3));
	}

	/**
	 * Test find bound to some contest ballots.
	 *
	 * @param field the field
	 * @param direction the direction
	 * @return the sort
	 */
	/*
	 * @Test
	 *
	 * @Transactional
	 *
	 * @DatabaseSetup(value =
	 * "classpath:db_test_datasets/BallotRepositoryTest/find_bound_to_some_contest_ballots.xml" , type
	 * = DatabaseOperation.INSERT)
	 *
	 * @DatabaseTearDown(value =
	 * "classpath:db_test_datasets/BallotRepositoryTest/find_bound_to_some_contest_ballots.xml" , type
	 * = DatabaseOperation.DELETE) public void testFindBoundToContestBallots() { Prepare data
	 * ElectionEvent electionEvent = new ElectionEvent(); String electionEventId = "51";
	 * electionEvent.setId(electionEventId); List<Ballot> ballots =
	 * classUnderTest.findBoundToSomeContestBallots(electionEventId); assertNotNull(ballots);
	 * assertEquals(5, ballots.size()); assertEquals("New Ballot 1", ballots.get(0).getTitle());
	 * assertEquals("New Ballot 5", ballots.get(1).getTitle()); assertEquals("New Ballot 2",
	 * ballots.get(2).getTitle()); assertEquals("New Ballot 3", ballots.get(3).getTitle());
	 * assertEquals("New Ballot 4", ballots.get(4).getTitle()); }
	 */

	/**
	 * Builds the sort by.
	 *
	 * @param field     the field
	 * @param direction the direction
	 * @return the sort
	 */
	private Sort buildSortBy(final String field, final String direction) {
		final Order order = new Order(Direction.fromString("ASC"), "title").ignoreCase();
		final Sort sortingDirections = new Sort(order);
		return sortingDirections;
	}
}
