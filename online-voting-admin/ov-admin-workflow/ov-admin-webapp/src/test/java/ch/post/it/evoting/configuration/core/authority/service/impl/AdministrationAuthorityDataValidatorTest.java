/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.service.impl;

import static org.junit.Assert.assertEquals;

import java.text.ParseException;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.validation.AbstractBindingResult;

import ch.post.it.evoting.backoffice.election.information.authority.service.bean.BoardMember;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateAdministrationAuthorityRequest;
import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotService;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetService;
import ch.post.it.evoting.configuration.core.commons.error.CustomAbstractBindingResult;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;

/**
 * The Class AdministrationAuthorityDataValidatorTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class AdministrationAuthorityDataValidatorTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final AdministrationAuthorityDataValidator classUnderTest = new AdministrationAuthorityDataValidator();
	/**
	 * The request data.
	 */
	private CreateUpdateAdministrationAuthorityRequest requestData;
	/**
	 * The custom abstract binding result.
	 */
	private AbstractBindingResult customAbstractBindingResult;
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
	 * The mock election event service.
	 */
	@Mock
	private ElectionEventService mockElectionEventService;

	/**
	 * The mock field strictness validator.
	 */
	@Mock
	private FieldStrictnessValidator mockFieldStrictnessValidator;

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
		requestData = new CreateUpdateAdministrationAuthorityRequest();

		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setMinimumThreshold("1");

		final BoardMember bm = new BoardMember();
		bm.setMemberName("Panos");
		bm.setOrder(0);
		requestData.getAdministrationBoardMembers().add(bm);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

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
		requestData = new CreateUpdateAdministrationAuthorityRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		requestData.setMinimumThreshold("1");

		final BoardMember bm = new BoardMember();
		requestData.getAdministrationBoardMembers().add(bm);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(2, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("administrationAuthority.board.member.name.empty", customAbstractBindingResult.getFieldError("memberName").getCode());
		assertEquals("administrationAuthority.board.member.order.empty", customAbstractBindingResult.getFieldError("order").getCode());
	}

	/**
	 * Test validate with errors 2.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithErrors2() throws ParseException {

		// Preparation
		requestData = new CreateUpdateAdministrationAuthorityRequest();
		requestData.setTitle(
				"Title1000000000000000000000000000Title1000000000000000000000000000Title1000000000000000000000000000Title1000000000000000000000000000");
		requestData.setAlias("alias0000000000000000000000000000000000000000000000");
		requestData.setDescription(
				"description0000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000");
		final BoardMember bm = new BoardMember();
		bm.setMemberName("Panos000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000");
		bm.setOrder(1000000);
		requestData.getAdministrationBoardMembers().add(bm);
		requestData.setMinimumThreshold("1");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(5, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("administrationAuthority.title.tooLong", customAbstractBindingResult.getFieldError("title").getCode());
		assertEquals("administrationAuthority.alias.tooLong", customAbstractBindingResult.getFieldError("alias").getCode());
		assertEquals("administrationAuthority.description.tooLong", customAbstractBindingResult.getFieldError("description").getCode());
		assertEquals("administrationAuthority.board.member.name.tooLong", customAbstractBindingResult.getFieldError("memberName").getCode());
		assertEquals("administrationAuthority.board.member.order.tooLong", customAbstractBindingResult.getFieldError("order").getCode());
	}

	/**
	 * Test validate with errors 3.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithErrors3() throws ParseException {

		// Preparation
		requestData = new CreateUpdateAdministrationAuthorityRequest();
		requestData.setTitle("<Tit>le<");
		requestData.setAlias("a<li>as");
		requestData.setDescription("<description>");
		final BoardMember bm = new BoardMember();
		bm.setMemberName("<Pa>nos");
		bm.setOrder(0);
		requestData.getAdministrationBoardMembers().add(bm);
		requestData.setMinimumThreshold("1");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(4, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("administrationAuthority.title.htmlTags", customAbstractBindingResult.getFieldError("title").getCode());
		assertEquals("administrationAuthority.alias.htmlTags", customAbstractBindingResult.getFieldError("alias").getCode());
		assertEquals("administrationAuthority.description.htmlTags", customAbstractBindingResult.getFieldError("description").getCode());
		assertEquals("administrationAuthority.member.name.htmlTags", customAbstractBindingResult.getFieldError("memberName").getCode());
	}

	/**
	 * Test validate with errors5.
	 *
	 * @throws ParseException the parse exception
	 */
	@Test
	public void testValidateWithErrors5() throws ParseException {

		// Preparation
		requestData = new CreateUpdateAdministrationAuthorityRequest();
		requestData.setTitle("Title");
		requestData.setAlias("alias");
		requestData.setDescription("description");
		final BoardMember bm = new BoardMember();
		bm.setMemberName("Panos");
		bm.setOrder(0);
		requestData.getAdministrationBoardMembers().add(bm);
		final String electionEventId = "bb1";
		requestData.getBoundElectionEventIds().add(electionEventId);
		requestData.setMinimumThreshold("1");

		final ElectionEvent bb = new ElectionEvent();
		bb.setId(electionEventId);

		final ElectionEventData electionEventData = new ElectionEventData();
		electionEventData.getElectionEvents().add(bb);
		electionEventData.getErrors().add(new ResponseError());

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectations
		Mockito.when(mockElectionEventService.getElectionEventById(electionEventId)).thenReturn(electionEventData);

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("administrationAuthority.bind.electionEvent.error.in.finding",
				customAbstractBindingResult.getFieldError("electionEventId").getCode());
	}

	/**
	 * Test validate with null fields.
	 */
	@Test
	public void testValidateWithNullFields() {

		// Preparation
		requestData = new CreateUpdateAdministrationAuthorityRequest();
		requestData.setTitle(null);
		requestData.setAlias(null);
		requestData.setDescription(null);
		requestData.setMode("update");
		requestData.setMinimumThreshold("1");

		final BoardMember bm = new BoardMember();
		bm.setMemberName("<Pa>nos");
		bm.setOrder(0);
		requestData.getAdministrationBoardMembers().add(bm);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(4, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("administrationAuthority.title.null", customAbstractBindingResult.getFieldError("title").getCode());
		assertEquals("administrationAuthority.alias.null", customAbstractBindingResult.getFieldError("alias").getCode());
		assertEquals("administrationAuthority.description.null", customAbstractBindingResult.getFieldError("description").getCode());
		assertEquals("administrationAuthority.member.name.htmlTags", customAbstractBindingResult.getFieldError("memberName").getCode());
	}

	/**
	 * Test validate with title empty.
	 */
	@Test
	public void testValidateWithTitleEmpty() {

		// Preparation
		requestData = new CreateUpdateAdministrationAuthorityRequest();
		requestData.setTitle("");
		requestData.setAlias(null);
		requestData.setDescription(null);
		requestData.setMode("update");
		final BoardMember bm = new BoardMember();
		bm.setMemberName("<Pa>nos");
		bm.setOrder(0);
		requestData.getAdministrationBoardMembers().add(bm);
		requestData.setMinimumThreshold("1");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(4, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("administrationAuthority.title.empty", customAbstractBindingResult.getFieldError("title").getCode());
		assertEquals("administrationAuthority.alias.null", customAbstractBindingResult.getFieldError("alias").getCode());
		assertEquals("administrationAuthority.description.null", customAbstractBindingResult.getFieldError("description").getCode());
		assertEquals("administrationAuthority.member.name.htmlTags", customAbstractBindingResult.getFieldError("memberName").getCode());
	}

	/**
	 * Test validate with threshold null.
	 */
	@Test
	public void testValidateWithThresholdNull() {

		// Preparation
		requestData = new CreateUpdateAdministrationAuthorityRequest();
		requestData.setTitle("Title");
		requestData.setAlias("Alias");
		requestData.setDescription("Descr");
		requestData.setMode("update");
		requestData.setMinimumThreshold(null);
		final BoardMember bm = new BoardMember();
		bm.setMemberName("Panos");
		bm.setOrder(0);
		requestData.getAdministrationBoardMembers().add(bm);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("administrationAuthority.threshold.null", customAbstractBindingResult.getFieldError("threshold").getCode());
	}

	/**
	 * Test validate with threshold less than one.
	 */
	@Test
	public void testValidateWithThresholdLessThanOne() {

		// Preparation
		requestData = new CreateUpdateAdministrationAuthorityRequest();
		requestData.setTitle("Title");
		requestData.setAlias("Alias");
		requestData.setDescription("Descr");
		requestData.setMode("update");
		requestData.setMinimumThreshold("0");
		final BoardMember bm = new BoardMember();
		bm.setMemberName("Panos");
		bm.setOrder(0);
		requestData.getAdministrationBoardMembers().add(bm);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("administrationAuthority.threshold.less.than.one", customAbstractBindingResult.getFieldError("threshold").getCode());
	}

	/**
	 * Test validate with threshold empty.
	 */
	@Test
	public void testValidateWithThresholdEmpty() {

		// Preparation
		requestData = new CreateUpdateAdministrationAuthorityRequest();
		requestData.setTitle("Title");
		requestData.setAlias("Alias");
		requestData.setDescription("Descr");
		requestData.setMode("update");
		requestData.setMinimumThreshold("");
		final BoardMember bm = new BoardMember();
		bm.setMemberName("Panos");
		bm.setOrder(0);
		requestData.getAdministrationBoardMembers().add(bm);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("administrationAuthority.threshold.empty", customAbstractBindingResult.getFieldError("threshold").getCode());
	}

	/**
	 * Test validate with threshold too big.
	 */
	@Test
	public void testValidateWithThresholdTooBig() {

		// Preparation
		requestData = new CreateUpdateAdministrationAuthorityRequest();
		requestData.setTitle("Title");
		requestData.setAlias("Alias");
		requestData.setDescription("Descr");
		requestData.setMode("update");
		requestData.setMinimumThreshold("2147483647");
		final BoardMember bm = new BoardMember();
		bm.setMemberName("Panos");
		bm.setOrder(0);
		requestData.getAdministrationBoardMembers().add(bm);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("administrationAuthority.threshold.tooBig", customAbstractBindingResult.getFieldError("threshold").getCode());
	}

	/**
	 * Test validate with threshold out of limits.
	 */
	@Test
	public void testValidateWithThresholdOutOfLimits() {

		// Preparation
		requestData = new CreateUpdateAdministrationAuthorityRequest();
		requestData.setTitle("Title");
		requestData.setAlias("Alias");
		requestData.setDescription("Descr");
		requestData.setMode("update");
		requestData.setMinimumThreshold("2147483648");
		final BoardMember bm = new BoardMember();
		bm.setMemberName("Panos");
		bm.setOrder(0);
		requestData.getAdministrationBoardMembers().add(bm);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("administrationAuthority.threshold.notNumberOrNumberOutOfLimits",
				customAbstractBindingResult.getFieldError("threshold").getCode());
	}

	/**
	 * Test validate with threshold not number.
	 */
	@Test
	public void testValidateWithThresholdNotNumber() {

		// Preparation
		requestData = new CreateUpdateAdministrationAuthorityRequest();
		requestData.setTitle("Title");
		requestData.setAlias("Alias");
		requestData.setDescription("Descr");
		requestData.setMode("update");
		requestData.setMinimumThreshold("d");
		final BoardMember bm = new BoardMember();
		bm.setMemberName("Panos");
		bm.setOrder(0);
		requestData.getAdministrationBoardMembers().add(bm);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("administrationAuthority.threshold.notNumberOrNumberOutOfLimits",
				customAbstractBindingResult.getFieldError("threshold").getCode());
	}

	/**
	 * Test validate with threshold more than members.
	 */
	@Test
	public void testValidateWithThresholdMoreThanMembers() {

		// Preparation
		requestData = new CreateUpdateAdministrationAuthorityRequest();
		requestData.setTitle("Title");
		requestData.setAlias("Alias");
		requestData.setDescription("Descr");
		requestData.setMode("update");
		requestData.setMinimumThreshold("2");
		final BoardMember bm = new BoardMember();
		bm.setMemberName("Panos");
		bm.setOrder(0);
		requestData.getAdministrationBoardMembers().add(bm);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("administrationAuthority.threshold.more.than.members", customAbstractBindingResult.getFieldError("threshold").getCode());
	}

	/**
	 * Test validate with no board members.
	 */
	@Test
	public void testValidateWithNoBoardMembers() {

		// Preparation
		requestData = new CreateUpdateAdministrationAuthorityRequest();
		requestData.setTitle("title");
		requestData.setAlias(null);
		requestData.setDescription(null);
		requestData.setMode("update");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Execution
		classUnderTest.validate(requestData, customAbstractBindingResult);

		// Verifications
		assertEquals(4, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("administrationAuthority.board.members.list.empty", customAbstractBindingResult.getFieldError("members").getCode());
		assertEquals("administrationAuthority.alias.null", customAbstractBindingResult.getFieldError("alias").getCode());
		assertEquals("administrationAuthority.description.null", customAbstractBindingResult.getFieldError("description").getCode());
	}
}
