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
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectionEventImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.FullElectionEventDataImportRequest;

/**
 * The Class FullElectionEventDataImportValidatorTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class FullElectionEventDataImportValidatorTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final FullElectionEventDataImportValidator classUnderTest = new FullElectionEventDataImportValidator();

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

		final FullElectionEventDataImportRequest fullElectionEventDataImportRequest = new FullElectionEventDataImportRequest();

		// Election Event
		final List<ElectionEventImport> electionEvents = new ArrayList<>();
		final ElectionEventImport electionEventImport = new ElectionEventImport();
		electionEventImport.setDateFrom("2012-12-12 12:12");
		electionEventImport.setDateTo("2013-12-12 12:12");
		electionEventImport.setGracePeriod("5555");
		final List<BallotBoxImport> ballotBoxImports = new ArrayList<>();
		final BallotBoxImport ballotBoxImport = new BallotBoxImport();
		ballotBoxImport.setDateFrom("2012-12-12 12:12");
		ballotBoxImport.setDateTo("2013-12-12 12:12");
		ballotBoxImport.setGracePeriod("4444");

		ballotBoxImports.add(ballotBoxImport);
		electionEventImport.setBallotBoxes(ballotBoxImports);

		electionEvents.add(electionEventImport);
		fullElectionEventDataImportRequest.setElectionEvents(electionEvents);

		/* Execution */
		classUnderTest.validate(fullElectionEventDataImportRequest, errorsHolder);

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

		final FullElectionEventDataImportRequest fullElectionEventDataImportRequest = new FullElectionEventDataImportRequest();

		// Election Event
		final List<ElectionEventImport> electionEvents = new ArrayList<>();
		final ElectionEventImport electionEventImport = new ElectionEventImport();
		electionEventImport.setDateFrom("2012-12-12 12:12");
		electionEventImport.setDateTo("2013-12-12 12:12");
		electionEventImport.setGracePeriod("5555");

		final List<BallotBoxImport> ballotBoxImports = new ArrayList<>();
		final BallotBoxImport ballotBoxImport = new BallotBoxImport();
		ballotBoxImport.setGracePeriod("4444");

		ballotBoxImports.add(ballotBoxImport);
		electionEventImport.setBallotBoxes(ballotBoxImports);

		electionEvents.add(electionEventImport);
		fullElectionEventDataImportRequest.setElectionEvents(electionEvents);

		/* Execution */
		classUnderTest.validate(fullElectionEventDataImportRequest, errorsHolder);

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

		final FullElectionEventDataImportRequest fullElectionEventDataImportRequest = new FullElectionEventDataImportRequest();

		// Election Event
		final List<ElectionEventImport> electionEvents = new ArrayList<>();
		final ElectionEventImport electionEventImport = new ElectionEventImport();
		electionEventImport.setDateFrom("2012-12-12 12:12");
		electionEventImport.setDateTo("2013-12-12 12:12");
		electionEventImport.setGracePeriod("5555");

		final List<BallotBoxImport> ballotBoxImports = new ArrayList<>();
		final BallotBoxImport ballotBoxImport = new BallotBoxImport();
		ballotBoxImport.setDateFrom("invalid");
		ballotBoxImport.setDateTo("invalid");
		ballotBoxImport.setGracePeriod("4444");

		ballotBoxImports.add(ballotBoxImport);
		electionEventImport.setBallotBoxes(ballotBoxImports);

		electionEvents.add(electionEventImport);
		fullElectionEventDataImportRequest.setElectionEvents(electionEvents);

		/* Execution */
		classUnderTest.validate(fullElectionEventDataImportRequest, errorsHolder);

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

		final FullElectionEventDataImportRequest fullElectionEventDataImportRequest = new FullElectionEventDataImportRequest();

		// Election Event
		final List<ElectionEventImport> electionEvents = new ArrayList<>();
		final ElectionEventImport electionEventImport = new ElectionEventImport();
		electionEventImport.setGracePeriod("5555");

		final List<BallotBoxImport> ballotBoxImports = new ArrayList<>();
		final BallotBoxImport ballotBoxImport = new BallotBoxImport();
		ballotBoxImport.setDateFrom("2012-12-12 12:12");
		ballotBoxImport.setDateTo("2013-12-12 12:12");
		ballotBoxImport.setGracePeriod("4444");

		ballotBoxImports.add(ballotBoxImport);
		electionEventImport.setBallotBoxes(ballotBoxImports);

		electionEvents.add(electionEventImport);
		fullElectionEventDataImportRequest.setElectionEvents(electionEvents);

		/* Execution */
		classUnderTest.validate(fullElectionEventDataImportRequest, errorsHolder);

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

		/* Prepation */
		final AbstractBindingResult errorsHolder = ErrorResults.createAbstractBindingResult();

		final FullElectionEventDataImportRequest fullElectionEventDataImportRequest = new FullElectionEventDataImportRequest();

		// Election Event
		final List<ElectionEventImport> electionEvents = new ArrayList<>();
		final ElectionEventImport electionEventImport = new ElectionEventImport();
		electionEventImport.setDateFrom("invalid");
		electionEventImport.setDateTo("invalid");
		electionEventImport.setGracePeriod("5555");

		final List<BallotBoxImport> ballotBoxImports = new ArrayList<>();
		final BallotBoxImport ballotBoxImport = new BallotBoxImport();
		ballotBoxImport.setDateFrom("2012-12-12 12:12");
		ballotBoxImport.setDateTo("2013-12-12 12:12");
		ballotBoxImport.setGracePeriod("4444");

		ballotBoxImports.add(ballotBoxImport);
		electionEventImport.setBallotBoxes(ballotBoxImports);

		electionEvents.add(electionEventImport);
		fullElectionEventDataImportRequest.setElectionEvents(electionEvents);

		/* Execution */
		classUnderTest.validate(fullElectionEventDataImportRequest, errorsHolder);

		/* Verifications */
		assertEquals(2, errorsHolder.getErrorCount());
		assertEquals("election.event.dateFrom.invalid", errorsHolder.getFieldErrors("dateFrom").get(0).getCode());
		assertEquals("election.event.dateTo.invalid", errorsHolder.getFieldErrors("dateTo").get(0).getCode());
	}

	/**
	 * Test validate not number grace period
	 */
	@Test
	public void testValidateNotNumberEEGracePeriod() {

		/* Preparation */
		final AbstractBindingResult errorsHolder = ErrorResults.createAbstractBindingResult();

		final FullElectionEventDataImportRequest fullElectionEventDataImportRequest = new FullElectionEventDataImportRequest();

		// Election Event
		final List<ElectionEventImport> electionEvents = new ArrayList<>();
		final ElectionEventImport electionEventImport = new ElectionEventImport();
		electionEventImport.setDateFrom("2012-12-12 12:12");
		electionEventImport.setDateTo("2013-12-12 12:12");
		electionEventImport.setGracePeriod("invalid");

		final List<BallotBoxImport> ballotBoxImports = new ArrayList<>();
		final BallotBoxImport ballotBoxImport = new BallotBoxImport();
		ballotBoxImport.setDateFrom("2012-12-12 12:12");
		ballotBoxImport.setDateTo("2013-12-12 12:12");
		ballotBoxImport.setGracePeriod("4444");

		ballotBoxImports.add(ballotBoxImport);
		electionEventImport.setBallotBoxes(ballotBoxImports);

		electionEvents.add(electionEventImport);
		fullElectionEventDataImportRequest.setElectionEvents(electionEvents);

		/* Execution */
		classUnderTest.validate(fullElectionEventDataImportRequest, errorsHolder);

		/* Verifications */
		assertEquals(1, errorsHolder.getErrorCount());
		assertEquals("electionEvent.gracePeriod.notNumberOrNumberOutOfLimits", errorsHolder.getFieldErrors("gracePeriod").get(0).getCode());

	}

	/**
	 * Test validate empty grace period
	 */
	@Test
	public void testValidateEmptyEEGracePeriod() {

		/* Preparation */
		final AbstractBindingResult errorsHolder = ErrorResults.createAbstractBindingResult();

		final FullElectionEventDataImportRequest fullElectionEventDataImportRequest = new FullElectionEventDataImportRequest();

		// Election Event
		final List<ElectionEventImport> electionEvents = new ArrayList<>();
		final ElectionEventImport electionEventImport = new ElectionEventImport();
		electionEventImport.setDateFrom("2012-12-12 12:12");
		electionEventImport.setDateTo("2013-12-12 12:12");
		electionEventImport.setGracePeriod("");

		final List<BallotBoxImport> ballotBoxImports = new ArrayList<>();
		final BallotBoxImport ballotBoxImport = new BallotBoxImport();
		ballotBoxImport.setDateFrom("2012-12-12 12:12");
		ballotBoxImport.setDateTo("2013-12-12 12:12");
		ballotBoxImport.setGracePeriod("4444");

		ballotBoxImports.add(ballotBoxImport);
		electionEventImport.setBallotBoxes(ballotBoxImports);

		electionEvents.add(electionEventImport);
		fullElectionEventDataImportRequest.setElectionEvents(electionEvents);

		/* Execution */
		classUnderTest.validate(fullElectionEventDataImportRequest, errorsHolder);

		/* Verifications */
		assertEquals(1, errorsHolder.getErrorCount());
		assertEquals("electionEvent.gracePeriod.empty", errorsHolder.getFieldErrors("gracePeriod").get(0).getCode());

	}

	/**
	 * Test validate null BB grace period
	 */
	@Test
	public void testValidateNullBBGracePeriod() {

		/* Preparation */
		final AbstractBindingResult errorsHolder = ErrorResults.createAbstractBindingResult();

		final FullElectionEventDataImportRequest fullElectionEventDataImportRequest = new FullElectionEventDataImportRequest();

		// Election Event
		final List<ElectionEventImport> electionEvents = new ArrayList<>();
		final ElectionEventImport electionEventImport = new ElectionEventImport();
		electionEventImport.setDateFrom("2012-12-12 12:12");
		electionEventImport.setDateTo("2013-12-12 12:12");
		electionEventImport.setGracePeriod("5555");

		final List<BallotBoxImport> ballotBoxImports = new ArrayList<>();
		final BallotBoxImport ballotBoxImport = new BallotBoxImport();
		ballotBoxImport.setDateFrom("2012-12-12 12:12");
		ballotBoxImport.setDateTo("2013-12-12 12:12");
		ballotBoxImport.setGracePeriod(null);

		ballotBoxImports.add(ballotBoxImport);
		electionEventImport.setBallotBoxes(ballotBoxImports);

		electionEvents.add(electionEventImport);
		fullElectionEventDataImportRequest.setElectionEvents(electionEvents);

		/* Execution */
		classUnderTest.validate(fullElectionEventDataImportRequest, errorsHolder);

		/* Verifications */
		assertEquals(0, errorsHolder.getErrorCount());
		assertEquals("5555", ballotBoxImport.getGracePeriod());

	}

	/**
	 * Test validate bb grace period is not a number
	 */
	@Test
	public void testValidateNotNumberBBGracePeriod() {

		/* Preparation */
		final AbstractBindingResult errorsHolder = ErrorResults.createAbstractBindingResult();

		final FullElectionEventDataImportRequest fullElectionEventDataImportRequest = new FullElectionEventDataImportRequest();

		// Election Event
		final List<ElectionEventImport> electionEvents = new ArrayList<>();
		final ElectionEventImport electionEventImport = new ElectionEventImport();
		electionEventImport.setDateFrom("2012-12-12 12:12");
		electionEventImport.setDateTo("2013-12-12 12:12");
		electionEventImport.setGracePeriod("5555");

		final List<BallotBoxImport> ballotBoxImports = new ArrayList<>();
		final BallotBoxImport ballotBoxImport = new BallotBoxImport();
		ballotBoxImport.setDateFrom("2012-12-12 12:12");
		ballotBoxImport.setDateTo("2013-12-12 12:12");
		ballotBoxImport.setGracePeriod("invalid");

		ballotBoxImports.add(ballotBoxImport);
		electionEventImport.setBallotBoxes(ballotBoxImports);

		electionEvents.add(electionEventImport);
		fullElectionEventDataImportRequest.setElectionEvents(electionEvents);

		/* Execution */
		classUnderTest.validate(fullElectionEventDataImportRequest, errorsHolder);

		/* Verifications */
		assertEquals(1, errorsHolder.getErrorCount());
		assertEquals("ballotBox.gracePeriod.notNumberOrNumberOutOfLimits", errorsHolder.getFieldErrors("gracePeriod").get(0).getCode());

	}

	/**
	 * Test validate wrong number grace period
	 */
	@Test
	public void testValidateNumberOutOfRangeEEGracePeriod() {

		/* Preparation */
		final AbstractBindingResult errorsHolder = ErrorResults.createAbstractBindingResult();

		final FullElectionEventDataImportRequest fullElectionEventDataImportRequest = new FullElectionEventDataImportRequest();

		// Election Event
		final List<ElectionEventImport> electionEvents = new ArrayList<>();
		final ElectionEventImport electionEventImport = new ElectionEventImport();
		electionEventImport.setDateFrom("2012-12-12 12:12");
		electionEventImport.setDateTo("2013-12-12 12:12");
		electionEventImport.setGracePeriod("-1");

		final List<BallotBoxImport> ballotBoxImports = new ArrayList<>();
		final BallotBoxImport ballotBoxImport = new BallotBoxImport();
		ballotBoxImport.setDateFrom("2012-12-12 12:12");
		ballotBoxImport.setDateTo("2013-12-12 12:12");
		ballotBoxImport.setGracePeriod("4444");

		ballotBoxImports.add(ballotBoxImport);
		electionEventImport.setBallotBoxes(ballotBoxImports);

		electionEvents.add(electionEventImport);
		fullElectionEventDataImportRequest.setElectionEvents(electionEvents);

		/* Execution */
		classUnderTest.validate(fullElectionEventDataImportRequest, errorsHolder);

		/* Verifications */
		assertEquals(1, errorsHolder.getErrorCount());
		assertEquals("electionEvent.gracePeriod.lessThanMinimum", errorsHolder.getFieldErrors("gracePeriod").get(0).getCode());

	}

	/**
	 * Test validate wrong number grace period
	 */
	@Test
	public void testValidateNumberOutOfRangeBBGracePeriod() {

		/* Preparation */
		final AbstractBindingResult errorsHolder = ErrorResults.createAbstractBindingResult();

		final FullElectionEventDataImportRequest fullElectionEventDataImportRequest = new FullElectionEventDataImportRequest();

		// Election Event
		final List<ElectionEventImport> electionEvents = new ArrayList<>();
		final ElectionEventImport electionEventImport = new ElectionEventImport();
		electionEventImport.setDateFrom("2012-12-12 12:12");
		electionEventImport.setDateTo("2013-12-12 12:12");
		electionEventImport.setGracePeriod("5555");

		final List<BallotBoxImport> ballotBoxImports = new ArrayList<>();
		final BallotBoxImport ballotBoxImport = new BallotBoxImport();
		ballotBoxImport.setDateFrom("2012-12-12 12:12");
		ballotBoxImport.setDateTo("2013-12-12 12:12");
		ballotBoxImport.setGracePeriod("-1");

		ballotBoxImports.add(ballotBoxImport);
		electionEventImport.setBallotBoxes(ballotBoxImports);

		electionEvents.add(electionEventImport);
		fullElectionEventDataImportRequest.setElectionEvents(electionEvents);

		/* Execution */
		classUnderTest.validate(fullElectionEventDataImportRequest, errorsHolder);

		/* Verifications */
		assertEquals(1, errorsHolder.getErrorCount());
		assertEquals("ballotBox.gracePeriod.lessThanMinimum", errorsHolder.getFieldErrors("gracePeriod").get(0).getCode());

	}

	/**
	 * Test validate empty bb grace period.
	 */
	@Test
	public void testValidateEmptyBBGracePeriod() {

		/* Preparation */
		final AbstractBindingResult errorsHolder = ErrorResults.createAbstractBindingResult();

		final FullElectionEventDataImportRequest fullElectionEventDataImportRequest = new FullElectionEventDataImportRequest();

		// Election Event
		final List<ElectionEventImport> electionEvents = new ArrayList<>();
		final ElectionEventImport electionEventImport = new ElectionEventImport();
		electionEventImport.setDateFrom("2012-12-12 12:12");
		electionEventImport.setDateTo("2013-12-12 12:12");
		electionEventImport.setGracePeriod("5555");

		final List<BallotBoxImport> ballotBoxImports = new ArrayList<>();
		final BallotBoxImport ballotBoxImport = new BallotBoxImport();
		ballotBoxImport.setDateFrom("2012-12-12 12:12");
		ballotBoxImport.setDateTo("2013-12-12 12:12");
		// election event is set
		ballotBoxImport.setGracePeriod("");

		ballotBoxImports.add(ballotBoxImport);
		electionEventImport.setBallotBoxes(ballotBoxImports);

		electionEvents.add(electionEventImport);
		fullElectionEventDataImportRequest.setElectionEvents(electionEvents);

		/* Execution */
		classUnderTest.validate(fullElectionEventDataImportRequest, errorsHolder);

		/* Verifications */
		assertEquals(0, errorsHolder.getErrorCount());
		assertEquals("5555", ballotBoxImport.getGracePeriod());

	}

	/**
	 * Test validate bb grace period is bigger than election event grace period
	 */
	@Test
	public void testValidateBBGracePeriodBiggerThanEEGracePeriod() {

		/* Preparation */
		final AbstractBindingResult errorsHolder = ErrorResults.createAbstractBindingResult();

		final FullElectionEventDataImportRequest fullElectionEventDataImportRequest = new FullElectionEventDataImportRequest();

		// Election Event
		final List<ElectionEventImport> electionEvents = new ArrayList<>();
		final ElectionEventImport electionEventImport = new ElectionEventImport();
		electionEventImport.setDateFrom("2012-12-12 12:12");
		electionEventImport.setDateTo("2013-12-12 12:12");
		electionEventImport.setGracePeriod("5555");

		final List<BallotBoxImport> ballotBoxImports = new ArrayList<>();
		final BallotBoxImport ballotBoxImport = new BallotBoxImport();
		ballotBoxImport.setDateFrom("2012-12-12 12:12");
		ballotBoxImport.setDateTo("2013-12-12 12:12");
		ballotBoxImport.setGracePeriod("6666");

		ballotBoxImports.add(ballotBoxImport);
		electionEventImport.setBallotBoxes(ballotBoxImports);

		electionEvents.add(electionEventImport);
		fullElectionEventDataImportRequest.setElectionEvents(electionEvents);

		/* Execution */
		classUnderTest.validate(fullElectionEventDataImportRequest, errorsHolder);

		/* Verifications */
		assertEquals(1, errorsHolder.getErrorCount());
		assertEquals("ballotBox.gracePeriod.longerThanElectionEventGracePeriod", errorsHolder.getFieldErrors("gracePeriod").get(0).getCode());

	}

}
