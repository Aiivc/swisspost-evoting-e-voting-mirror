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

import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBoxType;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;

/**
 * The Class BallotBoxRepositoryTest.
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = { "classpath:spring/test-config.xml" })
@TestExecutionListeners({ DependencyInjectionTestExecutionListener.class, DirtiesContextTestExecutionListener.class,
		TransactionalTestExecutionListener.class, DbUnitTestExecutionListener.class })
public class BallotBoxRepositoryTest {

	/**
	 * The class under test.
	 */
	@Autowired
	private BallotBoxRepository classUnderTest;

	/**
	 * Gets the ballot boxes.
	 *
	 * @return the ballot boxes
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/BallotBoxRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/BallotBoxRepositoryTest/initial_data.xml", type = DatabaseOperation.DELETE)
	public void getBallotBoxes() {

		/* Prepare data */
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("51");
		electionEvent.setGracePeriod(5555);

		final PageRequest pageRequest = new PageRequest(0, 10, buildSortBy("title", "ASC"));

		final Page<BallotBox> ballotBoxes = classUnderTest.findByElectionEvent(electionEvent, pageRequest);
		assertNotNull(ballotBoxes);
		assertEquals(6, ballotBoxes.getContent().size());
		assertEquals("BAL Box 1", ballotBoxes.getContent().get(0).getAlias());
		assertEquals("desc 1", ballotBoxes.getContent().get(0).getDescription());
		assertEquals("New Ballot Box 1", ballotBoxes.getContent().get(0).getTitle());
		assertEquals(6, ballotBoxes.getTotalElements());
		assertEquals(1, ballotBoxes.getTotalPages());
		assertEquals(0, ballotBoxes.getNumber());
		assertEquals(10, ballotBoxes.getSize());
	}

	/**
	 * Gets the ballot boxes by election event, by status and by type (type Regular)
	 *
	 * @return the ballot boxes
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/BallotBoxRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/BallotBoxRepositoryTest/initial_data.xml", type = DatabaseOperation.DELETE)
	public void getBallotBoxesByElectionEventByStatusByTypeRegular() {

		/* Prepare data */
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("51");
		electionEvent.setGracePeriod(5555);

		final PageRequest pageRequest = new PageRequest(0, 10, buildSortBy("title", "ASC"));

		final Page<BallotBox> ballotBoxes = classUnderTest
				.findByElectionEventByStatusByType(electionEvent.getId(), Status.NEW, BallotBoxType.REGULAR, pageRequest);
		assertNotNull(ballotBoxes);
		assertEquals(4, ballotBoxes.getContent().size());
		assertEquals("BAL Box 1", ballotBoxes.getContent().get(0).getAlias());
		assertEquals("desc 1", ballotBoxes.getContent().get(0).getDescription());
		assertEquals("New Ballot Box 1", ballotBoxes.getContent().get(0).getTitle());
		assertEquals(4, ballotBoxes.getTotalElements());
		assertEquals(1, ballotBoxes.getTotalPages());
		assertEquals(0, ballotBoxes.getNumber());
		assertEquals(10, ballotBoxes.getSize());
	}

	/**
	 * Gets the ballot boxes by election event, by status and by type (type Test)
	 *
	 * @return the ballot boxes
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/BallotBoxRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/BallotBoxRepositoryTest/initial_data.xml", type = DatabaseOperation.DELETE)
	public void getBallotBoxesByElectionEventByStatusByTypeTest() {

		/* Prepare data */
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("51");
		electionEvent.setGracePeriod(5555);

		final PageRequest pageRequest = new PageRequest(0, 10, buildSortBy("title", "ASC"));

		final Page<BallotBox> ballotBoxes = classUnderTest
				.findByElectionEventByStatusByType(electionEvent.getId(), Status.NEW, BallotBoxType.TEST, pageRequest);
		assertNotNull(ballotBoxes);
		assertEquals(1, ballotBoxes.getContent().size());
		assertEquals("BAL Box 6", ballotBoxes.getContent().get(0).getAlias());
		assertEquals("desc 6", ballotBoxes.getContent().get(0).getDescription());
		assertEquals("New Ballot Box 6", ballotBoxes.getContent().get(0).getTitle());
		assertEquals(1, ballotBoxes.getTotalElements());
		assertEquals(1, ballotBoxes.getTotalPages());
		assertEquals(0, ballotBoxes.getNumber());
		assertEquals(10, ballotBoxes.getSize());
	}

	/**
	 * Gets the ballot boxes by election event, by status and by type (status Locked)
	 *
	 * @return the ballot boxes
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/BallotBoxRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/BallotBoxRepositoryTest/initial_data.xml", type = DatabaseOperation.DELETE)
	public void getBallotBoxesByElectionEventByStatusLockedByType() {

		/* Prepare data */
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("51");
		electionEvent.setGracePeriod(5555);

		final PageRequest pageRequest = new PageRequest(0, 10, buildSortBy("title", "ASC"));

		final Page<BallotBox> ballotBoxes = classUnderTest
				.findByElectionEventByStatusByType(electionEvent.getId(), Status.LOCKED, BallotBoxType.REGULAR, pageRequest);
		assertNotNull(ballotBoxes);
		assertEquals(1, ballotBoxes.getContent().size());
		assertEquals("BAL Box 5", ballotBoxes.getContent().get(0).getAlias());
		assertEquals("desc 5", ballotBoxes.getContent().get(0).getDescription());
		assertEquals("New Ballot Box 5", ballotBoxes.getContent().get(0).getTitle());
		assertEquals(1, ballotBoxes.getTotalElements());
		assertEquals(1, ballotBoxes.getTotalPages());
		assertEquals(0, ballotBoxes.getNumber());
		assertEquals(10, ballotBoxes.getSize());
	}

	/**
	 * Test find not bound to ballot ballot boxes.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/BallotBoxRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/BallotBoxRepositoryTest/initial_data.xml", type = DatabaseOperation.DELETE)
	public void testFindNotBoundToBallotBallotBoxesWithBallotBoxUnbound() {

		/* Prepare data */
		final String electionEventId = "51";
		final String ballotId = "2";

		final List<String> excludedBallotBoxIds = new ArrayList<String>();
		/* Ballot boxes 2 and 3 are already bound in the DB to ballot 2. */
		excludedBallotBoxIds.add("2");
		excludedBallotBoxIds.add("3");

		final PageRequest pageRequest = new PageRequest(0, 10, buildSortBy("title", "asc"));

		final Page<BallotBox> ballotBoxes = classUnderTest.findNotBoundToBallotBallotBoxes(electionEventId, ballotId, excludedBallotBoxIds, pageRequest);

		assertNotNull(ballotBoxes);
		assertEquals(3, ballotBoxes.getContent().size());
		assertEquals("New Ballot Box 4", ballotBoxes.getContent().get(0).getTitle());
		assertEquals("New Ballot Box 5", ballotBoxes.getContent().get(1).getTitle());
		assertEquals("New Ballot Box 6", ballotBoxes.getContent().get(2).getTitle());
	}

	/**
	 * Test find not bound to ballot ballot boxes with ballot box unbound but not saved.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/BallotBoxRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/BallotBoxRepositoryTest/initial_data.xml", type = DatabaseOperation.DELETE)
	public void testFindNotBoundToBallotBallotBoxesWithBallotBoxUnboundButNotSaved() {

		/* Prepare data */
		final String electionEventId = "51";
		final String ballotId = "2";

		final List<String> excludedBallotBoxIds = new ArrayList<String>();
		/* Ballot boxes 2 and 3 are already bound in the DB to ballot 2. */
		excludedBallotBoxIds.add("2");
		excludedBallotBoxIds.add("3");
		/*
		 * Suppose that ballot box 4 is bound to ballot 2 in the list but not in the DB (so its
		 * ballot_id is still null)
		 */
		excludedBallotBoxIds.add("4");

		final PageRequest pageRequest = new PageRequest(0, 10, buildSortBy("title", "asc"));

		final Page<BallotBox> ballotBoxes = classUnderTest.findNotBoundToBallotBallotBoxes(electionEventId, ballotId, excludedBallotBoxIds, pageRequest);

		assertNotNull(ballotBoxes);
		assertEquals(2, ballotBoxes.getContent().size());
		assertEquals("New Ballot Box 5", ballotBoxes.getContent().get(0).getTitle());
		assertEquals("New Ballot Box 6", ballotBoxes.getContent().get(1).getTitle());
	}

	/**
	 * Test find not bound to electoral authority ballot boxes with ballot box unbound.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/BallotBoxRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/BallotBoxRepositoryTest/initial_data.xml", type = DatabaseOperation.DELETE)
	public void testFindNotBoundToElectoralAuthorityBallotBoxesWithBallotBoxUnbound() {

		/* Prepare data */
		final String electionEventId = "51";
		final String electoralAuthorityId = "2";

		final List<String> excludedBallotBoxIds = new ArrayList<String>();
		/* Ballot boxes 1, 4 and 5 are already bound in the DB to electoral authorities. */
		excludedBallotBoxIds.add("1");
		excludedBallotBoxIds.add("4");
		excludedBallotBoxIds.add("5");

		final PageRequest pageRequest = new PageRequest(0, 10, buildSortBy("title", "asc"));

		final Page<BallotBox> ballotBoxes = classUnderTest
				.findNotBoundToElectoralAuthorityBallotBoxes(electionEventId, electoralAuthorityId, excludedBallotBoxIds, pageRequest);

		assertNotNull(ballotBoxes);
		assertEquals(3, ballotBoxes.getContent().size());
		assertEquals("New Ballot Box 2", ballotBoxes.getContent().get(0).getTitle());
		assertEquals("New Ballot Box 3", ballotBoxes.getContent().get(1).getTitle());
		assertEquals("New Ballot Box 6", ballotBoxes.getContent().get(2).getTitle());
	}

	/**
	 * Test find not bound to electoral authority ballot boxes with ballot box unbound but not saved.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/BallotBoxRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/BallotBoxRepositoryTest/initial_data.xml", type = DatabaseOperation.DELETE)
	public void testFindNotBoundToElectoralAuthorityBallotBoxesWithBallotBoxUnboundButNotSaved() {

		/* Prepare data */
		final String electionEventId = "51";
		final String electoralAuthorityId = "2";

		final List<String> excludedBallotBoxIds = new ArrayList<String>();
		/* Ballot boxes 1, 4 and 5 are already bound in the DB to electoral authorities. */
		excludedBallotBoxIds.add("1");
		excludedBallotBoxIds.add("4");
		excludedBallotBoxIds.add("5");
		/*
		 * Suppose that ballot box 2 is bound to an electoral authority in the list but not in the DB
		 * (so its electoralAuthorityId is still null)
		 */
		excludedBallotBoxIds.add("2");

		final PageRequest pageRequest = new PageRequest(0, 10, buildSortBy("title", "asc"));

		final Page<BallotBox> ballotBoxes = classUnderTest
				.findNotBoundToElectoralAuthorityBallotBoxes(electionEventId, electoralAuthorityId, excludedBallotBoxIds, pageRequest);

		assertNotNull(ballotBoxes);
		assertEquals(2, ballotBoxes.getContent().size());
		assertEquals("New Ballot Box 3", ballotBoxes.getContent().get(0).getTitle());
		assertEquals("New Ballot Box 6", ballotBoxes.getContent().get(1).getTitle());
	}

	/**
	 * Test find by election event.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/BallotBoxRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/BallotBoxRepositoryTest/initial_data.xml", type = DatabaseOperation.DELETE)
	public void testFindByElectionEvent() {
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("51");

		final List<BallotBox> ballotboxes = classUnderTest.findByElectionEvent(electionEvent);

		assertEquals(ballotboxes.size(), 6);
		assertEquals(ballotboxes.get(0).getTitle(), "New Ballot Box 1");
		assertEquals(ballotboxes.get(1).getTitle(), "New Ballot Box 2");
		assertEquals(ballotboxes.get(2).getTitle(), "New Ballot Box 3");
		assertEquals(ballotboxes.get(3).getTitle(), "New Ballot Box 4");
		assertEquals(ballotboxes.get(4).getTitle(), "New Ballot Box 5");
		assertEquals(ballotboxes.get(5).getTitle(), "New Ballot Box 6");
		assertEquals(ballotboxes.get(0).getElectionEvent().getTitle(), "New Event 51");
	}

	/**
	 * Test find ballot box ids for election event.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/BallotBoxRepositoryTest/find_ballot_box_ids_for_election_event.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/BallotBoxRepositoryTest/find_ballot_box_ids_for_election_event.xml", type = DatabaseOperation.DELETE)
	public void testFindBallotBoxIdsForElectionEvent() {

		/* Prepare data */
		final String electionEventId = "51";

		final List<String> ballotBoxIds = classUnderTest.findBallotBoxIdsForElectionEvent(electionEventId);

		assertNotNull(ballotBoxIds);
		assertEquals(4, ballotBoxIds.size());
		assertEquals("1", ballotBoxIds.get(0));
		assertEquals("2", ballotBoxIds.get(1));
		assertEquals("3", ballotBoxIds.get(2));
		assertEquals("5", ballotBoxIds.get(3));
	}

	/**
	 * Test find ballot boxes bound to ballots bound to some contest.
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
	 * "classpath:db_test_datasets/BallotBoxRepositoryTest/find_ballotBoxes_bound_to_ballots_bound_to_some_contest.xml",
	 * type = DatabaseOperation.INSERT)
	 *
	 * @DatabaseTearDown(value =
	 * "classpath:db_test_datasets/BallotBoxRepositoryTest/find_ballotBoxes_bound_to_ballots_bound_to_some_contest.xml",
	 * type = DatabaseOperation.DELETE) public void
	 * testFindBallotBoxesBoundToBallotsBoundToSomeContest() { Prepare data ElectionEvent
	 * electionEvent = new ElectionEvent(); String electionEventId = "51";
	 * electionEvent.setId(electionEventId);
	 *
	 * List<BallotBox> ballotBoxes = classUnderTest
	 * .findBallotBoxesBoundToBallotsBoundToSomeContest(electionEventId);
	 *
	 * assertNotNull(ballotBoxes); assertEquals(3, ballotBoxes.size());
	 * assertEquals("New Ballot Box 2", ballotBoxes.get(0).getTitle());
	 * assertEquals("New Ballot Box 1", ballotBoxes.get(1).getTitle());
	 * assertEquals("New Ballot Box 3", ballotBoxes.get(2).getTitle()); }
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
