/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.service.impl;

import static org.hamcrest.CoreMatchers.hasItems;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.beans.HasPropertyWithValue.hasProperty;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.contrib.java.lang.system.EnvironmentVariables;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.Whitebox;
import org.powermock.core.classloader.annotations.PrepareForTest;

import ch.post.it.evoting.backoffice.election.information.authority.service.ElectoralAuthorityService;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.BoardMember;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateElectoralAuthorityResponse;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateElectoralAuthorityRequest;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.ElectoralAuthorityData;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.ElectoralAuthorityPage;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.commons.locale.impl.LocaleServiceImpl;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralBoardMember;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.authority.rest.controller.ElectoralAuthorityController;
import ch.post.it.evoting.configuration.core.authority.rest.resource.ElectoralAuthorityListResource;
import ch.post.it.evoting.configuration.core.authority.rest.resource.ElectoralAuthorityListResourceWithPagination;
import ch.post.it.evoting.configuration.core.authority.service.ElectoralAuthorityProxy;
import ch.post.it.evoting.configuration.core.commons.pagination.ListPagination;
import ch.post.it.evoting.configuration.core.commons.pagination.ListSorting;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;

/**
 * The Class ElectoralAuthorityProxyImplTest.
 */
@PrepareForTest({ ElectoralAuthorityProxyImpl.class })
public class ElectoralAuthorityProxyImplTest {

	@ClassRule
	public static EnvironmentVariables ENVIRONMENT_VARIABLES = new EnvironmentVariables();
	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ElectoralAuthorityProxy classUnderTest = new ElectoralAuthorityProxyImpl();
	/**
	 * The real locale service.
	 */
	private final LocaleService realLocaleService = new LocaleServiceImpl();
	/**
	 * The electoralAuthorities.
	 */
	final private List<ElectoralAuthority> electoralAuthorities = new ArrayList<ElectoralAuthority>();
	/**
	 * The mock locale service.
	 */
	@Mock
	private LocaleService mockLocaleService;
	/**
	 * The mock electoralAuthority service.
	 */
	@Mock
	private ElectoralAuthorityService mockElectoralAuthorityService;
	/**
	 * The mock election event service.
	 */
	@Mock
	private ElectionEventService mockElectionEventService;
	/**
	 * The mock electoralAuthority controller.
	 */
	@Mock
	private ElectoralAuthorityController mockElectoralAuthorityController;
	/**
	 * The mock electoral authority data validator.
	 */
	@Mock
	private ElectoralAuthorityDataValidator mockElectoralAuthorityDataValidator;
	/**
	 * The pagination info validator.
	 */
	private PaginationInfoValidator paginationInfoValidator;
	/**
	 * The electoralAuthority page.
	 */
	private ElectoralAuthorityPage electoralAuthorityPage;

	@BeforeClass
	public static void setupAll() {
		ENVIRONMENT_VARIABLES.set("LOCKED_IGNORE_STRATEGY", "false");
	}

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
		e1.setGracePeriod(5555);

		final ElectoralAuthority b1 = new ElectoralAuthority();
		b1.setId("1");
		b1.setAlias("Alias1");
		b1.setStatus(Status.NEW);
		b1.setDescription("dec1");
		b1.setLastModified(date.getTime());
		b1.setTitle("Title 1");
		b1.setElectionEvent(e1);

		final ElectoralBoardMember m1 = new ElectoralBoardMember();
		m1.setId("10");
		m1.setName("Member1");
		m1.setOrder(0);
		b1.getElectoralBoardMembers().add(m1);

		final ElectoralAuthority b2 = new ElectoralAuthority();
		b2.setId("2");
		b2.setAlias("Alias2");
		b2.setStatus(Status.NEW);
		b2.setDescription("dec2");
		b2.setLastModified(date.getTime());
		b2.setTitle("Title 2");
		b2.setElectionEvent(e1);

		final ElectoralBoardMember m2 = new ElectoralBoardMember();
		m2.setId("10");
		m2.setName("Member1");
		m2.setOrder(0);
		b2.getElectoralBoardMembers().add(m2);

		electoralAuthorities.add(b1);
		electoralAuthorities.add(b2);

		electoralAuthorityPage = new ElectoralAuthorityPage(0, 2L, 1, 2, 2, electoralAuthorities, "1", "title");

		paginationInfoValidator = new PaginationInfoValidator(realLocaleService);

