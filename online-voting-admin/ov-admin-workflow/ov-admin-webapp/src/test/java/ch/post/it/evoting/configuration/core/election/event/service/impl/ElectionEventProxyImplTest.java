/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.election.event.service.impl;

import static org.hamcrest.CoreMatchers.hasItems;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.beans.HasPropertyWithValue.hasProperty;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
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
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.commons.locale.impl.LocaleServiceImpl;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.BusinessObjectCounters;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateElectionEventResponse;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateUpdateElectionEventRequest;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventOverview;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventPage;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.backoffice.election.information.settings.service.bean.GeneralSettingsData;
import ch.post.it.evoting.configuration.core.commons.error.CustomAbstractBindingResult;
import ch.post.it.evoting.configuration.core.commons.pagination.ListPagination;
import ch.post.it.evoting.configuration.core.commons.pagination.ListSorting;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;
import ch.post.it.evoting.configuration.core.election.event.rest.controller.ElectionEventController;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.ElectionEventListResource;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.ElectionEventListResourceWithPagination;
import ch.post.it.evoting.configuration.core.election.event.service.ElectionEventProxy;

/**
 * The Class ElectionEventProxyImplTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ ElectionEventProxyImpl.class })
public class ElectionEventProxyImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ElectionEventProxy classUnderTest = new ElectionEventProxyImpl();
	/**
	 * The real locale service.
	 */
	private final LocaleService realLocaleService = new LocaleServiceImpl();
	/**
	 * The events.
	 */
	private final List<ElectionEvent> events = new ArrayList<ElectionEvent>();
	/**
	 * The mocked election event service.
	 */
	@Mock
	private ElectionEventService mockedElectionEventService;
	/**
	 * The mocked locale service.
	 */
	@Mock
	private LocaleService mockedLocaleService;
	/**
	 * The mocked election event controller.
	 */
	@Mock
	private ElectionEventController mockedElectionEventController;
	/**
	 * The get election event validator.
	 */
	private PaginationInfoValidator paginationInfoValidator;
	/**
	 * The mocked custom abstract binding result.
	 */
	@Mock
	private CustomAbstractBindingResult mockedCustomAbstractBindingResult;
	/**
	 * The election event overview.
	 */
	@Mock
	private ElectionEventOverview mockElectionEventOverview;
	/**
	 * The create election event request validator.
	 */
	@Mock
	private ElectionEventDataValidator mockElectionEventDataValidator;
	@Mock
	private GeneralSettingsService mockGeneralSettingsService;
	/**
	 * The election events page.
	 */
	private ElectionEventPage electionEventsPage;
	/**
	 * The election event overview validator.
	 */
	private ElectionEventOverviewValidator electionEventOverviewValidator;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {

		final Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1);

		final Calendar dateFrom = Calendar.getInstance();
		date.set(2016, 0, 1);

		final Calendar dateTo = Calendar.getInstance();
		date.set(2017, 0, 1);

		final ElectionEvent e1 = new ElectionEvent();
		e1.setId("1");
		e1.setAlias("Alias1");
		e1.setStatus(Status.NEW);
		e1.setDescription("dec1");
		e1.setCreated(date.getTime());
		e1.setLastModified(date.getTime());
		e1.setDateFrom(dateFrom.getTime());
		e1.setDateTo(dateTo.getTime());
		e1.setTitle("Title 1");
		e1.setGracePeriod(5555);

		final ElectionEvent e2 = new ElectionEvent();
		e2.setId("2");
		e2.setAlias("Alias2");
		e2.setStatus(Status.NEW);
		e2.setDescription("dec2");
		e2.setCreated(date.getTime());
		e2.setLastModified(date.getTime());
		e2.setDateFrom(dateFrom.getTime());
		e2.setDateTo(dateTo.getTime());
		e2.setTitle("Title 2");
		e2.setGracePeriod(5555);

		events.add(e1);
		events.add(e2);

		electionEventsPage = new ElectionEventPage(0, 1, 2L, 2, 2, events);

		paginationInfoValidator = new PaginationInfoValidator(realLocaleService);

		Whitebox.setInternalState(classUnderTest, "paginationInfoValidator", paginationInfoValidator);

		electionEventOverviewValidator = new ElectionEventOverviewValidator();

		Whitebox.setInternalState(classUnderTest, "electionEventOverviewValidator", electionEventOverviewValidator);

		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test get election events normal test1.
	 */
	@Test
	public void testGetElectionEventsWithPaginationNormalTest1() {

		/* Prepare Data */
		final String offset = "0";
		final String limit = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest.getElectionEventsWithPagination(paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result);
	}

	/**
	 * Test get election events page null.
	 */
	@Test
	public void testGetElectionEventsWithPaginationPageNull() {

		/* Prepare Data */
		final String offset = "0";
		final String limit = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		Mockito.when(mockedLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		Mockito.when(mockedElectionEventService.getElectionEvents(Mockito.anyInt(), Mockito.anyInt(), Mockito.anyObject(), Mockito.anyObject()))
				.thenReturn(null);

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest.getElectionEventsWithPagination(paginationInfo);

		/* Verify */
		Mockito.verify(mockedLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		Mockito.verify(mockedElectionEventService).getElectionEvents(Mockito.anyInt(), Mockito.anyInt(), Mockito.anyObject(), Mockito.anyObject());

		/* Assertions */
		assertEquals(0, result.getEntities().size());
	}

	/**
	 * Test get election events normal multi fields test2.
	 */
	@Test
	public void testGetElectionEventsWithPaginationNormalMultiFieldsTest2() {

		/* Prepare Data */
		final String offset = "0";
		final String limit = "5";
		final String orderFieldNames = "title,modificationDate";
		final String orderDirections = "ASC,DESC";

		final PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest.getElectionEventsWithPagination(paginationInfo);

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
	public void testGetElectionEventsWithPaginationMultiFieldsMissingDirectionTest3() {

		/* Prepare Data */
		final String offset = "0";
		final String limit = "5";
		final String orderFieldNames = "title,modificationDate";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest.getElectionEventsWithPagination(paginationInfo);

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
	public void testGetElectionEventsWithPaginationMultiDirectionMissingFieldTest4() {

		/* Prepare Data */
		final String offset = "0";
		final String limit = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC,DESC";

		final PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest.getElectionEventsWithPagination(paginationInfo);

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
	public void testGetElectionEventsWithPaginationSingleFieldInvalidFieldTest5() {

		/* Prepare Data */
		final String offset = "0";
		final String limit = "5";
		final String orderFieldNames = "invalid";
		final String orderDirections = "DESC";

		final PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest.getElectionEventsWithPagination(paginationInfo);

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
	public void testGetElectionEventsWithPaginationMultiFieldsInvalidSecondFieldTest6() {

		/* Prepare Data */
		final String offset = "0";
		final String limit = "5";
		final String orderFieldNames = "title, invalid";
		final String orderDirections = "DESC,ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest.getElectionEventsWithPagination(paginationInfo);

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
	public void testGetElectionEventsWithPaginationMultiFieldsInvalidFirstFieldTest7() {

		/* Prepare Data */
		final String offset = "0";
		final String limit = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "ASC,DESC";

		final PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest.getElectionEventsWithPagination(paginationInfo);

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
	public void testGetElectionEventsWithPaginationMultiFieldsInvalidFirstFieldMissingOrderTest8() {

		/* Prepare Data */
		final String offset = "0";
		final String limit = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "DESC";

		final PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest.getElectionEventsWithPagination(paginationInfo);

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
	public void testGetElectionEventsWithPaginationMultiFieldsInvalidFirstFieldMissingOrderTest9() {

		/* Prepare Data */
		final String offset = "0";
		final String limit = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "";

		final PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest.getElectionEventsWithPagination(paginationInfo);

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
	public void testGetElectionEventsWithPaginationMultiFieldsInvalidFirstFieldNullOrderTest10() {

		/* Prepare Data */
		final String offset = "0";
		final String limit = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = null;

		final PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest.getElectionEventsWithPagination(paginationInfo);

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
	public void testGetElectionEventsWithPaginationMultiFieldsNullFieldTest11() {

		/* Prepare Data */
		final String offset = "0";
		final String limit = "5";
		final String orderFieldNames = null;
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest.getElectionEventsWithPagination(paginationInfo);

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
	public void testGetElectionEventsWithPaginationMultiFieldsMissingFieldTest12() {

		/* Prepare Data */
		final String offset = "0";
		final String limit = "5";
		final String orderFieldNames = "";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest.getElectionEventsWithPagination(paginationInfo);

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
	public void testGetElectionEventsWithPaginationBothFieldDirectionNullTest15() {

		/* Prepare Data */
		final String offset = "0";
		final String limit = "5";
		final String orderFieldNames = null;
		final String orderDirections = null;

		final PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest.getElectionEventsWithPagination(paginationInfo);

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
	public void testGetElectionEventsWithPaginationNegativeOffseTest16t() {

		/* Prepare Data */
		final String offset = "-1";
		final String limit = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest.getElectionEventsWithPagination(paginationInfo);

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
	public void testGetElectionEventsWithPaginationNegativeLimitTest17() {

		/* Prepare Data */
		final String offset = "0";
		final String limit = "-5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest.getElectionEventsWithPagination(paginationInfo);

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
	public void testGetElectionEventsWithPaginationNullOffsetTest18() {

		/* Prepare Data */
		final String offset = null;
		final String limit = "-5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest.getElectionEventsWithPagination(paginationInfo);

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
	public void testGetElectionEventsWithPaginationNullLimitTest19() {

		/* Prepare Data */
		final String offset = "0";
		final String limit = null;
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest.getElectionEventsWithPagination(paginationInfo);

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
	public void testGetElectionEventsWithPaginationBigOffsetTest20() {

		/* Prepare Data */
		final String offset = "1834589347580934905703427570423756846704754075895656765";
		final String limit = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest.getElectionEventsWithPagination(paginationInfo);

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
	public void testGetElectionEventsWithPaginationInvalidOffsetTest21() {

		/* Prepare Data */
		final String offset = "dfs";
		final String limit = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest.getElectionEventsWithPagination(paginationInfo);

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
	public void testGetElectionEventsWithPaginationBigLimitTest22() {

		/* Prepare Data */
		final String offset = "0";
		final String limit = "1834589347580934905703427570423756846704754075895656765";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest.getElectionEventsWithPagination(paginationInfo);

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
	public void testGetElectionEventsWithPaginationInvalidLimitTest23() {

		/* Prepare Data */
		final String offset = "0";
		final String limit = "sdfd";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(offset, limit, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectionEventListResourceWithPagination result = classUnderTest.getElectionEventsWithPagination(paginationInfo);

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
	 * Testcreate election event happy path1.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testCreateElectionEventHappyPath1() throws Exception {

		/* Prepare Data */
		final CreateUpdateElectionEventRequest requestData = new CreateUpdateElectionEventRequest();
		requestData.setTitle("Title");
		requestData.setDescription("Description");
		requestData.setDateFrom("12/12/2012 12:12");
		requestData.setDateTo("12/12/2013 12:12");
		requestData.setGracePeriod("5555");

		final CreateElectionEventResponse response = new CreateElectionEventResponse();
		response.setId("1");

		final GeneralSettingsData generalSettingsData = new GeneralSettingsData();
		generalSettingsData.setGeneralSettings(new GeneralSettings());

		/* Expectations */
		PowerMockito.whenNew(CustomAbstractBindingResult.class).withArguments("CustomBinding").thenReturn(mockedCustomAbstractBindingResult);

		Mockito.when(mockedCustomAbstractBindingResult.hasFieldErrors()).thenReturn(false);

		Mockito.when(mockedLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		Mockito.when(mockedElectionEventService.createElectionEvent(requestData, Locale.UK.toLanguageTag())).thenReturn(response);

		Mockito.when(mockGeneralSettingsService.getGeneralSettings()).thenReturn(generalSettingsData);

		/* Execution */
		classUnderTest.createElectionEvent(requestData);

		/* Verify */
		PowerMockito.verifyNew(CustomAbstractBindingResult.class).withArguments("CustomBinding");

		// Mockito.verify(mockedCreateElectionEventRequestValidator)
		// .validate(requestData, mockedCustomAbstractBindingResult);

		Mockito.verify(mockedCustomAbstractBindingResult).hasFieldErrors();

		Mockito.verify(mockedLocaleService).getCurrentUserLocale();

		Mockito.verify(mockedElectionEventService).createElectionEvent(requestData, Locale.UK.toLanguageTag());
	}

	/**
	 * Test get election event happy path1.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testGetElectionEventHappyPath1() throws Exception {
		/* Prepare Data */
		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		final Date date = new Date();
		electionEvent.setAlias("alias");
		electionEvent.setCreated(date);
		electionEvent.setDateFrom(date);
		electionEvent.setDateTo(date);
		electionEvent.setGracePeriod(5555);
		electionEvent.setDescription("desc");
		electionEvent.setLastModified(date);
		electionEvent.setId("100");
		electionEvent.setStatus(Status.NEW);
		electionEventData.getElectionEvents().add(electionEvent);

		/* Expectations */
		Mockito.when(mockedElectionEventService.getElectionEventById("100")).thenReturn(electionEventData);

		Mockito.when(mockedLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		/* Execution */
		final ElectionEventListResource electionEventListResource = classUnderTest.getElectionEvents("id", "100");

		/* Verify */
		Mockito.verify(mockedElectionEventService, Mockito.times(1)).getElectionEventById("100");

		Mockito.verify(mockedLocaleService, Mockito.times(1)).getCurrentUserLocale();

		assertNotNull(electionEventListResource);
		assertEquals("alias", electionEventListResource.getEntities().get(0).getAlias());
		assertEquals("desc", electionEventListResource.getEntities().get(0).getDescription());
		assertEquals("100", electionEventListResource.getEntities().get(0).getResourceId());
		assertEquals("New", electionEventListResource.getEntities().get(0).getStatus());
	}

	/**
	 * Test update election event happy path1.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testUpdateElectionEventHappyPath1() throws Exception {
		/* Prepare Data */
		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		final Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1, 14, 30);
		electionEvent.setAlias("alias");
		electionEvent.setCreated(date.getTime());
		electionEvent.setTitle("title");
		electionEvent.setDateFrom(date.getTime());
		electionEvent.setDateTo(date.getTime());
		electionEvent.setGracePeriod(5555);
		electionEvent.setDescription("desc");
		electionEvent.setLastModified(date.getTime());
		electionEvent.setId("100");
		electionEvent.setStatus(Status.NEW);
		electionEventData.getElectionEvents().add(electionEvent);

		final CreateUpdateElectionEventRequest requestData = new CreateUpdateElectionEventRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setDateFrom("01/01/2015 14:30");
		requestData.setDateTo("01/01/2016 14:30");
		requestData.setGracePeriod("5555");

		/* Expectations */
		Mockito.when(mockedElectionEventService.updateElectionEventById(requestData, "100", "en-GB")).thenReturn(electionEventData);

		Mockito.when(mockedLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		/* Execution */
		final ElectionEventListResource electionEventListResource = classUnderTest.updateElectionEvents(requestData, "id", "100");

		/* Verify */
		Mockito.verify(mockedLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		Mockito.verify(mockedElectionEventService, Mockito.times(1)).updateElectionEventById(requestData, "100", "en-GB");

		assertNotNull(electionEventListResource);
		assertEquals("alias", electionEventListResource.getEntities().get(0).getAlias());
		assertEquals("desc", electionEventListResource.getEntities().get(0).getDescription());
		assertEquals("100", electionEventListResource.getEntities().get(0).getResourceId());
		assertEquals("New", electionEventListResource.getEntities().get(0).getStatus());
	}

	/**
	 * Test update election event wrong field.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testUpdateElectionEventWrongField() throws Exception {
		/* Prepare Data */
		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		final Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1, 14, 30);
		electionEvent.setAlias("alias");
		electionEvent.setCreated(date.getTime());
		electionEvent.setTitle("title");
		electionEvent.setDateFrom(date.getTime());
		electionEvent.setDateTo(date.getTime());
		electionEvent.setGracePeriod(5555);
		electionEvent.setDescription("desc");
		electionEvent.setLastModified(date.getTime());
		electionEvent.setId("100");
		electionEvent.setStatus(Status.NEW);
		electionEventData.getElectionEvents().add(electionEvent);

		final CreateUpdateElectionEventRequest requestData = new CreateUpdateElectionEventRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setDateFrom("01/01/2015 14:30");
		requestData.setDateTo("01/01/2015 14:30");
		requestData.setGracePeriod("5555");

		/* Execution */
		final ElectionEventListResource electionEventListResource = classUnderTest.updateElectionEvents(requestData, "WRONG", "100");

		/* Verify */
		assertNotNull(electionEventListResource);
		assertEquals("election.event.id.field.not.supported", electionEventListResource.getErrors().get(0).getCode());
		assertEquals("ElectionEvent", electionEventListResource.getErrors().get(0).getResource());
		assertEquals("WRONG", electionEventListResource.getErrors().get(0).getField());
	}

	/**
	 * Test get election event not selectable field path1.
	 */
	@Test
	public void testGetElectionEventNotSelectableFieldTest1() {

		/* Execution */
		final ElectionEventListResource electionEventListResource = classUnderTest.getElectionEvents("wrongField", "100");

		assertNotNull(electionEventListResource);
		assertEquals("election.event.id.field.not.supported", electionEventListResource.getErrors().get(0).getCode());
		assertEquals("wrongField", electionEventListResource.getErrors().get(0).getField());
		assertEquals("ElectionEvent", electionEventListResource.getErrors().get(0).getResource());
	}

	/**
	 * Test get election event overview no errors.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testGetElectionEventOverviewNoErrors() throws Exception {
		/* Preparation */
		final String electionEventId = "1";
		final String title = "Paris Elections 2015";

		final ElectionEventOverview electionEventOverview = new ElectionEventOverview();

		final BusinessObjectCounters businessObjectCounters = new BusinessObjectCounters();

		businessObjectCounters.setBallotsCount(11);
		businessObjectCounters.setBallotBoxesCount(22);
		businessObjectCounters.setVotationsCount(33);
		businessObjectCounters.setVotingCardSetsCount(44);
		businessObjectCounters.setVotingCardsCount(55);
		businessObjectCounters.setElectionAuthoritiesCount(66);
		businessObjectCounters.setReportsCount(77);

		electionEventOverview.setTitle(title);
		electionEventOverview.setCounters(businessObjectCounters);

		/* Expectations */
		when(mockedElectionEventService.getElectionEventOverview(electionEventId)).thenReturn(electionEventOverview);

		/* Execution */
		classUnderTest.getElectionEventOverview(electionEventId);

		/* Verify */
		assertNull(electionEventOverview.getMessage());
	}

	/**
	 * Test get election event overview with errors.
	 */
	@Test
	public void testGetElectionEventOverviewWithErrors() {
		/* Preparation */
		final String electionEventId = "1";
		final String title = "Paris Elections 2015";

		final ElectionEventOverview electionEventOverview = new ElectionEventOverview();

		final BusinessObjectCounters businessObjectCounters = new BusinessObjectCounters();

		businessObjectCounters.setBallotsCount(-11); // negative count
		businessObjectCounters.setBallotBoxesCount(22);

		electionEventOverview.setTitle(title);
		electionEventOverview.setCounters(businessObjectCounters);

		/* Expectations */
		when(mockedElectionEventService.getElectionEventOverview(electionEventId)).thenReturn(electionEventOverview);

		/* Execution */
		final ElectionEventOverview electionEventOverviewNew = classUnderTest.getElectionEventOverview(electionEventId);

		/* Verification */
		assertEquals("Invalid election event counters request.", electionEventOverviewNew.getMessage());
	}

	/**
	 * Assert common.
	 *
	 * @param electionEventListResource the election event list resource
	 */
	@SuppressWarnings("unchecked")
	private void assertCommon(final ElectionEventListResourceWithPagination electionEventListResource) {

		assertEquals(2, electionEventListResource.getEntities().size());

		assertThat(electionEventListResource.getEntities(), hasItems(hasProperty("resourceId", is("1")), hasProperty("resourceId", is("2"))));

		assertThat(electionEventListResource.getEntities(), hasItems(hasProperty("title", is("Title 1")), hasProperty("title", is("Title 2"))));

		assertThat(electionEventListResource.getEntities(), hasItems(hasProperty("alias", is("Alias1")), hasProperty("alias", is("Alias2"))));

		assertThat(electionEventListResource.getEntities(), hasItems(hasProperty("status", is("New")), hasProperty("status", is("New"))));

		assertThat(electionEventListResource.getEntities(), hasItems(hasProperty("description", is("dec1")), hasProperty("description", is("dec2"))));

		final ListPagination electionEventListPagination = electionEventListResource.getPagination();

		assertEquals(2, electionEventListPagination.getCount());
		assertEquals(5, electionEventListPagination.getLimit());
		assertEquals(0, electionEventListPagination.getOffset());
	}

	/**
	 * Assert test2.
	 *
	 * @param result the result
	 */
	private void assertTest2(final ElectionEventListResourceWithPagination result) {
		final ListSorting electionEventListSorting = result.getSort();
		assertEquals("title,modificationDate", electionEventListSorting.getOrderFieldName());
		assertEquals("ASC,DESC", electionEventListSorting.getOrderDirection());
	}

	/**
	 * Assert test3.
	 *
	 * @param result the result
	 */
	private void assertTest3(final ElectionEventListResourceWithPagination result) {
		final ListSorting electionEventListSorting = result.getSort();
		assertEquals("title,modificationDate", electionEventListSorting.getOrderFieldName());
		assertEquals("ASC,ASC", electionEventListSorting.getOrderDirection());

	}

	/**
	 * Assert default desc.
	 *
	 * @param result the result
	 */
	private void assertDefaultDESC(final ElectionEventListResourceWithPagination result) {
		final ListSorting electionEventListSorting = result.getSort();
		assertEquals("title", electionEventListSorting.getOrderFieldName());
		assertEquals("DESC", electionEventListSorting.getOrderDirection());
	}

	/**
	 * Assert default asc.
	 *
	 * @param result the result
	 */
	private void assertDefaultASC(final ElectionEventListResourceWithPagination result) {
		final ListSorting electionEventListSorting = result.getSort();
		assertEquals("title", electionEventListSorting.getOrderFieldName());
		assertEquals("ASC", electionEventListSorting.getOrderDirection());
	}

	/**
	 * Execute common mocks.
	 */
	private void executeCommonMocks() {

		Mockito.when(mockedLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		Mockito.when(mockedElectionEventService.getElectionEvents(Mockito.anyInt(), Mockito.anyInt(), Mockito.anyObject(), Mockito.anyObject()))
				.thenReturn(electionEventsPage);
	}

	/**
	 * Verify common mocks.
	 */
	private void verifyCommonMocks() {

		Mockito.verify(mockedLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		Mockito.verify(mockedElectionEventService).getElectionEvents(Mockito.anyInt(), Mockito.anyInt(), Mockito.anyObject(), Mockito.anyObject());
	}

}
