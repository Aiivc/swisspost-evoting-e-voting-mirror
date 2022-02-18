/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.election.event.rest.resource.assembly;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.Calendar;
import java.util.Locale;

import org.junit.Test;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.ElectionEventListResource;

/**
 * The Class ElectionEventResourceAssemblyTest.
 */
public class ElectionEventListResourceAssemblyTest {

	/**
	 * The class under test.
	 */
	private final ElectionEventListResourceAssembly classUnderTest = new ElectionEventListResourceAssembly(Locale.UK);

	/**
	 * Test to resource happy path1.
	 */
	@Test
	public void testToResourceHappyPath1() {

		/* Preparation */
		final ElectionEventData electionEventData = buildNormalElectionEventData();

		/* Execution */
		final ElectionEventListResource result = classUnderTest.toResource(electionEventData);

		/* Verification */
		assertNotNull(result);
		assertEquals("alias", result.getEntities().get(0).getAlias());
		assertEquals("desc", result.getEntities().get(0).getDescription());
		assertEquals("100", result.getEntities().get(0).getResourceId());
		assertEquals("title", result.getEntities().get(0).getTitle());
		assertEquals("New", result.getEntities().get(0).getStatus());
		assertNotNull(result.getEntities().get(0).getModificationDate());
		assertEquals("15/01/2015", result.getEntities().get(0).getDateFrom());
		assertEquals("15:22", result.getEntities().get(0).getTimeFrom());
		assertEquals("15/01/2015", result.getEntities().get(0).getDateTo());
		assertEquals("15:22", result.getEntities().get(0).getTimeTo());
	}

	/**
	 * Test to resource with errors test1.
	 */
	@Test
	public void testToResourceWithErrorsTest1() {

		/* Preparation */
		final ElectionEventData electionEventData = buildElectionEventDataWithErrors();

		/* Execution */
		final ElectionEventListResource result = classUnderTest.toResource(electionEventData);

		/* Verification */
		assertNotNull(result);
		assertEquals(1, result.getErrors().size());
	}

	/**
	 * Builds the normal election event data.
	 *
	 * @return the election event data
	 */
	private ElectionEventData buildNormalElectionEventData() {
		final ElectionEventData electionEventData = new ElectionEventData();
		final Calendar testDate = Calendar.getInstance();
		testDate.set(2015, 0, 15, 15, 22);
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setAlias("alias");
		electionEvent.setCreated(testDate.getTime());
		electionEvent.setDateFrom(testDate.getTime());
		electionEvent.setDateTo(testDate.getTime());
		electionEvent.setDescription("desc");
		electionEvent.setId("100");
		electionEvent.setLastModified(testDate.getTime());
		electionEvent.setStatus(Status.NEW);
		electionEvent.setTitle("title");
		electionEvent.setGracePeriod(5555);
		electionEventData.getElectionEvents().add(electionEvent);
		return electionEventData;
	}

	/**
	 * Builds the election event data with errors.
	 *
	 * @return the election event data
	 */
	private ElectionEventData buildElectionEventDataWithErrors() {
		final ElectionEventData electionEventData = new ElectionEventData();
		final ResponseError responseError = new ResponseError();
		responseError.setResource("ElectionEvent");
		responseError.setField("errorField");
		responseError.setCode("election.event.id.field.not.supported");
		electionEventData.getErrors().add(responseError);

		return electionEventData;
	}

}