		Whitebox.setInternalState(classUnderTest, "paginationInfoValidator", paginationInfoValidator);

		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test get electoralAuthorities happy path test1.
	 */
	@Test
	public void testGetElectoralAuthoritiesWithPaginationHappyPathTest1() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		classUnderTest.getElectoralAuthoritiesWithPagination("1", paginationInfo);

		/* Verify */
		verifyCommonMocks();
	}

	/**
	 * Test get electoralAuthorities electoralAuthority page null.
	 */
	@Test
	public void testGetElectoralAuthoritiesWithPaginationElectoralAuthorityPageNull() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		Mockito.when(mockElectoralAuthorityService
						.getElectoralAuthorities(Mockito.anyString(), Mockito.anyInt(), Mockito.anyInt(), Mockito.anyObject(), Mockito.anyObject()))
				.thenReturn(null);

		/* Execution */
		final ElectoralAuthorityListResourceWithPagination result = classUnderTest.getElectoralAuthoritiesWithPagination("1", paginationInfo);

		/* Verify */
		Mockito.verify(mockLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		Mockito.verify(mockElectoralAuthorityService)
				.getElectoralAuthorities(Mockito.anyString(), Mockito.anyInt(), Mockito.anyInt(), Mockito.anyObject(), Mockito.anyObject());

		/* Assertions */
		assertEquals(0, result.getEntities().size());
	}

	/**
	 * Test get election events normal multi fields test2.
	 */
	@Test
	public void testGetElectoralAuthoritiesWithPaginationNormalMultiFieldsTest2() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title,modificationdate";
		final String orderDirections = "ASC,DESC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectoralAuthorityListResourceWithPagination result = classUnderTest.getElectoralAuthoritiesWithPagination("1", paginationInfo);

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
	public void testGetElectoralAuthoritiesWithPaginationMultiFieldsMissingDirectionTest3() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title,modificationdate";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectoralAuthorityListResourceWithPagination result = classUnderTest.getElectoralAuthoritiesWithPagination("1", paginationInfo);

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
	public void testGetElectoralAuthoritiesWithPaginationMultiDirectionMissingFieldTest4() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC,DESC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectoralAuthorityListResourceWithPagination result = classUnderTest.getElectoralAuthoritiesWithPagination("1", paginationInfo);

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
	public void testGetElectoralAuthoritiesWithPaginationSingleFieldInvalidFieldTest5() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid";
		final String orderDirections = "DESC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectoralAuthorityListResourceWithPagination result = classUnderTest.getElectoralAuthoritiesWithPagination("1", paginationInfo);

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
	public void testGetElectoralAuthoritiesWithPaginationMultiFieldsInvalidSecondFieldTest6() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title, invalid";
		final String orderDirections = "DESC,ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectoralAuthorityListResourceWithPagination result = classUnderTest.getElectoralAuthoritiesWithPagination("1", paginationInfo);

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
	public void testGetElectoralAuthoritiesWithPaginationMultiFieldsInvalidFirstFieldTest7() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "ASC,DESC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectoralAuthorityListResourceWithPagination result = classUnderTest.getElectoralAuthoritiesWithPagination("1", paginationInfo);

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
	public void testGetElectoralAuthoritiesWithPaginationMultiFieldsInvalidFirstFieldMissingOrderTest8() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "DESC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectoralAuthorityListResourceWithPagination result = classUnderTest.getElectoralAuthoritiesWithPagination("1", paginationInfo);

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
	public void testGetElectoralAuthoritiesWithPaginationMultiFieldsInvalidFirstFieldMissingOrderTest9() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectoralAuthorityListResourceWithPagination result = classUnderTest.getElectoralAuthoritiesWithPagination("1", paginationInfo);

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
	public void testGetElectoralAuthoritiesWithPaginationMultiFieldsNullFieldTest11() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = null;
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectoralAuthorityListResourceWithPagination result = classUnderTest.getElectoralAuthoritiesWithPagination("1", paginationInfo);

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
	public void testGetElectoralAuthoritiesWithPaginationMultiFieldsMissingFieldTest12() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectoralAuthorityListResourceWithPagination result = classUnderTest.getElectoralAuthoritiesWithPagination("1", paginationInfo);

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
	public void testGetElectoralAuthoritiesWithPaginationBothFieldDirectionNullTest15() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = null;
		final String orderDirections = null;

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectoralAuthorityListResourceWithPagination result = classUnderTest.getElectoralAuthoritiesWithPagination("1", paginationInfo);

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
	public void testGetElectoralAuthoritiesWithPaginationNegativePageSizeTest17() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "-5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectoralAuthorityListResourceWithPagination result = classUnderTest.getElectoralAuthoritiesWithPagination("1", paginationInfo);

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
	public void testGetElectoralAuthoritiesWithPaginationNullpageNumberTest18() {

		/* Prepare Data */
		final String pageNumber = null;
		final String pageSize = "-5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectoralAuthorityListResourceWithPagination result = classUnderTest.getElectoralAuthoritiesWithPagination("1", paginationInfo);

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
	public void testGetElectoralAuthoritiesWithPaginationNullPageSizeTest19() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = null;
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectoralAuthorityListResourceWithPagination result = classUnderTest.getElectoralAuthoritiesWithPagination("1", paginationInfo);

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
	public void testGetElectoralAuthoritiesWithPaginationBigpageNumberTest20() {

		/* Prepare Data */
		final String pageNumber = "1834589347580934905703427570423756846704754075895656765";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectoralAuthorityListResourceWithPagination result = classUnderTest.getElectoralAuthoritiesWithPagination("1", paginationInfo);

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
	public void testGetElectoralAuthoritiesWithPaginationInvalidpageNumberTest21() {

		/* Prepare Data */
		final String pageNumber = "dfs";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectoralAuthorityListResourceWithPagination result = classUnderTest.getElectoralAuthoritiesWithPagination("1", paginationInfo);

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
	public void testGetElectoralAuthoritiesWithPaginationBigPageSizeTest22() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "1834589347580934905703427570423756846704754075895656765";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectoralAuthorityListResourceWithPagination result = classUnderTest.getElectoralAuthoritiesWithPagination("1", paginationInfo);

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
	public void testGetElectoralAuthoritiesWithPaginationInvalidPageSizeTest23() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "sdfd";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final ElectoralAuthorityListResourceWithPagination result = classUnderTest.getElectoralAuthoritiesWithPagination("1", paginationInfo);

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
	 * Creates the electoralAuthority happy path.
	 */
	@Test
	public void testCreateElectoralAuthorityHappyPath() {

		// Preparation
		final String electionEventId = "1";

		final CreateUpdateElectoralAuthorityRequest requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setTitle("Title");
		requestData.setAlias("Alias");
		requestData.setDescription("Description");
		requestData.setElectionEventId(electionEventId);
		requestData.setMinimumThreshold("1");
		requestData.setElectionEventId(electionEventId);

		final List<BoardMember> electoralBoardMembers = new ArrayList<BoardMember>();
		final BoardMember boardMember = new BoardMember();
		boardMember.setMemberName("Nikos Raptis");
		boardMember.setOrder(0);
		electoralBoardMembers.add(boardMember);
		requestData.setElectoralBoardMembers(electoralBoardMembers);

		final CreateElectoralAuthorityResponse response = new CreateElectoralAuthorityResponse();
		response.setId("1");

		// Expectations
		Mockito.when(mockElectoralAuthorityService.createElectoralAuthority(requestData)).thenReturn(response);

		// Execution
		classUnderTest.createElectoralAuthority(requestData);

		/* Verify */
		Mockito.verify(mockElectoralAuthorityService).createElectoralAuthority(requestData);
	}

	/**
	 * Test get electoralAuthority happy path1.
	 */
	@Test
	public void testGetElectoralAuthorityHappyPath1() {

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

		final ElectoralAuthorityData electoralAuthorityData = new ElectoralAuthorityData();

		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		electoralAuthority.setAlias("alias");
		electoralAuthority.setCreated(date);
		electoralAuthority.setDescription("desc");
		electoralAuthority.setLastModified(date);
		electoralAuthority.setId("100");
		electoralAuthority.setStatus(Status.NEW);
		electoralAuthority.setElectionEvent(electionEvent);

		final Set<BallotBox> ballotBoxes = new HashSet<BallotBox>(0);

		final BallotBox bb = new BallotBox();
		bb.setId("bbId");
		bb.setTitle("bbTitle");
		bb.setStatus(Status.NEW);
		bb.setElectionEvent(electionEvent);
		bb.setDateFrom(date);
		bb.setDateTo(date);
		bb.setLastModified(date);
		bb.setGracePeriod(4444);
		ballotBoxes.add(bb);

		electoralAuthority.setBallotBoxes(ballotBoxes);

		electoralAuthorityData.setElectionEventTitle("title");
		electoralAuthorityData.getElectoralAuthorities().add(electoralAuthority);

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById("100")).thenReturn(electionEventData);

		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById("100")).thenReturn(electoralAuthorityData);

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		/* Execution */
		final ElectoralAuthorityListResource electoralAuthorityListResource = classUnderTest.getElectoralAuthorities("id", "100", "100");

		/* Verify */
		Mockito.verify(mockElectoralAuthorityService, Mockito.times(1)).getElectoralAuthorityById("100");

		Mockito.verify(mockLocaleService, Mockito.times(1)).getCurrentUserLocale();

		assertNotNull(electoralAuthorityListResource);
		assertEquals("alias", electoralAuthorityListResource.getEntities().get(0).getAlias());
		assertEquals("desc", electoralAuthorityListResource.getEntities().get(0).getDescription());
		assertEquals("100", electoralAuthorityListResource.getEntities().get(0).getResourceId());
		assertEquals("New", electoralAuthorityListResource.getEntities().get(0).getStatus());
		assertNotNull(electoralAuthorityListResource.getElectionEventTitle());
		assertNotNull(electoralAuthorityListResource.getResourceType());
		assertEquals("ElectoralAuthority", electoralAuthorityListResource.getResourceType());
	}

	/**
	 * Test get electoral authority happy path1 with not electoral authority boxes.
	 */
	@Test
	public void testGetElectoralAuthorityHappyPath1WithNotElectoralAuthorityBoxes() {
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

		final ElectoralAuthorityData electoralAuthorityData = new ElectoralAuthorityData();
		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		electoralAuthority.setAlias("alias");
		electoralAuthority.setCreated(date);
		electoralAuthority.setDescription("desc");
		electoralAuthority.setLastModified(date);
		electoralAuthority.setId("100");
		electoralAuthority.setStatus(Status.NEW);
		electoralAuthority.setElectionEvent(electionEvent);

		electoralAuthorityData.getElectoralAuthorities().add(electoralAuthority);
		electoralAuthorityData.setElectionEventTitle("title");

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById("100")).thenReturn(electionEventData);

		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById("100")).thenReturn(electoralAuthorityData);

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		/* Execution */
		final ElectoralAuthorityListResource electoralAuthorityListResource = classUnderTest.getElectoralAuthorities("id", "100", "100");

		/* Verify */
		Mockito.verify(mockElectoralAuthorityService, Mockito.times(1)).getElectoralAuthorityById("100");

		Mockito.verify(mockLocaleService, Mockito.times(1)).getCurrentUserLocale();

		assertNotNull(electoralAuthorityListResource);
		assertEquals("alias", electoralAuthorityListResource.getEntities().get(0).getAlias());
		assertEquals("desc", electoralAuthorityListResource.getEntities().get(0).getDescription());
		assertEquals("100", electoralAuthorityListResource.getEntities().get(0).getResourceId());
		assertEquals("New", electoralAuthorityListResource.getEntities().get(0).getStatus());
		assertNotNull(electoralAuthorityListResource.getElectionEventTitle());
		assertNotNull(electoralAuthorityListResource.getResourceType());
		assertEquals("ElectoralAuthority", electoralAuthorityListResource.getResourceType());
	}

	/**
	 * Test get electoralAuthorities not selectable field test1.
	 */
	@Test
	public void testGetElectoralAuthoritiesNotSelectableFieldTest1() {

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById("1")).thenReturn(electionEventData);

		/* Execution */
		final ElectoralAuthorityListResource electoralAuthorityListResource = classUnderTest.getElectoralAuthorities("wrongField", "100", "1");

		assertNotNull(electoralAuthorityListResource);
		assertEquals("electoralAuthority.field.not.supported", electoralAuthorityListResource.getErrors().get(0).getCode());
		assertEquals("wrongField", electoralAuthorityListResource.getErrors().get(0).getField());
		assertEquals("ElectoralAuthority", electoralAuthorityListResource.getErrors().get(0).getResource());
	}

	/**
	 * Test update electoral authority happy path.
	 */
	@Test
	public void testUpdateElectoralAuthorityHappyPath() {
		/* Prepare Data */
		final ElectoralAuthorityData electoralAuthorityData = new ElectoralAuthorityData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");
		electionEvent.setTitle("title");
		electoralAuthorityData.setElectionEventTitle("title");

		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		final Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1, 14, 30);
		electoralAuthority.setAlias("alias");
		electoralAuthority.setCreated(date.getTime());
		electoralAuthority.setTitle("title");
		electoralAuthority.setDescription("desc");
		electoralAuthority.setLastModified(date.getTime());
		electoralAuthority.setId("100");
		electoralAuthority.setStatus(Status.NEW);
		electoralAuthority.setElectionEvent(electionEvent);

		final ElectoralBoardMember m1 = new ElectoralBoardMember();
		m1.setId("10");
		m1.setName("Member1");
		m1.setOrder(0);
		electoralAuthority.getElectoralBoardMembers().add(m1);

		electoralAuthorityData.getElectoralAuthorities().add(electoralAuthority);

		final CreateUpdateElectoralAuthorityRequest requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setElectionEventId("1");
		requestData.setMinimumThreshold("1");

		final BoardMember boardMember = new BoardMember();
		boardMember.setMemberName("Nikos");
		boardMember.setOrder(0);

		requestData.getElectoralBoardMembers().add(boardMember);

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById("1")).thenReturn(electionEventData);

		Mockito.when(mockElectoralAuthorityService.updateElectoralAuthorityById(requestData, "100")).thenReturn(electoralAuthorityData);

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		/* Execution */
		final ElectoralAuthorityListResource electoralAuthorityListResource = classUnderTest.updateElectoralAuthorities(requestData, "id", "100");

		/* Verify */
		Mockito.verify(mockElectoralAuthorityService).updateElectoralAuthorityById(requestData, "100");

		Mockito.verify(mockLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		assertNotNull(electoralAuthorityListResource);

	}

	/**
	 * Test update electoral authority errors in response.
	 */
	@Test
	public void testUpdateElectoralAuthorityErrorsInResponse() {
		/* Prepare Data */
		final ElectoralAuthorityData electoralAuthorityData = new ElectoralAuthorityData();

		electoralAuthorityData.getErrors().add(ResponseError.createError("test.resource", "test.error.field", "test.error.code"));

		final CreateUpdateElectoralAuthorityRequest requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setElectionEventId("1");
		requestData.setMinimumThreshold("1");

		final BoardMember boardMember = new BoardMember();
		boardMember.setMemberName("Nikos");
		boardMember.setOrder(0);

		requestData.getElectoralBoardMembers().add(boardMember);

		final ElectionEventData electionEventData = new ElectionEventData();

		/* Expectations */
		Mockito.when(mockElectionEventService.getElectionEventById("1")).thenReturn(electionEventData);

		Mockito.when(mockElectoralAuthorityService.updateElectoralAuthorityById(requestData, "100")).thenReturn(electoralAuthorityData);

		/* Execution */
		final ElectoralAuthorityListResource electoralAuthorityListResource = classUnderTest.updateElectoralAuthorities(requestData, "id", "100");

		/* Verify */
		assertNotNull(electoralAuthorityListResource);
		assertEquals("test.resource", electoralAuthorityListResource.getErrors().get(0).getResource());
		assertEquals("test.error.field", electoralAuthorityListResource.getErrors().get(0).getField());
		assertEquals("test.error.code", electoralAuthorityListResource.getErrors().get(0).getCode());

	}

	/**
	 * Test update electoralAuthority not supported selectable field.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testUpdateElectoralAuthorityNotSupportedSelectableField() throws Exception {
		/* Prepare Data */
		final ElectoralAuthorityData electoralAuthorityData = new ElectoralAuthorityData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");
		electionEvent.setTitle("title");
		electoralAuthorityData.setElectionEventTitle("title");

		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		final Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1, 14, 30);
		electoralAuthority.setAlias("alias");
		electoralAuthority.setCreated(date.getTime());
		electoralAuthority.setTitle("title");
		electoralAuthority.setDescription("desc");
		electoralAuthority.setLastModified(date.getTime());
		electoralAuthority.setId("100");
		electoralAuthority.setStatus(Status.NEW);
		electoralAuthority.setElectionEvent(electionEvent);
		electoralAuthorityData.getElectoralAuthorities().add(electoralAuthority);

		final CreateUpdateElectoralAuthorityRequest requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setElectionEventId("1");

		/* Execution */
		final ElectoralAuthorityListResource electoralAuthorityListResource = classUnderTest.updateElectoralAuthorities(requestData, "invalid", "100");

		/* Verify */
		assertNotNull(electoralAuthorityListResource);
		assertEquals("ElectoralAuthority", electoralAuthorityListResource.getErrors().get(0).getResource());
		assertEquals("invalid", electoralAuthorityListResource.getErrors().get(0).getField());
		assertEquals("electoralAuthority.invalid.field.not.supported", electoralAuthorityListResource.getErrors().get(0).getCode());

	}

	/**
	 * Execute common mocks.
	 */
	private void executeCommonMocks() {

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		Mockito.when(mockElectoralAuthorityService
						.getElectoralAuthorities(Mockito.anyString(), Mockito.anyInt(), Mockito.anyInt(), Mockito.anyObject(), Mockito.anyObject()))
				.thenReturn(electoralAuthorityPage);
	}

	/**
	 * Verify common mocks.
	 */
	private void verifyCommonMocks() {

		Mockito.verify(mockLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		Mockito.verify(mockElectoralAuthorityService)
				.getElectoralAuthorities(Mockito.anyString(), Mockito.anyInt(), Mockito.anyInt(), Mockito.anyObject(), Mockito.anyObject());
	}

	/**
	 * Assert common.
	 *
	 * @param electoralAuthorityListResourceWithPagination the electoralAuthority list resource with pagination
	 */
	@SuppressWarnings("unchecked")
	private void assertCommon(final ElectoralAuthorityListResourceWithPagination electoralAuthorityListResourceWithPagination) {

		assertEquals(2, electoralAuthorityListResourceWithPagination.getEntities().size());

		assertThat(electoralAuthorityListResourceWithPagination.getEntities(),
				hasItems(hasProperty("resourceId", is("1")), hasProperty("resourceId", is("2"))));

		assertThat(electoralAuthorityListResourceWithPagination.getEntities(),
				hasItems(hasProperty("title", is("Title 1")), hasProperty("title", is("Title 2"))));

		assertThat(electoralAuthorityListResourceWithPagination.getEntities(),
				hasItems(hasProperty("alias", is("Alias1")), hasProperty("alias", is("Alias2"))));

		assertThat(electoralAuthorityListResourceWithPagination.getEntities(),
				hasItems(hasProperty("status", is("New")), hasProperty("status", is("New"))));

		assertThat(electoralAuthorityListResourceWithPagination.getEntities(),
				hasItems(hasProperty("description", is("dec1")), hasProperty("description", is("dec2"))));

		assertThat(electoralAuthorityListResourceWithPagination.getEntities(),
				hasItems(hasProperty("electionEventId", is("1")), hasProperty("electionEventId", is("1"))));

		final ListPagination constestListPagination = electoralAuthorityListResourceWithPagination.getPagination();

		assertEquals("title", electoralAuthorityListResourceWithPagination.getElectionEventTitle());

		assertEquals(2, constestListPagination.getCount());
		assertEquals(5, constestListPagination.getLimit());
		assertEquals(0, constestListPagination.getOffset());
	}

	/**
	 * Assert test2.
	 *
	 * @param result the result
	 */
	private void assertTest2(final ElectoralAuthorityListResourceWithPagination result) {
		final ListSorting electoralAuthorityListSorting = result.getSort();
		assertEquals("title,modificationDate", electoralAuthorityListSorting.getOrderFieldName());
		assertEquals("ASC,DESC", electoralAuthorityListSorting.getOrderDirection());
	}

	/**
	 * Assert test3.
	 *
	 * @param result the result
	 */
	private void assertTest3(final ElectoralAuthorityListResourceWithPagination result) {
		final ListSorting electoralAuthorityListSorting = result.getSort();
		assertEquals("title,modificationDate", electoralAuthorityListSorting.getOrderFieldName());
		assertEquals("ASC,ASC", electoralAuthorityListSorting.getOrderDirection());

	}

	/**
	 * Assert default asc.
	 *
	 * @param result the result
	 */
	private void assertDefaultASC(final ElectoralAuthorityListResourceWithPagination result) {
		final ListSorting electoralAuthorityListSorting = result.getSort();
		assertEquals("title", electoralAuthorityListSorting.getOrderFieldName());
		assertEquals("ASC", electoralAuthorityListSorting.getOrderDirection());
	}

	/**
	 * Assert default desc.
	 *
	 * @param result the result
	 */
	private void assertDefaultDESC(final ElectoralAuthorityListResourceWithPagination result) {
		final ListSorting electoralAuthorityListSorting = result.getSort();
		assertEquals("title", electoralAuthorityListSorting.getOrderFieldName());
		assertEquals("DESC", electoralAuthorityListSorting.getOrderDirection());
	}

}
