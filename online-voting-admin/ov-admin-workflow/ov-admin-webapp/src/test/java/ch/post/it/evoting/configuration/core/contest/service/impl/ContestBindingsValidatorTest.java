/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.service.impl;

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
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.commons.error.ErrorResults;

/**
 * The Class ContestBindingsValidatorTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class ContestBindingsValidatorTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ContestBindingsValidator classUnderTest = new ContestBindingsValidator();
	/**
	 * The mock ballot service.
	 */
	@Mock
	private BallotService mockBallotService;

	/**
	 * Test validate that binding ballots are not locked happy path.
	 */
	@Test
	public void testValidateThatBindingBallotsAreNotLockedHappyPath() {

		/* Preparations */
		final List<String> boundBallotIds = new ArrayList<String>();
		boundBallotIds.add("1");

		AbstractBindingResult customAbstractBindingResult = ErrorResults.createAbstractBindingResult();

		Ballot ballot = new Ballot();
		ballot.setStatus(Status.LOCKED);
		BallotData ballotData = new BallotData();
		ballotData.getBallots().add(ballot);

		/* Expectations */
		Mockito.when(mockBallotService.getBallotById("1")).thenReturn(ballotData);

		/* Executions */
		classUnderTest.validateThatBindingBallotsAreNotLocked(boundBallotIds, customAbstractBindingResult);

		/* Verification */
		Mockito.verify(mockBallotService).getBallotById("1");
	}

	/**
	 * Test validate that binding ballots are not locked with errors.
	 */
	@Test
	public void testValidateThatBindingBallotsAreNotLockedWithErrors() {

		/* Preparations */
		final List<String> boundBallotIds = new ArrayList<String>();
		boundBallotIds.add("1");

		AbstractBindingResult customAbstractBindingResult = ErrorResults.createAbstractBindingResult();

		BallotData ballotData = new BallotData();
		ballotData.getErrors().add(ResponseError.createError("test", "test", "test"));

		/* Expectations */
		Mockito.when(mockBallotService.getBallotById("1")).thenReturn(ballotData);

		/* Executions */
		classUnderTest.validateThatBindingBallotsAreNotLocked(boundBallotIds, customAbstractBindingResult);

		/* Verification */
		Mockito.verify(mockBallotService).getBallotById("1");
	}

}
