/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.service.impl;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.validation.AbstractBindingResult;

import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.VotingCardSet;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.VotingCardSetService;
import ch.post.it.evoting.backoffice.election.information.votingCardSet.service.bean.VotingCardSetData;
import ch.post.it.evoting.configuration.core.commons.error.CustomAbstractBindingResult;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;

/**
 * The Class BallotBoxBindingsValidatorTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class BallotBoxBindingsValidatorTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final BallotBoxBindingsValidator classUnderTest = new BallotBoxBindingsValidator();

	/**
	 * The custom abstract binding result.
	 */
	private AbstractBindingResult customAbstractBindingResult;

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
	 * Test check if bound voting card set ids contain locked entity happy path.
	 */
	@Test
	public void testCheckIfBoundVotingCardSetIdsContainLockedEntityHappyPath() {

		/* Preparation */
		final String ballotBoxId = "bb1";
		final List<String> boundVotingCardSetIds = new ArrayList<String>();
		boundVotingCardSetIds.add("vcs1");

		final VotingCardSet vcs1 = new VotingCardSet();
		vcs1.setId("vcs1");
		vcs1.setStatus(Status.NEW);

		final VotingCardSetData votingCardSetData = new VotingCardSetData();
		votingCardSetData.getVotingCardSets().add(vcs1);

		final BallotBox bb1 = new BallotBox();
		bb1.setId(ballotBoxId);
		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb1);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		/* Expectations */
		Mockito.when(mockBallotBoxService.getBallotBoxById(ballotBoxId)).thenReturn(ballotBoxData);
		Mockito.when(mockVotingCardSetService.getVotingCardSetById("vcs1")).thenReturn(votingCardSetData);

		/* Execution */
		classUnderTest.validateThatBoundVotingCardSetIdsContainLockedEntity(ballotBoxId, boundVotingCardSetIds, customAbstractBindingResult);

		/* Verifications */
		Mockito.verify(mockBallotBoxService).getBallotBoxById(ballotBoxId);
		Mockito.verify(mockVotingCardSetService).getVotingCardSetById("vcs1");

		assertEquals(0, customAbstractBindingResult.getFieldErrors().size());
	}

	/**
	 * Test check if bound voting card set ids contain locked entity invalid ballot box.
	 */
	@Test
	public void testCheckIfBoundVotingCardSetIdsContainLockedEntityInvalidBallotBox() {

		/* Preparation */
		final String ballotBoxId = "bb1";
		final List<String> boundVotingCardSetIds = new ArrayList<String>();
		boundVotingCardSetIds.add("vcs1");

		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getErrors().add(new ResponseError());

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		/* Expectations */
		Mockito.when(mockBallotBoxService.getBallotBoxById(ballotBoxId)).thenReturn(ballotBoxData);

		/* Execution */
		classUnderTest.validateThatBoundVotingCardSetIdsContainLockedEntity(ballotBoxId, boundVotingCardSetIds, customAbstractBindingResult);

		/* Verifications */
		Mockito.verify(mockBallotBoxService).getBallotBoxById(ballotBoxId);
		Mockito.verify(mockVotingCardSetService, Mockito.never()).getVotingCardSetById("vcs1");

		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("entity.not.found", customAbstractBindingResult.getFieldError("N/A").getCode());
	}

	/**
	 * Test check if bound voting card set ids contain locked entity invalid voting card set.
	 */
	@Test
	public void testCheckIfBoundVotingCardSetIdsContainLockedEntityInvalidVotingCardSet() {

		/* Preparation */
		final String ballotBoxId = "bb1";
		final List<String> boundVotingCardSetIds = new ArrayList<String>();
		boundVotingCardSetIds.add("vcs1");

		final VotingCardSetData votingCardSetData = new VotingCardSetData();
		votingCardSetData.getErrors().add(new ResponseError());

		final BallotBox bb1 = new BallotBox();
		bb1.setId(ballotBoxId);
		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb1);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		/* Expectations */
		Mockito.when(mockBallotBoxService.getBallotBoxById(ballotBoxId)).thenReturn(ballotBoxData);
		Mockito.when(mockVotingCardSetService.getVotingCardSetById("vcs1")).thenReturn(votingCardSetData);

		/* Execution */
		classUnderTest.validateThatBoundVotingCardSetIdsContainLockedEntity(ballotBoxId, boundVotingCardSetIds, customAbstractBindingResult);

		/* Verifications */
		Mockito.verify(mockBallotBoxService).getBallotBoxById(ballotBoxId);
		Mockito.verify(mockVotingCardSetService).getVotingCardSetById("vcs1");

		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("entity.not.found", customAbstractBindingResult.getFieldError("votingCardSet").getCode());
	}

	/**
	 * Test check if bound voting card set ids contain locked entity locked voting card set.
	 */
	@Test
	public void testCheckIfBoundVotingCardSetIdsContainLockedEntityLockedVotingCardSet() {

		/* Preparation */
		final String ballotBoxId = "bb1";
		final List<String> boundVotingCardSetIds = new ArrayList<String>();
		boundVotingCardSetIds.add("vcs1");

		final VotingCardSet vcs1 = new VotingCardSet();
		vcs1.setId("vcs1");
		vcs1.setStatus(Status.LOCKED);

		final VotingCardSetData votingCardSetData = new VotingCardSetData();
		votingCardSetData.getVotingCardSets().add(vcs1);

		final BallotBox bb1 = new BallotBox();
		bb1.setId(ballotBoxId);
		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb1);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		/* Expectations */
		Mockito.when(mockBallotBoxService.getBallotBoxById(ballotBoxId)).thenReturn(ballotBoxData);
		Mockito.when(mockVotingCardSetService.getVotingCardSetById("vcs1")).thenReturn(votingCardSetData);

		/* Execution */
		classUnderTest.validateThatBoundVotingCardSetIdsContainLockedEntity(ballotBoxId, boundVotingCardSetIds, customAbstractBindingResult);

		/* Verifications */
		Mockito.verify(mockBallotBoxService).getBallotBoxById(ballotBoxId);
		Mockito.verify(mockVotingCardSetService).getVotingCardSetById("vcs1");

		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("boundVotingCardSetIds.contain.locked.entity", customAbstractBindingResult.getFieldError("boundVotingCardSetIds").getCode());
	}

}
