/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Matchers.anyString;
import static org.powermock.reflect.Whitebox.setInternalState;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.validation.AbstractBindingResult;
import org.springframework.validation.FieldError;

import ch.post.it.evoting.backoffice.election.information.authority.service.ElectoralAuthorityService;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.ElectoralAuthorityData;
import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotService;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotData;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxData;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.CreateUpdateBallotBoxRequest;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetService;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.VotingCardSetData;
import ch.post.it.evoting.configuration.core.commons.error.CustomAbstractBindingResult;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;
import ch.post.it.evoting.configuration.core.commons.validation.TimeZoneOffset;

/**
 * The Class BallotBoxDataValidatorTest.
 */
public class BallotBoxDataValidatorTest {

	/**
	 * The request data.
	 */
	private CreateUpdateBallotBoxRequest requestData;

	/**
	 * The custom abstract binding result.
	 */
	private AbstractBindingResult customAbstractBindingResult;

	/**
	 * The class under test.
	 */
	private BallotBoxDataValidator classUnderTest;

	/**
	 * The mock election event service.
	 */
	@Mock
	private ElectionEventService mockElectionEventService;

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

	/**
	 * The mock ballot service.
	 */
	@Mock
	private BallotService mockBallotService;

	/**
	 * The mock electoral authority service.
	 */
	@Mock
	private ElectoralAuthorityService mockElectoralAuthorityService;

	/**
	 * The mock ballot box date ranges validator.
	 */
	@Mock
	private BallotBoxDateRangesValidator mockBallotBoxDateRangesValidator;

	/**
	 * The mock ballot box service.
	 */
	@Mock
	private BallotBoxService mockBallotBoxService;

	/**
	 * The mock ballot box bindings validator.
	 */
	@Mock
	private BallotBoxBindingsValidator mockBallotBoxBindingsValidator;

	/**
	 * The mock field strictness validator.
	 */
	@Mock
	private FieldStrictnessValidator mockFieldStrictnessValidator;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test validate without errors.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithoutErrors() throws ParseException {
		// Preparation
		final String electionEventId = "1";

		requestData = new CreateUpdateBallotBoxRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setTimeZone("+04:00");
		requestData.setDateFrom("22/05/2015 10:15");
		requestData.setDateTo("15/06/2015 19:15");
		requestData.setGracePeriod("4444");
		requestData.setElectionEventId(electionEventId);
		requestData.setTest("false");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEvent.setGracePeriod(5555);
		electionEvent.setTimeZone("+00:00");
		electionEventData.getElectionEvents().add(electionEvent);

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "ballotBoxDateRangesValidator", mockBallotBoxDateRangesValidator);

