/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.service.impl;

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

import ch.post.it.evoting.backoffice.election.information.authority.service.ElectoralAuthorityService;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.ElectoralAuthorityData;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.BallotBoxService;
import ch.post.it.evoting.backoffice.election.information.ballotBox.service.bean.BallotBoxData;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBox;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.configuration.core.commons.error.CustomAbstractBindingResult;

/**
 * The Class ElectoralAuthorityBindingsValidatorTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class ElectoralAuthorityBindingsValidatorTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ElectoralAuthorityBindingsValidator classUnderTest = new ElectoralAuthorityBindingsValidator();

	/**
	 * The custom abstract binding result.
	 */
	private AbstractBindingResult customAbstractBindingResult;

	/**
	 * The mock electoral authority service.
	 */
	@Mock
	private ElectoralAuthorityService mockElectoralAuthorityService;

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
		String electoralAuthorityId = "ea1";
		List<String> boundBallotBoxIds = new ArrayList<String>();
		boundBallotBoxIds.add("bb1");

		BallotBox bb1 = new BallotBox();
		bb1.setId("bb1");
		bb1.setStatus(Status.NEW);

		BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb1);

		ElectoralAuthority ea1 = new ElectoralAuthority();
		ea1.setId(electoralAuthorityId);
		ElectoralAuthorityData electoralAuthorityData = new ElectoralAuthorityData();
		electoralAuthorityData.getElectoralAuthorities().add(ea1);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		/* Expectations */
		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById(electoralAuthorityId)).thenReturn(electoralAuthorityData);
		Mockito.when(mockBallotBoxService.getBallotBoxById("bb1")).thenReturn(ballotBoxData);

		/* Execution */
		classUnderTest
				.validateThatBoundElectoralAuthorityIdsContainLockedEntity(electoralAuthorityId, boundBallotBoxIds, customAbstractBindingResult);

		/* Verifications */
		Mockito.verify(mockElectoralAuthorityService).getElectoralAuthorityById(electoralAuthorityId);
		Mockito.verify(mockBallotBoxService).getBallotBoxById("bb1");

		assertEquals(0, customAbstractBindingResult.getFieldErrors().size());
	}

	/**
	 * Test check if bound ballot box ids contain locked entity invalid electoral authority.
	 */
	@Test
	public void testCheckIfBoundBallotBoxIdsContainLockedEntityInvalidElectoralAuthority() {

		/* Preparation */
		String electoralAuthorityId = "ea1";
		List<String> boundBallotBoxIds = new ArrayList<String>();
		boundBallotBoxIds.add("bb1");

		ElectoralAuthorityData electoralAuthorityData = new ElectoralAuthorityData();
		electoralAuthorityData.getErrors().add(new ResponseError());

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		/* Expectations */
		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById(electoralAuthorityId)).thenReturn(electoralAuthorityData);

		/* Execution */
		classUnderTest
				.validateThatBoundElectoralAuthorityIdsContainLockedEntity(electoralAuthorityId, boundBallotBoxIds, customAbstractBindingResult);

		/* Verifications */
		Mockito.verify(mockElectoralAuthorityService).getElectoralAuthorityById(electoralAuthorityId);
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
		String electoralAuthorityId = "ea1";
		List<String> boundBallotBoxIds = new ArrayList<String>();
		boundBallotBoxIds.add("bb1");

		BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getErrors().add(new ResponseError());

		ElectoralAuthority ea1 = new ElectoralAuthority();
		ea1.setId(electoralAuthorityId);
		ElectoralAuthorityData electoralAuthorityData = new ElectoralAuthorityData();
		electoralAuthorityData.getElectoralAuthorities().add(ea1);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		/* Expectations */
		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById(electoralAuthorityId)).thenReturn(electoralAuthorityData);
		Mockito.when(mockBallotBoxService.getBallotBoxById("bb1")).thenReturn(ballotBoxData);

		/* Execution */
		classUnderTest
				.validateThatBoundElectoralAuthorityIdsContainLockedEntity(electoralAuthorityId, boundBallotBoxIds, customAbstractBindingResult);

		/* Verifications */
		Mockito.verify(mockElectoralAuthorityService).getElectoralAuthorityById(electoralAuthorityId);
		Mockito.verify(mockBallotBoxService).getBallotBoxById("bb1");

		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("entity.not.found", customAbstractBindingResult.getFieldError("ballotBox").getCode());
	}

	/**
	 * Test check if bound ballot box ids contain locked entity locked ballot box.
	 */
	@Test
	public void testCheckIfBoundBallotBoxIdsContainLockedEntityLockedBallotBox() {

		/* Preparation */
		String electoralAuthorityId = "ea1";
		List<String> boundBallotBoxIds = new ArrayList<String>();
		boundBallotBoxIds.add("bb1");

		BallotBox bb1 = new BallotBox();
		bb1.setId("bb1");
		bb1.setStatus(Status.LOCKED);

		BallotBoxData ballotBoxData = new BallotBoxData();
		ballotBoxData.getBallotBoxes().add(bb1);

		ElectoralAuthority ea1 = new ElectoralAuthority();
		ea1.setId(electoralAuthorityId);
		ElectoralAuthorityData electoralAuthorityData = new ElectoralAuthorityData();
		electoralAuthorityData.getElectoralAuthorities().add(ea1);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		/* Expectations */
		Mockito.when(mockElectoralAuthorityService.getElectoralAuthorityById(electoralAuthorityId)).thenReturn(electoralAuthorityData);
		Mockito.when(mockBallotBoxService.getBallotBoxById("bb1")).thenReturn(ballotBoxData);

		/* Execution */
		classUnderTest
				.validateThatBoundElectoralAuthorityIdsContainLockedEntity(electoralAuthorityId, boundBallotBoxIds, customAbstractBindingResult);

		/* Verifications */
		Mockito.verify(mockElectoralAuthorityService).getElectoralAuthorityById(electoralAuthorityId);
		Mockito.verify(mockBallotBoxService).getBallotBoxById("bb1");

		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("boundBallotBoxIds.contain.locked.entity", customAbstractBindingResult.getFieldError("boundBallotBoxIds").getCode());
	}

}
