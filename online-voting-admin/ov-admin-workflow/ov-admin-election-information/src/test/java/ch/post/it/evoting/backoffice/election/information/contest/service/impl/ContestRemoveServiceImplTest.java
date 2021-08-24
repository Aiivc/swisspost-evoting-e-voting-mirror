/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.contest.service.impl;

import static java.util.Collections.emptyList;
import static java.util.Collections.singletonList;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import ch.post.it.evoting.backoffice.election.information.binding.service.BallotsAndContestsBindingService;
import ch.post.it.evoting.backoffice.election.information.binding.service.BindingsResolverService;
import ch.post.it.evoting.backoffice.election.information.commons.bean.HasBindingsData;
import ch.post.it.evoting.backoffice.election.information.contest.service.ContestRemoveService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventCountersService;
import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionRepresentation;
import ch.post.it.evoting.backoffice.election.information.model.entity.Option;
import ch.post.it.evoting.backoffice.election.information.model.entity.PrimaryKeyGenerator;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;
import ch.post.it.evoting.backoffice.election.information.model.entity.Representation;
import ch.post.it.evoting.backoffice.election.information.model.repository.ContestRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventCountersRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionRepresentationRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.QuestionRepository;

/**
 * The Class ContestRemoveServiceImplTest.
 */
