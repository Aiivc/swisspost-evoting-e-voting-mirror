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

import ch.post.it.evoting.backoffice.election.information.binding.service.exception.ElectionEventsAdministrationAuthoritiesBindingException;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventPage;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.repository.AdministrationAuthorityRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;

/**
 * The Class AdministrationAuthorityAndElectionEventsBindingServiceImplTest.
 */
public class AdministrationAuthorityAndElectionEventsBindingServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final AdministrationAuthorityAndElectionEventsBindingServiceImpl classUnderTest = new AdministrationAuthorityAndElectionEventsBindingServiceImpl();
	/**
	 * The election events.
	 */
	private final List<ElectionEvent> electionEvents = new ArrayList<ElectionEvent>();
	/**
	 * The administration authority.
	 */
	private final AdministrationAuthority administrationAuthority = new AdministrationAuthority();
	/**
	 * The mock administration authority repository.
	 */
	@Mock
	private AdministrationAuthorityRepository mockAdministrationAuthorityRepository;
	/**
	 * The mock election event repository.
	 */
	@Mock
	private ElectionEventRepository mockElectionEventRepository;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
		prepareAdministrationAuthority();
		prepareElectionEvents();
	}

	/**
	 * Test bind election events to administration authority not found.
	 */
	@Test(expected = ElectionEventsAdministrationAuthoritiesBindingException.class)
	public void testBindElectionEventsToAdministrationAuthorityNotFound() {

		/* Preparation */
		String administrationAuthorityId = "1";

		List<String> electionEventIds = new ArrayList<String>();
		electionEventIds.add("1");
		electionEventIds.add("2");

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRepository.findOne(administrationAuthorityId)).thenReturn(null);

		/* Execution */
		classUnderTest.bindElectionEventsToAdministrationAuthority(administrationAuthorityId, electionEventIds);

		/* Verification */
		Mockito.verify(mockAdministrationAuthorityRepository, Mockito.times(1)).findOne(null);
	}

	/**
	 * Test bind election events already bound to the same administration authority.
	 */
	@Test
	public void testBindElectionEventsAlreadyBoundToTheSameAdministrationAuthority() {

		/* Preparation */
		String administrationAuthorityId = "1";
		AdministrationAuthority administrationAuthority = new AdministrationAuthority();
		administrationAuthority.setId(administrationAuthorityId);

		ElectionEvent ee = new ElectionEvent();
		ee.setId("1");

		Date now = Calendar.getInstance().getTime();

		ElectionEvent electionEvent1 = new ElectionEvent();
		electionEvent1.setId("1");
		electionEvent1.setAdministrationAuthority(administrationAuthority);
		electionEvent1.setCreated(now);
		electionEvent1.setLastModified(now);
		electionEvent1.setDateFrom(now);
		electionEvent1.setDateTo(now);
		electionEvent1.setGracePeriod(5555);

		ElectionEvent electionEvent2 = new ElectionEvent();
		electionEvent2.setId("2");
		electionEvent2.setAdministrationAuthority(administrationAuthority);
		electionEvent2.setCreated(now);
		electionEvent2.setLastModified(now);
		electionEvent2.setDateFrom(now);
		electionEvent2.setDateTo(now);
		electionEvent2.setGracePeriod(5555);

		List<String> electionEventIds = new ArrayList<String>();
		electionEventIds.add("1");
		electionEventIds.add("2");

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRepository.findOne(administrationAuthorityId)).thenReturn(administrationAuthority);

		Mockito.when(mockElectionEventRepository.findOne(Mockito.anyString())).thenReturn(electionEvent1).thenReturn(electionEvent2);

		/* Execution */
		Set<ElectionEvent> results = classUnderTest.bindElectionEventsToAdministrationAuthority(administrationAuthorityId, electionEventIds);

		/* Verification */

		Mockito.verify(mockAdministrationAuthorityRepository, Mockito.times(1)).findOne(administrationAuthorityId);

		Mockito.verify(mockElectionEventRepository, Mockito.times(2)).findOne(Mockito.anyString());

		assertNotNull(results);
		assertEquals(2, results.size());

		Collection<Matcher<ElectionEvent>> bBeanMatchers = new LinkedList<Matcher<ElectionEvent>>();
		bBeanMatchers.add(new SamePropertyValuesAs<ElectionEvent>(electionEvent1));
		bBeanMatchers.add(new SamePropertyValuesAs<ElectionEvent>(electionEvent2));

		for (Matcher<ElectionEvent> mee : bBeanMatchers) {
			assertThat(results, hasItem(mee));
		}
	}

	/**
	 * Test bind election events already bound to other administration authority.
	 */
	@Test
	public void testBindElectionEventsAlreadyBoundToOtherAdministrationAuthority() {

		/* Preparation */
		String administrationAuthorityId = "1";
		AdministrationAuthority administrationAuthority = new AdministrationAuthority();
		administrationAuthority.setId(administrationAuthorityId);

		ElectionEvent ee = new ElectionEvent();
		ee.setId("1");

		Date now = Calendar.getInstance().getTime();

		AdministrationAuthority otherAdministrationAuthority = new AdministrationAuthority();
		otherAdministrationAuthority.setId("100");

		ElectionEvent electionEvent1 = new ElectionEvent();
		electionEvent1.setId("1");
		electionEvent1.setAdministrationAuthority(otherAdministrationAuthority);
		electionEvent1.setCreated(now);
		electionEvent1.setLastModified(now);
		electionEvent1.setDateFrom(now);
		electionEvent1.setDateTo(now);
		electionEvent1.setGracePeriod(5555);
		ElectionEvent electionEvent2 = new ElectionEvent();
		electionEvent2.setId("2");
		electionEvent2.setAdministrationAuthority(otherAdministrationAuthority);
		electionEvent2.setCreated(now);
		electionEvent2.setLastModified(now);
		electionEvent2.setDateFrom(now);
		electionEvent2.setDateTo(now);
		electionEvent2.setGracePeriod(5555);

		List<String> electionEventIds = new ArrayList<String>();
		electionEventIds.add("1");
		electionEventIds.add("2");

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRepository.findOne(administrationAuthorityId)).thenReturn(administrationAuthority);

		Mockito.when(mockElectionEventRepository.findOne(Mockito.anyString())).thenReturn(electionEvent1).thenReturn(electionEvent2);

		/* Execution */
		Set<ElectionEvent> results = classUnderTest.bindElectionEventsToAdministrationAuthority(administrationAuthorityId, electionEventIds);

		/* Verification */

		Mockito.verify(mockAdministrationAuthorityRepository, Mockito.times(1)).findOne(administrationAuthorityId);

		Mockito.verify(mockElectionEventRepository, Mockito.times(2)).findOne(Mockito.anyString());

		assertNotNull(results);
		assertEquals(2, results.size());

		Collection<Matcher<ElectionEvent>> bBeanMatchers = new LinkedList<Matcher<ElectionEvent>>();
		bBeanMatchers.add(new SamePropertyValuesAs<ElectionEvent>(electionEvent1));
		bBeanMatchers.add(new SamePropertyValuesAs<ElectionEvent>(electionEvent2));

		for (Matcher<ElectionEvent> mee : bBeanMatchers) {
			assertThat(results, hasItem(mee));
		}
	}

	/**
	 * Test bind unbound election events to administration authority.
	 */
	@Test
	public void testBindUnboundElectionEventsToAdministrationAuthority() {

		/* Preparation */
		String administrationAuthorityId = "1";

		ElectionEvent ee = new ElectionEvent();
		ee.setId("1");

		Date now = Calendar.getInstance().getTime();

		ElectionEvent electionEvent1 = new ElectionEvent();
		electionEvent1.setId("1");
		electionEvent1.setCreated(now);
		electionEvent1.setLastModified(now);
		electionEvent1.setDateFrom(now);
		electionEvent1.setDateTo(now);
		electionEvent1.setGracePeriod(5555);
		ElectionEvent electionEvent2 = new ElectionEvent();
		electionEvent2.setId("2");
		electionEvent2.setCreated(now);
		electionEvent2.setLastModified(now);
		electionEvent2.setDateFrom(now);
		electionEvent2.setDateTo(now);
		electionEvent2.setGracePeriod(5555);

		List<String> electionEventIds = new ArrayList<String>();
		electionEventIds.add("1");
		electionEventIds.add("2");

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRepository.findOne(administrationAuthorityId)).thenReturn(administrationAuthority);

		Mockito.when(mockElectionEventRepository.findOne(Mockito.anyString())).thenReturn(electionEvent1).thenReturn(electionEvent2);

		/* Execution */
		Set<ElectionEvent> results = classUnderTest.bindElectionEventsToAdministrationAuthority(administrationAuthorityId, electionEventIds);

		/* Verification */

		Mockito.verify(mockAdministrationAuthorityRepository, Mockito.times(1)).findOne(administrationAuthorityId);

		Mockito.verify(mockElectionEventRepository, Mockito.times(2)).findOne(Mockito.anyString());

		assertNotNull(results);
		assertEquals(2, results.size());

		Collection<Matcher<ElectionEvent>> bBeanMatchers = new LinkedList<Matcher<ElectionEvent>>();
		bBeanMatchers.add(new SamePropertyValuesAs<ElectionEvent>(electionEvent1));
		bBeanMatchers.add(new SamePropertyValuesAs<ElectionEvent>(electionEvent2));

		for (Matcher<ElectionEvent> mee : bBeanMatchers) {
			assertThat(results, hasItem(mee));
		}
	}

	/**
	 * Test bind election events to administration authority election event not found.
	 */
	@Test(expected = ElectionEventsAdministrationAuthoritiesBindingException.class)
	public void testBindElectionEventsToAdministrationAuthorityElectionEventNotFound() {

		/* Preparation */
		String administrationAuthorityId = "1";
		AdministrationAuthority ballot = new AdministrationAuthority();
		ballot.setId(administrationAuthorityId);

		List<String> electionEventIds = new ArrayList<String>();
		electionEventIds.add("1");
		electionEventIds.add("2");

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRepository.findOne(administrationAuthorityId)).thenReturn(ballot);

		Mockito.when(mockElectionEventRepository.findOne(Mockito.anyString())).thenReturn(null);

		/* Execution */
		classUnderTest.bindElectionEventsToAdministrationAuthority(administrationAuthorityId, electionEventIds);

		/* Verification */
		Mockito.verify(mockAdministrationAuthorityRepository, Mockito.times(1)).findOne(administrationAuthorityId);

		Mockito.verify(mockElectionEventRepository, Mockito.times(2)).findOne(Mockito.anyString());
	}

	/**
	 * Test unbind admin authority election events empty election events.
	 */
	@Test
	public void testUnbindAdminAuthorityElectionEventsEmptyElectionEvents() {

		/* Preparation */
		String administrationAuthorityId = "1";
		AdministrationAuthority ballot = new AdministrationAuthority();
		ballot.setId("1");

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRepository.findOne(administrationAuthorityId)).thenReturn(ballot);

		/* Execution */
		classUnderTest.unbindElectionEventsFromAdministrationAuthority(administrationAuthorityId);

		/* Verification */
		Mockito.verify(mockAdministrationAuthorityRepository).findOne(administrationAuthorityId);
	}

	/**
	 * Test bind administration authority to election event happy path1.
	 */
	@Test
	public void testBindAdministrationAuthorityToElectionEventHappyPath1() {

		/* Preparation */
		String administrationAuthorityId = "eaID";
		AdministrationAuthority administrationAuthority = new AdministrationAuthority();
		administrationAuthority.setId(administrationAuthorityId);

		String electionEventId = "eeID";
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRepository.findOne(administrationAuthorityId)).thenReturn(administrationAuthority);

		/* Execution */
		classUnderTest.bindAdministrationAuthorityToElectionEvent(electionEvent, administrationAuthorityId);

		/* Verification */
		Mockito.verify(mockAdministrationAuthorityRepository).findOne(administrationAuthorityId);
	}

	/**
	 * Test get not bound election events for administration authority happy path.
	 */
	@SuppressWarnings("unchecked")
	@Test
	public void testGetNotBoundElectionEventsForAdministrationAuthorityHappyPath() {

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
		Page<ElectionEvent> page = new PageImpl<ElectionEvent>(electionEvents, pageRequest, 2);

		String administrationAuthorityId = administrationAuthority.getId();
		List<String> excludedElectionEventIds = new ArrayList<String>();

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRepository.findOne("1")).thenReturn(administrationAuthority);

		Mockito.when(mockElectionEventRepository.findNotBoundToAdministrationAuthorityElectionEvents(administrationAuthorityId, pageRequest))
				.thenReturn(page);

		/* Execution */
		ElectionEventPage result = classUnderTest
				.getNotBoundElectionEventsForAdministrationAuthority(administrationAuthorityId, excludedElectionEventIds, pageNumber, pageSize,
						orderFieldNames, orderDirections);

		/* Verify */
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(2, result.getTotalElements());
		assertEquals(5, result.getSize());
		assertEquals(2, result.getElectionEvents().size());
		assertEquals(1, result.getTotalPages());
		assertEquals(2, result.getNumberOfElements());
		assertThat(result.getElectionEvents(), hasItems(hasProperty("id", is("1"))));
	}

	/**
	 * Test get not bound election events for administration authority null election event.
	 */
	@Test
	public void testGetNotBoundElectionEventsForAdministrationAuthorityNullElectionEvent() {

		/* Preparation */
		int pageNumber = 0;
		int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		String administrationAuthorityId = administrationAuthority.getId();
		List<String> excludedElectionEventIds = new ArrayList<String>();

		AdministrationAuthority administrationAuthorityWithNoElectionEvent = new AdministrationAuthority();
		administrationAuthorityWithNoElectionEvent.setId("1");

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRepository.findOne("1")).thenReturn(administrationAuthorityWithNoElectionEvent);

		/* Execution */
		ElectionEventPage result = classUnderTest
				.getNotBoundElectionEventsForAdministrationAuthority(administrationAuthorityId, excludedElectionEventIds, pageNumber, pageSize,
						orderFieldNames, orderDirections);

		/* Verify */
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getElectionEvents().size());
	}

	/**
	 * Test get not bound election events for administration authority null administration authority.
	 */
	@Test
	public void testGetNotBoundElectionEventsForAdministrationAuthorityNullAdministrationAuthority() {

		/* Preparation */
		int pageNumber = 0;
		int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		Sort sort = new Sort(new Order(Direction.ASC, orderFieldNames[0]).ignoreCase());
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize, sort);
		Page<ElectionEvent> page = new PageImpl<ElectionEvent>(electionEvents, pageRequest, 2);

		String administrationAuthorityId = administrationAuthority.getId();
		List<String> excludedElectionEventIds = new ArrayList<String>();

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRepository.findOne("1")).thenReturn(null);

		Mockito.when(mockElectionEventRepository
				.findNotBoundToAdministrationAuthorityElectionEvents(administrationAuthorityId, excludedElectionEventIds, pageRequest))
				.thenReturn(page);

		/* Execution */
		ElectionEventPage result = classUnderTest
				.getNotBoundElectionEventsForAdministrationAuthority(administrationAuthorityId, excludedElectionEventIds, pageNumber, pageSize,
						orderFieldNames, orderDirections);

		/* Verify */
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getElectionEvents().size());
	}

	/**
	 * Test get not bound election events for administration authority null page.
	 */
	@Test
	public void testGetNotBoundElectionEventsForAdministrationAuthorityNullPage() {

		/* Preparation */
		int pageNumber = 0;
		int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		Sort sort = new Sort(new Order(Direction.ASC, orderFieldNames[0]).ignoreCase());
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize, sort);

		String administrationAuthorityId = administrationAuthority.getId();
		List<String> excludedElectionEventIds = new ArrayList<String>();

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRepository.findOne("1")).thenReturn(administrationAuthority);

		Mockito.when(mockElectionEventRepository
				.findNotBoundToAdministrationAuthorityElectionEvents(administrationAuthorityId, excludedElectionEventIds, pageRequest))
				.thenReturn(null);

		/* Execution */
		ElectionEventPage result = classUnderTest
				.getNotBoundElectionEventsForAdministrationAuthority(administrationAuthorityId, excludedElectionEventIds, pageNumber, pageSize,
						orderFieldNames, orderDirections);

		/* Verify */
		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getElectionEvents().size());
	}

	/**
	 * Test get not bound election events for administration authority with excluded.
	 */
	@SuppressWarnings("unchecked")
	@Test
	public void testGetNotBoundElectionEventsForAdministrationAuthorityWithExcluded() {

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
		Page<ElectionEvent> page = new PageImpl<ElectionEvent>(electionEvents, pageRequest, 2);

		String administrationAuthorityId = administrationAuthority.getId();
		List<String> excludedElectionEventIds = new ArrayList<String>();
		excludedElectionEventIds.add("1");

		/* Expectations */
		Mockito.when(mockAdministrationAuthorityRepository.findOne("1")).thenReturn(administrationAuthority);

		Mockito.when(mockElectionEventRepository
				.findNotBoundToAdministrationAuthorityElectionEvents(administrationAuthorityId, excludedElectionEventIds, pageRequest))
				.thenReturn(page);

		/* Execution */
		ElectionEventPage result = classUnderTest
				.getNotBoundElectionEventsForAdministrationAuthority(administrationAuthorityId, excludedElectionEventIds, pageNumber, pageSize,
						orderFieldNames, orderDirections);

		/* Verify */
		Mockito.verify(mockElectionEventRepository)
				.findNotBoundToAdministrationAuthorityElectionEvents(administrationAuthorityId, excludedElectionEventIds, pageRequest);

		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(2, result.getTotalElements());
		assertEquals(5, result.getSize());
		assertEquals(2, result.getElectionEvents().size());
		assertEquals(1, result.getTotalPages());
		assertEquals(2, result.getNumberOfElements());
		assertThat(result.getElectionEvents(), hasItems(hasProperty("id", is("1"))));
	}

	/**
	 * Prepare administration authority.
	 *
	 * @return the administration authority
	 */
	private AdministrationAuthority prepareAdministrationAuthority() {
		administrationAuthority.setId("1");
		return administrationAuthority;
	}

	/**
	 * Prepare election events.
	 */
	private void prepareElectionEvents() {
		Calendar date = Calendar.getInstance();
		date.set(2015, 0, 1);

		ElectionEvent ee1 = new ElectionEvent();
		ee1.setId("1");

		ElectionEvent ee2 = new ElectionEvent();
		ee2.setId("2");

		electionEvents.add(ee1);
		electionEvents.add(ee2);
	}

}
