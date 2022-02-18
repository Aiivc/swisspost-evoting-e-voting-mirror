/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.ballotBox.service.impl;

import static org.hamcrest.CoreMatchers.hasItems;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.beans.HasPropertyWithValue.hasProperty;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.verification.VerificationModeFactory;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.domain.Sort.Order;
import org.springframework.data.mapping.PropertyReferenceException;

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxData;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxPage;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.CreateBallotBoxResponse;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.CreateUpdateBallotBoxRequest;
import ch.post.it.evoting.backoffice.election.information.binding.service.BallotAndBallotBoxesBindingService;
import ch.post.it.evoting.backoffice.election.information.binding.service.BindingsResolverService;
import ch.post.it.evoting.backoffice.election.information.binding.service.ElectoralAuthorityAndBallotBoxesBindingService;
import ch.post.it.evoting.backoffice.election.information.binding.service.VotingCardSetsAndBallotBoxesBindingService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventCountersService;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBoxType;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotBoxRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventCountersRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;

/**
 * The Class BallotBoxServiceImplTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(BallotBoxServiceImpl.class)
public class BallotBoxServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final BallotBoxService classUnderTest = new BallotBoxServiceImpl();
	/**
	 * The BallotBoxes.
	 */
	private final List<BallotBox> ballotBoxes = new ArrayList<BallotBox>();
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
	 * The mock ballot box.
	 */
	@Mock
	private BallotBox mockBallotBox;
	/**
	 * The mock election event counters service.
	 */
	@Mock
	private ElectionEventCountersService mockElectionEventCountersService;
	/**
	 * The mock ballot repository.
	 */
	@Mock
	private BallotBoxRepository mockBallotBoxRepository;
	/**
	 * The mock election event counters repository.
	 */
	@Mock
	private ElectionEventCountersRepository mockElectionEventCountersRepository;
	/**
	 * The mock voting card sets ballot boxes binding service.
	 */
	@Mock
	private VotingCardSetsAndBallotBoxesBindingService mockVotingCardSetsBallotBoxesBindingService;
	/**
	 * The mockballot to ballot boxes binding service.
	 */
	@Mock
	private BallotAndBallotBoxesBindingService mockballotToBallotBoxesBindingService;
	/**
	 * The mock electoral authority and ballot boxes binding service.
	 */
	@Mock
	private ElectoralAuthorityAndBallotBoxesBindingService mockElectoralAuthorityAndBallotBoxesBindingService;
	/**
	 * The mock bindings resolver service.
	 */
	@Mock
	private BindingsResolverService mockBindingsResolverService;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
		prepareBallotBoxes();
	}

	/**
	 * Test get ballot boxes happy path1.
	 */
	@SuppressWarnings("unchecked")
	@Test
	public void testGetBallotBoxesHappyPath1() {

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
		final Page<BallotBox> page = new PageImpl<BallotBox>(ballotBoxes, pageRequest, 2);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne("1")).thenReturn(electionEvent);

		Mockito.when(mockBallotBoxRepository.findByElectionEventByStatusByType(electionEvent.getId(), Status.LOCKED, BallotBoxType.TEST, pageRequest))
				.thenReturn(page);

		/* Execution */
		final BallotBoxPage result = classUnderTest
				.getBallotBoxes("1", Status.LOCKED, BallotBoxType.TEST, pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		Mockito.verify(mockElectionEventRepository).findOne("1");

		Mockito.verify(mockBallotBoxRepository)
				.findByElectionEventByStatusByType(electionEvent.getId(), Status.LOCKED, BallotBoxType.TEST, pageRequest);
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(2, result.getTotalElements());
		assertEquals(5, result.getSize());
		assertEquals(2, result.getBallotBoxes().size());
		assertEquals(1, result.getTotalPages());
		assertEquals(2, result.getNumberOfElements());
		assertThat(result.getBallotBoxes(), hasItems(hasProperty("id", is("1"))));
	}

	/**
	 * Test get ballot boxes null election event.
	 */
	@Test
	public void testGetBallotBoxesNullElectionEvent() {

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
		final BallotBoxPage result = classUnderTest
				.getBallotBoxes("1", Status.NEW, BallotBoxType.TEST, pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		Mockito.verify(mockElectionEventRepository).findOne("1");
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getBallotBoxes().size());
	}

	/**
	 * Test get ballot boxes null ballot boxes.
	 */
	@Test
	public void testGetBallotBoxesNullBallotBoxes() {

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

		Mockito.when(mockBallotBoxRepository.findByElectionEvent(electionEvent, pageRequest)).thenReturn(null);

		/* Execution */
		final BallotBoxPage result = classUnderTest
				.getBallotBoxes("1", Status.NEW, BallotBoxType.TEST, pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		Mockito.verify(mockElectionEventRepository).findOne("1");
		Mockito.verify(mockBallotBoxRepository).findByElectionEventByStatusByType(electionEvent.getId(), Status.NEW, BallotBoxType.TEST, pageRequest);
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getBallotBoxes().size());
	}

	/**
	 * Test get ballot boxes find election exception.
	 */
	@SuppressWarnings("unchecked")
	@Test
	public void testGetBallotBoxesFindElectionException() {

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
		final BallotBoxPage result = classUnderTest
				.getBallotBoxes("1", Status.NEW, BallotBoxType.TEST, pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		Mockito.verify(mockElectionEventRepository).findOne("1");
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getBallotBoxes().size());
	}

	/**
	 * Test get ballot boxes find ballot boxes exception.
	 */
	@SuppressWarnings("unchecked")
	@Test
	public void testGetBallotBoxesFindBallotBoxesException() {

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

		Mockito.when(mockBallotBoxRepository.findByElectionEvent(electionEvent, pageRequest)).thenThrow(PropertyReferenceException.class);

		/* Execution */
		final BallotBoxPage result = classUnderTest
				.getBallotBoxes("1", Status.NEW, BallotBoxType.TEST, pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		Mockito.verify(mockElectionEventRepository).findOne("1");

		Mockito.verify(mockBallotBoxRepository).findByElectionEventByStatusByType(electionEvent.getId(), Status.NEW, BallotBoxType.TEST, pageRequest);
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getBallotBoxes().size());
	}

	/**
	 * Test create ballot happy path1.
	 */
	@Test
	public void testCreateBallotHappyPath1() {

		/* Preparation */
		final String electionEventId = "1";
		final String languageTag = "en-GB";

		final CreateUpdateBallotBoxRequest requestData = new CreateUpdateBallotBoxRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setDateFrom("11/02/2012 11:00");
		requestData.setDateTo("11/03/2012 11:00");
		requestData.setElectionEventId(electionEventId);
		requestData.setTest("true");
		requestData.setGracePeriod("5555");

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(electionEvent);

		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);

		Mockito.when(mockBallotBoxRepository.save(Mockito.any(BallotBox.class))).thenReturn(mockBallotBox);

		/* Execution */
		final CreateBallotBoxResponse createBallotBoxResponse = classUnderTest.createBallotBox(requestData, languageTag);

		/* Verify */
		assertNotNull(createBallotBoxResponse);
		assertEquals(electionEventId, createBallotBoxResponse.getElectionEventId());
		assertNotNull(createBallotBoxResponse.getId());
		assertEquals(32, createBallotBoxResponse.getId().length());

		Mockito.verify(mockElectionEventRepository).findOne(electionEventId);

		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);

		Mockito.verify(mockBallotBoxRepository).save(Mockito.any(BallotBox.class));
	}

	/**
	 * Test create ballot happy path2 no description.
	 */
	@Test
	public void testCreateBallotHappyPath2NoDescription() {

		/* Preparation */
		final String electionEventId = "1";
		final String languageTag = "en-GB";
		final CreateUpdateBallotBoxRequest requestData = new CreateUpdateBallotBoxRequest();
		requestData.setAlias("alias");
		requestData.setTitle("title");
		requestData.setDateFrom("11/02/2012 11:00");
		requestData.setDateTo("11/03/2012 11:00");
		requestData.setElectionEventId(electionEventId);
		requestData.setTest("true");
		requestData.setGracePeriod("5555");

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(electionEvent);

		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);

		Mockito.when(mockBallotBoxRepository.save(Mockito.any(BallotBox.class))).thenReturn(mockBallotBox);

		/* Execution */
		final CreateBallotBoxResponse createBallotBoxResponse = classUnderTest.createBallotBox(requestData, languageTag);

		/* Verify */
		assertNotNull(createBallotBoxResponse);
		assertEquals(electionEventId, createBallotBoxResponse.getElectionEventId());
		assertNotNull(createBallotBoxResponse.getId());
		assertEquals(32, createBallotBoxResponse.getId().length());

		Mockito.verify(mockElectionEventRepository).findOne(electionEventId);

		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);

		Mockito.verify(mockBallotBoxRepository).save(Mockito.any(BallotBox.class));
	}

	/**
	 * Test create ballot happy path3 no alias.
	 */
	@Test
	public void testCreateBallotHappyPath3NoAlias() {

		/* Preparation */
		final String electionEventId = "1";
		final String languageTag = "en-GB";
		final CreateUpdateBallotBoxRequest requestData = new CreateUpdateBallotBoxRequest();
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setDateFrom("11/02/2012 11:00");
		requestData.setDateTo("11/03/2012 11:00");
		requestData.setElectionEventId(electionEventId);
		requestData.setTest("true");
		requestData.setGracePeriod("5555");

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(electionEvent);

		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventCounters);

		Mockito.when(mockBallotBoxRepository.save(Mockito.any(BallotBox.class))).thenReturn(mockBallotBox);

		/* Execution */
		final CreateBallotBoxResponse createBallotBoxResponse = classUnderTest.createBallotBox(requestData, languageTag);

		/* Verify */
		assertNotNull(createBallotBoxResponse);
		assertEquals(electionEventId, createBallotBoxResponse.getElectionEventId());
		assertNotNull(createBallotBoxResponse.getId());
		assertEquals(32, createBallotBoxResponse.getId().length());

		Mockito.verify(mockElectionEventRepository).findOne(electionEventId);

		Mockito.verify(mockElectionEventCountersRepository).findByElectionEventId(electionEventId);

		Mockito.verify(mockBallotBoxRepository).save(Mockito.any(BallotBox.class));
	}

	/**
	 * Test create ballot no counter test1.
	 */
	@Test
	public void testCreateBallotNoCounterTest1() {

		/* Preparation */
		final String electionEventId = "1";
		final String languageTag = "en-GB";
		final CreateUpdateBallotBoxRequest requestData = new CreateUpdateBallotBoxRequest();
		requestData.setDescription("desc");
		requestData.setTitle("title");
		requestData.setDateFrom("11/02/2012 11:00");
		requestData.setDateTo("11/03/2012 11:00");
		requestData.setElectionEventId(electionEventId);
		requestData.setTest("true");
		requestData.setGracePeriod("5555");
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(electionEvent);

		Mockito.when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(null);

		/* Execution */
		final CreateBallotBoxResponse createBallotBoxResponse = classUnderTest.createBallotBox(requestData, languageTag);

		/* Verify */
		assertNotNull(createBallotBoxResponse);
		assertEquals("system.ballotBox.counter.not.found", createBallotBoxResponse.getErrors().get(0).getCode());
		assertEquals("ElectionEventCountersService", createBallotBoxResponse.getErrors().get(0).getResource());
		assertEquals("id", createBallotBoxResponse.getErrors().get(0).getField());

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
		final String languageTag = "en-GB";
		final CreateUpdateBallotBoxRequest requestData = new CreateUpdateBallotBoxRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setDateFrom("11/02/2012 11:00");
		requestData.setDateTo("11/03/2012 11:00");
		requestData.setElectionEventId(electionEventId);
		requestData.setGracePeriod("5555");

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(null);

		/* Execution */
		final CreateBallotBoxResponse createBallotBoxResponse = classUnderTest.createBallotBox(requestData, languageTag);

		/* Verify */
		assertNotNull(createBallotBoxResponse);
		assertEquals("system.ballotBox.could.not.create", createBallotBoxResponse.getErrors().get(0).getCode());
		assertEquals("BallotBox", createBallotBoxResponse.getErrors().get(0).getResource());
		assertEquals("N/A", createBallotBoxResponse.getErrors().get(0).getField());

		Mockito.verify(mockElectionEventRepository).findOne(electionEventId);
	}

	/**
	 * Test create ballot null title.
	 */
	@Test
	public void testCreateBallotBoxNullTitle() {

		/* Preparation */
		final String electionEventId = "1";
		final String languageTag = "en-GB";
		final CreateUpdateBallotBoxRequest requestData = new CreateUpdateBallotBoxRequest();
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setDateFrom("11/02/2012 11:00");
		requestData.setDateTo("11/03/2012 11:00");
		requestData.setElectionEventId(electionEventId);
		requestData.setGracePeriod("5555");
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(electionEvent);

		/* Execution */
		final CreateBallotBoxResponse createBallotBoxResponse = classUnderTest.createBallotBox(requestData, languageTag);

		/* Verify */
		assertNotNull(createBallotBoxResponse);
		assertEquals("system.ballotBox.could.not.create", createBallotBoxResponse.getErrors().get(0).getCode());
		assertEquals("BallotBox", createBallotBoxResponse.getErrors().get(0).getResource());
		assertEquals("N/A", createBallotBoxResponse.getErrors().get(0).getField());

		Mockito.verify(mockElectionEventRepository).findOne(electionEventId);

	}

	/**
	 * Test create ballot null test.
	 */
	@Test
	public void testCreateBallotBoxNullTest() {

		/* Preparation */
		final String electionEventId = "1";
		final String languageTag = "en-GB";
		final CreateUpdateBallotBoxRequest requestData = new CreateUpdateBallotBoxRequest();
		requestData.setTitle("title");
		requestData.setAlias("alias");
		requestData.setDescription("desc");
		requestData.setDateFrom("11/02/2012 11:00");
		requestData.setDateTo("11/03/2012 11:00");
		requestData.setElectionEventId(electionEventId);
		requestData.setGracePeriod("5555");
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();
		electionEventCounters.setElectionEvent(electionEvent);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(electionEvent);

		/* Execution */
		final CreateBallotBoxResponse createBallotBoxResponse = classUnderTest.createBallotBox(requestData, languageTag);

		/* Verify */
		assertNotNull(createBallotBoxResponse);
		assertEquals("system.ballotBox.could.not.create", createBallotBoxResponse.getErrors().get(0).getCode());
		assertEquals("BallotBox", createBallotBoxResponse.getErrors().get(0).getResource());
		assertEquals("N/A", createBallotBoxResponse.getErrors().get(0).getField());

		Mockito.verify(mockElectionEventRepository).findOne(electionEventId);
	}

	/**
	 * Test get ballot box by id happy path1.
	 */
	@Test
	public void testGetBallotBoxByIdHappyPath1() {
		/* Preparation */
		final Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1);

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne("1")).thenReturn(prepareBallotBox(false));

		/* Execution */
		final BallotBoxData result = classUnderTest.getBallotBoxById("1");

		assertNotNull(result);
		assertNotNull(result.getBallotBoxes());
		assertEquals(0, result.getErrors().size());
		assertEquals("1", result.getBallotBoxes().get(0).getId());
		assertEquals("Title 1", result.getBallotBoxes().get(0).getTitle());
		assertEquals("Alias1", result.getBallotBoxes().get(0).getAlias());
		assertEquals(Status.NEW, result.getBallotBoxes().get(0).getStatus());
		assertEquals("desc1", result.getBallotBoxes().get(0).getDescription());
	}

	/**
	 * Test get ballot box by id not found.
	 */
	@Test
	public void testGetBallotBoxByIdNotFound() {

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne("1")).thenReturn(null);

		/* Execution */
		final BallotBoxData result = classUnderTest.getBallotBoxById("1");

		assertNotNull(result);
		assertEquals(0, result.getBallotBoxes().size());
		assertEquals("BallotBox", result.getErrors().get(0).getResource());
		assertEquals("id", result.getErrors().get(0).getField());
		assertEquals("system.ballotBox.not.found", result.getErrors().get(0).getCode());

	}

	/**
	 * Test update ballot box happy path test1.
	 */
	@Test
	public void testUpdateBallotBoxHappyPathTest1() {

		/* Preparation */
		final String languageTag = "en-GB";
		final CreateUpdateBallotBoxRequest requestData = new CreateUpdateBallotBoxRequest();
		requestData.setAlias("Alias");
		requestData.setDescription("Description");
		requestData.setTitle("Title1");
		requestData.setDateFrom("11/02/2012 11:00");
		requestData.setDateTo("11/03/2012 11:00");
		requestData.setElectionEventId("1");
		requestData.setTest("true");
		requestData.setGracePeriod("5555");

		final BallotBox ballotBox = prepareBallotBox(false);

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne("1")).thenReturn(ballotBox);

		Mockito.when(mockBallotBoxRepository.save(ballotBox)).thenReturn(ballotBox);

		/* Execution */
		final BallotBoxData result = classUnderTest.updateBallotBoxById(requestData, "1", languageTag);

		assertNotNull(result);
		assertEquals("1", result.getBallotBoxes().get(0).getId());
	}

	/**
	 * Test update ballot box happy path set test false.
	 */
	@Test
	public void testUpdateBallotBoxHappyPathSetTestFalse() {

		/* Preparation */
		final String languageTag = "en-GB";
		final CreateUpdateBallotBoxRequest requestData = new CreateUpdateBallotBoxRequest();
		requestData.setAlias("Alias");
		requestData.setDescription("Description");
		requestData.setTitle("Title1");
		requestData.setDateFrom("11/02/2012 11:00");
		requestData.setDateTo("11/03/2012 11:00");
		requestData.setElectionEventId("1");
		requestData.setTest("false");
		requestData.setGracePeriod("5555");

		final BallotBox ballotBox = prepareBallotBox(false);

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne("1")).thenReturn(ballotBox);

		Mockito.when(mockBallotBoxRepository.save(ballotBox)).thenReturn(ballotBox);

		/* Execution */
		final BallotBoxData result = classUnderTest.updateBallotBoxById(requestData, "1", languageTag);

		assertNotNull(result);
		assertEquals("1", result.getBallotBoxes().get(0).getId());
		assertEquals(false, result.getBallotBoxes().get(0).isTest());
	}

	/**
	 * Test update ballot box happy path set test true.
	 */
	@Test
	public void testUpdateBallotBoxHappyPathSetTestTrue() {

		/* Preparation */
		final String languageTag = "en-GB";
		final CreateUpdateBallotBoxRequest requestData = new CreateUpdateBallotBoxRequest();
		requestData.setAlias("Alias");
		requestData.setDescription("Description");
		requestData.setTitle("Title1");
		requestData.setDateFrom("11/02/2012 11:00");
		requestData.setDateTo("11/03/2012 11:00");
		requestData.setElectionEventId("1");
		requestData.setTest("true");
		requestData.setGracePeriod("5555");

		final BallotBox ballotBox = prepareBallotBox(false);

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne("1")).thenReturn(ballotBox);

		Mockito.when(mockBallotBoxRepository.save(ballotBox)).thenReturn(ballotBox);

		/* Execution */
		final BallotBoxData result = classUnderTest.updateBallotBoxById(requestData, "1", languageTag);

		assertNotNull(result);
		assertEquals("1", result.getBallotBoxes().get(0).getId());
		assertEquals(true, result.getBallotBoxes().get(0).isTest());
	}

	/**
	 * Test update ballot box title field test1.
	 */
	@Test
	public void testUpdateBallotBoxTitleFieldTest1() {

		/* Preparation */
		final String languageTag = "en-GB";
		final CreateUpdateBallotBoxRequest requestData = new CreateUpdateBallotBoxRequest();
		requestData.setAlias("Alias");
		requestData.setDescription("Description");
		requestData.setDateFrom("11/02/2012 11:00");
		requestData.setDateTo("11/03/2012 11:00");
		requestData.setElectionEventId("1");
		requestData.setGracePeriod("5555");

		final BallotBox ballotBox = prepareBallotBox(false);

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne("1")).thenReturn(ballotBox);

		Mockito.when(mockBallotBoxRepository.save(ballotBox)).thenReturn(ballotBox);

		/* Execution */
		final BallotBoxData result = classUnderTest.updateBallotBoxById(requestData, "1", languageTag);

		assertNotNull(result);
		assertEquals("system.ballotBox.could.not.update", result.getErrors().get(0).getCode());
		assertEquals("BallotBox", result.getErrors().get(0).getResource());
		assertEquals("N/A", result.getErrors().get(0).getField());
	}

	/**
	 * Test update ballot box null request test1.
	 */
	@Test
	public void testUpdateBallotBoxNullRequestTest1() {

		/* Preparation */
		final String languageTag = "en-GB";

		final BallotBox ballotBox = prepareBallotBox(false);

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne("1")).thenReturn(ballotBox);

		Mockito.when(mockBallotBoxRepository.save(ballotBox)).thenReturn(ballotBox);

		/* Execution */
		final BallotBoxData result = classUnderTest.updateBallotBoxById(null, "1", languageTag);

		assertNotNull(result);
		assertEquals("entity.not.found", result.getErrors().get(0).getCode());
		assertEquals("BallotBox", result.getErrors().get(0).getResource());
		assertEquals("N/A", result.getErrors().get(0).getField());
	}

	/**
	 * Test update ballot box locked.
	 */
	@Test
	public void testUpdateBallotBoxLocked() {

		/* Preparation */
		final String languageTag = "en-GB";
		final CreateUpdateBallotBoxRequest requestData = new CreateUpdateBallotBoxRequest();
		requestData.setAlias("Alias");
		requestData.setDescription("Description");
		requestData.setDateFrom("11/02/2012 11:00");
		requestData.setDateTo("11/03/2012 11:00");
		requestData.setElectionEventId("1");
		requestData.setGracePeriod("5555");

		final BallotBox ballotBox = prepareBallotBox(true);

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne("1")).thenReturn(ballotBox);

		Mockito.when(mockBallotBoxRepository.save(ballotBox)).thenReturn(ballotBox);

		/* Execution */
		final BallotBoxData result = classUnderTest.updateBallotBoxById(requestData, "1", languageTag);

		assertNotNull(result);
		assertEquals("ballotBox.could.not.update", result.getErrors().get(0).getCode());
		assertEquals("BallotBox", result.getErrors().get(0).getResource());
		assertEquals("N/A", result.getErrors().get(0).getField());
	}

	/**
	 * Prepare ballot box.
	 *
	 * @param locked the locked
	 * @return the ballot box
	 */
	private BallotBox prepareBallotBox(final boolean locked) {
		final Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1);

		electionEvent.setId("1");
		electionEvent.setAlias("Alias1");
		electionEvent.setStatus(Status.NEW);
		electionEvent.setDescription("desc1");
		electionEvent.setCreated(date.getTime());
		electionEvent.setLastModified(date.getTime());
		electionEvent.setTitle("Title 1");
		electionEvent.setGracePeriod(5555);

		final BallotBox b1 = new BallotBox();
		b1.setId("1");
		b1.setAlias("Alias1");
		b1.setDescription("desc1");
		b1.setLastModified(date.getTime());
		b1.setTitle("Title 1");
		b1.setGracePeriod(4444);
		b1.setElectionEvent(electionEvent);
		if (locked) {
			b1.setStatus(Status.LOCKED);
		} else {
			b1.setStatus(Status.NEW);
		}

		return b1;
	}

	@Test
	public void testRefreshBallotBoxExpired() {
		final String electionEventId = "1";
		final ElectionEvent ee = new ElectionEvent();
		ee.setId("1");
		ee.setTitle("test");

		final BallotBox expiredBallotBox = new BallotBox();
		expiredBallotBox.setDateTo(Date.from(Instant.now().minusMillis(1)));
		expiredBallotBox.setStatus(Status.LOCKED);

		final BallotBox notExpiredBallotBox = new BallotBox();
		notExpiredBallotBox.setDateTo(Date.from(Instant.now().plusMillis(2592000000l))); // expires in
		// one month
		// from now
		notExpiredBallotBox.setStatus(Status.LOCKED);

		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(ee);

		Mockito.when(mockBallotBoxRepository.findByElectionEventStatus(electionEventId, Status.LOCKED))
				.thenReturn(Arrays.asList(expiredBallotBox, notExpiredBallotBox));

		// Execution
		classUnderTest.getBallotBoxes(electionEventId, null, null, 0, 10, new String[] { "title" }, new String[] { "ASC" });

		// Verifcation
		Mockito.verify(mockBallotBoxRepository, VerificationModeFactory.times(0)).save(notExpiredBallotBox);
		Mockito.verify(mockBallotBoxRepository, VerificationModeFactory.times(1)).save(expiredBallotBox);

		assertEquals(Status.CLOSED, expiredBallotBox.getStatus());
		assertEquals(Status.LOCKED, notExpiredBallotBox.getStatus());
	}

	@Test
	public void testRefreshBallotBoxExpiredDifferentTimeZones() {
		final String electionEventId = "1";
		final ElectionEvent ee = new ElectionEvent();
		ee.setId("1");
		ee.setTitle("test");

		final BallotBox expiredBallotBox = new BallotBox();
		expiredBallotBox.setDateTo(Date.from(Instant.now()));
		expiredBallotBox.setStatus(Status.LOCKED);
		expiredBallotBox.setTimeZone("+2"); // expired two hours ago

		final BallotBox notExpiredBallotBox = new BallotBox();
		notExpiredBallotBox.setDateTo(Date.from(Instant.now()));
		notExpiredBallotBox.setStatus(Status.LOCKED);
		notExpiredBallotBox.setTimeZone("-2"); // expires in two hours from now

		Mockito.when(mockElectionEventRepository.findOne(electionEventId)).thenReturn(ee);

		Mockito.when(mockBallotBoxRepository.findByElectionEventStatus(electionEventId, Status.LOCKED))
				.thenReturn(Arrays.asList(expiredBallotBox, notExpiredBallotBox));

		// Execution
		classUnderTest.getBallotBoxes(electionEventId, null, null, 0, 10, new String[] { "title" }, new String[] { "ASC" });

		// Verifcation
		Mockito.verify(mockBallotBoxRepository, VerificationModeFactory.times(0)).save(notExpiredBallotBox);
		Mockito.verify(mockBallotBoxRepository, VerificationModeFactory.times(1)).save(expiredBallotBox);

		assertEquals(Status.CLOSED, expiredBallotBox.getStatus());
		assertEquals(Status.LOCKED, notExpiredBallotBox.getStatus());
	}

	/**
	 * Prepare ballot boxes.
	 */
	private void prepareBallotBoxes() {
		final Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1);

		electionEvent.setId("1");
		electionEvent.setAlias("Alias1");
		electionEvent.setStatus(Status.NEW);
		electionEvent.setDescription("dec1");
		electionEvent.setCreated(date.getTime());
		electionEvent.setLastModified(date.getTime());
		electionEvent.setTitle("Title 1");
		electionEvent.setGracePeriod(5555);
		final BallotBox bb1 = new BallotBox();
		bb1.setId("1");
		bb1.setAlias("Alias1");
		bb1.setDescription("desc1");
		bb1.setLastModified(date.getTime());
		bb1.setTitle("Title 1");
		bb1.setElectionEvent(electionEvent);
		bb1.setStatus(Status.NEW);

		final BallotBox bb2 = new BallotBox();
		bb2.setId("2");
		bb2.setAlias("Alias2");
		bb2.setDescription("dec2");
		bb2.setLastModified(date.getTime());
		bb2.setTitle("Title 2");
		bb2.setElectionEvent(electionEvent);
		bb2.setStatus(Status.NEW);
		bb2.setGracePeriod(4444);

		ballotBoxes.add(bb1);
		ballotBoxes.add(bb2);
	}
}
