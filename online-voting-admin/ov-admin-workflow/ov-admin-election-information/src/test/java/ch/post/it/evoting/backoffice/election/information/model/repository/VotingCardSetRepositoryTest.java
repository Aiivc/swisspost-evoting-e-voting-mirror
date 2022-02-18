/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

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

import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;

/**
 * The Class VotingCardSetRepositoryTest.
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = { "classpath:spring/test-config.xml" })
@TestExecutionListeners({ DependencyInjectionTestExecutionListener.class, DirtiesContextTestExecutionListener.class,
		TransactionalTestExecutionListener.class, DbUnitTestExecutionListener.class })
public class VotingCardSetRepositoryTest {

	/**
	 * The class under test.
	 */
	@Autowired
	private VotingCardSetRepository classUnderTest;

	/**
	 * Test get voting card sets.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/VotingCardSetRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/VotingCardSetRepositoryTest/initial_data.xml", type = DatabaseOperation.DELETE)
	public void testGetVotingCardSets() {
		/* Prepare data */
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("51");

		final PageRequest pageRequest = new PageRequest(0, 10, buildSortBy("title", "ASC"));

		final Page<VotingCardSet> votingCardSets = classUnderTest.findByElectionEvent(electionEvent, pageRequest);
		assertNotNull(votingCardSets);
		assertEquals(6, votingCardSets.getContent().size());
		assertEquals("Vot Card Set 1", votingCardSets.getContent().get(0).getAlias());
		assertEquals("desc 1", votingCardSets.getContent().get(0).getDescription());
		assertEquals("New Voting Card Set 1", votingCardSets.getContent().get(0).getTitle());
		assertEquals(6, votingCardSets.getTotalElements());
		assertEquals(1, votingCardSets.getTotalPages());
		assertEquals(0, votingCardSets.getNumber());
		assertEquals(10, votingCardSets.getSize());
	}

	/**
	 * Test find by election event.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/VotingCardSetRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/VotingCardSetRepositoryTest/initial_data.xml", type = DatabaseOperation.DELETE)
	public void testFindByElectionEvent() {
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("51");

		final List<VotingCardSet> votingCardSets = classUnderTest.findByElectionEvent(electionEvent);

		assertEquals(votingCardSets.size(), 6);
		assertEquals(votingCardSets.get(0).getTitle(), "New Voting Card Set 1");
		assertEquals(votingCardSets.get(1).getTitle(), "New Voting Card Set 2");
		assertEquals(votingCardSets.get(2).getTitle(), "New Voting Card Set 3");
		assertEquals(votingCardSets.get(3).getTitle(), "New Voting Card Set 4");
		assertEquals(votingCardSets.get(4).getTitle(), "New Voting Card Set 5");
		assertEquals(votingCardSets.get(5).getTitle(), "New Voting Card Set 6");
		assertEquals(votingCardSets.get(0).getElectionEvent().getTitle(), "New Event 51");
	}

	/**
	 * Test find voting card set ids for election event.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/VotingCardSetRepositoryTest/find_votingCardSet_ids_for_election_event.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/VotingCardSetRepositoryTest/find_votingCardSet_ids_for_election_event.xml", type = DatabaseOperation.DELETE)
	public void testFindVotingCardSetIdsForElectionEvent() {

		/* Prepare data */
		final String electionEventId = "51";

		final List<String> votingCardSetIds = classUnderTest.findVotingCardSetIdsForElectionEvent(electionEventId);

		assertNotNull(votingCardSetIds);
		assertEquals(4, votingCardSetIds.size());
		assertEquals("1", votingCardSetIds.get(0));
		assertEquals("2", votingCardSetIds.get(1));
		assertEquals("3", votingCardSetIds.get(2));
		assertEquals("5", votingCardSetIds.get(3));
	}

	/**
	 * Test find voting card sets bound to ballot boxes bound to ballots bound to some contest.
	 */
	/*
	 * @Test
	 *
	 * @Transactional
	 *
	 * @DatabaseSetup(value =
	 * "classpath:db_test_datasets/VotingCardSetRepositoryTest/find_votingCardSets_bound_to_ballotBoxes_bound_to_ballots_bound_to_some_contest.xml",
	 * type = DatabaseOperation.INSERT)
	 *
	 * @DatabaseTearDown(value =
	 * "classpath:db_test_datasets/VotingCardSetRepositoryTest/find_votingCardSets_bound_to_ballotBoxes_bound_to_ballots_bound_to_some_contest.xml",
	 * type = DatabaseOperation.DELETE) public void
	 * testFindVotingCardSetsBoundToBallotBoxesBoundToBallotsBoundToSomeContest() { Prepare data
	 * ElectionEvent electionEvent = new ElectionEvent(); String electionEventId = "51";
	 * electionEvent.setId(electionEventId);
	 *
	 * List<VotingCardSet> votingCardSets = classUnderTest
	 * .findVotingCardSetsBoundToBallotBoxesBoundToBallotsBoundToSomeContest(electionEventId);
	 *
	 * assertNotNull(votingCardSets); assertEquals(3, votingCardSets.size());
	 * assertEquals("New Voting Card Set 6", votingCardSets.get(0) .getTitle());
	 * assertEquals("New Voting Card Set 1", votingCardSets.get(1) .getTitle());
	 * assertEquals("New Voting Card Set 3", votingCardSets.get(2) .getTitle()); }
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
