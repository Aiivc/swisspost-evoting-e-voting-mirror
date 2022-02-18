/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.data.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.Calendar;
import java.util.Date;

import org.junit.Test;

import ch.post.it.evoting.backoffice.election.information.commons.data.BallotBoxDefaultDataBuilder;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;

/**
 * The Class BallotBoxDefaultDataBuilderImplTest.
 */
public class BallotBoxDefaultDataBuilderImplTest {

	/**
	 * The class under test.
	 */
	private final BallotBoxDefaultDataBuilder classUnderTest = new BallotBoxDefaultDataBuilderImpl();

	/**
	 * Test build ballot box.
	 */
	@Test
	public void testBuildBallotBox() {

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
		final BallotBox ballotBox = classUnderTest.buildBallotBox(electionEvent, new ElectoralAuthority(), new Ballot(), currentDate);

		/* Verification */
		assertNotNull(ballotBox);
		assertNotNull(ballotBox.getId());
		assertEquals("Default Ballot Box Title", ballotBox.getTitle());
		assertEquals("Default Ballot Box Alias", ballotBox.getAlias());
		assertEquals("Default Ballot Box Description", ballotBox.getDescription());
		assertEquals(Status.NEW, ballotBox.getStatus());
		assertEquals(currentDate, ballotBox.getCreated());
		assertEquals(currentDate, ballotBox.getLastModified());
		assertEquals(electionEvent, ballotBox.getElectionEvent());
		assertEquals(electionEvent.getDateFrom(), ballotBox.getDateFrom());
		assertEquals(electionEvent.getDateTo(), ballotBox.getDateTo());
		assertNotNull(ballotBox.getElectoralAuthority());
		assertNotNull(ballotBox.getBallot());
	}
}
