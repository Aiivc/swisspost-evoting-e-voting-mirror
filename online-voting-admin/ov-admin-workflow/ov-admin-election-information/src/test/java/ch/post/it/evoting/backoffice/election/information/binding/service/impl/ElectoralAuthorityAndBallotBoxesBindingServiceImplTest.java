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
import ch.post.it.evoting.backoffice.election.information.binding.service.exception.BallotBoxesElectoralAuthoritiesBindingException;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotBoxRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectoralAuthorityRepository;

/**
 * The Class ElectoralAuthorityAndBallotBoxesBindingServiceImplTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(ElectoralAuthorityAndBallotBoxesBindingServiceImpl.class)
public class ElectoralAuthorityAndBallotBoxesBindingServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ElectoralAuthorityAndBallotBoxesBindingServiceImpl classUnderTest = new ElectoralAuthorityAndBallotBoxesBindingServiceImpl();
	/**
	 * The ballot boxes.
	 */
	private final List<BallotBox> ballotBoxes = new ArrayList<BallotBox>();
	/**
	 * The electoral authority.
	 */
	private final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
	/**
	 * The mock electoral authority repository.
	 */
	@Mock
	private ElectoralAuthorityRepository mockElectoralAuthorityRepository;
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
		prepareElectoralAuthority();
		prepareBallotBoxes();
	}

	/**
	 * Test get not bound ballot boxes for electoral authority happy path.
	 */
	@SuppressWarnings("unchecked")
	@Test
	public void testGetNotBoundBallotBoxesForElectoralAuthorityHappyPath() {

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

		final String electionEventId = electoralAuthority.getElectionEvent().getId();
		final String electoralAuthorityId = electoralAuthority.getId();
		final List<String> excludedBallotBoxIds = new ArrayList<String>();

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findOne("1")).thenReturn(electoralAuthority);

		Mockito.when(mockBallotBoxRepository.findNotBoundToElectoralAuthorityBallotBoxes(electionEventId, electoralAuthorityId, pageRequest))
				.thenReturn(page);

		/* Execution */
		final BallotBoxPage result = classUnderTest
				.getNotBoundBallotBoxesForElectoralAuthority(electoralAuthorityId, excludedBallotBoxIds, pageNumber, pageSize, orderFieldNames,
						orderDirections);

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
	 * Test get not bound ballot boxes for electoral authority null electoral authority.
	 */
	@Test
	public void testGetNotBoundBallotBoxesForElectoralAuthorityNullElectoralAuthority() {

		/* Preparation */
		final int pageNumber = 0;
		final int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		final Sort sort = new Sort(new Order(Direction.ASC, orderFieldNames[0]).ignoreCase());
		final PageRequest pageRequest = new PageRequest(pageNumber, pageSize, sort);
		final Page<BallotBox> page = new PageImpl<BallotBox>(ballotBoxes, pageRequest, 2);

		final String electionEventId = electoralAuthority.getElectionEvent().getId();
		final String electoralAuthorityId = electoralAuthority.getId();
		final List<String> excludedBallotBoxIds = new ArrayList<String>();

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findOne("1")).thenReturn(null);

		Mockito.when(mockBallotBoxRepository
						.findNotBoundToElectoralAuthorityBallotBoxes(electionEventId, electoralAuthorityId, excludedBallotBoxIds, pageRequest))
				.thenReturn(page);

		/* Execution */
		final BallotBoxPage result = classUnderTest
				.getNotBoundBallotBoxesForElectoralAuthority(electoralAuthorityId, excludedBallotBoxIds, pageNumber, pageSize, orderFieldNames,
						orderDirections);

		/* Verify */
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getBallotBoxes().size());
	}

	/**
	 * Test get not bound ballot boxes for electoral authority null election event.
	 */
	@Test
	public void testGetNotBoundBallotBoxesForElectoralAuthorityNullElectionEvent() {

		/* Preparation */
		final int pageNumber = 0;
		final int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		final String electoralAuthorityId = electoralAuthority.getId();
		final List<String> excludedBallotBoxIds = new ArrayList<String>();

		final ElectoralAuthority electoralAuthorityWithNoElectionEvent = new ElectoralAuthority();
		electoralAuthorityWithNoElectionEvent.setId("1");

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findOne("1")).thenReturn(electoralAuthorityWithNoElectionEvent);

		/* Execution */
		final BallotBoxPage result = classUnderTest
				.getNotBoundBallotBoxesForElectoralAuthority(electoralAuthorityId, excludedBallotBoxIds, pageNumber, pageSize, orderFieldNames,
						orderDirections);

		/* Verify */
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getBallotBoxes().size());
	}

	/**
	 * Test get not bound ballot boxes for electoral authority null page.
	 */
	@Test
	public void testGetNotBoundBallotBoxesForElectoralAuthorityNullPage() {

		/* Preparation */
		final int pageNumber = 0;
		final int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		final Sort sort = new Sort(new Order(Direction.ASC, orderFieldNames[0]).ignoreCase());
		final PageRequest pageRequest = new PageRequest(pageNumber, pageSize, sort);

		final String electionEventId = electoralAuthority.getElectionEvent().getId();
		final String electoralAuthorityId = electoralAuthority.getId();
		final List<String> excludedBallotBoxIds = new ArrayList<String>();

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findOne("1")).thenReturn(electoralAuthority);

		Mockito.when(mockBallotBoxRepository
						.findNotBoundToElectoralAuthorityBallotBoxes(electionEventId, electoralAuthorityId, excludedBallotBoxIds, pageRequest))
				.thenReturn(null);

		/* Execution */
		final BallotBoxPage result = classUnderTest
				.getNotBoundBallotBoxesForElectoralAuthority(electoralAuthorityId, excludedBallotBoxIds, pageNumber, pageSize, orderFieldNames,
						orderDirections);

		/* Verify */
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getBallotBoxes().size());
	}

	/**
	 * Test bind ballot boxes already bound to the same electoral authority.
	 */
	@Test
	public void testBindBallotBoxesAlreadyBoundToTheSameElectoralAuthority() {

		/* Preparation */
		final String electoralAuthorityId = "1";
		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		electoralAuthority.setId(electoralAuthorityId);

		final ElectionEvent ee = new ElectionEvent();
		ee.setId("1");

		final Date now = Calendar.getInstance().getTime();

		final BallotBox ballotBox1 = new BallotBox();
		ballotBox1.setId("1");
		ballotBox1.setElectionEvent(ee);
		ballotBox1.setCreated(now);
		ballotBox1.setLastModified(now);
		ballotBox1.setDateFrom(now);
		ballotBox1.setDateTo(now);
		ballotBox1.setElectoralAuthority(electoralAuthority);

		final BallotBox ballotBox2 = new BallotBox();
		ballotBox2.setId("2");
		ballotBox2.setElectionEvent(ee);
		ballotBox2.setCreated(now);
		ballotBox2.setLastModified(now);
		ballotBox2.setDateFrom(now);
		ballotBox2.setDateTo(now);
		ballotBox2.setElectoralAuthority(electoralAuthority);

		final List<String> ballotBoxIds = new ArrayList<String>();
		ballotBoxIds.add("1");
		ballotBoxIds.add("2");

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findOne(electoralAuthorityId)).thenReturn(electoralAuthority);

		Mockito.when(mockBallotBoxRepository.findOne(Mockito.anyString())).thenReturn(ballotBox1).thenReturn(ballotBox2);

		/* Execution */
		final Set<BallotBox> results = classUnderTest.bindBallotBoxesToElectoralAuthority(electoralAuthorityId, ballotBoxIds);

		/* Verification */
		assertNotNull(results);
		assertEquals(2, results.size());

		Mockito.verify(mockElectoralAuthorityRepository, Mockito.times(1)).findOne(electoralAuthorityId);

		Mockito.verify(mockBallotBoxRepository, Mockito.times(2)).findOne(Mockito.anyString());

		for (final BallotBox bb : results) {
			if (bb.getId().equals("1")) {
				assertEquals(ee, bb.getElectionEvent());
				assertEquals(now, ballotBox1.getCreated());
				assertEquals(now, ballotBox1.getLastModified());
				assertEquals(now, ballotBox1.getDateFrom());
				assertEquals(now, ballotBox1.getDateTo());
				assertEquals(electoralAuthority, ballotBox1.getElectoralAuthority());
				assertEquals(false, ballotBox1.isTest());
			}

			if (bb.getId().equals("2")) {
				assertEquals(ee, bb.getElectionEvent());
				assertEquals(now, ballotBox1.getCreated());
				assertEquals(now, ballotBox1.getLastModified());
				assertEquals(now, ballotBox1.getDateFrom());
				assertEquals(now, ballotBox1.getDateTo());
				assertEquals(electoralAuthority, ballotBox1.getElectoralAuthority());
				assertEquals(false, ballotBox1.isTest());
			}
		}
	}

	/**
	 * Test bind ballot boxes already bound to other electoral authority.
	 */
	@Test
	public void testBindBallotBoxesAlreadyBoundToOtherElectoralAuthority() {

		/* Preparation */
		final String electoralAuthorityId = "1";
		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		electoralAuthority.setId(electoralAuthorityId);

		final ElectoralAuthority otherElectoralAuthority = new ElectoralAuthority();
		otherElectoralAuthority.setId("100");

		final ElectionEvent ee = new ElectionEvent();
		ee.setId("1");

		final Date now = Calendar.getInstance().getTime();

		final BallotBox ballotBox1 = new BallotBox();
		ballotBox1.setId("1");
		ballotBox1.setElectionEvent(ee);
		ballotBox1.setCreated(now);
		ballotBox1.setLastModified(now);
		ballotBox1.setDateFrom(now);
		ballotBox1.setDateTo(now);
		ballotBox1.setElectoralAuthority(otherElectoralAuthority);

		final BallotBox ballotBox2 = new BallotBox();
		ballotBox2.setId("2");
		ballotBox2.setElectionEvent(ee);
		ballotBox2.setCreated(now);
		ballotBox2.setLastModified(now);
		ballotBox2.setDateFrom(now);
		ballotBox2.setDateTo(now);
		ballotBox2.setElectoralAuthority(otherElectoralAuthority);

		final List<String> ballotBoxIds = new ArrayList<String>();
		ballotBoxIds.add("1");
		ballotBoxIds.add("2");

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findOne(electoralAuthorityId)).thenReturn(electoralAuthority);

		Mockito.when(mockBallotBoxRepository.findOne(Mockito.anyString())).thenReturn(ballotBox1).thenReturn(ballotBox2);

		/* Execution */
		final Set<BallotBox> results = classUnderTest.bindBallotBoxesToElectoralAuthority(electoralAuthorityId, ballotBoxIds);

		/* Verification */

		Mockito.verify(mockElectoralAuthorityRepository, Mockito.times(1)).findOne(electoralAuthorityId);

		Mockito.verify(mockBallotBoxRepository, Mockito.times(2)).findOne(Mockito.anyString());

		assertNotNull(results);
		assertEquals(2, results.size());

		for (final BallotBox bb : results) {
			if (bb.getId().equals("1")) {
				assertEquals(ee, bb.getElectionEvent());
				assertEquals(now, ballotBox1.getCreated());
				assertEquals(now, ballotBox1.getLastModified());
				assertEquals(now, ballotBox1.getDateFrom());
				assertEquals(now, ballotBox1.getDateTo());
				assertEquals(electoralAuthority, ballotBox1.getElectoralAuthority());
				assertEquals(false, ballotBox1.isTest());
			}

			if (bb.getId().equals("2")) {
				assertEquals(ee, bb.getElectionEvent());
				assertEquals(now, ballotBox1.getCreated());
				assertEquals(now, ballotBox1.getLastModified());
				assertEquals(now, ballotBox1.getDateFrom());
				assertEquals(now, ballotBox1.getDateTo());
				assertEquals(electoralAuthority, ballotBox1.getElectoralAuthority());
				assertEquals(false, ballotBox1.isTest());
			}
		}
	}

	/**
	 * Test bind unbound ballot boxes to electoral authority.
	 */
	@Test
	public void testBindUnboundBallotBoxesToElectoralAuthority() {

		/* Preparation */
		final String electoralAuthorityId = "1";

		final ElectionEvent ee = new ElectionEvent();
		ee.setId("1");

		final Date now = Calendar.getInstance().getTime();

		final BallotBox ballotBox1 = new BallotBox();
		ballotBox1.setId("1");
		ballotBox1.setElectionEvent(ee);
		ballotBox1.setCreated(now);
		ballotBox1.setLastModified(now);
		ballotBox1.setDateFrom(now);
		ballotBox1.setDateTo(now);

		final BallotBox ballotBox2 = new BallotBox();
		ballotBox2.setId("2");
		ballotBox2.setElectionEvent(ee);
		ballotBox2.setCreated(now);
		ballotBox2.setLastModified(now);
		ballotBox2.setDateFrom(now);
		ballotBox2.setDateTo(now);

		final List<String> ballotBoxIds = new ArrayList<String>();
		ballotBoxIds.add("1");
		ballotBoxIds.add("2");

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findOne(electoralAuthorityId)).thenReturn(electoralAuthority);

		Mockito.when(mockBallotBoxRepository.findOne(Mockito.anyString())).thenReturn(ballotBox1).thenReturn(ballotBox2);

		/* Execution */
		final Set<BallotBox> results = classUnderTest.bindBallotBoxesToElectoralAuthority(electoralAuthorityId, ballotBoxIds);

		/* Verification */

		Mockito.verify(mockElectoralAuthorityRepository, Mockito.times(1)).findOne(electoralAuthorityId);

		Mockito.verify(mockBallotBoxRepository, Mockito.times(2)).findOne(Mockito.anyString());

		assertNotNull(results);
		assertEquals(2, results.size());

		for (final BallotBox bb : results) {
			if (bb.getId().equals("1")) {
				assertEquals(ee, bb.getElectionEvent());
				assertEquals(now, ballotBox1.getCreated());
				assertEquals(now, ballotBox1.getLastModified());
				assertEquals(now, ballotBox1.getDateFrom());
				assertEquals(now, ballotBox1.getDateTo());
				assertEquals(electoralAuthority, ballotBox1.getElectoralAuthority());
				assertEquals(false, ballotBox1.isTest());
			}

			if (bb.getId().equals("2")) {
				assertEquals(ee, bb.getElectionEvent());
				assertEquals(now, ballotBox1.getCreated());
				assertEquals(now, ballotBox1.getLastModified());
				assertEquals(now, ballotBox1.getDateFrom());
				assertEquals(now, ballotBox1.getDateTo());
				assertEquals(electoralAuthority, ballotBox1.getElectoralAuthority());
				assertEquals(false, ballotBox1.isTest());
			}
		}
	}

	/**
	 * Test bind ballot boxes to electoral authority ballot not found.
	 */
	@Test(expected = BallotBoxesElectoralAuthoritiesBindingException.class)
	public void testBindBallotBoxesToElectoralAuthorityBallotNotFound() {

		/* Preparation */
		final String electoralAuthorityId = "1";

		final List<String> ballotBoxIds = new ArrayList<String>();
		ballotBoxIds.add("1");
		ballotBoxIds.add("2");

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findOne(electoralAuthorityId)).thenReturn(null);

		/* Execution */
		classUnderTest.bindBallotBoxesToElectoralAuthority(electoralAuthorityId, ballotBoxIds);

		/* Verification */
		Mockito.verify(mockElectoralAuthorityRepository, Mockito.times(1)).findOne(null);

	}

	/**
	 * Test bind ballot boxes to electoral authority not found.
	 */
	@Test(expected = BallotBoxesElectoralAuthoritiesBindingException.class)
	public void testBindBallotBoxesToElectoralAuthorityNotFound() {

		/* Preparation */
		final String electoralAuthorityId = "1";
		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		electoralAuthority.setId(electoralAuthorityId);

		final List<String> ballotBoxIds = new ArrayList<String>();
		ballotBoxIds.add("1");
		ballotBoxIds.add("2");

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findOne(electoralAuthorityId)).thenReturn(electoralAuthority);

		Mockito.when(mockBallotBoxRepository.findOne(Mockito.anyString())).thenReturn(null);

		/* Execution */
		classUnderTest.bindBallotBoxesToElectoralAuthority(electoralAuthorityId, ballotBoxIds);

		/* Verification */
		Mockito.verify(mockElectoralAuthorityRepository, Mockito.times(1)).findOne(electoralAuthorityId);

		Mockito.verify(mockBallotBoxRepository, Mockito.times(2)).findOne(Mockito.anyString());
	}

	/**
	 * Test unbind ballot ballot boxes happy path.
	 */
	@Test
	public void testUnbindBallotBallotBoxesHappyPath() {

		/* Preparation */
		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId("2");

		final String electoralAuthorityId = "1";
		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		electoralAuthority.setId("1");
		electoralAuthority.getBallotBoxes().add(ballotBox);

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findOne(electoralAuthorityId)).thenReturn(electoralAuthority);

		Mockito.when(mockElectoralAuthorityRepository.saveAndFlush(electoralAuthority)).thenReturn(electoralAuthority);

		/* Execution */
		classUnderTest.unbindBallotBoxesFromElectoralAuthority(electoralAuthorityId);

		/* Verification */
		Mockito.verify(mockElectoralAuthorityRepository).findOne(electoralAuthorityId);

		Mockito.verify(mockElectoralAuthorityRepository).saveAndFlush(electoralAuthority);
	}

	/**
	 * Test unbind ballot ballot boxes null electoral authority.
	 */
	@Test(expected = BallotBoxesElectoralAuthoritiesBindingException.class)
	public void testUnbindBallotBallotBoxesNullElectoralAuthority() {

		/* Preparation */
		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId("2");

		final String electoralAuthorityId = "1";
		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		electoralAuthority.setId("1");
		electoralAuthority.getBallotBoxes().add(ballotBox);

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findOne(electoralAuthorityId)).thenReturn(null);

		Mockito.when(mockElectoralAuthorityRepository.saveAndFlush(electoralAuthority)).thenReturn(electoralAuthority);

		/* Execution */
		classUnderTest.unbindBallotBoxesFromElectoralAuthority(electoralAuthorityId);

		/* Verification */
		Mockito.verify(mockElectoralAuthorityRepository).findOne(electoralAuthorityId);
	}

	/**
	 * Test unbind ballot ballot boxes empty ballot boxes.
	 */
	@Test
	public void testUnbindBallotBallotBoxesEmptyBallotBoxes() {

		/* Preparation */
		final String electoralAuthorityId = "1";
		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		electoralAuthority.setId("1");

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findOne(electoralAuthorityId)).thenReturn(electoralAuthority);

		/* Execution */
		classUnderTest.unbindBallotBoxesFromElectoralAuthority(electoralAuthorityId);

		/* Verification */
		Mockito.verify(mockElectoralAuthorityRepository).findOne(electoralAuthorityId);
	}

	/**
	 * Test bind electoral authority to ballot box happy path1.
	 */
	@Test
	public void testBindElectoralAuthorityToBallotBoxHappyPath1() {

		/* Preparation */
		final String electoralAuthorityId = "bID";
		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		electoralAuthority.setId(electoralAuthorityId);

		final String ballotBoxId = "bbID";
		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId(ballotBoxId);

		/* Expectations */
		Mockito.when(mockElectoralAuthorityRepository.findOne(electoralAuthorityId)).thenReturn(electoralAuthority);

		/* Execution */
		classUnderTest.bindElectoralAuthorityToBallotBox(ballotBox, electoralAuthorityId);

		/* Verification */
		Mockito.verify(mockElectoralAuthorityRepository).findOne(electoralAuthorityId);
	}

	/**
	 * Prepare electoral authority.
	 *
	 * @return the electoral authority
	 */
	private ElectoralAuthority prepareElectoralAuthority() {

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("eeID");
		electionEvent.setTitle("eeTitle");

		electoralAuthority.setId("1");
		electoralAuthority.setElectionEvent(electionEvent);

		return electoralAuthority;
	}

	/**
	 * Prepare ballot boxes.
	 */
	private void prepareBallotBoxes() {
		final Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1);

		final BallotBox bb1 = new BallotBox();
		bb1.setId("1");

		final BallotBox bb2 = new BallotBox();
		bb2.setId("2");

		ballotBoxes.add(bb1);
		ballotBoxes.add(bb2);
	}
}
