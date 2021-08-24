/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.model.repository;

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

import ch.post.it.evoting.configuration.model.entity.User;

/**
 * The Class UserRepositoryTest.
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = { "classpath:spring/test-config.xml" })
@TestExecutionListeners({ DependencyInjectionTestExecutionListener.class, DirtiesContextTestExecutionListener.class,
		TransactionalTestExecutionListener.class, DbUnitTestExecutionListener.class })
public class UserRepositoryTest {

	/**
	 * The _user repository.
	 */
	@Autowired
	private UserRepository _userRepository;

	/**
	 * Test store new expense for user.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/UserRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/UserRepositoryTest/initial_data.xml", type = DatabaseOperation.DELETE)
	public void testStoreNewExpenseForUser() {

		User user = _userRepository.findByUsernameIgnoreCase("admin");
		assertNotNull(user);
		assertEquals(user.getFirstName(), "admin");
	}

	/**
	 * Test find disabled users.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/UserRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/UserRepositoryTest/initial_data.xml", type = DatabaseOperation.DELETE)
	public void testFindDisabledUsers() {
		List<User> users = _userRepository.findDisabledUsers();
		assertNotNull(users);
		assertEquals(users.size(), 1);
		assertEquals(users.get(0).getFirstName(), "Firstname1");
	}

	/**
	 * Test list users
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/UserRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/UserRepositoryTest/initial_data.xml", type = DatabaseOperation.DELETE)
	public void testListUsersWithPagination() {
		List<User> users = _userRepository.findAll(1, 1, null, null);

		assertNotNull(users);
		assertEquals(users.size(), 1);
		assertEquals(users.get(0).getFirstName(), "Firstname1");
	}

}