		// Expectations
		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject()))
				.thenReturn(dateFrom);

		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject())).thenReturn(dateTo);

		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		Mockito.when(mockLocaleService.isValidDateString(anyString(), anyString())).thenReturn(true);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult, electionEventData);

		// Verifications
		assertEquals(0, customAbstractBindingResult.getFieldErrors().size());
	}

	/**
	 * Test validate without errors null from date.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithoutErrorsNullFromDate() throws ParseException {
		// Preparation
		final String electionEventId = "1";

		requestData = new CreateUpdateBallotBoxRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setTimeZone("+04:00");
		requestData.setDateFrom("22/05/2015 10:15");
		requestData.setDateTo("15/07/2015 19:15");
		requestData.setElectionEventId(electionEventId);
		requestData.setTest("false");
		requestData.setGracePeriod("4444");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("22/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEvent.setGracePeriod(5555);
		electionEventData.getElectionEvents().add(electionEvent);

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "ballotBoxDateRangesValidator", mockBallotBoxDateRangesValidator);

		// Expectations
		Mockito.when(mockBallotBoxDateRangesValidator.validateDate("dateFrom", "22/05/2015 10:15", customAbstractBindingResult)).thenReturn(null);

		Mockito.when(mockBallotBoxDateRangesValidator.validateDate("dateTo", "15/07/2015 19:15", customAbstractBindingResult)).thenReturn(dateTo);

		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult, electionEventData);

		// Verifications
		Mockito.verify(mockBallotBoxDateRangesValidator).validateDate("dateFrom", "22/05/2015 10:15", customAbstractBindingResult);

		Mockito.verify(mockBallotBoxDateRangesValidator).validateDate("dateTo", "15/07/2015 19:15", customAbstractBindingResult);

		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
	}

	/**
	 * Test validate without errors null to date.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithoutErrorsNullToDate() throws ParseException {
		// Preparation
		final String electionEventId = "1";

		requestData = new CreateUpdateBallotBoxRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setTimeZone("+04:00");
		requestData.setDateFrom("22/05/2015 10:15");
		requestData.setDateTo("15/07/2015 19:15");
		requestData.setElectionEventId(electionEventId);
		requestData.setTest("false");
		requestData.setGracePeriod("4444");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("22/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEvent.setGracePeriod(5555);
		electionEventData.getElectionEvents().add(electionEvent);

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "ballotBoxDateRangesValidator", mockBallotBoxDateRangesValidator);

		// Expectations
		Mockito.when(mockBallotBoxDateRangesValidator.validateDate("dateFrom", "22/05/2015 10:15", customAbstractBindingResult)).thenReturn(dateFrom);

		Mockito.when(mockBallotBoxDateRangesValidator.validateDate("dateTo", "15/07/2015 19:15", customAbstractBindingResult)).thenReturn(null);

		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult, electionEventData);

		// Verifications
		Mockito.verify(mockBallotBoxDateRangesValidator).validateDate("dateFrom", "22/05/2015 10:15", customAbstractBindingResult);

		Mockito.verify(mockBallotBoxDateRangesValidator).validateDate("dateTo", "15/07/2015 19:15", customAbstractBindingResult);

		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
	}

	/**
	 * Test validate without errors test ballot box true.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithoutErrorsTestBallotBoxTrue() throws ParseException {
		// Preparation
		final String electionEventId = "1";

		requestData = new CreateUpdateBallotBoxRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setTimeZone("+04:00");
		requestData.setDateFrom("22/05/2015 10:15");
		requestData.setDateTo("15/06/2015 19:15");
		requestData.setElectionEventId(electionEventId);
		requestData.setTest("true");
		requestData.setGracePeriod("4444");
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEvent.setGracePeriod(5555);
		electionEvent.setTimeZone("+00:00");
		electionEventData.getElectionEvents().add(electionEvent);

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "ballotBoxDateRangesValidator", mockBallotBoxDateRangesValidator);

		// Expectations
		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject()))
				.thenReturn(dateFrom);

		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject())).thenReturn(dateTo);
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);
		Mockito.when(mockLocaleService.isValidDateString(anyString(), anyString())).thenReturn(true);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult, electionEventData);

		// Verifications
		assertEquals(0, customAbstractBindingResult.getFieldErrors().size());
	}

	/**
	 * Test validate null BB grace period.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateNullBBGracePeriod() throws ParseException {
		// Preparation
		final String electionEventId = "1";

		requestData = new CreateUpdateBallotBoxRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setTimeZone("+04:00");
		requestData.setDateFrom("22/05/2015 10:15");
		requestData.setDateTo("15/06/2015 19:15");
		requestData.setElectionEventId(electionEventId);
		requestData.setTest("true");

		/*
		 * if bb grace period is set to null, then it's assigned the election event one in
		 * FullElectionEventDataImportProxy. In this test should appear an error
		 */

		requestData.setGracePeriod(null);
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEvent.setGracePeriod(5555);
		electionEvent.setTimeZone("+00:00");
		electionEventData.getElectionEvents().add(electionEvent);

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "ballotBoxDateRangesValidator", mockBallotBoxDateRangesValidator);

		// Expectations
		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject()))
				.thenReturn(dateFrom);

		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject())).thenReturn(dateTo);
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);
		Mockito.when(mockLocaleService.isValidDateString(anyString(), anyString())).thenReturn(true);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult, electionEventData);

		// Verifications
		assertEquals("ballotBox.gracePeriod.null", customAbstractBindingResult.getFieldErrors("gracePeriod").get(0).getCode());
	}

	/**
	 * Test validate empty BB grace period.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateEmptyBBGracePeriod() throws ParseException {
		// Preparation
		final String electionEventId = "1";

		requestData = new CreateUpdateBallotBoxRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setTimeZone("+04:00");
		requestData.setDateFrom("22/05/2015 10:15");
		requestData.setDateTo("15/06/2015 19:15");
		requestData.setElectionEventId(electionEventId);
		requestData.setTest("true");
		requestData.setGracePeriod("");
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEvent.setGracePeriod(5555);
		electionEvent.setTimeZone("+00:00");
		electionEventData.getElectionEvents().add(electionEvent);

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "ballotBoxDateRangesValidator", mockBallotBoxDateRangesValidator);

		// Expectations
		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject()))
				.thenReturn(dateFrom);

		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject())).thenReturn(dateTo);
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);
		Mockito.when(mockLocaleService.isValidDateString(anyString(), anyString())).thenReturn(true);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult, electionEventData);

		// Verifications
		assertEquals("ballotBox.gracePeriod.empty", customAbstractBindingResult.getFieldErrors("gracePeriod").get(0).getCode());
	}

	/**
	 * Test validate empty BB grace period.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateBBGracePeriodBiggerThanEEGracePeriod() throws ParseException {
		// Preparation
		final String electionEventId = "1";

		requestData = new CreateUpdateBallotBoxRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setTimeZone("+04:00");
		requestData.setDateFrom("22/05/2015 10:15");
		requestData.setDateTo("15/06/2015 19:15");
		requestData.setElectionEventId(electionEventId);
		requestData.setTest("true");
		requestData.setGracePeriod("6666");
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEvent.setGracePeriod(5555);
		electionEvent.setTimeZone("+00:00");
		electionEventData.getElectionEvents().add(electionEvent);

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "ballotBoxDateRangesValidator", mockBallotBoxDateRangesValidator);

		// Expectations
		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject()))
				.thenReturn(dateFrom);

		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject())).thenReturn(dateTo);
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);
		Mockito.when(mockLocaleService.isValidDateString(anyString(), anyString())).thenReturn(true);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult, electionEventData);

		// Verifications
		assertEquals("ballotBox.gracePeriod.longerThanElectionEventGracePeriod",
				customAbstractBindingResult.getFieldErrors("ballotBoxGracePeriod").get(0).getCode());
	}

	/**
	 * Test validate without errors test ballot box false.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithoutErrorsTestBallotBoxFalse() throws ParseException {
		// Preparation
		final String electionEventId = "1";

		requestData = new CreateUpdateBallotBoxRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setTimeZone("+04:00");
		requestData.setDateFrom("22/05/2015 10:15");
		requestData.setDateTo("15/06/2015 19:15");
		requestData.setElectionEventId(electionEventId);
		requestData.setTest("false");
		requestData.setGracePeriod("4444");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEvent.setGracePeriod(5555);
		electionEvent.setTimeZone("+00:00");
		electionEventData.getElectionEvents().add(electionEvent);

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "ballotBoxDateRangesValidator", mockBallotBoxDateRangesValidator);

		// Expectations
		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject()))
				.thenReturn(dateFrom);

		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject())).thenReturn(dateTo);
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);
		Mockito.when(mockLocaleService.isValidDateString(anyString(), anyString())).thenReturn(true);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult, electionEventData);

		// Verifications
		assertEquals(0, customAbstractBindingResult.getFieldErrors().size());
	}

	/**
	 * Test validate without errors test ballot box invalid value.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithoutErrorsTestBallotBoxInvalidValue() throws ParseException {
		// Preparation
		final String electionEventId = "1";

		requestData = new CreateUpdateBallotBoxRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setTimeZone("+04:00");
		requestData.setDateFrom("22/05/2015 10:15");
		requestData.setDateTo("15/06/2015 19:15");
		requestData.setElectionEventId(electionEventId);
		requestData.setTest("xxxxxxx");
		requestData.setGracePeriod("4444");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEvent.setGracePeriod(5555);
		electionEvent.setTimeZone("+00:00");
		electionEventData.getElectionEvents().add(electionEvent);

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "ballotBoxDateRangesValidator", mockBallotBoxDateRangesValidator);

		// Expectations
		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject()))
				.thenReturn(dateFrom);

		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject())).thenReturn(dateTo);
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);
		Mockito.when(mockLocaleService.isValidDateString(anyString(), anyString())).thenReturn(true);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult, electionEventData);

		// Verifications
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("ballotBox.test.flag.invalid", customAbstractBindingResult.getFieldErrors().get(0).getCode());
	}

	/**
	 * Test validate with errors 1.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithErrors1() throws ParseException {
		// Preparation
		final String electionEventId = "1";

		requestData = new CreateUpdateBallotBoxRequest();
		requestData.setTitle(
				"Title1000000000000000000000000000Title1000000000000000000000000000Title1000000000000000000000000000Title1000000000000000000000000000");
		requestData.setAlias("alias0000000000000000000000000000000000000000000000");
		requestData.setDescription(
				"description0000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000");
		requestData.setTimeZone("+04:00");
		requestData.setElectionEventId(electionEventId);
		requestData.setTest("false");
		requestData.setGracePeriod("4444");
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEvent.setGracePeriod(5555);
		electionEvent.setTimeZone("+00:00");
		electionEventData.getElectionEvents().add(electionEvent);

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "ballotBoxDateRangesValidator", mockBallotBoxDateRangesValidator);

		// Expectations
		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject()))
				.thenReturn(dateFrom);

		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject())).thenReturn(dateTo);
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);
		Mockito.when(mockLocaleService.isValidDateString(anyString(), anyString())).thenReturn(true);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult, electionEventData);

		// Verifications
		assertEquals(3, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("ballotBox.title.tooLong", customAbstractBindingResult.getFieldError("title").getCode());
		assertEquals("ballotBox.alias.tooLong", customAbstractBindingResult.getFieldError("alias").getCode());
		assertEquals("ballotBox.description.tooLong", customAbstractBindingResult.getFieldError("description").getCode());
	}

	/**
	 * Test validate with errors 2.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithErrors2() throws ParseException {
		// Preparation
		final String electionEventId = "1";

		requestData = new CreateUpdateBallotBoxRequest();
		requestData.setMode("update");
		requestData.setElectionEventId(electionEventId);
		requestData.setTimeZone("+04:00");
		requestData.setTest("false");
		requestData.setGracePeriod("4444");
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEvent.setGracePeriod(5555);
		electionEvent.setTimeZone("+00:00");
		electionEventData.getElectionEvents().add(electionEvent);

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "ballotBoxDateRangesValidator", mockBallotBoxDateRangesValidator);

		// Expectations
		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject()))
				.thenReturn(dateFrom);

		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject())).thenReturn(dateTo);
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult, electionEventData);

		// Verifications
		assertEquals(3, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("ballotBox.title.null", customAbstractBindingResult.getFieldError("title").getCode());
		assertEquals("ballotBox.alias.null", customAbstractBindingResult.getFieldError("alias").getCode());
		assertEquals("ballotBox.description.null", customAbstractBindingResult.getFieldError("description").getCode());
	}

	/**
	 * Test validate with errors8.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithErrors8() throws ParseException {
		// Preparation
		final String electionEventId = "1";

		requestData = new CreateUpdateBallotBoxRequest();
		requestData.setTitle(" ");
		requestData.setMode("update");
		requestData.setElectionEventId(electionEventId);
		requestData.setTimeZone("+04:00");
		requestData.setTest("false");
		requestData.setGracePeriod("4444");
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEvent.setGracePeriod(5555);
		electionEvent.setTimeZone("+00:00");
		electionEventData.getElectionEvents().add(electionEvent);

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "ballotBoxDateRangesValidator", mockBallotBoxDateRangesValidator);

		// Expectations
		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject()))
				.thenReturn(dateFrom);

		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject())).thenReturn(dateTo);
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult, electionEventData);

		// Verifications
		assertEquals(3, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("ballotBox.alias.null", customAbstractBindingResult.getFieldError("alias").getCode());
		assertEquals("ballotBox.description.null", customAbstractBindingResult.getFieldError("description").getCode());
		assertEquals("ballotBox.title.empty", customAbstractBindingResult.getFieldError("title").getCode());
	}

	/**
	 * Test validate with errors 3.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithErrors3() throws ParseException {
		// Preparation
		final String electionEventId = "1";

		requestData = new CreateUpdateBallotBoxRequest();
		requestData.setTitle("<Tit>le<");
		requestData.setAlias("a<li>as");
		requestData.setDescription("<description>");
		requestData.setTimeZone("+04:00");
		requestData.setDateFrom("22/05/2015 10:15");
		requestData.setDateTo("15/06/2015 19:15");
		requestData.setElectionEventId(electionEventId);
		requestData.setTest("false");
		requestData.setGracePeriod("4444");
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEvent.setGracePeriod(5555);
		electionEvent.setTimeZone("+00:00");
		electionEventData.getElectionEvents().add(electionEvent);

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "ballotBoxDateRangesValidator", mockBallotBoxDateRangesValidator);

		// Expectations
		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject()))
				.thenReturn(dateFrom);

		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject())).thenReturn(dateTo);
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult, electionEventData);

		// Verifications
		assertEquals(3, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("ballotBox.title.htmlTags", customAbstractBindingResult.getFieldError("title").getCode());
		assertEquals("ballotBox.alias.htmlTags", customAbstractBindingResult.getFieldError("alias").getCode());
		assertEquals("ballotBox.description.htmlTags", customAbstractBindingResult.getFieldError("description").getCode());
	}

	/**
	 * Test validate with errors4 null ballot data.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithErrors4NullBallotData() throws ParseException {
		// Preparation
		final String electionEventId = "1";

		requestData = new CreateUpdateBallotBoxRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setTimeZone("+04:00");
		requestData.setDateFrom("22/05/2015 10:15");
		requestData.setDateTo("15/06/2015 19:15");
		requestData.setMode("update");
		requestData.setBoundBallotId("x");
		requestData.setElectionEventId(electionEventId);
		requestData.setTest("false");
		requestData.setGracePeriod("4444");
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEvent.setGracePeriod(5555);
		electionEvent.setTimeZone("+00:00");
		electionEventData.getElectionEvents().add(electionEvent);

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "ballotBoxDateRangesValidator", mockBallotBoxDateRangesValidator);

		// Expectations
		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject()))
				.thenReturn(dateFrom);

		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject())).thenReturn(dateTo);
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult, electionEventData);

		// Verifications
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("ballotBox.bind.ballot.error.in.finding", customAbstractBindingResult.getFieldError("ballotId").getCode());
	}

	/**
	 * Test validate with errors5 create mode and bind ballot.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithErrors5CreateModeAndBindBallot() throws ParseException {
		// Preparation
		final String electionEventId = "1";

		requestData = new CreateUpdateBallotBoxRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setTimeZone("+04:00");
		requestData.setDateFrom("22/05/2015 10:15");
		requestData.setDateTo("15/06/2015 19:15");
		requestData.setMode("create");
		requestData.setBoundBallotId("1");
		requestData.setElectionEventId(electionEventId);
		requestData.setTest("false");
		requestData.setGracePeriod("4444");
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEvent.setGracePeriod(5555);
		electionEvent.setTimeZone("+00:00");
		electionEventData.getElectionEvents().add(electionEvent);

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "ballotBoxDateRangesValidator", mockBallotBoxDateRangesValidator);

		// Expectations
		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject()))
				.thenReturn(dateFrom);

		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject())).thenReturn(dateTo);
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult, electionEventData);

		// Verifications
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("ballotBox.bound.ballotId.should.not.be.on.create", customAbstractBindingResult.getFieldError("ballotId").getCode());
	}

	/**
	 * Test validate with errors6 wrong election event for ballot.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithErrors6WrongElectionEventForBallot() throws ParseException {
		// Preparation
		final String electionEventId = "1";

		requestData = new CreateUpdateBallotBoxRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setTimeZone("+04:00");
		requestData.setDateFrom("22/05/2015 10:15");
		requestData.setDateTo("15/06/2015 19:15");
		requestData.setMode("update");
		requestData.setBoundBallotId("100");
		requestData.setElectionEventId("10");
		requestData.setTest("false");
		requestData.setGracePeriod("4444");
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEvent.setGracePeriod(5555);
		electionEvent.setTimeZone("+00:00");
		electionEventData.getElectionEvents().add(electionEvent);

		final BallotData ballotData = new BallotData();
		final Ballot ballot = new Ballot();
		ballot.setId("1");
		ballot.setElectionEvent(electionEvent);
		ballotData.getBallots().add(ballot);

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "ballotBoxDateRangesValidator", mockBallotBoxDateRangesValidator);

		// Expectations
		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject()))
				.thenReturn(dateFrom);

		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject())).thenReturn(dateTo);
		Mockito.when(mockElectionEventService.getElectionEventById("10")).thenReturn(electionEventData);
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);
		Mockito.when(mockBallotService.getBallotById("100")).thenReturn(ballotData);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult, electionEventData);

		// Verifications
		Mockito.verify(mockBallotService).getBallotById("100");

		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("ballotBox.bind.ballot.error.in.election.id", customAbstractBindingResult.getFieldError("ballotId").getCode());
	}

	/**
	 * Test validate with errors7 not found ballot.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithErrors7NotFoundBallot() throws ParseException {
		// Preparation
		final String electionEventId = "1";

		requestData = new CreateUpdateBallotBoxRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setTimeZone("+04:00");
		requestData.setDateFrom("22/05/2015 10:15");
		requestData.setDateTo("15/06/2015 19:15");
		requestData.setMode("update");
		requestData.setBoundBallotId("100");
		requestData.setElectionEventId(electionEventId);
		requestData.setTest("false");
		requestData.setGracePeriod("4444");
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEvent.setGracePeriod(5555);
		electionEvent.setTimeZone("+00:00");
		electionEventData.getElectionEvents().add(electionEvent);

		final BallotData ballotData = new BallotData();
		ballotData.getErrors().add(ResponseError.createError("test", "test", "test"));

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "ballotBoxDateRangesValidator", mockBallotBoxDateRangesValidator);

		// Expectations
		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject()))
				.thenReturn(dateFrom);

		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject())).thenReturn(dateTo);
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);
		Mockito.when(mockBallotService.getBallotById("100")).thenReturn(ballotData);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult, electionEventData);

		// Verifications
		Mockito.verify(mockBallotService).getBallotById("100");

		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("ballotBox.bind.ballot.error.in.finding", customAbstractBindingResult.getFieldError("ballotId").getCode());
	}

	/**
	 * Test validate with errors4 null electoral authority data.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithErrors4NullElectoralAuthorityData() throws ParseException {
		// Preparation
		final String electionEventId = "1";

		requestData = new CreateUpdateBallotBoxRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setTimeZone("+04:00");
		requestData.setDateFrom("22/05/2015 10:15");
		requestData.setDateTo("15/06/2015 19:15");
		requestData.setMode("update");
		requestData.setBoundBallotId("100");
		requestData.setBoundElectoralAuthorityId("3000");
		requestData.setElectionEventId(electionEventId);
		requestData.setTest("false");
		requestData.setGracePeriod("4444");
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEvent.setGracePeriod(5555);
		electionEvent.setTimeZone("+00:00");
		electionEventData.getElectionEvents().add(electionEvent);

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "ballotBoxDateRangesValidator", mockBallotBoxDateRangesValidator);

		// Expectations
		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject()))
				.thenReturn(dateFrom);

		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject())).thenReturn(dateTo);
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult, electionEventData);

		// Verifications
		assertEquals(2, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("ballotBox.bind.ballot.error.in.finding", customAbstractBindingResult.getFieldError("ballotId").getCode());
		assertEquals("ballotBox.bind.electoralAuthority.error.in.finding",
				customAbstractBindingResult.getFieldError("electoralAuthorityId").getCode());
	}

	/**
	 * Test validate with errors5 create mode and bind electoral authority.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithErrors5CreateModeAndBindElectoralAuthority() throws ParseException {
		// Preparation
		final String electionEventId = "1";

		requestData = new CreateUpdateBallotBoxRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setTimeZone("+04:00");
		requestData.setDateFrom("22/05/2015 10:15");
		requestData.setDateTo("15/06/2015 19:15");
		requestData.setMode("create");
		requestData.setBoundBallotId("1");
		requestData.setBoundElectoralAuthorityId("3000");
		requestData.setElectionEventId(electionEventId);
		requestData.setTest("false");
		requestData.setGracePeriod("4444");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		electionEvent.setTimeZone("+00:00");
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEvent.setGracePeriod(5555);
		electionEventData.getElectionEvents().add(electionEvent);

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "ballotBoxDateRangesValidator", mockBallotBoxDateRangesValidator);

		// Expectations
		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject()))
				.thenReturn(dateFrom);

		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject())).thenReturn(dateTo);

		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult, electionEventData);

		// Verifications
		assertEquals(2, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("ballotBox.bound.ballotId.should.not.be.on.create", customAbstractBindingResult.getFieldError("ballotId").getCode());
		assertEquals("ballotBox.bound.electoralAuthority.should.not.be.on.create",
				customAbstractBindingResult.getFieldError("electoralAuthorityId").getCode());
	}

	/**
	 * Test validate with errors6 wrong election event for electoral authority.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithErrors6WrongElectionEventForElectoralAuthority() throws ParseException {
		// Preparation
		final String electionEventId = "1";

		requestData = new CreateUpdateBallotBoxRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setTimeZone("+04:00");
		requestData.setDateFrom("22/05/2015 10:15");
		requestData.setDateTo("15/06/2015 19:15");
		requestData.setMode("update");
		requestData.setBoundBallotId("100");
		requestData.setBoundElectoralAuthorityId("3000");
		requestData.setElectionEventId("10");
		requestData.setTest("false");
		requestData.setGracePeriod("4444");
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEvent.setGracePeriod(5555);
		electionEvent.setTimeZone("+00:00");
		electionEventData.getElectionEvents().add(electionEvent);

		final BallotData ballotData = new BallotData();
		final Ballot ballot = new Ballot();
		ballot.setId("1");
		ballot.setElectionEvent(electionEvent);
		ballotData.getBallots().add(ballot);

		final ElectoralAuthorityData electoralAuthorityData = new ElectoralAuthorityData();
		final ElectoralAuthority electoralAuthority = new ElectoralAuthority();
		electoralAuthority.setId("1");
		electoralAuthority.setElectionEvent(electionEvent);
		electoralAuthorityData.getElectoralAuthorities().add(electoralAuthority);

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "ballotBoxDateRangesValidator", mockBallotBoxDateRangesValidator);

		// Expectations
		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject()))
				.thenReturn(dateFrom);

		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject())).thenReturn(dateTo);
		Mockito.when(mockElectionEventService.getElectionEventById("10")).thenReturn(electionEventData);
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);
		Mockito.when(mockBallotService.getBallotById("100")).thenReturn(ballotData);
		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById("3000")).thenReturn(electoralAuthorityData);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult, electionEventData);

		// Verifications
		Mockito.verify(mockBallotService).getBallotById("100");

		Mockito.verify(mockElectoralAuthorityService).getElectoralAuthorityById("3000");

		assertEquals(2, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("ballotBox.bind.ballot.error.in.election.id", customAbstractBindingResult.getFieldError("ballotId").getCode());
		assertEquals("ballotBox.bind.electoralAuthority.error.in.election.id",
				customAbstractBindingResult.getFieldError("electoralAuthorityId").getCode());
	}

	/**
	 * Test validate with errors7 not found electoral authority.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithErrors7NotFoundElectoralAuthority() throws ParseException {
		// Preparation
		final String electionEventId = "1";

		requestData = new CreateUpdateBallotBoxRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setTimeZone("+04:00");
		requestData.setDateFrom("22/05/2015 10:15");
		requestData.setDateTo("15/06/2015 19:15");
		requestData.setMode("update");
		requestData.setBoundBallotId("x");
		requestData.setBoundElectoralAuthorityId("x");
		requestData.setElectionEventId("1");
		requestData.setTest("false");
		requestData.setGracePeriod("4444");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEvent.setGracePeriod(5555);
		electionEvent.setTimeZone("+00:00");
		electionEventData.getElectionEvents().add(electionEvent);

		final BallotData ballotData = new BallotData();
		ballotData.getErrors().add(ResponseError.createError("test", "test", "test"));

		final ElectoralAuthorityData electoralAuthorityData = new ElectoralAuthorityData();
		electoralAuthorityData.getErrors().add(ResponseError.createError("test", "test", "test"));

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "ballotBoxDateRangesValidator", mockBallotBoxDateRangesValidator);

		// Expectations
		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject()))
				.thenReturn(dateFrom);

		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject())).thenReturn(dateTo);
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);
		Mockito.when(mockBallotService.getBallotById("x")).thenReturn(ballotData);
		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById("x")).thenReturn(electoralAuthorityData);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult, electionEventData);

		// Verifications
		Mockito.verify(mockBallotService).getBallotById("x");

		Mockito.verify(mockElectoralAuthorityService).getElectoralAuthorityById("x");

		assertEquals(2, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("ballotBox.bind.ballot.error.in.finding", customAbstractBindingResult.getFieldError("ballotId").getCode());
		assertEquals("ballotBox.bind.electoralAuthority.error.in.finding",
				customAbstractBindingResult.getFieldError("electoralAuthorityId").getCode());
	}

	/**
	 * Test validate with errors test ballot box null.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithErrorsTestBallotBoxNull() throws ParseException {
		// Preparation
		final String electionEventId = "1";

		requestData = new CreateUpdateBallotBoxRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setTimeZone("+04:00");
		requestData.setDateFrom("22/05/2015 10:15");
		requestData.setDateTo("15/06/2015 19:15");
		requestData.setElectionEventId(electionEventId);
		requestData.setGracePeriod("4444");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEvent.setGracePeriod(5555);
		electionEvent.setTimeZone("+00:00");
		electionEventData.getElectionEvents().add(electionEvent);

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "ballotBoxDateRangesValidator", mockBallotBoxDateRangesValidator);

		// Expectations
		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject()))
				.thenReturn(dateFrom);

		Mockito.when(mockBallotBoxDateRangesValidator.validateDate(Mockito.anyString(), Mockito.anyString(), Mockito.anyObject())).thenReturn(dateTo);
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);
		Mockito.when(mockLocaleService.isValidDateString(anyString(), anyString())).thenReturn(true);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult, electionEventData);

		// Verifications
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
	}

	/**
	 * Test validate considering locks ballot box unlocked.
	 *
	 * @throws ParseException
	 */
	@Test
	public void testValidateConsideringLocksBallotBoxUnlocked() throws ParseException {

		// Preparation
		final String ballotBoxId = "bb1";
		final BallotBox bb1 = new BallotBox();
		bb1.setStatus(Status.NEW);
		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb1);

		final String electionEventId = "ee1";
		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEventData.getElectionEvents().add(electionEvent);

		final VotingCardSet vcs1 = new VotingCardSet();
		vcs1.setElectionEvent(electionEvent);
		final VotingCardSetData votingCardSetData = new VotingCardSetData();
		votingCardSetData.getVotingCardSets().add(vcs1);

		requestData = new CreateUpdateBallotBoxRequest();
		final List<String> boundVotingCardSetIds = new ArrayList<String>();
		boundVotingCardSetIds.add("vcs1");
		requestData.setBoundVotingCardSetIds(boundVotingCardSetIds);
		requestData.setElectionEventId(electionEventId);
		requestData.setTimeZone("+04:00");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "ballotBoxDateRangesValidator", mockBallotBoxDateRangesValidator);
		setInternalState(classUnderTest, "ballotBoxService", mockBallotBoxService);
		setInternalState(classUnderTest, "ballotBoxBindingsValidator", mockBallotBoxBindingsValidator);

		// Expectations
		Mockito.when(mockVotingCardSetService.getVotingCardSetById("vcs1")).thenReturn(votingCardSetData);
		Mockito.when(mockBallotBoxService.getBallotBoxById(ballotBoxId)).thenReturn(ballotBoxData);

		// Execution
		classUnderTest.validateConsideringLocks(requestData, ballotBoxId, customAbstractBindingResult, electionEventData);

		// Verifications
		Mockito.verify(mockBallotBoxBindingsValidator)
				.validateThatBoundVotingCardSetIdsContainLockedEntity(ballotBoxId, boundVotingCardSetIds, customAbstractBindingResult);
		Mockito.verify(mockBallotBoxService).getBallotBoxById(ballotBoxId);

		FieldError fe = null;

		for (final FieldError fieldError : customAbstractBindingResult.getFieldErrors()) {
			if (fieldError.getField().equals("id")) {
				fe = fieldError;
				break;
			}
		}

		assertNull(fe);
	}

	/**
	 * Test validate considering locks ballot box locked.
	 *
	 * @throws ParseException
	 */
	@Test
	public void testValidateConsideringLocksBallotBoxLocked() throws ParseException {

		// Preparation
		final String ballotBoxId = "bb1";
		final BallotBox bb1 = new BallotBox();
		bb1.setStatus(Status.LOCKED);
		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb1);

		final String electionEventId = "ee1";
		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEventData.getElectionEvents().add(electionEvent);
		final VotingCardSet vcs1 = new VotingCardSet();
		vcs1.setElectionEvent(electionEvent);
		final VotingCardSetData votingCardSetData = new VotingCardSetData();
		votingCardSetData.getVotingCardSets().add(vcs1);

		requestData = new CreateUpdateBallotBoxRequest();
		final List<String> boundVotingCardSetIds = new ArrayList<String>();
		boundVotingCardSetIds.add("vcs1");
		requestData.setBoundVotingCardSetIds(boundVotingCardSetIds);
		requestData.setElectionEventId(electionEventId);
		requestData.setTimeZone("+04:00");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "ballotBoxDateRangesValidator", mockBallotBoxDateRangesValidator);
		setInternalState(classUnderTest, "ballotBoxService", mockBallotBoxService);
		setInternalState(classUnderTest, "ballotBoxBindingsValidator", mockBallotBoxBindingsValidator);

		// Expectations
		Mockito.when(mockVotingCardSetService.getVotingCardSetById("vcs1")).thenReturn(votingCardSetData);
		Mockito.when(mockBallotBoxService.getBallotBoxById(ballotBoxId)).thenReturn(ballotBoxData);

		// Execution
		classUnderTest.validateConsideringLocks(requestData, ballotBoxId, customAbstractBindingResult, electionEventData);

		// Verifications
		Mockito.verify(mockBallotBoxBindingsValidator)
				.validateThatBoundVotingCardSetIdsContainLockedEntity(ballotBoxId, boundVotingCardSetIds, customAbstractBindingResult);
		Mockito.verify(mockBallotBoxService).getBallotBoxById(ballotBoxId);

		FieldError fe = null;

		for (final FieldError fieldError : customAbstractBindingResult.getFieldErrors()) {
			if (fieldError.getField().equals("id")) {
				fe = fieldError;
				break;
			}
		}

		assertEquals("ballotBox.cannot.update.locked", fe.getCode());
	}

	/**
	 * Test validate considering locks ballot box id null.
	 *
	 * @throws ParseException
	 */
	@Test
	public void testValidateConsideringLocksBallotBoxIdNull() throws ParseException {

		// Preparation
		final String ballotBoxId = null;

		final String electionEventId = "ee1";
		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEventData.getElectionEvents().add(electionEvent);
		final VotingCardSet vcs1 = new VotingCardSet();
		vcs1.setElectionEvent(electionEvent);
		final VotingCardSetData votingCardSetData = new VotingCardSetData();
		votingCardSetData.getVotingCardSets().add(vcs1);

		requestData = new CreateUpdateBallotBoxRequest();
		final List<String> boundVotingCardSetIds = new ArrayList<String>();
		boundVotingCardSetIds.add("vcs1");
		requestData.setBoundVotingCardSetIds(boundVotingCardSetIds);
		requestData.setElectionEventId(electionEventId);
		requestData.setTimeZone("+04:00");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "ballotBoxDateRangesValidator", mockBallotBoxDateRangesValidator);
		setInternalState(classUnderTest, "ballotBoxBindingsValidator", mockBallotBoxBindingsValidator);

		// Expectations
		Mockito.when(mockVotingCardSetService.getVotingCardSetById("vcs1")).thenReturn(votingCardSetData);

		// Execution
		classUnderTest.validateConsideringLocks(requestData, ballotBoxId, customAbstractBindingResult, electionEventData);

		// Verifications
		Mockito.verify(mockBallotBoxBindingsValidator)
				.validateThatBoundVotingCardSetIdsContainLockedEntity(ballotBoxId, boundVotingCardSetIds, customAbstractBindingResult);
		Mockito.verify(mockBallotBoxService, Mockito.never()).getBallotBoxById(ballotBoxId);

		FieldError fe = null;

		for (final FieldError fieldError : customAbstractBindingResult.getFieldErrors()) {
			if (fieldError.getField().equals("id")) {
				fe = fieldError;
				break;
			}
		}

		assertNull(fe);
	}

	/**
	 * Test validate considering locks ballot box id invalid.
	 *
	 * @throws ParseException
	 */
	@Test
	public void testValidateConsideringLocksBallotBoxIdInvalid() throws ParseException {

		// Preparation
		final String ballotBoxId = "bb1";
		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getErrors().add(new ResponseError());

		final String electionEventId = "ee1";
		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEventData.getElectionEvents().add(electionEvent);
		final VotingCardSet vcs1 = new VotingCardSet();
		vcs1.setElectionEvent(electionEvent);
		final VotingCardSetData votingCardSetData = new VotingCardSetData();
		votingCardSetData.getVotingCardSets().add(vcs1);

		requestData = new CreateUpdateBallotBoxRequest();
		final List<String> boundVotingCardSetIds = new ArrayList<String>();
		boundVotingCardSetIds.add("vcs1");
		requestData.setBoundVotingCardSetIds(boundVotingCardSetIds);
		requestData.setElectionEventId(electionEventId);
		requestData.setTimeZone("+04:00");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "ballotBoxDateRangesValidator", mockBallotBoxDateRangesValidator);
		setInternalState(classUnderTest, "ballotBoxService", mockBallotBoxService);
		setInternalState(classUnderTest, "ballotBoxBindingsValidator", mockBallotBoxBindingsValidator);

		// Expectations
		Mockito.when(mockVotingCardSetService.getVotingCardSetById("vcs1")).thenReturn(votingCardSetData);
		Mockito.when(mockBallotBoxService.getBallotBoxById(ballotBoxId)).thenReturn(ballotBoxData);

		// Execution
		classUnderTest.validateConsideringLocks(requestData, ballotBoxId, customAbstractBindingResult, electionEventData);

		// Verifications
		Mockito.verify(mockBallotBoxBindingsValidator)
				.validateThatBoundVotingCardSetIdsContainLockedEntity(ballotBoxId, boundVotingCardSetIds, customAbstractBindingResult);
		Mockito.verify(mockBallotBoxService).getBallotBoxById(ballotBoxId);

		FieldError fe = null;

		for (final FieldError fieldError : customAbstractBindingResult.getFieldErrors()) {
			if (fieldError.getField().equals("id")) {
				fe = fieldError;
				break;
			}
		}

		assertNull(fe);
	}

	/**
	 * Test time zone correct.
	 */
	@Test
	public void testTimeZoneCorrect() {

		// preparation
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");
		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		// executing
		for (final TimeZoneOffset offset : TimeZoneOffset.values()) {
			classUnderTest.validateTimeZone(offset.getTimeZoneOffset(), customAbstractBindingResult);
		}

		// verifying
		assertEquals(false, customAbstractBindingResult.hasErrors());
	}

	/**
	 * Test time zone invalid.
	 */
	@Test
	public void testTimeZoneInvalid() {

		// preparation
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");
		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		// executing
		classUnderTest.validateTimeZone("+24:00", customAbstractBindingResult);

		// verifying
		final FieldError fieldError = customAbstractBindingResult.getFieldError("timeZone");
		assertEquals("ballotBox.timeZone.invalid.format", fieldError.getCode());
	}

	/**
	 * Test time zone null.
	 */
	@Test
	public void testTimeZoneNull() {

		// preparation
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");
		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		// executing
		classUnderTest.validateTimeZone(null, customAbstractBindingResult);

		// verifying
		final FieldError fieldError = customAbstractBindingResult.getFieldError("timeZone");
		assertEquals("ballotBox.timeZone.null", fieldError.getCode());
	}

	/**
	 * Test time zone not available.
	 */
	@Test
	public void testTimeZoneNotAvailable() {

		// preparation
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");
		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		// executing
		classUnderTest.validateTimeZone("+04:33", customAbstractBindingResult);

		// verifying
		final FieldError fieldError = customAbstractBindingResult.getFieldError("timeZone");
		assertEquals("ballotBox.timeZone.not.available", fieldError.getCode());
	}

	/**
	 * Test do bound voting card set ids validation error in election id.
	 */
	@Test
	public void testDoBoundVotingCardSetIdsValidationErrorInElectionId() {

		// Preparation
		final String electionEventId = "eeID";
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final List<String> votingCardSetIds = new ArrayList<String>();
		final String vcsID = "vcs1";
		votingCardSetIds.add(vcsID);

		final VotingCardSet vcs1 = new VotingCardSet();
		vcs1.setId(vcsID);
		vcs1.setElectionEvent(new ElectionEvent());

		final VotingCardSetData votingCardSetData = new VotingCardSetData();
		votingCardSetData.getVotingCardSets().add(vcs1);

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "votingCardSetService", mockVotingCardSetService);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectations
		Mockito.when(mockVotingCardSetService.getVotingCardSetById(vcsID)).thenReturn(votingCardSetData);

		// Execution
		classUnderTest.doBoundVotingCardSetIdsValidation(electionEventId, votingCardSetIds, customAbstractBindingResult);

		// Verifications
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("ballotBox.bind.votingCardSet.error.in.election.id", customAbstractBindingResult.getFieldError("id").getCode());
	}

	/**
	 * Test do bound voting card set ids validation error in finding.
	 */
	@Test
	public void testDoBoundVotingCardSetIdsValidationErrorInFinding() {

		// Preparation
		final String electionEventId = "eeID";
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final List<String> votingCardSetIds = new ArrayList<String>();
		final String vcsID = "vcs1";
		votingCardSetIds.add(vcsID);

		final VotingCardSet vcs1 = new VotingCardSet();
		vcs1.setId(vcsID);
		vcs1.setElectionEvent(electionEvent);

		final VotingCardSetData votingCardSetData = new VotingCardSetData();
		votingCardSetData.getVotingCardSets().add(vcs1);
		votingCardSetData.getErrors().add(new ResponseError());

		classUnderTest = new BallotBoxDataValidator(mockBallotService, mockElectoralAuthorityService, mockBallotBoxService, mockElectionEventService,
				mockVotingCardSetService, mockFieldStrictnessValidator);

		setInternalState(classUnderTest, "votingCardSetService", mockVotingCardSetService);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectations
		Mockito.when(mockVotingCardSetService.getVotingCardSetById(vcsID)).thenReturn(votingCardSetData);

		// Execution
		classUnderTest.doBoundVotingCardSetIdsValidation(electionEventId, votingCardSetIds, customAbstractBindingResult);

		// Verifications
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("ballotBox.bind.votingCardSet.error.in.finding", customAbstractBindingResult.getFieldError("id").getCode());
	}

}
