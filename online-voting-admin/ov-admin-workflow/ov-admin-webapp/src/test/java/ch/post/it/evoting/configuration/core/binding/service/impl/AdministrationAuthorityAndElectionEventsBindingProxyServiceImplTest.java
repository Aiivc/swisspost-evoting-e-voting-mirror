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

import ch.post.it.evoting.backoffice.election.information.binding.service.AdministrationAuthorityAndElectionEventsBindingService;
import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.commons.locale.impl.LocaleServiceImpl;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventPage;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.authority.rest.controller.AdministrationAuthorityController;
import ch.post.it.evoting.configuration.core.binding.service.AdministrationAuthorityAndElectionEventsBindingProxyService;
import ch.post.it.evoting.configuration.core.commons.pagination.ListPagination;
import ch.post.it.evoting.configuration.core.commons.pagination.ListSorting;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;
import ch.post.it.evoting.configuration.core.election.event.rest.controller.ElectionEventController;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.ElectionEventListResourceWithPagination;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.ExcludedElectionEvents;

public class AdministrationAuthorityAndElectionEventsBindingProxyServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final AdministrationAuthorityAndElectionEventsBindingProxyService classUnderTest = new AdministrationAuthorityAndElectionEventsBindingProxyServiceImpl();
	/**
	 * The real locale service.
	 */
	private final LocaleService realLocaleService = new LocaleServiceImpl();
	/**
	 * The ballot boxes.
	 */
	final private List<ElectionEvent> electionEvents = new ArrayList<ElectionEvent>();
	/**
	 * The mock locale service.
	 */
	@Mock
	private LocaleService mockLocaleService;
	/**
	 * The mock administration authority to ballot boxes binding service.
	 */
	@Mock
	private AdministrationAuthorityAndElectionEventsBindingService mockAdministrationAuthorityToElectionEventsBindingService;
	/**
	 * The mock administration authority controller.
	 */
	@Mock
	private AdministrationAuthorityController mockAdministrationAuthorityController;
	/**
	 * The mock ballot box controller.
	 */
	@Mock
	private ElectionEventController mockElectionEventController;
	/**
	 * The pagination info validator.
	 */
	private PaginationInfoValidator paginationInfoValidator;
	/**
	 * The ballot box page.
	 */
	private ElectionEventPage ballotBoxPage;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {

		final Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1);

		final ElectionEvent ee = new ElectionEvent();
		ee.setId("1");
		ee.setAlias("Alias1");
		ee.setStatus(Status.NEW);
		ee.setDescription("dec1");
		ee.setCreated(date.getTime());
		ee.setLastModified(date.getTime());
		ee.setTitle("Title 1");
		ee.setGracePeriod(5555);

		final ElectionEvent bb1 = new ElectionEvent();
		bb1.setId("1");
		bb1.setAlias("Alias1");
		bb1.setStatus(Status.NEW);
		bb1.setDescription("dec1");
		bb1.setLastModified(date.getTime());
		bb1.setTitle("Title 1");
		bb1.setDateFrom(date.getTime());
		bb1.setDateTo(date.getTime());
		bb1.setGracePeriod(5555);

		final ElectionEvent bb2 = new ElectionEvent();
		bb2.setId("2");
		bb2.setAlias("Alias2");
		bb2.setStatus(Status.NEW);
		bb2.setDescription("dec2");
		bb2.setLastModified(date.getTime());
		bb2.setTitle("Title 2");
		bb2.setDateFrom(date.getTime());
		bb2.setDateTo(date.getTime());
		bb2.setGracePeriod(5555);

		electionEvents.add(bb1);
		electionEvents.add(bb2);

		ballotBoxPage = new ElectionEventPage(2, 0, 1L, 2, 2, electionEvents);

		paginationInfoValidator = new PaginationInfoValidator(realLocaleService);

		Whitebox.setInternalState(classUnderTest, "paginationInfoValidator", paginationInfoValidator);

		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test get ballot boxes with pagination for administration authority happy path test1.
	 */
	@Test
	public void testGetElectionEventsWithPaginationForAdministrationAuthorityHappyPathTest1() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedElectionEventList = new ArrayList<String>();
		excludedElectionEventList.add("2");
		excludedElectionEventList.add("3");

		final ExcludedElectionEvents excludedElectionEvents = new ExcludedElectionEvents();
		excludedElectionEvents.setExcludedElectionEventIds(excludedElectionEventList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForElectionEvents();

		/* Execution */
		classUnderTest.getNotBoundElectionEventsWithPaginationForAdministrationAuthority("1", excludedElectionEvents.getExcludedElectionEventIds(),
				paginationInfo);

		/* Verify */
		verifyCommonMocksForElectionEvents();
	}

	/**
	 * Test get ballot boxes with pagination for administration authority page null.
	 */
	@SuppressWarnings("unchecked")
	@Test
	public void testGetElectionEventsWithPaginationForAdministrationAuthorityPageNull() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedElectionEventList = new ArrayList<String>();
		excludedElectionEventList.add("2");
		excludedElectionEventList.add("3");

		final ExcludedElectionEvents excludedElectionEvents = new ExcludedElectionEvents();
		excludedElectionEvents.setExcludedElectionEventIds(excludedElectionEventList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		Mockito.when(mockAdministrationAuthorityToElectionEventsBindingService
				.getNotBoundElectionEventsForAdministrationAuthority(Mockito.anyString(), Mockito.anyList(), Mockito.anyInt(), Mockito.anyInt(),
						Mockito.anyObject(), Mockito.anyObject())).thenReturn(null);

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest
				.getNotBoundElectionEventsWithPaginationForAdministrationAuthority("1", excludedElectionEvents.getExcludedElectionEventIds(),
						paginationInfo);

		/* Verify */
		Mockito.verify(mockLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		Mockito.verify(mockAdministrationAuthorityToElectionEventsBindingService)
				.getNotBoundElectionEventsForAdministrationAuthority(Mockito.anyString(), Mockito.anyList(), Mockito.anyInt(), Mockito.anyInt(),
						Mockito.anyObject(), Mockito.anyObject());

		/* Assertions */
		assertEquals(0, result.getEntities().size());
	}

	/**
	 * Test get ballot boxes with pagination for ballot normal multi fields test2.
	 */
	@Test
	public void testGetElectionEventsWithPaginationForBallotNormalMultiFieldsTest2() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title,modificationdate";
		final String orderDirections = "ASC,DESC";

		final List<String> excludedElectionEventList = new ArrayList<String>();
		excludedElectionEventList.add("2");
		excludedElectionEventList.add("3");

		final ExcludedElectionEvents excludedElectionEvents = new ExcludedElectionEvents();
		excludedElectionEvents.setExcludedElectionEventIds(excludedElectionEventList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForElectionEvents();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest
				.getNotBoundElectionEventsWithPaginationForAdministrationAuthority("1", excludedElectionEvents.getExcludedElectionEventIds(),
						paginationInfo);

		/* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertTest2ForElectionEvents(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot multi fields missing direction test3.
	 */
	@Test
	public void testGetElectionEventsWithPaginationForBallotMultiFieldsMissingDirectionTest3() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title,MODIFICATIONDATE";
		final String orderDirections = "ASC";

		final List<String> excludedElectionEventList = new ArrayList<String>();
		excludedElectionEventList.add("2");
		excludedElectionEventList.add("3");

		final ExcludedElectionEvents excludedElectionEvents = new ExcludedElectionEvents();
		excludedElectionEvents.setExcludedElectionEventIds(excludedElectionEventList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForElectionEvents();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest
				.getNotBoundElectionEventsWithPaginationForAdministrationAuthority("1", excludedElectionEvents.getExcludedElectionEventIds(),
						paginationInfo);

		/* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertTest3ForElectionEvents(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot multi direction missing field test4.
	 */
	@Test
	public void testGetElectionEventsWithPaginationForBallotMultiDirectionMissingFieldTest4() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC,DESC";

		final List<String> excludedElectionEventList = new ArrayList<String>();
		excludedElectionEventList.add("2");
		excludedElectionEventList.add("3");

		final ExcludedElectionEvents excludedElectionEvents = new ExcludedElectionEvents();
		excludedElectionEvents.setExcludedElectionEventIds(excludedElectionEventList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForElectionEvents();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest
				.getNotBoundElectionEventsWithPaginationForAdministrationAuthority("1", excludedElectionEvents.getExcludedElectionEventIds(),
						paginationInfo);

		/* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultASCForElectionEvents(result);
	}

	/**
	 * Test get ballot boxes with pagination for ballot single field invalid field test5.
	 */
	@Test
	public void testGetElectionEventsWithPaginationForBallotSingleFieldInvalidFieldTest5() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid";
		final String orderDirections = "DESC";

		final List<String> excludedElectionEventList = new ArrayList<String>();
		excludedElectionEventList.add("2");
		excludedElectionEventList.add("3");

		final ExcludedElectionEvents excludedElectionEvents = new ExcludedElectionEvents();
		excludedElectionEvents.setExcludedElectionEventIds(excludedElectionEventList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForElectionEvents();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest
				.getNotBoundElectionEventsWithPaginationForAdministrationAuthority("1", excludedElectionEvents.getExcludedElectionEventIds(),
						paginationInfo);

		/* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultDESCForElectionEvents(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot multi fields invalid second field test6.
	 */
	@Test
	public void testGetElectionEventsWithPaginationForBallotMultiFieldsInvalidSecondFieldTest6() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title, invalid";
		final String orderDirections = "DESC,ASC";

		final List<String> excludedElectionEventList = new ArrayList<String>();
		excludedElectionEventList.add("2");
		excludedElectionEventList.add("3");

		final ExcludedElectionEvents excludedElectionEvents = new ExcludedElectionEvents();
		excludedElectionEvents.setExcludedElectionEventIds(excludedElectionEventList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForElectionEvents();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest
				.getNotBoundElectionEventsWithPaginationForAdministrationAuthority("1", excludedElectionEvents.getExcludedElectionEventIds(),
						paginationInfo);

		/* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultDESCForElectionEvents(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot multi fields invalid first field test7.
	 */
	@Test
	public void testGetElectionEventsWithPaginationForBallotMultiFieldsInvalidFirstFieldTest7() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "ASC,DESC";

		final List<String> excludedElectionEventList = new ArrayList<String>();
		excludedElectionEventList.add("2");
		excludedElectionEventList.add("3");

		final ExcludedElectionEvents excludedElectionEvents = new ExcludedElectionEvents();
		excludedElectionEvents.setExcludedElectionEventIds(excludedElectionEventList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForElectionEvents();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest
				.getNotBoundElectionEventsWithPaginationForAdministrationAuthority("1", excludedElectionEvents.getExcludedElectionEventIds(),
						paginationInfo);

		/* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultASCForElectionEvents(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot multi fields invalid first field missing order test8.
	 */
	@Test
	public void testGetElectionEventsWithPaginationForBallotMultiFieldsInvalidFirstFieldMissingOrderTest8() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "DESC";

		final List<String> excludedElectionEventList = new ArrayList<String>();
		excludedElectionEventList.add("2");
		excludedElectionEventList.add("3");

		final ExcludedElectionEvents excludedElectionEvents = new ExcludedElectionEvents();
		excludedElectionEvents.setExcludedElectionEventIds(excludedElectionEventList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForElectionEvents();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest
				.getNotBoundElectionEventsWithPaginationForAdministrationAuthority("1", excludedElectionEvents.getExcludedElectionEventIds(),
						paginationInfo);

		/* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultDESCForElectionEvents(result);
	}

	/**
	 * Test get ballot boxes with pagination for ballot multi fields invalid first field missing order test9.
	 */
	@Test
	public void testGetElectionEventsWithPaginationForBallotMultiFieldsInvalidFirstFieldMissingOrderTest9() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "";

		final List<String> excludedElectionEventList = new ArrayList<String>();
		excludedElectionEventList.add("2");
		excludedElectionEventList.add("3");

		final ExcludedElectionEvents excludedElectionEvents = new ExcludedElectionEvents();
		excludedElectionEvents.setExcludedElectionEventIds(excludedElectionEventList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForElectionEvents();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest
				.getNotBoundElectionEventsWithPaginationForAdministrationAuthority("1", excludedElectionEvents.getExcludedElectionEventIds(),
						paginationInfo);

		/* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultASCForElectionEvents(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot multi fields invalid first field null order test10.
	 */
	@Test
	public void testGetElectionEventsWithPaginationForBallotMultiFieldsInvalidFirstFieldNullOrderTest10() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = null;

		final List<String> excludedElectionEventList = new ArrayList<String>();
		excludedElectionEventList.add("2");
		excludedElectionEventList.add("3");

		final ExcludedElectionEvents excludedElectionEvents = new ExcludedElectionEvents();
		excludedElectionEvents.setExcludedElectionEventIds(excludedElectionEventList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForElectionEvents();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest
				.getNotBoundElectionEventsWithPaginationForAdministrationAuthority("1", excludedElectionEvents.getExcludedElectionEventIds(),
						paginationInfo);

		/* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultASCForElectionEvents(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot multi fields null field test11.
	 */
	@Test
	public void testGetElectionEventsWithPaginationForBallotMultiFieldsNullFieldTest11() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = null;
		final String orderDirections = "ASC";

		final List<String> excludedElectionEventList = new ArrayList<String>();
		excludedElectionEventList.add("2");
		excludedElectionEventList.add("3");

		final ExcludedElectionEvents excludedElectionEvents = new ExcludedElectionEvents();
		excludedElectionEvents.setExcludedElectionEventIds(excludedElectionEventList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForElectionEvents();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest
				.getNotBoundElectionEventsWithPaginationForAdministrationAuthority("1", excludedElectionEvents.getExcludedElectionEventIds(),
						paginationInfo);

		/* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultASCForElectionEvents(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot multi fields missing field test12.
	 */
	@Test
	public void testGetElectionEventsWithPaginationForBallotMultiFieldsMissingFieldTest12() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "";
		final String orderDirections = "ASC";

		final List<String> excludedElectionEventList = new ArrayList<String>();
		excludedElectionEventList.add("2");
		excludedElectionEventList.add("3");

		final ExcludedElectionEvents excludedElectionEvents = new ExcludedElectionEvents();
		excludedElectionEvents.setExcludedElectionEventIds(excludedElectionEventList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForElectionEvents();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest
				.getNotBoundElectionEventsWithPaginationForAdministrationAuthority("1", excludedElectionEvents.getExcludedElectionEventIds(),
						paginationInfo);

		/* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultASCForElectionEvents(result); /* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultASCForElectionEvents(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot both field direction null test15.
	 */
	@Test
	public void testGetElectionEventsWithPaginationForBallotBothFieldDirectionNullTest15() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = null;
		final String orderDirections = null;

		final List<String> excludedElectionEventList = new ArrayList<String>();
		excludedElectionEventList.add("2");
		excludedElectionEventList.add("3");

		final ExcludedElectionEvents excludedElectionEvents = new ExcludedElectionEvents();
		excludedElectionEvents.setExcludedElectionEventIds(excludedElectionEventList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForElectionEvents();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest
				.getNotBoundElectionEventsWithPaginationForAdministrationAuthority("1", excludedElectionEvents.getExcludedElectionEventIds(),
						paginationInfo);

		/* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultASCForElectionEvents(result); /* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultASCForElectionEvents(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot negativepage numberest16t.
	 */
	@Test
	public void testGetElectionEventsWithPaginationForBallotNegativepageNumberest16t() {

		/* Prepare Data */
		final String pageNumber = "-1";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedElectionEventList = new ArrayList<String>();
		excludedElectionEventList.add("2");
		excludedElectionEventList.add("3");

		final ExcludedElectionEvents excludedElectionEvents = new ExcludedElectionEvents();
		excludedElectionEvents.setExcludedElectionEventIds(excludedElectionEventList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForElectionEvents();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest
				.getNotBoundElectionEventsWithPaginationForAdministrationAuthority("1", excludedElectionEvents.getExcludedElectionEventIds(),
						paginationInfo);

		/* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultASCForElectionEvents(result); /* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultASCForElectionEvents(result);
	}

	/**
	 * Test get ballot boxes with pagination for ballot negative page size test17.
	 */
	@Test
	public void testGetElectionEventsWithPaginationForBallotNegativePageSizeTest17() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "-5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedElectionEventList = new ArrayList<String>();
		excludedElectionEventList.add("2");
		excludedElectionEventList.add("3");

		final ExcludedElectionEvents excludedElectionEvents = new ExcludedElectionEvents();
		excludedElectionEvents.setExcludedElectionEventIds(excludedElectionEventList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForElectionEvents();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest
				.getNotBoundElectionEventsWithPaginationForAdministrationAuthority("1", excludedElectionEvents.getExcludedElectionEventIds(),
						paginationInfo);

		/* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultASCForElectionEvents(result); /* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultASCForElectionEvents(result);
	}

	/**
	 * Test get ballot boxes with pagination for ballot nullpage number test18.
	 */
	@Test
	public void testGetElectionEventsWithPaginationForBallotNullpageNumberTest18() {

		/* Prepare Data */
		final String pageNumber = null;
		final String pageSize = "-5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedElectionEventList = new ArrayList<String>();
		excludedElectionEventList.add("2");
		excludedElectionEventList.add("3");

		final ExcludedElectionEvents excludedElectionEvents = new ExcludedElectionEvents();
		excludedElectionEvents.setExcludedElectionEventIds(excludedElectionEventList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForElectionEvents();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest
				.getNotBoundElectionEventsWithPaginationForAdministrationAuthority("1", excludedElectionEvents.getExcludedElectionEventIds(),
						paginationInfo);

		/* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultASCForElectionEvents(result); /* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultASCForElectionEvents(result);
	}

	/**
	 * Test get ballot boxes with pagination for ballot null page size test19.
	 */
	@Test
	public void testGetElectionEventsWithPaginationForBallotNullPageSizeTest19() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = null;
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedElectionEventList = new ArrayList<String>();
		excludedElectionEventList.add("2");
		excludedElectionEventList.add("3");

		final ExcludedElectionEvents excludedElectionEvents = new ExcludedElectionEvents();
		excludedElectionEvents.setExcludedElectionEventIds(excludedElectionEventList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForElectionEvents();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest
				.getNotBoundElectionEventsWithPaginationForAdministrationAuthority("1", excludedElectionEvents.getExcludedElectionEventIds(),
						paginationInfo);

		/* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultASCForElectionEvents(result); /* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultASCForElectionEvents(result);
	}

	/**
	 * Test get ballot boxes with pagination for ballot bigpage number test20.
	 */
	@Test
	public void testGetElectionEventsWithPaginationForBallotBigpageNumberTest20() {

		/* Prepare Data */
		final String pageNumber = "1834589347580934905703427570423756846704754075895656765";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedElectionEventList = new ArrayList<String>();
		excludedElectionEventList.add("2");
		excludedElectionEventList.add("3");

		final ExcludedElectionEvents excludedElectionEvents = new ExcludedElectionEvents();
		excludedElectionEvents.setExcludedElectionEventIds(excludedElectionEventList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForElectionEvents();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest
				.getNotBoundElectionEventsWithPaginationForAdministrationAuthority("1", excludedElectionEvents.getExcludedElectionEventIds(),
						paginationInfo);

		/* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultASCForElectionEvents(result); /* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultASCForElectionEvents(result);
	}

	/**
	 * Test get ballot boxes with pagination for ballot invalidpage number test21.
	 */
	@Test
	public void testGetElectionEventsWithPaginationForBallotInvalidpageNumberTest21() {

		/* Prepare Data */
		final String pageNumber = "dfs";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedElectionEventList = new ArrayList<String>();
		excludedElectionEventList.add("2");
		excludedElectionEventList.add("3");

		final ExcludedElectionEvents excludedElectionEvents = new ExcludedElectionEvents();
		excludedElectionEvents.setExcludedElectionEventIds(excludedElectionEventList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForElectionEvents();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest
				.getNotBoundElectionEventsWithPaginationForAdministrationAuthority("1", excludedElectionEvents.getExcludedElectionEventIds(),
						paginationInfo);

		/* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultASCForElectionEvents(result); /* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultASCForElectionEvents(result);
	}

	/**
	 * Test get ballot boxes with pagination for ballot big page size test22.
	 */
	@Test
	public void testGetElectionEventsWithPaginationForBallotBigPageSizeTest22() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "1834589347580934905703427570423756846704754075895656765";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedElectionEventList = new ArrayList<String>();
		excludedElectionEventList.add("2");
		excludedElectionEventList.add("3");

		final ExcludedElectionEvents excludedElectionEvents = new ExcludedElectionEvents();
		excludedElectionEvents.setExcludedElectionEventIds(excludedElectionEventList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForElectionEvents();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest
				.getNotBoundElectionEventsWithPaginationForAdministrationAuthority("1", excludedElectionEvents.getExcludedElectionEventIds(),
						paginationInfo);

		/* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultASCForElectionEvents(result); /* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultASCForElectionEvents(result);
	}

	/**
	 * Test get ballot boxes with pagination for ballot invalid page size test23.
	 */
	@Test
	public void testGetElectionEventsWithPaginationForBallotInvalidPageSizeTest23() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "sdfd";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedElectionEventList = new ArrayList<String>();
		excludedElectionEventList.add("2");
		excludedElectionEventList.add("3");

		final ExcludedElectionEvents excludedElectionEvents = new ExcludedElectionEvents();
		excludedElectionEvents.setExcludedElectionEventIds(excludedElectionEventList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForElectionEvents();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest
				.getNotBoundElectionEventsWithPaginationForAdministrationAuthority("1", excludedElectionEvents.getExcludedElectionEventIds(),
						paginationInfo);

		/* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultASCForElectionEvents(result); /* Verify */
		verifyCommonMocksForElectionEvents();

		/* Assertions */
		assertCommonForElectionEvents(result);
		assertDefaultASCForElectionEvents(result);
	}

	/**
	 * Execute common mocks for electionEvents.
	 */
	private void executeCommonMocksForElectionEvents() {

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		Mockito.when(mockAdministrationAuthorityToElectionEventsBindingService
				.getNotBoundElectionEventsForAdministrationAuthority(Mockito.anyString(), Mockito.anyListOf(String.class), Mockito.anyInt(),
						Mockito.anyInt(), Mockito.anyObject(), Mockito.anyObject())).thenReturn(ballotBoxPage);
	}

	/**
	 * Verify common mocks for electionEvents.
	 */
	private void verifyCommonMocksForElectionEvents() {

		Mockito.verify(mockLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		Mockito.verify(mockAdministrationAuthorityToElectionEventsBindingService)
				.getNotBoundElectionEventsForAdministrationAuthority(Mockito.anyString(), Mockito.anyListOf(String.class), Mockito.anyInt(),
						Mockito.anyInt(), Mockito.anyObject(), Mockito.anyObject());
	}

	/**
	 * Assert common for electionEvents.
	 *
	 * @param ballotBoxListResourceWithPagination the ballotBox list resource with pagination
	 */
	@SuppressWarnings("unchecked")
	private void assertCommonForElectionEvents(final ElectionEventListResourceWithPagination ballotBoxListResourceWithPagination) {

		assertEquals(2, ballotBoxListResourceWithPagination.getEntities().size());

		assertThat(ballotBoxListResourceWithPagination.getEntities(),
				hasItems(hasProperty("resourceId", is("1")), hasProperty("resourceId", is("2"))));

		assertThat(ballotBoxListResourceWithPagination.getEntities(),
				hasItems(hasProperty("title", is("Title 1")), hasProperty("title", is("Title 2"))));

		assertThat(ballotBoxListResourceWithPagination.getEntities(),
				hasItems(hasProperty("alias", is("Alias1")), hasProperty("alias", is("Alias2"))));

		assertThat(ballotBoxListResourceWithPagination.getEntities(), hasItems(hasProperty("status", is("New")), hasProperty("status", is("New"))));

		assertThat(ballotBoxListResourceWithPagination.getEntities(),
				hasItems(hasProperty("description", is("dec1")), hasProperty("description", is("dec2"))));

		final ListPagination constestListPagination = ballotBoxListResourceWithPagination.getPagination();

		assertEquals(1, constestListPagination.getCount());
		assertEquals(5, constestListPagination.getLimit());
		assertEquals(0, constestListPagination.getOffset());
	}

	/**
	 * Assert default asc for electionEvents.
	 *
	 * @param result the result
	 */
	private void assertDefaultASCForElectionEvents(final ElectionEventListResourceWithPagination result) {
		final ListSorting ballotBoxListSorting = result.getSort();
		assertEquals("title", ballotBoxListSorting.getOrderFieldName());
		assertEquals("ASC", ballotBoxListSorting.getOrderDirection());
	}

	/**
	 * Assert default desc for electionEvents.
	 *
	 * @param result the result
	 */
	private void assertDefaultDESCForElectionEvents(final ElectionEventListResourceWithPagination result) {
		final ListSorting ballotBoxListSorting = result.getSort();
		assertEquals("title", ballotBoxListSorting.getOrderFieldName());
		assertEquals("DESC", ballotBoxListSorting.getOrderDirection());
	}

	/**
	 * Assert test2 for electionEvents.
	 *
	 * @param result the result
	 */
	private void assertTest2ForElectionEvents(final ElectionEventListResourceWithPagination result) {
		final ListSorting ballotBoxListSorting = result.getSort();
		assertEquals("title,modificationDate", ballotBoxListSorting.getOrderFieldName());
		assertEquals("ASC,DESC", ballotBoxListSorting.getOrderDirection());
	}

	/**
	 * Assert test3 for electionEvents.
	 *
	 * @param result the result
	 */
	private void assertTest3ForElectionEvents(final ElectionEventListResourceWithPagination result) {
		final ListSorting ballotBoxListSorting = result.getSort();
		assertEquals("title,modificationDate", ballotBoxListSorting.getOrderFieldName());
		assertEquals("ASC,ASC", ballotBoxListSorting.getOrderDirection());

	}
}
