/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.messagebrokerorchestrator.voting.confirmvote;

import static ch.post.it.evoting.domain.SharedQueue.CREATE_LVCC_SHARE_HASH_REQUEST_PATTERN;
import static ch.post.it.evoting.domain.SharedQueue.CREATE_LVCC_SHARE_HASH_RESPONSE_PATTERN;
import static ch.post.it.evoting.domain.SharedQueue.VERIFY_LVCC_SHARE_HASH_REQUEST_PATTERN;
import static ch.post.it.evoting.domain.SharedQueue.VERIFY_LVCC_SHARE_HASH_RESPONSE_PATTERN;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.scheduling.concurrent.CustomizableThreadFactory;
import org.springframework.test.web.reactive.server.WebTestClient;

import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.GqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ZqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.domain.Context;
import ch.post.it.evoting.domain.ContextIds;
import ch.post.it.evoting.domain.voting.confirmvote.ConfirmationKey;
import ch.post.it.evoting.domain.voting.confirmvote.ConfirmationKeyPayload;
import ch.post.it.evoting.domain.voting.confirmvote.LongVoteCastReturnCodesShare;
import ch.post.it.evoting.domain.voting.confirmvote.LongVoteCastReturnCodesShareHashPayload;
import ch.post.it.evoting.domain.voting.confirmvote.LongVoteCastReturnCodesSharePayload;
import ch.post.it.evoting.votingserver.messagebrokerorchestrator.BroadcastIntegrationTestService;
import ch.post.it.evoting.votingserver.messagebrokerorchestrator.IntegrationTestSupport;

class LongVoteCastReturnCodesSharesControllerTestIT extends IntegrationTestSupport {

	private static final String requestId = "random";

	@Autowired
	private BroadcastIntegrationTestService broadcastIntegrationTestService;

	@Autowired
	private WebTestClient webTestClient;

	@AfterEach
	void cleanUp() {
		broadcastIntegrationTestService.cleanUpMessageBrokerOrchestrator();
	}

	@Test
	@DisplayName("Process create LVCC Share Contributions")
	void happyPath() throws InterruptedException {

		final Context firstContext = Context.VOTING_RETURN_CODES_CREATE_LVCC_SHARE_HASH;
		final Context secondContext = Context.VOTING_RETURN_CODES_VERIFY_LVCC_SHARE_HASH;

		final String contextId = String.join("-", Arrays.asList(electionEventId, verificationCardSetId, verificationCardId));

		final CountDownLatch webClientCountDownLatch = new CountDownLatch(1);

		final ConfirmationKeyPayload confirmationKeyPayload = genRequestPayload();

		final ExecutorService executorService = Executors.newFixedThreadPool(1, new CustomizableThreadFactory("http-pool-"));

		//Send the HTTP request in a separate thread and wait for the results.
		executorService.execute(() -> {
			webTestClient.post()
					.uri(uriBuilder -> uriBuilder
							.path("/api/v1.1/voting/confirmvote/longvotecastreturncodeshare/electionevent/{electionEventId}/verificationCardSetId/{verificationCardSetId}/verificationCardId/{verificationCardId}")
							.build(electionEventId, verificationCardSetId, verificationCardId))
					.accept(MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML)
					.bodyValue(confirmationKeyPayload)
					.exchange()
					.expectStatus().isOk()
					.expectBody();

			webClientCountDownLatch.countDown();
		});

		broadcastIntegrationTestService.awaitBroadcastRequestsSaved(firstContext, contextId, 30, SECONDS);

		broadcastIntegrationTestService.respondWith(CREATE_LVCC_SHARE_HASH_REQUEST_PATTERN, CREATE_LVCC_SHARE_HASH_RESPONSE_PATTERN,
				this::getLongVoteCastReturnCodesShareHashResponsePayload);

		broadcastIntegrationTestService.awaitBroadcastRequestsSaved(secondContext, contextId, 30, SECONDS);

		broadcastIntegrationTestService.respondWith(VERIFY_LVCC_SHARE_HASH_REQUEST_PATTERN, VERIFY_LVCC_SHARE_HASH_RESPONSE_PATTERN,
				this::generateLongVoteCastReturnCodesSharePayload);

		assertTrue(webClientCountDownLatch.await(30, SECONDS));
	}

	@NotNull
	private LongVoteCastReturnCodesShareHashPayload getLongVoteCastReturnCodesShareHashResponsePayload(final Integer nodeId) {
		final ContextIds contextIds = new ContextIds(electionEventId, verificationCardSetId, verificationCardId);
		final CryptoPrimitivesPayloadSignature signature = new CryptoPrimitivesPayloadSignature(
				"randomSignatureContents".getBytes(StandardCharsets.UTF_8), null);
		return new LongVoteCastReturnCodesShareHashPayload(contextIds, nodeId, "randomHash", requestId, signature);
	}

	@NotNull
	private ConfirmationKeyPayload genRequestPayload() {
		final GqGroup gqGroup = GroupTestData.getGqGroup();
		final GqElement randomGqElement = new GqGroupGenerator(gqGroup).genMember();
		final ConfirmationKey confirmationKey = new ConfirmationKey(
				new ContextIds(electionEventId, verificationCardSetId, verificationCardId), randomGqElement);
		final CryptoPrimitivesPayloadSignature signature = new CryptoPrimitivesPayloadSignature("".getBytes(StandardCharsets.UTF_8), null);
		return new ConfirmationKeyPayload(gqGroup, confirmationKey, requestId, signature);
	}

	private LongVoteCastReturnCodesSharePayload generateLongVoteCastReturnCodesSharePayload(final Integer nodeId) {
		final GqGroup gqGroup = GroupTestData.getGqGroup();
		final GqElement randomGqElement = new GqGroupGenerator(gqGroup).genMember();
		final ZqElement randomZqElement = new ZqGroupGenerator(ZqGroup.sameOrderAs(gqGroup)).genRandomZqElementMember();
		final ExponentiationProof exponentiationProof = new ExponentiationProof(randomZqElement, randomZqElement);
		final String requestId = "5";
		final LongVoteCastReturnCodesShare longVoteCastReturnCodesShare = new LongVoteCastReturnCodesShare(electionEventId, verificationCardSetId,
				verificationCardId, nodeId, randomGqElement, randomGqElement, exponentiationProof);
		final LongVoteCastReturnCodesSharePayload longReturnCodesSharePayload = new LongVoteCastReturnCodesSharePayload(gqGroup,
				longVoteCastReturnCodesShare, requestId);
		CryptoPrimitivesPayloadSignature signature = new CryptoPrimitivesPayloadSignature(new byte[] {}, null);
		longReturnCodesSharePayload.setSignature(signature);
		return longReturnCodesSharePayload;
	}
}
