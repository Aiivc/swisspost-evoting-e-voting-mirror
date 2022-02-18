/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.repository;

import static org.junit.Assert.assertEquals;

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
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventTranslation;

/**
 * The Class ElectionEventTranslationRepositoryTest.
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = { "classpath:spring/test-config.xml" })
@TestExecutionListeners({ DependencyInjectionTestExecutionListener.class, DirtiesContextTestExecutionListener.class,
		TransactionalTestExecutionListener.class, DbUnitTestExecutionListener.class })
public class ElectionEventTranslationRepositoryTest {

	/**
	 * The class under test.
	 */
	@Autowired
	ElectionEventTranslationRepository classUnderTest;

	/**
	 * Test find by election event.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/ElectionEventTranslationRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/ElectionEventTranslationRepositoryTest/initial_data.xml", type = DatabaseOperation.DELETE)
	public void testFindByElectionEvent() {

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("51");

		assertEquals(4, classUnderTest.findByElectionEvent(electionEvent).size());
	}

	/**
	 * Test find by election event and locale ignore case.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/ElectionEventTranslationRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/ElectionEventTranslationRepositoryTest/initial_data.xml", type = DatabaseOperation.DELETE)
	public void testFindByElectionEventAndLocaleIgnoreCase() {

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("51");

		assertEquals(2, classUnderTest.findByElectionEventAndLocaleIgnoreCase(electionEvent, "en-us").size());
	}

	/**
	 * Test find by key and locale ignore case.
	 *
	 * @throws Exception the exception
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/ElectionEventTranslationRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/ElectionEventTranslationRepositoryTest/initial_data.xml", type = DatabaseOperation.DELETE)
	public void testFindByKeyAndLocaleIgnoreCase() throws Exception {

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("52");

		assertEquals("title 52 to en-US",
				classUnderTest.findByElectionEventAndKeyAndLocaleIgnoreCase(electionEvent, "election.event.title", "en-us").getText());
	}

	/**
	 * Test save translation.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/ElectionEventTranslationRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/ElectionEventTranslationRepositoryTest/testSaveTranslation_after.xml", type = DatabaseOperation.DELETE)
	public void testSaveTranslation() {

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("52");

		final ElectionEventTranslation ElectionEventTranslation = new ElectionEventTranslation();
		ElectionEventTranslation.setId("7");
		ElectionEventTranslation.setElectionEvent(electionEvent);
		ElectionEventTranslation.setKey("election.event.title");
		ElectionEventTranslation.setLocale("el-GR");
		ElectionEventTranslation.setText("Στα ελληνικά");

		classUnderTest.save(ElectionEventTranslation);

		assertEquals(3, classUnderTest.findByElectionEvent(electionEvent).size());

		final List<ElectionEventTranslation> saved = classUnderTest.findByElectionEventAndLocaleIgnoreCase(electionEvent, "el-GR");

		assertEquals(1, saved.size());

	}
}
