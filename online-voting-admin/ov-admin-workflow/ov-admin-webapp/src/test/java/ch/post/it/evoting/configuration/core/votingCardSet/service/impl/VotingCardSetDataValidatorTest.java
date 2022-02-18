/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCardSet.service.impl;

import static org.junit.Assert.assertEquals;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.validation.AbstractBindingResult;

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetService;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.CreateUpdateVotingCardSetRequest;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.VotingCardSetData;
import ch.post.it.evoting.configuration.core.commons.error.CustomAbstractBindingResult;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;

/**
 * The Class VotingCardSetDataValidatorTest.
 */
public class VotingCardSetDataValidatorTest {

	/**
	 * The request data.
	 */
	private CreateUpdateVotingCardSetRequest requestData;

	/**
	 * The custom abstract binding result.
	 */
	private AbstractBindingResult customAbstractBindingResult;

	/**
	 * The class under test.
	 */
	@InjectMocks
	private VotingCardSetDataValidator classUnderTest;

	/**
	 * The mock ballot box service.
	 */
	@Mock
	private BallotBoxService mockBallotBoxService;

	/**
	 * The mock voting card set service.
	 */
	@Mock
	private VotingCardSetService mockVotingCardSetService;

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
		classUnderTest = new VotingCardSetDataValidator();
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test validate without errors.
	 */
	@Test
	public void testValidateWithoutErrors() {

		// Preparation
		requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setRequestedVotingCardsNumber("10000");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(0, customAbstractBindingResult.getFieldErrors().size());
	}

	/**
	 * Test validate with errors 1.
	 */
	@Test
	public void testValidateWithErrors1() {

		// Preparation
		requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setTitle(
				"Title1000000000000000000000000000Title1000000000000000000000000000Title1000000000000000000000000000Title1000000000000000000000000000");
		requestData.setAlias("alias0000000000000000000000000000000000000000000000");
		requestData.setDescription(
				"description0000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000");
		requestData.setRequestedVotingCardsNumber("123f3f234");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals("votingCardSet.title.tooLong", customAbstractBindingResult.getFieldError("title").getCode());
		assertEquals("votingCardSet.alias.tooLong", customAbstractBindingResult.getFieldError("alias").getCode());
		assertEquals("votingCardSet.description.tooLong", customAbstractBindingResult.getFieldError("description").getCode());
		assertEquals("votingCardSet.requestedVotingCardsNumber.notNumberOrNumberOutOfLimits",
				customAbstractBindingResult.getFieldError("requestedVotingCardsNumber").getCode());
	}

	/**
	 * Test validate with errors2.
	 */
	@Test
	public void testValidateWithErrors2() {

		// Preparation
		requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setMode("update");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals("votingCardSet.title.null", customAbstractBindingResult.getFieldError("title").getCode());
		assertEquals("votingCardSet.alias.null", customAbstractBindingResult.getFieldError("alias").getCode());
		assertEquals("votingCardSet.requestedVotingCardsNumber.null",
				customAbstractBindingResult.getFieldError("requestedVotingCardsNumber").getCode());
	}

	/**
	 * Test validate with errors 3.
	 */
	@Test
	public void testValidateWithErrors3() {

		// Preparation
		requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setTitle("<Tit>le<");
		requestData.setAlias("a<li>as");
		requestData.setDescription("<description>");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals("votingCardSet.title.htmlTags", customAbstractBindingResult.getFieldError("title").getCode());
		assertEquals("votingCardSet.alias.htmlTags", customAbstractBindingResult.getFieldError("alias").getCode());
		assertEquals("votingCardSet.description.htmlTags", customAbstractBindingResult.getFieldError("description").getCode());
	}

	/**
	 * Test validate with errors4.
	 */
	@Test
	public void testValidateWithErrors4() {

		// Preparation
		requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setRequestedVotingCardsNumber("-235");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals("votingCardSet.requestedVotingCardsNumber.notPositive",
				customAbstractBindingResult.getFieldError("requestedVotingCardsNumber").getCode());
	}

	/**
	 * Test validate with errors5.
	 */
	@Test
	public void testValidateWithErrors5() {

		// Preparation
		requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setRequestedVotingCardsNumber("2147483647");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals("votingCardSet.requestedVotingCardsNumber.tooBig",
				customAbstractBindingResult.getFieldError("requestedVotingCardsNumber").getCode());
	}

	/**
	 * Test validate with errors5_1.
	 */
	@Test
	public void testValidateWithErrors5_1() {

		// Preparation
		requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setRequestedVotingCardsNumber("2147483648");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals("votingCardSet.requestedVotingCardsNumber.notNumberOrNumberOutOfLimits",
				customAbstractBindingResult.getFieldError("requestedVotingCardsNumber").getCode());
	}

	/**
	 * Test validate with errors6.
	 */
	@Test
	public void testValidateWithErrors6() {

		// Preparation
		requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setRequestedVotingCardsNumber("");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals("votingCardSet.requestedVotingCardsNumber.empty",
				customAbstractBindingResult.getFieldError("requestedVotingCardsNumber").getCode());
	}

