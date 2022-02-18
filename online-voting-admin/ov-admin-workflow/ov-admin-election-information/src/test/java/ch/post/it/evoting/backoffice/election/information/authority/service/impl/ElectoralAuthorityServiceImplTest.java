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

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.domain.Sort.Order;
import org.springframework.data.mapping.PropertyReferenceException;

import ch.post.it.evoting.backoffice.election.information.authority.service.ElectoralAuthorityService;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.BoardMember;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateElectoralAuthorityResponse;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateElectoralAuthorityRequest;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.ElectoralAuthorityData;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.ElectoralAuthorityPage;
import ch.post.it.evoting.backoffice.election.information.binding.service.ElectoralAuthorityAndBallotBoxesBindingService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventCountersService;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralBoardMember;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventCountersRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectoralAuthorityRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectoralBoardMemberRepository;

/**
 * The Class ElectoralAuthorityServiceImplTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(ElectoralAuthorityServiceImpl.class)
public class ElectoralAuthorityServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ElectoralAuthorityService classUnderTest = new ElectoralAuthorityServiceImpl();
	/**
	 * The ElectoralAuthorities.
	 */
	private final List<ElectoralAuthority> electoralAuthorities = new ArrayList<ElectoralAuthority>();
	/**
	 * The election event.
	 */
	private final ElectionEvent electionEvent = new ElectionEvent();
	/**
	 * The mock election event repository.
	 */
	@Mock
	private ElectionEventRepository mockElectionEventRepository;
	/**
	 * The mock electoralAuthority repository.
	 */
	@Mock
	private ElectoralAuthorityRepository mockElectoralAuthorityRepository;
	/**
	 * The mock election event counters repository.
	 */
	@Mock
	private ElectionEventCountersRepository mockElectionEventCountersRepository;
	/**
	 * The mock electoral board member repository.
	 */
	@Mock
	private ElectoralBoardMemberRepository mockElectoralBoardMemberRepository;
	/**
	 * The mock election event counters.
	 */
	@Mock
	private ElectionEventCounters mockElectionEventCounters;
	/**
	 * The mock electoralAuthority.
	 */
	@Mock
	private ElectoralAuthority mockElectoralAuthority;
	/**
	 * The mock election event counters service.
	 */
	@Mock
	private ElectionEventCountersService mockElectionEventCountersService;
	/**
	 * The mock electoral authority and ballot boxes binding service.
	 */
	@Mock
	private ElectoralAuthorityAndBallotBoxesBindingService mockElectoralAuthorityAndBallotBoxesBindingService;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
		prepareElectoralAuthorities();
	}

	/**
	 * Test get electoralAuthorities.
	 */
	@SuppressWarnings("unchecked")
	@Test
	public void testGetElectoralAuthoritiesHappyPath1() {

		/* Preparation */
		final int pageNumber = 0;
		final int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		final List<Order> orders = new ArrayList<Order>();
		orders.add(new Order(Direction.ASC, orderFieldNames[0]).ignoreCase());
		orders.add(new Order(Direction.ASC, "id").ignoreCase());

		final Sort sort = new Sort(orders);
		final PageRequest pageRequest = new PageRequest(pageNumber, pageSize, sort);
		final Page<ElectoralAuthority> page = new PageImpl<ElectoralAuthority>(electoralAuthorities, pageRequest, 2);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne("1")).thenReturn(electionEvent);

		Mockito.when(mockElectoralAuthorityRepository.findByElectionEvent(electionEvent, pageRequest)).thenReturn(page);

		/* Execution */
		final ElectoralAuthorityPage result = classUnderTest.getElectoralAuthorities("1", pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		Mockito.verify(mockElectionEventRepository).findOne("1");

		Mockito.verify(mockElectoralAuthorityRepository).findByElectionEvent(electionEvent, pageRequest);
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(2, result.getTotalElements());
		assertEquals(5, result.getSize());
		assertEquals(1, result.getElectoralAuthorities().size());
		assertEquals(1, result.getTotalPages());
		assertEquals(1, result.getNumberOfElements());
		assertThat(result.getElectoralAuthorities(), hasItems(hasProperty("id", is("1"))));
	}

	/**
	 * Test get electoralAuthorities null election event.
	 */
	@Test
	public void testGetElectoralAuthoritiesNullElectionEvent() {

		/* Preparation */
		final int pageNumber = 0;
		final int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne("1")).thenReturn(null);

		/* Execution */
		final ElectoralAuthorityPage result = classUnderTest.getElectoralAuthorities("1", pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		Mockito.verify(mockElectionEventRepository).findOne("1");
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getElectoralAuthorities().size());
	}

	/**
	 * Test get electoralAuthorities null electoralAuthorities.
	 */
	@Test
	public void testGetElectoralAuthoritiesNullElectoralAuthorities() {

		/* Preparation */
		final int pageNumber = 0;
		final int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		final List<Order> orders = new ArrayList<Order>();
		orders.add(new Order(Direction.ASC, orderFieldNames[0]).ignoreCase());
		orders.add(new Order(Direction.ASC, "id").ignoreCase());

		final Sort sort = new Sort(orders);
		final PageRequest pageRequest = new PageRequest(pageNumber, pageSize, sort);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne("1")).thenReturn(electionEvent);

		Mockito.when(mockElectoralAuthorityRepository.findByElectionEvent(electionEvent, pageRequest)).thenReturn(null);

		/* Execution */
		final ElectoralAuthorityPage result = classUnderTest.getElectoralAuthorities("1", pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		Mockito.verify(mockElectionEventRepository).findOne("1");
		Mockito.verify(mockElectoralAuthorityRepository).findByElectionEvent(electionEvent, pageRequest);
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getElectoralAuthorities().size());
	}

	/**
	 * Test get electoralAuthorities find election exception.
	 */
	@SuppressWarnings("unchecked")
	@Test
	public void testGetElectoralAuthoritiesFindElectionException() {

		/* Preparation */
		final int pageNumber = 0;
		final int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne("1")).thenThrow(PropertyReferenceException.class);

		/* Execution */
		final ElectoralAuthorityPage result = classUnderTest.getElectoralAuthorities("1", pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		Mockito.verify(mockElectionEventRepository).findOne("1");
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getElectoralAuthorities().size());
	}

	/**
	 * Test get electoralAuthorities find electoralAuthorities exception.
	 */
	@SuppressWarnings("unchecked")
	@Test
	public void testGetElectoralAuthoritiesFindElectoralAuthoritiesException() {

		/* Preparation */
		final int pageNumber = 0;
		final int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		final List<Order> orders = new ArrayList<Order>();
		orders.add(new Order(Direction.ASC, orderFieldNames[0]).ignoreCase());
		orders.add(new Order(Direction.ASC, "id").ignoreCase());

		final Sort sort = new Sort(orders);
		final PageRequest pageRequest = new PageRequest(pageNumber, pageSize, sort);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne("1")).thenReturn(electionEvent);

		Mockito.when(mockElectoralAuthorityRepository.findByElectionEvent(electionEvent, pageRequest)).thenThrow(PropertyReferenceException.class);

		/* Execution */
		final ElectoralAuthorityPage result = classUnderTest.getElectoralAuthorities("1", pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		Mockito.verify(mockElectionEventRepository).findOne("1");

		Mockito.verify(mockElectoralAuthorityRepository).findByElectionEvent(electionEvent, pageRequest);
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getElectoralAuthorities().size());
	}

	/**
	 * Test create electoralAuthority happy path1.
	 */
	@Test
	public void testCreateElectoralAuthorityHappyPath1() {
		/* Preparation */
		final String electionEventId = "1";

		final CreateUpdateElectoralAuthorityRequest requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setMinimumThreshold("1");
		requestData.setElectionEventId(electionEventId);

		final List<BoardMember> boardMembers = new ArrayList<BoardMember>();
		final BoardMember boardMember = new BoardMember();
		boardMember.setMemberName("Nikos Raptis");
		boardMember.setOrder(0);
		boardMembers.add(boardMember);
		requestData.setElectoralBoardMembers(boardMembers);

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(electionEvent);

		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);

		Mockito.when(mockElectoralAuthorityRepository.save(Mockito.any(ElectoralAuthority.class))).thenReturn(mockElectoralAuthority);

		/* Execution */
		final CreateElectoralAuthorityResponse createElectoralAuthorityResponse = classUnderTest.createElectoralAuthority(requestData);

		/* Verify */
		assertNotNull(createElectoralAuthorityResponse);
		assertEquals(electionEventId, createElectoralAuthorityResponse.getElectionEventId());
		assertNotNull(createElectoralAuthorityResponse.getId());
		assertEquals(32, createElectoralAuthorityResponse.getId().length());

		Mockito.verify(mockElectionEventRepository).findOne(electionEventId);

		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);

		Mockito.verify(mockElectoralAuthorityRepository).save(Mockito.any(ElectoralAuthority.class));
	}

	/**
	 * Test create electoralAuthority happy path2 no description.
	 */
	@Test
	public void testCreateElectoralAuthorityHappyPath2NoDescription() {

		/* Preparation */
		final String electionEventId = "1";
		final CreateUpdateElectoralAuthorityRequest requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setAlias("alias");
		requestData.setTitle("title");
		requestData.setMinimumThreshold("1");
		requestData.setElectionEventId(electionEventId);

		final List<BoardMember> boardMembers = new ArrayList<BoardMember>();
		final BoardMember boardMember = new BoardMember();
		boardMember.setMemberName("Nikos Raptis");
		boardMember.setOrder(0);
		boardMembers.add(boardMember);
		requestData.setElectoralBoardMembers(boardMembers);

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(electionEvent);

		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);

		Mockito.when(mockElectoralAuthorityRepository.save(Mockito.any(ElectoralAuthority.class))).thenReturn(mockElectoralAuthority);

		/* Execution */
		final CreateElectoralAuthorityResponse createElectoralAuthorityResponse = classUnderTest.createElectoralAuthority(requestData);

		/* Verify */
		assertNotNull(createElectoralAuthorityResponse);
		assertEquals(electionEventId, createElectoralAuthorityResponse.getElectionEventId());
		assertNotNull(createElectoralAuthorityResponse.getId());
		assertEquals(32, createElectoralAuthorityResponse.getId().length());

		Mockito.verify(mockElectionEventRepository).findOne(electionEventId);

		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);

		Mockito.verify(mockElectoralAuthorityRepository).save(Mockito.any(ElectoralAuthority.class));
	}

	/**
	 * Test create electoralAuthority happy path3 no alias.
	 */
	@Test
	public void testCreateElectoralAuthorityHappyPath3NoAlias() {

		/* Preparation */
		final String electionEventId = "1";
		final CreateUpdateElectoralAuthorityRequest requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setMinimumThreshold("1");
		requestData.setElectionEventId(electionEventId);

		final List<BoardMember> boardMembers = new ArrayList<BoardMember>();
		final BoardMember boardMember = new BoardMember();
		boardMember.setMemberName("Nikos Raptis");
		boardMember.setOrder(0);
		boardMembers.add(boardMember);
		requestData.setElectoralBoardMembers(boardMembers);

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(electionEvent);

		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);

		Mockito.when(mockElectoralAuthorityRepository.save(Mockito.any(ElectoralAuthority.class))).thenReturn(mockElectoralAuthority);

		/* Execution */
		final CreateElectoralAuthorityResponse createElectoralAuthorityResponse = classUnderTest.createElectoralAuthority(requestData);

		/* Verify */
		assertNotNull(createElectoralAuthorityResponse);
		assertEquals(electionEventId, createElectoralAuthorityResponse.getElectionEventId());
		assertNotNull(createElectoralAuthorityResponse.getId());
		assertEquals(32, createElectoralAuthorityResponse.getId().length());

		Mockito.verify(mockElectionEventRepository).findOne(electionEventId);

		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);

		Mockito.verify(mockElectoralAuthorityRepository).save(Mockito.any(ElectoralAuthority.class));
	}

	/**
	 * Test create electoralAuthority no counter test1.
	 */
	@Test
	public void testCreateElectoralAuthorityNoCounterTest1() {

		/* Preparation */
		final String electionEventId = "1";
		final CreateUpdateElectoralAuthorityRequest requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setMinimumThreshold("1");
		requestData.setElectionEventId(electionEventId);

		final List<BoardMember> boardMembers = new ArrayList<BoardMember>();
		final BoardMember boardMember = new BoardMember();
		boardMember.setMemberName("Nikos Raptis");
		boardMember.setOrder(0);
		boardMembers.add(boardMember);
		requestData.setElectoralBoardMembers(boardMembers);

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(electionEvent);

		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(null);

		/* Execution */
		final CreateElectoralAuthorityResponse createElectoralAuthorityResponse = classUnderTest.createElectoralAuthority(requestData);

		/* Verify */
		assertNotNull(createElectoralAuthorityResponse);
		assertEquals("system.electoralAuthority.counter.not.found", createElectoralAuthorityResponse.getErrors().get(0).getCode());
		assertEquals("ElectionEventCountersService", createElectoralAuthorityResponse.getErrors().get(0).getResource());
		assertEquals("id", createElectoralAuthorityResponse.getErrors().get(0).getField());

		Mockito.verify(mockElectionEventRepository).findOne(electionEventId);

		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);
	}

	/**
	 * Test create electoralAuthority null election event.
	 */
	@Test
	public void testCreateElectoralAuthorityNullElectionEvent() {

		/* Preparation */
		final String electionEventId = "1";
		final CreateUpdateElectoralAuthorityRequest requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setMinimumThreshold("1");
		requestData.setElectionEventId(electionEventId);

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(null);

		/* Execution */
		final CreateElectoralAuthorityResponse createElectoralAuthorityResponse = classUnderTest.createElectoralAuthority(requestData);

		/* Verify */
		assertNotNull(createElectoralAuthorityResponse);
		assertEquals("system.electoralAuthority.could.not.create", createElectoralAuthorityResponse.getErrors().get(0).getCode());
		assertEquals("ElectoralAuthority", createElectoralAuthorityResponse.getErrors().get(0).getResource());
		assertEquals("N/A", createElectoralAuthorityResponse.getErrors().get(0).getField());

		Mockito.verify(mockElectionEventRepository).findOne(electionEventId);
	}

	/**
	 * Test create electoralAuthority null title.
	 */
	@Test
	public void testCreateElectoralAuthorityNullTitle() {

		/* Preparation */
		final String electionEventId = "1";
		final CreateUpdateElectoralAuthorityRequest requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setMinimumThreshold("1");
		requestData.setElectionEventId(electionEventId);

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(electionEvent);

		/* Execution */
		final CreateElectoralAuthorityResponse createElectoralAuthorityResponse = classUnderTest.createElectoralAuthority(requestData);

		/* Verify */
		assertNotNull(createElectoralAuthorityResponse);
		assertEquals("system.electoralAuthority.could.not.create", createElectoralAuthorityResponse.getErrors().get(0).getCode());
		assertEquals("ElectoralAuthority", createElectoralAuthorityResponse.getErrors().get(0).getResource());
		assertEquals("N/A", createElectoralAuthorityResponse.getErrors().get(0).getField());

		Mockito.verify(mockElectionEventRepository).findOne(electionEventId);

	}

	/**
	 * Test create electoral authority null threshold.
	 */
	@Test
	public void testCreateElectoralAuthorityNullThreshold() {

		/* Preparation */
		final String electionEventId = "1";

		final CreateUpdateElectoralAuthorityRequest requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setMinimumThreshold(null);
		requestData.setElectionEventId(electionEventId);

		final List<BoardMember> boardMembers = new ArrayList<BoardMember>();
		final BoardMember boardMember = new BoardMember();
		boardMember.setMemberName("Nikos Raptis");
		boardMember.setOrder(0);
		boardMembers.add(boardMember);
		requestData.setElectoralBoardMembers(boardMembers);

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(electionEvent);

		/* Execution */
		final CreateElectoralAuthorityResponse createElectoralAuthorityResponse = classUnderTest.createElectoralAuthority(requestData);

		/* Verify */
		assertNotNull(createElectoralAuthorityResponse);
		assertEquals("system.electoralAuthority.could.not.create", createElectoralAuthorityResponse.getErrors().get(0).getCode());
		assertEquals("ElectoralAuthority", createElectoralAuthorityResponse.getErrors().get(0).getResource());
		assertEquals("N/A", createElectoralAuthorityResponse.getErrors().get(0).getField());

		Mockito.verify(mockElectionEventRepository).findOne(electionEventId);

	}

	/**
	 * Test get electoralAuthority by id happy path1.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testGetElectoralAuthorityByIdHappyPath1() throws Exception {
		/* Preparation */
		final Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1);

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findOne("1")).thenReturn(prepareElectoralAuthority());

		/* Execution */
		final ElectoralAuthorityData result = classUnderTest.getElectoralAuthorityById("1");

		assertNotNull(result);
		assertNotNull(result.getElectoralAuthorities());
		assertEquals(0, result.getErrors().size());
		assertEquals("1", result.getElectoralAuthorities().get(0).getId());
		assertEquals("Title 1", result.getElectoralAuthorities().get(0).getTitle());
		assertEquals("Alias1", result.getElectoralAuthorities().get(0).getAlias());
		assertEquals(Status.NEW, result.getElectoralAuthorities().get(0).getStatus());
		assertEquals("dec1", result.getElectoralAuthorities().get(0).getDescription());
	}

	/**
	 * Test get electoralAuthority by id not found.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testGetElectoralAuthorityByIdNotFound() throws Exception {

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findOne("1")).thenReturn(null);

		/* Execution */
		final ElectoralAuthorityData result = classUnderTest.getElectoralAuthorityById("1");

		assertNotNull(result);
		assertEquals(0, result.getElectoralAuthorities().size());
		assertEquals("ElectoralAuthority", result.getErrors().get(0).getResource());
		assertEquals("id", result.getErrors().get(0).getField());
		assertEquals("system.electoralAuthority.not.found", result.getErrors().get(0).getCode());

	}

	/**
	 * Test update electoralAuthority happy path test1.
	 */
	@Test
	public void testUpdateElectoralAuthorityHappyPathTest1() {

		/* Preparation */
		final CreateUpdateElectoralAuthorityRequest request = new CreateUpdateElectoralAuthorityRequest();
		request.setAlias("Alias");
		request.setDescription("Description");
		request.setTitle("Title1");
		request.setElectionEventId("1");
		request.setMinimumThreshold("1");
		final List<BoardMember> boardMembers = new ArrayList<BoardMember>();
		final BoardMember boardMember = new BoardMember();
		boardMember.setMemberName("Nikos Raptis");
		boardMember.setOrder(0);
		boardMembers.add(boardMember);
		request.setElectoralBoardMembers(boardMembers);

		final ElectoralAuthority electoralAuthority = prepareElectoralAuthority();

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findOne("1")).thenReturn(electoralAuthority);

		Mockito.when(mockElectoralAuthorityRepository.save(electoralAuthority)).thenReturn(electoralAuthority);

		/* Execution */
		final ElectoralAuthorityData result = classUnderTest.updateElectoralAuthorityById(request, "1");

		/* Verify */
		Mockito.verify(mockElectoralBoardMemberRepository).delete(electoralAuthority.getElectoralBoardMembers());

		assertNotNull(result);
		assertEquals("1", result.getElectoralAuthorities().get(0).getId());
	}

	/**
	 * Test update electoralAuthority title field test1.
	 */
	@Test
	public void testUpdateElectoralAuthorityTitleFieldTest1() {

		/* Preparation */
		final CreateUpdateElectoralAuthorityRequest request = new CreateUpdateElectoralAuthorityRequest();
		request.setAlias("Alias");
		request.setDescription("Description");
		request.setElectionEventId("1");
		request.setMinimumThreshold("1");

		final ElectoralAuthority electoralAuthority = prepareElectoralAuthority();

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findOne("1")).thenReturn(electoralAuthority);

		Mockito.when(mockElectoralAuthorityRepository.save(electoralAuthority)).thenReturn(electoralAuthority);

		/* Execution */
		final ElectoralAuthorityData result = classUnderTest.updateElectoralAuthorityById(request, "1");

		assertNotNull(result);
		assertEquals("system.electoralAuthority.could.not.update", result.getErrors().get(0).getCode());
		assertEquals("ElectoralAuthority", result.getErrors().get(0).getResource());
		assertEquals("N/A", result.getErrors().get(0).getField());
	}

	/**
	 * Test update electoralAuthority null request test1.
	 */
	@Test
	public void testUpdateElectoralAuthorityNullRequestTest1() {

		/* Preparation */
		final CreateUpdateElectoralAuthorityRequest request = new CreateUpdateElectoralAuthorityRequest();
		request.setAlias("Alias");
		request.setTitle("Title1");
		request.setDescription("Description");
		request.setElectionEventId("1");

		final ElectoralAuthority electoralAuthority = prepareElectoralAuthority();

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findOne("1")).thenReturn(electoralAuthority);

		Mockito.when(mockElectoralAuthorityRepository.save(electoralAuthority)).thenReturn(electoralAuthority);

		/* Execution */
		final ElectoralAuthorityData result = classUnderTest.updateElectoralAuthorityById(null, "1");

		assertNotNull(result);
		assertEquals("entity.not.found", result.getErrors().get(0).getCode());
		assertEquals("ElectoralAuthority", result.getErrors().get(0).getResource());
		assertEquals("N/A", result.getErrors().get(0).getField());
	}

	/**
	 * Test update electoralAuthority null Authority test1.
	 */
	@Test
	public void testUpdateElectoralAuthorityNullAuthorityTest1() {

		/* Preparation */
		final CreateUpdateElectoralAuthorityRequest request = new CreateUpdateElectoralAuthorityRequest();
		request.setAlias("Alias");
		request.setTitle("Title1");
		request.setDescription("Description");

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findOne("1")).thenReturn(null);

		/* Execution */
		final ElectoralAuthorityData result = classUnderTest.updateElectoralAuthorityById(request, "1");

		assertNotNull(result);
		assertEquals("entity.not.found", result.getErrors().get(0).getCode());
		assertEquals("ElectoralAuthority", result.getErrors().get(0).getResource());
		assertEquals("N/A", result.getErrors().get(0).getField());
	}

	/**
	 * Test update electoral authority locked.
	 */
	@Test
	public void testUpdateElectoralAuthorityLocked() {

		/* Preparation */
		final CreateUpdateElectoralAuthorityRequest requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setAlias("Alias");
		requestData.setDescription("Description");
		requestData.setElectionEventId("1");

		final ElectoralAuthority electoralAuthority = prepareElectoralAuthority(true);

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findOne("1")).thenReturn(electoralAuthority);

		Mockito.when(mockElectoralAuthorityRepository.save(electoralAuthority)).thenReturn(electoralAuthority);

		/* Execution */
		final ElectoralAuthorityData result = classUnderTest.updateElectoralAuthorityById(requestData, "1");

		assertNotNull(result);
		assertEquals("electoralAuthority.could.not.update", result.getErrors().get(0).getCode());
		assertEquals("ElectoralAuthority", result.getErrors().get(0).getResource());
		assertEquals("N/A", result.getErrors().get(0).getField());
	}

	/**
	 * Prepare electoral authority.
	 *
	 * @param locked the locked
	 * @return the electoral authority
	 */
	private ElectoralAuthority prepareElectoralAuthority(final boolean locked) {
		final Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1);

		electionEvent.setId("1");
		electionEvent.setAlias("Alias1");
		electionEvent.setStatus(Status.NEW);
		electionEvent.setDescription("desc1");
		electionEvent.setCreated(date.getTime());
		electionEvent.setLastModified(date.getTime());
		electionEvent.setTitle("Title 1");

		final ElectoralAuthority b1 = new ElectoralAuthority();
		b1.setId("1");
		b1.setAlias("Alias1");
		b1.setDescription("desc1");
		b1.setLastModified(date.getTime());
		b1.setTitle("Title 1");
		b1.setElectionEvent(electionEvent);
		if (locked) {
			b1.setStatus(Status.LOCKED);
		} else {
			b1.setStatus(Status.NEW);
		}

		return b1;
	}

	/**
	 * Prepare electoralAuthority.
	 *
	 * @return the electoralAuthority
	 */
	private ElectoralAuthority prepareElectoralAuthority() {
		final Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1);

		electionEvent.setId("1");
		electionEvent.setAlias("Alias1");
		electionEvent.setStatus(Status.NEW);
		electionEvent.setDescription("dec1");
		electionEvent.setCreated(date.getTime());
		electionEvent.setLastModified(date.getTime());
		electionEvent.setTitle("Title 1");

		final ElectoralBoardMember electoralBoardMember = new ElectoralBoardMember();
		electoralBoardMember.setId("x");
		electoralBoardMember.setName("X Name");
		electoralBoardMember.setOrder(0);

		final ElectoralAuthority ea1 = new ElectoralAuthority();
		ea1.setId("1");
		ea1.setAlias("Alias1");
		ea1.setDescription("dec1");
		ea1.setLastModified(date.getTime());
		ea1.setTitle("Title 1");
		ea1.setElectionEvent(electionEvent);
		ea1.setStatus(Status.NEW);
		ea1.getElectoralBoardMembers().add(electoralBoardMember);

		return ea1;
	}

	/**
	 * Prepare electoral authorities.
	 */
	private void prepareElectoralAuthorities() {
		final Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1);

		electionEvent.setId("1");
		electionEvent.setAlias("Alias1");
		electionEvent.setStatus(Status.NEW);
		electionEvent.setDescription("dec1");
		electionEvent.setCreated(date.getTime());
		electionEvent.setLastModified(date.getTime());
		electionEvent.setTitle("Title 1");

		final ElectoralAuthority ea1 = new ElectoralAuthority();
		ea1.setId("1");
		ea1.setAlias("Alias1");
		ea1.setDescription("dec1");
		ea1.setLastModified(date.getTime());
		ea1.setTitle("Title 1");
		ea1.setElectionEvent(electionEvent);
		ea1.setStatus(Status.NEW);
		ea1.setMinimumThreshold(1);

		final ElectoralAuthority ea2 = new ElectoralAuthority();
		ea2.setId("2");
		ea2.setAlias("Alias2");
		ea2.setDescription("dec2");
		ea2.setLastModified(date.getTime());
		ea2.setTitle("Title 2");
		ea2.setElectionEvent(electionEvent);
		ea2.setStatus(Status.NEW);
		ea1.setMinimumThreshold(1);

		electoralAuthorities.add(ea1);
	}

}
