/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballot.service.impl;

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

import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotService;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotData;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotPage;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.CreateBallotResponse;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.CreateUpdateBallotRequest;
import ch.post.it.evoting.backoffice.election.information.binding.service.BallotAndBallotBoxesBindingService;
import ch.post.it.evoting.backoffice.election.information.binding.service.BallotsAndContestsBindingService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventCountersService;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventCountersRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;

/**
 * The Class BallotServiceImplTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(BallotServiceImpl.class)
public class BallotServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final BallotService classUnderTest = new BallotServiceImpl();
	/**
	 * The Ballots.
	 */
	private final List<Ballot> ballots = new ArrayList<Ballot>();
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
	 * The mock ballot repository.
	 */
	@Mock
	private BallotRepository mockBallotRepository;
	/**
	 * The mock election event counters repository.
	 */
	@Mock
	private ElectionEventCountersRepository mockElectionEventCountersRepository;
	/**
	 * The mock election event counters.
	 */
	@Mock
	private ElectionEventCounters mockElectionEventCounters;
	/**
	 * The mock ballot.
	 */
	@Mock
	private Ballot mockBallot;
	/**
	 * The mock election event counters service.
	 */
	@Mock
	private ElectionEventCountersService mockElectionEventCountersService;
	/**
	 * The mocked ballots contests binding service.
	 */
	@Mock
	private BallotsAndContestsBindingService mockedBallotsContestsBindingService;
	@Mock
	private BallotAndBallotBoxesBindingService mockedBallotToBallotBoxesBindingService;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
		prepareBallots();
	}

	/**
	 * Test get ballots.
	 */
	@SuppressWarnings("unchecked")
	@Test
	public void testGetBallotsHappyPath1() {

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
		final Page<Ballot> page = new PageImpl<Ballot>(ballots, pageRequest, 2);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne("1")).thenReturn(electionEvent);

		Mockito.when(mockBallotRepository.findByElectionEvent(electionEvent, pageRequest)).thenReturn(page);

		/* Execution */
		final BallotPage result = classUnderTest.getBallots("1", pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		Mockito.verify(mockElectionEventRepository).findOne("1");

		Mockito.verify(mockBallotRepository).findByElectionEvent(electionEvent, pageRequest);
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(2, result.getTotalElements());
		assertEquals(5, result.getSize());
		assertEquals(1, result.getBallots().size());
		assertEquals(1, result.getTotalPages());
		assertEquals(1, result.getNumberOfElements());
		assertThat(result.getBallots(), hasItems(hasProperty("id", is("1"))));
	}

	/**
	 * Test get ballots null election event.
	 */
	@Test
	public void testGetBallotsNullElectionEvent() {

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
		final BallotPage result = classUnderTest.getBallots("1", pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		Mockito.verify(mockElectionEventRepository).findOne("1");
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getBallots().size());
	}

	/**
	 * Test get ballots null ballots.
	 */
	@Test
	public void testGetBallotsNullBallots() {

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

		Mockito.when(mockBallotRepository.findByElectionEvent(electionEvent, pageRequest)).thenReturn(null);

		/* Execution */
		final BallotPage result = classUnderTest.getBallots("1", pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		Mockito.verify(mockElectionEventRepository).findOne("1");
		Mockito.verify(mockBallotRepository).findByElectionEvent(electionEvent, pageRequest);
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getBallots().size());
	}

	/**
	 * Test get ballots find election exception.
	 */
	@SuppressWarnings("unchecked")
	@Test
	public void testGetBallotsFindElectionException() {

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
		final BallotPage result = classUnderTest.getBallots("1", pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		Mockito.verify(mockElectionEventRepository).findOne("1");
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getBallots().size());
	}

	/**
	 * Test get ballots find ballots exception.
	 */
	@SuppressWarnings("unchecked")
	@Test
	public void testGetBallotsFindBallotsException() {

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

		Mockito.when(mockBallotRepository.findByElectionEvent(electionEvent, pageRequest)).thenThrow(PropertyReferenceException.class);

		/* Execution */
		final BallotPage result = classUnderTest.getBallots("1", pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		Mockito.verify(mockElectionEventRepository).findOne("1");

		Mockito.verify(mockBallotRepository).findByElectionEvent(electionEvent, pageRequest);
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getBallots().size());
	}

	/**
	 * Test create ballot happy path1.
	 */
	@Test
	public void testCreateBallotHappyPath1() {

		/* Preparation */
		final String electionEventId = "1";

		final CreateUpdateBallotRequest requestData = new CreateUpdateBallotRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setElectionEventId(electionEventId);

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(electionEvent);

		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);

		Mockito.when(mockBallotRepository.save(Mockito.any(Ballot.class))).thenReturn(mockBallot);

		/* Execution */
		final CreateBallotResponse createBallotResponse = classUnderTest.createBallot(requestData);

		/* Verify */
		assertNotNull(createBallotResponse);
		assertEquals(electionEventId, createBallotResponse.getElectionEventId());
		assertNotNull(createBallotResponse.getId());
		assertEquals(32, createBallotResponse.getId().length());

		Mockito.verify(mockElectionEventRepository).findOne(electionEventId);

		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);

		Mockito.verify(mockBallotRepository).save(Mockito.any(Ballot.class));
	}

	/**
	 * Test create ballot happy path2 no description.
	 */
	@Test
	public void testCreateBallotHappyPath2NoDescription() {

		/* Preparation */
		final String electionEventId = "1";
		final CreateUpdateBallotRequest requestData = new CreateUpdateBallotRequest();
		requestData.setAlias("alias");
		requestData.setTitle("title");
		requestData.setElectionEventId(electionEventId);

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(electionEvent);

		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);

		Mockito.when(mockBallotRepository.save(Mockito.any(Ballot.class))).thenReturn(mockBallot);

		/* Execution */
		final CreateBallotResponse createBallotResponse = classUnderTest.createBallot(requestData);

		/* Verify */
		assertNotNull(createBallotResponse);
		assertEquals(electionEventId, createBallotResponse.getElectionEventId());
		assertNotNull(createBallotResponse.getId());
		assertEquals(32, createBallotResponse.getId().length());

		Mockito.verify(mockElectionEventRepository).findOne(electionEventId);

		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);

		Mockito.verify(mockBallotRepository).save(Mockito.any(Ballot.class));
	}

	/**
	 * Test create ballot happy path3 no alias.
	 */
	@Test
	public void testCreateBallotHappyPath3NoAlias() {

		/* Preparation */
		final String electionEventId = "1";
		final CreateUpdateBallotRequest requestData = new CreateUpdateBallotRequest();
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setElectionEventId(electionEventId);

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(electionEvent);

		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);

		Mockito.when(mockBallotRepository.save(Mockito.any(Ballot.class))).thenReturn(mockBallot);

		/* Execution */
		final CreateBallotResponse createBallotResponse = classUnderTest.createBallot(requestData);

		/* Verify */
		assertNotNull(createBallotResponse);
		assertEquals(electionEventId, createBallotResponse.getElectionEventId());
		assertNotNull(createBallotResponse.getId());
		assertEquals(32, createBallotResponse.getId().length());

		Mockito.verify(mockElectionEventRepository).findOne(electionEventId);

		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);

		Mockito.verify(mockBallotRepository).save(Mockito.any(Ballot.class));
	}

	/**
	 * Test create ballot no counter test1.
	 */
	@Test
	public void testCreateBallotNoCounterTest1() {

		/* Preparation */
		final String electionEventId = "1";
		final CreateUpdateBallotRequest requestData = new CreateUpdateBallotRequest();
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setElectionEventId(electionEventId);

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(electionEvent);

		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(null);

		/* Execution */
		final CreateBallotResponse createBallotResponse = classUnderTest.createBallot(requestData);

		/* Verify */
		assertNotNull(createBallotResponse);
		assertEquals("system.ballot.counter.not.found", createBallotResponse.getErrors().get(0).getCode());
		assertEquals("ElectionEventCountersService", createBallotResponse.getErrors().get(0).getResource());
		assertEquals("id", createBallotResponse.getErrors().get(0).getField());

		Mockito.verify(mockElectionEventRepository).findOne(electionEventId);

		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);
	}

	/**
	 * Test create ballot null election event.
	 */
	@Test
	public void testCreateBallotNullElectionEvent() {

		/* Preparation */
		final String electionEventId = "1";
		final CreateUpdateBallotRequest requestData = new CreateUpdateBallotRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setElectionEventId(electionEventId);

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(null);

		/* Execution */
		final CreateBallotResponse createBallotResponse = classUnderTest.createBallot(requestData);

		/* Verify */
		assertNotNull(createBallotResponse);
		assertEquals("system.ballot.could.not.create", createBallotResponse.getErrors().get(0).getCode());
		assertEquals("Ballot", createBallotResponse.getErrors().get(0).getResource());
		assertEquals("N/A", createBallotResponse.getErrors().get(0).getField());

		Mockito.verify(mockElectionEventRepository).findOne(electionEventId);
	}

	/**
	 * Test create ballot null title.
	 */
	@Test
	public void testCreateBallotNullTitle() {

		/* Preparation */
		final String electionEventId = "1";
		final CreateUpdateBallotRequest requestData = new CreateUpdateBallotRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setElectionEventId(electionEventId);

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(electionEvent);

		/* Execution */
		final CreateBallotResponse createBallotResponse = classUnderTest.createBallot(requestData);

		/* Verify */
		assertNotNull(createBallotResponse);
		assertEquals("system.ballot.could.not.create", createBallotResponse.getErrors().get(0).getCode());
		assertEquals("Ballot", createBallotResponse.getErrors().get(0).getResource());
		assertEquals("N/A", createBallotResponse.getErrors().get(0).getField());

		Mockito.verify(mockElectionEventRepository).findOne(electionEventId);

	}

	/**
	 * Test get ballot by id happy path1.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testGetBallotByIdHappyPath1() throws Exception {
		/* Preparation */
		final Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1);

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne("1")).thenReturn(prepareBallot());

		/* Execution */
		final BallotData result = classUnderTest.getBallotById("1");

		assertNotNull(result);
		assertNotNull(result.getBallots());
		assertEquals(0, result.getErrors().size());
		assertEquals("1", result.getBallots().get(0).getId());
		assertEquals("Title 1", result.getBallots().get(0).getTitle());
		assertEquals("Alias1", result.getBallots().get(0).getAlias());
		assertEquals(Status.NEW, result.getBallots().get(0).getStatus());
		assertEquals("dec1", result.getBallots().get(0).getDescription());
	}

	/**
	 * Test get ballot by id not found.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testGetBallotByIdNotFound() throws Exception {

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne("1")).thenReturn(null);

		/* Execution */
		final BallotData result = classUnderTest.getBallotById("1");

		assertNotNull(result);
		assertEquals(0, result.getBallots().size());
		assertEquals("Ballot", result.getErrors().get(0).getResource());
		assertEquals("id", result.getErrors().get(0).getField());
		assertEquals("system.ballot.not.found", result.getErrors().get(0).getCode());

	}

	/**
	 * Test update ballot happy path test1.
	 */
	@Test
	public void testUpdateBallotHappyPathTest1() {

		/* Preparation */
		final CreateUpdateBallotRequest request = new CreateUpdateBallotRequest();
		request.setAlias("Alias");
		request.setDescription("Description");
		request.setTitle("Title1");
		request.setElectionEventId("1");

		final Ballot ballot = prepareBallot();

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne("1")).thenReturn(ballot);

		Mockito.when(mockBallotRepository.save(ballot)).thenReturn(ballot);

		/* Execution */
		final BallotData result = classUnderTest.updateBallotById(request, "1");

		assertNotNull(result);
		assertEquals("1", result.getBallots().get(0).getId());
	}

	/**
	 * Test update ballot title field test1.
	 */
	@Test
	public void testUpdateBallotTitleFieldTest1() {

		/* Preparation */
		final CreateUpdateBallotRequest request = new CreateUpdateBallotRequest();
		request.setAlias("Alias");
		request.setDescription("Description");
		request.setElectionEventId("1");

		final Ballot ballot = prepareBallot();

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne("1")).thenReturn(ballot);

		Mockito.when(mockBallotRepository.save(ballot)).thenReturn(ballot);

		/* Execution */
		final BallotData result = classUnderTest.updateBallotById(request, "1");

		assertNotNull(result);
		assertEquals("system.ballot.could.not.update", result.getErrors().get(0).getCode());
		assertEquals("Ballot", result.getErrors().get(0).getResource());
		assertEquals("N/A", result.getErrors().get(0).getField());
	}

	/**
	 * Test update ballot null request test1.
	 */
	@Test
	public void testUpdateBallotNullRequestTest1() {

		/* Preparation */
		final CreateUpdateBallotRequest request = new CreateUpdateBallotRequest();
		request.setAlias("Alias");
		request.setTitle("Title1");
		request.setDescription("Description");
		request.setElectionEventId("1");

		final Ballot ballot = prepareBallot();

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne("1")).thenReturn(ballot);

		Mockito.when(mockBallotRepository.save(ballot)).thenReturn(ballot);

		/* Execution */
		final BallotData result = classUnderTest.updateBallotById(null, "1");

		assertNotNull(result);
		assertEquals("entity.not.found", result.getErrors().get(0).getCode());
		assertEquals("Ballot", result.getErrors().get(0).getResource());
		assertEquals("N/A", result.getErrors().get(0).getField());
	}

	/**
	 * Test update ballot null contest test1.
	 */
	@Test
	public void testUpdateBallotNullContestTest1() {

		/* Preparation */
		final CreateUpdateBallotRequest request = new CreateUpdateBallotRequest();
		request.setAlias("Alias");
		request.setTitle("Title1");
		request.setDescription("Description");

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne("1")).thenReturn(null);

		/* Execution */
		final BallotData result = classUnderTest.updateBallotById(request, "1");

		assertNotNull(result);
		assertEquals("entity.not.found", result.getErrors().get(0).getCode());
		assertEquals("Ballot", result.getErrors().get(0).getResource());
		assertEquals("N/A", result.getErrors().get(0).getField());
	}

	/**
	 * Test update ballot locked.
	 */
	@Test
	public void testUpdateBallotLocked() {

		/* Preparation */
		final CreateUpdateBallotRequest requestData = new CreateUpdateBallotRequest();
		requestData.setAlias("Alias");
		requestData.setDescription("Description");
		requestData.setElectionEventId("1");

		final Ballot ballot = prepareBallot(true);

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne("1")).thenReturn(ballot);

		Mockito.when(mockBallotRepository.save(ballot)).thenReturn(ballot);

		/* Execution */
		final BallotData result = classUnderTest.updateBallotById(requestData, "1");

		assertNotNull(result);
		assertEquals("ballot.could.not.update", result.getErrors().get(0).getCode());
		assertEquals("Ballot", result.getErrors().get(0).getResource());
		assertEquals("N/A", result.getErrors().get(0).getField());
	}

	/**
	 * Prepare ballot.
	 *
	 * @param locked the locked
	 * @return the ballot
	 */
	private Ballot prepareBallot(final boolean locked) {
		final Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1);

		electionEvent.setId("1");
		electionEvent.setAlias("Alias1");
		electionEvent.setStatus(Status.NEW);
		electionEvent.setDescription("desc1");
		electionEvent.setCreated(date.getTime());
		electionEvent.setLastModified(date.getTime());
		electionEvent.setTitle("Title 1");

		final Ballot b1 = new Ballot();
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
	 * Prepare ballot.
	 *
	 * @return the ballot
	 */
	private Ballot prepareBallot() {
		final Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1);

		electionEvent.setId("1");
		electionEvent.setAlias("Alias1");
		electionEvent.setStatus(Status.NEW);
		electionEvent.setDescription("dec1");
		electionEvent.setCreated(date.getTime());
		electionEvent.setLastModified(date.getTime());
		electionEvent.setTitle("Title 1");

		final Ballot b1 = new Ballot();
		b1.setId("1");
		b1.setAlias("Alias1");
		b1.setDescription("dec1");
		b1.setLastModified(date.getTime());
		b1.setTitle("Title 1");
		b1.setElectionEvent(electionEvent);
		b1.setStatus(Status.NEW);

		return b1;
	}

	/**
	 * Prepare ballots.
	 */
	private void prepareBallots() {
		final Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1);

		electionEvent.setId("1");
		electionEvent.setAlias("Alias1");
		electionEvent.setStatus(Status.NEW);
		electionEvent.setDescription("dec1");
		electionEvent.setCreated(date.getTime());
		electionEvent.setLastModified(date.getTime());
		electionEvent.setTitle("Title 1");

		final Ballot c1 = new Ballot();
		c1.setId("1");
		c1.setAlias("Alias1");
		c1.setDescription("dec1");
		c1.setLastModified(date.getTime());
		c1.setTitle("Title 1");
		c1.setElectionEvent(electionEvent);
		c1.setStatus(Status.NEW);

		final Ballot c2 = new Ballot();
		c2.setId("2");
		c2.setAlias("Alias2");
		c2.setDescription("dec2");
		c2.setLastModified(date.getTime());
		c2.setTitle("Title 2");
		c2.setElectionEvent(electionEvent);
		c2.setStatus(Status.NEW);

		ballots.add(c1);
	}
}
