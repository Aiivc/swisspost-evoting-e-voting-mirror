/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballot.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.validation.AbstractBindingResult;
import org.springframework.validation.FieldError;

import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.CreateUpdateBallotRequest;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.contest.service.ContestService;
import ch.post.it.evoting.backoffice.election.information.contest.service.bean.ContestData;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.configuration.core.commons.error.CustomAbstractBindingResult;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;

/**
 * The Class BallotDataValidatorTest.
 */
public class BallotDataValidatorTest {

	/**
	 * The Constant TITLE_MAX_LENGTH.
	 */
	private static final int TITLE_MAX_LENGTH = 100;

	/**
	 * The Constant ALIAS_MAX_LENGTH.
	 */
	private static final int ALIAS_MAX_LENGTH = 50;

	/**
	 * The Constant DESCRIPTION_MAX_LENGTH.
	 */
	private static final int DESCRIPTION_MAX_LENGTH = 200;

	/**
	 * The class under test.
	 */
	@InjectMocks
	private BallotDataValidator classUnderTest;

	/**
	 * The create update ballot request.
	 */
	private CreateUpdateBallotRequest createUpdateBallotRequest;

	/**
	 * The custom abstract binding result.
	 */
	private AbstractBindingResult customAbstractBindingResult;

	/**
	 * The mocked ballot box service.
	 */
	@Mock
	private BallotBoxService mockedBallotBoxService;

	/**
	 * The mocked contest service.
	 */
	@Mock
	private ContestService mockedContestService;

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
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		classUnderTest = new BallotDataValidator();

		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test validate.
	 */
	@Test
	public void testValidateHappyPath() {

		// Preparation
		final ElectionEvent ee = new ElectionEvent();
		ee.setId("1");
		final Contest c = new Contest();
		c.setId("1");
		c.setElectionEvent(ee);

		final BallotBox bb = new BallotBox();
		bb.setId("1");
		bb.setElectionEvent(ee);

		final ContestData contestData = new ContestData();
		contestData.setElectionEventTitle("EV title");
		contestData.getContests().add(c);

		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.setElectionEventTitle("EV title");
		ballotBoxData.getBallotBoxes().add(bb);

		createUpdateBallotRequest = new CreateUpdateBallotRequest();

		createUpdateBallotRequest.setTitle("Paris municipalty elections 2015");
		createUpdateBallotRequest.setAlias("Paris mun-el 2015");
		createUpdateBallotRequest.setDescription("French capital elections");

		createUpdateBallotRequest.getBoundContestIds().add("1");
		createUpdateBallotRequest.getBoundBallotBoxIds().add("1");

		createUpdateBallotRequest.setElectionEventId("1");

		// Expectation
		Mockito.when(mockedContestService.getContestById("1")).thenReturn(contestData);

		Mockito.when(mockedBallotBoxService.getBallotBoxById("1")).thenReturn(ballotBoxData);

		// executing
		classUnderTest.validate(createUpdateBallotRequest, customAbstractBindingResult);

		// verifying
		Mockito.verify(mockedContestService).getContestById("1");

		Mockito.verify(mockedBallotBoxService).getBallotBoxById("1");

		assertEquals(0, customAbstractBindingResult.getFieldErrors().size());
	}

	/**
	 * Test validate eleciton evente not match.
	 */
	@Test
	public void testValidateElecitonEventeNotMatch() {

		createUpdateBallotRequest = new CreateUpdateBallotRequest();

		createUpdateBallotRequest.setTitle("Paris municipalty elections 2015");
		createUpdateBallotRequest.setAlias("Paris mun-el 2015");
		createUpdateBallotRequest.setDescription("French capital elections");

		createUpdateBallotRequest.getBoundContestIds().add("1");

		// Preparation
		final ElectionEvent ee = new ElectionEvent();
		ee.setId("2");
		final Contest c = new Contest();
		c.setId("1");
		c.setElectionEvent(ee);
		final ContestData ContestData = new ContestData();
		ContestData.setElectionEventTitle("EV title");
		ContestData.getContests().add(c);

		createUpdateBallotRequest.setElectionEventId("1");

		// Expectation
		Mockito.when(mockedContestService.getContestById("1")).thenReturn(ContestData);

		// executing
		classUnderTest.validate(createUpdateBallotRequest, customAbstractBindingResult);

		// verifying
		Mockito.verify(mockedContestService).getContestById("1");

		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("ballot.bind.contest.error.in.election.id", customAbstractBindingResult.getFieldErrors().get(0).getCode());
	}

