/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCardSet.service.impl;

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
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetService;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.CreateUpdateVotingCardSetRequest;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.CreateVotingCardSetResponse;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.VotingCardSetData;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.VotingCardSetPage;
import ch.post.it.evoting.configuration.core.commons.error.CustomAbstractBindingResult;
import ch.post.it.evoting.configuration.core.commons.pagination.ListPagination;
import ch.post.it.evoting.configuration.core.commons.pagination.ListSorting;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;
import ch.post.it.evoting.configuration.core.votingCardSet.rest.controller.VotingCardSetController;
import ch.post.it.evoting.configuration.core.votingCardSet.rest.resource.VotingCardSetListResource;
import ch.post.it.evoting.configuration.core.votingCardSet.rest.resource.VotingCardSetListResourceWithPagination;
import ch.post.it.evoting.configuration.core.votingCardSet.service.VotingCardSetProxy;

/**
 * The Class VotingCardSetProxyImplTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ VotingCardSetProxyImpl.class })
public class VotingCardSetProxyImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final VotingCardSetProxy classUnderTest = new VotingCardSetProxyImpl();
	/**
	 * The real locale service.
	 */
	private final LocaleService realLocaleService = new LocaleServiceImpl();
	/**
	 * The votingCardSets.
	 */
	final private List<VotingCardSet> votingCardSets = new ArrayList<VotingCardSet>();
	/**
	 * The mock locale service.
	 */
	@Mock
	private LocaleService mockLocaleService;
	/**
	 * The mock votingCardSet service.
	 */
	@Mock
	private VotingCardSetService mockVotingCardSetService;
	/**
	 * The mock election event service.
	 */
	@Mock
	private ElectionEventService mockElectionEventService;
	/**
	 * The mock votingCardSet controller.
	 */
	@Mock
	private VotingCardSetController mockVotingCardSetController;
	/**
	 * The mock custom abstract binding result.
	 */
	@Mock
	private CustomAbstractBindingResult mockCustomAbstractBindingResult;
	@Mock
	private VotingCardSetDataValidator mockVotingCardSetDataValidator;
	/**
	 * The pagination info validator.
	 */
	private PaginationInfoValidator paginationInfoValidator;
	/**
	 * The votingCardSet page.
	 */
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
		ee.setAlias("AliasEE");
		ee.setStatus(Status.NEW);
		ee.setDescription("descriptionEE");
		ee.setCreated(date.getTime());
		ee.setLastModified(date.getTime());
		ee.setTitle("Title EE");

		final BallotBox bb1 = new BallotBox();
		bb1.setId("100");

		final BallotBox bb2 = new BallotBox();
		bb2.setId("200");

		final VotingCardSet vcs1 = new VotingCardSet();
		vcs1.setId("1");
		vcs1.setAlias("AliasBB1");
		vcs1.setStatus(Status.NEW);
		vcs1.setDescription("descriptionBB1");
		vcs1.setRequestedVotingCardsNumber(2000);
		vcs1.setLastModified(date.getTime());
		vcs1.setTitle("Title BB1");
		vcs1.setElectionEvent(ee);
		vcs1.setBallotBox(bb1);

		final VotingCardSet vcs2 = new VotingCardSet();
		vcs2.setId("2");
		vcs2.setAlias("AliasBB2");
		vcs2.setStatus(Status.NEW);
		vcs2.setDescription("descriptionBB2");
		vcs1.setRequestedVotingCardsNumber(3000);
		vcs2.setLastModified(date.getTime());
		vcs2.setTitle("Title BB2");
		vcs2.setElectionEvent(ee);
		vcs2.setBallotBox(bb2);

		votingCardSets.add(vcs1);
		votingCardSets.add(vcs2);

		votingCardSetPage = new VotingCardSetPage(0, 2L, 1, 2, 2, votingCardSets, "1", "title");

		paginationInfoValidator = new PaginationInfoValidator(realLocaleService);

		Whitebox.setInternalState(classUnderTest, "paginationInfoValidator", paginationInfoValidator);

		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test get votingCardSets happy path test1.
	 */
	@Test
	public void testGetVotingCardSetsWithPaginationHappyPathTest1() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		classUnderTest.getVotingCardSetsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();
	}

	/**
	 * Test get votingCardSets votingCardSet page null.
	 */
	@Test
	public void testGetVotingCardSetsWithPaginationVotingCardSetPageNull() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		Mockito.when(mockVotingCardSetService
						.getVotingCardSets(Mockito.anyString(), Mockito.anyInt(), Mockito.anyInt(), Mockito.anyObject(), Mockito.anyObject()))
				.thenReturn(null);

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest.getVotingCardSetsWithPagination("1", paginationInfo);

		/* Verify */
		Mockito.verify(mockLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		Mockito.verify(mockVotingCardSetService)
				.getVotingCardSets(Mockito.anyString(), Mockito.anyInt(), Mockito.anyInt(), Mockito.anyObject(), Mockito.anyObject());

		/* Assertions */
		assertEquals(0, result.getEntities().size());
	}

	/**
	 * Test get voting card sets normal multi fields test2.
	 */
	@Test
	public void testGetVotingCardSetsWithPaginationNormalMultiFieldsTest2() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title,modificationdate";
		final String orderDirections = "ASC,DESC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest.getVotingCardSetsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertTest2(result);

	}

	/**
	 * Test get voting card sets multi fields missing direction test3.
	 */
	@Test
	public void testGetVotingCardSetsWithPaginationMultiFieldsMissingDirectionTest3() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title,modificationdate";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest.getVotingCardSetsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertTest3(result);

	}

	/**
	 * Test get voting card sets multi direction missing field test4.
	 */
	@Test
	public void testGetVotingCardSetsWithPaginationMultiDirectionMissingFieldTest4() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC,DESC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest.getVotingCardSetsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result);
	}

	/**
	 * Test get voting card sets single field invalid field test5.
	 */
	@Test
	public void testGetVotingCardSetsWithPaginationSingleFieldInvalidFieldTest5() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid";
		final String orderDirections = "DESC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest.getVotingCardSetsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultDESC(result);

	}

	/**
	 * Test get voting card sets multi fields invalid second field test6.
	 */
	@Test
	public void testGetVotingCardSetsWithPaginationMultiFieldsInvalidSecondFieldTest6() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title, invalid";
		final String orderDirections = "DESC,ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest.getVotingCardSetsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultDESC(result);

	}

	/**
	 * Test get voting card sets multi fields invalid first field test7.
	 */
	@Test
	public void testGetVotingCardSetsWithPaginationMultiFieldsInvalidFirstFieldTest7() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "ASC,DESC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest.getVotingCardSetsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result);

	}

	/**
	 * Test get voting card sets multi fields invalid first field missing order test8.
	 */
	@Test
	public void testGetVotingCardSetsWithPaginationMultiFieldsInvalidFirstFieldMissingOrderTest8() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "DESC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest.getVotingCardSetsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultDESC(result);
	}

	/**
	 * Test get voting card sets multi fields invalid first field missing order test9.
	 */
	@Test
	public void testGetVotingCardSetsWithPaginationMultiFieldsInvalidFirstFieldMissingOrderTest9() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest.getVotingCardSetsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result);

	}

	/**
	 * Test get voting card sets multi fields invalid first field null order test10.
	 */
	@Test
	public void testGetVotingCardSetsWithPaginationMultiFieldsInvalidFirstFieldNullOrderTest10() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = null;

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest.getVotingCardSetsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result);

	}

	/**
	 * Test get voting card sets multi fields null field test11.
	 */
	@Test
	public void testGetVotingCardSetsWithPaginationMultiFieldsNullFieldTest11() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = null;
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest.getVotingCardSetsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();

		/* Assertions */
		assertCommon(result);
		assertDefaultASC(result);

	}

	/**
	 * Test get voting card sets multi fields missing field test12.
	 */
	@Test
	public void testGetVotingCardSetsWithPaginationMultiFieldsMissingFieldTest12() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest.getVotingCardSetsWithPagination("1", paginationInfo);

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
	 * Test get voting card sets both field direction null test15.
	 */
	@Test
	public void testGetVotingCardSetsWithPaginationBothFieldDirectionNullTest15() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = null;
		final String orderDirections = null;

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest.getVotingCardSetsWithPagination("1", paginationInfo);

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
	 * Test get voting card sets negative offse test16t.
	 */
	@Test
	public void testGetVotingCardSetsWithPaginationNegativepageNumberest16t() {

		/* Prepare Data */
		final String pageNumber = "-1";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest.getVotingCardSetsWithPagination("1", paginationInfo);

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
	 * Test get voting card sets negative page size test17.
	 */
	@Test
	public void testGetVotingCardSetsWithPaginationNegativePageSizeTest17() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "-5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest.getVotingCardSetsWithPagination("1", paginationInfo);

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
	 * Test get voting card sets null pageNumber test18.
	 */
	@Test
	public void testGetVotingCardSetsWithPaginationNullpageNumberTest18() {

		/* Prepare Data */
		final String pageNumber = null;
		final String pageSize = "-5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest.getVotingCardSetsWithPagination("1", paginationInfo);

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
	 * Test get voting card sets null page size test19.
	 */
	@Test
	public void testGetVotingCardSetsWithPaginationNullPageSizeTest19() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = null;
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest.getVotingCardSetsWithPagination("1", paginationInfo);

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
	 * Test get voting card sets big pageNumber test20.
	 */
	@Test
	public void testGetVotingCardSetsWithPaginationBigpageNumberTest20() {

		/* Prepare Data */
		final String pageNumber = "1834589347580934905703427570423756846704754075895656765";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest.getVotingCardSetsWithPagination("1", paginationInfo);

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
	 * Test get voting card sets invalid pageNumber test21.
	 */
	@Test
	public void testGetVotingCardSetsWithPaginationInvalidpageNumberTest21() {

		/* Prepare Data */
		final String pageNumber = "dfs";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest.getVotingCardSetsWithPagination("1", paginationInfo);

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
	 * Test get voting card sets big page size test22.
	 */
	@Test
	public void testGetVotingCardSetsWithPaginationBigPageSizeTest22() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "1834589347580934905703427570423756846704754075895656765";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest.getVotingCardSetsWithPagination("1", paginationInfo);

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
	 * Test get voting card sets invalid page size test23.
	 */
	@Test
	public void testGetVotingCardSetsWithPaginationInvalidPageSizeTest23() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "sdfd";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final VotingCardSetListResourceWithPagination result = classUnderTest.getVotingCardSetsWithPagination("1", paginationInfo);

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
	 * Test create voting card set happy path.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testCreateVotingCardSetHappyPath() throws Exception {

		// Preparation
		final String electionEventId = "1";

		final CreateUpdateVotingCardSetRequest requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setTitle("Title");
		requestData.setAlias("Alias");
		requestData.setDescription("Description");
		requestData.setElectionEventId(electionEventId);

		final CreateVotingCardSetResponse response = new CreateVotingCardSetResponse();
		response.setId("1");

		// Expectations
		PowerMockito.whenNew(CustomAbstractBindingResult.class).withArguments("CustomBinding").thenReturn(mockCustomAbstractBindingResult);

		Mockito.when(mockCustomAbstractBindingResult.hasFieldErrors()).thenReturn(false);

		Mockito.when(mockVotingCardSetService.createVotingCardSet(requestData)).thenReturn(response);

		// Execution
		classUnderTest.createVotingCardSet(requestData);

		/* Verify */
		Mockito.verify(mockVotingCardSetService).createVotingCardSet(requestData);
	}

	/**
	 * Test get voting card set happy path1.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testGetVotingCardSetHappyPath1() throws Exception {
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
		electionEvent.setId("100");
		electionEvent.setStatus(Status.NEW);

		final VotingCardSetData votingCardSetData = new VotingCardSetData();
		final VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setAlias("alias");
		votingCardSet.setCreated(date);
		votingCardSet.setDescription("desc");
		votingCardSet.setLastModified(date);
		votingCardSet.setId("100");
		votingCardSet.setStatus(Status.NEW);
		votingCardSet.setElectionEvent(electionEvent);
		votingCardSetData.getVotingCardSets().add(votingCardSet);
		votingCardSetData.setElectionEventTitle("title");

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById("100")).thenReturn(electionEventData);

		Mockito.when(mockVotingCardSetService.getVotingCardSetById("100")).thenReturn(votingCardSetData);

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		/* Execution */
		final VotingCardSetListResource votingCardSetListResource = classUnderTest.getVotingCardSets("id", "100", "100");

		/* Verify */
		Mockito.verify(mockVotingCardSetService, Mockito.times(1)).getVotingCardSetById("100");

		Mockito.verify(mockLocaleService, Mockito.times(1)).getCurrentUserLocale();

		assertNotNull(votingCardSetListResource);
		assertEquals("alias", votingCardSetListResource.getEntities().get(0).getAlias());
		assertEquals("desc", votingCardSetListResource.getEntities().get(0).getDescription());
		assertEquals("100", votingCardSetListResource.getEntities().get(0).getResourceId());
		assertEquals("New", votingCardSetListResource.getEntities().get(0).getStatus());
		assertNotNull(votingCardSetListResource.getElectionEventTitle());
		assertNotNull(votingCardSetListResource.getResourceType());
		assertEquals("VotingCardSet", votingCardSetListResource.getResourceType());
	}

	/**
	 * Test get voting card sets not selectable field test1.
	 */
	@Test
	public void testGetVotingCardSetsNotSelectableFieldTest1() {

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById("1")).thenReturn(electionEventData);

		/* Execution */
		final VotingCardSetListResource votingCardSetListResource = classUnderTest.getVotingCardSets("wrongField", "100", "1");

		assertNotNull(votingCardSetListResource);
		assertEquals("votingCardSet.field.not.supported", votingCardSetListResource.getErrors().get(0).getCode());
		assertEquals("wrongField", votingCardSetListResource.getErrors().get(0).getField());
		assertEquals("VotingCardSet", votingCardSetListResource.getErrors().get(0).getResource());
	}

	/**
	 * Test get voting card set returned election event id not match.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testGetVotingCardSetReturnedElectionEventIdNotMatch() throws Exception {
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

		final VotingCardSetData votingCardSetData = new VotingCardSetData();
		final VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setAlias("alias");
		votingCardSet.setCreated(date);
		votingCardSet.setDescription("desc");
		votingCardSet.setLastModified(date);
		votingCardSet.setId("100");
		votingCardSet.setStatus(Status.NEW);
		votingCardSet.setElectionEvent(electionEvent);
		votingCardSetData.getVotingCardSets().add(votingCardSet);
		votingCardSetData.setElectionEventTitle("title");

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById("100")).thenReturn(electionEventData);

		Mockito.when(mockVotingCardSetService.getVotingCardSetById("100")).thenReturn(votingCardSetData);

		/* Execution */
		final VotingCardSetListResource votingCardSetListResource = classUnderTest.getVotingCardSets("id", "100", "100");

		/* Verify */
		Mockito.verify(mockVotingCardSetService, Mockito.times(1)).getVotingCardSetById("100");

		assertNotNull(votingCardSetListResource);
		assertEquals("votingCardSet.election.event.id.error", votingCardSetListResource.getErrors().get(0).getCode());
		assertEquals("electionEventId", votingCardSetListResource.getErrors().get(0).getField());
		assertEquals("VotingCardSet", votingCardSetListResource.getErrors().get(0).getResource());
	}

	/**
	 * Test update voting card set happy path1.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testUpdateVotingCardSetHappyPath1() throws Exception {
		/* Prepare Data */
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("eeID");
		electionEvent.setTitle("eeTitle");

		final String electionEventId = electionEvent.getId();

		final VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId("vcsID");
		votingCardSet.setAlias("vcsAlias");
		votingCardSet.setTitle("vcsTitle");
		votingCardSet.setDescription("vcsDescription");
		votingCardSet.setRequestedVotingCardsNumber(3000);
		votingCardSet.setLastModified(new Date());
		votingCardSet.setStatus(Status.NEW);
		votingCardSet.setElectionEvent(electionEvent);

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
		votingCardSet.setBallotBox(ballotBox);

		final String votingCardSetId = votingCardSet.getId();

		final VotingCardSetData votingCardSetData = new VotingCardSetData();
		votingCardSetData.getVotingCardSets().add(votingCardSet);
		votingCardSetData.setElectionEventTitle(electionEvent.getTitle());

		final CreateUpdateVotingCardSetRequest requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setRequestedVotingCardsNumber("1000");

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById("eeID")).thenReturn(electionEventData);

		Mockito.when(mockVotingCardSetService.updateVotingCardSetById(requestData, votingCardSetId)).thenReturn(votingCardSetData);

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		/* Execution */
		final VotingCardSetListResource VotingCardSetListResource = classUnderTest
				.updateVotingCardSets(requestData, "id", votingCardSetId, electionEventId);

		/* Verify */
		Mockito.verify(mockVotingCardSetService, Mockito.times(1)).updateVotingCardSetById(requestData, votingCardSetId);

		assertNotNull(VotingCardSetListResource);
		assertEquals(votingCardSetId, VotingCardSetListResource.getEntities().get(0).getResourceId());
		assertEquals("vcsTitle", VotingCardSetListResource.getEntities().get(0).getTitle());
		assertEquals("vcsAlias", VotingCardSetListResource.getEntities().get(0).getAlias());
		assertEquals("vcsDescription", VotingCardSetListResource.getEntities().get(0).getDescription());
		assertEquals("3000", VotingCardSetListResource.getEntities().get(0).getRequestedVotingCardsNumber());
		assertEquals(votingCardSetId, VotingCardSetListResource.getEntities().get(0).getResourceId());
		assertEquals("New", VotingCardSetListResource.getEntities().get(0).getStatus());
		assertNotNull(VotingCardSetListResource.getElectionEventTitle());
	}

	/**
	 * Test update voting card set not supported selectable field.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testUpdateVotingCardSetNotSupportedSelectableField() throws Exception {
		/* Prepare Data */
		final CreateUpdateVotingCardSetRequest requestData = new CreateUpdateVotingCardSetRequest();

		/* Execution */
		final VotingCardSetListResource VotingCardSetListResource = classUnderTest.updateVotingCardSets(requestData, "invalid", "100", "1");

		/* Verify */
		assertNotNull(VotingCardSetListResource);
		assertEquals("VotingCardSet", VotingCardSetListResource.getErrors().get(0).getResource());
		assertEquals("invalid", VotingCardSetListResource.getErrors().get(0).getField());
		assertEquals("votingCardSet.invalid.field.not.supported", VotingCardSetListResource.getErrors().get(0).getCode());
	}

	/**
	 * Test update voting card set returned election event title dont match.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testUpdateVotingCardSetReturnedElectionEventTitleDontMatch() throws Exception {

		/* Prepare Data */
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("eeID");
		electionEvent.setTitle("eeTitle");

		final String electionEventId = electionEvent.getId();

		final VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId("vcsID");
		votingCardSet.setAlias("vcsAlias");
		votingCardSet.setTitle("vcsTitle");
		votingCardSet.setDescription("vcsDescription");
		votingCardSet.setRequestedVotingCardsNumber(3000);
		votingCardSet.setLastModified(new Date());
		votingCardSet.setStatus(Status.NEW);
		votingCardSet.setElectionEvent(electionEvent);

		final String votingCardSetId = votingCardSet.getId();

		final VotingCardSetData votingCardSetData = new VotingCardSetData();
		votingCardSetData.getVotingCardSets().add(votingCardSet);
		votingCardSetData.setElectionEventTitle(electionEvent.getTitle());
		// we set a different election event title
		votingCardSetData.setElectionEventTitle("different title");

		final CreateUpdateVotingCardSetRequest requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setRequestedVotingCardsNumber("1000");

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById("eeID")).thenReturn(electionEventData);

		Mockito.when(mockVotingCardSetService.updateVotingCardSetById(requestData, votingCardSetId)).thenReturn(votingCardSetData);

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		/* Execution */
		final VotingCardSetListResource votingCardSetListResource = classUnderTest
				.updateVotingCardSets(requestData, "id", votingCardSetId, electionEventId);

		/* Verify */
		Mockito.verify(mockVotingCardSetService, Mockito.times(1)).updateVotingCardSetById(requestData, votingCardSetId);

		assertNotNull(votingCardSetListResource);
		assertEquals("votingCardSet.election.event.title.error", votingCardSetListResource.getErrors().get(0).getCode());
		assertEquals("electionEventTitle", votingCardSetListResource.getErrors().get(0).getField());
		assertEquals("VotingCardSet", votingCardSetListResource.getErrors().get(0).getResource());
	}

	/**
	 * Test update voting card set returned election event id dont match.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testUpdateVotingCardSetReturnedElectionEventIdDontMatch() throws Exception {

		/* Prepare Data */
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("eeID");
		electionEvent.setTitle("eeTitle");

		final String electionEventId = electionEvent.getId();

		final VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId("vcsID");
		votingCardSet.setAlias("vcsAlias");
		votingCardSet.setTitle("vcsTitle");
		votingCardSet.setDescription("vcsDescription");
		votingCardSet.setRequestedVotingCardsNumber(3000);
		votingCardSet.setLastModified(new Date());
		votingCardSet.setStatus(Status.NEW);
		votingCardSet.setElectionEvent(electionEvent);

		final String votingCardSetId = votingCardSet.getId();

		final VotingCardSetData votingCardSetData = new VotingCardSetData();
		votingCardSetData.getVotingCardSets().add(votingCardSet);
		votingCardSetData.setElectionEventTitle(electionEvent.getTitle());

		final CreateUpdateVotingCardSetRequest requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setRequestedVotingCardsNumber("1000");

		/*
		 * We assume that the returned voting card set data is from a different election event
		 */
		final ElectionEvent diffElectionEvent = new ElectionEvent();
		diffElectionEvent.setId("diffEeID");
		votingCardSet.setElectionEvent(diffElectionEvent);

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById("eeID")).thenReturn(electionEventData);

		PowerMockito.whenNew(CustomAbstractBindingResult.class).withArguments("CustomBinding").thenReturn(mockCustomAbstractBindingResult);

		Mockito.when(mockVotingCardSetService.updateVotingCardSetById(requestData, votingCardSetId)).thenReturn(votingCardSetData);

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		/* Execution */
		final VotingCardSetListResource VotingCardSetListResource = classUnderTest
				.updateVotingCardSets(requestData, "id", votingCardSetId, electionEventId);

		/* Verify */
		Mockito.verify(mockVotingCardSetService, Mockito.times(1)).updateVotingCardSetById(requestData, votingCardSetId);

		assertNotNull(VotingCardSetListResource);
		assertEquals("votingCardSet.election.event.id.error", VotingCardSetListResource.getErrors().get(0).getCode());
		assertEquals("electionEventId", VotingCardSetListResource.getErrors().get(0).getField());
		assertEquals("VotingCardSet", VotingCardSetListResource.getErrors().get(0).getResource());
	}

	/**
	 * Execute common mocks.
	 */
	private void executeCommonMocks() {

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		Mockito.when(mockVotingCardSetService
						.getVotingCardSets(Mockito.anyString(), Mockito.anyInt(), Mockito.anyInt(), Mockito.anyObject(), Mockito.anyObject()))
				.thenReturn(votingCardSetPage);
	}

	/**
	 * Verify common mocks.
	 */
	private void verifyCommonMocks() {

		Mockito.verify(mockLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		Mockito.verify(mockVotingCardSetService)
				.getVotingCardSets(Mockito.anyString(), Mockito.anyInt(), Mockito.anyInt(), Mockito.anyObject(), Mockito.anyObject());
	}

	/**
	 * Assert common.
	 *
	 * @param votingCardSetListResourceWithPagination the votingCardSet list resource with pagination
	 */
	@SuppressWarnings("unchecked")
	private void assertCommon(final VotingCardSetListResourceWithPagination votingCardSetListResourceWithPagination) {

		assertEquals(2, votingCardSetListResourceWithPagination.getEntities().size());

		assertThat(votingCardSetListResourceWithPagination.getEntities(),
				hasItems(hasProperty("resourceId", is("1")), hasProperty("resourceId", is("2"))));

		assertThat(votingCardSetListResourceWithPagination.getEntities(),
				hasItems(hasProperty("title", is("Title BB1")), hasProperty("title", is("Title BB2"))));

		assertThat(votingCardSetListResourceWithPagination.getEntities(),
				hasItems(hasProperty("alias", is("AliasBB1")), hasProperty("alias", is("AliasBB2"))));

		assertThat(votingCardSetListResourceWithPagination.getEntities(),
				hasItems(hasProperty("status", is("New")), hasProperty("status", is("New"))));

		assertThat(votingCardSetListResourceWithPagination.getEntities(),
				hasItems(hasProperty("description", is("descriptionBB1")), hasProperty("description", is("descriptionBB2"))));

		assertThat(votingCardSetListResourceWithPagination.getEntities(),
				hasItems(hasProperty("electionEventId", is("1")), hasProperty("electionEventId", is("1"))));

		final ListPagination constestListPagination = votingCardSetListResourceWithPagination.getPagination();

		assertEquals("title", votingCardSetListResourceWithPagination.getElectionEventTitle());

		assertEquals(2, constestListPagination.getCount());
		assertEquals(5, constestListPagination.getLimit());
		assertEquals(0, constestListPagination.getOffset());
	}

	/**
	 * Assert test2.
	 *
	 * @param result the result
	 */
	private void assertTest2(final VotingCardSetListResourceWithPagination result) {
		final ListSorting votingCardSetListSorting = result.getSort();
		assertEquals("title,modificationDate", votingCardSetListSorting.getOrderFieldName());
		assertEquals("ASC,DESC", votingCardSetListSorting.getOrderDirection());
	}

	/**
	 * Assert test3.
	 *
	 * @param result the result
	 */
	private void assertTest3(final VotingCardSetListResourceWithPagination result) {
		final ListSorting votingCardSetListSorting = result.getSort();
		assertEquals("title,modificationDate", votingCardSetListSorting.getOrderFieldName());
		assertEquals("ASC,ASC", votingCardSetListSorting.getOrderDirection());

	}

	/**
	 * Assert default asc.
	 *
	 * @param result the result
	 */
	private void assertDefaultASC(final VotingCardSetListResourceWithPagination result) {
		final ListSorting votingCardSetListSorting = result.getSort();
		assertEquals("title", votingCardSetListSorting.getOrderFieldName());
		assertEquals("ASC", votingCardSetListSorting.getOrderDirection());
	}

	/**
	 * Assert default desc.
	 *
	 * @param result the result
	 */
	private void assertDefaultDESC(final VotingCardSetListResourceWithPagination result) {
		final ListSorting votingCardSetListSorting = result.getSort();
		assertEquals("title", votingCardSetListSorting.getOrderFieldName());
		assertEquals("DESC", votingCardSetListSorting.getOrderDirection());
	}
}
