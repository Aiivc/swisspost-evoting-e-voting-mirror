/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.binding.service.impl;

import static org.hamcrest.CoreMatchers.hasItem;
import static org.hamcrest.CoreMatchers.hasItems;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.beans.HasPropertyWithValue.hasProperty;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import org.hamcrest.Matcher;
import org.hamcrest.beans.SamePropertyValuesAs;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.domain.Sort.Order;

import ch.post.it.evoting.backoffice.election.information.binding.service.exception.VotingCardSetsBallotBoxesBindingException;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotBoxRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.VotingCardSetRepository;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.VotingCardSetPage;

/**
 * The Class VotingCardsBallotBoxesBindingServiceImplTest.
 */
public class VotingCardSetsAndBallotBoxesBindingServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final VotingCardSetsAndBallotBoxesBindingServiceImpl classUnderTest = new VotingCardSetsAndBallotBoxesBindingServiceImpl();
	/**
	 * The voting card sets.
	 */
	private final List<VotingCardSet> votingCardSets = new ArrayList<VotingCardSet>();
	/**
	 * The ballot box.
	 */
	private final BallotBox ballotBox = new BallotBox();
	/**
	 * The mock ballot box repository.
	 */
	@Mock
	private BallotBoxRepository mockBallotBoxRepository;
	/**
	 * The mock voting card set repository.
	 */
	@Mock
	private VotingCardSetRepository mockVotingCardSetRepository;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
		prepareBallotBox();
		prepareVotingsCardSets();
	}

	/**
	 * Test get not bound voting card sets for ballot box happy path.
	 */
	@SuppressWarnings("unchecked")
	@Test
	public void testGetNotBoundVotingCardSetsForBallotBoxHappyPath() {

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
		final Page<VotingCardSet> page = new PageImpl<VotingCardSet>(votingCardSets, pageRequest, 2);

		final String electionEventId = ballotBox.getElectionEvent().getId();
		final String ballotBoxId = ballotBox.getId();
		final List<String> excludedVotingCardSetIds = new ArrayList<String>();

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne("1")).thenReturn(ballotBox);

		Mockito.when(mockVotingCardSetRepository.findNotBoundToBallotBoxVotingCardSets(electionEventId, ballotBoxId, pageRequest)).thenReturn(page);

		/* Execution */
		final VotingCardSetPage result = classUnderTest
				.getNotBoundVotingCardsForBallotBox(ballotBoxId, excludedVotingCardSetIds, pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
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
	 * Test get not bound voting card sets for ballot box happy path with excluded ids.
	 */
	@SuppressWarnings("unchecked")
	@Test
	public void testGetNotBoundVotingCardSetsForBallotBoxHappyPathWithExcludedIds() {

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
		final Page<VotingCardSet> page = new PageImpl<VotingCardSet>(votingCardSets, pageRequest, 2);

		final String electionEventId = ballotBox.getElectionEvent().getId();
		final String ballotBoxId = ballotBox.getId();
		final List<String> excludedVotingCardSetIds = new ArrayList<String>();
		excludedVotingCardSetIds.add("1");

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne("1")).thenReturn(ballotBox);

		Mockito.when(mockVotingCardSetRepository
				.findNotBoundToBallotBoxVotingCardSets(electionEventId, ballotBoxId, excludedVotingCardSetIds, pageRequest)).thenReturn(page);

		/* Execution */
		final VotingCardSetPage result = classUnderTest
				.getNotBoundVotingCardsForBallotBox(ballotBoxId, excludedVotingCardSetIds, pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(2, result.getTotalElements());
		assertEquals(5, result.getSize());
		assertEquals(2, result.getVotingCardSets().size());
		assertEquals(1, result.getTotalPages());
		assertEquals(2, result.getNumberOfElements());
		assertThat(result.getVotingCardSets(), hasItems(hasProperty("id", is("2"))));
	}

	/**
	 * Test get not bound voting card sets for ballot box null ballot box.
	 */
	@Test
	public void testGetNotBoundVotingCardSetsForBallotBoxNullBallotBox() {

		/* Preparation */
		final int pageNumber = 0;
		final int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		final Sort sort = new Sort(new Order(Direction.ASC, orderFieldNames[0]).ignoreCase());
		final PageRequest pageRequest = new PageRequest(pageNumber, pageSize, sort);
		final Page<VotingCardSet> page = new PageImpl<VotingCardSet>(votingCardSets, pageRequest, 2);

		final String electionEventId = ballotBox.getElectionEvent().getId();
		final String ballotBoxId = ballotBox.getId();
		final List<String> excludedVotingCardSetIds = new ArrayList<String>();

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne("1")).thenReturn(null);

		Mockito.when(mockVotingCardSetRepository
				.findNotBoundToBallotBoxVotingCardSets(electionEventId, ballotBoxId, excludedVotingCardSetIds, pageRequest)).thenReturn(page);

		/* Execution */
		final VotingCardSetPage result = classUnderTest
				.getNotBoundVotingCardsForBallotBox(ballotBoxId, excludedVotingCardSetIds, pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getVotingCardSets().size());
	}

	/**
	 * Test get not bound voting card sets for ballot box null election event.
	 */
	@Test
	public void testGetNotBoundVotingCardSetsForBallotBoxNullElectionEvent() {

		/* Preparation */
		final int pageNumber = 0;
		final int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		final String ballotBoxId = ballotBox.getId();
		final List<String> excludedVotingCardSetIds = new ArrayList<String>();

		final BallotBox ballotBoxWithNoElectionEvent = new BallotBox();
		ballotBoxWithNoElectionEvent.setId("1");

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne("1")).thenReturn(ballotBoxWithNoElectionEvent);

		/* Execution */
		final VotingCardSetPage result = classUnderTest
				.getNotBoundVotingCardsForBallotBox(ballotBoxId, excludedVotingCardSetIds, pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getVotingCardSets().size());
	}

	/**
	 * Test get not bound voting card sets for ballot box null page.
	 */
	@Test
	public void testGetNotBoundVotingCardSetsForBallotBoxNullPage() {

		/* Preparation */
		final int pageNumber = 0;
		final int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		final Sort sort = new Sort(new Order(Direction.ASC, orderFieldNames[0]).ignoreCase());
		final PageRequest pageRequest = new PageRequest(pageNumber, pageSize, sort);

		final String electionEventId = ballotBox.getElectionEvent().getId();
		final String ballotBoxId = ballotBox.getId();
		final List<String> excludedVotingCardSetIds = new ArrayList<String>();

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne("1")).thenReturn(ballotBox);

		Mockito.when(mockVotingCardSetRepository
				.findNotBoundToBallotBoxVotingCardSets(electionEventId, ballotBoxId, excludedVotingCardSetIds, pageRequest)).thenReturn(null);

		/* Execution */
		final VotingCardSetPage result = classUnderTest
				.getNotBoundVotingCardsForBallotBox(ballotBoxId, excludedVotingCardSetIds, pageNumber, pageSize, orderFieldNames, orderDirections);

		/* Verify */
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getVotingCardSets().size());
	}

	/**
	 * Test bind voting cardsets already bound to the same ballot box.
	 */
	@Test
	public void testBindVotingCardsetsAlreadyBoundToTheSameBallotBox() {

		/* Preparation */
		final String ballotBoxId = "1";
		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId(ballotBoxId);

		final ElectionEvent ee = new ElectionEvent();
		ee.setId("1");

		final Date now = Calendar.getInstance().getTime();

		final VotingCardSet vcs1 = new VotingCardSet();
		vcs1.setId("1");
		vcs1.setElectionEvent(ee);
		vcs1.setCreated(now);
		vcs1.setLastModified(now);
		vcs1.setBallotBox(ballotBox);

		final VotingCardSet vcs2 = new VotingCardSet();
		vcs2.setId("2");
		vcs2.setElectionEvent(ee);
		vcs2.setCreated(now);
		vcs2.setLastModified(now);
		vcs2.setBallotBox(ballotBox);

		final List<String> votingCardSetIds = new ArrayList<String>();
		votingCardSetIds.add("1");
		votingCardSetIds.add("2");

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne(ballotBoxId)).thenReturn(ballotBox);

		Mockito.when(mockVotingCardSetRepository.findOne(Mockito.anyString())).thenReturn(vcs1).thenReturn(vcs2);

		/* Execution */
		final Set<VotingCardSet> results = classUnderTest.bindVotingCardSetsToBallotBox(ballotBoxId, votingCardSetIds);

		/* Verification */
		Mockito.verify(mockBallotBoxRepository, Mockito.times(1)).findOne(ballotBoxId);

		Mockito.verify(mockVotingCardSetRepository, Mockito.times(2)).findOne(Mockito.anyString());

		assertNotNull(results);
		assertEquals(2, results.size());

		final Collection<Matcher<VotingCardSet>> vcsBeanMatchers = new LinkedList<Matcher<VotingCardSet>>();

		vcsBeanMatchers.add(new SamePropertyValuesAs<VotingCardSet>(vcs1));
		vcsBeanMatchers.add(new SamePropertyValuesAs<VotingCardSet>(vcs2));

		for (final Matcher<VotingCardSet> mvcs : vcsBeanMatchers) {
			assertThat(results, hasItem(mvcs));
		}
	}

	/**
	 * Test bind voting cardsets already bound to other ballot box.
	 */
	@Test
	public void testBindVotingCardsetsAlreadyBoundToOtherBallotBox() {

		/* Preparation */
		final String ballotBoxId = "1";
		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId(ballotBoxId);

		final BallotBox otherBallotBox = new BallotBox();
		otherBallotBox.setId(ballotBoxId);

		final ElectionEvent ee = new ElectionEvent();
		ee.setId("1");

		final Date now = Calendar.getInstance().getTime();

		final VotingCardSet vcs1 = new VotingCardSet();
		vcs1.setId("1");
		vcs1.setElectionEvent(ee);
		vcs1.setCreated(now);
		vcs1.setLastModified(now);
		vcs1.setBallotBox(otherBallotBox);

		final VotingCardSet vcs2 = new VotingCardSet();
		vcs2.setId("2");
		vcs2.setElectionEvent(ee);
		vcs2.setCreated(now);
		vcs2.setLastModified(now);
		vcs2.setBallotBox(otherBallotBox);

		final List<String> votingCardSetIds = new ArrayList<String>();
		votingCardSetIds.add("1");
		votingCardSetIds.add("2");

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne(ballotBoxId)).thenReturn(ballotBox);

		Mockito.when(mockVotingCardSetRepository.findOne(Mockito.anyString())).thenReturn(vcs1).thenReturn(vcs2);

		/* Execution */
		final Set<VotingCardSet> results = classUnderTest.bindVotingCardSetsToBallotBox(ballotBoxId, votingCardSetIds);

		/* Verification */
		Mockito.verify(mockBallotBoxRepository, Mockito.times(1)).findOne(ballotBoxId);

		Mockito.verify(mockVotingCardSetRepository, Mockito.times(2)).findOne(Mockito.anyString());

		assertNotNull(results);
		assertEquals(2, results.size());

		final Collection<Matcher<VotingCardSet>> vcsBeanMatchers = new LinkedList<Matcher<VotingCardSet>>();

		vcsBeanMatchers.add(new SamePropertyValuesAs<VotingCardSet>(vcs1));
		vcsBeanMatchers.add(new SamePropertyValuesAs<VotingCardSet>(vcs2));

		for (final Matcher<VotingCardSet> mvcs : vcsBeanMatchers) {
			assertThat(results, hasItem(mvcs));
		}
	}

	/**
	 * Test bind unbound voting cardsets to ballot box.
	 */
	@Test
	public void testBindUnboundVotingCardsetsToBallotBox() {

		/* Preparation */
		final String ballotBoxId = "1";

		final ElectionEvent ee = new ElectionEvent();
		ee.setId("1");

		final Date now = Calendar.getInstance().getTime();

		final VotingCardSet vcs1 = new VotingCardSet();
		vcs1.setId("1");
		vcs1.setElectionEvent(ee);
		vcs1.setCreated(now);
		vcs1.setLastModified(now);

		final VotingCardSet vcs2 = new VotingCardSet();
		vcs2.setId("2");
		vcs2.setElectionEvent(ee);
		vcs2.setCreated(now);
		vcs2.setLastModified(now);

		final List<String> votingCardSetIds = new ArrayList<String>();
		votingCardSetIds.add("1");
		votingCardSetIds.add("2");

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne(ballotBoxId)).thenReturn(ballotBox);

		Mockito.when(mockVotingCardSetRepository.findOne(Mockito.anyString())).thenReturn(vcs1).thenReturn(vcs2);

		/* Execution */
		final Set<VotingCardSet> results = classUnderTest.bindVotingCardSetsToBallotBox(ballotBoxId, votingCardSetIds);

		/* Verification */
		Mockito.verify(mockBallotBoxRepository, Mockito.times(1)).findOne(ballotBoxId);

		Mockito.verify(mockVotingCardSetRepository, Mockito.times(2)).findOne(Mockito.anyString());

		assertNotNull(results);
		assertEquals(2, results.size());

		final Collection<Matcher<VotingCardSet>> vcsBeanMatchers = new LinkedList<Matcher<VotingCardSet>>();

		vcsBeanMatchers.add(new SamePropertyValuesAs<VotingCardSet>(vcs1));
		vcsBeanMatchers.add(new SamePropertyValuesAs<VotingCardSet>(vcs2));

		for (final Matcher<VotingCardSet> mvcs : vcsBeanMatchers) {
			assertThat(results, hasItem(mvcs));
		}
	}

	/**
	 * Test bind ballot box voting card sets ballot box not found.
	 */
	@Test(expected = VotingCardSetsBallotBoxesBindingException.class)
	public void testBindBallotBoxVotingCardSetsBallotBoxNotFound() {

		/* Preparation */
		final String ballotBoxId = "1";

		final List<String> votingCardSetIds = new ArrayList<String>();
		votingCardSetIds.add("1");
		votingCardSetIds.add("2");

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne(ballotBoxId)).thenReturn(null);

		/* Execution */
		classUnderTest.bindVotingCardSetsToBallotBox(ballotBoxId, votingCardSetIds);

		/* Verification */
		Mockito.verify(mockBallotBoxRepository, Mockito.times(2)).findOne(null);

	}

	/**
	 * Test bind ballot box voting card sets not found.
	 */
	@Test(expected = VotingCardSetsBallotBoxesBindingException.class)
	public void testBindBallotBoxVotingCardSetsNotFound() {

		/* Preparation */
		final String ballotBoxId = "1";
		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId(ballotBoxId);

		final List<String> votingCardSetIds = new ArrayList<String>();
		votingCardSetIds.add("1");
		votingCardSetIds.add("2");

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne(ballotBoxId)).thenReturn(ballotBox);

		Mockito.when(mockVotingCardSetRepository.findOne(Mockito.anyString())).thenReturn(null);

		/* Execution */
		classUnderTest.bindVotingCardSetsToBallotBox(ballotBoxId, votingCardSetIds);

		/* Verification */
		Mockito.verify(mockBallotBoxRepository, Mockito.times(1)).findOne(ballotBoxId);

		Mockito.verify(mockVotingCardSetRepository, Mockito.times(2)).findOne(Mockito.anyString());
	}

	/**
	 * Test unbind voting card sets happy path.
	 */
	@Test
	public void testUnbindVotingCardSetsFromBallotBoxHappyPath() {

		/* Preparation */
		final VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId("2");

		final String ballotBoxId = "1";
		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId("1");
		ballotBox.getVotingCardSets().add(votingCardSet);

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne(ballotBoxId)).thenReturn(ballotBox);

		Mockito.when(mockBallotBoxRepository.saveAndFlush(ballotBox)).thenReturn(ballotBox);

		/* Execution */
		classUnderTest.unbindVotingCardSetsFromBallotBox(ballotBoxId);

		/* Verification */
		Mockito.verify(mockBallotBoxRepository).findOne(ballotBoxId);

		Mockito.verify(mockBallotBoxRepository).saveAndFlush(ballotBox);
	}

	/**
	 * Test unbind voting card sets null ballot box.
	 */
	@Test(expected = VotingCardSetsBallotBoxesBindingException.class)
	public void testUnbindVotingCardSetsFromBallotBoxNullBallotBox() {

		/* Preparation */
		final VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId("2");

		final String ballotBoxId = "1";
		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId("1");
		ballotBox.getVotingCardSets().add(votingCardSet);

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne(ballotBoxId)).thenReturn(null);

		Mockito.when(mockBallotBoxRepository.saveAndFlush(ballotBox)).thenReturn(ballotBox);

		/* Execution */
		classUnderTest.unbindVotingCardSetsFromBallotBox(ballotBoxId);

		/* Verification */
		Mockito.verify(mockBallotBoxRepository).findOne(ballotBoxId);
	}

	/**
	 * Test unbind voting card sets empty voting card sets.
	 */
	@Test
	public void testUnbindVotingCardSetsFromBallotBoxEmptyVotingCardSets() {

		/* Preparation */
		final String ballotBoxId = "1";
		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId("1");

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne(ballotBoxId)).thenReturn(ballotBox);

		/* Execution */
		classUnderTest.unbindVotingCardSetsFromBallotBox(ballotBoxId);

		/* Verification */
		Mockito.verify(mockBallotBoxRepository).findOne(ballotBoxId);
	}

	/**
	 * Test bind ballot box to voting card set happy path1.
	 */
	@Test
	public void testBindBallotBoxToVotingCardSetHappyPath1() {

		/* Preparation */
		final String boundBallotBoxId = "bID";
		final BallotBox BallotBox = new BallotBox();
		BallotBox.setId(boundBallotBoxId);

		final String votingCardSetId = "bbID";
		final VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId(votingCardSetId);

		/* Expectations */
		Mockito.when(mockBallotBoxRepository.findOne(boundBallotBoxId)).thenReturn(BallotBox);

		/* Execution */
		classUnderTest.bindBallotBoxToVotingCardSet(votingCardSet, boundBallotBoxId);

		/* Verification */
		Mockito.verify(mockBallotBoxRepository).findOne(boundBallotBoxId);
	}

	/**
	 * Prepare ballot box.
	 *
	 * @return the ballot box
	 */
	private BallotBox prepareBallotBox() {

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("eeID");
		electionEvent.setTitle("eeTitle");

		ballotBox.setId("1");
		ballotBox.setElectionEvent(electionEvent);

		return ballotBox;
	}

	/**
	 * Prepare votings card sets.
	 */
	private void prepareVotingsCardSets() {
		final Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1);

		final VotingCardSet vcs1 = new VotingCardSet();
		vcs1.setId("1");

		final VotingCardSet vcs2 = new VotingCardSet();
		vcs2.setId("2");

		votingCardSets.add(vcs1);
		votingCardSets.add(vcs2);
	}
}