	/**
	 * Test validate eleciton evente not match for ballot box.
	 */
	@Test
	public void testValidateElecitonEventeNotMatchForBallotBox() {

		createUpdateBallotRequest = new CreateUpdateBallotRequest();

		createUpdateBallotRequest.setTitle("Paris municipalty elections 2015");
		createUpdateBallotRequest.setAlias("Paris mun-el 2015");
		createUpdateBallotRequest.setDescription("French capital elections");

		createUpdateBallotRequest.getBoundContestIds().add("1");
		createUpdateBallotRequest.getBoundBallotBoxIds().add("1");

		// Preparation
		final ElectionEvent ee = new ElectionEvent();
		ee.setId("1");

		final ElectionEvent other = new ElectionEvent();
		other.setId("2");

		final Contest c = new Contest();
		c.setId("1");
		c.setElectionEvent(ee);

		final ContestData ContestData = new ContestData();
		ContestData.setElectionEventTitle("EV title");
		ContestData.getContests().add(c);

		final BallotBox bb = new BallotBox();
		bb.setId("1");
		bb.setElectionEvent(other);

		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.setElectionEventTitle("EV title");
		ballotBoxData.getBallotBoxes().add(bb);

		createUpdateBallotRequest.setElectionEventId("1");

		// Expectation
		Mockito.when(mockedContestService.getContestById("1")).thenReturn(ContestData);

		Mockito.when(mockedBallotBoxService.getBallotBoxById("1")).thenReturn(ballotBoxData);

		// executing
		classUnderTest.validate(createUpdateBallotRequest, customAbstractBindingResult);

		// verifying
		Mockito.verify(mockedContestService).getContestById("1");

		Mockito.when(mockedBallotBoxService.getBallotBoxById("1")).thenReturn(ballotBoxData);

		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("ballot.bind.ballotbox.error.in.election.id", customAbstractBindingResult.getFieldErrors().get(0).getCode());
	}

	/**
	 * Test validate eleciton event with errors for ballot box.
	 */
	@Test
	public void testValidateElecitonEventWithErrorsForBallotBox() {

		createUpdateBallotRequest = new CreateUpdateBallotRequest();

		createUpdateBallotRequest.setTitle("Paris municipalty elections 2015");
		createUpdateBallotRequest.setAlias("Paris mun-el 2015");
		createUpdateBallotRequest.setDescription("French capital elections");

		createUpdateBallotRequest.getBoundContestIds().add("1");
		createUpdateBallotRequest.getBoundBallotBoxIds().add("1");

		// Preparation
		final ElectionEvent ee = new ElectionEvent();
		ee.setId("1");

		final ElectionEvent other = new ElectionEvent();
		other.setId("2");

		final Contest c = new Contest();
		c.setId("1");
		c.setElectionEvent(ee);

		final ContestData ContestData = new ContestData();
		ContestData.setElectionEventTitle("EV title");
		ContestData.getContests().add(c);

		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getErrors().add(ResponseError.createError("dummy", "dummy", "dummy"));

		createUpdateBallotRequest.setElectionEventId("1");

		// Expectation
		Mockito.when(mockedContestService.getContestById("1")).thenReturn(ContestData);

		Mockito.when(mockedBallotBoxService.getBallotBoxById("1")).thenReturn(ballotBoxData);

		// executing
		classUnderTest.validate(createUpdateBallotRequest, customAbstractBindingResult);

		// verifying
		Mockito.verify(mockedContestService).getContestById("1");

		Mockito.when(mockedBallotBoxService.getBallotBoxById("1")).thenReturn(ballotBoxData);

		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("ballot.bind.ballotbox.error.in.finding", customAbstractBindingResult.getFieldErrors().get(0).getCode());
	}

	/**
	 * Test validate errors finding ballot.
	 */
	@Test
	public void testValidateErrorsFindingBallot() {

		createUpdateBallotRequest = new CreateUpdateBallotRequest();

		createUpdateBallotRequest.setTitle("Paris municipalty elections 2015");
		createUpdateBallotRequest.setAlias("Paris mun-el 2015");
		createUpdateBallotRequest.setDescription("French capital elections");

		createUpdateBallotRequest.getBoundContestIds().add("1");

		// Preparation
		final ElectionEvent ee = new ElectionEvent();
		ee.setId("1");
		final Contest c = new Contest();
		c.setId("1");
		c.setElectionEvent(ee);
		final ContestData ContestData = new ContestData();
		ContestData.getErrors().add(ResponseError.createError("dummy", "dummy", "dummy"));

		createUpdateBallotRequest.setElectionEventId("1");

		// Expectation
		Mockito.when(mockedContestService.getContestById("1")).thenReturn(ContestData);

		// executing
		classUnderTest.validate(createUpdateBallotRequest, customAbstractBindingResult);

		// verifying
		Mockito.verify(mockedContestService).getContestById("1");

		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("ballot.bind.contest.error.in.finding", customAbstractBindingResult.getFieldErrors().get(0).getCode());
	}

