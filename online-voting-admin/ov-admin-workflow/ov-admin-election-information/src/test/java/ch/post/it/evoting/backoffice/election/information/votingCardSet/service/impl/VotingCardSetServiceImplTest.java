/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.votingCardSet.service.impl;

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

import ch.post.it.evoting.backoffice.election.information.binding.service.VotingCardSetsAndBallotBoxesBindingService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventCountersService;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventCountersRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.VotingCardSetRepository;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetService;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.CreateUpdateVotingCardSetRequest;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.CreateVotingCardSetResponse;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.VotingCardSetData;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.VotingCardSetPage;

/**
 * The Class VotingCardSetServiceImplTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(VotingCardSetServiceImpl.class)
public class VotingCardSetServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final VotingCardSetService classUnderTest = new VotingCardSetServiceImpl();
	/**
	 * The VotingCardSets.
	 */
	private final List<VotingCardSet> votingCardSets = new ArrayList<VotingCardSet>();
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
	 * The mock voting card set.
	 */
	@Mock
	private VotingCardSet mockVotingCardSet;
	/**
	 * The mock election event counters service.
	 */
	@Mock
	private ElectionEventCountersService mockElectionEventCountersService;
	/**
	 * The mock voting card set repository.
	 */
	@Mock
	private VotingCardSetRepository mockVotingCardSetRepository;
	/**
	 * The mock election event counters repository.
	 */
	@Mock
	private ElectionEventCountersRepository mockElectionEventCountersRepository;
	/**
	 * The mock voting card sets and ballot boxes binding service.
	 */
	@Mock
	private VotingCardSetsAndBallotBoxesBindingService mockVotingCardSetsAndBallotBoxesBindingService;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
		prepareVotingCardSets();
	}

	/**
	 * Test get voting card sets happy path1.
	 */
	@SuppressWarnings("unchecked")
	@Test
	public void testGetVotingCardSetsHappyPath1() {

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

		Sort sort = new Sort(orders);
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize, sort);
		Page<VotingCardSet> page = new PageImpl<VotingCardSet>(votingCardSets, pageRequest, 2);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne("1")).thenReturn(electionEvent);

		Mockito.when(mockVotingCardSetRepository.findByElectionEvent(electionEvent, pageRequest)).thenReturn(page);

		/* Execution */
		VotingCardSetPage result = classUnderTest.getVotingCardSets("1", pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		Mockito.verify(mockElectionEventRepository).findOne("1");

		Mockito.verify(mockVotingCardSetRepository).findByElectionEvent(electionEvent, pageRequest);
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(2, result.getTotalElements());
		assertEquals(5, result.getSize());
		assertEquals(2, result.getVotingCardSets().size());
		assertEquals(1, result.getTotalPages());
		assertEquals(2, result.getNumberOfElements());
		assertThat(result.getVotingCardSets(), hasItems(hasProperty("id", is("1"))));
	}

	/**
	 * Test get voting card sets null election event.
	 */
	@Test
	public void testGetVotingCardSetsNullElectionEvent() {

		/* Preparation */
		int pageNumber = 0;
		int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne("1")).thenReturn(null);

		/* Execution */
		VotingCardSetPage result = classUnderTest.getVotingCardSets("1", pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		Mockito.verify(mockElectionEventRepository).findOne("1");
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getVotingCardSets().size());
	}

	/**
	 * Test get voting card sets null voting card sets.
	 */
	@Test
	public void testGetVotingCardSetsNullVotingCardSets() {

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

		Sort sort = new Sort(orders);
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize, sort);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne("1")).thenReturn(electionEvent);

		Mockito.when(mockVotingCardSetRepository.findByElectionEvent(electionEvent, pageRequest)).thenReturn(null);

		/* Execution */
		VotingCardSetPage result = classUnderTest.getVotingCardSets("1", pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		Mockito.verify(mockElectionEventRepository).findOne("1");
		Mockito.verify(mockVotingCardSetRepository).findByElectionEvent(electionEvent, pageRequest);
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getVotingCardSets().size());
	}

	/**
	 * Test get voting card sets find election exception.
	 */
	@SuppressWarnings("unchecked")
	@Test
	public void testGetVotingCardSetsFindElectionException() {

		/* Preparation */
		int pageNumber = 0;
		int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne("1")).thenThrow(PropertyReferenceException.class);

		/* Execution */
		VotingCardSetPage result = classUnderTest.getVotingCardSets("1", pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		Mockito.verify(mockElectionEventRepository).findOne("1");
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getVotingCardSets().size());
	}

	/**
	 * Test get voting card sets find voting card sets exception.
	 */
	@SuppressWarnings("unchecked")
	@Test
	public void testGetVotingCardSetsFindVotingCardSetsException() {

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

		Sort sort = new Sort(orders);
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize, sort);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne("1")).thenReturn(electionEvent);

		Mockito.when(mockVotingCardSetRepository.findByElectionEvent(electionEvent, pageRequest)).thenThrow(PropertyReferenceException.class);

		/* Execution */
		VotingCardSetPage result = classUnderTest.getVotingCardSets("1", pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		Mockito.verify(mockElectionEventRepository).findOne("1");

		Mockito.verify(mockVotingCardSetRepository).findByElectionEvent(electionEvent, pageRequest);
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getVotingCardSets().size());
	}

	/**
	 * Test create voting card set happy path1.
	 */
	@Test
	public void testCreateVotingCardSetHappyPath1() {
		/* Preparation */
		String electionEventId = "1";

		CreateUpdateVotingCardSetRequest requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setRequestedVotingCardsNumber("1000");
		requestData.setElectionEventId(electionEventId);

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(electionEvent);

		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);

		Mockito.when(mockVotingCardSetRepository.save(Mockito.any(VotingCardSet.class))).thenReturn(mockVotingCardSet);

		/* Execution */
		CreateVotingCardSetResponse createVotingCardSetResponse = classUnderTest.createVotingCardSet(requestData);

		/* Verify */
		assertNotNull(createVotingCardSetResponse);
		assertEquals(electionEventId, createVotingCardSetResponse.getElectionEventId());
		assertNotNull(createVotingCardSetResponse.getId());
		assertEquals(32, createVotingCardSetResponse.getId().length());

		Mockito.verify(mockElectionEventRepository).findOne(electionEventId);

		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);

		Mockito.verify(mockVotingCardSetRepository).save(Mockito.any(VotingCardSet.class));
	}

	/**
	 * Test create voting card set happy path2 no description.
	 */
	@Test
	public void testCreateVotingCardSetHappyPath2NoDescription() {

		/* Preparation */
		String electionEventId = "1";
		CreateUpdateVotingCardSetRequest requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setAlias("alias");
		requestData.setTitle("title");
		requestData.setRequestedVotingCardsNumber("1000");
		requestData.setDescription("Description");
		requestData.setElectionEventId(electionEventId);

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(electionEvent);

		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);

		Mockito.when(mockVotingCardSetRepository.save(Mockito.any(VotingCardSet.class))).thenReturn(mockVotingCardSet);

		/* Execution */
		CreateVotingCardSetResponse createVotingCardSetResponse = classUnderTest.createVotingCardSet(requestData);

		/* Verify */
		assertNotNull(createVotingCardSetResponse);
		assertEquals(electionEventId, createVotingCardSetResponse.getElectionEventId());
		assertNotNull(createVotingCardSetResponse.getId());
		assertEquals(32, createVotingCardSetResponse.getId().length());

		Mockito.verify(mockElectionEventRepository).findOne(electionEventId);

		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);

		Mockito.verify(mockVotingCardSetRepository).save(Mockito.any(VotingCardSet.class));
	}

	/**
	 * Test create voting card set happy path3 no alias.
	 */
	@Test
	public void testCreateVotingCardSetHappyPath3NoAlias() {

		/* Preparation */
		String electionEventId = "1";
		CreateUpdateVotingCardSetRequest requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setRequestedVotingCardsNumber("1000");
		requestData.setDescription("Description");
		requestData.setElectionEventId(electionEventId);

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(electionEvent);

		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);

		Mockito.when(mockVotingCardSetRepository.save(Mockito.any(VotingCardSet.class))).thenReturn(mockVotingCardSet);

		/* Execution */
		CreateVotingCardSetResponse createVotingCardSetResponse = classUnderTest.createVotingCardSet(requestData);

		/* Verify */
		assertNotNull(createVotingCardSetResponse);
		assertEquals(electionEventId, createVotingCardSetResponse.getElectionEventId());
		assertNotNull(createVotingCardSetResponse.getId());
		assertEquals(32, createVotingCardSetResponse.getId().length());

		Mockito.verify(mockElectionEventRepository).findOne(electionEventId);

		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);

		Mockito.verify(mockVotingCardSetRepository).save(Mockito.any(VotingCardSet.class));
	}

	/**
	 * Test create voting card set no counter test1.
	 */
	@Test
	public void testCreateVotingCardSetNoCounterTest1() {

		/* Preparation */
		String electionEventId = "1";
		CreateUpdateVotingCardSetRequest requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setRequestedVotingCardsNumber("1000");
		requestData.setDescription("Description");
		requestData.setElectionEventId(electionEventId);

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(electionEvent);

		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(null);

		/* Execution */
		CreateVotingCardSetResponse createVotingCardSetResponse = classUnderTest.createVotingCardSet(requestData);

		/* Verify */
		assertNotNull(createVotingCardSetResponse);
		assertEquals("system.votingCardSet.counter.not.found", createVotingCardSetResponse.getErrors().get(0).getCode());
		assertEquals("ElectionEventCountersService", createVotingCardSetResponse.getErrors().get(0).getResource());
		assertEquals("id", createVotingCardSetResponse.getErrors().get(0).getField());

		Mockito.verify(mockElectionEventRepository).findOne(electionEventId);

		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);
	}

	/**
	 * Test create voting card set null election event.
	 */
	@Test
	public void testCreateVotingCardSetNullElectionEvent() {

		/* Preparation */
		String electionEventId = "1";
		CreateUpdateVotingCardSetRequest requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setRequestedVotingCardsNumber("1000");
		requestData.setDescription("Description");
		requestData.setElectionEventId(electionEventId);

		ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(null);

		/* Execution */
		CreateVotingCardSetResponse createVotingCardSetResponse = classUnderTest.createVotingCardSet(requestData);

		/* Verify */
		assertNotNull(createVotingCardSetResponse);
		assertEquals("system.votingCardSet.could.not.create", createVotingCardSetResponse.getErrors().get(0).getCode());
		assertEquals("VotingCardSet", createVotingCardSetResponse.getErrors().get(0).getResource());
		assertEquals("N/A", createVotingCardSetResponse.getErrors().get(0).getField());

		Mockito.verify(mockElectionEventRepository).findOne(electionEventId);
	}

	/**
	 * Test create voting card set null title.
	 */
	@Test
	public void testCreateVotingCardSetNullTitle() {

		/* Preparation */
		String electionEventId = "1";
		CreateUpdateVotingCardSetRequest requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setRequestedVotingCardsNumber("1000");
		requestData.setDescription("Description");
		requestData.setElectionEventId(electionEventId);

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(electionEvent);

		/* Execution */
		CreateVotingCardSetResponse createVotingCardSetResponse = classUnderTest.createVotingCardSet(requestData);

		/* Verify */
		assertNotNull(createVotingCardSetResponse);
		assertEquals("system.votingCardSet.could.not.create", createVotingCardSetResponse.getErrors().get(0).getCode());
		assertEquals("VotingCardSet", createVotingCardSetResponse.getErrors().get(0).getResource());
		assertEquals("N/A", createVotingCardSetResponse.getErrors().get(0).getField());

		Mockito.verify(mockElectionEventRepository).findOne(electionEventId);

	}

	/**
	 * Test get voting card set by id happy path1.
	 */
	@Test
	public void testGetVotingCardSetByIdHappyPath1() {

		/* Preparation */
		Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1);

		/* Expectations */
		Mockito.when(mockVotingCardSetRepository.findOne("1")).thenReturn(prepareVotingCardSet(false));

		/* Execution */
		VotingCardSetData result = classUnderTest.getVotingCardSetById("1");

		assertNotNull(result);
		assertNotNull(result.getVotingCardSets());
		assertEquals(0, result.getErrors().size());
		assertEquals("1", result.getVotingCardSets().get(0).getId());
		assertEquals("Title 1", result.getVotingCardSets().get(0).getTitle());
		assertEquals("Alias1", result.getVotingCardSets().get(0).getAlias());
		assertEquals(Status.NEW, result.getVotingCardSets().get(0).getStatus());
		assertEquals("desc1", result.getVotingCardSets().get(0).getDescription());
	}

	/**
	 * Test get voting card set by id not found.
	 */
	@Test
	public void testGetVotingCardSetByIdNotFound() {

		/* Expectations */
		Mockito.when(mockVotingCardSetRepository.findOne("1")).thenReturn(null);

		/* Execution */
		VotingCardSetData result = classUnderTest.getVotingCardSetById("1");

		assertNotNull(result);
		assertEquals(0, result.getVotingCardSets().size());
		assertEquals("VotingCardSet", result.getErrors().get(0).getResource());
		assertEquals("id", result.getErrors().get(0).getField());
		assertEquals("system.votingCardSet.not.found", result.getErrors().get(0).getCode());
	}

	/**
	 * Test update voting card set happy path test1.
	 */
	@Test
	public void testUpdateVotingCardSetHappyPathTest1() {

		/* Preparation */
		CreateUpdateVotingCardSetRequest requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setAlias("Alias");
		requestData.setDescription("Description");
		requestData.setTitle("Title1");
		requestData.setRequestedVotingCardsNumber("1000");
		requestData.setDescription("Description");
		requestData.setElectionEventId("1");

		VotingCardSet VotingCardSet = prepareVotingCardSet(false);

		/* Expectations */
		Mockito.when(mockVotingCardSetRepository.findOne("1")).thenReturn(VotingCardSet);

		Mockito.when(mockVotingCardSetRepository.save(VotingCardSet)).thenReturn(VotingCardSet);

		/* Execution */
		VotingCardSetData result = classUnderTest.updateVotingCardSetById(requestData, "1");

		assertNotNull(result);
		assertEquals("1", result.getVotingCardSets().get(0).getId());
	}

	/**
	 * Test update voting card set title field test1.
	 */
	@Test
	public void testUpdateVotingCardSetTitleFieldTest1() {

		/* Preparation */
		CreateUpdateVotingCardSetRequest requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setAlias("Alias");
		requestData.setDescription("Description");
		requestData.setRequestedVotingCardsNumber("1000");
		requestData.setDescription("Description");
		requestData.setElectionEventId("1");

		VotingCardSet VotingCardSet = prepareVotingCardSet(false);

		/* Expectations */
		Mockito.when(mockVotingCardSetRepository.findOne("1")).thenReturn(VotingCardSet);

		Mockito.when(mockVotingCardSetRepository.save(VotingCardSet)).thenReturn(VotingCardSet);

		/* Execution */
		VotingCardSetData result = classUnderTest.updateVotingCardSetById(requestData, "1");

		assertNotNull(result);
		assertEquals("system.votingCardSet.could.not.update", result.getErrors().get(0).getCode());
		assertEquals("VotingCardSet", result.getErrors().get(0).getResource());
		assertEquals("N/A", result.getErrors().get(0).getField());
	}

	/**
	 * Test update voting card set null request test1.
	 */
	@Test
	public void testUpdateVotingCardSetNullRequestTest1() {

		/* Preparation */

		VotingCardSet VotingCardSet = prepareVotingCardSet(false);

		/* Expectations */
		Mockito.when(mockVotingCardSetRepository.findOne("1")).thenReturn(VotingCardSet);

		Mockito.when(mockVotingCardSetRepository.save(VotingCardSet)).thenReturn(VotingCardSet);

		/* Execution */
		VotingCardSetData result = classUnderTest.updateVotingCardSetById(null, "1");

		assertNotNull(result);
		assertEquals("entity.not.found", result.getErrors().get(0).getCode());
		assertEquals("VotingCardSet", result.getErrors().get(0).getResource());
		assertEquals("N/A", result.getErrors().get(0).getField());
	}

	@Test
	public void testUpdateVotingCardSetLocked() {

		/* Preparation */
		CreateUpdateVotingCardSetRequest requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setAlias("Alias");
		requestData.setDescription("Description");
		requestData.setRequestedVotingCardsNumber("1000");
		requestData.setDescription("Description");
		requestData.setElectionEventId("1");

		VotingCardSet VotingCardSet = prepareVotingCardSet(true);

		/* Expectations */
		Mockito.when(mockVotingCardSetRepository.findOne("1")).thenReturn(VotingCardSet);

		Mockito.when(mockVotingCardSetRepository.save(VotingCardSet)).thenReturn(VotingCardSet);

		/* Execution */
		VotingCardSetData result = classUnderTest.updateVotingCardSetById(requestData, "1");

		assertNotNull(result);
		assertEquals("votingCardSet.could.not.update", result.getErrors().get(0).getCode());
		assertEquals("VotingCardSet", result.getErrors().get(0).getResource());
		assertEquals("N/A", result.getErrors().get(0).getField());
	}

	/**
	 * Prepare voting card set.
	 *
	 * @return the voting card set
	 */
	private VotingCardSet prepareVotingCardSet(final boolean locked) {
		Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1);

		electionEvent.setId("1");
		electionEvent.setAlias("Alias1");
		electionEvent.setStatus(Status.NEW);
		electionEvent.setDescription("desc1");
		electionEvent.setCreated(date.getTime());
		electionEvent.setLastModified(date.getTime());
		electionEvent.setTitle("Title 1");

		VotingCardSet vcs = new VotingCardSet();
		vcs.setId("1");
		vcs.setAlias("Alias1");
		vcs.setDescription("desc1");
		vcs.setLastModified(date.getTime());
		vcs.setTitle("Title 1");
		vcs.setElectionEvent(electionEvent);
		if (locked) {
			vcs.setStatus(Status.LOCKED);
		} else {
			vcs.setStatus(Status.NEW);
		}

		return vcs;
	}

	/**
	 * Prepare voting card sets.
	 */
	private void prepareVotingCardSets() {
		Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1);

		electionEvent.setId("1");
		electionEvent.setAlias("Alias1");
		electionEvent.setStatus(Status.NEW);
		electionEvent.setDescription("dec1");
		electionEvent.setCreated(date.getTime());
		electionEvent.setLastModified(date.getTime());
		electionEvent.setTitle("Title 1");

		VotingCardSet vcs1 = new VotingCardSet();
		vcs1.setId("1");
		vcs1.setAlias("Alias1");
		vcs1.setDescription("desc1");
		vcs1.setLastModified(date.getTime());
		vcs1.setTitle("Title 1");
		vcs1.setElectionEvent(electionEvent);
		vcs1.setStatus(Status.NEW);

		VotingCardSet vcs2 = new VotingCardSet();
		vcs2.setId("2");
		vcs2.setAlias("Alias2");
		vcs2.setDescription("dec2");
		vcs2.setLastModified(date.getTime());
		vcs2.setTitle("Title 2");
		vcs2.setElectionEvent(electionEvent);
		vcs2.setStatus(Status.NEW);

		votingCardSets.add(vcs1);
		votingCardSets.add(vcs2);
	}
}
