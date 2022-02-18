/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.data.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.Calendar;
import java.util.Date;

import org.junit.Test;

import ch.post.it.evoting.backoffice.election.information.commons.data.VotingCardSetDefaultDataBuilder;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;

/**
 * The Class VotingCardSetDefaultDataBuilderImplTest.
 */
public class VotingCardSetDefaultDataBuilderImplTest {

	/**
	 * The class under test.
	 */
	private final VotingCardSetDefaultDataBuilder classUnderTest = new VotingCardSetDefaultDataBuilderImpl();

	/**
	 * Test build voting card set.
	 */
	@Test
	public void testBuildVotingCardSet() {

		/* Preparation */
		final Calendar now = Calendar.getInstance();
		final Date currentDate = now.getTime();

		final Tenant tenant = new Tenant();
		tenant.setId("T1");
		tenant.setName("Nikos");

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
		electionEvent.setGracePeriod(5555);
		/* Execution */
		final VotingCardSet votingCardSet = classUnderTest.buildVotingCardSet(electionEvent, new BallotBox(), currentDate);

		/* Verification */
		assertNotNull(votingCardSet);
		assertNotNull(votingCardSet.getId());
		assertEquals("Default Voting Card Set Title", votingCardSet.getTitle());
		assertEquals("Default VCS Alias", votingCardSet.getAlias());
		assertEquals("Default Voting Card Set Description", votingCardSet.getDescription());
		assertEquals(Status.NEW, votingCardSet.getStatus());
		assertEquals(currentDate, votingCardSet.getCreated());
		assertEquals(currentDate, votingCardSet.getLastModified());
		assertEquals(electionEvent, votingCardSet.getElectionEvent());
		assertEquals(new Integer(2), votingCardSet.getRequestedVotingCardsNumber());
		assertNotNull(votingCardSet.getBallotBox());

	}

}