	/**
	 * Test validate title null.
	 */
	@Test
	public void testValidateTitleNull() {
		// preparation

		createUpdateBallotRequest = new CreateUpdateBallotRequest();

		createUpdateBallotRequest.setAlias("Paris mun-el 2015");
		createUpdateBallotRequest.setDescription("French capital elections");
		createUpdateBallotRequest.setTitle(null);

		// executing
		classUnderTest.validate(createUpdateBallotRequest, customAbstractBindingResult);

		// verifying
		final FieldError fieldError = customAbstractBindingResult.getFieldError("title");
		assertEquals("ballot.title.null", fieldError.getCode());
	}

	/**
	 * Test validate title empty.
	 */
	@Test
	public void testValidateTitleEmpty() {
		// preparation

		createUpdateBallotRequest = new CreateUpdateBallotRequest();
		createUpdateBallotRequest.setAlias("Paris mun-el 2015");
		createUpdateBallotRequest.setDescription("French capital elections");

		createUpdateBallotRequest.setTitle("");

		// executing
		classUnderTest.validate(createUpdateBallotRequest, customAbstractBindingResult);

		// verifying
		final FieldError fieldError = customAbstractBindingResult.getFieldError("title");
		assertEquals("ballot.title.empty", fieldError.getCode());
	}

	/**
	 * Test validate title too long.
	 */
	@Test
	public void testValidateTitleTooLong() {
		String str = "";

		for (int i = 0; i < TITLE_MAX_LENGTH + 1; i++) {
			str += "a";
		}

		// preparation

		createUpdateBallotRequest = new CreateUpdateBallotRequest();

		createUpdateBallotRequest.setAlias("Paris mun-el 2015");
		createUpdateBallotRequest.setDescription("French capital elections");

		createUpdateBallotRequest.setTitle(str);

		// executing
		classUnderTest.validate(createUpdateBallotRequest, customAbstractBindingResult);

		// verifying
		final FieldError fieldError = customAbstractBindingResult.getFieldError("title");
		assertEquals("ballot.title.tooLong", fieldError.getCode());
	}

	/**
	 * Test validate title html tags.
	 */
	@Test
	public void testValidateTitleHtmlTags() {
		// preparation

		createUpdateBallotRequest = new CreateUpdateBallotRequest();
		createUpdateBallotRequest.setAlias("Paris mun-el 2015");
		createUpdateBallotRequest.setDescription("French capital elections");

		createUpdateBallotRequest.setTitle("lkasdj<Paris Elections>blabla");

		// executing
		classUnderTest.validate(createUpdateBallotRequest, customAbstractBindingResult);

		// verifying
		final FieldError fieldError = customAbstractBindingResult.getFieldError("title");
		assertEquals("ballot.title.htmlTags", fieldError.getCode());
	}

	/**
	 * Test validate alias null.
	 */
	@Test
	public void testValidateAliasNull() {
		createUpdateBallotRequest = new CreateUpdateBallotRequest();
		createUpdateBallotRequest.setAlias(null);
		createUpdateBallotRequest.setTitle("Paris municipalty elections 2015");
		createUpdateBallotRequest.setDescription("French capital elections");

		// executing
		classUnderTest.validate(createUpdateBallotRequest, customAbstractBindingResult);

		// verifying
		final FieldError fieldError = customAbstractBindingResult.getFieldError("alias");
		assertNull(fieldError);
	}

	/**
	 * Test validate alias null mode update.
	 */
	@Test
	public void testValidateAliasNullModeUpdate() {
		createUpdateBallotRequest = new CreateUpdateBallotRequest();
		createUpdateBallotRequest.setAlias(null);
		createUpdateBallotRequest.setTitle("Paris municipalty elections 2015");
		createUpdateBallotRequest.setDescription("French capital elections");
		createUpdateBallotRequest.setMode("update");

		// executing
		classUnderTest.validate(createUpdateBallotRequest, customAbstractBindingResult);

		// verifying
		final FieldError fieldError = customAbstractBindingResult.getFieldError("alias");
		assertNotNull(fieldError);
	}