	/**
	 * Test validate with errors4 null ballot box data.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithErrors4NullBallotBoxData() throws ParseException {
		// Preparation
		final String electionEventId = "1";

		requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setMode("update");
		requestData.setBoundBallotBoxId("x");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEventData.getElectionEvents().add(electionEvent);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals("votingCardSet.bind.ballotBox.error.in.finding", customAbstractBindingResult.getFieldError("ballotBoxId").getCode());
	}

	/**
	 * Test validate with errors5 create mode and bind ballot box.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithErrors5CreateModeAndBindBallotBox() throws ParseException {
		// Preparation
		final String electionEventId = "1";

		requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setMode("create");
		requestData.setBoundBallotBoxId("1");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEventData.getElectionEvents().add(electionEvent);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals("votingCardSet.bound.ballotBox.should.not.be.on.create", customAbstractBindingResult.getFieldError("ballotBoxId").getCode());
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

		requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setMode("update");
		requestData.setBoundBallotBoxId("100");
		requestData.setElectionEventId("10");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEventData.getElectionEvents().add(electionEvent);

		final BallotBoxData ballotBoxData = new BallotBoxData();
		final BallotBox ballotBox = new BallotBox();
		ballotBox.setId("1");
		ballotBox.setElectionEvent(electionEvent);
		ballotBoxData.getBallotBoxes().add(ballotBox);

		/* Expectations */
		Mockito.when(mockBallotBoxService.getBallotBoxById("100")).thenReturn(ballotBoxData);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications

		Mockito.verify(mockBallotBoxService).getBallotBoxById("100");

		assertEquals("votingCardSet.bind.ballotBox.error.in.election.id", customAbstractBindingResult.getFieldError("ballotBoxId").getCode());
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

		requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setMode("update");
		requestData.setBoundBallotBoxId("100");
		requestData.setElectionEventId("1");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEventData.getElectionEvents().add(electionEvent);

		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getErrors().add(ResponseError.createError("test", "test", "test"));

		/* Expectations */
		Mockito.when(mockBallotBoxService.getBallotBoxById("100")).thenReturn(ballotBoxData);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications

		Mockito.verify(mockBallotBoxService).getBallotBoxById("100");

		assertEquals("votingCardSet.bind.ballotBox.error.in.finding", customAbstractBindingResult.getFieldError("ballotBoxId").getCode());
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

		requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setTitle(" ");
		requestData.setMode("update");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEventData.getElectionEvents().add(electionEvent);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals("votingCardSet.alias.null", customAbstractBindingResult.getFieldError("alias").getCode());
		assertEquals("votingCardSet.description.null", customAbstractBindingResult.getFieldError("description").getCode());
		assertEquals("votingCardSet.title.empty", customAbstractBindingResult.getFieldError("title").getCode());
	}

	/**
	 * Test validate without errors check if locked id null.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithoutErrorsCheckIfLockedIdNull() throws ParseException {
		// Preparation
		final String electionEventId = "1";

		requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setElectionEventId(electionEventId);
		requestData.setRequestedVotingCardsNumber("1");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEventData.getElectionEvents().add(electionEvent);

		// Expectations

		// Execution
		classUnderTest.validateConsideringLocks(requestData, null, customAbstractBindingResult);

		// Verifications
		assertEquals(0, customAbstractBindingResult.getFieldErrors().size());
	}

	/**
	 * Test validate without errors and unlocked.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithoutErrorsAndUnlocked() throws ParseException {
		// Preparation
		final String electionEventId = "1";

		requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setElectionEventId(electionEventId);
		requestData.setRequestedVotingCardsNumber("1");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEventData.getElectionEvents().add(electionEvent);

		final VotingCardSetData votingCardSetData = new VotingCardSetData();
		final VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId("vcid");
		votingCardSet.setStatus(Status.NEW);
		votingCardSetData.getVotingCardSets().add(votingCardSet);

		// Expectations
		Mockito.when(mockVotingCardSetService.getVotingCardSetById("vcid")).thenReturn(votingCardSetData);

		// Execution
		classUnderTest.validateConsideringLocks(requestData, "vcid", customAbstractBindingResult);

		// Verifications
		Mockito.verify(mockVotingCardSetService).getVotingCardSetById("vcid");

		assertEquals(0, customAbstractBindingResult.getFieldErrors().size());
	}

	/**
	 * Test validate with locked voting card set.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithLockedVotingCardSet() throws ParseException {
		// Preparation
		final String electionEventId = "1";

		requestData = new CreateUpdateVotingCardSetRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setElectionEventId(electionEventId);
		requestData.setRequestedVotingCardsNumber("1");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		final ElectionEventData electionEventData = new ElectionEventData();
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		final Date dateFrom = df.parse("12/05/2015 10:15");
		final Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEventData.getElectionEvents().add(electionEvent);

		final VotingCardSetData votingCardSetData = new VotingCardSetData();
		final VotingCardSet votingCardSet = new VotingCardSet();
		votingCardSet.setId("vcid");
		votingCardSet.setStatus(Status.LOCKED);
		votingCardSetData.getVotingCardSets().add(votingCardSet);

		// Expectations
		Mockito.when(mockVotingCardSetService.getVotingCardSetById("vcid")).thenReturn(votingCardSetData);

		// Execution
		classUnderTest.validateConsideringLocks(requestData, "vcid", customAbstractBindingResult);

		// Verifications
		Mockito.verify(mockVotingCardSetService).getVotingCardSetById("vcid");

		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
	}
}
