/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.event.service.impl;

import java.util.Calendar;
import java.util.Date;
import java.util.Optional;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.commons.data.BallotBoxDefaultDataBuilder;
import ch.post.it.evoting.backoffice.election.information.commons.data.BallotDefaultDataBuilder;
import ch.post.it.evoting.backoffice.election.information.commons.data.ElectoralAuthorityDefaultDataBuilder;
import ch.post.it.evoting.backoffice.election.information.commons.data.VotingCardSetDefaultDataBuilder;
import ch.post.it.evoting.backoffice.election.information.election.event.service.DefaultDataService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventCountersService;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;

/**
 * The Class DefaultDataServiceImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class DefaultDataServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final DefaultDataService classUnderTest = new DefaultDataServiceImpl();

	/**
	 * The election event repository.
	 */
	@Mock
	private ElectionEventRepository mockElectionEventRepository;

	/**
	 * The electoral authority default data builder.
	 */
	@Mock
	private ElectoralAuthorityDefaultDataBuilder mockElectoralAuthorityDefaultDataBuilder;

	/**
	 * The ballot default data builder.
	 */
	@Mock
	private BallotDefaultDataBuilder mockBallotDefaultDataBuilder;

	/**
	 * The ballot box default data builder.
	 */
	@Mock
	private BallotBoxDefaultDataBuilder mockBallotBoxDefaultDataBuilder;

	/**
	 * The voting card set default data builder.
	 */
	@Mock
	private VotingCardSetDefaultDataBuilder mockVotingCardSetDefaultDataBuilder;

	/**
	 * The election event counters service.
	 */
	@Mock
	private ElectionEventCountersService mockElectionEventCountersService;

	/**
	 * The mock default data saver.
	 */
	@Mock
	private DefaultDataSaver mockDefaultDataSaver;

	/**
	 * Test create default data for election event.
	 */
	@Test
	public void testCreateDefaultDataForElectionEvent() {

		/* Preparation */
		final Calendar now = Calendar.getInstance();
		final Date currentDate = now.getTime();

		final Tenant tenant = new Tenant();
		tenant.setId("T1");
		tenant.setName("Nikos");

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");
		electionEvent.setTitle("eet");
		electionEvent.setAlias("eea");
		electionEvent.setDescription("eed");
		electionEvent.setCreated(currentDate);
		electionEvent.setLastModified(currentDate);
		electionEvent.setDateFrom(currentDate);
		electionEvent.setDateTo(currentDate);
		electionEvent.setTenant(tenant);
		electionEvent.setElectionEventCounters(electionEventCounters);
		electionEvent.setGracePeriod(5555);
		/* Expectation */
		Mockito.when(mockElectionEventRepository.findById("1")).thenReturn(Optional.of(electionEvent));

		classUnderTest.createDefaultDataForElectionEvent("1");

	}

}
