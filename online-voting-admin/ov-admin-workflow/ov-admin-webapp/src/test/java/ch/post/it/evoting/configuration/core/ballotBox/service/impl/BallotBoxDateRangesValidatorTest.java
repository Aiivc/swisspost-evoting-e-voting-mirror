/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.validation.AbstractBindingResult;

import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetService;
import ch.post.it.evoting.configuration.core.commons.error.CustomAbstractBindingResult;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;

/**
 * The Class BallotBoxDateRangesValidatorTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class BallotBoxDateRangesValidatorTest {

	/**
	 * The class under test.
	 */
	private BallotBoxDateRangesValidator classUnderTest;

	/**
	 * The custom abstract binding result.
	 */
	private AbstractBindingResult customAbstractBindingResult;

	/**
	 * The mock locale service.
	 */
	@Mock
	private LocaleService mockLocaleService;

	/**
	 * The mock voting card set service.
	 */
	@Mock
	private VotingCardSetService mockVotingCardSetService;

	@Mock
	private FieldStrictnessValidator mockFieldStrictnessValidator;

	/**
	 * Test validate date valid.
	 */
	@Test
	public void testValidateDateValid() {

		// Preparation
		final String dateStr = "10/07/2010 20:15";
		classUnderTest = new BallotBoxDateRangesValidator(mockLocaleService, mockFieldStrictnessValidator);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectations
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);
		Mockito.when(mockLocaleService.isValidDateString(dateStr, "en-GB")).thenReturn(true);

		// Execution
		classUnderTest.validateDate("dateTo", dateStr, customAbstractBindingResult);

		// Verifications
		assertEquals(0, customAbstractBindingResult.getFieldErrors().size());
	}

	/**
	 * Test validate date invalid 1.
	 */
	@Test
	public void testValidateDateInvalid1() {

		// Preparation
		final String field = "dateTo";
		final String dateStr = "50/07/2010 20:15";
		classUnderTest = new BallotBoxDateRangesValidator(mockLocaleService, mockFieldStrictnessValidator);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectations
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);
		Mockito.when(mockLocaleService.isValidDateString(dateStr, "en-GB")).thenReturn(true);

		// Execution
		classUnderTest.validateDate(field, dateStr, customAbstractBindingResult);

		// Verifications
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("ballotBox." + field + ".invalidFormat", customAbstractBindingResult.getFieldError(field).getCode());
	}

	/**
	 * Test validate date invalid 2.
	 */
	@Test
	public void testValidateDateInvalid2() {

		// Preparation
		final String field = "dateTo";
		final String dateStr = "1/07/2010 10:1";
		classUnderTest = new BallotBoxDateRangesValidator(mockLocaleService, mockFieldStrictnessValidator);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectations
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);
		Mockito.when(mockLocaleService.isValidDateString(dateStr, "en-GB")).thenReturn(false);

		// Execution
		classUnderTest.validateDate(field, dateStr, customAbstractBindingResult);

		// Verifications
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("ballotBox." + field + ".invalidFormat", customAbstractBindingResult.getFieldError(field).getCode());
	}

	/**
	 * Test validate from and to wrong1.
	 *
	 * @throws ParseException
	 */
	@Test
	public void testValidateFromAndToWrong1() throws ParseException {

		// Preparation
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/01/2015 19:15");
		classUnderTest = new BallotBoxDateRangesValidator(mockLocaleService, mockFieldStrictnessValidator);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectations
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		// Execution
		classUnderTest.validateFromAndTo(dateFrom, dateTo, customAbstractBindingResult);

		// Verifications
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("ballotBox.dateTo.before.dateFrom", customAbstractBindingResult.getFieldError("dateTo").getCode());
	}

	/**
	 * Test validate from and to wrong2.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateFromAndToWrong2() throws ParseException {

		// Preparation
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("12/05/2015 10:15");
		classUnderTest = new BallotBoxDateRangesValidator(mockLocaleService, mockFieldStrictnessValidator);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectations
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		// Execution
		classUnderTest.validateFromAndTo(dateFrom, dateTo, customAbstractBindingResult);

		// Verifications
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("ballotBox.dateTo.equals.dateFrom", customAbstractBindingResult.getFieldError("dateTo").getCode());
	}

	@Test
	public void testValidateToAndToWrong1() throws ParseException {

		// Preparation
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateTo1 = df.parse("12/05/2015 10:15");
		final Date dateTo2 = df.parse("12/05/2015 10:14");
		classUnderTest = new BallotBoxDateRangesValidator(mockLocaleService, mockFieldStrictnessValidator);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectations
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		// Execution
		classUnderTest.validateBallotBoxToAndElectionEventTo(dateTo1, dateTo2, "-02:00", customAbstractBindingResult);

		// Verifications
		assertEquals(2, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("ballotBox.dateTo.after.election.dateTo", customAbstractBindingResult.getFieldError("BallotBoxDateTo").getCode());
		final String code = customAbstractBindingResult.getFieldError("ElectionDateTo").getCode();
		assertTrue(code.contains("2015-05-12T08:14"));
	}
}
