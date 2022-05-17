/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.contrib.java.lang.system.EnvironmentVariables;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.validation.AbstractBindingResult;
import org.springframework.validation.FieldError;

import ch.post.it.evoting.backoffice.election.information.authority.service.ElectoralAuthorityService;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.BoardMember;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateElectoralAuthorityRequest;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.ElectoralAuthorityData;
import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetService;
import ch.post.it.evoting.configuration.core.commons.error.CustomAbstractBindingResult;

/**
 * The Class ElectoralAuthorityDataValidatorTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class ElectoralAuthorityDataValidatorTest {

	@ClassRule
	public static EnvironmentVariables ENVIRONMENT_VARIABLES = new EnvironmentVariables();
	/**
	 * The request data.
	 */
	private CreateUpdateElectoralAuthorityRequest requestData;
	/**
	 * The custom abstract binding result.
	 */
	private AbstractBindingResult customAbstractBindingResult;
	/**
	 * The class under test.
	 */
	@InjectMocks
	private ElectoralAuthorityDataValidator classUnderTest = new ElectoralAuthorityDataValidator();
	/**
	 * The mock voting card set service.
	 */
	@Mock
	private VotingCardSetService mockVotingCardSetService;
	/**
	 * The mock ballot box service.
	 */
	@Mock
	private BallotBoxService mockBallotBoxService;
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
	 * The mock electoral authority bindings validator.
	 */
	@Mock
	private ElectoralAuthorityBindingsValidator mockElectoralAuthorityBindingsValidator;

	@BeforeClass
	public static void setupALL() {
		ENVIRONMENT_VARIABLES.set("LOCKED_IGNORE_STRATEGY", "false");
	}

	/**
	 * Test validate without errors.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithoutErrors() throws ParseException {

		// Preparation
		final String electionEventId = "eeID";
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setElectionEventId(electionEventId);
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setMinimumThreshold("1");

		final BoardMember bm = new BoardMember();
		bm.setMemberName("Panos");
		bm.setOrder(0);
		requestData.getElectoralBoardMembers().add(bm);
		final String ballotBoxId = "bb1";
		requestData.getBoundBallotBoxIds().add(ballotBoxId);
		final BallotBox bb = new BallotBox();
		bb.setId(ballotBoxId);
		bb.setElectionEvent(electionEvent);

		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectations
		Mockito.when(mockBallotBoxService.getBallotBoxById(ballotBoxId)).thenReturn(ballotBoxData);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(0, customAbstractBindingResult.getFieldErrors().size());
	}

	/**
	 * Test validate with errors 1.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithErrors1() throws ParseException {

		// Preparation
		requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setMinimumThreshold("1");

		final BoardMember bm = new BoardMember();
		requestData.getElectoralBoardMembers().add(bm);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		classUnderTest = new ElectoralAuthorityDataValidator();

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(2, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("electoralAuthority.board.member.name.empty", customAbstractBindingResult.getFieldError("memberName").getCode());
		assertEquals("electoralAuthority.board.member.order.empty", customAbstractBindingResult.getFieldError("order").getCode());
	}

	/**
	 * Test validate with errors 2.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithErrors2() throws ParseException {

		// Preparation
		requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setTitle(
				"Title1000000000000000000000000000Title1000000000000000000000000000Title1000000000000000000000000000Title1000000000000000000000000000");
		requestData.setAlias("alias0000000000000000000000000000000000000000000000");
		requestData.setDescription(
				"description0000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000");
		final BoardMember bm = new BoardMember();
		bm.setMemberName("Panos000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000");
		bm.setOrder(1000000);
		requestData.getElectoralBoardMembers().add(bm);
		requestData.setMinimumThreshold("1");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		classUnderTest = new ElectoralAuthorityDataValidator();

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(5, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("electoralAuthority.title.tooLong", customAbstractBindingResult.getFieldError("title").getCode());
		assertEquals("electoralAuthority.alias.tooLong", customAbstractBindingResult.getFieldError("alias").getCode());
		assertEquals("electoralAuthority.description.tooLong", customAbstractBindingResult.getFieldError("description").getCode());
		assertEquals("electoralAuthority.board.member.name.tooLong", customAbstractBindingResult.getFieldError("memberName").getCode());
		assertEquals("electoralAuthority.board.member.order.tooLong", customAbstractBindingResult.getFieldError("order").getCode());
	}

	/**
	 * Test validate with errors 3.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithErrors3() throws ParseException {

		// Preparation
		requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setTitle("<Tit>le<");
		requestData.setAlias("a<li>as");
		requestData.setDescription("<description>");
		final BoardMember bm = new BoardMember();
		bm.setMemberName("<Pa>nos");
		bm.setOrder(0);
		requestData.getElectoralBoardMembers().add(bm);
		requestData.setMinimumThreshold("1");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		classUnderTest = new ElectoralAuthorityDataValidator();

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(4, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("electoralAuthority.title.htmlTags", customAbstractBindingResult.getFieldError("title").getCode());
		assertEquals("electoralAuthority.alias.htmlTags", customAbstractBindingResult.getFieldError("alias").getCode());
		assertEquals("electoralAuthority.description.htmlTags", customAbstractBindingResult.getFieldError("description").getCode());
		assertEquals("electoralAuthority.member.name.htmlTags", customAbstractBindingResult.getFieldError("memberName").getCode());
	}

	/**
	 * Test validate with null fields.
	 */
	@Test
	public void testValidateWithNullFields() {

		// Preparation
		requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setTitle(null);
		requestData.setAlias(null);
		requestData.setDescription(null);
		requestData.setMode("update");
		requestData.setMinimumThreshold("1");

		final BoardMember bm = new BoardMember();
		bm.setMemberName("<Pa>nos");
		bm.setOrder(0);
		requestData.getElectoralBoardMembers().add(bm);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		classUnderTest = new ElectoralAuthorityDataValidator();

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(4, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("electoralAuthority.title.null", customAbstractBindingResult.getFieldError("title").getCode());
		assertEquals("electoralAuthority.alias.null", customAbstractBindingResult.getFieldError("alias").getCode());
		assertEquals("electoralAuthority.description.null", customAbstractBindingResult.getFieldError("description").getCode());
		assertEquals("electoralAuthority.member.name.htmlTags", customAbstractBindingResult.getFieldError("memberName").getCode());
	}

	/**
	 * Test validate with title empty.
	 */
	@Test
	public void testValidateWithTitleEmpty() {

		// Preparation
		requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setTitle("");
		requestData.setAlias(null);
		requestData.setDescription(null);
		requestData.setMode("update");
		final BoardMember bm = new BoardMember();
		bm.setMemberName("<Pa>nos");
		bm.setOrder(0);
		requestData.getElectoralBoardMembers().add(bm);
		requestData.setMinimumThreshold("1");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		classUnderTest = new ElectoralAuthorityDataValidator();

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(4, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("electoralAuthority.title.empty", customAbstractBindingResult.getFieldError("title").getCode());
		assertEquals("electoralAuthority.alias.null", customAbstractBindingResult.getFieldError("alias").getCode());
		assertEquals("electoralAuthority.description.null", customAbstractBindingResult.getFieldError("description").getCode());
		assertEquals("electoralAuthority.member.name.htmlTags", customAbstractBindingResult.getFieldError("memberName").getCode());
	}

	/**
	 * Test validate with threshold null.
	 */
	@Test
	public void testValidateWithThresholdNull() {

		// Preparation
		requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setTitle("Title");
		requestData.setAlias("Alias");
		requestData.setDescription("Descr");
		requestData.setMode("update");
		requestData.setMinimumThreshold(null);
		final BoardMember bm = new BoardMember();
		bm.setMemberName("Panos");
		bm.setOrder(0);
		requestData.getElectoralBoardMembers().add(bm);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		classUnderTest = new ElectoralAuthorityDataValidator();

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("electoralAuthority.threshold.null", customAbstractBindingResult.getFieldError("threshold").getCode());
	}

	/**
	 * Test validate with threshold less than one.
	 */
	@Test
	public void testValidateWithThresholdLessThanOne() {

		// Preparation
		requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setTitle("Title");
		requestData.setAlias("Alias");
		requestData.setDescription("Descr");
		requestData.setMode("update");
		requestData.setMinimumThreshold("0");
		final BoardMember bm = new BoardMember();
		bm.setMemberName("Panos");
		bm.setOrder(0);
		requestData.getElectoralBoardMembers().add(bm);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		classUnderTest = new ElectoralAuthorityDataValidator();

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("electoralAuthority.threshold.less.than.one", customAbstractBindingResult.getFieldError("threshold").getCode());
	}

	/**
	 * Test validate with threshold empty.
	 */
	@Test
	public void testValidateWithThresholdEmpty() {

		// Preparation
		requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setTitle("Title");
		requestData.setAlias("Alias");
		requestData.setDescription("Descr");
		requestData.setMode("update");
		requestData.setMinimumThreshold("");
		final BoardMember bm = new BoardMember();
		bm.setMemberName("Panos");
		bm.setOrder(0);
		requestData.getElectoralBoardMembers().add(bm);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		classUnderTest = new ElectoralAuthorityDataValidator();

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("electoralAuthority.threshold.empty", customAbstractBindingResult.getFieldError("threshold").getCode());
	}

	/**
	 * Test validate with threshold too big.
	 */
	@Test
	public void testValidateWithThresholdTooBig() {

		// Preparation
		requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setTitle("Title");
		requestData.setAlias("Alias");
		requestData.setDescription("Descr");
		requestData.setMode("update");
		requestData.setMinimumThreshold("2147483647");
		final BoardMember bm = new BoardMember();
		bm.setMemberName("Panos");
		bm.setOrder(0);
		requestData.getElectoralBoardMembers().add(bm);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		classUnderTest = new ElectoralAuthorityDataValidator();

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("electoralAuthority.threshold.tooBig", customAbstractBindingResult.getFieldError("threshold").getCode());
	}

	/**
	 * Test validate with threshold out of limits.
	 */
	@Test
	public void testValidateWithThresholdOutOfLimits() {

		// Preparation
		requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setTitle("Title");
		requestData.setAlias("Alias");
		requestData.setDescription("Descr");
		requestData.setMode("update");
		requestData.setMinimumThreshold("2147483648");
		final BoardMember bm = new BoardMember();
		bm.setMemberName("Panos");
		bm.setOrder(0);
		requestData.getElectoralBoardMembers().add(bm);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		classUnderTest = new ElectoralAuthorityDataValidator();

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("electoralAuthority.threshold.notNumberOrNumberOutOfLimits", customAbstractBindingResult.getFieldError("threshold").getCode());
	}

	/**
	 * Test validate with threshold not number.
	 */
	@Test
	public void testValidateWithThresholdNotNumber() {

		// Preparation
		requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setTitle("Title");
		requestData.setAlias("Alias");
		requestData.setDescription("Descr");
		requestData.setMode("update");
		requestData.setMinimumThreshold("d");
		final BoardMember bm = new BoardMember();
		bm.setMemberName("Panos");
		bm.setOrder(0);
		requestData.getElectoralBoardMembers().add(bm);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		classUnderTest = new ElectoralAuthorityDataValidator();

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("electoralAuthority.threshold.notNumberOrNumberOutOfLimits", customAbstractBindingResult.getFieldError("threshold").getCode());
	}

	/**
	 * Test validate with threshold more than members.
	 */
	@Test
	public void testValidateWithThresholdMoreThanMembers() {

		// Preparation
		requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setTitle("Title");
		requestData.setAlias("Alias");
		requestData.setDescription("Descr");
		requestData.setMode("update");
		requestData.setMinimumThreshold("2");
		final BoardMember bm = new BoardMember();
		bm.setMemberName("Panos");
		bm.setOrder(0);
		requestData.getElectoralBoardMembers().add(bm);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		classUnderTest = new ElectoralAuthorityDataValidator();

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("electoralAuthority.threshold.more.than.members", customAbstractBindingResult.getFieldError("threshold").getCode());
	}

	/**
	 * Test validate with no board members.
	 */
	@Test
	public void testValidateWithNoBoardMembers() {

		// Preparation
		requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setTitle("title");
		requestData.setAlias(null);
		requestData.setDescription(null);
		requestData.setMode("update");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		classUnderTest = new ElectoralAuthorityDataValidator();

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(4, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("electoralAuthority.board.members.list.empty", customAbstractBindingResult.getFieldError("members").getCode());
		assertEquals("electoralAuthority.alias.null", customAbstractBindingResult.getFieldError("alias").getCode());
		assertEquals("electoralAuthority.description.null", customAbstractBindingResult.getFieldError("description").getCode());
	}

	/**
	 * Test validate with errors4.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithErrors4() throws ParseException {

		// Preparation
		final String electionEventId = "eeID";
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setElectionEventId(electionEventId);
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		final BoardMember bm = new BoardMember();
		bm.setMemberName("Panos");
		bm.setOrder(0);
		requestData.getElectoralBoardMembers().add(bm);
		final String ballotBoxId = "bb1";
		requestData.getBoundBallotBoxIds().add(ballotBoxId);
		requestData.setMinimumThreshold("1");

		final BallotBox bb = new BallotBox();
		bb.setId(ballotBoxId);
		bb.setElectionEvent(new ElectionEvent());

		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectations
		Mockito.when(mockBallotBoxService.getBallotBoxById(ballotBoxId)).thenReturn(ballotBoxData);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("electoralAuthority.bind.ballotBox.error.in.election.id", customAbstractBindingResult.getFieldError("ballotBoxId").getCode());
	}

	/**
	 * Test validate with errors5.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithErrors5() throws ParseException {

		// Preparation
		final String electionEventId = "eeID";
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		requestData = new CreateUpdateElectoralAuthorityRequest();
		requestData.setElectionEventId(electionEventId);
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		final BoardMember bm = new BoardMember();
		bm.setMemberName("Panos");
		bm.setOrder(0);
		requestData.getElectoralBoardMembers().add(bm);
		final String ballotBoxId = "bb1";
		requestData.getBoundBallotBoxIds().add(ballotBoxId);
		requestData.setMinimumThreshold("1");

		final BallotBox bb = new BallotBox();
		bb.setId(ballotBoxId);
		bb.setElectionEvent(electionEvent);

		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb);
		ballotBoxData.getErrors().add(new ResponseError());

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectations
		Mockito.when(mockBallotBoxService.getBallotBoxById(ballotBoxId)).thenReturn(ballotBoxData);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("electoralAuthority.bind.ballotBox.error.in.finding", customAbstractBindingResult.getFieldError("ballotBoxId").getCode());
	}

	/**
	 * Test validate considering locks electoral authority unlocked.
	 */
	@Test
	public void testValidateConsideringLocksElectoralAuthorityUnlocked() {

		// Preparation
		final String electoralAuthorityId = "ea1";
		final ElectoralAuthority ea1 = new ElectoralAuthority();
		ea1.setStatus(Status.NEW);
		final ElectoralAuthorityData electoralAuthorityData = new ElectoralAuthorityData();
		electoralAuthorityData.getElectoralAuthorities().add(ea1);

		final String electionEventId = "ee1";
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final BallotBox bb1 = new BallotBox();
		bb1.setElectionEvent(electionEvent);
		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb1);

		requestData = new CreateUpdateElectoralAuthorityRequest();
		final List<String> boundBallotBoxIds = new ArrayList<String>();
		boundBallotBoxIds.add("bb1");
		requestData.setBoundBallotBoxIds(boundBallotBoxIds);
		requestData.setElectionEventId(electionEventId);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectations
		Mockito.when(mockBallotBoxService.getBallotBoxById("bb1")).thenReturn(ballotBoxData);
		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById(electoralAuthorityId)).thenReturn(electoralAuthorityData);

		// Execution
		classUnderTest.validateConsideringLocks(requestData, electoralAuthorityId, customAbstractBindingResult);

		// Verifications
		Mockito.verify(mockElectoralAuthorityBindingsValidator)
				.validateThatBoundElectoralAuthorityIdsContainLockedEntity(electoralAuthorityId, boundBallotBoxIds, customAbstractBindingResult);
		Mockito.verify(mockElectoralAuthorityService).getElectoralAuthorityById(electoralAuthorityId);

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
	 * Test validate considering locks electoral authority locked.
	 */
	@Test
	public void testValidateConsideringLocksElectoralAuthorityLocked() {

		// Preparation
		final String electoralAuthorityId = "ea1";
		final ElectoralAuthority ea1 = new ElectoralAuthority();
		ea1.setStatus(Status.LOCKED);
		final ElectoralAuthorityData electoralAuthorityData = new ElectoralAuthorityData();
		electoralAuthorityData.getElectoralAuthorities().add(ea1);

		final String electionEventId = "ee1";
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final BallotBox bb1 = new BallotBox();
		bb1.setElectionEvent(electionEvent);
		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb1);

		requestData = new CreateUpdateElectoralAuthorityRequest();
		final List<String> boundBallotBoxIds = new ArrayList<String>();
		boundBallotBoxIds.add("bb1");
		requestData.setBoundBallotBoxIds(boundBallotBoxIds);
		requestData.setElectionEventId(electionEventId);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectations
		Mockito.when(mockBallotBoxService.getBallotBoxById("bb1")).thenReturn(ballotBoxData);
		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById(electoralAuthorityId)).thenReturn(electoralAuthorityData);

		// Execution
		classUnderTest.validateConsideringLocks(requestData, electoralAuthorityId, customAbstractBindingResult);

		// Verifications
		Mockito.verify(mockElectoralAuthorityBindingsValidator)
				.validateThatBoundElectoralAuthorityIdsContainLockedEntity(electoralAuthorityId, boundBallotBoxIds, customAbstractBindingResult);
		Mockito.verify(mockElectoralAuthorityService).getElectoralAuthorityById(electoralAuthorityId);

		FieldError fe = null;

		for (final FieldError fieldError : customAbstractBindingResult.getFieldErrors()) {
			if (fieldError.getField().equals("id")) {
				fe = fieldError;
				break;
			}
		}

		assertEquals("electoralAuthority.cannot.update.locked", fe.getCode());
	}

	/**
	 * Test validate considering locks electoral authority id null.
	 */
	@Test
	public void testValidateConsideringLocksElectoralAuthorityIdNull() {

		// Preparation
		final String electoralAuthorityId = null;

		final String electionEventId = "ee1";
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final BallotBox bb1 = new BallotBox();
		bb1.setElectionEvent(electionEvent);
		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb1);

		requestData = new CreateUpdateElectoralAuthorityRequest();
		final List<String> boundBallotBoxIds = new ArrayList<String>();
		boundBallotBoxIds.add("bb1");
		requestData.setBoundBallotBoxIds(boundBallotBoxIds);
		requestData.setElectionEventId(electionEventId);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectations
		Mockito.when(mockBallotBoxService.getBallotBoxById("bb1")).thenReturn(ballotBoxData);

		// Execution
		classUnderTest.validateConsideringLocks(requestData, electoralAuthorityId, customAbstractBindingResult);

		// Verifications
		Mockito.verify(mockElectoralAuthorityBindingsValidator)
				.validateThatBoundElectoralAuthorityIdsContainLockedEntity(electoralAuthorityId, boundBallotBoxIds, customAbstractBindingResult);
		Mockito.verify(mockElectoralAuthorityService, Mockito.never()).getElectoralAuthorityById(electoralAuthorityId);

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
	 * Test validate considering locks electoral authority id invalid.
	 */
	@Test
	public void testValidateConsideringLocksElectoralAuthorityIdInvalid() {

		// Preparation
		final String electoralAuthorityId = "ea1";
		final ElectoralAuthorityData electoralAuthorityData = new ElectoralAuthorityData();
		electoralAuthorityData.getErrors().add(new ResponseError());

		final String electionEventId = "ee1";
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		final BallotBox bb1 = new BallotBox();
		bb1.setElectionEvent(electionEvent);
		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb1);

		requestData = new CreateUpdateElectoralAuthorityRequest();
		final List<String> boundBallotBoxIds = new ArrayList<String>();
		boundBallotBoxIds.add("bb1");
		requestData.setBoundBallotBoxIds(boundBallotBoxIds);
		requestData.setElectionEventId(electionEventId);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectations
		Mockito.when(mockBallotBoxService.getBallotBoxById("bb1")).thenReturn(ballotBoxData);
		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById(electoralAuthorityId)).thenReturn(electoralAuthorityData);

		// Execution
		classUnderTest.validateConsideringLocks(requestData, electoralAuthorityId, customAbstractBindingResult);

		// Verifications
		Mockito.verify(mockElectoralAuthorityBindingsValidator)
				.validateThatBoundElectoralAuthorityIdsContainLockedEntity(electoralAuthorityId, boundBallotBoxIds, customAbstractBindingResult);
		Mockito.verify(mockElectoralAuthorityService).getElectoralAuthorityById(electoralAuthorityId);

		FieldError fe = null;

		for (final FieldError fieldError : customAbstractBindingResult.getFieldErrors()) {
			if (fieldError.getField().equals("id")) {
				fe = fieldError;
				break;
			}
		}

		assertNull(fe);
	}

}
