/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCard.rest.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.io.IOException;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.google.gson.Gson;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.votingCard.rest.resource.BlockEntitiesResponse;
import ch.post.it.evoting.configuration.core.votingCard.rest.resource.EntitiesToBlock;
import ch.post.it.evoting.configuration.core.votingCard.rest.resource.VotingCardListResourceWithPagination;
import ch.post.it.evoting.configuration.core.votingCard.service.VotingCardBlockProxy;
import ch.post.it.evoting.configuration.core.votingCard.service.VotingCardDownloadProxy;
import ch.post.it.evoting.configuration.core.votingCard.service.VotingCardProxy;

/**
 * The Class VotingCardControllerTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class VotingCardControllerTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final VotingCardController classUnderTest = new VotingCardController();

	/**
	 * The mock voting card proxy.
	 */
	@Mock
	private VotingCardProxy mockVotingCardProxy;

	/**
	 * The mock voting card proxy.
	 */
	@Mock
	private VotingCardBlockProxy mockVotingCardBlockProxy;

	/**
	 * The mock voting cards download proxy.
	 */
	@Mock
	private VotingCardDownloadProxy mockVotingCardDownloadProxy;

	/**
	 * Test get voting card set list happy path.
	 */
	@Test
	public void testGetVotingCardSetListHappyPath() {

		/* Preparation */
		final String electionEventId = "1";
		final String idSearchTerm = "vc";
		final String offset = "0";
		final String size = "10";

		final VotingCardListResourceWithPagination votingCardListResource = new VotingCardListResourceWithPagination();

		/* Expectations */
		Mockito.when(mockVotingCardProxy.searchVotingCards(Mockito.anyString(), Mockito.anyString(), Mockito.any(PaginationInfo.class)))
				.thenReturn(votingCardListResource);

		/* Execution */
		final ResponseEntity<VotingCardListResourceWithPagination> result = classUnderTest
				.getVotingCardSetList(electionEventId, idSearchTerm, offset, size);

		/* Verification */
		Mockito.verify(mockVotingCardProxy).searchVotingCards(Mockito.anyString(), Mockito.anyString(), Mockito.any(PaginationInfo.class));

		assertNotNull(result);
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test get voting card set list with errors.
	 */
	@Test
	public void testGetVotingCardSetListWithErrors() {

		/* Preparation */
		final String electionEventId = "1";
		final String idSearchTerm = "vc";
		final String offset = "0";
		final String size = "10";

		final VotingCardListResourceWithPagination votingCardListResource = new VotingCardListResourceWithPagination();
		votingCardListResource.getErrors().add(ResponseError.createError("test", "test", "test"));

		/* Expectations */
		Mockito.when(mockVotingCardProxy.searchVotingCards(Mockito.anyString(), Mockito.anyString(), Mockito.any(PaginationInfo.class)))
				.thenReturn(votingCardListResource);

		/* Execution */
		final ResponseEntity<VotingCardListResourceWithPagination> result = classUnderTest
				.getVotingCardSetList(electionEventId, idSearchTerm, offset, size);

		/* Verification */
		Mockito.verify(mockVotingCardProxy).searchVotingCards(Mockito.anyString(), Mockito.anyString(), Mockito.any(PaginationInfo.class));

		assertNotNull(result);
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
	}

	/**
	 * Test block voting cards happy path.
	 */
	@Test
	public void testBlockVotingCardsHappyPath() {

		/* Preparation */
		final String electionEventId = "1";
		final EntitiesToBlock entitiesToBlock = new EntitiesToBlock();
		entitiesToBlock.getIdsToBlock().add("vcid1");
		entitiesToBlock.getIdsToBlock().add("vcid2");
		entitiesToBlock.getIdsToBlock().add("vcid3");

		final Gson gson = new Gson();
		final String blockVotingCardsJsonString = gson.toJson(entitiesToBlock);

		System.out.println(blockVotingCardsJsonString);

		final BlockEntitiesResponse blockEntitiesResponse = new BlockEntitiesResponse();
		blockEntitiesResponse.setResourceType("VotingCard");
		blockEntitiesResponse.setNumberOfEntitiesNotBlocked(0);

		/* Expectations */
		Mockito.when(mockVotingCardBlockProxy.blockVotingCards(electionEventId, entitiesToBlock)).thenReturn(blockEntitiesResponse);

		/* Execution */
		final ResponseEntity<BlockEntitiesResponse> result = classUnderTest.blockVotingCards(electionEventId, entitiesToBlock);

		/* Verification */
		Mockito.verify(mockVotingCardBlockProxy).blockVotingCards(electionEventId, entitiesToBlock);

		assertNotNull(result);
		assertEquals("VotingCard", result.getBody().getResourceType());
		assertEquals(0, result.getBody().getNumberOfEntitiesNotBlocked());
		assertEquals(HttpStatus.OK, result.getStatusCode());
	}

	/**
	 * Test block voting cards with errors.
	 */
	@Test
	public void testBlockVotingCardsWithErrors() {

		/* Preparation */
		final String electionEventId = "1";
		final EntitiesToBlock entitiesToBlock = new EntitiesToBlock();
		entitiesToBlock.getIdsToBlock().add("vcid1");

		final BlockEntitiesResponse blockEntitiesResponse = new BlockEntitiesResponse();
		blockEntitiesResponse.getErrors().add(ResponseError.createError("test", "test", "test"));

		/* Expectations */
		Mockito.when(mockVotingCardBlockProxy.blockVotingCards(electionEventId, entitiesToBlock)).thenReturn(blockEntitiesResponse);

		/* Execution */
		final ResponseEntity<BlockEntitiesResponse> result = classUnderTest.blockVotingCards(electionEventId, entitiesToBlock);

		/* Verification */
		Mockito.verify(mockVotingCardBlockProxy).blockVotingCards(electionEventId, entitiesToBlock);

		assertNotNull(result);
		assertEquals(0, result.getBody().getNumberOfEntitiesNotBlocked());
		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
	}

	/**
	 * Test download inactive voting cards happy path.
	 */
	@Test
	public void testDownloadInactiveVotingCards() throws IOException {

		final String electionEventId = "1";
		final ResponseEntity<InputStreamResource> expectedResponse = new ResponseEntity<>(HttpStatus.OK);

		/* Expectations */
		Mockito.when(mockVotingCardDownloadProxy.downloadInactiveVotingCards(electionEventId)).thenReturn(expectedResponse);

		/* Execution */
		final ResponseEntity<InputStreamResource> response = classUnderTest.downloadInactiveVotingCards(electionEventId);

		/* Verification */
		Mockito.verify(mockVotingCardDownloadProxy).downloadInactiveVotingCards(electionEventId);

		assertNotNull(response);
		assertEquals(HttpStatus.OK, response.getStatusCode());
	}
}

