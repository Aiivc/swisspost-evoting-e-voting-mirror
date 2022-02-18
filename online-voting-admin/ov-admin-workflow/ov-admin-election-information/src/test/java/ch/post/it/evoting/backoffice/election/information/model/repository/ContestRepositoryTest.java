/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.repository;

import static java.util.Collections.singleton;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.lessThan;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.hamcrest.Matchers;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.internal.util.collections.Sets;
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

import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.AttributeData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ExtraDataTypeValue;
import ch.post.it.evoting.backoffice.election.information.model.entity.Option;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;

/**
 * The Class ContestRepositoryTest.
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = { "classpath:spring/test-config.xml" })
@TestExecutionListeners({ DependencyInjectionTestExecutionListener.class, DirtiesContextTestExecutionListener.class,
		TransactionalTestExecutionListener.class, DbUnitTestExecutionListener.class })
public class ContestRepositoryTest {

	/**
	 * The class under test.
	 */
	@Autowired
	private ContestRepository classUnderTest;

	/**
	 * Test store a simple contest.
	 *
	 * @return the store contest.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/ContestRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/ContestRepositoryTest/after_create1.xml", type = DatabaseOperation.DELETE)
	public void testStoreContest() {

		/* Prepare data */
		final Calendar lastModifiedCal = Calendar.getInstance(Locale.UK);

		final Contest contest = preparedContest();

		final Contest newContest = classUnderTest.save(contest);
		assertNotNull(newContest);
		assertEquals("1", contest.getId());
		assertEquals("New Contest 51", newContest.getTitle());
		assertEquals("VOT 51", newContest.getAlias());
		assertEquals("desss 51", newContest.getDescription());
		assertEquals("51", newContest.getElectionEvent().getId());
		System.out.println(newContest.getLastModified());
		lastModifiedCal.setTime(newContest.getLastModified());
		assertEquals(2015, lastModifiedCal.get(Calendar.YEAR));
	}

	/**
	 * Test store a full contest.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/ContestRepositoryTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/ContestRepositoryTest/after_save_full_contest.xml", type = DatabaseOperation.DELETE)
	public void testStoreFullContest() {

		/* Prepare data */
		final Calendar lastModifiedCal = Calendar.getInstance(Locale.UK);

		final Contest contest = prepareFullContest();

		final Contest newContest = classUnderTest.save(contest);
		assertNotNull(newContest);
		assertEquals("1", newContest.getId());
		assertEquals("New Contest 54", newContest.getTitle());
		assertEquals("VOT 54", newContest.getAlias());
		assertEquals("desss 54", newContest.getDescription());
		assertEquals("51", newContest.getElectionEvent().getId());
		assertEquals(Status.NEW, newContest.getStatus());
		System.out.println(newContest.getLastModified());
		lastModifiedCal.setTime(newContest.getLastModified());
		assertEquals(2015, lastModifiedCal.get(Calendar.YEAR));

		assertNotNull(newContest.getAttributes());
		assertNotNull(newContest.getQuestions());
		assertNotNull(newContest.getExtraDataTypeValues());

	}

	/**
	 * Test find all the entities linked to the contest.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/ContestRepositoryTest/initial_data_full_contest.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/ContestRepositoryTest/initial_data_full_contest.xml", type = DatabaseOperation.DELETE)
	public void testFindFullContest() {

		/* Prepare data */
		final Calendar lastModifiedCal = Calendar.getInstance(Locale.UK);

		final Contest newContest = classUnderTest.findOne("1");

		assertNotNull(newContest);
		assertEquals("1", newContest.getId());
		assertEquals("New Contest 51", newContest.getTitle());
		assertEquals("VOT 51", newContest.getAlias());
		assertEquals("desss 51", newContest.getDescription());
		assertEquals("51", newContest.getElectionEvent().getId());
		assertEquals(Status.NEW, newContest.getStatus());
		lastModifiedCal.setTime(newContest.getLastModified());
		assertEquals(2015, lastModifiedCal.get(Calendar.YEAR));

		assertNotNull(newContest.getAttributes());

		for (final Attribute attribute : newContest.getAttributes()) {

			assertNotNull(attribute.getAlias());
			assertNotNull(attribute.getContest());
			assertNotNull(attribute.getExtraDataType());
			assertNotNull(attribute.getCreated());
			assertNotNull(attribute.getModified());
			assertNotNull(attribute.getOrder());
			assertThat(attribute.getOrder(), lessThan(2));
		}

		assertNotNull(newContest.getQuestions());

		for (final Question question : newContest.getQuestions()) {

			assertNotNull(question.getAttribute());
			assertNotNull(question.getBlankAttribute());
			assertNotNull(question.getWriteIn());
			assertNotNull(question.getWriteInAttribute());
			assertNotNull(question.getAccumulation());
			assertNotNull(question.getMax());
			assertNotNull(question.getMin());
			assertNotNull(question.getContest());
		}

		assertNotNull(newContest.getExtraDataTypeValues());

		for (final ExtraDataTypeValue extraDataTypeValue : newContest.getExtraDataTypeValues()) {

			assertNotNull(extraDataTypeValue.getId());
			assertNotNull(extraDataTypeValue.getType());
			assertNotNull(extraDataTypeValue.getContest());
			assertNotNull(extraDataTypeValue.getValue());
			assertNotNull(extraDataTypeValue.getOrder());
		}

	}

	/**
	 * Test get not bound to ballot contests.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/ContestRepositoryTest/get_not_bound_to_ballot_contests.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/ContestRepositoryTest/get_not_bound_to_ballot_contests.xml", type = DatabaseOperation.DELETE)
	public void testGetNotBoundToBallotContests() {

		/* Prepare data */
		final String electionEventId = "51";

		final List<String> excludedContestIds = new ArrayList<String>();
		excludedContestIds.add("3");
		excludedContestIds.add("5");

		final PageRequest pageRequest = new PageRequest(0, 10, buildSortBy("title", "asc"));

		final Page<Contest> contests = classUnderTest.findNotBoundToBallotContests(electionEventId, excludedContestIds, pageRequest);

		assertNotNull(contests);
		assertEquals(4, contests.getContent().size());
		assertEquals("New Contest 1", contests.getContent().get(0).getTitle());
		assertEquals("New Contest 2", contests.getContent().get(1).getTitle());
		assertEquals("New Contest 4", contests.getContent().get(2).getTitle());
		assertEquals("New Contest 6", contests.getContent().get(3).getTitle());
	}

	/**
	 * Test find bound to specific ballot contests.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/ContestRepositoryTest/find_bound_to_specific_ballot_contests.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/ContestRepositoryTest/find_bound_to_specific_ballot_contests.xml", type = DatabaseOperation.DELETE)
	public void testFindBoundToSpecificBallotContests() {

		/* Prepare data */
		final ElectionEvent electionEvent = new ElectionEvent();
		final String electionEventId = "51";
		electionEvent.setId(electionEventId);

		final Ballot ballot = new Ballot();
		final String ballotId = "2";
		ballot.setId(ballotId);
		ballot.setElectionEvent(electionEvent);

		final List<Contest> contests = classUnderTest.findBoundToSpecificBallotContests(ballotId);

		assertNotNull(contests);
		assertEquals(3, contests.size());
		final String[] expected = { "New Contest 1", "New Contest 2", "New Contest 3" };
		final List<String> actual = contests.stream().map(Contest::getTitle).collect(Collectors.toList());
		Assert.assertThat(actual, Matchers.containsInAnyOrder(expected));
	}

	/**
	 * Test find contest ids for election event.
	 */
	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/ContestRepositoryTest/find_contest_ids_for_election_event.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/ContestRepositoryTest/find_contest_ids_for_election_event.xml", type = DatabaseOperation.DELETE)
	public void testFindContestIdsForElectionEvent() {

		/* Prepare data */
		final String electionEventId = "51";

		final List<String> contestIds = classUnderTest.findContestIdsForElectionEvent(electionEventId);

		assertNotNull(contestIds);
		assertEquals(4, contestIds.size());
		assertEquals("1", contestIds.get(0));
		assertEquals("2", contestIds.get(1));
		assertEquals("3", contestIds.get(2));
		assertEquals("5", contestIds.get(3));
	}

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

	/**
	 * Prepared contest.
	 *
	 * @return the contest
	 */
	private Contest preparedContest() {

		final ElectionEvent ee = new ElectionEvent();
		ee.setId("51");
		final Calendar dateCal = Calendar.getInstance(Locale.UK);
		dateCal.set(2015, 0, 12, 12, 12);

		final Contest contest = new Contest();
		contest.setId("1");
		contest.setTitle("New Contest 51");
		contest.setAlias("VOT 51");
		contest.setDescription("desss 51");
		contest.setElectionEvent(ee);
		contest.setLastModified(dateCal.getTime());
		contest.setStatus(Status.NEW);

		return contest;
	}

	/**
	 * Prepared contest with attributes option.
	 *
	 * @return the contest
	 */
	private Contest prepareFullContest() {

		final Calendar now = Calendar.getInstance();

		final ElectionEvent ee = new ElectionEvent();
		ee.setId("51");

		final Calendar dateCal = Calendar.getInstance(Locale.UK);
		dateCal.set(2015, 0, 12, 12, 12);

		final Contest contest = new Contest();
		contest.setId("1");

		final Attribute list1Attribute = new Attribute();
		list1Attribute.setId("1000");
		list1Attribute.setAlias("LIST1");
		list1Attribute.setCreated(now.getTime());
		list1Attribute.setModified(now.getTime());
		list1Attribute.setExtraDataType("typeList");
		list1Attribute.setOrder(0);
		list1Attribute.setContest(contest);

		final Attribute candidate1Attribute = new Attribute();
		candidate1Attribute.setId("2000");
		candidate1Attribute.setAlias("CANDIDATE1");
		candidate1Attribute.setCreated(now.getTime());
		candidate1Attribute.setModified(now.getTime());
		candidate1Attribute.setExtraDataType("typeCandidate");
		candidate1Attribute.setOrder(0);
		candidate1Attribute.setContest(contest);

		final Attribute candidate2Attribute = new Attribute();
		candidate2Attribute.setId("3000");
		candidate2Attribute.setAlias("CANDIDATE2");
		candidate2Attribute.setCreated(now.getTime());
		candidate2Attribute.setModified(now.getTime());
		candidate2Attribute.setExtraDataType("typeCandidate");
		candidate2Attribute.setOrder(1);
		candidate2Attribute.setContest(contest);

		final Attribute attributeForListQuestion = new Attribute();
		attributeForListQuestion.setId("4000");
		attributeForListQuestion.setAlias("AttributeForListQuestion");
		attributeForListQuestion.setCreated(now.getTime());
		attributeForListQuestion.setModified(now.getTime());
		attributeForListQuestion.setExtraDataType("NONE");
		attributeForListQuestion.setOrder(1);
		attributeForListQuestion.setContest(contest);

		final Attribute attributeForCandidatesQuestion = new Attribute();
		attributeForCandidatesQuestion.setId("5000");
		attributeForCandidatesQuestion.setAlias("AttributeForCandidatesQuestion");
		attributeForCandidatesQuestion.setCreated(now.getTime());
		attributeForCandidatesQuestion.setModified(now.getTime());
		attributeForCandidatesQuestion.setExtraDataType("NONE");
		attributeForCandidatesQuestion.setOrder(-1);
		attributeForCandidatesQuestion.setContest(contest);

		final Attribute blankAttributeForQuestion = new Attribute();
		blankAttributeForQuestion.setContest(contest);
		blankAttributeForQuestion.setExtraDataType("BLANK");
		blankAttributeForQuestion.setModified(now.getTime());
		blankAttributeForQuestion.setCreated(now.getTime());
		blankAttributeForQuestion.setOrder(-1);

		final Attribute writeInAttributeForQuestion = new Attribute();
		writeInAttributeForQuestion.setContest(contest);
		writeInAttributeForQuestion.setExtraDataType("NONE");
		writeInAttributeForQuestion.setModified(now.getTime());
		writeInAttributeForQuestion.setCreated(now.getTime());
		writeInAttributeForQuestion.setOrder(-1);

		list1Attribute.addStructureRelations(Sets.newSet(candidate1Attribute, attributeForCandidatesQuestion));

		final Set<Attribute> contestAttributes = new HashSet<>();
		contestAttributes.add(list1Attribute);
		contestAttributes.add(candidate1Attribute);
		contestAttributes.add(attributeForCandidatesQuestion);

		final ExtraDataTypeValue extraDataTypeValueForLists = new ExtraDataTypeValue();
		extraDataTypeValueForLists.setId("1001");
		extraDataTypeValueForLists.setType("typeList");
		extraDataTypeValueForLists.setOrder(0);
		extraDataTypeValueForLists.setValue("LIST_NAME");
		extraDataTypeValueForLists.setKey("NAME");
		extraDataTypeValueForLists.setContest(contest);

		final ExtraDataTypeValue extraDataTypeValueForLists1 = new ExtraDataTypeValue();
		extraDataTypeValueForLists1.setId("1002");
		extraDataTypeValueForLists1.setType("typeList");
		extraDataTypeValueForLists1.setOrder(1);
		extraDataTypeValueForLists1.setValue("LIST_ADDRESS");
		extraDataTypeValueForLists1.setKey("ADDRESS");
		extraDataTypeValueForLists1.setContest(contest);

		final AttributeData attributeDataForList = new AttributeData();
		attributeDataForList.setId("111");
		attributeDataForList.setValue("LIST_INFO");
		attributeDataForList.setExtraDataTypeValue(extraDataTypeValueForLists);

		final ExtraDataTypeValue extraDataTypeValueForCandidates = new ExtraDataTypeValue();
		extraDataTypeValueForCandidates.setId("2001");
		extraDataTypeValueForCandidates.setType("typeCandidates");
		extraDataTypeValueForCandidates.setOrder(0);
		extraDataTypeValueForCandidates.setValue("CANDIDATE_NAME");
		extraDataTypeValueForCandidates.setKey("NAME");
		extraDataTypeValueForCandidates.setContest(contest);

		final ExtraDataTypeValue extraDataTypeValueForCandidates2 = new ExtraDataTypeValue();
		extraDataTypeValueForCandidates2.setId("2002");
		extraDataTypeValueForCandidates2.setType("typeCandidates");
		extraDataTypeValueForCandidates2.setOrder(1);
		extraDataTypeValueForCandidates2.setValue("CANDIDATE_NAME");
		extraDataTypeValueForCandidates2.setKey("NAME");
		extraDataTypeValueForCandidates2.setContest(contest);

		final Set<ExtraDataTypeValue> contestExtraDataTypes = new HashSet<>();
		contestExtraDataTypes.add(extraDataTypeValueForLists);
		contestExtraDataTypes.add(extraDataTypeValueForLists1);
		contestExtraDataTypes.add(extraDataTypeValueForCandidates);
		contestExtraDataTypes.add(extraDataTypeValueForCandidates2);

		final Option listOption = new Option();
		listOption.setId("option1id");
		listOption.setModified(now.getTime());
		listOption.setCreated(now.getTime());
		listOption.setAttribute(list1Attribute);

		final Option candidateOption = new Option();
		candidateOption.setId("candidateOptionId");
		candidateOption.setModified(now.getTime());
		candidateOption.setCreated(now.getTime());
		candidateOption.setAttribute(candidate1Attribute);

		final Question questionLists = new Question();
		questionLists.setMin(1);
		questionLists.setMax(2);
		questionLists.setAccumulation(1);
		questionLists.addOptions(singleton(listOption));
		questionLists.setBlankAttribute(blankAttributeForQuestion);
		questionLists.setWriteInAttribute(writeInAttributeForQuestion);
		questionLists.setAttribute(attributeForListQuestion);

		final Question questionCandidates = new Question();
		questionCandidates.setId("questionCandidatesId");
		questionCandidates.setMin(1);
		questionCandidates.setMax(2);
		questionCandidates.setAccumulation(1);
		questionCandidates.setWriteIn(0);
		questionCandidates.setBlankAttribute(blankAttributeForQuestion);
		questionCandidates.setWriteInAttribute(writeInAttributeForQuestion);
		questionCandidates.addOptions(singleton(candidateOption));
		questionCandidates.setAttribute(attributeForListQuestion);

		contest.setTitle("New Contest 54");
		contest.setAlias("VOT 54");
		contest.setDescription("desss 54");
		contest.setElectionEvent(ee);
		contest.setLastModified(dateCal.getTime());
		contest.setStatus(Status.NEW);

		contest.setAttributes(contestAttributes);
		contest.setExtraDataTypeValues(contestExtraDataTypes);

		return contest;
	}
}
