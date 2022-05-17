/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service.impl;

import static org.hamcrest.CoreMatchers.hasItems;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.beans.HasPropertyWithValue.hasProperty;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Optional;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnit;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.junit.MockitoRule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.domain.Sort.Order;
import org.springframework.data.mapping.PropertyReferenceException;

import ch.post.it.evoting.backoffice.election.information.authority.service.AdministrationAuthorityService;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.AdministrationAuthorityData;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.AdministrationAuthorityPage;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.BoardMember;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateAdministrationAuthorityResponse;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateAdministrationAuthorityRequest;
import ch.post.it.evoting.backoffice.election.information.binding.service.AdministrationAuthorityAndElectionEventsBindingService;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationBoardMember;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;
import ch.post.it.evoting.backoffice.election.information.model.repository.AdministrationAuthorityRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.AdministrationBoardMemberRepository;
import ch.post.it.evoting.backoffice.election.information.tenant.TenantService;

/**
 * The Class AdministrationAuthorityServiceImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class AdministrationAuthorityServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final AdministrationAuthorityService classUnderTest = new AdministrationAuthorityServiceImpl();
	/**
	 * The administration authorities.
	 */
	private final List<AdministrationAuthority> administrationAuthorities = new ArrayList<>();
	/**
	 * The mock administration authority repository.
	 */
	@Mock
	private AdministrationAuthorityRepository mockAdministrationAuthorityRepository;
	/**
	 * The mock administration authority.
	 */
	@Mock
	private AdministrationAuthority mockAdministrationAuthority;
	@Mock
	private TenantService mockTenantService;
	/**
	 * The mock administration authority and election events binding service.
	 */
	@SuppressWarnings("unused")
	@Mock
	private AdministrationAuthorityAndElectionEventsBindingService mockAdministrationAuthorityAndElectionEventsBindingService;
	/**
	 * The mock administration board member repository.
	 */
	@SuppressWarnings("unused")
	@Mock
	private AdministrationBoardMemberRepository mockAdministrationBoardMemberRepository;

	@Rule //initMocks
	public MockitoRule rule = MockitoJUnit.rule();

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		prepareAdministrationAuthorities();
	}

	/**
	 * Test get administration authorities happy path1.
	 */
	@SuppressWarnings("unchecked")
	@Test
	public void testGetAdministrationAuthoritiesHappyPath1() {

		/* Preparation */
		int pageNumber = 0;
		int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		List<Order> orders = new ArrayList<Order>();
		orders.add(new Order(Direction.ASC, orderFieldNames[0]).ignoreCase());
		orders.add(new Order(Direction.ASC, "id").ignoreCase());

		Sort sort = Sort.by(orders);
		PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, sort);
		Page<AdministrationAuthority> page = new PageImpl<>(administrationAuthorities, pageRequest, 2);

		Mockito.when(mockAdministrationAuthorityRepository.findAll(pageRequest)).thenReturn(page);

		/* Execution */
		AdministrationAuthorityPage result = classUnderTest.getAdministrationAuthorities(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		Mockito.verify(mockAdministrationAuthorityRepository).findAll(pageRequest);
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(1, result.getTotalElements()); // total is adapted by the PageImpl constructor
		assertEquals(5, result.getSize());
		assertEquals(1, result.getAdministrationAuthorities().size());
		assertEquals(1, result.getTotalPages());
		assertEquals(1, result.getNumberOfElements());
		assertThat(result.getAdministrationAuthorities(), hasItems(hasProperty("id", is("1"))));
	}

	/**
	 * Test get administration authorities null election event.
	 */
	@Test
	public void testGetAdministrationAuthoritiesNullElectionEvent() {

		/* Preparation */
		int pageNumber = 0;
		int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		/* Execution */
		AdministrationAuthorityPage result = classUnderTest.getAdministrationAuthorities(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getAdministrationAuthorities().size());
	}

	/**
	 * Test get administration authorities null administration authorities.
	 */
	@Test
	public void testGetAdministrationAuthoritiesNullAdministrationAuthorities() {

		/* Preparation */
		int pageNumber = 0;
		int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		List<Order> orders = new ArrayList<Order>();
		orders.add(new Order(Direction.ASC, orderFieldNames[0]).ignoreCase());
		orders.add(new Order(Direction.ASC, "id").ignoreCase());

		Sort sort = Sort.by(orders);
		PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, sort);

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRepository.findAll(pageRequest)).thenReturn(null);

		/* Execution */
		AdministrationAuthorityPage result = classUnderTest.getAdministrationAuthorities(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		Mockito.verify(mockAdministrationAuthorityRepository).findAll(pageRequest);
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getAdministrationAuthorities().size());
	}

	/**
	 * Test get administration authorities find election exception.
	 */
	@Test
	public void testGetAdministrationAuthoritiesFindElectionException() {

		/* Preparation */
		int pageNumber = 0;
		int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		/* Execution */
		AdministrationAuthorityPage result = classUnderTest.getAdministrationAuthorities(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getAdministrationAuthorities().size());
	}

	/**
	 * Test get administration authorities find administration authorities exception.
	 */
	@SuppressWarnings("unchecked")
	@Test
	public void testGetAdministrationAuthoritiesFindAdministrationAuthoritiesException() {

		/* Preparation */
		int pageNumber = 0;
		int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		List<Order> orders = new ArrayList<Order>();
		orders.add(new Order(Direction.ASC, orderFieldNames[0]).ignoreCase());
		orders.add(new Order(Direction.ASC, "id").ignoreCase());

		Sort sort = Sort.by(orders);
		PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, sort);

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRepository.findAll(pageRequest)).thenThrow(PropertyReferenceException.class);

		/* Execution */
		AdministrationAuthorityPage result = classUnderTest.getAdministrationAuthorities(pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		Mockito.verify(mockAdministrationAuthorityRepository).findAll(pageRequest);
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getAdministrationAuthorities().size());
	}

	/**
	 * Test create administration authority happy path1.
	 */
	@Test
	public void testCreateAdministrationAuthorityHappyPath1() {
		/* Preparation */
		String tenantId = "100";

		Tenant tenant = new Tenant();
		tenant.setId(tenantId);

		CreateUpdateAdministrationAuthorityRequest requestData = new CreateUpdateAdministrationAuthorityRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setMinimumThreshold("1");
		requestData.setTenantId(tenantId);

		List<BoardMember> boardMembers = new ArrayList<BoardMember>();
		BoardMember boardMember = new BoardMember();
		boardMember.setMemberName("Nikos Raptis");
		boardMember.setOrder(0);
		boardMembers.add(boardMember);
		requestData.setAdministrationBoardMembers(boardMembers);

		/* Expectations */
		Mockito.when(mockTenantService.getTenantById(Mockito.anyString())).thenReturn(tenant);

		Mockito.when(mockAdministrationAuthorityRepository.save(Mockito.any(AdministrationAuthority.class))).thenReturn(mockAdministrationAuthority);

		/* Execution */
		CreateAdministrationAuthorityResponse createAdministrationAuthorityResponse = classUnderTest.createAdministrationAuthority(requestData);

		/* Verify */
		assertNotNull(createAdministrationAuthorityResponse);
		assertEquals(tenantId, createAdministrationAuthorityResponse.getTenantId());
		assertNotNull(createAdministrationAuthorityResponse.getId());
		assertEquals(32, createAdministrationAuthorityResponse.getId().length());

		Mockito.verify(mockAdministrationAuthorityRepository).save(Mockito.any(AdministrationAuthority.class));

		Mockito.verify(mockTenantService).getTenantById(tenantId);
	}

	/**
	 * Test create administration authority happy path2 no description.
	 */
	@Test
	public void testCreateAdministrationAuthorityHappyPath2NoDescription() {
		/* Preparation */
		String tenantId = "100";

		Tenant tenant = new Tenant();
		tenant.setId(tenantId);

		CreateUpdateAdministrationAuthorityRequest requestData = new CreateUpdateAdministrationAuthorityRequest();
		requestData.setTenantId(tenantId);
		requestData.setAlias("alias");
		requestData.setTitle("title");
		requestData.setMinimumThreshold("1");
		List<BoardMember> boardMembers = new ArrayList<BoardMember>();
		BoardMember boardMember = new BoardMember();
		boardMember.setMemberName("Nikos Raptis");
		boardMember.setOrder(0);
		boardMembers.add(boardMember);
		requestData.setAdministrationBoardMembers(boardMembers);

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockTenantService.getTenantById(Mockito.anyString())).thenReturn(tenant);

		Mockito.when(mockAdministrationAuthorityRepository.save(Mockito.any(AdministrationAuthority.class))).thenReturn(mockAdministrationAuthority);

		/* Execution */
		CreateAdministrationAuthorityResponse createAdministrationAuthorityResponse = classUnderTest.createAdministrationAuthority(requestData);

		/* Verify */
		assertNotNull(createAdministrationAuthorityResponse);
		assertEquals("100", createAdministrationAuthorityResponse.getTenantId());
		assertNotNull(createAdministrationAuthorityResponse.getId());
		assertEquals(32, createAdministrationAuthorityResponse.getId().length());

		Mockito.verify(mockTenantService).getTenantById(tenantId);

		Mockito.verify(mockAdministrationAuthorityRepository).save(Mockito.any(AdministrationAuthority.class));
	}

	/**
	 * Test create administration authority happy path3 no alias.
	 */
	@Test
	public void testCreateAdministrationAuthorityHappyPath3NoAlias() {
		/* Preparation */
		String tenantId = "100";

		Tenant tenant = new Tenant();
		tenant.setId(tenantId);

		CreateUpdateAdministrationAuthorityRequest requestData = new CreateUpdateAdministrationAuthorityRequest();
		requestData.setTenantId(tenantId);
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setMinimumThreshold("1");
		List<BoardMember> boardMembers = new ArrayList<BoardMember>();
		BoardMember boardMember = new BoardMember();
		boardMember.setMemberName("Nikos Raptis");
		boardMember.setOrder(0);
		boardMembers.add(boardMember);
		requestData.setAdministrationBoardMembers(boardMembers);

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockTenantService.getTenantById(Mockito.anyString())).thenReturn(tenant);

		Mockito.when(mockAdministrationAuthorityRepository.save(Mockito.any(AdministrationAuthority.class))).thenReturn(mockAdministrationAuthority);

		/* Execution */
		CreateAdministrationAuthorityResponse createAdministrationAuthorityResponse = classUnderTest.createAdministrationAuthority(requestData);

		/* Verify */
		assertNotNull(createAdministrationAuthorityResponse);
		assertEquals("100", createAdministrationAuthorityResponse.getTenantId());
		assertNotNull(createAdministrationAuthorityResponse.getId());
		assertEquals(32, createAdministrationAuthorityResponse.getId().length());

		Mockito.verify(mockTenantService).getTenantById(tenantId);

		Mockito.verify(mockAdministrationAuthorityRepository).save(Mockito.any(AdministrationAuthority.class));
	}

	/**
	 * Test create administration authority null title.
	 */
	@Test
	public void testCreateAdministrationAuthorityNullTitle() {
		/* Preparation */
		String tenantId = "100";

		Tenant tenant = new Tenant();
		tenant.setId(tenantId);

		CreateUpdateAdministrationAuthorityRequest requestData = new CreateUpdateAdministrationAuthorityRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setMinimumThreshold("1");
		requestData.setTenantId(tenantId);

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");

		ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockTenantService.getTenantById(tenantId)).thenReturn(tenant);

		/* Execution */
		CreateAdministrationAuthorityResponse createAdministrationAuthorityResponse = classUnderTest.createAdministrationAuthority(requestData);

		/* Verify */
		assertNotNull(createAdministrationAuthorityResponse);
		assertEquals("system.administrationAuthority.could.not.create", createAdministrationAuthorityResponse.getErrors().get(0).getCode());
		assertEquals("AdministrationAuthority", createAdministrationAuthorityResponse.getErrors().get(0).getResource());
		assertEquals("N/A", createAdministrationAuthorityResponse.getErrors().get(0).getField());

		Mockito.verify(mockTenantService).getTenantById(tenantId);
	}

	/**
	 * Test create administration authority null threshold.
	 */
	@Test
	public void testCreateAdministrationAuthorityNullThreshold() {
		/* Preparation */
		String tenantId = "100";

		Tenant tenant = new Tenant();
		tenant.setId(tenantId);

		CreateUpdateAdministrationAuthorityRequest requestData = new CreateUpdateAdministrationAuthorityRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setMinimumThreshold(null);
		requestData.setTenantId(tenantId);

		List<BoardMember> boardMembers = new ArrayList<BoardMember>();
		BoardMember boardMember = new BoardMember();
		boardMember.setMemberName("Nikos Raptis");
		boardMember.setOrder(0);
		boardMembers.add(boardMember);
		requestData.setAdministrationBoardMembers(boardMembers);

		/* Expectations */
		Mockito.when(mockTenantService.getTenantById("100")).thenReturn(tenant);

		/* Execution */
		CreateAdministrationAuthorityResponse createAdministrationAuthorityResponse = classUnderTest.createAdministrationAuthority(requestData);

		/* Verify */
		assertNotNull(createAdministrationAuthorityResponse);
		assertEquals("system.administrationAuthority.could.not.create", createAdministrationAuthorityResponse.getErrors().get(0).getCode());
		assertEquals("AdministrationAuthority", createAdministrationAuthorityResponse.getErrors().get(0).getResource());
		assertEquals("N/A", createAdministrationAuthorityResponse.getErrors().get(0).getField());

		Mockito.verify(mockTenantService).getTenantById(tenantId);

	}

	/**
	 * Test update administration authority happy path test1.
	 */
	@Test
	public void testUpdateAdministrationAuthorityHappyPathTest1() {

		/* Preparation */
		CreateUpdateAdministrationAuthorityRequest request = new CreateUpdateAdministrationAuthorityRequest();
		request.setAlias("Alias");
		request.setDescription("Description");
		request.setTitle("Title1");
		request.setMinimumThreshold("1");
		List<BoardMember> boardMembers = new ArrayList<BoardMember>();
		BoardMember boardMember = new BoardMember();
		boardMember.setMemberName("Nikos Raptis");
		boardMember.setOrder(0);
		boardMembers.add(boardMember);
		request.setAdministrationBoardMembers(boardMembers);

		AdministrationAuthority administrationAuthority = prepareAdministrationAuthority();

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRepository.findById("1")).thenReturn(Optional.of(administrationAuthority));

		Mockito.when(mockAdministrationAuthorityRepository.save(administrationAuthority)).thenReturn(administrationAuthority);

		/* Execution */
		AdministrationAuthorityData result = classUnderTest.updateAdministrationAuthorityById(request, "1");

		/* Verify */
		assertNotNull(result);
		assertEquals("1", result.getAdministrationAuthorities().get(0).getId());
	}

	/**
	 * Test update administration authority null authority test1.
	 */
	@Test
	public void testUpdateAdministrationAuthorityNullAuthorityTest1() {

		/* Preparation */
		CreateUpdateAdministrationAuthorityRequest request = new CreateUpdateAdministrationAuthorityRequest();
		request.setAlias("Alias");
		request.setTitle("Title1");
		request.setDescription("Description");

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRepository.findById("1")).thenReturn(Optional.empty());

		/* Execution */
		AdministrationAuthorityData result = classUnderTest.updateAdministrationAuthorityById(request, "1");

		assertNotNull(result);
		assertEquals("entity.not.found", result.getErrors().get(0).getCode());
		assertEquals("AdministrationAuthority", result.getErrors().get(0).getResource());
		assertEquals("N/A", result.getErrors().get(0).getField());
	}

	/**
	 * Test update administration authority null request test1.
	 */
	@Test
	public void testUpdateAdministrationAuthorityNullRequestTest1() {

		/* Preparation */

		AdministrationAuthority administrationAuthority = prepareAdministrationAuthority();

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRepository.findById("1")).thenReturn(Optional.of(administrationAuthority));

		/* Execution */
		AdministrationAuthorityData result = classUnderTest.updateAdministrationAuthorityById(null, "1");

		assertNotNull(result);
		assertEquals("entity.not.found", result.getErrors().get(0).getCode());
		assertEquals("AdministrationAuthority", result.getErrors().get(0).getResource());
		assertEquals("N/A", result.getErrors().get(0).getField());
	}

	/**
	 * Test update administration authority title field test1.
	 */
	@Test
	public void testUpdateAdministrationAuthorityTitleFieldTest1() {

		/* Preparation */
		CreateUpdateAdministrationAuthorityRequest request = new CreateUpdateAdministrationAuthorityRequest();
		request.setAlias("Alias");
		request.setDescription("Description");
		request.setMinimumThreshold("1");

		AdministrationAuthority administrationAuthority = prepareAdministrationAuthority();

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRepository.findById("1")).thenReturn(Optional.of(administrationAuthority));

		/* Execution */
		AdministrationAuthorityData result = classUnderTest.updateAdministrationAuthorityById(request, "1");

		assertNotNull(result);
		assertEquals("system.administrationAuthority.could.not.update", result.getErrors().get(0).getCode());
		assertEquals("AdministrationAuthority", result.getErrors().get(0).getResource());
		assertEquals("N/A", result.getErrors().get(0).getField());
	}

	/**
	 * Test get administration authority by id happy path1.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testGetAdministrationAuthorityByIdHappyPath1() throws Exception {
		/* Preparation */
		Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1);

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRepository.findById("1")).thenReturn(Optional.of(prepareAdministrationAuthority()));

		/* Execution */
		AdministrationAuthorityData result = classUnderTest.getAdministrationAuthorityById("1");

		assertNotNull(result);
		assertNotNull(result.getAdministrationAuthorities());
		assertEquals(0, result.getErrors().size());
		assertEquals("1", result.getAdministrationAuthorities().get(0).getId());
		assertEquals("Title 1", result.getAdministrationAuthorities().get(0).getTitle());
		assertEquals("Alias1", result.getAdministrationAuthorities().get(0).getAlias());
		assertEquals(Status.NEW, result.getAdministrationAuthorities().get(0).getStatus());
		assertEquals("dec1", result.getAdministrationAuthorities().get(0).getDescription());
	}

	/**
	 * Test get administration authority by id not found.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testGetAdministrationAuthorityByIdNotFound() throws Exception {

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRepository.findById("1")).thenReturn(Optional.empty());

		/* Execution */
		AdministrationAuthorityData result = classUnderTest.getAdministrationAuthorityById("1");

		assertNotNull(result);
		assertEquals(0, result.getAdministrationAuthorities().size());
		assertEquals("AdministrationAuthority", result.getErrors().get(0).getResource());
		assertEquals("id", result.getErrors().get(0).getField());
		assertEquals("system.administrationAuthority.not.found", result.getErrors().get(0).getCode());

	}

	/**
	 * Prepare administration authority.
	 *
	 * @return the administration authority
	 */
	private AdministrationAuthority prepareAdministrationAuthority() {
		Calendar date = Calendar.getInstance();
		date.set(2015, Calendar.JANUARY, 1);
		Tenant tenant = new Tenant();
		tenant.setId("100");

		AdministrationBoardMember administrationBoardMember = new AdministrationBoardMember();
		administrationBoardMember.setId("x");
		administrationBoardMember.setName("X Name");
		administrationBoardMember.setOrder(0);

		AdministrationAuthority aa1 = new AdministrationAuthority();
		aa1.setId("1");
		aa1.setAlias("Alias1");
		aa1.setDescription("dec1");
		aa1.setLastModified(date.getTime());
		aa1.setTitle("Title 1");
		aa1.setMinimumThreshold(1);
		aa1.setTenant(tenant);
		aa1.setStatus(Status.NEW);
		aa1.getAdministrationBoardMembers().add(administrationBoardMember);

		return aa1;
	}

	/**
	 * Prepare administration authorities.
	 */
	private void prepareAdministrationAuthorities() {
		Calendar date = Calendar.getInstance();
		Tenant tenant = new Tenant();
		tenant.setId("100");
		date.set(2015, Calendar.JANUARY, 1);
		AdministrationAuthority aa1 = new AdministrationAuthority();
		aa1.setId("1");
		aa1.setAlias("Alias1");
		aa1.setDescription("dec1");
		aa1.setLastModified(date.getTime());
		aa1.setTitle("Title 1");
		aa1.setStatus(Status.NEW);
		aa1.setMinimumThreshold(1);
		aa1.setTenant(tenant);

		AdministrationAuthority aa2 = new AdministrationAuthority();
		aa2.setId("2");
		aa2.setAlias("Alias2");
		aa2.setDescription("dec2");
		aa2.setLastModified(date.getTime());
		aa2.setTitle("Title 2");
		aa2.setStatus(Status.NEW);
		aa2.setMinimumThreshold(1);
		aa2.setTenant(tenant);

		administrationAuthorities.add(aa1);
	}
}
