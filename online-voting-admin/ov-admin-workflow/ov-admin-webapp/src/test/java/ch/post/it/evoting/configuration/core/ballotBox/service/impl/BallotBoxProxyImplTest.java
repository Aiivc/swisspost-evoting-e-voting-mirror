/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.service.impl;

import static org.hamcrest.CoreMatchers.hasItems;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.beans.HasPropertyWithValue.hasProperty;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Set;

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
import org.springframework.validation.FieldError;

import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxData;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxPage;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.CreateBallotBoxResponse;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.CreateUpdateBallotBoxRequest;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.commons.locale.impl.LocaleServiceImpl;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBoxType;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetService;
import ch.post.it.evoting.configuration.core.ballotBox.rest.controller.BallotBoxController;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxListResource;
import ch.post.it.evoting.configuration.core.ballotBox.rest.resource.BallotBoxListResourceWithPagination;
import ch.post.it.evoting.configuration.core.ballotBox.service.BallotBoxProxy;
import ch.post.it.evoting.configuration.core.commons.error.CustomAbstractBindingResult;
import ch.post.it.evoting.configuration.core.commons.error.ErrorResults;
import ch.post.it.evoting.configuration.core.commons.pagination.ListPagination;
import ch.post.it.evoting.configuration.core.commons.pagination.ListSorting;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;

