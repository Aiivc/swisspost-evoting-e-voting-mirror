/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballot.service.impl;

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
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotService;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotData;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotPage;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.CreateBallotResponse;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.CreateUpdateBallotRequest;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxData;
import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.commons.locale.impl.LocaleServiceImpl;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestsBallots;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.ballot.rest.controller.BallotController;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.BallotListResource;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.BallotListResourceWithPagination;
import ch.post.it.evoting.configuration.core.ballot.service.BallotProxy;
import ch.post.it.evoting.configuration.core.commons.pagination.ListPagination;
import ch.post.it.evoting.configuration.core.commons.pagination.ListSorting;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;

/**
 * The Class BallotProxyImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class BallotProxyImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final BallotProxy classUnderTest = new BallotProxyImpl();
	/**
	 * The real locale service.
	 */
	private final LocaleService realLocaleService = new LocaleServiceImpl();
	/**
	 * Pagination info validator
	 */
	@Spy
	private final PaginationInfoValidator paginationInfoValidator = new PaginationInfoValidator(realLocaleService);
	/**
	 * The ballots.
	 */
	final private List<Ballot> ballots = new ArrayList<Ballot>();
	/**
	 * The mock locale service.
	 */
	@Mock
	private LocaleService mockLocaleService;
	/**
	 * The mock ballot service.
	 */
	@Mock
	private BallotService mockBallotService;
	/**
	 * The mock ballot box service.
	 */
	@Mock
	private BallotBoxService mockBallotBoxService;
	/**
	 * The mock election event service.
	 */
	@Mock
	private ElectionEventService mockElectionEventService;
	/**
	 * The mock ballot controller.
	 */
	@Mock
	private BallotController mockBallotController;
	/**
	 * The mock ballot data validator.
	 */
	@Mock
	private BallotDataValidator mockBallotDataValidator;
	/**
	 * The ballot page.
	 */
	private BallotPage ballotPage;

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
		e1.setGracePeriod(5555);

		Ballot b1 = new Ballot();
		b1.setId("1");
		b1.setAlias("Alias1");
		b1.setStatus(Status.NEW);
		b1.setDescription("dec1");
		b1.setLastModified(date.getTime());
		b1.setTitle("Title 1");
		b1.setElectionEvent(e1);

		Ballot b2 = new Ballot();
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
	}

	/**
	 * Test get ballots happy path test1.
	 */
	@Test
	public void testGetBallotsWithPaginationHappyPathTest1() {

		/* Prepare Data */
		String pageNumber = "0";
		String pageSize = "5";
		String orderFieldNames = "title";
		String orderDirections = "ASC";

		PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		classUnderTest.getBallotsWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();
	}

	/**
	 * Test get ballots ballot page null.
	 */
	@Test
	public void testGetBallotsWithPaginationBallotPageNull() {

		/* Prepare Data */
		String pageNumber = "0";
		String pageSize = "5";
		String orderFieldNames = "title";
		String orderDirections = "ASC";

		PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		Mockito.when(mockBallotService.getBallots(Mockito.anyString(), Mockito.anyInt(), Mockito.anyInt(), Mockito.any(), Mockito.any()))
				.thenReturn(null);

		/* Execution */
		BallotListResourceWithPagination result = classUnderTest.getBallotsWithPagination("1", paginationInfo);

		/* Verify */
		Mockito.verify(mockLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		Mockito.verify(mockBallotService)
				.getBallots(Mockito.anyString(), Mockito.anyInt(), Mockito.anyInt(), Mockito.any(), Mockito.any());

		/* Assertions */
		assertEquals(0, result.getEntities().size());
	}

	/**
	 * Test get election events normal multi fields test2.
	 */
	@Test
	public void testGetBallotsWithPaginationNormalMultiFieldsTest2() {

		/* Prepare Data */
		String pageNumber = "0";
		String pageSize = "5";
		String orderFieldNames = "title,modificationdate";
		String orderDirections = "ASC,DESC";

		PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		BallotListResourceWithPagination result = classUnderTest.getBallotsWithPagination("1", paginationInfo);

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
	public void testGetBallotsWithPaginationMultiFieldsMissingDirectionTest3() {

		/* Prepare Data */
		String pageNumber = "0";
		String pageSize = "5";
		String orderFieldNames = "title,modificationdate";
		String orderDirections = "ASC";

		PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		BallotListResourceWithPagination result = classUnderTest.getBallotsWithPagination("1", paginationInfo);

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
	public void testGetBallotsWithPaginationMultiDirectionMissingFieldTest4() {

		/* Prepare Data */
		String pageNumber = "0";
		String pageSize = "5";
		String orderFieldNames = "title";
		String orderDirections = "ASC,DESC";

		PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		BallotListResourceWithPagination result = classUnderTest.getBallotsWithPagination("1", paginationInfo);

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
	public void testGetBallotsWithPaginationSingleFieldInvalidFieldTest5() {

		/* Prepare Data */
		String pageNumber = "0";
		String pageSize = "5";
		String orderFieldNames = "invalid";
		String orderDirections = "DESC";

		PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		BallotListResourceWithPagination result = classUnderTest.getBallotsWithPagination("1", paginationInfo);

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
	public void testGetBallotsWithPaginationMultiFieldsInvalidSecondFieldTest6() {

		/* Prepare Data */
		String pageNumber = "0";
		String pageSize = "5";
		String orderFieldNames = "title, invalid";
		String orderDirections = "DESC,ASC";

		PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		BallotListResourceWithPagination result = classUnderTest.getBallotsWithPagination("1", paginationInfo);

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
	public void testGetBallotsWithPaginationMultiFieldsInvalidFirstFieldTest7() {

		/* Prepare Data */
		String pageNumber = "0";
		String pageSize = "5";
		String orderFieldNames = "invalid, title";
		String orderDirections = "ASC,DESC";

		PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		BallotListResourceWithPagination result = classUnderTest.getBallotsWithPagination("1", paginationInfo);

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
	public void testGetBallotsWithPaginationMultiFieldsInvalidFirstFieldMissingOrderTest8() {

		/* Prepare Data */
		String pageNumber = "0";
		String pageSize = "5";
		String orderFieldNames = "invalid, title";
		String orderDirections = "DESC";

		PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		BallotListResourceWithPagination result = classUnderTest.getBallotsWithPagination("1", paginationInfo);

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
	public void testGetBallotsWithPaginationMultiFieldsInvalidFirstFieldMissingOrderTest9() {

		/* Prepare Data */
		String pageNumber = "0";
		String pageSize = "5";
		String orderFieldNames = "invalid, title";
		String orderDirections = "";

		PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		BallotListResourceWithPagination result = classUnderTest.getBallotsWithPagination("1", paginationInfo);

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
	public void testGetBallotsWithPaginationMultiFieldsInvalidFirstFieldNullOrderTest10() {

		/* Prepare Data */
		String pageNumber = "0";
		String pageSize = "5";
		String orderFieldNames = "invalid, title";
		String orderDirections = null;

		PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		BallotListResourceWithPagination result = classUnderTest.getBallotsWithPagination("1", paginationInfo);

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
	public void testGetBallotsWithPaginationMultiFieldsNullFieldTest11() {

		/* Prepare Data */
		String pageNumber = "0";
		String pageSize = "5";
		String orderFieldNames = null;
		String orderDirections = "ASC";

		PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		BallotListResourceWithPagination result = classUnderTest.getBallotsWithPagination("1", paginationInfo);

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
	public void testGetBallotsWithPaginationMultiFieldsMissingFieldTest12() {

		/* Prepare Data */
		String pageNumber = "0";
		String pageSize = "5";
		String orderFieldNames = "";
		String orderDirections = "ASC";

		PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		BallotListResourceWithPagination result = classUnderTest.getBallotsWithPagination("1", paginationInfo);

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
	public void testGetBallotsWithPaginationBothFieldDirectionNullTest15() {

		/* Prepare Data */
		String pageNumber = "0";
		String pageSize = "5";
		String orderFieldNames = null;
		String orderDirections = null;

		PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		BallotListResourceWithPagination result = classUnderTest.getBallotsWithPagination("1", paginationInfo);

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
	public void testGetBallotsWithPaginationNegativepageNumberest16t() {

		/* Prepare Data */
		String pageNumber = "-1";
		String pageSize = "5";
		String orderFieldNames = "title";
		String orderDirections = "ASC";

		PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		BallotListResourceWithPagination result = classUnderTest.getBallotsWithPagination("1", paginationInfo);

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
	public void testGetBallotsWithPaginationNegativePageSizeTest17() {

		/* Prepare Data */
		String pageNumber = "0";
		String pageSize = "-5";
		String orderFieldNames = "title";
		String orderDirections = "ASC";

		PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		BallotListResourceWithPagination result = classUnderTest.getBallotsWithPagination("1", paginationInfo);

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
	public void testGetBallotsWithPaginationNullpageNumberTest18() {

		/* Prepare Data */
		String pageNumber = null;
		String pageSize = "-5";
		String orderFieldNames = "title";
		String orderDirections = "ASC";

		PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		BallotListResourceWithPagination result = classUnderTest.getBallotsWithPagination("1", paginationInfo);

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
	public void testGetBallotsWithPaginationNullPageSizeTest19() {

		/* Prepare Data */
		String pageNumber = "0";
		String pageSize = null;
		String orderFieldNames = "title";
		String orderDirections = "ASC";

		PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		BallotListResourceWithPagination result = classUnderTest.getBallotsWithPagination("1", paginationInfo);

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
	public void testGetBallotsWithPaginationBigpageNumberTest20() {

		/* Prepare Data */
		String pageNumber = "1834589347580934905703427570423756846704754075895656765";
		String pageSize = "5";
		String orderFieldNames = "title";
		String orderDirections = "ASC";

		PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		BallotListResourceWithPagination result = classUnderTest.getBallotsWithPagination("1", paginationInfo);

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
	public void testGetBallotsWithPaginationInvalidpageNumberTest21() {

		/* Prepare Data */
		String pageNumber = "dfs";
		String pageSize = "5";
		String orderFieldNames = "title";
		String orderDirections = "ASC";

		PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		BallotListResourceWithPagination result = classUnderTest.getBallotsWithPagination("1", paginationInfo);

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
	public void testGetBallotsWithPaginationBigPageSizeTest22() {

		/* Prepare Data */
		String pageNumber = "0";
		String pageSize = "1834589347580934905703427570423756846704754075895656765";
		String orderFieldNames = "title";
		String orderDirections = "ASC";

		PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		BallotListResourceWithPagination result = classUnderTest.getBallotsWithPagination("1", paginationInfo);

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
	public void testGetBallotsWithPaginationInvalidPageSizeTest23() {

		/* Prepare Data */
		String pageNumber = "0";
		String pageSize = "sdfd";
		String orderFieldNames = "title";
		String orderDirections = "ASC";

		PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		BallotListResourceWithPagination result = classUnderTest.getBallotsWithPagination("1", paginationInfo);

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
	 * Creates the ballot happy path.
	 */
	@Test
	public void testCreateBallotHappyPath() {
		// Preparation
		String electionEventId = "1";

		CreateUpdateBallotRequest requestData = new CreateUpdateBallotRequest();
		requestData.setTitle("Title");
		requestData.setAlias("Alias");
		requestData.setDescription("Description");
		requestData.setElectionEventId(electionEventId);

		CreateBallotResponse response = new CreateBallotResponse();
		response.setId("1");

		// Expectations
		Mockito.when(mockBallotService.createBallot(requestData)).thenReturn(response);

		// Execution
		classUnderTest.createBallot(requestData);

		/* Verify */
		Mockito.verify(mockBallotService).createBallot(requestData);
	}

	/**
	 * Test get ballot happy path1.
	 */
	@Test
	public void testGetBallotHappyPath1() {
		/* Prepare Data */

		ElectionEvent electionEvent = new ElectionEvent();
		Date date = new Date();
		electionEvent.setAlias("alias");
		electionEvent.setCreated(date);
		electionEvent.setDateFrom(date);
		electionEvent.setDateTo(date);
		electionEvent.setDescription("desc");
		electionEvent.setLastModified(date);
		electionEvent.setId("100");
		electionEvent.setStatus(Status.NEW);
		electionEvent.setGracePeriod(5555);
		ElectionEventData electionEventData = new ElectionEventData();

		BallotData ballotData = new BallotData();
		Ballot ballot = new Ballot();
		ballot.setAlias("alias");
		ballot.setCreated(date);
		ballot.setDescription("desc");
		ballot.setLastModified(date);
		ballot.setId("100");
		ballot.setStatus(Status.NEW);
		ballot.setElectionEvent(electionEvent);

		Contest contest = new Contest();
		contest.setAlias("alias");
		contest.setCreated(date);
		contest.setDescription("desc");
		contest.setLastModified(date);
		contest.setId("100");
		contest.setStatus(Status.NEW);
		contest.setElectionEvent(electionEvent);

		ContestsBallots contestsBallots = new ContestsBallots();
		contestsBallots.getPrimaryKey().setBallot(ballot);
		contestsBallots.getPrimaryKey().setContest(contest);

		ballot.getContestsBallots().add(contestsBallots);
		contest.getContestsBallots().add(contestsBallots);
		contestsBallots.getPrimaryKey().setBallot(ballot);
		contestsBallots.getPrimaryKey().setContest(contest);

		ballotData.getBallots().add(ballot);
		ballotData.setElectionEventTitle("title");

		BallotBox ballotBox = new BallotBox();
		ballotBox.setId("1");
		ballotBox.setAlias("alias");
		ballotBox.setDescription("descr");
		ballotBox.setCreated(date);
		ballotBox.setLastModified(date);
		ballotBox.setDateFrom(date);
		ballotBox.setDateTo(date);
		ballotBox.setStatus(Status.NEW);
		ballotBox.setTitle("title");
		electionEvent.setGracePeriod(4444);
		ballotBox.setBallot(ballot);
		ballotBox.setElectionEvent(electionEvent);

		ballot.getBallotBoxes().add(ballotBox);

		BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.setElectionEventTitle("title");
		ballotBoxData.getBallotBoxes().add(ballotBox);

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById("100")).thenReturn(electionEventData);

		Mockito.when(mockBallotService.getBallotById("100")).thenReturn(ballotData);

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		/* Execution */
		BallotListResource ballotListResource = classUnderTest.getBallots("id", "100", "100");

		/* Verify */
		Mockito.verify(mockBallotService, Mockito.times(1)).getBallotById("100");

		Mockito.verify(mockLocaleService, Mockito.times(1)).getCurrentUserLocale();

		assertNotNull(ballotListResource);
		assertEquals("alias", ballotListResource.getEntities().get(0).getAlias());
		assertEquals("desc", ballotListResource.getEntities().get(0).getDescription());
		assertEquals("100", ballotListResource.getEntities().get(0).getResourceId());
		assertEquals("New", ballotListResource.getEntities().get(0).getStatus());
		assertNotNull(ballotListResource.getElectionEventTitle());
		assertNotNull(ballotListResource.getResourceType());
		assertEquals("Ballot", ballotListResource.getResourceType());
		assertNotNull(ballotListResource.getEntities().get(0).getBoundContests());
		assertEquals(1, ballotListResource.getEntities().get(0).getBoundContests().size());

		assertEquals(1, ballotListResource.getEntities().get(0).getBoundBallotBoxes().size());

		assertEquals("alias", ballotListResource.getEntities().get(0).getBoundBallotBoxes().get(0).getAlias());
		assertEquals("title", ballotListResource.getEntities().get(0).getBoundBallotBoxes().get(0).getTitle());
		assertEquals("descr", ballotListResource.getEntities().get(0).getBoundBallotBoxes().get(0).getDescription());
		assertNotNull(ballotListResource.getEntities().get(0).getBoundBallotBoxes().get(0).getDateFrom());
		assertNotNull(ballotListResource.getEntities().get(0).getBoundBallotBoxes().get(0).getDateTo());
		assertNotNull(ballotListResource.getEntities().get(0).getBoundBallotBoxes().get(0).getStatus());
		assertNotNull(ballotListResource.getEntities().get(0).getBoundBallotBoxes().get(0).getModificationDate());
	}

	/**
	 * Test get ballot happy path1 with not ballot boxes.
	 */
	@Test
	public void testGetBallotHappyPath1WithNotBallotBoxes() {
		/* Prepare Data */

		ElectionEvent electionEvent = new ElectionEvent();
		Date date = new Date();
		electionEvent.setAlias("alias");
		electionEvent.setCreated(date);
		electionEvent.setDateFrom(date);
		electionEvent.setDateTo(date);
		electionEvent.setDescription("desc");
		electionEvent.setLastModified(date);
		electionEvent.setId("100");
		electionEvent.setStatus(Status.NEW);
		electionEvent.setGracePeriod(5555);

		BallotData ballotData = new BallotData();
		Ballot ballot = new Ballot();
		ballot.setAlias("alias");
		ballot.setCreated(date);
		ballot.setDescription("desc");
		ballot.setLastModified(date);
		ballot.setId("100");
		ballot.setStatus(Status.NEW);
		ballot.setElectionEvent(electionEvent);

		Contest contest = new Contest();
		contest.setAlias("alias");
		contest.setCreated(date);
		contest.setDescription("desc");
		contest.setLastModified(date);
		contest.setId("100");
		contest.setStatus(Status.NEW);
		contest.setElectionEvent(electionEvent);

		ContestsBallots contestsBallots = new ContestsBallots();
		contestsBallots.getPrimaryKey().setBallot(ballot);
		contestsBallots.getPrimaryKey().setContest(contest);

		ballot.getContestsBallots().add(contestsBallots);
		contest.getContestsBallots().add(contestsBallots);
		contestsBallots.getPrimaryKey().setBallot(ballot);
		contestsBallots.getPrimaryKey().setContest(contest);

		ballotData.getBallots().add(ballot);
		ballotData.setElectionEventTitle("title");

		ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById("100")).thenReturn(electionEventData);

		Mockito.when(mockBallotService.getBallotById("100")).thenReturn(ballotData);

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		/* Execution */
		BallotListResource ballotListResource = classUnderTest.getBallots("id", "100", "100");

		/* Verify */
		Mockito.verify(mockBallotService, Mockito.times(1)).getBallotById("100");

		Mockito.verify(mockLocaleService, Mockito.times(1)).getCurrentUserLocale();

		assertNotNull(ballotListResource);
		assertEquals("alias", ballotListResource.getEntities().get(0).getAlias());
		assertEquals("desc", ballotListResource.getEntities().get(0).getDescription());
		assertEquals("100", ballotListResource.getEntities().get(0).getResourceId());
		assertEquals("New", ballotListResource.getEntities().get(0).getStatus());
		assertNotNull(ballotListResource.getElectionEventTitle());
		assertNotNull(ballotListResource.getResourceType());
		assertEquals("Ballot", ballotListResource.getResourceType());
		assertNotNull(ballotListResource.getEntities().get(0).getBoundContests());
		assertEquals(1, ballotListResource.getEntities().get(0).getBoundContests().size());

		assertEquals(0, ballotListResource.getEntities().get(0).getBoundBallotBoxes().size());
	}

	/**
	 * Test get ballot happy path no b ound contests.
	 */
	@Test
	public void testGetBallotHappyPathNoBoundContests() {
		/* Prepare Data */

		ElectionEvent electionEvent = new ElectionEvent();
		Date date = new Date();
		electionEvent.setAlias("alias");
		electionEvent.setCreated(date);
		electionEvent.setDateFrom(date);
		electionEvent.setDateTo(date);
		electionEvent.setDescription("desc");
		electionEvent.setLastModified(date);
		electionEvent.setId("100");
		electionEvent.setStatus(Status.NEW);
		electionEvent.setGracePeriod(5555);

		BallotData ballotData = new BallotData();
		Ballot ballot = new Ballot();
		ballot.setAlias("alias");
		ballot.setCreated(date);
		ballot.setDescription("desc");
		ballot.setLastModified(date);
		ballot.setId("100");
		ballot.setStatus(Status.NEW);
		ballot.setElectionEvent(electionEvent);

		ballotData.getBallots().add(ballot);
		ballotData.setElectionEventTitle("title");

		ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById("100")).thenReturn(electionEventData);

		Mockito.when(mockBallotService.getBallotById("100")).thenReturn(ballotData);

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		/* Execution */

		BallotListResource ballotListResource = classUnderTest.getBallots("id", "100", "100");

		/* Verify */
		Mockito.verify(mockBallotService, Mockito.times(1)).getBallotById("100");

		Mockito.verify(mockLocaleService, Mockito.times(1)).getCurrentUserLocale();

		assertNotNull(ballotListResource);
		assertEquals("alias", ballotListResource.getEntities().get(0).getAlias());
		assertEquals("desc", ballotListResource.getEntities().get(0).getDescription());
		assertEquals("100", ballotListResource.getEntities().get(0).getResourceId());
		assertEquals("New", ballotListResource.getEntities().get(0).getStatus());
		assertNotNull(ballotListResource.getElectionEventTitle());
		assertNotNull(ballotListResource.getResourceType());
		assertEquals("Ballot", ballotListResource.getResourceType());
		assertNotNull(ballotListResource.getEntities().get(0).getBoundContests());
		assertEquals(0, ballotListResource.getEntities().get(0).getBoundContests().size());
	}

	/**
	 * Test get ballots not selectable field test1.
	 */
	@Test
	public void testGetBallotsNotSelectableFieldTest1() {

		ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById("1")).thenReturn(electionEventData);

		/* Execution */
		BallotListResource ballotListResource = classUnderTest.getBallots("wrongField", "100", "1");

		assertNotNull(ballotListResource);
		assertEquals("ballot.field.not.supported", ballotListResource.getErrors().get(0).getCode());
		assertEquals("wrongField", ballotListResource.getErrors().get(0).getField());
		assertEquals("Ballot", ballotListResource.getErrors().get(0).getResource());
	}

	/**
	 * Test get ballot returned election event id not match.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testGetBallotReturnedElectionEventIdNotMatch() throws Exception {
		/* Prepare Data */

		ElectionEvent electionEvent = new ElectionEvent();
		Date date = new Date();
		electionEvent.setAlias("alias");
		electionEvent.setCreated(date);
		electionEvent.setDateFrom(date);
		electionEvent.setDateTo(date);
		electionEvent.setDescription("desc");
		electionEvent.setLastModified(date);
		electionEvent.setId("Other Id");
		electionEvent.setStatus(Status.NEW);
		electionEvent.setGracePeriod(5555);

		BallotData ballotData = new BallotData();
		Ballot ballot = new Ballot();
		ballot.setAlias("alias");
		ballot.setCreated(date);
		ballot.setDescription("desc");
		ballot.setLastModified(date);
		ballot.setId("100");
		ballot.setStatus(Status.NEW);
		ballot.setElectionEvent(electionEvent);
		ballotData.getBallots().add(ballot);
		ballotData.setElectionEventTitle("Other Title");

		ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById("100")).thenReturn(electionEventData);

		Mockito.when(mockBallotService.getBallotById("100")).thenReturn(ballotData);

		/* Execution */
		BallotListResource ballotListResource = classUnderTest.getBallots("id", "100", "100");

		/* Verify */
		Mockito.verify(mockBallotService, Mockito.times(1)).getBallotById("100");

		assertNotNull(ballotListResource);
		assertEquals("ballot.election.event.id.error", ballotListResource.getErrors().get(0).getCode());
		assertEquals("electionEventId", ballotListResource.getErrors().get(0).getField());
		assertEquals("Ballot", ballotListResource.getErrors().get(0).getResource());
	}

	/**
	 * Test update ballot happy path1.
	 */
	@Test
	public void testUpdateBallotHappyPath1() {
		/* Prepare Data */
		BallotData ballotData = new BallotData();
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");
		electionEvent.setTitle("title");
		ballotData.setElectionEventTitle("title");

		Ballot ballot = new Ballot();
		Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1, 14, 30);
		ballot.setAlias("alias");
		ballot.setCreated(date.getTime());
		ballot.setTitle("title");
		ballot.setDescription("desc");
		ballot.setLastModified(date.getTime());
		ballot.setId("100");
		ballot.setStatus(Status.NEW);
		ballot.setElectionEvent(electionEvent);
		ballotData.getBallots().add(ballot);

		CreateUpdateBallotRequest requestData = new CreateUpdateBallotRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setElectionEventId("1");

		ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById("1")).thenReturn(electionEventData);

		Mockito.when(mockBallotService.updateBallotById(requestData, "100")).thenReturn(ballotData);

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		/* Execution */
		BallotListResource ballotListResource = classUnderTest.updateBallots(requestData, "id", "100");

		/* Verify */
		Mockito.verify(mockLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		Mockito.verify(mockBallotService, Mockito.times(1)).updateBallotById(requestData, "100");

		assertNotNull(ballotListResource);
		assertEquals("alias", ballotListResource.getEntities().get(0).getAlias());
		assertEquals("desc", ballotListResource.getEntities().get(0).getDescription());
		assertEquals("100", ballotListResource.getEntities().get(0).getResourceId());
		assertEquals("New", ballotListResource.getEntities().get(0).getStatus());
		assertNotNull(ballotListResource.getElectionEventTitle());
	}

	/**
	 * Test update ballot not supported selectable field.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testUpdateBallotNotSupportedSelectableField() throws Exception {
		/* Prepare Data */
		BallotData ballotData = new BallotData();
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");
		electionEvent.setTitle("title");
		ballotData.setElectionEventTitle("title");

		Ballot ballot = new Ballot();
		Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1, 14, 30);
		ballot.setAlias("alias");
		ballot.setCreated(date.getTime());
		ballot.setTitle("title");
		ballot.setDescription("desc");
		ballot.setLastModified(date.getTime());
		ballot.setId("100");
		ballot.setStatus(Status.NEW);
		ballot.setElectionEvent(electionEvent);
		ballotData.getBallots().add(ballot);

		CreateUpdateBallotRequest requestData = new CreateUpdateBallotRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setElectionEventId("1");

		/* Execution */
		BallotListResource ballotListResource = classUnderTest.updateBallots(requestData, "invalid", "100");

		/* Verify */
		assertNotNull(ballotListResource);
		assertEquals("Ballot", ballotListResource.getErrors().get(0).getResource());
		assertEquals("invalid", ballotListResource.getErrors().get(0).getField());
		assertEquals("ballot.invalid.field.not.supported", ballotListResource.getErrors().get(0).getCode());

	}

	/**
	 * Test update ballot returned election event title dont match.
	 */
	@Test
	public void testUpdateBallotReturnedElectionEventTitleDontMatch() {

		/* Prepare Data */
		BallotData ballotData = new BallotData();
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");
		electionEvent.setTitle("title");
		ballotData.setElectionEventTitle("Other Title");

		Ballot ballot = new Ballot();
		Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1, 14, 30);
		ballot.setAlias("alias");
		ballot.setCreated(date.getTime());
		ballot.setTitle("title");
		ballot.setDescription("desc");
		ballot.setLastModified(date.getTime());
		ballot.setId("100");
		ballot.setStatus(Status.NEW);
		ballot.setElectionEvent(electionEvent);
		ballotData.getBallots().add(ballot);

		CreateUpdateBallotRequest requestData = new CreateUpdateBallotRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setElectionEventId("1");

		ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById("1")).thenReturn(electionEventData);

		Mockito.when(mockBallotService.updateBallotById(requestData, "100")).thenReturn(ballotData);

		/* Execution */
		BallotListResource ballotListResource = classUnderTest.updateBallots(requestData, "id", "100");

		/* Verify */
		Mockito.verify(mockBallotService, Mockito.times(1)).updateBallotById(requestData, "100");

		assertNotNull(ballotListResource);
		assertEquals("ballot.election.event.title.error", ballotListResource.getErrors().get(0).getCode());
		assertEquals("electionEventTitle", ballotListResource.getErrors().get(0).getField());
		assertEquals("Ballot", ballotListResource.getErrors().get(0).getResource());
	}

	/**
	 * Test update ballot returned election event id dont match.
	 */
	@Test
	public void testUpdateBallotReturnedElectionEventIdDontMatch() {

		/* Prepare Data */
		BallotData ballotData = new BallotData();
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("2");
		electionEvent.setTitle("title");
		ballotData.setElectionEventTitle("title");

		Ballot ballot = new Ballot();
		Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1, 14, 30);
		ballot.setAlias("alias");
		ballot.setCreated(date.getTime());
		ballot.setTitle("title");
		ballot.setDescription("desc");
		ballot.setLastModified(date.getTime());
		ballot.setId("100");
		ballot.setStatus(Status.NEW);
		ballot.setElectionEvent(electionEvent);
		ballotData.getBallots().add(ballot);

		CreateUpdateBallotRequest requestData = new CreateUpdateBallotRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setElectionEventId("1");

		ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById("1")).thenReturn(electionEventData);

		Mockito.when(mockBallotService.updateBallotById(requestData, "100")).thenReturn(ballotData);

		/* Execution */
		BallotListResource ballotListResource = classUnderTest.updateBallots(requestData, "id", "100");

		/* Verify */
		Mockito.verify(mockBallotService, Mockito.times(1)).updateBallotById(requestData, "100");

		assertNotNull(ballotListResource);
		assertEquals("ballot.election.event.id.error", ballotListResource.getErrors().get(0).getCode());
		assertEquals("electionEventId", ballotListResource.getErrors().get(0).getField());
		assertEquals("Ballot", ballotListResource.getErrors().get(0).getResource());
	}

	/**
	 * Execute common mocks.
	 */
	private void executeCommonMocks() {

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		Mockito.when(mockBallotService.getBallots(Mockito.anyString(), Mockito.anyInt(), Mockito.anyInt(), Mockito.any(), Mockito.any()))
				.thenReturn(ballotPage);
	}

	/**
	 * Verify common mocks.
	 */
	private void verifyCommonMocks() {
		Mockito.verify(paginationInfoValidator, Mockito.atLeastOnce()).validateOffsetLimitAndSortings(Mockito.any(), Mockito.any());

		Mockito.verify(mockLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		Mockito.verify(mockBallotService)
				.getBallots(Mockito.anyString(), Mockito.anyInt(), Mockito.anyInt(), Mockito.any(), Mockito.any());
	}

	/**
	 * Assert common.
	 *
	 * @param ballotListResourceWithPagination the ballot list resource with pagination
	 */
	@SuppressWarnings("unchecked")
	private void assertCommon(final BallotListResourceWithPagination ballotListResourceWithPagination) {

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

		ListPagination constestListPagination = ballotListResourceWithPagination.getPagination();

		assertEquals("title", ballotListResourceWithPagination.getElectionEventTitle());

		assertEquals(2, constestListPagination.getCount());
		assertEquals(5, constestListPagination.getLimit());
		assertEquals(0, constestListPagination.getOffset());
	}

	/**
	 * Assert test2.
	 *
	 * @param result the result
	 */
	private void assertTest2(final BallotListResourceWithPagination result) {
		ListSorting ballotListSorting = result.getSort();
		assertEquals("title,modificationDate", ballotListSorting.getOrderFieldName());
		assertEquals("ASC,DESC", ballotListSorting.getOrderDirection());
	}

	/**
	 * Assert test3.
	 *
	 * @param result the result
	 */
	private void assertTest3(final BallotListResourceWithPagination result) {
		ListSorting ballotListSorting = result.getSort();
		assertEquals("title,modificationDate", ballotListSorting.getOrderFieldName());
		assertEquals("ASC,ASC", ballotListSorting.getOrderDirection());

	}

	/**
	 * Assert default asc.
	 *
	 * @param result the result
	 */
	private void assertDefaultASC(final BallotListResourceWithPagination result) {
		ListSorting ballotListSorting = result.getSort();
		assertEquals("title", ballotListSorting.getOrderFieldName());
		assertEquals("ASC", ballotListSorting.getOrderDirection());
	}

	/**
	 * Assert default desc.
	 *
	 * @param result the result
	 */
	private void assertDefaultDESC(final BallotListResourceWithPagination result) {
		ListSorting ballotListSorting = result.getSort();
		assertEquals("title", ballotListSorting.getOrderFieldName());
		assertEquals("DESC", ballotListSorting.getOrderDirection());
	}
}
