/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.validation.AbstractBindingResult;

import ch.post.it.evoting.configuration.core.commons.error.ErrorResults;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.BallotBoxImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectionEventConfigDataImportRequest;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectionEventImport;

/**
 * The class ElectionEventConfigImportValidatorTest
 */
@RunWith(MockitoJUnitRunner.class)
public class ElectionEventConfigImportValidatorTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ElectionEventConfigDataImportValidator classUnderTest = new ElectionEventConfigDataImportValidator();

	/**
	 * The mock import entity ids validator.
	 */
	@Mock
	private ImportEntityIdsValidator mockImportEntityIdsValidator;

	/**
	 * Test validate happy path.
	 */
	@Test
	public void testValidateHappyPath() {

		/* Prepation */
		final AbstractBindingResult errorsHolder = ErrorResults.createAbstractBindingResult();

		final ElectionEventConfigDataImportRequest electionEventConfigDataImportRequest = new ElectionEventConfigDataImportRequest();

		// Election Event
		final List<ElectionEventImport> electionEvents = new ArrayList<ElectionEventImport>();
		final ElectionEventImport electionEventImport = new ElectionEventImport();
		electionEventImport.setDateFrom("2012-12-12 12:12");
		electionEventImport.setDateTo("2013-12-12 12:12");
		electionEventImport.setGracePeriod("5555");

		final List<BallotBoxImport> ballotBoxImports = new ArrayList<BallotBoxImport>();
		final BallotBoxImport ballotBoxImport = new BallotBoxImport();
		ballotBoxImport.setDateFrom("2012-12-12 12:12");
		ballotBoxImport.setDateTo("2013-12-12 12:12");
		ballotBoxImport.setGracePeriod("4444");

		ballotBoxImports.add(ballotBoxImport);
		electionEventImport.setBallotBoxes(ballotBoxImports);

		electionEvents.add(electionEventImport);
		electionEventConfigDataImportRequest.setElectionEvents(electionEvents);

		/* Execution */
		classUnderTest.validate(electionEventConfigDataImportRequest, errorsHolder);

		/* Verifications */
		assertEquals(0, errorsHolder.getErrorCount());
	}

	/**
	 * Test validate null bb dates.
	 */
	@Test
	public void testValidateNullBBDates() {

		/* Prepation */
		final AbstractBindingResult errorsHolder = ErrorResults.createAbstractBindingResult();

		final ElectionEventConfigDataImportRequest electionEventConfigDataImportRequest = new ElectionEventConfigDataImportRequest();

		// Election Event
		final List<ElectionEventImport> electionEvents = new ArrayList<ElectionEventImport>();
		final ElectionEventImport electionEventImport = new ElectionEventImport();
		electionEventImport.setDateFrom("2012-12-12 12:12");
		electionEventImport.setDateTo("2013-12-12 12:12");
		electionEventImport.setGracePeriod("5555");

		final List<BallotBoxImport> ballotBoxImports = new ArrayList<BallotBoxImport>();
		final BallotBoxImport ballotBoxImport = new BallotBoxImport();

		ballotBoxImports.add(ballotBoxImport);
		electionEventImport.setBallotBoxes(ballotBoxImports);

		electionEvents.add(electionEventImport);
		electionEventConfigDataImportRequest.setElectionEvents(electionEvents);

		/* Execution */
		classUnderTest.validate(electionEventConfigDataImportRequest, errorsHolder);

		/* Verifications */
		assertEquals(2, errorsHolder.getErrorCount());
		assertEquals("ballotBox.dateFrom.null", errorsHolder.getFieldErrors("dateFrom").get(0).getCode());
		assertEquals("ballotBox.dateTo.null", errorsHolder.getFieldErrors("dateTo").get(0).getCode());
	}

	/**
	 * Test validate invalid bb dates.
	 */
	@Test
	public void testValidateInvalidBBDates() {

		/* Prepation */
		final AbstractBindingResult errorsHolder = ErrorResults.createAbstractBindingResult();

		final ElectionEventConfigDataImportRequest electionEventConfigDataImportRequest = new ElectionEventConfigDataImportRequest();

		// Election Event
		final List<ElectionEventImport> electionEvents = new ArrayList<ElectionEventImport>();
		final ElectionEventImport electionEventImport = new ElectionEventImport();
		electionEventImport.setDateFrom("2012-12-12 12:12");
		electionEventImport.setDateTo("2013-12-12 12:12");
		electionEventImport.setGracePeriod("5555");
		final List<BallotBoxImport> ballotBoxImports = new ArrayList<BallotBoxImport>();
		final BallotBoxImport ballotBoxImport = new BallotBoxImport();
		ballotBoxImport.setDateFrom("invalid");
		ballotBoxImport.setDateTo("invalid");
		ballotBoxImport.setGracePeriod("4444");

		ballotBoxImports.add(ballotBoxImport);
		electionEventImport.setBallotBoxes(ballotBoxImports);

		electionEvents.add(electionEventImport);
		electionEventConfigDataImportRequest.setElectionEvents(electionEvents);

		/* Execution */
		classUnderTest.validate(electionEventConfigDataImportRequest, errorsHolder);

		/* Verifications */
		assertEquals(2, errorsHolder.getErrorCount());
		assertEquals("ballotBox.dateFrom.invalid", errorsHolder.getFieldErrors("dateFrom").get(0).getCode());
		assertEquals("ballotBox.dateTo.invalid", errorsHolder.getFieldErrors("dateTo").get(0).getCode());
	}

	/**
	 * Test validate ee null dates.
	 */
	@Test
	public void testValidateEENullDates() {

		/* Prepation */
		final AbstractBindingResult errorsHolder = ErrorResults.createAbstractBindingResult();

		final ElectionEventConfigDataImportRequest electionEventConfigDataImportRequest = new ElectionEventConfigDataImportRequest();

		// Election Event
		final List<ElectionEventImport> electionEvents = new ArrayList<ElectionEventImport>();
		final ElectionEventImport electionEventImport = new ElectionEventImport();

		final List<BallotBoxImport> ballotBoxImports = new ArrayList<BallotBoxImport>();
		final BallotBoxImport ballotBoxImport = new BallotBoxImport();
		ballotBoxImport.setDateFrom("2012-12-12 12:12");
		ballotBoxImport.setDateTo("2013-12-12 12:12");
		ballotBoxImport.setGracePeriod("4444");
		ballotBoxImports.add(ballotBoxImport);
		electionEventImport.setBallotBoxes(ballotBoxImports);
		electionEventImport.setGracePeriod("5555");

		electionEvents.add(electionEventImport);
		electionEventConfigDataImportRequest.setElectionEvents(electionEvents);

		/* Execution */
		classUnderTest.validate(electionEventConfigDataImportRequest, errorsHolder);

		/* Verifications */
		assertEquals(2, errorsHolder.getErrorCount());
		assertEquals("election.event.dateFrom.null", errorsHolder.getFieldErrors("dateFrom").get(0).getCode());
		assertEquals("election.event.dateTo.null", errorsHolder.getFieldErrors("dateTo").get(0).getCode());

	}

	/**
	 * Test validate invalid ee dates.
	 */
	@Test
	public void testValidateInvalidEEDates() {

		/* Preparation */
		final AbstractBindingResult errorsHolder = ErrorResults.createAbstractBindingResult();

		final ElectionEventConfigDataImportRequest electionEventConfigDataImportRequest = new ElectionEventConfigDataImportRequest();

		// Election Event
		final List<ElectionEventImport> electionEvents = new ArrayList<ElectionEventImport>();
		final ElectionEventImport electionEventImport = new ElectionEventImport();
		electionEventImport.setDateFrom("invalid");
		electionEventImport.setDateTo("invalid");
		electionEventImport.setGracePeriod("5555");

		final List<BallotBoxImport> ballotBoxImports = new ArrayList<BallotBoxImport>();
		final BallotBoxImport ballotBoxImport = new BallotBoxImport();
		ballotBoxImport.setDateFrom("2012-12-12 12:12");
		ballotBoxImport.setDateTo("2013-12-12 12:12");
		ballotBoxImport.setGracePeriod("4444");

		ballotBoxImports.add(ballotBoxImport);
		electionEventImport.setBallotBoxes(ballotBoxImports);

		electionEvents.add(electionEventImport);
		electionEventConfigDataImportRequest.setElectionEvents(electionEvents);

		/* Execution */
		classUnderTest.validate(electionEventConfigDataImportRequest, errorsHolder);

		/* Verifications */
		assertEquals(2, errorsHolder.getErrorCount());
		assertEquals("election.event.dateFrom.invalid", errorsHolder.getFieldErrors("dateFrom").get(0).getCode());
		assertEquals("election.event.dateTo.invalid", errorsHolder.getFieldErrors("dateTo").get(0).getCode());
	}
}
