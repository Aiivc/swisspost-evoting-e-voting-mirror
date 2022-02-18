/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.rest.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import ch.post.it.evoting.backoffice.election.information.commons.bean.LockEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.RemoveEntitiesResponse;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.configuration.core.ballot.rest.resource.ExcludedContests;
import ch.post.it.evoting.configuration.core.binding.service.BallotsAndContestsBindingProxyService;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToLock;
import ch.post.it.evoting.configuration.core.commons.bean.EntitiesToRemove;
import ch.post.it.evoting.configuration.core.commons.bean.HasBindingsResponse;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ContestListRESTResourceWithPagination;
import ch.post.it.evoting.configuration.core.contest.service.ContestLockProxy;
import ch.post.it.evoting.configuration.core.contest.service.ContestProxy;
import ch.post.it.evoting.configuration.core.contest.service.ContestRemoveProxy;

/**
 * The Class ContestControllerTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(ContestController.class)
public class ContestControllerTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ContestController classUnderTest = new ContestController();

	/**
	 * The mock contest proxy.
	 */
	@Mock
	private ContestProxy mockContestProxy;

	/**
	 * The mock ballots contests binding proxy service.
	 */
	@Mock
	private BallotsAndContestsBindingProxyService mockBallotsContestsBindingProxyService;

	/**
	 * The mock contest list resource with pagination.
	 */
	@Mock
	private ContestListRESTResourceWithPagination mockContestListResourceWithPagination;

	/**
	 * The mock contest remove proxy.
	 */
	@Mock
	private ContestRemoveProxy mockContestRemoveProxy;

	/**
	 * The mock contest lock proxy.
	 */
	@Mock
	private ContestLockProxy mockContestLockProxy;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test get contests list happy path.
	 *
	 * @throws Exception the exception
	 */
	@Test
	public void testGetContestsListHappyPath() throws Exception {

		/* Prepare Data */
		final String electionEventId = "1";
		final String offset = "0";
		final String orderDirections = "ASC";
		final String orderFieldNames = "title";
		final String size = "10";

		final PaginationInfo paginationInfo = new PaginationInfo(offset, size, orderFieldNames, orderDirections);

		/* Expectations */
		PowerMockito.whenNew(PaginationInfo.class).withArguments(offset, size, orderFieldNames, orderDirections).thenReturn(paginationInfo);

		Mockito.when(mockContestProxy.getContestsWithPagination(electionEventId, paginationInfo)).thenReturn(mockContestListResourceWithPagination);

		/* Execute */
		final ResponseEntity<ContestListRESTResourceWithPagination> result = classUnderTest
				.getContestsList(electionEventId, offset, orderDirections, orderFieldNames, size);

		/* Verify */
		PowerMockito.verifyNew(PaginationInfo.class).withArguments(offset, size, orderFieldNames, orderDirections);

		Mockito.verify(mockContestProxy).getContestsWithPagination(electionEventId, paginationInfo);

		/* Assertions */
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test get ballot list not bound to contest happy path1.
	 */
	@Test
	public void testGetBallotListNotBoundToContestHappyPath1() {

		// Preparation
		final String electionEventId = "1";

		final List<String> excludedContestsList = new ArrayList<String>();
		excludedContestsList.add("2");
		excludedContestsList.add("3");

		final ExcludedContests excludedContests = new ExcludedContests();
		excludedContests.setExcludedContestIds(excludedContestsList);

		// Expectations
		when(mockBallotsContestsBindingProxyService
				.getNotBoundContestsWithPaginationForBallot(Mockito.anyString(), Mockito.anyListOf(String.class), Mockito.any(PaginationInfo.class)))
				.thenReturn(mockContestListResourceWithPagination);

		// Execution
		final ResponseEntity<ContestListRESTResourceWithPagination> result = classUnderTest
				.getContestListNotBoundToBallot(electionEventId, excludedContests);

		// Verifications
		verify(mockBallotsContestsBindingProxyService)
				.getNotBoundContestsWithPaginationForBallot(Mockito.anyString(), Mockito.anyListOf(String.class), Mockito.any(PaginationInfo.class));

		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test remove contests happy path.
	 */
	@Test
	public void testRemoveContestsHappyPath() {

		/* Prepare Data */
		final String electionEventId = "1";
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		final List<String> idsToRemove = new ArrayList<String>();
		idsToRemove.add("x");
		entitiesToRemove.setIdsToRemove(idsToRemove);

		final RemoveEntitiesResponse removeContestsResponse = new RemoveEntitiesResponse();
		removeContestsResponse.setResourceType("Contest");

		/* Expectations */
		Mockito.when(mockContestRemoveProxy.removeContests(electionEventId, entitiesToRemove)).thenReturn(removeContestsResponse);

		/* Execution */
		final ResponseEntity<RemoveEntitiesResponse> result = classUnderTest.removeContests(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test remove contests with errors.
	 */
	@Test
	public void testRemoveContestsWithErrors() {

		/* Prepare Data */
		final String electionEventId = "1";
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();
		final List<String> idsToRemove = new ArrayList<String>();
		idsToRemove.add("x");
		entitiesToRemove.setIdsToRemove(idsToRemove);

		final RemoveEntitiesResponse removeContestsResponse = new RemoveEntitiesResponse();
		removeContestsResponse.getErrors().add(ResponseError.createError("test", "test", "test"));

		/* Expectations */
		Mockito.when(mockContestRemoveProxy.removeContests(electionEventId, entitiesToRemove)).thenReturn(removeContestsResponse);

		/* Execution */
		final ResponseEntity<RemoveEntitiesResponse> result = classUnderTest.removeContests(electionEventId, entitiesToRemove);

		/* Verification */
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
	}

	/**
	 * Test has bindings happy path.
	 */
	@Test
	public void testHasBindingsHappyPath() {

		/* Prepare Data */
		final String electionEventId = "1";
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();

		final HasBindingsResponse hasBindingsResponse = new HasBindingsResponse();
		hasBindingsResponse.setResourceType("Contest");
		hasBindingsResponse.setHasBindings(true);

		/* Expectations */
		Mockito.when(mockContestRemoveProxy.hasBindings(electionEventId, entitiesToRemove)).thenReturn(hasBindingsResponse);

		/* Execution */
		final ResponseEntity<HasBindingsResponse> result = classUnderTest.hasBindings(electionEventId, entitiesToRemove);

		/* Verification */
		Mockito.verify(mockContestRemoveProxy).hasBindings(electionEventId, entitiesToRemove);
		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("Contest", result.getBody().getResourceType());
		assertEquals(true, result.getBody().getHasBindings());
		assertEquals(0, result.getBody().getErrors().size());
	}

	/**
	 * Test has bindings with errors.
	 */
	@Test
	public void testHasBindingsWithErrors() {

		/* Prepare Data */
		final String electionEventId = "1";
		final EntitiesToRemove entitiesToRemove = new EntitiesToRemove();

		final HasBindingsResponse hasBindingsResponse = new HasBindingsResponse();
		hasBindingsResponse.setResourceType("Contest");
		hasBindingsResponse.setHasBindings(false);
		hasBindingsResponse.getErrors().add(ResponseError.createError("resource", "field", "code"));

		/* Expectations */
		Mockito.when(mockContestRemoveProxy.hasBindings(electionEventId, entitiesToRemove)).thenReturn(hasBindingsResponse);

		/* Execution */
		final ResponseEntity<HasBindingsResponse> result = classUnderTest.hasBindings(electionEventId, entitiesToRemove);

		/* Verification */
		Mockito.verify(mockContestRemoveProxy).hasBindings(electionEventId, entitiesToRemove);
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("Contest", result.getBody().getResourceType());
		assertEquals(false, result.getBody().getHasBindings());
		assertEquals(1, result.getBody().getErrors().size());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
	}

	/**
	 * Test lock contests happy path.
	 */
	@Test
	public void testLockContestsHappyPath() {
		/* Prepare Data */
		final String electionEventId = "1";
		final EntitiesToLock entitiesToLock = new EntitiesToLock();

		final LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("Contest");

		/* Expectations */
		Mockito.when(mockContestLockProxy.lockContests(electionEventId, entitiesToLock)).thenReturn(lockEntitiesResponse);

		/* Execution */
		final ResponseEntity<LockEntitiesResponse> result = classUnderTest.lockContests(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockContestLockProxy).lockContests(electionEventId, entitiesToLock);

		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("Contest", result.getBody().getResourceType());
		assertEquals(0, result.getBody().getErrors().size());
	}

	/**
	 * Test lock contests with errors.
	 */
	@Test
	public void testLockContestsWithErrors() {
		/* Prepare Data */
		final String electionEventId = "1";
		final EntitiesToLock entitiesToLock = new EntitiesToLock();

		final LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("Contest");
		lockEntitiesResponse.setNumberOfEntitiesNotFound(1);
		lockEntitiesResponse.getErrors().add(ResponseError.createError("resource", "field", "code"));

		/* Expectations */
		Mockito.when(mockContestLockProxy.lockContests(electionEventId, entitiesToLock)).thenReturn(lockEntitiesResponse);

		/* Execution */
		final ResponseEntity<LockEntitiesResponse> result = classUnderTest.lockContests(electionEventId, entitiesToLock);

		/* Verification */
		Mockito.verify(mockContestLockProxy).lockContests(electionEventId, entitiesToLock);

		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("Contest", result.getBody().getResourceType());
		assertEquals(1, result.getBody().getNumberOfEntitiesNotFound());
		assertEquals(1, result.getBody().getErrors().size());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
	}

	/**
	 * Test remove all contests happy path.
	 */
	@Test
	public void testRemoveAllContestsHappyPath() {

		/* Prepare Data */
		final String electionEventId = "1";
		final RemoveEntitiesResponse removeContestsResponse = new RemoveEntitiesResponse();
		removeContestsResponse.setResourceType("Contest");

		/* Expectations */
		Mockito.when(mockContestRemoveProxy.removeAllContests(electionEventId)).thenReturn(removeContestsResponse);

		/* Execution */
		final ResponseEntity<RemoveEntitiesResponse> result = classUnderTest.removeAllContests(electionEventId);

		/* Verification */
		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test remove all contests with errors.
	 */
	@Test
	public void testRemoveAllContestsWithErrors() {

		/* Prepare Data */
		final String electionEventId = "1";

		final RemoveEntitiesResponse removeContestsResponse = new RemoveEntitiesResponse();
		removeContestsResponse.getErrors().add(ResponseError.createError("test", "test", "test"));

		/* Expectations */
		Mockito.when(mockContestRemoveProxy.removeAllContests(electionEventId)).thenReturn(removeContestsResponse);

		/* Execution */
		final ResponseEntity<RemoveEntitiesResponse> result = classUnderTest.removeAllContests(electionEventId);

		/* Verification */
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
	}

	@Test
	public void testHasBindingsAllHappyPath() {

		/* Prepare Data */
		final String electionEventId = "1";

		final HasBindingsResponse hasBindingsResponse = new HasBindingsResponse();
		hasBindingsResponse.setResourceType("Contest");
		hasBindingsResponse.setHasBindings(true);

		/* Expectations */
		Mockito.when(mockContestRemoveProxy.hasBindingsAll(electionEventId)).thenReturn(hasBindingsResponse);

		/* Execution */
		final ResponseEntity<HasBindingsResponse> result = classUnderTest.hasBindingsAll(electionEventId);

		/* Verification */
		Mockito.verify(mockContestRemoveProxy).hasBindingsAll(electionEventId);
		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("Contest", result.getBody().getResourceType());
		assertEquals(true, result.getBody().getHasBindings());
		assertEquals(0, result.getBody().getErrors().size());
	}

	/**
	 * Test has bindings all with errors.
	 */
	@Test
	public void testHasBindingsAllWithErrors() {

		/* Prepare Data */
		final String electionEventId = "1";

		final HasBindingsResponse hasBindingsResponse = new HasBindingsResponse();
		hasBindingsResponse.setResourceType("Contest");
		hasBindingsResponse.setHasBindings(false);
		hasBindingsResponse.getErrors().add(ResponseError.createError("resource", "field", "code"));

		/* Expectations */
		Mockito.when(mockContestRemoveProxy.hasBindingsAll(electionEventId)).thenReturn(hasBindingsResponse);

		/* Execution */
		final ResponseEntity<HasBindingsResponse> result = classUnderTest.hasBindingsAll(electionEventId);

		/* Verification */
		Mockito.verify(mockContestRemoveProxy).hasBindingsAll(electionEventId);
		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("Contest", result.getBody().getResourceType());
		assertEquals(false, result.getBody().getHasBindings());
		assertEquals(1, result.getBody().getErrors().size());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
	}

	/**
	 * Test lock all contests happy path.
	 */
	@Test
	public void testLockAllContestsHappyPath() {

		/* Prepare Data */
		final String electionEventId = "1";
		final LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("Contest");

		/* Expectations */
		Mockito.when(mockContestLockProxy.lockAllContests(electionEventId)).thenReturn(lockEntitiesResponse);

		/* Execution */
		final ResponseEntity<LockEntitiesResponse> result = classUnderTest.lockAllContests(electionEventId);

		/* Verification */
		Mockito.verify(mockContestLockProxy).lockAllContests(electionEventId);

		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("Contest", result.getBody().getResourceType());
		assertEquals(0, result.getBody().getErrors().size());
	}

	/**
	 * Test all lock contests with errors.
	 */
	@Test
	public void testLockAllContestsWithErrors() {

		/* Prepare Data */
		final String electionEventId = "1";

		final LockEntitiesResponse lockEntitiesResponse = new LockEntitiesResponse();
		lockEntitiesResponse.setResourceType("Contest");
		lockEntitiesResponse.setNumberOfEntitiesNotFound(1);
		lockEntitiesResponse.getErrors().add(ResponseError.createError("resource", "field", "code"));

		/* Expectations */
		Mockito.when(mockContestLockProxy.lockAllContests(electionEventId)).thenReturn(lockEntitiesResponse);

		/* Execution */
		final ResponseEntity<LockEntitiesResponse> result = classUnderTest.lockAllContests(electionEventId);

		/* Verification */
		Mockito.verify(mockContestLockProxy).lockAllContests(electionEventId);

		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		assertEquals("Contest", result.getBody().getResourceType());
		assertEquals(1, result.getBody().getNumberOfEntitiesNotFound());
		assertEquals(1, result.getBody().getErrors().size());
		assertEquals("resource", result.getBody().getErrors().get(0).getResource());
		assertEquals("field", result.getBody().getErrors().get(0).getField());
		assertEquals("code", result.getBody().getErrors().get(0).getCode());
	}

}
