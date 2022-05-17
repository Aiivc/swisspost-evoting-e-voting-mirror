/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.event.service.impl;

import java.util.Calendar;
import java.util.Date;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.model.repository.AdministrationAuthorityRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.AttributeRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotBoxRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.BallotRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ContestRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ContestsBallotsRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectoralAuthorityRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.OptionRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.VotingCardSetRepository;

/**
 * The Class DefaultDataSaverTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class DefaultDataSaverTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private DefaultDataSaver classUnderTest;

	/**
	 * The election event repository.
	 */
	@Mock
	private ElectionEventRepository mockElectionEventRepository;

	/**
	 * The contests ballots repository.
	 */
	@Mock
	private ContestsBallotsRepository mockContestsBallotsRepository;

	/**
	 * The attribute repository.
	 */
	@Mock
	private AttributeRepository mockAttributeRepository;

	/**
	 * The option repository.
	 */
	@Mock
	private OptionRepository mockOptionRepository;

	/**
	 * The contest repository.
	 */
	@Mock
	private ContestRepository mockContestRepository;

	/**
	 * The electoral authority repository.
	 */
	@Mock
	private ElectoralAuthorityRepository mockElectoralAuthorityRepository;

	/**
	 * The ballot repository.
	 */
	@Mock
	private BallotRepository mockBallotRepository;

	/**
	 * The ballot box repository.
	 */
	@Mock
	private BallotBoxRepository mockBallotBoxRepository;

	/**
	 * The voting card set repository.
	 */
	@Mock
	private VotingCardSetRepository mockVotingCardSetRepository;

	/**
	 * The administration authority repository.
	 */
	@Mock
	private AdministrationAuthorityRepository mockAdministrationAuthorityRepository;

	/**
	 * Test save entities.
	 */
	@Test
	public void testSaveEntities() {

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

		/* Execution */
		classUnderTest.saveEntities(electionEvent, new ElectoralAuthority(), new Ballot(), new BallotBox(), new VotingCardSet());

	}

}
