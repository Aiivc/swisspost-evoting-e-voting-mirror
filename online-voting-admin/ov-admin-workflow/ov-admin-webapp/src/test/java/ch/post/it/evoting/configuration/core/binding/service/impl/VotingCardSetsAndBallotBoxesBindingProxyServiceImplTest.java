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

import ch.post.it.evoting.backoffice.election.information.binding.service.VotingCardSetsAndBallotBoxesBindingService;
import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.commons.locale.impl.LocaleServiceImpl;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.VotingCardSetPage;
import ch.post.it.evoting.configuration.core.ballot.rest.controller.BallotController;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.ExcludedBallotBoxes;
import ch.post.it.evoting.configuration.core.binding.service.VotingCardSetsAndBallotBoxesBindingProxyService;
import ch.post.it.evoting.configuration.core.commons.pagination.ListPagination;
import ch.post.it.evoting.configuration.core.commons.pagination.ListSorting;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;
import ch.post.it.evoting.configuration.core.votingCardSet.rest.controller.VotingCardSetController;
import ch.post.it.evoting.configuration.core.votingCardSet.rest.resource.VotingCardSetListResourceWithPagination;

/**
 * The Class VotingCardSetsAndBallotBoxesBindingProxyServiceImplTest.
 */
public class VotingCardSetsAndBallotBoxesBindingProxyServiceImplTest {
	/**
	 * The class under test.
	 */
	@InjectMocks
	private final VotingCardSetsAndBallotBoxesBindingProxyService classUnderTest = new VotingCardSetsAndBallotBoxesBindingProxyServiceImpl();
	/**
	 * The real locale service.
	 */
	private final LocaleService realLocaleService = new LocaleServiceImpl();
	/**
	 * The ballot boxes.
	 */
	final private List<VotingCardSet> votingCardSet = new ArrayList<VotingCardSet>();
	/**
	 * The mock locale service.
	 */
	@Mock
	private LocaleService mockLocaleService;
	/**
	 * The mock ballot to ballot boxes binding service.
	 */
	@Mock
	private VotingCardSetsAndBallotBoxesBindingService mockVotingCardSetsBallotBoxesBindingService;
	/**
	 * The mock ballot controller.
	 */
	@Mock
	private BallotController mockBallotController;
	/**
	 * The mock ballot box controller.
	 */
	@Mock
	private VotingCardSetController mockVotingCardSetController;
	/**
	 * The pagination info validator.
	 */
	private PaginationInfoValidator paginationInfoValidator;
	private VotingCardSetPage votingCardSetPage;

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

		final VotingCardSet vcs1 = new VotingCardSet();
		vcs1.setId("1");
		vcs1.setAlias("Alias1");
		vcs1.setStatus(Status.NEW);
		vcs1.setDescription("dec1");
		vcs1.setLastModified(date.getTime());
		vcs1.setTitle("Title 1");
		vcs1.setElectionEvent(ee);
		vcs1.setRequestedVotingCardsNumber(1000);

		final VotingCardSet vcs2 = new VotingCardSet();
		vcs2.setId("2");
		vcs2.setAlias("Alias2");
		vcs2.setStatus(Status.NEW);
		vcs2.setDescription("dec2");
		vcs2.setLastModified(date.getTime());
		vcs2.setTitle("Title 2");
		vcs2.setElectionEvent(ee);
		vcs2.setRequestedVotingCardsNumber(1000);

		votingCardSet.add(vcs1);
		votingCardSet.add(vcs2);

		votingCardSetPage = new VotingCardSetPage(0, 1L, 2, 2, 2, votingCardSet, "1", "title");

		paginationInfoValidator = new PaginationInfoValidator(realLocaleService);

		Whitebox.setInternalState(classUnderTest, "paginationInfoValidator", paginationInfoValidator);

		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test get ballot boxes with pagination for ballot happy path test1.
	 */
	@Test
	public void testGetVotingCardSetWithPaginationForBallotHappyPathTest1() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedVotingCardSetIds = new ArrayList<String>();
		excludedVotingCardSetIds.add("2");
		excludedVotingCardSetIds.add("3");

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		classUnderTest.getNotBoundVotingCardSetsForBallotBox("1", excludedVotingCardSetIds, paginationInfo);

