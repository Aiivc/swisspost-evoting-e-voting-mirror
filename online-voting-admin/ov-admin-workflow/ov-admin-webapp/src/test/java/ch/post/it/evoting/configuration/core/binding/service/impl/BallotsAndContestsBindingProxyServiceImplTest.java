/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.binding.service.impl;

import static org.hamcrest.CoreMatchers.hasItems;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.beans.HasPropertyWithValue.hasProperty;
import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.Whitebox;

import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotPage;
import ch.post.it.evoting.backoffice.election.information.binding.service.BallotsAndContestsBindingService;
import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.commons.locale.impl.LocaleServiceImpl;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.ContestPage;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.ballot.rest.controller.BallotController;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.BallotListResourceWithPagination;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.ExcludedBallots;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.ExcludedContests;
import ch.post.it.evoting.configuration.core.binding.service.BallotsAndContestsBindingProxyService;
import ch.post.it.evoting.configuration.core.commons.pagination.ListPagination;
import ch.post.it.evoting.configuration.core.commons.pagination.ListSorting;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;
import ch.post.it.evoting.configuration.core.contest.rest.controller.ContestController;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ContestListRESTResourceWithPagination;

/**
 * The Class BallotsContestsBindingProxyServiceImplTest.
 */
public class BallotsAndContestsBindingProxyServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final BallotsAndContestsBindingProxyService classUnderTest = new BallotsAndContestsBindingProxyServiceImpl();
	/**
	 * The real locale service.
	 */
	private final LocaleService realLocaleService = new LocaleServiceImpl();
	/**
	 * The ballots.
	 */
	final private List<Ballot> ballots = new ArrayList<Ballot>();
	/**
	 * The contest.
	 */
	final private List<Contest> contests = new ArrayList<Contest>();
	/**
	 * The mock locale service.
	 */
	@Mock
	private LocaleService mockLocaleService;
	/**
	 * The mock ballot service.
	 */
	@Mock
	private BallotsAndContestsBindingService mockedBallotsContestsBindingService;
	/**
	 * The mock ballot controller.
	 */
	@Mock
	private BallotController mockBallotController;
	/**
	 * The mock contest controller.
	 */
	@Mock
	private ContestController mockContestController;
	/**
	 * The pagination info validator.
	 */
	private PaginationInfoValidator paginationInfoValidator;
	/**
	 * The ballot page.
	 */
	private BallotPage ballotPage;
	/**
	 * The contest page.
	 */
	private ContestPage contestPage;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {

		final Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1);

		final ElectionEvent e1 = new ElectionEvent();
		e1.setId("1");
		e1.setAlias("Alias1");
		e1.setStatus(Status.NEW);
		e1.setDescription("dec1");
		e1.setCreated(date.getTime());
		e1.setLastModified(date.getTime());
		e1.setTitle("Title 1");

		final Ballot b1 = new Ballot();
		b1.setId("1");
		b1.setAlias("Alias1");
		b1.setStatus(Status.NEW);
		b1.setDescription("dec1");
		b1.setLastModified(date.getTime());
		b1.setTitle("Title 1");
		b1.setElectionEvent(e1);

		final Ballot b2 = new Ballot();
		b2.setId("2");
		b2.setAlias("Alias2");
		b2.setStatus(Status.NEW);
		b2.setDescription("dec2");
		b2.setLastModified(date.getTime());
		b2.setTitle("Title 2");
		b2.setElectionEvent(e1);

		ballots.add(b1);
		ballots.add(b2);

		ballotPage = new BallotPage(0, 2L, 1, 2, 2, ballots, "1", "title");

		final Contest c1 = new Contest();
		c1.setId("1");
		c1.setAlias("Alias1");
		c1.setStatus(Status.NEW);
		c1.setDescription("dec1");
		c1.setLastModified(date.getTime());
		c1.setTitle("Title 1");
		c1.setElectionEvent(e1);

		final Contest c2 = new Contest();
		c2.setId("2");
		c2.setAlias("Alias2");
		c2.setStatus(Status.NEW);
		c2.setDescription("dec2");
		c2.setLastModified(date.getTime());
		c2.setTitle("Title 2");
		c2.setElectionEvent(e1);

		contests.add(c1);
		contests.add(c2);

		contestPage = new ContestPage(0, 1, 2L, 2, 2, contests, "1", "title");

		paginationInfoValidator = new PaginationInfoValidator(realLocaleService);

		Whitebox.setInternalState(classUnderTest, "paginationInfoValidator", paginationInfoValidator);

		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test get ballots happy path test1.
	 */
	@Test
	public void testGetBallotsWithPaginationForContestHappyPathTest1() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedBallotList = new ArrayList<String>();
		excludedBallotList.add("2");
		excludedBallotList.add("3");

		final ExcludedBallots excludedBallots = new ExcludedBallots();
		excludedBallots.setExcludedBallotIds(excludedBallotList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallots();

		/* Execution */
		classUnderTest.getNotBoundBallotsWithPaginationForContest("1", excludedBallots.getExcludedBallotIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallots();
	}

	/**
	 * Test get ballots ballot page null.
	 */
	@Test
	public void testGetBallotsWithPaginationForContestBallotPageNull() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedBallotList = new ArrayList<String>();
		excludedBallotList.add("2");
		excludedBallotList.add("3");

		final ExcludedBallots excludedBallots = new ExcludedBallots();
		excludedBallots.setExcludedBallotIds(excludedBallotList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		Mockito.when(mockedBallotsContestsBindingService
				.getNotBoundBallotsForContest(Mockito.anyString(), Mockito.anyListOf(String.class), Mockito.anyInt(), Mockito.anyInt(),
						Mockito.anyObject(), Mockito.anyObject())).thenReturn(null);

		/* Execution */
		final BallotListResourceWithPagination result = classUnderTest
				.getNotBoundBallotsWithPaginationForContest("1", excludedBallots.getExcludedBallotIds(), paginationInfo);

		/* Verify */
		Mockito.verify(mockLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		Mockito.verify(mockedBallotsContestsBindingService)
				.getNotBoundBallotsForContest(Mockito.anyString(), Mockito.anyListOf(String.class), Mockito.anyInt(), Mockito.anyInt(),
						Mockito.anyObject(), Mockito.anyObject());

		/* Assertions */
		assertEquals(0, result.getEntities().size());
	}

	/**
	 * Test get ballots with pagination for contest normal multi fields test2.
	 */
	@Test
	public void testGetBallotsWithPaginationForContestNormalMultiFieldsTest2() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title,modificationDate";
		final String orderDirections = "ASC,DESC";

		final List<String> excludedBallotList = new ArrayList<String>();
		excludedBallotList.add("2");
		excludedBallotList.add("3");

		final ExcludedBallots excludedBallots = new ExcludedBallots();
		excludedBallots.setExcludedBallotIds(excludedBallotList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallots();

		/* Execution */
		final BallotListResourceWithPagination result = classUnderTest
				.getNotBoundBallotsWithPaginationForContest("1", excludedBallots.getExcludedBallotIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertTest2ForBallots(result);

	}

	/**
	 * Test get ballots with pagination for contest multi fields missing direction test3.
	 */
	@Test
	public void testGetBallotsWithPaginationForContestMultiFieldsMissingDirectionTest3() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title,modificationDate";
		final String orderDirections = "ASC";

		final List<String> excludedBallotList = new ArrayList<String>();
		excludedBallotList.add("2");
		excludedBallotList.add("3");

		final ExcludedBallots excludedBallots = new ExcludedBallots();
		excludedBallots.setExcludedBallotIds(excludedBallotList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallots();

		/* Execution */
		final BallotListResourceWithPagination result = classUnderTest
				.getNotBoundBallotsWithPaginationForContest("1", excludedBallots.getExcludedBallotIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertTest3ForBallots(result);

	}

	/**
	 * Test get ballots with pagination for contest multi direction missing field test4.
	 */
	@Test
	public void testGetBallotsWithPaginationForContestMultiDirectionMissingFieldTest4() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC,DESC";

		final List<String> excludedBallotList = new ArrayList<String>();
		excludedBallotList.add("2");
		excludedBallotList.add("3");

		final ExcludedBallots excludedBallots = new ExcludedBallots();
		excludedBallots.setExcludedBallotIds(excludedBallotList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallots();

		/* Execution */
		final BallotListResourceWithPagination result = classUnderTest
				.getNotBoundBallotsWithPaginationForContest("1", excludedBallots.getExcludedBallotIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultASCForBallots(result);
	}

	/**
	 * Test get ballots with pagination for contest single field invalid field test5.
	 */
	@Test
	public void testGetBallotsWithPaginationForContestSingleFieldInvalidFieldTest5() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid";
		final String orderDirections = "DESC";

		final List<String> excludedBallotList = new ArrayList<String>();
		excludedBallotList.add("2");
		excludedBallotList.add("3");

		final ExcludedBallots excludedBallots = new ExcludedBallots();
		excludedBallots.setExcludedBallotIds(excludedBallotList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallots();

		/* Execution */
		final BallotListResourceWithPagination result = classUnderTest
				.getNotBoundBallotsWithPaginationForContest("1", excludedBallots.getExcludedBallotIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultDESCForBallots(result);

	}

	/**
	 * Test get ballots with pagination for contest multi fields invalid second field test6.
	 */
	@Test
	public void testGetBallotsWithPaginationForContestMultiFieldsInvalidSecondFieldTest6() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title, invalid";
		final String orderDirections = "DESC,ASC";

		final List<String> excludedBallotList = new ArrayList<String>();
		excludedBallotList.add("2");
		excludedBallotList.add("3");

		final ExcludedBallots excludedBallots = new ExcludedBallots();
		excludedBallots.setExcludedBallotIds(excludedBallotList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallots();

		/* Execution */
		final BallotListResourceWithPagination result = classUnderTest
				.getNotBoundBallotsWithPaginationForContest("1", excludedBallots.getExcludedBallotIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultDESCForBallots(result);

	}

	/**
	 * Test get ballots with pagination for contest multi fields invalid first field test7.
	 */
	@Test
	public void testGetBallotsWithPaginationForContestMultiFieldsInvalidFirstFieldTest7() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "ASC,DESC";

		final List<String> excludedBallotList = new ArrayList<String>();
		excludedBallotList.add("2");
		excludedBallotList.add("3");

		final ExcludedBallots excludedBallots = new ExcludedBallots();
		excludedBallots.setExcludedBallotIds(excludedBallotList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallots();

		/* Execution */
		final BallotListResourceWithPagination result = classUnderTest
				.getNotBoundBallotsWithPaginationForContest("1", excludedBallots.getExcludedBallotIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultASCForBallots(result);

	}

	/**
	 * Test get ballots with pagination for contest multi fields invalid first field missing order test8.
	 */
	@Test
	public void testGetBallotsWithPaginationForContestMultiFieldsInvalidFirstFieldMissingOrderTest8() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "DESC";

		final List<String> excludedBallotList = new ArrayList<String>();
		excludedBallotList.add("2");
		excludedBallotList.add("3");

		final ExcludedBallots excludedBallots = new ExcludedBallots();
		excludedBallots.setExcludedBallotIds(excludedBallotList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallots();

		/* Execution */
		final BallotListResourceWithPagination result = classUnderTest
				.getNotBoundBallotsWithPaginationForContest("1", excludedBallots.getExcludedBallotIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultDESCForBallots(result);
	}

	/**
	 * Test get ballots with pagination for contest multi fields invalid first field missing order test9.
	 */
	@Test
	public void testGetBallotsWithPaginationForContestMultiFieldsInvalidFirstFieldMissingOrderTest9() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "";

		final List<String> excludedBallotList = new ArrayList<String>();
		excludedBallotList.add("2");
		excludedBallotList.add("3");

		final ExcludedBallots excludedBallots = new ExcludedBallots();
		excludedBallots.setExcludedBallotIds(excludedBallotList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallots();

		/* Execution */
		final BallotListResourceWithPagination result = classUnderTest
				.getNotBoundBallotsWithPaginationForContest("1", excludedBallots.getExcludedBallotIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultASCForBallots(result);

	}

	/**
	 * Test get ballots with pagination for contest multi fields invalid first field null order test10.
	 */
	@Test
	public void testGetBallotsWithPaginationForContestMultiFieldsInvalidFirstFieldNullOrderTest10() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = null;

		final List<String> excludedBallotList = new ArrayList<String>();
		excludedBallotList.add("2");
		excludedBallotList.add("3");

		final ExcludedBallots excludedBallots = new ExcludedBallots();
		excludedBallots.setExcludedBallotIds(excludedBallotList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallots();

		/* Execution */
		final BallotListResourceWithPagination result = classUnderTest
				.getNotBoundBallotsWithPaginationForContest("1", excludedBallots.getExcludedBallotIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultASCForBallots(result);

	}

	/**
	 * Test get ballots with pagination for contest multi fields null field test11.
	 */
	@Test
	public void testGetBallotsWithPaginationForContestMultiFieldsNullFieldTest11() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = null;
		final String orderDirections = "ASC";

		final List<String> excludedBallotList = new ArrayList<String>();
		excludedBallotList.add("2");
		excludedBallotList.add("3");

		final ExcludedBallots excludedBallots = new ExcludedBallots();
		excludedBallots.setExcludedBallotIds(excludedBallotList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallots();

		/* Execution */
		final BallotListResourceWithPagination result = classUnderTest
				.getNotBoundBallotsWithPaginationForContest("1", excludedBallots.getExcludedBallotIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultASCForBallots(result);

	}

	/**
	 * Test get ballots with pagination for contest multi fields missing field test12.
	 */
	@Test
	public void testGetBallotsWithPaginationForContestMultiFieldsMissingFieldTest12() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "";
		final String orderDirections = "ASC";

		final List<String> excludedBallotList = new ArrayList<String>();
		excludedBallotList.add("2");
		excludedBallotList.add("3");

		final ExcludedBallots excludedBallots = new ExcludedBallots();
		excludedBallots.setExcludedBallotIds(excludedBallotList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallots();

		/* Execution */
		final BallotListResourceWithPagination result = classUnderTest
				.getNotBoundBallotsWithPaginationForContest("1", excludedBallots.getExcludedBallotIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultASCForBallots(result); /* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultASCForBallots(result);

	}

	/**
	 * Test get ballots with pagination for contest both field direction null test15.
	 */
	@Test
	public void testGetBallotsWithPaginationForContestBothFieldDirectionNullTest15() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = null;
		final String orderDirections = null;

		final List<String> excludedBallotList = new ArrayList<String>();
		excludedBallotList.add("2");
		excludedBallotList.add("3");

		final ExcludedBallots excludedBallots = new ExcludedBallots();
		excludedBallots.setExcludedBallotIds(excludedBallotList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallots();

		/* Execution */
		final BallotListResourceWithPagination result = classUnderTest
				.getNotBoundBallotsWithPaginationForContest("1", excludedBallots.getExcludedBallotIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultASCForBallots(result); /* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultASCForBallots(result);

	}

	/**
	 * Test get ballots with pagination for contest negativepage numberest16t.
	 */
	@Test
	public void testGetBallotsWithPaginationForContestNegativepageNumberest16t() {

		/* Prepare Data */
		final String pageNumber = "-1";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedBallotList = new ArrayList<String>();
		excludedBallotList.add("2");
		excludedBallotList.add("3");

		final ExcludedBallots excludedBallots = new ExcludedBallots();
		excludedBallots.setExcludedBallotIds(excludedBallotList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallots();

		/* Execution */
		final BallotListResourceWithPagination result = classUnderTest
				.getNotBoundBallotsWithPaginationForContest("1", excludedBallots.getExcludedBallotIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultASCForBallots(result); /* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultASCForBallots(result);
	}

	/**
	 * Test get ballots with pagination for contest negative page size test17.
	 */
	@Test
	public void testGetBallotsWithPaginationForContestNegativePageSizeTest17() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "-5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedBallotList = new ArrayList<String>();
		excludedBallotList.add("2");
		excludedBallotList.add("3");

		final ExcludedBallots excludedBallots = new ExcludedBallots();
		excludedBallots.setExcludedBallotIds(excludedBallotList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallots();

		/* Execution */
		final BallotListResourceWithPagination result = classUnderTest
				.getNotBoundBallotsWithPaginationForContest("1", excludedBallots.getExcludedBallotIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultASCForBallots(result); /* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultASCForBallots(result);
	}

	/**
	 * Test get ballots with pagination for contest nullpage number test18.
	 */
	@Test
	public void testGetBallotsWithPaginationForContestNullpageNumberTest18() {

		/* Prepare Data */
		final String pageNumber = null;
		final String pageSize = "-5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedBallotList = new ArrayList<String>();
		excludedBallotList.add("2");
		excludedBallotList.add("3");

		final ExcludedBallots excludedBallots = new ExcludedBallots();
		excludedBallots.setExcludedBallotIds(excludedBallotList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallots();

		/* Execution */
		final BallotListResourceWithPagination result = classUnderTest
				.getNotBoundBallotsWithPaginationForContest("1", excludedBallots.getExcludedBallotIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultASCForBallots(result); /* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultASCForBallots(result);
	}

	/**
	 * Test get ballots with pagination for contest null page size test19.
	 */
	@Test
	public void testGetBallotsWithPaginationForContestNullPageSizeTest19() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = null;
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedBallotList = new ArrayList<String>();
		excludedBallotList.add("2");
		excludedBallotList.add("3");

		final ExcludedBallots excludedBallots = new ExcludedBallots();
		excludedBallots.setExcludedBallotIds(excludedBallotList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallots();

		/* Execution */
		final BallotListResourceWithPagination result = classUnderTest
				.getNotBoundBallotsWithPaginationForContest("1", excludedBallots.getExcludedBallotIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultASCForBallots(result); /* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultASCForBallots(result);
	}

	/**
	 * Test get ballots with pagination for contest bigpage number test20.
	 */
	@Test
	public void testGetBallotsWithPaginationForContestBigpageNumberTest20() {

		/* Prepare Data */
		final String pageNumber = "1834589347580934905703427570423756846704754075895656765";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedBallotList = new ArrayList<String>();
		excludedBallotList.add("2");
		excludedBallotList.add("3");

		final ExcludedBallots excludedBallots = new ExcludedBallots();
		excludedBallots.setExcludedBallotIds(excludedBallotList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallots();

		/* Execution */
		final BallotListResourceWithPagination result = classUnderTest
				.getNotBoundBallotsWithPaginationForContest("1", excludedBallots.getExcludedBallotIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultASCForBallots(result); /* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultASCForBallots(result);
	}

	/**
	 * Test get ballots with pagination for contest invalidpage number test21.
	 */
	@Test
	public void testGetBallotsWithPaginationForContestInvalidpageNumberTest21() {

		/* Prepare Data */
		final String pageNumber = "dfs";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedBallotList = new ArrayList<String>();
		excludedBallotList.add("2");
		excludedBallotList.add("3");

		final ExcludedBallots excludedBallots = new ExcludedBallots();
		excludedBallots.setExcludedBallotIds(excludedBallotList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallots();

		/* Execution */
		final BallotListResourceWithPagination result = classUnderTest
				.getNotBoundBallotsWithPaginationForContest("1", excludedBallots.getExcludedBallotIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultASCForBallots(result); /* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultASCForBallots(result);
	}

	/**
	 * Test get ballots with pagination for contest big page size test22.
	 */
	@Test
	public void testGetBallotsWithPaginationForContestBigPageSizeTest22() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "1834589347580934905703427570423756846704754075895656765";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedBallotList = new ArrayList<String>();
		excludedBallotList.add("2");
		excludedBallotList.add("3");

		final ExcludedBallots excludedBallots = new ExcludedBallots();
		excludedBallots.setExcludedBallotIds(excludedBallotList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallots();

		/* Execution */
		final BallotListResourceWithPagination result = classUnderTest
				.getNotBoundBallotsWithPaginationForContest("1", excludedBallots.getExcludedBallotIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultASCForBallots(result); /* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultASCForBallots(result);
	}

	/**
	 * Test get ballots with pagination for contest invalid page size test23.
	 */
	@Test
	public void testGetBallotsWithPaginationForContestInvalidPageSizeTest23() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "sdfd";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedBallotList = new ArrayList<String>();
		excludedBallotList.add("2");
		excludedBallotList.add("3");

		final ExcludedBallots excludedBallots = new ExcludedBallots();
		excludedBallots.setExcludedBallotIds(excludedBallotList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallots();

		/* Execution */
		final BallotListResourceWithPagination result = classUnderTest
				.getNotBoundBallotsWithPaginationForContest("1", excludedBallots.getExcludedBallotIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultASCForBallots(result); /* Verify */
		verifyCommonMocksForBallots();

		/* Assertions */
		assertCommonForBallots(result);
		assertDefaultASCForBallots(result);
	}

	/**
	 * Test get contests with pagination for ballot happy path test1.
	 */
	@Test
	public void testGetContestsWithPaginationForBallotHappyPathTest1() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedContestList = new ArrayList<String>();
		excludedContestList.add("2");
		excludedContestList.add("3");

		final ExcludedContests excludedContests = new ExcludedContests();
		excludedContests.setExcludedContestIds(excludedContestList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForContests();

		/* Execution */
		classUnderTest.getNotBoundContestsWithPaginationForBallot("1", excludedContests.getExcludedContestIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForContests();
	}

	/**
	 * Test get contests with pagination for ballot ballot page null.
	 */
	@Test
	public void testGetContestsWithPaginationForBallotBallotPageNull() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedContestList = new ArrayList<String>();
		excludedContestList.add("2");
		excludedContestList.add("3");

		final ExcludedContests excludedContests = new ExcludedContests();
		excludedContests.setExcludedContestIds(excludedContestList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		Mockito.when(mockedBallotsContestsBindingService
				.getNotBoundContestsForBallot(Mockito.anyString(), Mockito.anyListOf(String.class), Mockito.anyInt(), Mockito.anyInt(),
						Mockito.anyObject(), Mockito.anyObject())).thenReturn(null);

		/* Execution */
		final ContestListRESTResourceWithPagination result = classUnderTest
				.getNotBoundContestsWithPaginationForBallot("1", excludedContests.getExcludedContestIds(), paginationInfo);

		/* Verify */
		Mockito.verify(mockLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		Mockito.verify(mockedBallotsContestsBindingService)
				.getNotBoundContestsForBallot(Mockito.anyString(), Mockito.anyListOf(String.class), Mockito.anyInt(), Mockito.anyInt(),
						Mockito.anyObject(), Mockito.anyObject());

		/* Assertions */
		assertEquals(0, result.getEntities().size());
	}

	/**
	 * Test get contests with pagination for ballot normal multi fields test2.
	 */
	@Test
	public void testGetContestsWithPaginationForBallotNormalMultiFieldsTest2() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title,modificationdate";
		final String orderDirections = "ASC,DESC";

		final List<String> excludedContestList = new ArrayList<String>();
		excludedContestList.add("2");
		excludedContestList.add("3");

		final ExcludedContests excludedContests = new ExcludedContests();
		excludedContests.setExcludedContestIds(excludedContestList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForContests();

		/* Execution */
		final ContestListRESTResourceWithPagination result = classUnderTest
				.getNotBoundContestsWithPaginationForBallot("1", excludedContests.getExcludedContestIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertTest2ForContests(result);

	}

	/**
	 * Test get contests with pagination for ballot multi fields missing direction test3.
	 */
	@Test
	public void testGetContestsWithPaginationForBallotMultiFieldsMissingDirectionTest3() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title,modificationdate";
		final String orderDirections = "ASC";

		final List<String> excludedContestList = new ArrayList<String>();
		excludedContestList.add("2");
		excludedContestList.add("3");

		final ExcludedContests excludedContests = new ExcludedContests();
		excludedContests.setExcludedContestIds(excludedContestList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForContests();

		/* Execution */
		final ContestListRESTResourceWithPagination result = classUnderTest
				.getNotBoundContestsWithPaginationForBallot("1", excludedContests.getExcludedContestIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertTest3ForContests(result);

	}

	/**
	 * Test get contests with pagination for ballot multi direction missing field test4.
	 */
	@Test
	public void testGetContestsWithPaginationForBallotMultiDirectionMissingFieldTest4() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC,DESC";

		final List<String> excludedContestList = new ArrayList<String>();
		excludedContestList.add("2");
		excludedContestList.add("3");

		final ExcludedContests excludedContests = new ExcludedContests();
		excludedContests.setExcludedContestIds(excludedContestList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForContests();

		/* Execution */
		final ContestListRESTResourceWithPagination result = classUnderTest
				.getNotBoundContestsWithPaginationForBallot("1", excludedContests.getExcludedContestIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultASCForContests(result);
	}

	/**
	 * Test get contests with pagination for ballot single field invalid field test5.
	 */
	@Test
	public void testGetContestsWithPaginationForBallotSingleFieldInvalidFieldTest5() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid";
		final String orderDirections = "DESC";

		final List<String> excludedContestList = new ArrayList<String>();
		excludedContestList.add("2");
		excludedContestList.add("3");

		final ExcludedContests excludedContests = new ExcludedContests();
		excludedContests.setExcludedContestIds(excludedContestList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForContests();

		/* Execution */
		final ContestListRESTResourceWithPagination result = classUnderTest
				.getNotBoundContestsWithPaginationForBallot("1", excludedContests.getExcludedContestIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultDESCForContests(result);

	}

	/**
	 * Test get contests with pagination for ballot multi fields invalid second field test6.
	 */
	@Test
	public void testGetContestsWithPaginationForBallotMultiFieldsInvalidSecondFieldTest6() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title, invalid";
		final String orderDirections = "DESC,ASC";

		final List<String> excludedContestList = new ArrayList<String>();
		excludedContestList.add("2");
		excludedContestList.add("3");

		final ExcludedContests excludedContests = new ExcludedContests();
		excludedContests.setExcludedContestIds(excludedContestList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForContests();

		/* Execution */
		final ContestListRESTResourceWithPagination result = classUnderTest
				.getNotBoundContestsWithPaginationForBallot("1", excludedContests.getExcludedContestIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultDESCForContests(result);

	}

	/**
	 * Test get contests with pagination for ballot multi fields invalid first field test7.
	 */
	@Test
	public void testGetContestsWithPaginationForBallotMultiFieldsInvalidFirstFieldTest7() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "ASC,DESC";

		final List<String> excludedContestList = new ArrayList<String>();
		excludedContestList.add("2");
		excludedContestList.add("3");

		final ExcludedContests excludedContests = new ExcludedContests();
		excludedContests.setExcludedContestIds(excludedContestList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForContests();

		/* Execution */
		final ContestListRESTResourceWithPagination result = classUnderTest
				.getNotBoundContestsWithPaginationForBallot("1", excludedContests.getExcludedContestIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultASCForContests(result);

	}

	/**
	 * Test get contests with pagination for ballot multi fields invalid first field missing order test8.
	 */
	@Test
	public void testGetContestsWithPaginationForBallotMultiFieldsInvalidFirstFieldMissingOrderTest8() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "DESC";

		final List<String> excludedContestList = new ArrayList<String>();
		excludedContestList.add("2");
		excludedContestList.add("3");

		final ExcludedContests excludedContests = new ExcludedContests();
		excludedContests.setExcludedContestIds(excludedContestList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForContests();

		/* Execution */
		final ContestListRESTResourceWithPagination result = classUnderTest
				.getNotBoundContestsWithPaginationForBallot("1", excludedContests.getExcludedContestIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultDESCForContests(result);
	}

	/**
	 * Test get contests with pagination for ballot multi fields invalid first field missing order test9.
	 */
	@Test
	public void testGetContestsWithPaginationForBallotMultiFieldsInvalidFirstFieldMissingOrderTest9() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "";

		final List<String> excludedContestList = new ArrayList<String>();
		excludedContestList.add("2");
		excludedContestList.add("3");

		final ExcludedContests excludedContests = new ExcludedContests();
		excludedContests.setExcludedContestIds(excludedContestList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForContests();

		/* Execution */
		final ContestListRESTResourceWithPagination result = classUnderTest
				.getNotBoundContestsWithPaginationForBallot("1", excludedContests.getExcludedContestIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultASCForContests(result);

	}

	/**
	 * Test get contests with pagination for ballot multi fields invalid first field null order test10.
	 */
	@Test
	public void testGetContestsWithPaginationForBallotMultiFieldsInvalidFirstFieldNullOrderTest10() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = null;

		final List<String> excludedContestList = new ArrayList<String>();
		excludedContestList.add("2");
		excludedContestList.add("3");

		final ExcludedContests excludedContests = new ExcludedContests();
		excludedContests.setExcludedContestIds(excludedContestList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForContests();

		/* Execution */
		final ContestListRESTResourceWithPagination result = classUnderTest
				.getNotBoundContestsWithPaginationForBallot("1", excludedContests.getExcludedContestIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultASCForContests(result);

	}

	/**
	 * Test get contests with pagination for ballot multi fields null field test11.
	 */
	@Test
	public void testGetContestsWithPaginationForBallotMultiFieldsNullFieldTest11() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = null;
		final String orderDirections = "ASC";

		final List<String> excludedContestList = new ArrayList<String>();
		excludedContestList.add("2");
		excludedContestList.add("3");

		final ExcludedContests excludedContests = new ExcludedContests();
		excludedContests.setExcludedContestIds(excludedContestList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForContests();

		/* Execution */
		final ContestListRESTResourceWithPagination result = classUnderTest
				.getNotBoundContestsWithPaginationForBallot("1", excludedContests.getExcludedContestIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultASCForContests(result);

	}

	/**
	 * Test get contests with pagination for ballot multi fields missing field test12.
	 */
	@Test
	public void testGetContestsWithPaginationForBallotMultiFieldsMissingFieldTest12() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "";
		final String orderDirections = "ASC";

		final List<String> excludedContestList = new ArrayList<String>();
		excludedContestList.add("2");
		excludedContestList.add("3");

		final ExcludedContests excludedContests = new ExcludedContests();
		excludedContests.setExcludedContestIds(excludedContestList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForContests();

		/* Execution */
		final ContestListRESTResourceWithPagination result = classUnderTest
				.getNotBoundContestsWithPaginationForBallot("1", excludedContests.getExcludedContestIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultASCForContests(result); /* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultASCForContests(result);

	}

	/**
	 * Test get contests with pagination for ballot both field direction null test15.
	 */
	@Test
	public void testGetContestsWithPaginationForBallotBothFieldDirectionNullTest15() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = null;
		final String orderDirections = null;

		final List<String> excludedContestList = new ArrayList<String>();
		excludedContestList.add("2");
		excludedContestList.add("3");

		final ExcludedContests excludedContests = new ExcludedContests();
		excludedContests.setExcludedContestIds(excludedContestList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForContests();

		/* Execution */
		final ContestListRESTResourceWithPagination result = classUnderTest
				.getNotBoundContestsWithPaginationForBallot("1", excludedContests.getExcludedContestIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultASCForContests(result); /* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultASCForContests(result);

	}

	/**
	 * Test get contests with pagination for ballot negativepage numberest16t.
	 */
	@Test
	public void testGetContestsWithPaginationForBallotNegativepageNumberest16t() {

		/* Prepare Data */
		final String pageNumber = "-1";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedContestList = new ArrayList<String>();
		excludedContestList.add("2");
		excludedContestList.add("3");

		final ExcludedContests excludedContests = new ExcludedContests();
		excludedContests.setExcludedContestIds(excludedContestList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForContests();

		/* Execution */
		final ContestListRESTResourceWithPagination result = classUnderTest
				.getNotBoundContestsWithPaginationForBallot("1", excludedContests.getExcludedContestIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultASCForContests(result); /* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultASCForContests(result);
	}

	/**
	 * Test get contests with pagination for ballot negative page size test17.
	 */
	@Test
	public void testGetContestsWithPaginationForBallotNegativePageSizeTest17() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "-5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedContestList = new ArrayList<String>();
		excludedContestList.add("2");
		excludedContestList.add("3");

		final ExcludedContests excludedContests = new ExcludedContests();
		excludedContests.setExcludedContestIds(excludedContestList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForContests();

		/* Execution */
		final ContestListRESTResourceWithPagination result = classUnderTest
				.getNotBoundContestsWithPaginationForBallot("1", excludedContests.getExcludedContestIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultASCForContests(result); /* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultASCForContests(result);
	}

	/**
	 * Test get contests with pagination for ballot nullpage number test18.
	 */
	@Test
	public void testGetContestsWithPaginationForBallotNullpageNumberTest18() {

		/* Prepare Data */
		final String pageNumber = null;
		final String pageSize = "-5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedContestList = new ArrayList<String>();
		excludedContestList.add("2");
		excludedContestList.add("3");

		final ExcludedContests excludedContests = new ExcludedContests();
		excludedContests.setExcludedContestIds(excludedContestList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForContests();

		/* Execution */
		final ContestListRESTResourceWithPagination result = classUnderTest
				.getNotBoundContestsWithPaginationForBallot("1", excludedContests.getExcludedContestIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultASCForContests(result); /* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultASCForContests(result);
	}

	/**
	 * Test get contests with pagination for ballot null page size test19.
	 */
	@Test
	public void testGetContestsWithPaginationForBallotNullPageSizeTest19() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = null;
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedContestList = new ArrayList<String>();
		excludedContestList.add("2");
		excludedContestList.add("3");

		final ExcludedContests excludedContests = new ExcludedContests();
		excludedContests.setExcludedContestIds(excludedContestList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForContests();

		/* Execution */
		final ContestListRESTResourceWithPagination result = classUnderTest
				.getNotBoundContestsWithPaginationForBallot("1", excludedContests.getExcludedContestIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultASCForContests(result); /* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultASCForContests(result);
	}

	/**
	 * Test get contests with pagination for ballot bigpage number test20.
	 */
	@Test
	public void testGetContestsWithPaginationForBallotBigpageNumberTest20() {

		/* Prepare Data */
		final String pageNumber = "1834589347580934905703427570423756846704754075895656765";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedContestList = new ArrayList<String>();
		excludedContestList.add("2");
		excludedContestList.add("3");

		final ExcludedContests excludedContests = new ExcludedContests();
		excludedContests.setExcludedContestIds(excludedContestList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForContests();

		/* Execution */
		final ContestListRESTResourceWithPagination result = classUnderTest
				.getNotBoundContestsWithPaginationForBallot("1", excludedContests.getExcludedContestIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultASCForContests(result); /* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultASCForContests(result);
	}

	/**
	 * Test get contests with pagination for ballot invalidpage number test21.
	 */
	@Test
	public void testGetContestsWithPaginationForBallotInvalidpageNumberTest21() {

		/* Prepare Data */
		final String pageNumber = "dfs";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedContestList = new ArrayList<String>();
		excludedContestList.add("2");
		excludedContestList.add("3");

		final ExcludedContests excludedContests = new ExcludedContests();
		excludedContests.setExcludedContestIds(excludedContestList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForContests();

		/* Execution */
		final ContestListRESTResourceWithPagination result = classUnderTest
				.getNotBoundContestsWithPaginationForBallot("1", excludedContests.getExcludedContestIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultASCForContests(result); /* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultASCForContests(result);
	}

	/**
	 * Test get contests with pagination for ballot big page size test22.
	 */
	@Test
	public void testGetContestsWithPaginationForBallotBigPageSizeTest22() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "1834589347580934905703427570423756846704754075895656765";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedContestList = new ArrayList<String>();
		excludedContestList.add("2");
		excludedContestList.add("3");

		final ExcludedContests excludedContests = new ExcludedContests();
		excludedContests.setExcludedContestIds(excludedContestList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForContests();

		/* Execution */
		final ContestListRESTResourceWithPagination result = classUnderTest
				.getNotBoundContestsWithPaginationForBallot("1", excludedContests.getExcludedContestIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultASCForContests(result); /* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultASCForContests(result);
	}

	/**
	 * Test get contests with pagination for ballot invalid page size test23.
	 */
	@Test
	public void testGetContestsWithPaginationForBallotInvalidPageSizeTest23() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "sdfd";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedContestList = new ArrayList<String>();
		excludedContestList.add("2");
		excludedContestList.add("3");

		final ExcludedContests excludedContests = new ExcludedContests();
		excludedContests.setExcludedContestIds(excludedContestList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForContests();

		/* Execution */
		final ContestListRESTResourceWithPagination result = classUnderTest
				.getNotBoundContestsWithPaginationForBallot("1", excludedContests.getExcludedContestIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultASCForContests(result); /* Verify */
		verifyCommonMocksForContests();

		/* Assertions */
		assertCommonForContests(result);
		assertDefaultASCForContests(result);
	}

	/**
	 * Execute common mocks for ballots.
	 */
	private void executeCommonMocksForBallots() {

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		Mockito.when(mockedBallotsContestsBindingService
				.getNotBoundBallotsForContest(Mockito.anyString(), Mockito.anyListOf(String.class), Mockito.anyInt(), Mockito.anyInt(),
						Mockito.anyObject(), Mockito.anyObject())).thenReturn(ballotPage);
	}

	/**
	 * Verify common mocks for ballots.
	 */
	private void verifyCommonMocksForBallots() {

		Mockito.verify(mockLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		Mockito.verify(mockedBallotsContestsBindingService)
				.getNotBoundBallotsForContest(Mockito.anyString(), Mockito.anyListOf(String.class), Mockito.anyInt(), Mockito.anyInt(),
						Mockito.anyObject(), Mockito.anyObject());
	}

	/**
	 * Assert common for ballots.
	 *
	 * @param ballotListResourceWithPagination the ballot list resource with pagination
	 */
	@SuppressWarnings("unchecked")
	private void assertCommonForBallots(final BallotListResourceWithPagination ballotListResourceWithPagination) {

		assertEquals(2, ballotListResourceWithPagination.getEntities().size());

		assertThat(ballotListResourceWithPagination.getEntities(), hasItems(hasProperty("resourceId", is("1")), hasProperty("resourceId", is("2"))));

		assertThat(ballotListResourceWithPagination.getEntities(),
				hasItems(hasProperty("title", is("Title 1")), hasProperty("title", is("Title 2"))));

		assertThat(ballotListResourceWithPagination.getEntities(), hasItems(hasProperty("alias", is("Alias1")), hasProperty("alias", is("Alias2"))));

		assertThat(ballotListResourceWithPagination.getEntities(), hasItems(hasProperty("status", is("New")), hasProperty("status", is("New"))));

		assertThat(ballotListResourceWithPagination.getEntities(),
				hasItems(hasProperty("description", is("dec1")), hasProperty("description", is("dec2"))));

		assertThat(ballotListResourceWithPagination.getEntities(),
				hasItems(hasProperty("electionEventId", is("1")), hasProperty("electionEventId", is("1"))));

		final ListPagination constestListPagination = ballotListResourceWithPagination.getPagination();

		assertEquals("title", ballotListResourceWithPagination.getElectionEventTitle());

		assertEquals(2, constestListPagination.getCount());
		assertEquals(5, constestListPagination.getLimit());
		assertEquals(0, constestListPagination.getOffset());
	}

	/**
	 * Assert default asc for ballots.
	 *
	 * @param result the result
	 */
	private void assertDefaultASCForBallots(final BallotListResourceWithPagination result) {
		final ListSorting ballotListSorting = result.getSort();
		assertEquals("title", ballotListSorting.getOrderFieldName());
		assertEquals("ASC", ballotListSorting.getOrderDirection());
	}

	/**
	 * Assert default desc for ballots.
	 *
	 * @param result the result
	 */
	private void assertDefaultDESCForBallots(final BallotListResourceWithPagination result) {
		final ListSorting ballotListSorting = result.getSort();
		assertEquals("title", ballotListSorting.getOrderFieldName());
		assertEquals("DESC", ballotListSorting.getOrderDirection());
	}

	/**
	 * Assert test2 for ballots.
	 *
	 * @param result the result
	 */
	private void assertTest2ForBallots(final BallotListResourceWithPagination result) {
		final ListSorting ballotListSorting = result.getSort();
		assertEquals("title,modificationDate", ballotListSorting.getOrderFieldName());
		assertEquals("ASC,DESC", ballotListSorting.getOrderDirection());
	}

	/**
	 * Assert test3 for ballots.
	 *
	 * @param result the result
	 */
	private void assertTest3ForBallots(final BallotListResourceWithPagination result) {
		final ListSorting ballotListSorting = result.getSort();
		assertEquals("title,modificationDate", ballotListSorting.getOrderFieldName());
		assertEquals("ASC,ASC", ballotListSorting.getOrderDirection());

	}

	/**
	 * Execute common mocks for contests.
	 */
	private void executeCommonMocksForContests() {

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		Mockito.when(mockedBallotsContestsBindingService
				.getNotBoundContestsForBallot(Mockito.anyString(), Mockito.anyListOf(String.class), Mockito.anyInt(), Mockito.anyInt(),
						Mockito.anyObject(), Mockito.anyObject())).thenReturn(contestPage);

	}

	/**
	 * Verify common mocks for contests.
	 */
	private void verifyCommonMocksForContests() {

		Mockito.verify(mockLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		Mockito.verify(mockedBallotsContestsBindingService)
				.getNotBoundContestsForBallot(Mockito.anyString(), Mockito.anyListOf(String.class), Mockito.anyInt(), Mockito.anyInt(),
						Mockito.anyObject(), Mockito.anyObject());
	}

	/**
	 * Assert common for contests.
	 *
	 * @param contestListResourceWithPagination the contest list resource with pagination
	 */
	@SuppressWarnings("unchecked")
	private void assertCommonForContests(final ContestListRESTResourceWithPagination contestListResourceWithPagination) {

		assertEquals(2, contestListResourceWithPagination.getEntities().size());

		assertThat(contestListResourceWithPagination.getEntities(), hasItems(hasProperty("resourceId", is("1")), hasProperty("resourceId", is("2"))));

		assertThat(contestListResourceWithPagination.getEntities(),
				hasItems(hasProperty("title", is("Title 1")), hasProperty("title", is("Title 2"))));

		assertThat(contestListResourceWithPagination.getEntities(), hasItems(hasProperty("alias", is("Alias1")), hasProperty("alias", is("Alias2"))));

		assertThat(contestListResourceWithPagination.getEntities(), hasItems(hasProperty("status", is("New")), hasProperty("status", is("New"))));

		assertThat(contestListResourceWithPagination.getEntities(),
				hasItems(hasProperty("description", is("dec1")), hasProperty("description", is("dec2"))));

		assertThat(contestListResourceWithPagination.getEntities(),
				hasItems(hasProperty("electionEventId", is("1")), hasProperty("electionEventId", is("1"))));

		final ListPagination constestListPagination = contestListResourceWithPagination.getPagination();

		assertEquals("title", contestListResourceWithPagination.getElectionEventTitle());

		assertEquals(2, constestListPagination.getCount());
		assertEquals(5, constestListPagination.getLimit());
		assertEquals(0, constestListPagination.getOffset());
	}

	/**
	 * Assert default asc for contests.
	 *
	 * @param result the result
	 */
	private void assertDefaultASCForContests(final ContestListRESTResourceWithPagination result) {
		final ListSorting contestListSorting = result.getSort();
		assertEquals("title", contestListSorting.getOrderFieldName());
		assertEquals("ASC", contestListSorting.getOrderDirection());
	}

	/**
	 * Assert default desc for contests.
	 *
	 * @param result the result
	 */
	private void assertDefaultDESCForContests(final ContestListRESTResourceWithPagination result) {
		final ListSorting contestListSorting = result.getSort();
		assertEquals("title", contestListSorting.getOrderFieldName());
		assertEquals("DESC", contestListSorting.getOrderDirection());
	}

	/**
	 * Assert test2 for contests.
	 *
	 * @param result the result
	 */
	private void assertTest2ForContests(final ContestListRESTResourceWithPagination result) {
		final ListSorting contestListSorting = result.getSort();
		assertEquals("title,modificationDate", contestListSorting.getOrderFieldName());
		assertEquals("ASC,DESC", contestListSorting.getOrderDirection());
	}

	/**
	 * Assert test3 for contests.
	 *
	 * @param result the result
	 */
	private void assertTest3ForContests(final ContestListRESTResourceWithPagination result) {
		final ListSorting contestListSorting = result.getSort();
		assertEquals("title,modificationDate", contestListSorting.getOrderFieldName());
		assertEquals("ASC,ASC", contestListSorting.getOrderDirection());

	}

}