	/**
	 * Test validate alias too long.
	 */
	@Test
	public void testValidateAliasTooLong() {
		String str = "";

		for (int i = 0; i < ALIAS_MAX_LENGTH + 1; i++) {
			str += "a";
		}

		createUpdateBallotRequest = new CreateUpdateBallotRequest();
		createUpdateBallotRequest.setAlias(str);
		createUpdateBallotRequest.setTitle("Paris municipalty elections 2015");
		createUpdateBallotRequest.setDescription("French capital elections");

		// executing
		classUnderTest.validate(createUpdateBallotRequest, customAbstractBindingResult);

		// verifying
		final FieldError fieldError = customAbstractBindingResult.getFieldError("alias");
		assertEquals("ballot.alias.tooLong", fieldError.getCode());
	}

	/**
	 * Test validate alias html tags.
	 */
	@Test
	public void testValidateAliasHtmlTags() {
		createUpdateBallotRequest = new CreateUpdateBallotRequest();

		createUpdateBallotRequest.setTitle("Paris municipalty elections 2015");
		createUpdateBallotRequest.setAlias("lkasdj<Paris Elections>blabla");
		createUpdateBallotRequest.setDescription("French capital elections");

		// executing
		classUnderTest.validate(createUpdateBallotRequest, customAbstractBindingResult);

		// verifying
		final FieldError fieldError = customAbstractBindingResult.getFieldError("alias");
		assertEquals("ballot.alias.htmlTags", fieldError.getCode());
	}

	/**
	 * Test validate description null.
	 */
	@Test
	public void testValidateDescriptionNull() {
		createUpdateBallotRequest = new CreateUpdateBallotRequest();

		createUpdateBallotRequest.setTitle("Paris municipalty elections 2015");
		createUpdateBallotRequest.setAlias("Paris mun-el 2015");
		createUpdateBallotRequest.setDescription(null);

		// executing
		classUnderTest.validate(createUpdateBallotRequest, customAbstractBindingResult);

		// verifying
		final FieldError fieldError = customAbstractBindingResult.getFieldError("description");
		assertNull(fieldError);
	}

	/**
	 * Test validate description null mode update.
	 */
	@Test
	public void testValidateDescriptionNullModeUpdate() {
		createUpdateBallotRequest = new CreateUpdateBallotRequest();

		createUpdateBallotRequest.setTitle("Paris municipalty elections 2015");
		createUpdateBallotRequest.setAlias("Paris mun-el 2015");
		createUpdateBallotRequest.setDescription(null);
		createUpdateBallotRequest.setMode("update");

		// executing
		classUnderTest.validate(createUpdateBallotRequest, customAbstractBindingResult);

		// verifying
		final FieldError fieldError = customAbstractBindingResult.getFieldError("description");
		assertNotNull(fieldError);
	}

	/**
	 * Test validate description too long.
	 */
	@Test
	public void testValidateDescriptionTooLong() {
		String str = "";

		for (int i = 0; i < DESCRIPTION_MAX_LENGTH + 1; i++) {
			str += "a";
		}

		createUpdateBallotRequest = new CreateUpdateBallotRequest();

		createUpdateBallotRequest.setTitle("Paris municipalty elections 2015");
		createUpdateBallotRequest.setAlias("Paris mun-el 2015");
		createUpdateBallotRequest.setDescription(str);

		// executing
		classUnderTest.validate(createUpdateBallotRequest, customAbstractBindingResult);

		// verifying
		final FieldError fieldError = customAbstractBindingResult.getFieldError("description");
		assertEquals("ballot.description.tooLong", fieldError.getCode());
	}

	/**
	 * Test validate description html tags.
	 */
	@Test
	public void testValidateDescriptionHtmlTags() {
		createUpdateBallotRequest = new CreateUpdateBallotRequest();

		createUpdateBallotRequest.setTitle("Paris municipalty elections 2015");
		createUpdateBallotRequest.setAlias("Paris mun-el 2015");
		createUpdateBallotRequest.setDescription("lkasdj<French capital elections>blabla");

		// executing
		classUnderTest.validate(createUpdateBallotRequest, customAbstractBindingResult);

		// verifying
		final FieldError fieldError = customAbstractBindingResult.getFieldError("description");
		assertEquals("ballot.description.htmlTags", fieldError.getCode());
	}

}
