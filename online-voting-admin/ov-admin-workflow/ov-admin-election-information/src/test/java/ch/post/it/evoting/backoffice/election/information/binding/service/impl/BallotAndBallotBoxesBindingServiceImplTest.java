/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.binding.service.impl;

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
import java.util.Set;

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

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxPage;
import ch.post.it.evoting.backoffice.election.information.binding.service.exception.BallotBoxesBallotsBindingException;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotBoxRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotRepository;

/**
 * The Class BallotToBallotBoxesBindingServiceImplTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(BallotAndBallotBoxesBindingServiceImpl.class)
public class BallotAndBallotBoxesBindingServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final BallotAndBallotBoxesBindingServiceImpl classUnderTest = new BallotAndBallotBoxesBindingServiceImpl();
	/**
	 * The ballot boxes.
	 */
	private final List<BallotBox> ballotBoxes = new ArrayList<BallotBox>();
	/**
	 * The ballot.
	 */
	private final Ballot ballot = new Ballot();
	/**
	 * The mock ballot repository.
	 */
	@Mock
	private BallotRepository mockBallotRepository;
	/**
	 * The mock ballot box repository.
	 */
	@Mock
	private BallotBoxRepository mockBallotBoxRepository;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
		prepareBallot();
		prepareBallotBoxes();
	}

	/**
	 * Test get not bound ballot boxes for ballot happy path.
	 */
	@SuppressWarnings("unchecked")
	@Test
	public void testGetNotBoundBallotBoxesForBallotHappyPath() {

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
		Page<BallotBox> page = new PageImpl<BallotBox>(ballotBoxes, pageRequest, 2);

		String electionEventId = ballot.getElectionEvent().getId();
		String ballotId = ballot.getId();
		List<String> excludedBallotBoxIds = new ArrayList<String>();

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne("1")).thenReturn(ballot);

		Mockito.when(mockBallotBoxRepository.findNotBoundToBallotBallotBoxes(electionEventId, ballotId, pageRequest)).thenReturn(page);

		/* Execution */
		BallotBoxPage result = classUnderTest
				.getNotBoundBallotBoxesForBallot(ballotId, excludedBallotBoxIds, pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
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
	 * Test get not bound ballot boxes for ballot null ballot.
	 */
	@Test
	public void testGetNotBoundBallotBoxesForBallotNullBallot() {

		/* Preparation */
		int pageNumber = 0;
		int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		Sort sort = new Sort(new Order(Direction.ASC, orderFieldNames[0]).ignoreCase());
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize, sort);
		Page<BallotBox> page = new PageImpl<BallotBox>(ballotBoxes, pageRequest, 2);

		String electionEventId = ballot.getElectionEvent().getId();
		String ballotId = ballot.getId();
		List<String> excludedBallotBoxIds = new ArrayList<String>();

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne("1")).thenReturn(null);

		Mockito.when(mockBallotBoxRepository.findNotBoundToBallotBallotBoxes(electionEventId, ballotId, excludedBallotBoxIds, pageRequest))
				.thenReturn(page);

		/* Execution */
		BallotBoxPage result = classUnderTest
				.getNotBoundBallotBoxesForBallot(ballotId, excludedBallotBoxIds, pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getBallotBoxes().size());
	}

	/**
	 * Test get not bound ballot boxes for ballot null election event.
	 */
	@Test
	public void testGetNotBoundBallotBoxesForBallotNullElectionEvent() {

		/* Preparation */
		int pageNumber = 0;
		int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		String ballotId = ballot.getId();
		List<String> excludedBallotBoxIds = new ArrayList<String>();

		Ballot ballotWithNoElectionEvent = new Ballot();
		ballotWithNoElectionEvent.setId("1");

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne("1")).thenReturn(ballotWithNoElectionEvent);

		/* Execution */
		BallotBoxPage result = classUnderTest
				.getNotBoundBallotBoxesForBallot(ballotId, excludedBallotBoxIds, pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getBallotBoxes().size());
	}

	/**
	 * Test get not bound ballot boxes for ballot null page.
	 */
	@Test
	public void testGetNotBoundBallotBoxesForBallotNullPage() {

		/* Preparation */
		int pageNumber = 0;
		int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		Sort sort = new Sort(new Order(Direction.ASC, orderFieldNames[0]).ignoreCase());
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize, sort);

		String electionEventId = ballot.getElectionEvent().getId();
		String ballotId = ballot.getId();
		List<String> excludedBallotBoxIds = new ArrayList<String>();

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne("1")).thenReturn(ballot);

		Mockito.when(mockBallotBoxRepository.findNotBoundToBallotBallotBoxes(electionEventId, ballotId, excludedBallotBoxIds, pageRequest))
				.thenReturn(null);

		/* Execution */
		BallotBoxPage result = classUnderTest
				.getNotBoundBallotBoxesForBallot(ballotId, excludedBallotBoxIds, pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getBallotBoxes().size());
	}

	/**
	 * Test bind ballot boxes already bound to the same ballot.
	 */
	@Test
	public void testBindBallotBoxesAlreadyBoundToTheSameBallot() {

		/* Preparation */
		String ballotId = "1";
		Ballot ballot = new Ballot();
		ballot.setId(ballotId);

		ElectionEvent ee = new ElectionEvent();
		ee.setId("1");

		Date now = Calendar.getInstance().getTime();

		BallotBox ballotBox1 = new BallotBox();
		ballotBox1.setId("1");
		ballotBox1.setElectionEvent(ee);
		ballotBox1.setCreated(now);
		ballotBox1.setLastModified(now);
		ballotBox1.setDateFrom(now);
		ballotBox1.setDateTo(now);
		ballotBox1.setBallot(ballot);
		ballotBox1.setTest(false);

		BallotBox ballotBox2 = new BallotBox();
		ballotBox2.setId("2");
		ballotBox2.setElectionEvent(ee);
		ballotBox2.setCreated(now);
		ballotBox2.setLastModified(now);
		ballotBox2.setDateFrom(now);
		ballotBox2.setDateTo(now);
		ballotBox2.setBallot(ballot);
		ballotBox2.setTest(false);

		List<String> ballotBoxIds = new ArrayList<String>();
		ballotBoxIds.add("1");
		ballotBoxIds.add("2");

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne(ballotId)).thenReturn(ballot);

		Mockito.when(mockBallotBoxRepository.findOne(Mockito.anyString())).thenReturn(ballotBox1).thenReturn(ballotBox2);

		/* Execution */
		Set<BallotBox> results = classUnderTest.bindBallotBoxesToBallot(ballotId, ballotBoxIds);

		/* Verification */
		assertNotNull(results);
		assertEquals(2, results.size());

		for (BallotBox bb : results) {
			if (bb.getId().equals("1")) {
				assertEquals(ee, bb.getElectionEvent());
				assertEquals(now, ballotBox1.getCreated());
				assertEquals(now, ballotBox1.getLastModified());
				assertEquals(now, ballotBox1.getDateFrom());
				assertEquals(now, ballotBox1.getDateTo());
				assertEquals(ballot, ballotBox1.getBallot());
				assertEquals(false, ballotBox1.isTest());
			}

			if (bb.getId().equals("2")) {
				assertEquals(ee, bb.getElectionEvent());
				assertEquals(now, ballotBox1.getCreated());
				assertEquals(now, ballotBox1.getLastModified());
				assertEquals(now, ballotBox1.getDateFrom());
				assertEquals(now, ballotBox1.getDateTo());
				assertEquals(ballot, ballotBox1.getBallot());
				assertEquals(false, ballotBox1.isTest());
			}
		}
	}

	/**
	 * Test bind ballot boxes already bound to other ballot.
	 */
	@Test
	public void testBindBallotBoxesAlreadyBoundToOtherBallot() {

		/* Preparation */
		String ballotId = "1";
		Ballot ballot = new Ballot();
		ballot.setId(ballotId);

		Ballot otherBallot = new Ballot();
		otherBallot.setId(ballotId);

		ElectionEvent ee = new ElectionEvent();
		ee.setId("1");

		Date now = Calendar.getInstance().getTime();

		BallotBox ballotBox1 = new BallotBox();
		ballotBox1.setId("1");
		ballotBox1.setElectionEvent(ee);
		ballotBox1.setCreated(now);
		ballotBox1.setLastModified(now);
		ballotBox1.setDateFrom(now);
		ballotBox1.setDateTo(now);
		ballotBox1.setBallot(otherBallot);

		BallotBox ballotBox2 = new BallotBox();
		ballotBox2.setId("2");
		ballotBox2.setElectionEvent(ee);
		ballotBox2.setCreated(now);
		ballotBox2.setLastModified(now);
		ballotBox2.setDateFrom(now);
		ballotBox2.setDateTo(now);
		ballotBox2.setBallot(otherBallot);

		List<String> ballotBoxIds = new ArrayList<String>();
		ballotBoxIds.add("1");
		ballotBoxIds.add("2");

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne(ballotId)).thenReturn(ballot);

		Mockito.when(mockBallotBoxRepository.findOne(Mockito.anyString())).thenReturn(ballotBox1).thenReturn(ballotBox2);

		/* Execution */
		Set<BallotBox> results = classUnderTest.bindBallotBoxesToBallot(ballotId, ballotBoxIds);

		/* Verification */
		assertNotNull(results);
		assertEquals(2, results.size());

		Mockito.verify(mockBallotRepository, Mockito.times(1)).findOne(ballotId);

		Mockito.verify(mockBallotBoxRepository, Mockito.times(2)).findOne(Mockito.anyString());

		for (BallotBox bb : results) {
			if (bb.getId().equals("1")) {
				assertEquals(ee, bb.getElectionEvent());
				assertEquals(now, ballotBox1.getCreated());
				assertEquals(now, ballotBox1.getLastModified());
				assertEquals(now, ballotBox1.getDateFrom());
				assertEquals(now, ballotBox1.getDateTo());
				assertEquals(ballot, ballotBox1.getBallot());
				assertEquals(false, ballotBox1.isTest());
			}

			if (bb.getId().equals("2")) {
				assertEquals(ee, bb.getElectionEvent());
				assertEquals(now, ballotBox1.getCreated());
				assertEquals(now, ballotBox1.getLastModified());
				assertEquals(now, ballotBox1.getDateFrom());
				assertEquals(now, ballotBox1.getDateTo());
				assertEquals(ballot, ballotBox1.getBallot());
				assertEquals(false, ballotBox1.isTest());
			}
		}
	}

	/**
	 * Test bind unbound ballot boxes to ballot.
	 */
	@Test
	public void testBindUnboundBallotBoxesToBallot() {

		/* Preparation */
		String ballotId = "1";

		ElectionEvent ee = new ElectionEvent();
		ee.setId("1");

		Date now = Calendar.getInstance().getTime();

		BallotBox ballotBox1 = new BallotBox();
		ballotBox1.setId("1");
		ballotBox1.setElectionEvent(ee);
		ballotBox1.setCreated(now);
		ballotBox1.setLastModified(now);
		ballotBox1.setDateFrom(now);
		ballotBox1.setDateTo(now);
		ballotBox1.setBallot(ballot);

		BallotBox ballotBox2 = new BallotBox();
		ballotBox2.setId("2");
		ballotBox2.setElectionEvent(ee);
		ballotBox2.setCreated(now);
		ballotBox2.setLastModified(now);
		ballotBox2.setDateFrom(now);
		ballotBox2.setDateTo(now);
		ballotBox2.setBallot(ballot);

		List<String> ballotBoxIds = new ArrayList<String>();
		ballotBoxIds.add("1");
		ballotBoxIds.add("2");

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne(ballotId)).thenReturn(ballot);

		Mockito.when(mockBallotBoxRepository.findOne(Mockito.anyString())).thenReturn(ballotBox1).thenReturn(ballotBox2);

		/* Execution */
		Set<BallotBox> results = classUnderTest.bindBallotBoxesToBallot(ballotId, ballotBoxIds);

		/* Verification */
		assertNotNull(results);
		assertEquals(2, results.size());

		Mockito.verify(mockBallotRepository, Mockito.times(1)).findOne(ballotId);

		Mockito.verify(mockBallotBoxRepository, Mockito.times(2)).findOne(Mockito.anyString());

		for (BallotBox bb : results) {
			if (bb.getId().equals("1")) {
				assertEquals(ee, bb.getElectionEvent());
				assertEquals(now, ballotBox1.getCreated());
				assertEquals(now, ballotBox1.getLastModified());
				assertEquals(now, ballotBox1.getDateFrom());
				assertEquals(now, ballotBox1.getDateTo());
				assertEquals(ballot, ballotBox1.getBallot());
				assertEquals(false, ballotBox1.isTest());
			}

			if (bb.getId().equals("2")) {
				assertEquals(ee, bb.getElectionEvent());
				assertEquals(now, ballotBox1.getCreated());
				assertEquals(now, ballotBox1.getLastModified());
				assertEquals(now, ballotBox1.getDateFrom());
				assertEquals(now, ballotBox1.getDateTo());
				assertEquals(ballot, ballotBox1.getBallot());
				assertEquals(false, ballotBox1.isTest());
			}
		}
	}

	/**
	 * Test bind ballot ballot boxes ballot not found.
	 */
	@Test(expected = BallotBoxesBallotsBindingException.class)
	public void testBindBallotBoxesToBallotBallotNotFound() {

		/* Preparation */
		String ballotId = "1";

		List<String> ballotBoxIds = new ArrayList<String>();
		ballotBoxIds.add("1");
		ballotBoxIds.add("2");

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne(ballotId)).thenReturn(null);

		/* Execution */
		classUnderTest.bindBallotBoxesToBallot(ballotId, ballotBoxIds);

		/* Verification */
		Mockito.verify(mockBallotRepository, Mockito.times(1)).findOne(null);

	}

	/**
	 * Test bind ballot ballot boxes not found.
	 */
	@Test(expected = BallotBoxesBallotsBindingException.class)
	public void testBindBallotBoxesToBallotNotFound() {

		/* Preparation */
		String ballotId = "1";
		Ballot ballot = new Ballot();
		ballot.setId(ballotId);

		List<String> ballotBoxIds = new ArrayList<String>();
		ballotBoxIds.add("1");
		ballotBoxIds.add("2");

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne(ballotId)).thenReturn(ballot);

		Mockito.when(mockBallotBoxRepository.findOne(Mockito.anyString())).thenReturn(null);

		/* Execution */
		classUnderTest.bindBallotBoxesToBallot(ballotId, ballotBoxIds);

		/* Verification */
		Mockito.verify(mockBallotRepository, Mockito.times(1)).findOne(ballotId);

		Mockito.verify(mockBallotBoxRepository, Mockito.times(2)).findOne(Mockito.anyString());
	}

	/**
	 * Test unbind ballot ballot boxes happy path.
	 */
	@Test
	public void testUnbindBallotBoxesFromBallotHappyPath() {

		/* Preparation */
		BallotBox ballotBox = new BallotBox();
		ballotBox.setId("2");

		String ballotId = "1";
		Ballot ballot = new Ballot();
		ballot.setId("1");
		ballot.getBallotBoxes().add(ballotBox);

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne(ballotId)).thenReturn(ballot);

		Mockito.when(mockBallotRepository.saveAndFlush(ballot)).thenReturn(ballot);

		/* Execution */
		classUnderTest.unbindBallotBoxesFromBallot(ballotId);

		/* Verification */
		Mockito.verify(mockBallotRepository).findOne(ballotId);

		Mockito.verify(mockBallotRepository).saveAndFlush(ballot);
	}

	/**
	 * Test unbind ballot ballot boxes null ballot.
	 */
	@Test(expected = BallotBoxesBallotsBindingException.class)
	public void testUnbindBallotBoxesFromBallotNullBallot() {

		/* Preparation */
		BallotBox ballotBox = new BallotBox();
		ballotBox.setId("2");

		String ballotId = "1";
		Ballot ballot = new Ballot();
		ballot.setId("1");
		ballot.getBallotBoxes().add(ballotBox);

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne(ballotId)).thenReturn(null);

		Mockito.when(mockBallotRepository.saveAndFlush(ballot)).thenReturn(ballot);

		/* Execution */
		classUnderTest.unbindBallotBoxesFromBallot(ballotId);

		/* Verification */
		Mockito.verify(mockBallotRepository).findOne(ballotId);
	}

	/**
	 * Test unbind ballot ballot boxes empty ballot boxes.
	 */
	@Test
	public void testUnbindBallotBoxesFromBallotEmptyBallotBoxes() {

		/* Preparation */
		String ballotId = "1";
		Ballot ballot = new Ballot();
		ballot.setId("1");

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne(ballotId)).thenReturn(ballot);

		/* Execution */
		classUnderTest.unbindBallotBoxesFromBallot(ballotId);

		/* Verification */
		Mockito.verify(mockBallotRepository).findOne(ballotId);
	}

	/**
	 * Test bind ballot to ballot box happy path1.
	 */
	@Test
	public void testBindBallotToBallotBoxHappyPath1() {

		/* Preparation */
		String ballotId = "bID";
		Ballot ballot = new Ballot();
		ballot.setId(ballotId);

		String ballotBoxId = "bbID";
		BallotBox ballotBox = new BallotBox();
		ballotBox.setId(ballotBoxId);

		/* Expectations */
		Mockito.when(mockBallotRepository.findOne(ballotId)).thenReturn(ballot);

		/* Execution */
		classUnderTest.bindBallotToBallotBox(ballotBox, ballotId);

		/* Verification */
		Mockito.verify(mockBallotRepository).findOne(ballotId);
	}

	/**
	 * Prepare ballot.
	 *
	 * @return the ballot
	 */
	private Ballot prepareBallot() {

		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("eeID");
		electionEvent.setTitle("eeTitle");

		ballot.setId("1");
		ballot.setElectionEvent(electionEvent);

		return ballot;
	}

	/**
	 * Prepare ballot boxes.
	 */
	private void prepareBallotBoxes() {
		Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1);

		BallotBox bb1 = new BallotBox();
		bb1.setId("1");

		BallotBox bb2 = new BallotBox();
		bb2.setId("2");

		ballotBoxes.add(bb1);
		ballotBoxes.add(bb2);
	}
}
