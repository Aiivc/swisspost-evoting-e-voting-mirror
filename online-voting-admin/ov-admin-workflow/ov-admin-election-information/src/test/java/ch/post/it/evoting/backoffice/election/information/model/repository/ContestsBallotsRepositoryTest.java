/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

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

import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;

/**
 * The Class ContestsBallotsRepositoryTest.
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = { "classpath:spring/test-config.xml" })
@TestExecutionListeners({ DependencyInjectionTestExecutionListener.class, DirtiesContextTestExecutionListener.class,
		TransactionalTestExecutionListener.class, DbUnitTestExecutionListener.class })
public class ContestsBallotsRepositoryTest {

	/**
	 * The class under test.
	 */
	@Autowired
	private ContestsBallotsRepository classUnderTest;

	/**
	 * Test count by primary key ballot.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/ContestsBallotsRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/ContestsBallotsRepositoryTest/initial_data.xml", type = DatabaseOperation.DELETE)
	public void testCountByPrimaryKeyBallot() {

		// Preparation
		final Ballot ballot = new Ballot();
		ballot.setId("b1");

		// Execution
		final long count = classUnderTest.countByPrimaryKeyBallot(ballot);

		// Verifications
		assertNotNull(count);
		assertEquals(3, count);
	}

	/**
	 * Test count by primary key contest.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/ContestsBallotsRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/ContestsBallotsRepositoryTest/initial_data.xml", type = DatabaseOperation.DELETE)
	public void testCountByPrimaryKeyContest() {

		// Preparation
		final Contest contest = new Contest();
		contest.setId("c1");

		// Execution
		final long count = classUnderTest.countByPrimaryKeyContest(contest);

		// Verifications
		assertNotNull(count);
		assertEquals(2, count);
	}

}
