/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online.controller;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.securedatamanager.online.service.EncryptedLongReturnCodeSharesService;
import ch.post.it.evoting.securedatamanager.online.service.VotingCardSetComputationService;
import ch.post.it.evoting.securedatamanager.online.service.VotingCardSetDownloadService;
import ch.post.it.evoting.securedatamanager.shared.service.ControlComponentPublicKeysService;
import ch.post.it.evoting.securedatamanager.shared.service.IdleStatusService;

@DisplayName("VotingCardSetOnlineController ")
@WebMvcTest(VotingCardSetOnlineController.class)
class VotingCardSetOnlineControllerIT {

	private static final Random random = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static final String KEYS_NOT_EXIST = "KEYS_NOT_EXIST";
	private static final String KEYS_NOT_EXIST_DESCRIPTION = "The Control Components keys do not exist for this election event.";

	@Autowired
	private WebTestClient webTestClient;

	@SpyBean
	private IdleStatusService idleStatusService;

	@MockBean
	@SuppressWarnings("unused")
	private VotingCardSetDownloadService votingCardSetDownloadService;

	@MockBean
	private VotingCardSetComputationService votingCardSetComputationService;

	@MockBean
	private ControlComponentPublicKeysService controlComponentPublicKeysService;

	@MockBean
	@SuppressWarnings("unused")
	private EncryptedLongReturnCodeSharesService encryptedLongReturnCodeSharesService;

	private String electionEventId;
	private String targetUrl;
	private String lockId;

	@BeforeEach
	void setup() {
		reset(idleStatusService, votingCardSetComputationService, controlComponentPublicKeysService);

		electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
		targetUrl = String.format("/sdm-backend/online/votingcardsets/electionevent/%s/compute", electionEventId);
		lockId = electionEventId + "-compute";
	}

	@Test
	@DisplayName("returns BAD_REQUEST when CCKeys don't exist")
	void badRequestWhenCcKeysDontExist() {
		when(controlComponentPublicKeysService.exist(electionEventId)).thenReturn(false);

		final ObjectNode errorBody = prepareJsonError(electionEventId, KEYS_NOT_EXIST, KEYS_NOT_EXIST_DESCRIPTION);

		webTestClient.put().uri(targetUrl)
				.exchange()
				.expectStatus().isBadRequest()
				.expectBody().json(errorBody.toString());

		verify(votingCardSetComputationService, times(0)).computeVotingCardSets(electionEventId);
	}

	@Test
	@DisplayName("returns ACCEPTED when already computing")
	void acceptedWhenAlreadyComputing() {
		when(controlComponentPublicKeysService.exist(electionEventId)).thenReturn(true);
		when(idleStatusService.getIdLock(lockId)).thenReturn(false);

		webTestClient.put().uri(targetUrl)
				.exchange()
				.expectStatus().isAccepted()
				.expectBody().isEmpty();

		verify(votingCardSetComputationService, times(0)).computeVotingCardSets(electionEventId);
	}

	@Test
	@DisplayName("returns ACCEPTED when computing launched")
	void acceptedWhenComputing() {
		when(controlComponentPublicKeysService.exist(electionEventId)).thenReturn(true);
		when(idleStatusService.getIdLock(lockId)).thenReturn(true);
		doNothing().when(votingCardSetComputationService).computeVotingCardSets(electionEventId);

		webTestClient.put().uri(targetUrl)
				.exchange()
				.expectStatus().isAccepted()
				.expectBody().isEmpty();

		verify(votingCardSetComputationService).computeVotingCardSets(electionEventId);
		verify(idleStatusService).freeIdLock(lockId);
	}

	private ObjectNode prepareJsonError(final String electionEventId, final String code, final String description) {
		final ObjectNode rootNode = JsonNodeFactory.instance.objectNode();
		final ObjectNode errorNode = rootNode.putObject("error");
		errorNode.put("code", code);
		errorNode.put("description", description);
		final ObjectNode context = errorNode.putObject("context");
		context.put("electionEventId", electionEventId);

		return rootNode;
	}

}