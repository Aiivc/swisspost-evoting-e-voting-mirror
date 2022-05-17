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
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;

/**
 * The Class ElectionEventRepositoryTest.
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = { "classpath:spring/test-config.xml" })
@TestExecutionListeners({ DependencyInjectionTestExecutionListener.class, DirtiesContextTestExecutionListener.class,
		TransactionalTestExecutionListener.class, DbUnitTestExecutionListener.class })
public class ElectionEventRepositoryTest {

	/**
	 * The class under test.
	 */
	@Autowired
	private ElectionEventRepository classUnderTest;

	/**
	 * Test store new expense for user.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/ElectionEventRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/ElectionEventRepositoryTest/initial_data.xml", type = DatabaseOperation.DELETE)
	public void testStoreNewElectionEvent() {

		ElectionEvent electionEvent = classUnderTest.findById("51").orElseThrow(IllegalStateException::new);
		assertNotNull(electionEvent);
		assertEquals(electionEvent.getTitle(), "New Event 51");
	}

	/**
	 * Test update election event.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/ElectionEventRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/ElectionEventRepositoryTest/after_update1.xml", type = DatabaseOperation.DELETE)
	public void testUpdateElectionEvent() {

		ElectionEvent electionEvent = classUnderTest.findById("51").orElseThrow(IllegalStateException::new);
		assertNotNull(electionEvent);
		assertEquals(electionEvent.getTitle(), "New Event 51");

		electionEvent.setTitle("Updated Event 51");
		classUnderTest.save(electionEvent);

		electionEvent = classUnderTest.findById("51").orElseThrow(IllegalStateException::new);
		assertEquals(electionEvent.getTitle(), "Updated Event 51");
	}

	/**
	 * Test find by tenant.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/ElectionEventRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/ElectionEventRepositoryTest/after_update1.xml", type = DatabaseOperation.DELETE)
	public void testFindByTenant() {

		Tenant tenant = new Tenant();
		tenant.setId("100");

		List<ElectionEvent> electionEvents = classUnderTest.findByTenant(tenant);

		assertEquals(electionEvents.size(), 2);
		assertEquals(electionEvents.get(0).getTitle(), "New Event 51");
		assertEquals(electionEvents.get(1).getTitle(), "New Event 52");
		assertEquals(electionEvents.get(0).getTenant().getName(), "Canton 1");
	}

	/**
	 * Test find election event ids.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/ElectionEventRepositoryTest/find_elections_event_ids.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/ElectionEventRepositoryTest/find_elections_event_ids.xml", type = DatabaseOperation.DELETE)
	public void testFindElectionEventIds() {

		/* Prepare data */
		List<String> electionEventIds = classUnderTest.findElectionEventIds();

		assertNotNull(electionEventIds);
		assertEquals(5, electionEventIds.size());
		assertEquals("1", electionEventIds.get(0));
		assertEquals("2", electionEventIds.get(1));
		assertEquals("3", electionEventIds.get(2));
		assertEquals("4", electionEventIds.get(3));
		assertEquals("5", electionEventIds.get(4));
	}

}
