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
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;

/**
 * The Class ElectoralAuthorityRepositoryTest.
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = { "classpath:spring/test-config.xml" })
@TestExecutionListeners({ DependencyInjectionTestExecutionListener.class, DirtiesContextTestExecutionListener.class,
		TransactionalTestExecutionListener.class, DbUnitTestExecutionListener.class })
public class ElectoralAuthorityRepositoryTest {

	@Autowired
	private ElectoralAuthorityRepository classUnderTest;

	/**
	 * Gets the electoral authorities.
	 *
	 * @return the electoral authorities
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/ElectoralAuthorityRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/ElectoralAuthorityRepositoryTest/initial_data.xml", type = DatabaseOperation.DELETE)
	public void getElectoralAuthorities() {
		/* Prepare data */
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("51");

		final PageRequest pageRequest = new PageRequest(0, 10, buildSortBy("title", "ASC"));

		final Page<ElectoralAuthority> electoralAuthoritiess = classUnderTest.findByElectionEvent(electionEvent, pageRequest);
		assertNotNull(electoralAuthoritiess);
		assertEquals(3, electoralAuthoritiess.getContent().size());
		assertEquals("ElectAuth 51", electoralAuthoritiess.getContent().get(0).getAlias());
		assertEquals("desc 51", electoralAuthoritiess.getContent().get(0).getDescription());
		assertEquals("New Electoral Authority 51", electoralAuthoritiess.getContent().get(0).getTitle());
		assertEquals(3, electoralAuthoritiess.getTotalElements());
		assertEquals(1, electoralAuthoritiess.getTotalPages());
		assertEquals(0, electoralAuthoritiess.getNumber());
		assertEquals(10, electoralAuthoritiess.getSize());
	}

	/**
	 * Test find by election event.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/ElectoralAuthorityRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/ElectoralAuthorityRepositoryTest/initial_data.xml", type = DatabaseOperation.DELETE)
	public void testFindByElectionEvent() {
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("51");

		final List<ElectoralAuthority> electoralAuthorities = classUnderTest.findByElectionEvent(electionEvent);

		assertEquals(electoralAuthorities.size(), 3);
		assertEquals(electoralAuthorities.get(0).getTitle(), "New Electoral Authority 51");
		assertEquals(electoralAuthorities.get(1).getTitle(), "New Electoral Authority 52");
		assertEquals(electoralAuthorities.get(2).getTitle(), "New Electoral Authority 53");
		assertEquals(electoralAuthorities.get(0).getElectionEvent().getTitle(), "New Event 51");
	}

	/**
	 * Test find electoral authority ids for election event.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/ElectoralAuthorityRepositoryTest/find_electoral_authority_ids_for_election_event.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/ElectoralAuthorityRepositoryTest/find_electoral_authority_ids_for_election_event.xml", type = DatabaseOperation.DELETE)
	public void testFindElectoralAuthorityIdsForElectionEvent() {

		/* Prepare data */
		final String electionEventId = "51";

		final List<String> electoralAuthorityIds = classUnderTest.findElectoralAuthorityIdsForElectionEvent(electionEventId);

		assertNotNull(electoralAuthorityIds);
		assertEquals(4, electoralAuthorityIds.size());
		assertEquals("1", electoralAuthorityIds.get(0));
		assertEquals("2", electoralAuthorityIds.get(1));
		assertEquals("3", electoralAuthorityIds.get(2));
		assertEquals("5", electoralAuthorityIds.get(3));
	}

	/**
	 * Test find electoral authorities that have ballot boxes bound to them and to ballots bound to
	 * some contest.
	 */
	/*
	 * @Test
	 *
	 * @Transactional
	 *
	 * @DatabaseSetup(value =
	 * "classpath:db_test_datasets/ElectoralAuthorityRepositoryTest/find_electoralAuthorities_that_have_ballotBoxes_bound_to_them_and_to_ballots_bound_to_some_contest.xml",
	 * type = DatabaseOperation.INSERT)
	 *
	 * @DatabaseTearDown(value =
	 * "classpath:db_test_datasets/ElectoralAuthorityRepositoryTest/find_electoralAuthorities_that_have_ballotBoxes_bound_to_them_and_to_ballots_bound_to_some_contest.xml",
	 * type = DatabaseOperation.DELETE) public void
	 * testFindElectoralAuthoritiesThatHaveBallotBoxesBoundToThemAndToBallotsBoundToSomeContest() {
	 * Prepare data ElectionEvent electionEvent = new ElectionEvent(); String electionEventId = "51";
	 * electionEvent.setId(electionEventId);
	 *
	 * List<ElectoralAuthority> electoralAuthorities = classUnderTest
	 * .findElectoralAuthoritiesThatHaveBallotBoxesBoundToThemAndToBallotsBoundToSomeContest(
	 * electionEventId);
	 *
	 * assertNotNull(electoralAuthorities); assertEquals(2, electoralAuthorities.size());
	 * assertEquals("New Electoral Authority 51", electoralAuthorities .get(0).getTitle());
	 * assertEquals("New Electoral Authority 53", electoralAuthorities .get(1).getTitle()); }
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
