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

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxPage;
import ch.post.it.evoting.backoffice.election.information.binding.service.ElectoralAuthorityAndBallotBoxesBindingService;
import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.commons.locale.impl.LocaleServiceImpl;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.authority.rest.controller.ElectoralAuthorityController;
import ch.post.it.evoting.configuration.core.ballotBox.rest.controller.BallotBoxController;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxListResourceWithPagination;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.ExcludedBallotBoxes;
import ch.post.it.evoting.configuration.core.binding.service.ElectoralAuthorityAndBallotBoxesBindingProxyService;
import ch.post.it.evoting.configuration.core.commons.pagination.ListPagination;
import ch.post.it.evoting.configuration.core.commons.pagination.ListSorting;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;

/**
 * The Class ElectoralAuthorityAndBallotBoxesBindingProxyServiceImplTest.
 */
public class ElectoralAuthorityAndBallotBoxesBindingProxyServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ElectoralAuthorityAndBallotBoxesBindingProxyService classUnderTest = new ElectoralAuthorityAndBallotBoxesBindingProxyServiceImpl();
	/**
	 * The real locale service.
	 */
	private final LocaleService realLocaleService = new LocaleServiceImpl();
	/**
	 * The ballot boxes.
	 */
	final private List<BallotBox> ballotBoxes = new ArrayList<BallotBox>();
	/**
	 * The mock locale service.
	 */
	@Mock
	private LocaleService mockLocaleService;
	/**
	 * The mock electoral authority to ballot boxes binding service.
	 */
	@Mock
	private ElectoralAuthorityAndBallotBoxesBindingService mockElectoralAuthorityToBallotBoxesBindingService;
	/**
	 * The mock electoral authority controller.
	 */
	@Mock
	private ElectoralAuthorityController mockElectoralAuthorityController;
	/**
	 * The mock ballot box controller.
	 */
	@Mock
	private BallotBoxController mockBallotBoxController;
	/**
	 * The pagination info validator.
	 */
	private PaginationInfoValidator paginationInfoValidator;
	/**
	 * The ballot box page.
	 */
	private BallotBoxPage ballotBoxPage;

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

		final BallotBox bb1 = new BallotBox();
		bb1.setId("1");
		bb1.setAlias("Alias1");
		bb1.setStatus(Status.NEW);
		bb1.setDescription("dec1");
		bb1.setLastModified(date.getTime());
		bb1.setTitle("Title 1");
		bb1.setElectionEvent(ee);
		bb1.setDateFrom(date.getTime());
		bb1.setDateTo(date.getTime());
		bb1.setGracePeriod(4444);

		final BallotBox bb2 = new BallotBox();
		bb2.setId("2");
		bb2.setAlias("Alias2");
		bb2.setStatus(Status.NEW);
		bb2.setDescription("dec2");
		bb2.setLastModified(date.getTime());
		bb2.setTitle("Title 2");
		bb2.setElectionEvent(ee);
		bb2.setDateFrom(date.getTime());
		bb2.setDateTo(date.getTime());
		bb2.setGracePeriod(4444);

		ballotBoxes.add(bb1);
		ballotBoxes.add(bb2);

		ballotBoxPage = new BallotBoxPage(0, 1L, 2, 2, 2, ballotBoxes, "1", "title");

		paginationInfoValidator = new PaginationInfoValidator(realLocaleService);

		Whitebox.setInternalState(classUnderTest, "paginationInfoValidator", paginationInfoValidator);

		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test get ballot boxes with pagination for electoral authority happy path test1.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationForElectoralAuthorityHappyPathTest1() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedBallotBoxList = new ArrayList<String>();
		excludedBallotBoxList.add("2");
		excludedBallotBoxList.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedBallotBoxList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		classUnderTest.getNotBoundBallotBoxesWithPaginationForElectoralAuthority("1", excludedBallotBoxes.getExcludedBallotBoxIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallotBoxes();
	}

	/**
	 * Test get ballot boxes with pagination for electoral authority page null.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationForElectoralAuthorityPageNull() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedBallotBoxList = new ArrayList<String>();
		excludedBallotBoxList.add("2");
		excludedBallotBoxList.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedBallotBoxList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		Mockito.when(mockElectoralAuthorityToBallotBoxesBindingService
				.getNotBoundBallotBoxesForElectoralAuthority(Mockito.anyString(), Mockito.anyListOf(String.class), Mockito.anyInt(), Mockito.anyInt(),
						Mockito.anyObject(), Mockito.anyObject())).thenReturn(null);

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getNotBoundBallotBoxesWithPaginationForElectoralAuthority("1", excludedBallotBoxes.getExcludedBallotBoxIds(), paginationInfo);

		/* Verify */
		Mockito.verify(mockLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		Mockito.verify(mockElectoralAuthorityToBallotBoxesBindingService)
				.getNotBoundBallotBoxesForElectoralAuthority(Mockito.anyString(), Mockito.anyListOf(String.class), Mockito.anyInt(), Mockito.anyInt(),
						Mockito.anyObject(), Mockito.anyObject());

		/* Assertions */
		assertEquals(0, result.getEntities().size());
	}

	/**
	 * Test get ballot boxes with pagination for ballot normal multi fields test2.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationForBallotNormalMultiFieldsTest2() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title,modificationdate";
		final String orderDirections = "ASC,DESC";

		final List<String> excludedBallotBoxList = new ArrayList<String>();
		excludedBallotBoxList.add("2");
		excludedBallotBoxList.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedBallotBoxList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getNotBoundBallotBoxesWithPaginationForElectoralAuthority("1", excludedBallotBoxes.getExcludedBallotBoxIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertTest2ForBallotBoxes(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot multi fields missing direction test3.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationForBallotMultiFieldsMissingDirectionTest3() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title,MODIFICATIONDATE";
		final String orderDirections = "ASC";

		final List<String> excludedBallotBoxList = new ArrayList<String>();
		excludedBallotBoxList.add("2");
		excludedBallotBoxList.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedBallotBoxList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getNotBoundBallotBoxesWithPaginationForElectoralAuthority("1", excludedBallotBoxes.getExcludedBallotBoxIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertTest3ForBallotBoxes(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot multi direction missing field test4.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationForBallotMultiDirectionMissingFieldTest4() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC,DESC";

		final List<String> excludedBallotBoxList = new ArrayList<String>();
		excludedBallotBoxList.add("2");
		excludedBallotBoxList.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedBallotBoxList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getNotBoundBallotBoxesWithPaginationForElectoralAuthority("1", excludedBallotBoxes.getExcludedBallotBoxIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);
	}

	/**
	 * Test get ballot boxes with pagination for ballot single field invalid field test5.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationForBallotSingleFieldInvalidFieldTest5() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid";
		final String orderDirections = "DESC";

		final List<String> excludedBallotBoxList = new ArrayList<String>();
		excludedBallotBoxList.add("2");
		excludedBallotBoxList.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedBallotBoxList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getNotBoundBallotBoxesWithPaginationForElectoralAuthority("1", excludedBallotBoxes.getExcludedBallotBoxIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultDESCForBallotBoxes(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot multi fields invalid second field test6.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationForBallotMultiFieldsInvalidSecondFieldTest6() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title, invalid";
		final String orderDirections = "DESC,ASC";

		final List<String> excludedBallotBoxList = new ArrayList<String>();
		excludedBallotBoxList.add("2");
		excludedBallotBoxList.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedBallotBoxList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getNotBoundBallotBoxesWithPaginationForElectoralAuthority("1", excludedBallotBoxes.getExcludedBallotBoxIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultDESCForBallotBoxes(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot multi fields invalid first field test7.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationForBallotMultiFieldsInvalidFirstFieldTest7() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "ASC,DESC";

		final List<String> excludedBallotBoxList = new ArrayList<String>();
		excludedBallotBoxList.add("2");
		excludedBallotBoxList.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedBallotBoxList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getNotBoundBallotBoxesWithPaginationForElectoralAuthority("1", excludedBallotBoxes.getExcludedBallotBoxIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot multi fields invalid first field missing order test8.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationForBallotMultiFieldsInvalidFirstFieldMissingOrderTest8() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "DESC";

		final List<String> excludedBallotBoxList = new ArrayList<String>();
		excludedBallotBoxList.add("2");
		excludedBallotBoxList.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedBallotBoxList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getNotBoundBallotBoxesWithPaginationForElectoralAuthority("1", excludedBallotBoxes.getExcludedBallotBoxIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultDESCForBallotBoxes(result);
	}

	/**
	 * Test get ballot boxes with pagination for ballot multi fields invalid first field missing order test9.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationForBallotMultiFieldsInvalidFirstFieldMissingOrderTest9() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "";

		final List<String> excludedBallotBoxList = new ArrayList<String>();
		excludedBallotBoxList.add("2");
		excludedBallotBoxList.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedBallotBoxList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getNotBoundBallotBoxesWithPaginationForElectoralAuthority("1", excludedBallotBoxes.getExcludedBallotBoxIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot multi fields invalid first field null order test10.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationForBallotMultiFieldsInvalidFirstFieldNullOrderTest10() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = null;

		final List<String> excludedBallotBoxList = new ArrayList<String>();
		excludedBallotBoxList.add("2");
		excludedBallotBoxList.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedBallotBoxList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getNotBoundBallotBoxesWithPaginationForElectoralAuthority("1", excludedBallotBoxes.getExcludedBallotBoxIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot multi fields null field test11.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationForBallotMultiFieldsNullFieldTest11() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = null;
		final String orderDirections = "ASC";

		final List<String> excludedBallotBoxList = new ArrayList<String>();
		excludedBallotBoxList.add("2");
		excludedBallotBoxList.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedBallotBoxList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getNotBoundBallotBoxesWithPaginationForElectoralAuthority("1", excludedBallotBoxes.getExcludedBallotBoxIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot multi fields missing field test12.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationForBallotMultiFieldsMissingFieldTest12() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "";
		final String orderDirections = "ASC";

		final List<String> excludedBallotBoxList = new ArrayList<String>();
		excludedBallotBoxList.add("2");
		excludedBallotBoxList.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedBallotBoxList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getNotBoundBallotBoxesWithPaginationForElectoralAuthority("1", excludedBallotBoxes.getExcludedBallotBoxIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result); /* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot both field direction null test15.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationForBallotBothFieldDirectionNullTest15() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = null;
		final String orderDirections = null;

		final List<String> excludedBallotBoxList = new ArrayList<String>();
		excludedBallotBoxList.add("2");
		excludedBallotBoxList.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedBallotBoxList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getNotBoundBallotBoxesWithPaginationForElectoralAuthority("1", excludedBallotBoxes.getExcludedBallotBoxIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result); /* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot negativepage numberest16t.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationForBallotNegativepageNumberest16t() {

		/* Prepare Data */
		final String pageNumber = "-1";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedBallotBoxList = new ArrayList<String>();
		excludedBallotBoxList.add("2");
		excludedBallotBoxList.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedBallotBoxList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getNotBoundBallotBoxesWithPaginationForElectoralAuthority("1", excludedBallotBoxes.getExcludedBallotBoxIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result); /* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);
	}

	/**
	 * Test get ballot boxes with pagination for ballot negative page size test17.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationForBallotNegativePageSizeTest17() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "-5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedBallotBoxList = new ArrayList<String>();
		excludedBallotBoxList.add("2");
		excludedBallotBoxList.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedBallotBoxList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getNotBoundBallotBoxesWithPaginationForElectoralAuthority("1", excludedBallotBoxes.getExcludedBallotBoxIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result); /* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);
	}

	/**
	 * Test get ballot boxes with pagination for ballot nullpage number test18.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationForBallotNullpageNumberTest18() {

		/* Prepare Data */
		final String pageNumber = null;
		final String pageSize = "-5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedBallotBoxList = new ArrayList<String>();
		excludedBallotBoxList.add("2");
		excludedBallotBoxList.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedBallotBoxList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getNotBoundBallotBoxesWithPaginationForElectoralAuthority("1", excludedBallotBoxes.getExcludedBallotBoxIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result); /* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);
	}

	/**
	 * Test get ballot boxes with pagination for ballot null page size test19.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationForBallotNullPageSizeTest19() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = null;
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedBallotBoxList = new ArrayList<String>();
		excludedBallotBoxList.add("2");
		excludedBallotBoxList.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedBallotBoxList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getNotBoundBallotBoxesWithPaginationForElectoralAuthority("1", excludedBallotBoxes.getExcludedBallotBoxIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result); /* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);
	}

	/**
	 * Test get ballot boxes with pagination for ballot bigpage number test20.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationForBallotBigpageNumberTest20() {

		/* Prepare Data */
		final String pageNumber = "1834589347580934905703427570423756846704754075895656765";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedBallotBoxList = new ArrayList<String>();
		excludedBallotBoxList.add("2");
		excludedBallotBoxList.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedBallotBoxList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getNotBoundBallotBoxesWithPaginationForElectoralAuthority("1", excludedBallotBoxes.getExcludedBallotBoxIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result); /* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);
	}

	/**
	 * Test get ballot boxes with pagination for ballot invalidpage number test21.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationForBallotInvalidpageNumberTest21() {

		/* Prepare Data */
		final String pageNumber = "dfs";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedBallotBoxList = new ArrayList<String>();
		excludedBallotBoxList.add("2");
		excludedBallotBoxList.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedBallotBoxList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getNotBoundBallotBoxesWithPaginationForElectoralAuthority("1", excludedBallotBoxes.getExcludedBallotBoxIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result); /* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);
	}

	/**
	 * Test get ballot boxes with pagination for ballot big page size test22.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationForBallotBigPageSizeTest22() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "1834589347580934905703427570423756846704754075895656765";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedBallotBoxList = new ArrayList<String>();
		excludedBallotBoxList.add("2");
		excludedBallotBoxList.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedBallotBoxList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getNotBoundBallotBoxesWithPaginationForElectoralAuthority("1", excludedBallotBoxes.getExcludedBallotBoxIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result); /* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);
	}

	/**
	 * Test get ballot boxes with pagination for ballot invalid page size test23.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationForBallotInvalidPageSizeTest23() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "sdfd";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedBallotBoxList = new ArrayList<String>();
		excludedBallotBoxList.add("2");
		excludedBallotBoxList.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedBallotBoxList);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getNotBoundBallotBoxesWithPaginationForElectoralAuthority("1", excludedBallotBoxes.getExcludedBallotBoxIds(), paginationInfo);

		/* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result); /* Verify */
		verifyCommonMocksForBallotBoxes();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);
	}

	/**
	 * Execute common mocks for ballotBoxes.
	 */
	private void executeCommonMocksForBallotBoxes() {

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		Mockito.when(mockElectoralAuthorityToBallotBoxesBindingService
				.getNotBoundBallotBoxesForElectoralAuthority(Mockito.anyString(), Mockito.anyListOf(String.class), Mockito.anyInt(), Mockito.anyInt(),
						Mockito.anyObject(), Mockito.anyObject())).thenReturn(ballotBoxPage);
	}

	/**
	 * Verify common mocks for ballotBoxes.
	 */
	private void verifyCommonMocksForBallotBoxes() {

		Mockito.verify(mockLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		Mockito.verify(mockElectoralAuthorityToBallotBoxesBindingService)
				.getNotBoundBallotBoxesForElectoralAuthority(Mockito.anyString(), Mockito.anyListOf(String.class), Mockito.anyInt(), Mockito.anyInt(),
						Mockito.anyObject(), Mockito.anyObject());
	}

	/**
	 * Assert common for ballotBoxes.
	 *
	 * @param ballotBoxListResourceWithPagination the ballotBox list resource with pagination
	 */
	@SuppressWarnings("unchecked")
	private void assertCommonForBallotBoxes(final BallotBoxListResourceWithPagination ballotBoxListResourceWithPagination) {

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

		assertThat(ballotBoxListResourceWithPagination.getEntities(),
				hasItems(hasProperty("electionEventId", is("1")), hasProperty("electionEventId", is("1"))));

		final ListPagination constestListPagination = ballotBoxListResourceWithPagination.getPagination();

		assertEquals("title", ballotBoxListResourceWithPagination.getElectionEventTitle());

		assertEquals(1, constestListPagination.getCount());
		assertEquals(5, constestListPagination.getLimit());
		assertEquals(0, constestListPagination.getOffset());
	}

	/**
	 * Assert default asc for ballotBoxes.
	 *
	 * @param result the result
	 */
	private void assertDefaultASCForBallotBoxes(final BallotBoxListResourceWithPagination result) {
		final ListSorting ballotBoxListSorting = result.getSort();
		assertEquals("title", ballotBoxListSorting.getOrderFieldName());
		assertEquals("ASC", ballotBoxListSorting.getOrderDirection());
	}

	/**
	 * Assert default desc for ballotBoxes.
	 *
	 * @param result the result
	 */
	private void assertDefaultDESCForBallotBoxes(final BallotBoxListResourceWithPagination result) {
		final ListSorting ballotBoxListSorting = result.getSort();
		assertEquals("title", ballotBoxListSorting.getOrderFieldName());
		assertEquals("DESC", ballotBoxListSorting.getOrderDirection());
	}

	/**
	 * Assert test2 for ballotBoxes.
	 *
	 * @param result the result
	 */
	private void assertTest2ForBallotBoxes(final BallotBoxListResourceWithPagination result) {
		final ListSorting ballotBoxListSorting = result.getSort();
		assertEquals("title,modificationDate", ballotBoxListSorting.getOrderFieldName());
		assertEquals("ASC,DESC", ballotBoxListSorting.getOrderDirection());
	}

	/**
	 * Assert test3 for ballotBoxes.
	 *
	 * @param result the result
	 */
	private void assertTest3ForBallotBoxes(final BallotBoxListResourceWithPagination result) {
		final ListSorting ballotBoxListSorting = result.getSort();
		assertEquals("title,modificationDate", ballotBoxListSorting.getOrderFieldName());
		assertEquals("ASC,ASC", ballotBoxListSorting.getOrderDirection());

	}
}
