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

import ch.post.it.evoting.backoffice.election.information.authority.service.AdministrationAuthorityService;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.AdministrationAuthorityData;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.AdministrationAuthorityPage;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.BoardMember;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateAdministrationAuthorityRequest;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.commons.locale.impl.LocaleServiceImpl;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationBoardMember;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;
import ch.post.it.evoting.configuration.core.authority.rest.resource.AdministrationAuthorityListResource;
import ch.post.it.evoting.configuration.core.authority.rest.resource.AdministrationAuthorityListResourceWithPagination;
import ch.post.it.evoting.configuration.core.authority.service.AdministrationAuthorityProxy;
import ch.post.it.evoting.configuration.core.commons.pagination.ListPagination;
import ch.post.it.evoting.configuration.core.commons.pagination.ListSorting;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.commons.validation.PaginationInfoValidator;

/**
 * The Class AdministrationAuthorityProxyImplTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ AdministrationAuthorityProxyImpl.class })
public class AdministrationAuthorityProxyImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final AdministrationAuthorityProxy classUnderTest = new AdministrationAuthorityProxyImpl();

	/**
	 * The administration authorities.
	 */
	final private List<AdministrationAuthority> administrationAuthorities = new ArrayList<AdministrationAuthority>();
	/**
	 * The real locale service.
	 */
	private final LocaleService realLocaleService = new LocaleServiceImpl();
	/**
	 * The administration authority page.
	 */
	private AdministrationAuthorityPage administrationAuthorityPage;
	/**
	 * The pagination info validator.
	 */
	private PaginationInfoValidator paginationInfoValidator;
	/**
	 * The administration authority data validator.
	 */
	@Mock
	private AdministrationAuthorityDataValidator mockAdministrationAuthorityDataValidator;
	/**
	 * The mock locale service.
	 */
	@Mock
	private LocaleService mockLocaleService;
	/**
	 * The mock administration authority service.
	 */
	@Mock
	private AdministrationAuthorityService mockAdministrationAuthorityService;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {

		final Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1);

		final Tenant tenant = new Tenant();
		tenant.setId("100");

		final ElectionEvent e1 = new ElectionEvent();
		e1.setId("1");
		e1.setAlias("Alias1");
		e1.setStatus(Status.NEW);
		e1.setDescription("dec1");
		e1.setCreated(date.getTime());
		e1.setLastModified(date.getTime());
		e1.setTitle("Title 1");
		e1.setTenant(tenant);

		final AdministrationAuthority b1 = new AdministrationAuthority();
		b1.setId("1");
		b1.setAlias("Alias1");
		b1.setStatus(Status.NEW);
		b1.setDescription("dec1");
		b1.setLastModified(date.getTime());
		b1.setTitle("Title 1");
		b1.setTenant(tenant);

		final AdministrationBoardMember m1 = new AdministrationBoardMember();
		m1.setId("10");
		m1.setName("Member1");
		m1.setOrder(0);
		b1.getAdministrationBoardMembers().add(m1);

		final AdministrationAuthority b2 = new AdministrationAuthority();
		b2.setId("2");
		b2.setAlias("Alias2");
		b2.setStatus(Status.NEW);
		b2.setDescription("dec2");
		b2.setLastModified(date.getTime());
		b2.setTitle("Title 2");
		b2.setTenant(tenant);

		final AdministrationBoardMember m2 = new AdministrationBoardMember();
		m2.setId("10");
		m2.setName("Member1");
		m2.setOrder(0);
		b2.getAdministrationBoardMembers().add(m2);

		administrationAuthorities.add(b1);
		administrationAuthorities.add(b2);

		administrationAuthorityPage = new AdministrationAuthorityPage(0, 2L, 1, 2, 2, administrationAuthorities);

		paginationInfoValidator = new PaginationInfoValidator(realLocaleService);

		Whitebox.setInternalState(classUnderTest, "paginationInfoValidator", paginationInfoValidator);

		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test get AdministrationAuthorities happy path test1.
	 */
	@Test
	public void testGetAdministrationAuthoritiesWithPaginationHappyPathTest1() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		classUnderTest.getAdministrationAuthoritiesWithPagination(paginationInfo);

		/* Verify */
		verifyCommonMocks();
	}

	/**
	 * Test get AdministrationAuthorities AdministrationAuthority page null.
	 */
	@Test
	public void testGetAdministrationAuthoritiesWithPaginationAdministrationAuthorityPageNull() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		Mockito.when(mockAdministrationAuthorityService
				.getAdministrationAuthorities(Mockito.anyInt(), Mockito.anyInt(), Mockito.anyObject(), Mockito.anyObject())).thenReturn(null);

		/* Execution */
		final AdministrationAuthorityListResourceWithPagination result = classUnderTest.getAdministrationAuthoritiesWithPagination(paginationInfo);

		/* Verify */
		Mockito.verify(mockLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		Mockito.verify(mockAdministrationAuthorityService)
				.getAdministrationAuthorities(Mockito.anyInt(), Mockito.anyInt(), Mockito.anyObject(), Mockito.anyObject());

		/* Assertions */
		assertEquals(0, result.getEntities().size());
	}

	/**
	 * Test get election events normal multi fields test2.
	 */
	@Test
	public void testGetAdministrationAuthoritiesWithPaginationNormalMultiFieldsTest2() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title,modificationdate";
		final String orderDirections = "ASC,DESC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final AdministrationAuthorityListResourceWithPagination result = classUnderTest.getAdministrationAuthoritiesWithPagination(paginationInfo);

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
	public void testGetAdministrationAuthoritiesWithPaginationMultiFieldsMissingDirectionTest3() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title,modificationdate";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final AdministrationAuthorityListResourceWithPagination result = classUnderTest.getAdministrationAuthoritiesWithPagination(paginationInfo);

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
	public void testGetAdministrationAuthoritiesWithPaginationMultiDirectionMissingFieldTest4() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC,DESC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final AdministrationAuthorityListResourceWithPagination result = classUnderTest.getAdministrationAuthoritiesWithPagination(paginationInfo);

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
	public void testGetAdministrationAuthoritiesWithPaginationSingleFieldInvalidFieldTest5() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid";
		final String orderDirections = "DESC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final AdministrationAuthorityListResourceWithPagination result = classUnderTest.getAdministrationAuthoritiesWithPagination(paginationInfo);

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
	public void testGetAdministrationAuthoritiesWithPaginationMultiFieldsInvalidSecondFieldTest6() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "title, invalid";
		final String orderDirections = "DESC,ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final AdministrationAuthorityListResourceWithPagination result = classUnderTest.getAdministrationAuthoritiesWithPagination(paginationInfo);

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
	public void testGetAdministrationAuthoritiesWithPaginationMultiFieldsInvalidFirstFieldTest7() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "ASC,DESC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final AdministrationAuthorityListResourceWithPagination result = classUnderTest.getAdministrationAuthoritiesWithPagination(paginationInfo);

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
	public void testGetAdministrationAuthoritiesWithPaginationMultiFieldsInvalidFirstFieldMissingOrderTest8() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "DESC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final AdministrationAuthorityListResourceWithPagination result = classUnderTest.getAdministrationAuthoritiesWithPagination(paginationInfo);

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
	public void testGetAdministrationAuthoritiesWithPaginationMultiFieldsInvalidFirstFieldMissingOrderTest9() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = "";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final AdministrationAuthorityListResourceWithPagination result = classUnderTest.getAdministrationAuthoritiesWithPagination(paginationInfo);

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
	public void testGetAdministrationAuthoritiesWithPaginationMultiFieldsInvalidFirstFieldNullOrderTest10() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "invalid, title";
		final String orderDirections = null;

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final AdministrationAuthorityListResourceWithPagination result = classUnderTest.getAdministrationAuthoritiesWithPagination(paginationInfo);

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
	public void testGetAdministrationAuthoritiesWithPaginationMultiFieldsNullFieldTest11() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = null;
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final AdministrationAuthorityListResourceWithPagination result = classUnderTest.getAdministrationAuthoritiesWithPagination(paginationInfo);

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
	public void testGetAdministrationAuthoritiesWithPaginationMultiFieldsMissingFieldTest12() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = "";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final AdministrationAuthorityListResourceWithPagination result = classUnderTest.getAdministrationAuthoritiesWithPagination(paginationInfo);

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
	public void testGetAdministrationAuthoritiesWithPaginationBothFieldDirectionNullTest15() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "5";
		final String orderFieldNames = null;
		final String orderDirections = null;

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final AdministrationAuthorityListResourceWithPagination result = classUnderTest.getAdministrationAuthoritiesWithPagination(paginationInfo);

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
	public void testGetAdministrationAuthoritiesWithPaginationNegativepageNumberest16t() {

		/* Prepare Data */
		final String pageNumber = "-1";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final AdministrationAuthorityListResourceWithPagination result = classUnderTest.getAdministrationAuthoritiesWithPagination(paginationInfo);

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
	public void testGetAdministrationAuthoritiesWithPaginationNegativePageSizeTest17() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "-5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final AdministrationAuthorityListResourceWithPagination result = classUnderTest.getAdministrationAuthoritiesWithPagination(paginationInfo);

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
	public void testGetAdministrationAuthoritiesWithPaginationNullpageNumberTest18() {

		/* Prepare Data */
		final String pageNumber = null;
		final String pageSize = "-5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final AdministrationAuthorityListResourceWithPagination result = classUnderTest.getAdministrationAuthoritiesWithPagination(paginationInfo);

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
	public void testGetAdministrationAuthoritiesWithPaginationNullPageSizeTest19() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = null;
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final AdministrationAuthorityListResourceWithPagination result = classUnderTest.getAdministrationAuthoritiesWithPagination(paginationInfo);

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
	public void testGetAdministrationAuthoritiesWithPaginationBigpageNumberTest20() {

		/* Prepare Data */
		final String pageNumber = "1834589347580934905703427570423756846704754075895656765";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final AdministrationAuthorityListResourceWithPagination result = classUnderTest.getAdministrationAuthoritiesWithPagination(paginationInfo);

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
	public void testGetAdministrationAuthoritiesWithPaginationInvalidpageNumberTest21() {

		/* Prepare Data */
		final String pageNumber = "dfs";
		final String pageSize = "5";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final AdministrationAuthorityListResourceWithPagination result = classUnderTest.getAdministrationAuthoritiesWithPagination(paginationInfo);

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
	public void testGetAdministrationAuthoritiesWithPaginationBigPageSizeTest22() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "1834589347580934905703427570423756846704754075895656765";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final AdministrationAuthorityListResourceWithPagination result = classUnderTest.getAdministrationAuthoritiesWithPagination(paginationInfo);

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
	public void testGetAdministrationAuthoritiesWithPaginationInvalidPageSizeTest23() {

		/* Prepare Data */
		final String pageNumber = "0";
		final String pageSize = "sdfd";
		final String orderFieldNames = "title";
		final String orderDirections = "ASC";

		final PaginationInfo paginationInfo = new PaginationInfo(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Expectations */
		executeCommonMocks();

		/* Execution */
		final AdministrationAuthorityListResourceWithPagination result = classUnderTest.getAdministrationAuthoritiesWithPagination(paginationInfo);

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
	 * Test update administration authority errors in response.
	 */
	@Test
	public void testUpdateAdministrationAuthorityErrorsInResponse() {
		/* Prepare Data */
		final AdministrationAuthorityData administrationAuthorityData = new AdministrationAuthorityData();

		administrationAuthorityData.getErrors().add(ResponseError.createError("test.resource", "test.error.field", "test.error.code"));

		final CreateUpdateAdministrationAuthorityRequest requestData = new CreateUpdateAdministrationAuthorityRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setMinimumThreshold("1");

		final BoardMember boardMember = new BoardMember();
		boardMember.setMemberName("Nikos");
		boardMember.setOrder(0);

		requestData.getAdministrationBoardMembers().add(boardMember);

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityService.updateAdministrationAuthorityById(requestData, "100"))
				.thenReturn(administrationAuthorityData);

		/* Execution */
		final AdministrationAuthorityListResource administrationAuthorityListResource = classUnderTest
				.updateAdministrationAuthorities(requestData, "id", "100");

		/* Verify */
		assertNotNull(administrationAuthorityListResource);
		assertEquals("test.resource", administrationAuthorityListResource.getErrors().get(0).getResource());
		assertEquals("test.error.field", administrationAuthorityListResource.getErrors().get(0).getField());
		assertEquals("test.error.code", administrationAuthorityListResource.getErrors().get(0).getCode());

	}

	/**
	 * Test update administration authority happy path.
	 */
	@Test
	public void testUpdateAdministrationAuthorityHappyPath() {
		/* Prepare Data */
		final Tenant tenant = new Tenant();
		tenant.setId("100");

		final AdministrationAuthorityData administrationAuthorityData = new AdministrationAuthorityData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");
		electionEvent.setTitle("title");

		final AdministrationAuthority administrationAuthority = new AdministrationAuthority();
		final Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1, 14, 30);
		administrationAuthority.setAlias("alias");
		administrationAuthority.setCreated(date.getTime());
		administrationAuthority.setTitle("title");
		administrationAuthority.setDescription("desc");
		administrationAuthority.setLastModified(date.getTime());
		administrationAuthority.setId("100");
		administrationAuthority.setStatus(Status.NEW);
		administrationAuthority.setTenant(tenant);

		final AdministrationBoardMember m1 = new AdministrationBoardMember();
		m1.setId("10");
		m1.setName("Member1");
		m1.setOrder(0);
		administrationAuthority.getAdministrationBoardMembers().add(m1);

		administrationAuthorityData.getAdministrationAuthorities().add(administrationAuthority);

		final CreateUpdateAdministrationAuthorityRequest requestData = new CreateUpdateAdministrationAuthorityRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setMinimumThreshold("1");

		final BoardMember boardMember = new BoardMember();
		boardMember.setMemberName("Nikos");
		boardMember.setOrder(0);

		requestData.getAdministrationBoardMembers().add(boardMember);

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityService.updateAdministrationAuthorityById(requestData, "100"))
				.thenReturn(administrationAuthorityData);

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		/* Execution */
		final AdministrationAuthorityListResource AdministrationAuthorityListResource = classUnderTest
				.updateAdministrationAuthorities(requestData, "id", "100");

		/* Verify */
		Mockito.verify(mockAdministrationAuthorityService).updateAdministrationAuthorityById(requestData, "100");

		Mockito.verify(mockLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		PowerMockito.verifyStatic(Mockito.times(1));

		assertNotNull(AdministrationAuthorityListResource);

	}

	/**
	 * Test update administration authority not supported selectable field.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testUpdateAdministrationAuthorityNotSupportedSelectableField() throws Exception {
		/* Prepare Data */
		final AdministrationAuthorityData administrationAuthorityData = new AdministrationAuthorityData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");
		electionEvent.setTitle("title");

		final AdministrationAuthority administrationAuthority = new AdministrationAuthority();
		final Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1, 14, 30);
		administrationAuthority.setAlias("alias");
		administrationAuthority.setCreated(date.getTime());
		administrationAuthority.setTitle("title");
		administrationAuthority.setDescription("desc");
		administrationAuthority.setLastModified(date.getTime());
		administrationAuthority.setId("100");
		administrationAuthority.setStatus(Status.NEW);
		administrationAuthorityData.getAdministrationAuthorities().add(administrationAuthority);

		final CreateUpdateAdministrationAuthorityRequest requestData = new CreateUpdateAdministrationAuthorityRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setTitle("title");

		/* Execution */
		final AdministrationAuthorityListResource administrationAuthorityListResource = classUnderTest
				.updateAdministrationAuthorities(requestData, "invalid", "100");

		/* Verify */
		assertNotNull(administrationAuthorityListResource);
		assertEquals("AdministrationAuthority", administrationAuthorityListResource.getErrors().get(0).getResource());
		assertEquals("invalid", administrationAuthorityListResource.getErrors().get(0).getField());
		assertEquals("administrationAuthority.invalid.field.not.supported", administrationAuthorityListResource.getErrors().get(0).getCode());

	}

	/**
	 * Test get administration authority happy path1.
	 */
	@Test
	public void testGetAdministrationAuthorityHappyPath1() {

		/* Prepare Data */
		final Tenant tenant = new Tenant();
		tenant.setId("100");
		final Date date = new Date();

		final AdministrationAuthorityData administrationAuthorityData = new AdministrationAuthorityData();

		final AdministrationAuthority administrationAuthority = new AdministrationAuthority();
		administrationAuthority.setAlias("alias");
		administrationAuthority.setCreated(date);
		administrationAuthority.setDescription("desc");
		administrationAuthority.setLastModified(date);
		administrationAuthority.setId("100");
		administrationAuthority.setStatus(Status.NEW);
		administrationAuthority.setTenant(tenant);
		administrationAuthority.setMinimumThreshold(1);
		administrationAuthorityData.getAdministrationAuthorities().add(administrationAuthority);

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityService.getAdministrationAuthorityById("100")).thenReturn(administrationAuthorityData);

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		/* Execution */
		final AdministrationAuthorityListResource administrationAuthorityListResource = classUnderTest.getAdministrationAuthorities("id", "100");

		/* Verify */
		Mockito.verify(mockAdministrationAuthorityService, Mockito.times(1)).getAdministrationAuthorityById("100");

		Mockito.verify(mockLocaleService, Mockito.times(1)).getCurrentUserLocale();

		assertNotNull(administrationAuthorityListResource);
		assertEquals("alias", administrationAuthorityListResource.getEntities().get(0).getAlias());
		assertEquals("desc", administrationAuthorityListResource.getEntities().get(0).getDescription());
		assertEquals("100", administrationAuthorityListResource.getEntities().get(0).getResourceId());
		assertEquals("New", administrationAuthorityListResource.getEntities().get(0).getStatus());
		assertNotNull(administrationAuthorityListResource.getResourceType());
		assertEquals("AdministrationAuthority", administrationAuthorityListResource.getResourceType());
	}

	/**
	 * Test get administration authorities not selectable field test1.
	 */
	@Test
	public void testGetAdministrationAuthoritiesNotSelectableFieldTest1() {
		/* Expectations */

		/* Execution */
		final AdministrationAuthorityListResource administrationAuthorityListResource = classUnderTest.getAdministrationAuthorities("wrongField", "100");

		assertNotNull(administrationAuthorityListResource);
		assertEquals("administrationAuthority.field.not.supported", administrationAuthorityListResource.getErrors().get(0).getCode());
		assertEquals("wrongField", administrationAuthorityListResource.getErrors().get(0).getField());
		assertEquals("AdministrationAuthority", administrationAuthorityListResource.getErrors().get(0).getResource());
	}

	/**
	 * Execute common mocks.
	 */
	private void executeCommonMocks() {

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		Mockito.when(mockAdministrationAuthorityService
						.getAdministrationAuthorities(Mockito.anyInt(), Mockito.anyInt(), Mockito.anyObject(), Mockito.anyObject()))
				.thenReturn(administrationAuthorityPage);
	}

	/**
	 * Verify common mocks.
	 */
	private void verifyCommonMocks() {

		Mockito.verify(mockLocaleService, Mockito.atLeastOnce()).getCurrentUserLocale();

		Mockito.verify(mockAdministrationAuthorityService)
				.getAdministrationAuthorities(Mockito.anyInt(), Mockito.anyInt(), Mockito.anyObject(), Mockito.anyObject());
	}

	/**
	 * Assert common.
	 *
	 * @param administrationAuthorityListResourceWithPagination the administration authority list resource with pagination
	 */
	@SuppressWarnings("unchecked")
	private void assertCommon(final AdministrationAuthorityListResourceWithPagination administrationAuthorityListResourceWithPagination) {

		assertEquals(2, administrationAuthorityListResourceWithPagination.getEntities().size());

		assertThat(administrationAuthorityListResourceWithPagination.getEntities(),
				hasItems(hasProperty("resourceId", is("1")), hasProperty("resourceId", is("2"))));

		assertThat(administrationAuthorityListResourceWithPagination.getEntities(),
				hasItems(hasProperty("title", is("Title 1")), hasProperty("title", is("Title 2"))));

		assertThat(administrationAuthorityListResourceWithPagination.getEntities(),
				hasItems(hasProperty("alias", is("Alias1")), hasProperty("alias", is("Alias2"))));

		assertThat(administrationAuthorityListResourceWithPagination.getEntities(),
				hasItems(hasProperty("status", is("New")), hasProperty("status", is("New"))));

		assertThat(administrationAuthorityListResourceWithPagination.getEntities(),
				hasItems(hasProperty("description", is("dec1")), hasProperty("description", is("dec2"))));

		final ListPagination constestListPagination = administrationAuthorityListResourceWithPagination.getPagination();

		assertEquals(2, constestListPagination.getCount());
		assertEquals(5, constestListPagination.getLimit());
		assertEquals(0, constestListPagination.getOffset());
	}

	/**
	 * Assert test2.
	 *
	 * @param result the result
	 */
	private void assertTest2(final AdministrationAuthorityListResourceWithPagination result) {
		final ListSorting administrationAuthorityListSorting = result.getSort();
		assertEquals("title,modificationDate", administrationAuthorityListSorting.getOrderFieldName());
		assertEquals("ASC,DESC", administrationAuthorityListSorting.getOrderDirection());
	}

	/**
	 * Assert test3.
	 *
	 * @param result the result
	 */
	private void assertTest3(final AdministrationAuthorityListResourceWithPagination result) {
		final ListSorting administrationAuthorityListSorting = result.getSort();
		assertEquals("title,modificationDate", administrationAuthorityListSorting.getOrderFieldName());
		assertEquals("ASC,ASC", administrationAuthorityListSorting.getOrderDirection());

	}

	/**
	 * Assert default asc.
	 *
	 * @param result the result
	 */
	private void assertDefaultASC(final AdministrationAuthorityListResourceWithPagination result) {
		final ListSorting administrationAuthorityListSorting = result.getSort();
		assertEquals("title", administrationAuthorityListSorting.getOrderFieldName());
		assertEquals("ASC", administrationAuthorityListSorting.getOrderDirection());
	}

	/**
	 * Assert default desc.
	 *
	 * @param result the result
	 */
	private void assertDefaultDESC(final AdministrationAuthorityListResourceWithPagination result) {
		final ListSorting administrationAuthorityListSorting = result.getSort();
		assertEquals("title", administrationAuthorityListSorting.getOrderFieldName());
		assertEquals("DESC", administrationAuthorityListSorting.getOrderDirection());
	}

}
