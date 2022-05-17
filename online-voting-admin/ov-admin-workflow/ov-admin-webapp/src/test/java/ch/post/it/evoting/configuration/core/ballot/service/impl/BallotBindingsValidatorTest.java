/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballot.service.impl;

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

import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotService;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotData;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.commons.error.CustomAbstractBindingResult;

/**
 * The Class BallotBindingsValidatorTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class BallotBindingsValidatorTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final BallotBindingsValidator classUnderTest = new BallotBindingsValidator();

	/**
	 * The custom abstract binding result.
	 */
	private AbstractBindingResult customAbstractBindingResult;

	/**
	 * The mock ballot service.
	 */
	@Mock
	private BallotService mockBallotService;

	/**
	 * The mock ballot box service.
	 */
	@Mock
	private BallotBoxService mockBallotBoxService;

	/**
	 * Test check if bound ballot box ids contain locked entity happy path.
	 */
	@Test
	public void testCheckIfBoundBallotBoxIdsContainLockedEntityHappyPath() {

		/* Preparation */
		final String ballotId = "ea1";
		final List<String> boundBallotBoxIds = new ArrayList<String>();
		boundBallotBoxIds.add("bb1");

		final BallotBox bb1 = new BallotBox();
		bb1.setId("bb1");
		bb1.setStatus(Status.NEW);

		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb1);

		final Ballot ea1 = new Ballot();
		ea1.setId(ballotId);
		final BallotData ballotData = new BallotData();
		ballotData.getBallots().add(ea1);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		/* Expectations */
		Mockito.when(mockBallotService.getBallotById(ballotId)).thenReturn(ballotData);
		Mockito.when(mockBallotBoxService.getBallotBoxById("bb1")).thenReturn(ballotBoxData);

		/* Execution */
		classUnderTest.validateThatBoundBallotBoxIdsContainLockedEntity(ballotId, boundBallotBoxIds, customAbstractBindingResult);

		/* Verifications */
		Mockito.verify(mockBallotService).getBallotById(ballotId);
		Mockito.verify(mockBallotBoxService).getBallotBoxById("bb1");

		assertEquals(0, customAbstractBindingResult.getFieldErrors().size());
	}

	/**
	 * Test check if bound ballot box ids contain locked entity invalid ballot.
	 */
	@Test
	public void testCheckIfBoundBallotBoxIdsContainLockedEntityInvalidBallot() {

		/* Preparation */
		final String ballotId = "ea1";
		final List<String> boundBallotBoxIds = new ArrayList<String>();
		boundBallotBoxIds.add("bb1");

		final BallotData ballotData = new BallotData();
		ballotData.getErrors().add(new ResponseError());

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		/* Expectations */
		Mockito.when(mockBallotService.getBallotById(ballotId)).thenReturn(ballotData);

		/* Execution */
		classUnderTest.validateThatBoundBallotBoxIdsContainLockedEntity(ballotId, boundBallotBoxIds, customAbstractBindingResult);

		/* Verifications */
		Mockito.verify(mockBallotService).getBallotById(ballotId);
		Mockito.verify(mockBallotBoxService, Mockito.never()).getBallotBoxById("bb1");

		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("entity.not.found", customAbstractBindingResult.getFieldError("N/A").getCode());
	}

	/**
	 * Test check if bound ballot box ids contain locked entity invalid ballot box.
	 */
	@Test
	public void testCheckIfBoundBallotBoxIdsContainLockedEntityInvalidBallotBox() {

		/* Preparation */
		final String ballotId = "ea1";
		final List<String> boundBallotBoxIds = new ArrayList<String>();
		boundBallotBoxIds.add("bb1");

		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getErrors().add(new ResponseError());

		final Ballot ea1 = new Ballot();
		ea1.setId(ballotId);
		final BallotData ballotData = new BallotData();
		ballotData.getBallots().add(ea1);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		/* Expectations */
		Mockito.when(mockBallotService.getBallotById(ballotId)).thenReturn(ballotData);
		Mockito.when(mockBallotBoxService.getBallotBoxById("bb1")).thenReturn(ballotBoxData);

		/* Execution */
		classUnderTest.validateThatBoundBallotBoxIdsContainLockedEntity(ballotId, boundBallotBoxIds, customAbstractBindingResult);

		/* Verifications */
		Mockito.verify(mockBallotService).getBallotById(ballotId);
		Mockito.verify(mockBallotBoxService).getBallotBoxById("bb1");

		assertEquals(0, customAbstractBindingResult.getFieldErrors().size());
	}

	/**
	 * Test check if bound ballot box ids contain locked entity locked ballot box.
	 */
	@Test
	public void testCheckIfBoundBallotBoxIdsContainLockedEntityLockedBallotBox() {

		/* Preparation */
		final String ballotId = "ea1";
		final List<String> boundBallotBoxIds = new ArrayList<String>();
		boundBallotBoxIds.add("bb1");

		final BallotBox bb1 = new BallotBox();
		bb1.setId("bb1");
		bb1.setStatus(Status.LOCKED);

		final BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb1);

		final Ballot ea1 = new Ballot();
		ea1.setId(ballotId);
		final BallotData ballotData = new BallotData();
		ballotData.getBallots().add(ea1);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		/* Expectations */
		Mockito.when(mockBallotService.getBallotById(ballotId)).thenReturn(ballotData);
		Mockito.when(mockBallotBoxService.getBallotBoxById("bb1")).thenReturn(ballotBoxData);

		/* Execution */
		classUnderTest.validateThatBoundBallotBoxIdsContainLockedEntity(ballotId, boundBallotBoxIds, customAbstractBindingResult);

		/* Verifications */
		Mockito.verify(mockBallotService).getBallotById(ballotId);
		Mockito.verify(mockBallotBoxService).getBallotBoxById("bb1");

		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("boundBallotBoxIds.contain.locked.entity", customAbstractBindingResult.getFieldError("boundBallotBoxIds").getCode());
	}

}
