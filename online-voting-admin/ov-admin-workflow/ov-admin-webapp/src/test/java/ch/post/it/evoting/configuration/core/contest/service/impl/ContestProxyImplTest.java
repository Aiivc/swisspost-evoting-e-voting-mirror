/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.service.impl;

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
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.Whitebox;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.commons.locale.impl.LocaleServiceImpl;
import ch.post.it.evoting.backoffice.election.information.commons.translation.TranslationService;
import ch.post.it.evoting.backoffice.election.information.contest.service.ContestService;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.ContestPage;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestsBallots;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.commons.application.ApplicationContextAwareCore;
import ch.post.it.evoting.configuration.core.commons.error.ErrorResults;
import ch.post.it.evoting.configuration.core.commons.pagination.ListPagination;
import ch.post.it.evoting.configuration.core.commons.pagination.ListSorting;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;
import ch.post.it.evoting.configuration.core.contest.rest.controller.ContestController;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ContestListRESTResourceWithPagination;
import ch.post.it.evoting.configuration.core.contest.service.ContestProxy;
import ch.post.it.evoting.configuration.core.election.event.service.impl.ElectionEventTranslationService;

/**
 * The Class ContestProxyImplTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ ContestProxyImpl.class, ApplicationContextAwareCore.class, ErrorResults.class })
public class ContestProxyImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ContestProxy classUnderTest = new ContestProxyImpl();
	/**
	 * The real locale service.
	 */
	private final LocaleService realLocaleService = new LocaleServiceImpl();
	/**
	 * The contests.
	 */
	final private List<Contest> contests = new ArrayList<Contest>();
	/**
	 * The mock locale service.
	 */
	@Mock
	private LocaleService mockLocaleService;
	/**
	 * The mock contest service.
	 */
	@Mock
	private ContestService mockContestService;
	/**
	 * The mock election event service.
	 */
	@Mock
	private ElectionEventService mockElectionEventService;
	/**
	 * The mock contest controller.
	 */
	@Mock
	private ContestController mockContestController;
	/**
	 * The mock election event translation service.
	 */
	@Mock
	private ElectionEventTranslationService mockElectionEventTranslationService;
	/**
	 * The mock translation service.
	 */
	@Mock
	private TranslationService mockTranslationService;
	/**
	 * The pagination info validator.
	 */
	private PaginationInfoValidator paginationInfoValidator;
	/**
	 * The contest page.
	 */
	private ContestPage contestPage;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {

		Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1);

		ElectionEvent e1 = new ElectionEvent();
		e1.setId("1");
		e1.setAlias("Alias1");
		e1.setStatus(Status.NEW);
		e1.setDescription("dec1");
		e1.setCreated(date.getTime());
		e1.setLastModified(date.getTime());
		e1.setTitle("Title 1");

		Contest c1 = new Contest();
		c1.setId("1");
		c1.setAlias("Alias1");
		c1.setStatus(Status.NEW);
		c1.setDescription("dec1");
		c1.setLastModified(date.getTime());
		c1.setTitle("Title 1");
		c1.setElectionEvent(e1);

		Contest c2 = new Contest();
		c2.setId("2");
		c2.setAlias("Alias2");
		c2.setStatus(Status.NEW);
		c2.setDescription("dec2");
		c2.setLastModified(date.getTime());
		c2.setTitle("Title 2");
		c2.setElectionEvent(e1);

		Ballot ballot1 = new Ballot();
		ballot1.setId("1");
		ballot1.setAlias("BAlias");
		ballot1.setDescription("BDesc");
		ballot1.setCreated(date.getTime());
		ballot1.setLastModified(date.getTime());
		ballot1.setElectionEvent(e1);
		ballot1.setStatus(Status.NEW);
		ballot1.setTitle("BTitle");

		ContestsBallots contestsBallots = new ContestsBallots();
		contestsBallots.getPrimaryKey().setBallot(ballot1);
		contestsBallots.getPrimaryKey().setContest(c1);

		ballot1.getContestsBallots().add(contestsBallots);
		c1.getContestsBallots().add(contestsBallots);
		contestsBallots.getPrimaryKey().setBallot(ballot1);
		contestsBallots.getPrimaryKey().setContest(c1);

		contests.add(c1);
		contests.add(c2);

		contestPage = new ContestPage(0, 1, 2L, 2, 2, contests, "1", "title");

		paginationInfoValidator = new PaginationInfoValidator(realLocaleService);
		Whitebox.setInternalState(classUnderTest, "paginationInfoValidator", paginationInfoValidator);

		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test get contests happy path test1.
	 */
	@Test
	public void testGetContestsWithPaginationHappyPathTest1() {

		/* Prepare Data */
		String offset = "0";
		String limit = "5";
		String orderFieldNames = "title";
		String orderDirections = "ASC";

		PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		classUnderTest.getContestsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();
	}

	/**
	 * Test get contests contest page null.
	 */
	@Test
	public void testGetContestsWithPaginationContestPageNull() {

		/* Prepare Data */
		String offset = "0";
		String limit = "5";
		String orderFieldNames = "title";
		String orderDirections = "ASC";

		PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		Mockito.when(mockContestService
				.getContestsForElectionEvent(Mockito.anyString(), Mockito.anyInt(), Mockito.anyInt(), Mockito.anyObject(), Mockito.anyObject()))
				.thenReturn(null);

		/* Execution */
		ContestListRESTResourceWithPagination result = classUnderTest.getContestsWithPagination("1", paginationInfo);

		/* Verify */
		Mockito.verify(mockLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		Mockito.verify(mockContestService)
				.getContestsForElectionEvent(Mockito.anyString(), Mockito.anyInt(), Mockito.anyInt(), Mockito.anyObject(), Mockito.anyObject());

		/* Assertions */
		assertEquals(0, result.getEntities().size());
	}

	/**
	 * Test get election events normal multi fields test2.
	 */
	@Test
	public void testGetContestsWithPaginationNormalMultiFieldsTest2() {

		/* Prepare Data */
		String offset = "0";
		String limit = "5";
		String orderFieldNames = "title,modificationdate";
		String orderDirections = "ASC,DESC";

		PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		ContestListRESTResourceWithPagination result = classUnderTest.getContestsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertTest2(result);

	}

	/**
	 * Test get election events multi fields missing direction test3.
	 */
	@Test
	public void testGetContestsWithPaginationMultiFieldsMissingDirectionTest3() {

		/* Prepare Data */
		String offset = "0";
		String limit = "5";
		String orderFieldNames = "title,modificationdate";
		String orderDirections = "ASC";

		PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		ContestListRESTResourceWithPagination result = classUnderTest.getContestsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertTest3(result);

	}

	/**
	 * Test get election events multi direction missing field test4.
	 */
	@Test
	public void testGetContestsWithPaginationMultiDirectionMissingFieldTest4() {

		/* Prepare Data */
		String offset = "0";
		String limit = "5";
		String orderFieldNames = "title";
		String orderDirections = "ASC,DESC";

		PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		ContestListRESTResourceWithPagination result = classUnderTest.getContestsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result);
	}

	/**
	 * Test get election events single field invalid field test5.
	 */
	@Test
	public void testGetContestsWithPaginationSingleFieldInvalidFieldTest5() {

		/* Prepare Data */
		String offset = "0";
		String limit = "5";
		String orderFieldNames = "invalid";
		String orderDirections = "DESC";

		PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		ContestListRESTResourceWithPagination result = classUnderTest.getContestsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultDESC(result);

	}

	/**
	 * Test get election events multi fields invalid second field test6.
	 */
	@Test
	public void testGetContestsWithPaginationMultiFieldsInvalidSecondFieldTest6() {

		/* Prepare Data */
		String offset = "0";
		String limit = "5";
		String orderFieldNames = "title, invalid";
		String orderDirections = "DESC,ASC";

		PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		ContestListRESTResourceWithPagination result = classUnderTest.getContestsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultDESC(result);

	}

	/**
	 * Test get election events multi fields invalid first field test7.
	 */
	@Test
	public void testGetContestsWithPaginationMultiFieldsInvalidFirstFieldTest7() {

		/* Prepare Data */
		String offset = "0";
		String limit = "5";
		String orderFieldNames = "invalid, title";
		String orderDirections = "ASC,DESC";

		PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		ContestListRESTResourceWithPagination result = classUnderTest.getContestsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result);

	}

	/**
	 * Test get election events multi fields invalid first field missing order test8.
	 */
	@Test
	public void testGetContestsWithPaginationMultiFieldsInvalidFirstFieldMissingOrderTest8() {

		/* Prepare Data */
		String offset = "0";
		String limit = "5";
		String orderFieldNames = "invalid, title";
		String orderDirections = "DESC";

		PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		ContestListRESTResourceWithPagination result = classUnderTest.getContestsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultDESC(result);
	}

	/**
	 * Test get election events multi fields invalid first field missing order test9.
	 */
	@Test
	public void testGetContestsWithPaginationMultiFieldsInvalidFirstFieldMissingOrderTest9() {

		/* Prepare Data */
		String offset = "0";
		String limit = "5";
		String orderFieldNames = "invalid, title";
		String orderDirections = "";

		PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		ContestListRESTResourceWithPagination result = classUnderTest.getContestsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result);

	}

	/**
	 * Test get election events multi fields invalid first field null order test10.
	 */
	@Test
	public void testGetContestsWithPaginationMultiFieldsInvalidFirstFieldNullOrderTest10() {

		/* Prepare Data */
		String offset = "0";
		String limit = "5";
		String orderFieldNames = "invalid, title";
		String orderDirections = null;

		PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		ContestListRESTResourceWithPagination result = classUnderTest.getContestsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result);

	}

	/**
	 * Test get election events multi fields null field test11.
	 */
	@Test
	public void testGetContestsWithPaginationMultiFieldsNullFieldTest11() {

		/* Prepare Data */
		String offset = "0";
		String limit = "5";
		String orderFieldNames = null;
		String orderDirections = "ASC";

		PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		ContestListRESTResourceWithPagination result = classUnderTest.getContestsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result);

	}

	/**
	 * Test get election events multi fields missing field test12.
	 */
	@Test
	public void testGetContestsWithPaginationMultiFieldsMissingFieldTest12() {

		/* Prepare Data */
		String offset = "0";
		String limit = "5";
		String orderFieldNames = "";
		String orderDirections = "ASC";

		PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		ContestListRESTResourceWithPagination result = classUnderTest.getContestsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result); /* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result);

	}

	/**
	 * Test get election events both field direction null test15.
	 */
	@Test
	public void testGetContestsWithPaginationBothFieldDirectionNullTest15() {

		/* Prepare Data */
		String offset = "0";
		String limit = "5";
		String orderFieldNames = null;
		String orderDirections = null;

		PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		ContestListRESTResourceWithPagination result = classUnderTest.getContestsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result); /* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result);

	}

	/**
	 * Test get election events negative offse test16t.
	 */
	@Test
	public void testGetContestsWithPaginationNegativeOffseTest16t() {

		/* Prepare Data */
		String offset = "-1";
		String limit = "5";
		String orderFieldNames = "title";
		String orderDirections = "ASC";

		PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		ContestListRESTResourceWithPagination result = classUnderTest.getContestsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result); /* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result);
	}

	/**
	 * Test get election events negative limit test17.
	 */
	@Test
	public void testGetContestsWithPaginationNegativeLimitTest17() {

		/* Prepare Data */
		String offset = "0";
		String limit = "-5";
		String orderFieldNames = "title";
		String orderDirections = "ASC";

		PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		ContestListRESTResourceWithPagination result = classUnderTest.getContestsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result); /* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result);
	}

	/**
	 * Test get election events null offset test18.
	 */
	@Test
	public void testGetContestsWithPaginationNullOffsetTest18() {

		/* Prepare Data */
		String offset = null;
		String limit = "-5";
		String orderFieldNames = "title";
		String orderDirections = "ASC";

		PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		ContestListRESTResourceWithPagination result = classUnderTest.getContestsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result); /* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result);
	}

	/**
	 * Test get election events null limit test19.
	 */
	@Test
	public void testGetContestsWithPaginationNullLimitTest19() {

		/* Prepare Data */
		String offset = "0";
		String limit = null;
		String orderFieldNames = "title";
		String orderDirections = "ASC";

		PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		ContestListRESTResourceWithPagination result = classUnderTest.getContestsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result); /* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result);
	}

	/**
	 * Test get election events big offset test20.
	 */
	@Test
	public void testGetContestsWithPaginationBigOffsetTest20() {

		/* Prepare Data */
		String offset = "1834589347580934905703427570423756846704754075895656765";
		String limit = "5";
		String orderFieldNames = "title";
		String orderDirections = "ASC";

		PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		ContestListRESTResourceWithPagination result = classUnderTest.getContestsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result); /* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result);
	}

	/**
	 * Test get election events invalid offset test21.
	 */
	@Test
	public void testGetContestsWithPaginationInvalidOffsetTest21() {

		/* Prepare Data */
		String offset = "dfs";
		String limit = "5";
		String orderFieldNames = "title";
		String orderDirections = "ASC";

		PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		ContestListRESTResourceWithPagination result = classUnderTest.getContestsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result); /* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result);
	}

	/**
	 * Test get election events big limit test22.
	 */
	@Test
	public void testGetContestsWithPaginationBigLimitTest22() {

		/* Prepare Data */
		String offset = "0";
		String limit = "1834589347580934905703427570423756846704754075895656765";
		String orderFieldNames = "title";
		String orderDirections = "ASC";

		PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		ContestListRESTResourceWithPagination result = classUnderTest.getContestsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result); /* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result);
	}

	/**
	 * Test get election events invalid limit test23.
	 */
	@Test
	public void testGetContestsWithPaginationInvalidLimitTest23() {

		/* Prepare Data */
		String offset = "0";
		String limit = "sdfd";
		String orderFieldNames = "title";
		String orderDirections = "ASC";

		PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		ContestListRESTResourceWithPagination result = classUnderTest.getContestsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result); /* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result);
	}

	/**
	 * Execute common mocks.
	 */
	private void executeCommonMocks() {

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		Mockito.when(mockContestService
				.getContestsForElectionEvent(Mockito.anyString(), Mockito.anyInt(), Mockito.anyInt(), Mockito.anyObject(), Mockito.anyObject()))
				.thenReturn(contestPage);
	}

	/**
	 * Verify common mocks.
	 */
	private void verifyCommonMocks() {

		Mockito.verify(mockLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		Mockito.verify(mockContestService)
				.getContestsForElectionEvent(Mockito.anyString(), Mockito.anyInt(), Mockito.anyInt(), Mockito.anyObject(), Mockito.anyObject());
	}

	/**
	 * Assert common.
	 *
	 * @param contestListResourceWithPagination the contest list resource with pagination
	 */
	@SuppressWarnings("unchecked")
	private void assertCommon(final ContestListRESTResourceWithPagination contestListResourceWithPagination) {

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

		ListPagination constestListPagination = contestListResourceWithPagination.getPagination();

		assertEquals("Contest", contestListResourceWithPagination.getResourceType());

		assertEquals("title", contestListResourceWithPagination.getElectionEventTitle());

		assertEquals(2, constestListPagination.getCount());
		assertEquals(5, constestListPagination.getLimit());
		assertEquals(0, constestListPagination.getOffset());
	}

	/**
	 * Assert test2.
	 *
	 * @param result the result
	 */
	private void assertTest2(final ContestListRESTResourceWithPagination result) {
		ListSorting contestListSorting = result.getSort();
		assertEquals("title,modificationDate", contestListSorting.getOrderFieldName());
		assertEquals("ASC,DESC", contestListSorting.getOrderDirection());
	}

	/**
	 * Assert test3.
	 *
	 * @param result the result
	 */
	private void assertTest3(final ContestListRESTResourceWithPagination result) {
		ListSorting contestListSorting = result.getSort();
		assertEquals("title,modificationDate", contestListSorting.getOrderFieldName());
		assertEquals("ASC,ASC", contestListSorting.getOrderDirection());

	}

	/**
	 * Assert default asc.
	 *
	 * @param result the result
	 */
	private void assertDefaultASC(final ContestListRESTResourceWithPagination result) {
		ListSorting contestListSorting = result.getSort();
		assertEquals("title", contestListSorting.getOrderFieldName());
		assertEquals("ASC", contestListSorting.getOrderDirection());
	}

	/**
	 * Assert default desc.
	 *
	 * @param result the result
	 */
	private void assertDefaultDESC(final ContestListRESTResourceWithPagination result) {
		ListSorting contestListSorting = result.getSort();
		assertEquals("title", contestListSorting.getOrderFieldName());
		assertEquals("DESC", contestListSorting.getOrderDirection());
	}
}
