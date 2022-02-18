/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.election.event.service.impl;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Locale;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.validation.AbstractBindingResult;
import org.springframework.validation.FieldError;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.BusinessObjectCounters;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventOverview;
import ch.post.it.evoting.configuration.core.commons.error.CustomAbstractBindingResult;

/**
 * The Class CreateElectionEventRequestValidatorTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(Locale.class)
public class ElectionEventOverviewValidatorTest {

	private static final String ELECTION_EVENT_NOT_FOUND = "system.election.event.not.found";

	/**
	 * The create election event request.
	 */
	private ElectionEventOverview electionEventOverview;

	/**
	 * The custom abstract binding result.
	 */
	private AbstractBindingResult customAbstractBindingResult;

	@Mock
	private ElectionEventOverview mockElectionEventOverview;

	@Mock
	private List<ResponseError> mockListResponseErrors;

	@Mock
	private ResponseError mockResponseError;

	/**
	 * The class under test.
	 */
	@InjectMocks
	private ElectionEventOverviewValidator classUnderTest;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);

		final String title = "Paris Elections 2015";

		electionEventOverview = new ElectionEventOverview();

		final BusinessObjectCounters businessObjectCounters = new BusinessObjectCounters();

		businessObjectCounters.setBallotsCount(11);
		businessObjectCounters.setBallotBoxesCount(22);
		businessObjectCounters.setVotationsCount(33);
		businessObjectCounters.setVotingCardSetsCount(44);
		businessObjectCounters.setVotingCardsCount(55);
		businessObjectCounters.setElectionAuthoritiesCount(66);
		businessObjectCounters.setReportsCount(77);

		electionEventOverview.setTitle(title);
		electionEventOverview.setCounters(businessObjectCounters);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		classUnderTest = new ElectionEventOverviewValidator();
	}

	/**
	 * Test validate.
	 */
	@Test
	public void testValidate() {
		/* Execution */
		classUnderTest.validate(electionEventOverview, customAbstractBindingResult);

		/* Verification */
		assertEquals(0, customAbstractBindingResult.getFieldErrors().size());
	}

	/**
	 * Test validate election event not found.
	 */
	@Test
	public void testValidateElectionEventNotFound() {
		// Expectations
		when(mockElectionEventOverview.getErrors()).thenReturn(mockListResponseErrors);
		when(mockListResponseErrors.size()).thenReturn(1);
		when(mockListResponseErrors.get(0)).thenReturn(mockResponseError);
		when(mockResponseError.getCode()).thenReturn(ELECTION_EVENT_NOT_FOUND);

		/* Execution */
		classUnderTest.validate(mockElectionEventOverview, customAbstractBindingResult);

		/* Verification */
		assertEquals(ELECTION_EVENT_NOT_FOUND, customAbstractBindingResult.getFieldErrors().get(0).getCode());
	}

	/**
	 * Test validate negative.
	 */
	@Test
	public void testValidateNegative() {
		// Preparation
		final String field = "ballotsCount";

		/* Execution */
		classUnderTest.validateNonNegative(-5, field, customAbstractBindingResult);

		/* Verification */
		final FieldError fieldError = customAbstractBindingResult.getFieldError(field);
		assertEquals("election.event.counters." + field + ".negative", fieldError.getCode());
	}

}
