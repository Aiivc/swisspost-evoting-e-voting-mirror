/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.data.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.Calendar;
import java.util.Date;

import org.junit.Test;

import ch.post.it.evoting.backoffice.election.information.commons.data.BallotDefaultDataBuilder;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;

/**
 * The Class BallotDefaultDataBuilderImplTest.
 */
public class BallotDefaultDataBuilderImplTest {

	/**
	 * The class under test.
	 */
	private final BallotDefaultDataBuilder classUnderTest = new BallotDefaultDataBuilderImpl();

	/**
	 * Test build ballot.
	 */
	@Test
	public void testBuildBallot() {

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
		electionEvent.setGracePeriod(4444);
		/* Execution */
		final Ballot ballot = classUnderTest.buildBallot(electionEvent, currentDate);

		/* Verification */
		assertNotNull(ballot);
		assertNotNull(ballot.getId());
		assertEquals("Default Ballot Title", ballot.getTitle());
		assertEquals("Default Ballot Alias", ballot.getAlias());
		assertEquals("Default Ballot Description", ballot.getDescription());
		assertEquals(Status.NEW, ballot.getStatus());
		assertEquals(currentDate, ballot.getCreated());
		assertEquals(currentDate, ballot.getLastModified());
		assertEquals(electionEvent, ballot.getElectionEvent());

	}

}