/**
 * The Class BallotBoxProxyImplTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ BallotBoxProxyImpl.class })
public class BallotBoxProxyImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final BallotBoxProxy classUnderTest = new BallotBoxProxyImpl();
	/**
	 * The real locale service.
	 */
	private final LocaleService realLocaleService = new LocaleServiceImpl();
	/**
	 * The ballotBoxes.
	 */
	private final List<BallotBox> ballotBoxes = new ArrayList<BallotBox>();
	/**
	 * The mock locale service.
	 */
	@Mock
	private LocaleService mockLocaleService;
	/**
	 * The mock ballotBox service.
	 */
	@Mock
	private BallotBoxService mockBallotBoxService;
	/**
	 * The mock election event service.
	 */
	@Mock
	private ElectionEventService mockElectionEventService;
	/**
	 * The mock ballotBox controller.
	 */
	@Mock
	private BallotBoxController mockBallotBoxController;
	/**
	 * The mock custom abstract binding result.
	 */
	@Mock
	private CustomAbstractBindingResult mockCustomAbstractBindingResult;
	/**
	 * The mock ballot box data validator.
	 */
	@Mock
	private BallotBoxDataValidator mockBallotBoxDataValidator;
	/**
	 * The mock voting card set service.
	 */
	@Mock
	private VotingCardSetService mockVotingCardSetService;
	/**
	 * The mock ballot service.
	 */
	@Mock
	private BallotService mockBallotService;
	/**
	 * The pagination info validator.
	 */
	private PaginationInfoValidator paginationInfoValidator;
	/**
	 * The ballotBox page.
	 */
	private BallotBoxPage ballotBoxPage;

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

		final ElectionEvent ee = new ElectionEvent();
		ee.setId("1");
		ee.setAlias("AliasEE");
		ee.setStatus(Status.NEW);
		ee.setDescription("descriptionEE");
		ee.setCreated(date.getTime());
		ee.setLastModified(date.getTime());
		ee.setTitle("Title EE");

		final Ballot b1 = new Ballot();
		b1.setId("100");

		final Ballot b2 = new Ballot();
		b2.setId("200");

		final BallotBox bb1 = new BallotBox();
		bb1.setId("1");
		bb1.setAlias("AliasBB1");
		bb1.setStatus(Status.NEW);
		bb1.setDescription("descriptionBB1");
		bb1.setDateFrom(dateFrom.getTime());
		bb1.setDateTo(dateTo.getTime());
		bb1.setGracePeriod(4444);
		bb1.setLastModified(date.getTime());
		bb1.setTitle("Title BB1");
		bb1.setElectionEvent(ee);
		bb1.setBallot(b1);

		final BallotBox bb2 = new BallotBox();
		bb2.setId("2");
		bb2.setAlias("AliasBB2");
		bb2.setStatus(Status.NEW);
		bb2.setDescription("descriptionBB2");
		bb2.setDateFrom(dateFrom.getTime());
		bb2.setDateTo(dateTo.getTime());
		bb2.setGracePeriod(4444);
		bb2.setLastModified(date.getTime());
		bb2.setTitle("Title BB2");
		bb2.setElectionEvent(ee);
		bb2.setBallot(b2);

		ballotBoxes.add(bb1);
		ballotBoxes.add(bb2);

		ballotBoxPage = new BallotBoxPage(0, 2L, 1, 2, 2, ballotBoxes, "1", "title");

		paginationInfoValidator = new PaginationInfoValidator(realLocaleService);

		Whitebox.setInternalState(classUnderTest, "paginationInfoValidator", paginationInfoValidator);

		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test get ballotBoxes happy path test1.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationHappyPathTest1() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		classUnderTest.getBallotBoxesWithPagination("1", Status.LOCKED, BallotBoxType.REGULAR, paginationInfo);

		/* Verify */
		verifyCommonMocks();
	}

	/**
	 * Test get ballotBoxes ballotBox page null.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationBallotBoxPageNull() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		Mockito.when(mockBallotBoxService
				.getBallotBoxes(Mockito.anyString(), Mockito.anyObject(), Mockito.anyObject(), Mockito.anyInt(), Mockito.anyInt(),
						Mockito.anyObject(), Mockito.anyObject())).thenReturn(null);

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getBallotBoxesWithPagination("1", Status.LOCKED, BallotBoxType.REGULAR, paginationInfo);

		/* Verify */
		Mockito.verify(mockLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		Mockito.verify(mockBallotBoxService)
				.getBallotBoxes(Mockito.anyString(), Mockito.anyObject(), Mockito.anyObject(), Mockito.anyInt(), Mockito.anyInt(),
						Mockito.anyObject(), Mockito.anyObject());

		/* Assertions */
		assertEquals(0, result.getEntities().size());
	}

	/**
	 * Test get election events normal multi fields test2.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationNormalMultiFieldsTest2() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title,modificationdate";
		final String orderDirections = "ASC,DESC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getBallotBoxesWithPagination("1", Status.LOCKED, BallotBoxType.REGULAR, paginationInfo);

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
	public void testGetBallotBoxesWithPaginationMultiFieldsMissingDirectionTest3() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title,modificationdate";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getBallotBoxesWithPagination("1", Status.LOCKED, BallotBoxType.REGULAR, paginationInfo);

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
	public void testGetBallotBoxesWithPaginationMultiDirectionMissingFieldTest4() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC,DESC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getBallotBoxesWithPagination("1", Status.LOCKED, BallotBoxType.REGULAR, paginationInfo);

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
	public void testGetBallotBoxesWithPaginationSingleFieldInvalidFieldTest5() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid";
		final String orderDirections = "DESC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getBallotBoxesWithPagination("1", Status.LOCKED, BallotBoxType.REGULAR, paginationInfo);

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
	public void testGetBallotBoxesWithPaginationMultiFieldsInvalidSecondFieldTest6() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title, invalid";
		final String orderDirections = "DESC,ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getBallotBoxesWithPagination("1", Status.LOCKED, BallotBoxType.REGULAR, paginationInfo);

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
	public void testGetBallotBoxesWithPaginationMultiFieldsInvalidFirstFieldTest7() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "ASC,DESC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getBallotBoxesWithPagination("1", Status.LOCKED, BallotBoxType.REGULAR, paginationInfo);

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
	public void testGetBallotBoxesWithPaginationMultiFieldsInvalidFirstFieldMissingOrderTest8() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "DESC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getBallotBoxesWithPagination("1", Status.LOCKED, BallotBoxType.REGULAR, paginationInfo);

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
	public void testGetBallotBoxesWithPaginationMultiFieldsInvalidFirstFieldMissingOrderTest9() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getBallotBoxesWithPagination("1", Status.LOCKED, BallotBoxType.REGULAR, paginationInfo);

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
	public void testGetBallotBoxesWithPaginationMultiFieldsInvalidFirstFieldNullOrderTest10() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = null;

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getBallotBoxesWithPagination("1", Status.LOCKED, BallotBoxType.REGULAR, paginationInfo);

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
	public void testGetBallotBoxesWithPaginationMultiFieldsNullFieldTest11() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = null;
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getBallotBoxesWithPagination("1", Status.LOCKED, BallotBoxType.REGULAR, paginationInfo);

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
	public void testGetBallotBoxesWithPaginationMultiFieldsMissingFieldTest12() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getBallotBoxesWithPagination("1", Status.LOCKED, BallotBoxType.REGULAR, paginationInfo);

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
	public void testGetBallotBoxesWithPaginationBothFieldDirectionNullTest15() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = null;
		final String orderDirections = null;

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getBallotBoxesWithPagination("1", Status.LOCKED, BallotBoxType.REGULAR, paginationInfo);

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
	public void testGetBallotBoxesWithPaginationNegativepageNumberest16t() {

		/* Prepare Data */
		final String pageNumber = "-1";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getBallotBoxesWithPagination("1", Status.LOCKED, BallotBoxType.REGULAR, paginationInfo);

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
	 * Test get election events negative page size test17.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationNegativePageSizeTest17() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "-5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getBallotBoxesWithPagination("1", Status.LOCKED, BallotBoxType.REGULAR, paginationInfo);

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
	 * Test get election events null pageNumber test18.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationNullpageNumberTest18() {

		/* Prepare Data */
		final String pageNumber = null;
		final String pageSize = "-5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getBallotBoxesWithPagination("1", Status.LOCKED, BallotBoxType.REGULAR, paginationInfo);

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
	 * Test get election events null page size test19.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationNullPageSizeTest19() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = null;
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getBallotBoxesWithPagination("1", Status.LOCKED, BallotBoxType.REGULAR, paginationInfo);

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
	 * Test get election events big pageNumber test20.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationBigpageNumberTest20() {

		/* Prepare Data */
		final String pageNumber = "1834589347580934905703427570423756846704754075895656765";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getBallotBoxesWithPagination("1", Status.LOCKED, BallotBoxType.REGULAR, paginationInfo);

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
	 * Test get election events invalid pageNumber test21.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationInvalidpageNumberTest21() {

		/* Prepare Data */
		final String pageNumber = "dfs";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getBallotBoxesWithPagination("1", Status.LOCKED, BallotBoxType.REGULAR, paginationInfo);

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
	 * Test get election events big page size test22.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationBigPageSizeTest22() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "1834589347580934905703427570423756846704754075895656765";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getBallotBoxesWithPagination("1", Status.LOCKED, BallotBoxType.REGULAR, paginationInfo);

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
	 * Test get election events invalid page size test23.
	 */
	@Test
	public void testGetBallotBoxesWithPaginationInvalidPageSizeTest23() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "sdfd";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final BallotBoxListResourceWithPagination result = classUnderTest
				.getBallotBoxesWithPagination("1", Status.LOCKED, BallotBoxType.REGULAR, paginationInfo);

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
	 * Test create ballot box happy path.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testCreateBallotBoxHappyPath() throws Exception {
		// Preparation
		final String electionEventId = "1";

		final CreateUpdateBallotBoxRequest requestData = new CreateUpdateBallotBoxRequest();
		requestData.setTitle("Title");
		requestData.setAlias("Alias");
		requestData.setDescription("Description");
		requestData.setElectionEventId(electionEventId);

		final CreateBallotBoxResponse response = new CreateBallotBoxResponse();
		response.setId("1");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		electionEventData.getElectionEvents().add(electionEvent);

		// Expectations
		PowerMockito.whenNew(CustomAbstractBindingResult.class).withArguments("CustomBinding").thenReturn(mockCustomAbstractBindingResult);

		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockCustomAbstractBindingResult.hasFieldErrors()).thenReturn(false);

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		Mockito.when(mockBallotBoxService.createBallotBox(requestData, Locale.UK.toLanguageTag())).thenReturn(response);

		// Execution
		classUnderTest.createBallotBox(requestData);

		/* Verify */
		Mockito.verify(mockBallotBoxService).createBallotBox(requestData, Locale.UK.toLanguageTag());
	}

	/**
	 * Test create ballot box with errors.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testCreateBallotBoxWithErrors() throws Exception {
		// Preparation
		final String electionEventId = "1";

		final CreateUpdateBallotBoxRequest requestData = new CreateUpdateBallotBoxRequest();
		requestData.setElectionEventId(electionEventId);

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		electionEventData.getElectionEvents().add(electionEvent);

		final CustomAbstractBindingResult customAbstractBindingResult = (CustomAbstractBindingResult) ErrorResults.createAbstractBindingResult();
		final FieldError fieldError = new FieldError("testObject", "testField", "testDefaultMessage");
		customAbstractBindingResult.addError(fieldError);

		// Expectations
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		PowerMockito.whenNew(CustomAbstractBindingResult.class).withArguments("CustomBinding").thenReturn(customAbstractBindingResult);

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		// Execution
		final CreateBallotBoxResponse response = classUnderTest.createBallotBox(requestData);

		// Verifications
		assertEquals(1, response.getErrors().size());
		assertEquals("testDefaultMessage", response.getErrors().get(0).getMessage());
		assertEquals("testField", response.getErrors().get(0).getField());
		assertEquals("ballotBox", response.getErrors().get(0).getResource());
	}

	/**
	 * Test create ballot box with errors in election event data.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testCreateBallotBoxWithErrorsInElectionEventData() throws Exception {
		// Preparation
		final String electionEventId = "1";

		final CreateUpdateBallotBoxRequest requestData = new CreateUpdateBallotBoxRequest();
		requestData.setElectionEventId(electionEventId);

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		electionEventData.getElectionEvents().add(electionEvent);
		electionEventData.getErrors().add(new ResponseError());

		// Expectations
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		// Execution
		final CreateBallotBoxResponse response = classUnderTest.createBallotBox(requestData);

		// Verifications
		assertEquals(1, response.getErrors().size());
		assertEquals("system.ballotBox.could.not.create", response.getErrors().get(0).getCode());
		assertEquals("N/A", response.getErrors().get(0).getField());
		assertEquals("BallotBox", response.getErrors().get(0).getResource());
	}

	/**
	 * Test get ballot box happy path1.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testGetBallotBoxHappyPath1() throws Exception {
		/* Prepare Data */
		final ElectionEvent electionEvent = new ElectionEvent();
		final Date date = new Date();
		electionEvent.setAlias("alias");
		electionEvent.setCreated(date);
		electionEvent.setDateFrom(date);
		electionEvent.setDateTo(date);
		electionEvent.setDescription("desc");
		electionEvent.setLastModified(date);
		electionEvent.setId("100");
		electionEvent.setStatus(Status.NEW);
		electionEvent.setGracePeriod(5555);

		final BallotBoxData ballotBoxData = new BallotBoxData();
		final BallotBox ballotBox = new BallotBox();
		ballotBox.setAlias("alias");
		ballotBox.setCreated(date);
		ballotBox.setDescription("desc");
		ballotBox.setDateFrom(date);
		ballotBox.setDateTo(date);
		ballotBox.setGracePeriod(4444);
		ballotBox.setLastModified(date);
		ballotBox.setId("100");
		ballotBox.setStatus(Status.NEW);
		ballotBox.setElectionEvent(electionEvent);
		final Set<VotingCardSet> votingCardSets = ballotBox.getVotingCardSets();
		final VotingCardSet vcs1 = new VotingCardSet();
		vcs1.setElectionEvent(electionEvent);
		vcs1.setRequestedVotingCardsNumber(300);
		vcs1.setStatus(Status.NEW);
		vcs1.setLastModified(date);
		final VotingCardSet vcs2 = new VotingCardSet();
		vcs2.setElectionEvent(electionEvent);
		vcs2.setRequestedVotingCardsNumber(400);
		vcs2.setStatus(Status.NEW);
		vcs2.setLastModified(date);
		votingCardSets.add(vcs1);
		votingCardSets.add(vcs2);
		ballotBoxData.getBallotBoxes().add(ballotBox);
		ballotBoxData.setElectionEventTitle("title");

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById("100")).thenReturn(electionEventData);

		Mockito.when(mockBallotBoxService.getBallotBoxById("100")).thenReturn(ballotBoxData);

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		/* Execution */
		final BallotBoxListResource ballotBoxListResource = classUnderTest.getBallotBoxes("id", "100", "100");

		/* Verify */
		Mockito.verify(mockBallotBoxService, Mockito.times(1)).getBallotBoxById("100");

		Mockito.verify(mockLocaleService, Mockito.times(1)).getCurrentUserLocale();

		assertNotNull(ballotBoxListResource);
		assertEquals("alias", ballotBoxListResource.getEntities().get(0).getAlias());
		assertEquals("desc", ballotBoxListResource.getEntities().get(0).getDescription());
		assertEquals("100", ballotBoxListResource.getEntities().get(0).getResourceId());
		assertEquals("New", ballotBoxListResource.getEntities().get(0).getStatus());
		assertNotNull(ballotBoxListResource.getElectionEventTitle());
		assertNotNull(ballotBoxListResource.getResourceType());
		assertEquals("BallotBox", ballotBoxListResource.getResourceType());
	}

	/**
	 * Test get ballot boxes not selectable field test1.
	 */
	@Test
	public void testGetBallotBoxesNotSelectableFieldTest1() {

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById("1")).thenReturn(electionEventData);

		/* Execution */
		final BallotBoxListResource ballotBoxListResource = classUnderTest.getBallotBoxes("wrongField", "100", "1");

		assertNotNull(ballotBoxListResource);
		assertEquals("ballotBox.field.not.supported", ballotBoxListResource.getErrors().get(0).getCode());
		assertEquals("wrongField", ballotBoxListResource.getErrors().get(0).getField());
		assertEquals("BallotBox", ballotBoxListResource.getErrors().get(0).getResource());
	}

	/**
	 * Test get ballot box returned election event id not match.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testGetBallotBoxReturnedElectionEventIdNotMatch() throws Exception {
		/* Prepare Data */

		final ElectionEvent electionEvent = new ElectionEvent();
		final Date date = new Date();
		electionEvent.setAlias("alias");
		electionEvent.setCreated(date);
		electionEvent.setDateFrom(date);
		electionEvent.setDateTo(date);
		electionEvent.setGracePeriod(5555);
		electionEvent.setDescription("desc");
		electionEvent.setLastModified(date);
		electionEvent.setId("Other Id");
		electionEvent.setStatus(Status.NEW);

		final BallotBoxData ballotBoxData = new BallotBoxData();
		final BallotBox ballotBox = new BallotBox();
		ballotBox.setAlias("alias");
		ballotBox.setCreated(date);
		ballotBox.setDescription("desc");
		ballotBox.setDateFrom(date);
		ballotBox.setDateTo(date);
		ballotBox.setGracePeriod(4444);
		ballotBox.setLastModified(date);
		ballotBox.setId("100");
		ballotBox.setStatus(Status.NEW);
		ballotBox.setElectionEvent(electionEvent);
		ballotBoxData.getBallotBoxes().add(ballotBox);
		ballotBoxData.setElectionEventTitle("title");

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById("100")).thenReturn(electionEventData);

		Mockito.when(mockBallotBoxService.getBallotBoxById("100")).thenReturn(ballotBoxData);

		/* Execution */
		final BallotBoxListResource ballotBoxListResource = classUnderTest.getBallotBoxes("id", "100", "100");

		/* Verify */
		Mockito.verify(mockBallotBoxService, Mockito.times(1)).getBallotBoxById("100");

		assertNotNull(ballotBoxListResource);
		assertEquals("ballotBox.election.event.id.error", ballotBoxListResource.getErrors().get(0).getCode());
		assertEquals("electionEventId", ballotBoxListResource.getErrors().get(0).getField());
		assertEquals("BallotBox", ballotBoxListResource.getErrors().get(0).getResource());
	}

	/**
	 * Test update ballot box happy path1.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testUpdateBallotBoxHappyPath1() throws Exception {
		/* Prepare Data */
		final ElectionEvent electionEvent = new ElectionEvent();
		final Calendar calEEFrom = Calendar.getInstance();
		calEEFrom.set(2015, 5, 20, 10, 30);
		final Calendar calEETo = Calendar.getInstance();
		calEETo.set(2016, 5, 20, 10, 30);
		electionEvent.setDateFrom(calEEFrom.getTime());
		electionEvent.setDateTo(calEETo.getTime());
		electionEvent.setGracePeriod(5555);
		electionEvent.setId("eeID");
		electionEvent.setTitle("eeTitle");

		final String electionEventId = electionEvent.getId();

		final ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getElectionEvents().add(electionEvent);

		final BallotBox ballotBox = new BallotBox();
		final Calendar calBBFrom = Calendar.getInstance();
		calBBFrom.set(2015, 5, 20, 10, 30);
		final Calendar calBBTo = Calendar.getInstance();
		calBBTo.set(2016, 5, 20, 10, 30);
		ballotBox.setId("bbID");
		ballotBox.setAlias("bbAlias");
		ballotBox.setTitle("bbTitle");
		ballotBox.setDescription("bbDescription");
		ballotBox.setDateFrom(calBBFrom.getTime());
		ballotBox.setDateTo(calBBTo.getTime());
		ballotBox.setGracePeriod(4444);
		ballotBox.setLastModified(new Date());
		ballotBox.setStatus(Status.NEW);
		ballotBox.setElectionEvent(electionEvent);

		final Ballot ballot = new Ballot();
		ballot.setId("10009");
		ballot.setElectionEvent(electionEvent);
		ballot.setAlias("alias");
		ballot.setTitle("title");
		ballot.setDescription("descr");
		ballot.setCreated(new Date());
		ballot.setLastModified(new Date());
		ballot.setStatus(Status.NEW);
		ballotBox.setBallot(ballot);

		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		electoralAuthority.setId("10009");
		electoralAuthority.setElectionEvent(electionEvent);
		electoralAuthority.setAlias("alias");
		electoralAuthority.setTitle("title");
		electoralAuthority.setDescription("descr");
		electoralAuthority.setCreated(new Date());
		electoralAuthority.setLastModified(new Date());
		electoralAuthority.setStatus(Status.NEW);
		ballotBox.setElectoralAuthority(electoralAuthority);

		final String ballotBoxId = ballotBox.getId();

		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(ballotBox);
		ballotBoxData.setElectionEventTitle(electionEvent.getTitle());

		final CreateUpdateBallotBoxRequest requestData = new CreateUpdateBallotBoxRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setTitle("title");

		final Locale locale = Locale.UK;
		final String languageTag = locale.toLanguageTag();

		// Expectations
		PowerMockito.whenNew(CustomAbstractBindingResult.class).withArguments("CustomBinding").thenReturn(mockCustomAbstractBindingResult);

		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockCustomAbstractBindingResult.hasFieldErrors()).thenReturn(false);

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(locale);

		Mockito.when(mockBallotBoxService.updateBallotBoxById(requestData, ballotBoxId, languageTag)).thenReturn(ballotBoxData);

		/* Execution */
		final BallotBoxListResource ballotBoxListResource = classUnderTest.updateBallotBoxes(requestData, "id", ballotBoxId, electionEventId);

		/* Verify */
		Mockito.verify(mockLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		Mockito.verify(mockBallotBoxService, Mockito.times(1)).updateBallotBoxById(requestData, ballotBoxId, languageTag);

		assertNotNull(ballotBoxListResource);
		assertEquals(ballotBoxId, ballotBoxListResource.getEntities().get(0).getResourceId());
		assertEquals("bbTitle", ballotBoxListResource.getEntities().get(0).getTitle());
		assertEquals("bbAlias", ballotBoxListResource.getEntities().get(0).getAlias());
		assertEquals("bbDescription", ballotBoxListResource.getEntities().get(0).getDescription());
		assertEquals(ballotBoxId, ballotBoxListResource.getEntities().get(0).getResourceId());
		assertEquals("New", ballotBoxListResource.getEntities().get(0).getStatus());
		assertNotNull(ballotBoxListResource.getElectionEventTitle());
		assertNotNull(ballotBoxListResource.getEntities().get(0).getBoundBallot());
		assertNotNull(ballotBoxListResource.getEntities().get(0).getBoundElectoralAuthority());
	}

	/**
	 * Test update ballot box not supported selectable field.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testUpdateBallotBoxNotSupportedSelectableField() throws Exception {
		/* Prepare Data */
		final CreateUpdateBallotBoxRequest requestData = new CreateUpdateBallotBoxRequest();

		/* Execution */
		final BallotBoxListResource ballotBoxListResource = classUnderTest.updateBallotBoxes(requestData, "invalid", "100", "1");

		/* Verify */
		assertNotNull(ballotBoxListResource);
		assertEquals("BallotBox", ballotBoxListResource.getErrors().get(0).getResource());
		assertEquals("invalid", ballotBoxListResource.getErrors().get(0).getField());
		assertEquals("ballotBox.invalid.field.not.supported", ballotBoxListResource.getErrors().get(0).getCode());
	}

	/**
	 * Test update ballot box returned election event title dont match.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testUpdateBallotBoxReturnedElectionEventTitleDontMatch() throws Exception {

		/* Prepare Data */
		final ElectionEvent electionEvent = new ElectionEvent();
		final Calendar calEEFrom = Calendar.getInstance();
		calEEFrom.set(2015, 5, 20, 10, 30);
		final Calendar calEETo = Calendar.getInstance();
		calEETo.set(2016, 5, 20, 10, 30);
		electionEvent.setDateFrom(calEEFrom.getTime());
		electionEvent.setDateTo(calEETo.getTime());
		electionEvent.setGracePeriod(5555);
		electionEvent.setId("eeID");
		electionEvent.setTitle("eeTitle");

		final String electionEventId = electionEvent.getId();

		final ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getElectionEvents().add(electionEvent);

		final BallotBox ballotBox = new BallotBox();
		final Calendar calBBFrom = Calendar.getInstance();
		calBBFrom.set(2015, 5, 20, 10, 30);
		final Calendar calBBTo = Calendar.getInstance();
		calBBTo.set(2016, 5, 20, 10, 30);
		ballotBox.setId("bbID");
		ballotBox.setAlias("bbAlias");
		ballotBox.setTitle("bbTitle");
		ballotBox.setDescription("bbDescription");
		ballotBox.setDateFrom(calBBFrom.getTime());
		ballotBox.setDateTo(calBBTo.getTime());
		ballotBox.setGracePeriod(4444);
		ballotBox.setLastModified(new Date());
		ballotBox.setStatus(Status.NEW);
		ballotBox.setElectionEvent(electionEvent);

		final String ballotBoxId = ballotBox.getId();

		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(ballotBox);
		// we set a different election event title
		ballotBoxData.setElectionEventTitle("different title");

		final CreateUpdateBallotBoxRequest requestData = new CreateUpdateBallotBoxRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setTitle("title");

		final Locale locale = Locale.UK;
		final String languageTag = locale.toLanguageTag();

		/* Expectations */
		PowerMockito.whenNew(CustomAbstractBindingResult.class).withArguments("CustomBinding").thenReturn(mockCustomAbstractBindingResult);

		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockCustomAbstractBindingResult.hasFieldErrors()).thenReturn(false);

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(locale);

		Mockito.when(mockBallotBoxService.updateBallotBoxById(requestData, ballotBoxId, languageTag)).thenReturn(ballotBoxData);

		/* Execution */
		final BallotBoxListResource ballotBoxListResource = classUnderTest.updateBallotBoxes(requestData, "id", ballotBoxId, electionEventId);

		/* Verify */
		Mockito.verify(mockBallotBoxService, Mockito.times(1)).updateBallotBoxById(requestData, ballotBoxId, languageTag);

		assertNotNull(ballotBoxListResource);
		assertEquals("ballotBox.election.event.title.error", ballotBoxListResource.getErrors().get(0).getCode());
		assertEquals("electionEventTitle", ballotBoxListResource.getErrors().get(0).getField());
		assertEquals("BallotBox", ballotBoxListResource.getErrors().get(0).getResource());
	}

	/**
	 * Test update ballot box returned election event id dont match.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testUpdateBallotBoxReturnedElectionEventIdDontMatch() throws Exception {

		/* Prepare Data */
		final ElectionEvent electionEvent = new ElectionEvent();
		final Calendar calEEFrom = Calendar.getInstance();
		calEEFrom.set(2015, 5, 20, 10, 30);
		final Calendar calEETo = Calendar.getInstance();
		calEETo.set(2016, 5, 20, 10, 30);
		electionEvent.setDateFrom(calEEFrom.getTime());
		electionEvent.setDateTo(calEETo.getTime());
		electionEvent.setGracePeriod(5555);
		electionEvent.setId("eeID");
		electionEvent.setTitle("eeTitle");

		final String electionEventId = electionEvent.getId();

		final ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getElectionEvents().add(electionEvent);

		final BallotBox ballotBox = new BallotBox();
		final Calendar calBBFrom = Calendar.getInstance();
		calBBFrom.set(2015, 5, 20, 10, 30);
		final Calendar calBBTo = Calendar.getInstance();
		calBBTo.set(2016, 5, 20, 10, 30);
		ballotBox.setId("bbID");
		ballotBox.setAlias("bbAlias");
		ballotBox.setTitle("bbTitle");
		ballotBox.setDescription("bbDescription");
		ballotBox.setDateFrom(calBBFrom.getTime());
		ballotBox.setDateTo(calBBTo.getTime());
		ballotBox.setGracePeriod(4444);
		ballotBox.setLastModified(new Date());
		ballotBox.setStatus(Status.NEW);

		/*
		 * We assume that the returned ballot box data is from a different election event
		 */
		final ElectionEvent diffElectionEvent = new ElectionEvent();
		diffElectionEvent.setId("diffEeID");
		ballotBox.setElectionEvent(diffElectionEvent);

		final String ballotBoxId = ballotBox.getId();

		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(ballotBox);
		ballotBoxData.setElectionEventTitle(electionEvent.getTitle());

		final CreateUpdateBallotBoxRequest requestData = new CreateUpdateBallotBoxRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setTitle("title");

		final Locale locale = Locale.UK;
		final String languageTag = locale.toLanguageTag();

		/* Expectations */
		PowerMockito.whenNew(CustomAbstractBindingResult.class).withArguments("CustomBinding").thenReturn(mockCustomAbstractBindingResult);

		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockCustomAbstractBindingResult.hasFieldErrors()).thenReturn(false);

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(locale);

		Mockito.when(mockBallotBoxService.updateBallotBoxById(requestData, ballotBoxId, languageTag)).thenReturn(ballotBoxData);

		/* Execution */
		final BallotBoxListResource ballotBoxListResource = classUnderTest.updateBallotBoxes(requestData, "id", ballotBoxId, electionEventId);

		/* Verify */
		Mockito.verify(mockBallotBoxService, Mockito.times(1)).updateBallotBoxById(requestData, ballotBoxId, languageTag);

		assertNotNull(ballotBoxListResource);
		assertEquals("ballotBox.election.event.id.error", ballotBoxListResource.getErrors().get(0).getCode());
		assertEquals("electionEventId", ballotBoxListResource.getErrors().get(0).getField());
		assertEquals("BallotBox", ballotBoxListResource.getErrors().get(0).getResource());
	}

	/**
	 * Execute common mocks.
	 */
	private void executeCommonMocks() {

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		Mockito.when(mockBallotBoxService
				.getBallotBoxes(Mockito.anyString(), Mockito.anyObject(), Mockito.anyObject(), Mockito.anyInt(), Mockito.anyInt(),
						Mockito.anyObject(), Mockito.anyObject())).thenReturn(ballotBoxPage);
	}

	/**
	 * Verify common mocks.
	 */
	private void verifyCommonMocks() {

		Mockito.verify(mockLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		Mockito.verify(mockBallotBoxService)
				.getBallotBoxes(Mockito.anyString(), Mockito.anyObject(), Mockito.anyObject(), Mockito.anyInt(), Mockito.anyInt(),
						Mockito.anyObject(), Mockito.anyObject());
	}

	/**
	 * Assert common.
	 *
	 * @param ballotBoxListResourceWithPagination the ballotBox list resource with pagination
	 */
	@SuppressWarnings("unchecked")
	private void assertCommon(final BallotBoxListResourceWithPagination ballotBoxListResourceWithPagination) {

		assertEquals(2, ballotBoxListResourceWithPagination.getEntities().size());

		assertThat(ballotBoxListResourceWithPagination.getEntities(),
				hasItems(hasProperty("resourceId", is("1")), hasProperty("resourceId", is("2"))));

		assertThat(ballotBoxListResourceWithPagination.getEntities(),
				hasItems(hasProperty("title", is("Title BB1")), hasProperty("title", is("Title BB2"))));

		assertThat(ballotBoxListResourceWithPagination.getEntities(),
				hasItems(hasProperty("alias", is("AliasBB1")), hasProperty("alias", is("AliasBB2"))));

		assertThat(ballotBoxListResourceWithPagination.getEntities(), hasItems(hasProperty("status", is("New")), hasProperty("status", is("New"))));

		assertThat(ballotBoxListResourceWithPagination.getEntities(),
				hasItems(hasProperty("description", is("descriptionBB1")), hasProperty("description", is("descriptionBB2"))));

		assertThat(ballotBoxListResourceWithPagination.getEntities(),
				hasItems(hasProperty("electionEventId", is("1")), hasProperty("electionEventId", is("1"))));

		final ListPagination constestListPagination = ballotBoxListResourceWithPagination.getPagination();

		assertEquals("title", ballotBoxListResourceWithPagination.getElectionEventTitle());

		assertEquals(2, constestListPagination.getCount());
		assertEquals(5, constestListPagination.getLimit());
		assertEquals(0, constestListPagination.getOffset());
	}

	/**
	 * Assert test2.
	 *
	 * @param result the result
	 */
	private void assertTest2(final BallotBoxListResourceWithPagination result) {
		final ListSorting ballotBoxListSorting = result.getSort();
		assertEquals("title,modificationDate", ballotBoxListSorting.getOrderFieldName());
		assertEquals("ASC,DESC", ballotBoxListSorting.getOrderDirection());
	}

	/**
	 * Assert test3.
	 *
	 * @param result the result
	 */
	private void assertTest3(final BallotBoxListResourceWithPagination result) {
		final ListSorting ballotBoxListSorting = result.getSort();
		assertEquals("title,modificationDate", ballotBoxListSorting.getOrderFieldName());
		assertEquals("ASC,ASC", ballotBoxListSorting.getOrderDirection());

	}

	/**
	 * Assert default asc.
	 *
	 * @param result the result
	 */
	private void assertDefaultASC(final BallotBoxListResourceWithPagination result) {
		final ListSorting ballotBoxListSorting = result.getSort();
		assertEquals("title", ballotBoxListSorting.getOrderFieldName());
		assertEquals("ASC", ballotBoxListSorting.getOrderDirection());
	}

	/**
	 * Assert default desc.
	 *
	 * @param result the result
	 */
	private void assertDefaultDESC(final BallotBoxListResourceWithPagination result) {
		final ListSorting ballotBoxListSorting = result.getSort();
		assertEquals("title", ballotBoxListSorting.getOrderFieldName());
		assertEquals("DESC", ballotBoxListSorting.getOrderDirection());
	}
}