		/* Verify */
		verifyCommonMocksForVotingCardSets();
	}

	/**
	 * Test get ballot boxes with pagination for ballot ballot page null.
	 */
	@Test
	public void testGetVotingCardSetWithPaginationForBallotBallotPageNull() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedVotingCardSetIds = new ArrayList<String>();
		excludedVotingCardSetIds.add("2");
		excludedVotingCardSetIds.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedVotingCardSetIds);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		Mockito.when(mockVotingCardSetsBallotBoxesBindingService
				.getNotBoundVotingCardsForBallotBox(Mockito.anyString(), Mockito.anyListOf(String.class), Mockito.anyInt(), Mockito.anyInt(),
						Mockito.anyObject(), Mockito.anyObject())).thenReturn(null);

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest
				.getNotBoundVotingCardSetsForBallotBox("1", excludedVotingCardSetIds, paginationInfo);

		/* Verify */
		Mockito.verify(mockLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		Mockito.verify(mockVotingCardSetsBallotBoxesBindingService)
				.getNotBoundVotingCardsForBallotBox(Mockito.anyString(), Mockito.anyListOf(String.class), Mockito.anyInt(), Mockito.anyInt(),
						Mockito.anyObject(), Mockito.anyObject());

		/* Assertions */
		assertEquals(0, result.getEntities().size());
	}

	/**
	 * Test get ballot boxes with pagination for ballot normal multi fields test2.
	 */
	@Test
	public void testGetVotingCardSetWithPaginationForBallotNormalMultiFieldsTest2() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title,modificationdate";
		final String orderDirections = "ASC,DESC";

		final List<String> excludedVotingCardSetIds = new ArrayList<String>();
		excludedVotingCardSetIds.add("2");
		excludedVotingCardSetIds.add("3");

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest
				.getNotBoundVotingCardSetsForBallotBox("1", excludedVotingCardSetIds, paginationInfo);

		/* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertTest2ForBallotBoxes(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot multi fields missing direction test3.
	 */
	@Test
	public void testGetVotingCardSetWithPaginationForBallotMultiFieldsMissingDirectionTest3() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title,MODIFICATIONDATE";
		final String orderDirections = "ASC";

		final List<String> excludedVotingCardSetIds = new ArrayList<String>();
		excludedVotingCardSetIds.add("2");
		excludedVotingCardSetIds.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedVotingCardSetIds);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest
				.getNotBoundVotingCardSetsForBallotBox("1", excludedVotingCardSetIds, paginationInfo);

		/* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertTest3ForBallotBoxes(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot multi direction missing field test4.
	 */
	@Test
	public void testGetVotingCardSetWithPaginationForBallotMultiDirectionMissingFieldTest4() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC,DESC";

		final List<String> excludedVotingCardSetIds = new ArrayList<String>();
		excludedVotingCardSetIds.add("2");
		excludedVotingCardSetIds.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedVotingCardSetIds);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest
				.getNotBoundVotingCardSetsForBallotBox("1", excludedVotingCardSetIds, paginationInfo);

		/* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);
	}

	/**
	 * Test get ballot boxes with pagination for ballot single field invalid field test5.
	 */
	@Test
	public void testGetVotingCardSetWithPaginationForBallotSingleFieldInvalidFieldTest5() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid";
		final String orderDirections = "DESC";

		final List<String> excludedVotingCardSetIds = new ArrayList<String>();
		excludedVotingCardSetIds.add("2");
		excludedVotingCardSetIds.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedVotingCardSetIds);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest
				.getNotBoundVotingCardSetsForBallotBox("1", excludedVotingCardSetIds, paginationInfo);

		/* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultDESCForBallotBoxes(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot multi fields invalid second field test6.
	 */
	@Test
	public void testGetVotingCardSetWithPaginationForBallotMultiFieldsInvalidSecondFieldTest6() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title, invalid";
		final String orderDirections = "DESC,ASC";

		final List<String> excludedVotingCardSetIds = new ArrayList<String>();
		excludedVotingCardSetIds.add("2");
		excludedVotingCardSetIds.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedVotingCardSetIds);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest
				.getNotBoundVotingCardSetsForBallotBox("1", excludedVotingCardSetIds, paginationInfo);

		/* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultDESCForBallotBoxes(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot multi fields invalid first field test7.
	 */
	@Test
	public void testGetVotingCardSetWithPaginationForBallotMultiFieldsInvalidFirstFieldTest7() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "ASC,DESC";

		final List<String> excludedVotingCardSetIds = new ArrayList<String>();
		excludedVotingCardSetIds.add("2");
		excludedVotingCardSetIds.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedVotingCardSetIds);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest
				.getNotBoundVotingCardSetsForBallotBox("1", excludedVotingCardSetIds, paginationInfo);

		/* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot multi fields invalid first field missing order test8.
	 */
	@Test
	public void testGetVotingCardSetWithPaginationForBallotMultiFieldsInvalidFirstFieldMissingOrderTest8() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "DESC";

		final List<String> excludedVotingCardSetIds = new ArrayList<String>();
		excludedVotingCardSetIds.add("2");
		excludedVotingCardSetIds.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedVotingCardSetIds);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest
				.getNotBoundVotingCardSetsForBallotBox("1", excludedVotingCardSetIds, paginationInfo);

		/* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultDESCForBallotBoxes(result);
	}

	/**
	 * Test get ballot boxes with pagination for ballot multi fields invalid first field missing order test9.
	 */
	@Test
	public void testGetVotingCardSetWithPaginationForBallotMultiFieldsInvalidFirstFieldMissingOrderTest9() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "";

		final List<String> excludedVotingCardSetIds = new ArrayList<String>();
		excludedVotingCardSetIds.add("2");
		excludedVotingCardSetIds.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedVotingCardSetIds);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest
				.getNotBoundVotingCardSetsForBallotBox("1", excludedVotingCardSetIds, paginationInfo);

		/* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot multi fields invalid first field null order test10.
	 */
	@Test
	public void testGetVotingCardSetWithPaginationForBallotMultiFieldsInvalidFirstFieldNullOrderTest10() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = null;

		final List<String> excludedVotingCardSetIds = new ArrayList<String>();
		excludedVotingCardSetIds.add("2");
		excludedVotingCardSetIds.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedVotingCardSetIds);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest
				.getNotBoundVotingCardSetsForBallotBox("1", excludedVotingCardSetIds, paginationInfo);

		/* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot multi fields null field test11.
	 */
	@Test
	public void testGetVotingCardSetWithPaginationForBallotMultiFieldsNullFieldTest11() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = null;
		final String orderDirections = "ASC";

		final List<String> excludedVotingCardSetIds = new ArrayList<String>();
		excludedVotingCardSetIds.add("2");
		excludedVotingCardSetIds.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedVotingCardSetIds);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest
				.getNotBoundVotingCardSetsForBallotBox("1", excludedVotingCardSetIds, paginationInfo);

		/* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot multi fields missing field test12.
	 */
	@Test
	public void testGetVotingCardSetWithPaginationForBallotMultiFieldsMissingFieldTest12() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "";
		final String orderDirections = "ASC";

		final List<String> excludedVotingCardSetIds = new ArrayList<String>();
		excludedVotingCardSetIds.add("2");
		excludedVotingCardSetIds.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedVotingCardSetIds);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest
				.getNotBoundVotingCardSetsForBallotBox("1", excludedVotingCardSetIds, paginationInfo);

		/* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result); /* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot both field direction null test15.
	 */
	@Test
	public void testGetVotingCardSetWithPaginationForBallotBothFieldDirectionNullTest15() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = null;
		final String orderDirections = null;

		final List<String> excludedVotingCardSetIds = new ArrayList<String>();
		excludedVotingCardSetIds.add("2");
		excludedVotingCardSetIds.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedVotingCardSetIds);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest
				.getNotBoundVotingCardSetsForBallotBox("1", excludedVotingCardSetIds, paginationInfo);

		/* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result); /* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);

	}

	/**
	 * Test get ballot boxes with pagination for ballot negativepage numberest16t.
	 */
	@Test
	public void testGetVotingCardSetWithPaginationForBallotNegativepageNumberest16t() {

		/* Prepare Data */
		final String pageNumber = "-1";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedVotingCardSetIds = new ArrayList<String>();
		excludedVotingCardSetIds.add("2");
		excludedVotingCardSetIds.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedVotingCardSetIds);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest
				.getNotBoundVotingCardSetsForBallotBox("1", excludedVotingCardSetIds, paginationInfo);

		/* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result); /* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);
	}

	/**
	 * Test get ballot boxes with pagination for ballot negative page size test17.
	 */
	@Test
	public void testGetVotingCardSetWithPaginationForBallotNegativePageSizeTest17() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "-5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedVotingCardSetIds = new ArrayList<String>();
		excludedVotingCardSetIds.add("2");
		excludedVotingCardSetIds.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedVotingCardSetIds);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest
				.getNotBoundVotingCardSetsForBallotBox("1", excludedVotingCardSetIds, paginationInfo);

		/* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result); /* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);
	}

	/**
	 * Test get ballot boxes with pagination for ballot nullpage number test18.
	 */
	@Test
	public void testGetVotingCardSetWithPaginationForBallotNullpageNumberTest18() {

		/* Prepare Data */
		final String pageNumber = null;
		final String pageSize = "-5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedVotingCardSetIds = new ArrayList<String>();
		excludedVotingCardSetIds.add("2");
		excludedVotingCardSetIds.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedVotingCardSetIds);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest
				.getNotBoundVotingCardSetsForBallotBox("1", excludedVotingCardSetIds, paginationInfo);

		/* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result); /* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);
	}

	/**
	 * Test get ballot boxes with pagination for ballot null page size test19.
	 */
	@Test
	public void testGetVotingCardSetWithPaginationForBallotNullPageSizeTest19() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = null;
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedVotingCardSetIds = new ArrayList<String>();
		excludedVotingCardSetIds.add("2");
		excludedVotingCardSetIds.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedVotingCardSetIds);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest
				.getNotBoundVotingCardSetsForBallotBox("1", excludedVotingCardSetIds, paginationInfo);

		/* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result); /* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);
	}

	/**
	 * Test get ballot boxes with pagination for ballot bigpage number test20.
	 */
	@Test
	public void testGetVotingCardSetWithPaginationForBallotBigpageNumberTest20() {

		/* Prepare Data */
		final String pageNumber = "1834589347580934905703427570423756846704754075895656765";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedVotingCardSetIds = new ArrayList<String>();
		excludedVotingCardSetIds.add("2");
		excludedVotingCardSetIds.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedVotingCardSetIds);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest
				.getNotBoundVotingCardSetsForBallotBox("1", excludedVotingCardSetIds, paginationInfo);

		/* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result); /* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);
	}

	/**
	 * Test get ballot boxes with pagination for ballot invalidpage number test21.
	 */
	@Test
	public void testGetVotingCardSetWithPaginationForBallotInvalidpageNumberTest21() {

		/* Prepare Data */
		final String pageNumber = "dfs";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedVotingCardSetIds = new ArrayList<String>();
		excludedVotingCardSetIds.add("2");
		excludedVotingCardSetIds.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedVotingCardSetIds);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest
				.getNotBoundVotingCardSetsForBallotBox("1", excludedVotingCardSetIds, paginationInfo);

		/* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result); /* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);
	}

	/**
	 * Test get ballot boxes with pagination for ballot big page size test22.
	 */
	@Test
	public void testGetVotingCardSetWithPaginationForBallotBigPageSizeTest22() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "1834589347580934905703427570423756846704754075895656765";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedVotingCardSetIds = new ArrayList<String>();
		excludedVotingCardSetIds.add("2");
		excludedVotingCardSetIds.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedVotingCardSetIds);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest
				.getNotBoundVotingCardSetsForBallotBox("1", excludedVotingCardSetIds, paginationInfo);

		/* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result); /* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);
	}

	/**
	 * Test get ballot boxes with pagination for ballot invalid page size test23.
	 */
	@Test
	public void testGetVotingCardSetWithPaginationForBallotInvalidPageSizeTest23() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "sdfd";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final List<String> excludedVotingCardSetIds = new ArrayList<String>();
		excludedVotingCardSetIds.add("2");
		excludedVotingCardSetIds.add("3");

		final ExcludedBallotBoxes excludedBallotBoxes = new ExcludedBallotBoxes();
		excludedBallotBoxes.setExcludedBallotBoxIds(excludedVotingCardSetIds);

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocksForBallotBoxes();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest
				.getNotBoundVotingCardSetsForBallotBox("1", excludedVotingCardSetIds, paginationInfo);

		/* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result); /* Verify */
		verifyCommonMocksForVotingCardSets();

		/* Assertions */
		assertCommonForBallotBoxes(result);
		assertDefaultASCForBallotBoxes(result);
	}

	/**
	 * Execute common mocks for ballotBoxes.
	 */
	private void executeCommonMocksForBallotBoxes() {

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		Mockito.when(mockVotingCardSetsBallotBoxesBindingService
				.getNotBoundVotingCardsForBallotBox(Mockito.anyString(), Mockito.anyListOf(String.class), Mockito.anyInt(), Mockito.anyInt(),
						Mockito.anyObject(), Mockito.anyObject())).thenReturn(votingCardSetPage);
	}

	/**
	 * Verify common mocks for ballotBoxes.
	 */
	private void verifyCommonMocksForVotingCardSets() {

		Mockito.verify(mockLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		Mockito.verify(mockVotingCardSetsBallotBoxesBindingService)
				.getNotBoundVotingCardsForBallotBox(Mockito.anyString(), Mockito.anyListOf(String.class), Mockito.anyInt(), Mockito.anyInt(),
						Mockito.anyObject(), Mockito.anyObject());
	}

	/**
	 * Assert common for ballotBoxes.
	 *
	 * @param VotingCardSetListResourceWithPagination the ballotBox list resource with pagination
	 */
	@SuppressWarnings("unchecked")
	private void assertCommonForBallotBoxes(final VotingCardSetListResourceWithPagination VotingCardSetListResourceWithPagination) {

		assertEquals(2, VotingCardSetListResourceWithPagination.getEntities().size());

		assertThat(VotingCardSetListResourceWithPagination.getEntities(),
				hasItems(hasProperty("resourceId", is("1")), hasProperty("resourceId", is("2"))));

		assertThat(VotingCardSetListResourceWithPagination.getEntities(),
				hasItems(hasProperty("title", is("Title 1")), hasProperty("title", is("Title 2"))));

		assertThat(VotingCardSetListResourceWithPagination.getEntities(),
				hasItems(hasProperty("alias", is("Alias1")), hasProperty("alias", is("Alias2"))));

		assertThat(VotingCardSetListResourceWithPagination.getEntities(),
				hasItems(hasProperty("status", is("New")), hasProperty("status", is("New"))));

		assertThat(VotingCardSetListResourceWithPagination.getEntities(),
				hasItems(hasProperty("description", is("dec1")), hasProperty("description", is("dec2"))));

		assertThat(VotingCardSetListResourceWithPagination.getEntities(),
				hasItems(hasProperty("electionEventId", is("1")), hasProperty("electionEventId", is("1"))));

		final ListPagination constestListPagination = VotingCardSetListResourceWithPagination.getPagination();

		assertEquals("title", VotingCardSetListResourceWithPagination.getElectionEventTitle());

		assertEquals(1, constestListPagination.getCount());
		assertEquals(5, constestListPagination.getLimit());
		assertEquals(0, constestListPagination.getOffset());
	}

	/**
	 * Assert default asc for ballotBoxes.
	 *
	 * @param result the result
	 */
	private void assertDefaultASCForBallotBoxes(final VotingCardSetListResourceWithPagination result) {
		final ListSorting ballotBoxListSorting = result.getSort();
		assertEquals("title", ballotBoxListSorting.getOrderFieldName());
		assertEquals("ASC", ballotBoxListSorting.getOrderDirection());
	}

	/**
	 * Assert default desc for ballotBoxes.
	 *
	 * @param result the result
	 */
	private void assertDefaultDESCForBallotBoxes(final VotingCardSetListResourceWithPagination result) {
		final ListSorting ballotBoxListSorting = result.getSort();
		assertEquals("title", ballotBoxListSorting.getOrderFieldName());
		assertEquals("DESC", ballotBoxListSorting.getOrderDirection());
	}

	/**
	 * Assert test2 for ballotBoxes.
	 *
	 * @param result the result
	 */
	private void assertTest2ForBallotBoxes(final VotingCardSetListResourceWithPagination result) {
		final ListSorting ballotBoxListSorting = result.getSort();
		assertEquals("title,modificationDate", ballotBoxListSorting.getOrderFieldName());
		assertEquals("ASC,DESC", ballotBoxListSorting.getOrderDirection());
	}

	/**
	 * Assert test3 for ballotBoxes.
	 *
	 * @param result the result
	 */
	private void assertTest3ForBallotBoxes(final VotingCardSetListResourceWithPagination result) {
		final ListSorting ballotBoxListSorting = result.getSort();
		assertEquals("title,modificationDate", ballotBoxListSorting.getOrderFieldName());
		assertEquals("ASC,ASC", ballotBoxListSorting.getOrderDirection());

	}
}