public class ContestRemoveServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ContestRemoveService classUnderTest = new ContestRemoveServiceImpl();
	/**
	 * The mock election event counters service.
	 */
	@Mock
	private ElectionEventCountersService mockElectionEventCountersService;
	/**
	 * The mock contest repository.
	 */
	@Mock
	private ContestRepository mockContestRepository;
	/**
	 * The mock election event counters repository.
	 */
	@Mock
	private ElectionEventCountersRepository mockElectionEventCountersRepository;
	/**
	 * The mock ballots and contests binding service.
	 */
	@Mock
	private BallotsAndContestsBindingService mockBallotsAndContestsBindingService;
	/**
	 * The mock bindings resolver service.
	 */
	@Mock
	private BindingsResolverService mockBindingsResolverService;
	/**
	 * The election representation repository.
	 */
	@Mock
	private ElectionRepresentationRepository mockElectionRepresentationRepository;
	/**
	 * The question repository
	 */
	@Mock
	private QuestionRepository mockQuestionRepository;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test get contests to delete happy path
	 */
	@Test
	public void testGetContestsToDeleteHappyPath() {

		/* Preparation */
		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		List<String> contestsIdsToDelete = new ArrayList<>();
		contestsIdsToDelete.add("a");

		Contest contest = new Contest();
		contest.setId("100");
		contest.setElectionEvent(electionEvent);

		Mockito.when(mockContestRepository.findOne("a")).thenReturn(contest);

		/* Execution */
		List<Contest> contestsToDelete = classUnderTest.getContestsToDelete(electionEventId, contestsIdsToDelete);

		/* Verification */
		Mockito.verify(mockContestRepository, Mockito.times(1)).findOne("a");

		assertEquals(1, contestsToDelete.size());
	}

	/**
	 * Test get contests to delete null ids
	 */
	@Test
	public void testGetContestsToDeleteNullIds() {

		/* Preparation */
		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		List<String> contestsIdsToDelete = null;

		/* Execution */
		List<Contest> contestsToDelete = classUnderTest.getContestsToDelete(electionEventId, contestsIdsToDelete);

		/* Verification */
		assertEquals(0, contestsToDelete.size());
	}

	/**
	 * Test get contests to delete that don't exist
	 */
	@Test
	public void testGetContestsToDeleteNotFound() {

		/* Preparation */
		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		List<String> contestsIdsToDelete = new ArrayList<>();
		contestsIdsToDelete.add("a");

		Contest contest = new Contest();
		contest.setId("100");
		contest.setElectionEvent(electionEvent);

		Mockito.when(mockContestRepository.findOne("a")).thenReturn(null);

		/* Execution */
		List<Contest> contestsToDelete = classUnderTest.getContestsToDelete(electionEventId, contestsIdsToDelete);

		/* Verification */
		Mockito.verify(mockContestRepository, Mockito.times(1)).findOne("a");

		assertEquals(0, contestsToDelete.size());
	}

	/**
	 * Test delete contests happy path.
	 */
	@Test
	public void testDeleteContestHappyPath() {
		/* Preparation */
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		List<String> contestsToDelete = new ArrayList<>();
		contestsToDelete.add("a");

		Contest contest = new Contest();
		contest.setId("100");
		contest.setElectionEvent(electionEvent);

		Calendar now = Calendar.getInstance();
		Attribute writeInAttribute = generateAttribute(PrimaryKeyGenerator.generate(), true, -1, "Write In Attribute", "NONE");
		Attribute blankAttribute = generateAttribute(PrimaryKeyGenerator.generate(), true, -1, "Blank Attribute", "BLANK");
		Attribute questionAttribute = generateAttribute(PrimaryKeyGenerator.generate(), true, 0, "The question attribute", "NONE");
		Attribute optionAttribute = generateAttribute(PrimaryKeyGenerator.generate(), true, 0, "The option attribute", "NONE");

		Question question1 = new Question();
		question1.setAttribute(questionAttribute);
		question1.setWriteInAttribute(writeInAttribute);
		question1.setBlankAttribute(blankAttribute);
		question1.setContest(contest);
		question1.setWriteIn(0);

		Option option = new Option();
		option.setId("optionId");
		option.setCreated(now.getTime());
		option.setModified(now.getTime());
		option.setAttribute(optionAttribute);
		Set<Option> options = new HashSet<>(singletonList(option));

		question1.addOptions(options);
		Set<Question> questions = new HashSet<>(singletonList(question1));

		ElectionRepresentation electionRepresentation = new ElectionRepresentation();
		electionRepresentation.getPrimaryKey().setElectionEvent(electionEvent);
		electionRepresentation.getPrimaryKey().setRepresentation(new Representation());

		List<ElectionRepresentation> electionRepresentations = singletonList(electionRepresentation);

		contest.setQuestions(questions);

		Mockito.doNothing().when(mockBallotsAndContestsBindingService).unbindAffectedBallotsAndReorderContestsInThem(contest, emptyList());

		Mockito.when(mockElectionRepresentationRepository.findByOptionIn(options)).thenReturn(electionRepresentations);

		/* Execution */
		classUnderTest.deleteContest(contest);

		/* Verification */
		Mockito.verify(mockElectionRepresentationRepository).findByOptionIn(options);

		Mockito.verify(mockElectionRepresentationRepository).deleteInBatch(electionRepresentations);

		Mockito.verify(mockQuestionRepository).deleteInBatch(contest.getQuestions());

		Mockito.verify(mockContestRepository).delete("100");
	}

	@Test
	public void testUpdateCountersHappyPath() {

		/* Preparation */
		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("2");

		ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setId("x");

		Contest contest = new Contest();
		contest.setId("100");
		contest.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);

		Mockito.when(mockContestRepository.findOne("a")).thenReturn(contest);

		/* Execution */
		classUnderTest.updateCounters(electionEventId, contest);

		/* Verification */
		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);
		Mockito.verify(mockElectionEventCountersService).updateCount(electionEventCounters, contest);
	}

	/**
	 * Test has bindings happy path with binding.
	 */
	@Test
	public void testHasBindingsHappyPathWithBinding() {

		/* Preparation */
		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		List<String> contestIds = new ArrayList<>();
		contestIds.add("a");

		Contest contest = new Contest();
		contest.setId("100");
		contest.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockBindingsResolverService.hasTheContestBindings("a")).thenReturn(true);

		Mockito.when(mockContestRepository.findOne("a")).thenReturn(contest);

		/* Execution */
		HasBindingsData hasBindingsData = classUnderTest.hasBindings(electionEventId, contestIds);

		/* Verification */
		Mockito.verify(mockContestRepository).findOne("a");

		assertNotNull(hasBindingsData);
		assertEquals(0, hasBindingsData.getErrors().size());
		assertEquals(true, hasBindingsData.getHasBindings());
	}

	/**
	 * Test has bindings happy path without binding.
	 */
	@Test
	public void testHasBindingsHappyPathWithoutBinding() {

		/* Preparation */
		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		List<String> contestIds = new ArrayList<>();
		contestIds.add("a");

		Contest contest = new Contest();
		contest.setId("100");
		contest.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockBindingsResolverService.hasTheContestBindings("a")).thenReturn(false);

		Mockito.when(mockContestRepository.findOne("a")).thenReturn(contest);

		/* Execution */
		HasBindingsData hasBindingsData = classUnderTest.hasBindings(electionEventId, contestIds);

		/* Verification */
		Mockito.verify(mockContestRepository).findOne("a");

		assertNotNull(hasBindingsData);
		assertEquals(0, hasBindingsData.getErrors().size());
		assertEquals(false, hasBindingsData.getHasBindings());
	}

	/**
	 * Test has bindings happy path with error.
	 */
	@Test
	public void testHasBindingsHappyPathWithError() {

		/* Preparation */
		String electionEventId = "1";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		List<String> contestIds = new ArrayList<>();
		contestIds.add("a");

		Contest contest = new Contest();
		contest.setId("100");
		ElectionEvent electionEventOther = new ElectionEvent();
		electionEventOther.setId("otherID");
		contest.setElectionEvent(electionEventOther);

		/* Expectations */
		Mockito.when(mockBindingsResolverService.hasTheContestBindings("a")).thenReturn(true);

		Mockito.when(mockContestRepository.findOne("a")).thenReturn(contest);

		/* Execution */
		HasBindingsData hasBindingsData = classUnderTest.hasBindings(electionEventId, contestIds);

		/* Verification */
		Mockito.verify(mockContestRepository).findOne("a");

		assertNotNull(hasBindingsData);
		assertEquals(1, hasBindingsData.getErrors().size());
		assertEquals(false, hasBindingsData.getHasBindings());
		assertEquals("Contest", hasBindingsData.getErrors().get(0).getResource());
		assertEquals("id", hasBindingsData.getErrors().get(0).getField());
		assertEquals("a", hasBindingsData.getErrors().get(0).getValue());
		assertEquals("system.invalid.election.event.id.for.contest", hasBindingsData.getErrors().get(0).getCode());
		assertEquals("Contest is from different election event.", hasBindingsData.getErrors().get(0).getMessage());
	}

	private Attribute generateAttribute(final String id, final Boolean correctness, final Integer order, final String alias, final String dataType) {
		Attribute result = new Attribute();
		result.setId(id);
		result.setCorrectness(correctness);
		result.setOrder(order);
		result.setAlias(alias);
		result.setExtraDataType(dataType);

		return result;
	}

}
