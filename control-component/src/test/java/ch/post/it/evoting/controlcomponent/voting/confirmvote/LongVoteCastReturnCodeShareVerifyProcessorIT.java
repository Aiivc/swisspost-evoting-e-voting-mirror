/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.voting.confirmvote;

import static ch.post.it.evoting.controlcomponent.TestKeyStoreInitializer.KEYSTORE_FILENAME_PATH;
import static ch.post.it.evoting.controlcomponent.TestKeyStoreInitializer.KEYSTORE_PASSWORD_FILENAME_PATH;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.security.SignatureException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.DirtiesContext;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.controlcomponent.ElectionContextService;
import ch.post.it.evoting.controlcomponent.ElectionEventEntity;
import ch.post.it.evoting.controlcomponent.ElectionEventService;
import ch.post.it.evoting.controlcomponent.ElectionEventState;
import ch.post.it.evoting.controlcomponent.ElectionEventStateService;
import ch.post.it.evoting.controlcomponent.ElectionSetupUtils;
import ch.post.it.evoting.controlcomponent.MessageBrokerIntegrationTestBase;
import ch.post.it.evoting.controlcomponent.TestDatabaseCleanUpService;
import ch.post.it.evoting.controlcomponent.TestSigner;
import ch.post.it.evoting.controlcomponent.VerificationCard;
import ch.post.it.evoting.controlcomponent.VerificationCardService;
import ch.post.it.evoting.controlcomponent.VerificationCardSetEntity;
import ch.post.it.evoting.controlcomponent.VerificationCardSetService;
import ch.post.it.evoting.controlcomponent.VerificationCardStateService;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.GqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ZqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.domain.voting.confirmvote.ConfirmationKey;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponenthlVCCPayload;
import ch.post.it.evoting.domain.voting.confirmvote.ControlComponentlVCCSharePayload;
import ch.post.it.evoting.domain.voting.confirmvote.LongVoteCastReturnCodesShare;
import ch.post.it.evoting.evotinglibraries.domain.common.ChannelSecurityContextData;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.election.CombinedCorrectnessInformation;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;

@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class LongVoteCastReturnCodeShareVerifyProcessorIT extends MessageBrokerIntegrationTestBase {

	private static final Random random = RandomFactory.createRandom();

	private static List<ControlComponenthlVCCPayload> controlComponenthlVCCPayloads;
	private static GqElement longVoteCastReturnCodeShare;
	private static ExponentiationProof exponentiationProof;
	private static ContextIds contextIds;
	private static GqGroup gqGroup;

	@Autowired
	private RabbitTemplate rabbitTemplate;

	@Autowired
	private ObjectMapper objectMapper;

	@BeforeAll
	static void setUpAll(
			@Autowired
			final ElectionEventService electionEventService,
			@Autowired
			final VerificationCardSetService verificationCardSetService,
			@Autowired
			final Hash hash,
			@Autowired
			final ElectionContextService electionContextService,
			@Autowired
			final ElectionEventStateService electionEventStateService,
			@Autowired
			final VerificationCardService verificationCardService,
			@Autowired
			final VerificationCardStateService verificationCardStateService,
			@Autowired
			final LongVoteCastReturnCodesShareService longVoteCastReturnCodesShareService) throws IOException, SignatureException {

		final String electionEventId = random.genRandomBase16String(32);
		gqGroup = GroupTestData.getLargeGqGroup();

		final ElectionEventContext electionEventContext = ElectionSetupUtils.genElectionEventContext(electionEventId, gqGroup, 1, 1);

		// Save election event. The election must be in the CONFIGURED state for this processor.
		final ElectionEventEntity electionEventEntity = electionEventService.save(electionEventId, gqGroup);
		electionEventStateService.updateElectionEventState(electionEventId, ElectionEventState.CONFIGURED);

		// Save verification card sets.
		final List<VerificationCardSetContext> verificationCardSetContexts = electionEventContext.verificationCardSetContexts();
		verificationCardSetContexts.forEach(verificationCardSetContext -> {
			final String verificationCardSetId = verificationCardSetContext.verificationCardSetId();
			final VerificationCardSetEntity verificationCardSetEntity = new VerificationCardSetEntity(verificationCardSetId, electionEventEntity,
					new CombinedCorrectnessInformation(Collections.emptyList()));
			verificationCardSetService.save(verificationCardSetEntity);
		});

		// Save election event context.
		electionContextService.save(electionEventContext);

		// Create verification card.
		final String verificationCardSetId = electionEventContext.verificationCardSetContexts().get(0).verificationCardSetId();
		final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(gqGroup);
		final String verificationCardId = random.genRandomBase16String(32);
		final ElGamalMultiRecipientPublicKey publicKey = elGamalGenerator.genRandomPublicKey(1);
		verificationCardService.save(new VerificationCard(verificationCardId, verificationCardSetId, publicKey));

		contextIds = new ContextIds(electionEventId, verificationCardSetId, verificationCardId);

		// Save allow list.
		final String hashedLongVoteCastReturnCode = random.genRandomBase64String(BASE64_ENCODED_HASH_OUTPUT_LENGTH);
		final List<String> otherCCRsHashedLongVoteCastReturnCodes = List.of(random.genRandomBase64String(BASE64_ENCODED_HASH_OUTPUT_LENGTH),
				random.genRandomBase64String(BASE64_ENCODED_HASH_OUTPUT_LENGTH), random.genRandomBase64String(BASE64_ENCODED_HASH_OUTPUT_LENGTH));

		final List<String> hlVCC = new ArrayList<>();
		hlVCC.add(hashedLongVoteCastReturnCode);
		hlVCC.addAll(otherCCRsHashedLongVoteCastReturnCodes);

		final List<HashableString> i_aux_list = Stream.of("VerifyLVCCHash", electionEventId, verificationCardSetId, verificationCardId)
				.map(HashableString::from)
				.toList();
		final HashableList i_aux = HashableList.from(i_aux_list);
		final HashableString hlVCC_id_1 = HashableString.from(hlVCC.get(0));
		final HashableString hlVCC_id_2 = HashableString.from(hlVCC.get(1));
		final HashableString hlVCC_id_3 = HashableString.from(hlVCC.get(2));
		final HashableString hlVCC_id_4 = HashableString.from(hlVCC.get(3));
		final String hhlVCC_id = Base64.getEncoder().encodeToString(hash.recursiveHash(i_aux, hlVCC_id_1, hlVCC_id_2, hlVCC_id_3, hlVCC_id_4));

		final List<String> L_lVCC = new ArrayList<>();
		L_lVCC.add(hhlVCC_id);

		verificationCardSetService.setLongVoteCastReturnCodesAllowList(verificationCardSetId, L_lVCC);

		//Mark card as LCC share created
		verificationCardStateService.setSentVote(verificationCardId);

		final GqGroupGenerator gqGroupGenerator = new GqGroupGenerator(gqGroup);
		final ZqGroupGenerator zqGroupGenerator = new ZqGroupGenerator(ZqGroup.sameOrderAs(gqGroup));

		longVoteCastReturnCodeShare = gqGroupGenerator.genMember();
		exponentiationProof = new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(), zqGroupGenerator.genRandomZqElementMember());

		final ConfirmationKey confirmationKey = new ConfirmationKey(contextIds, new GqGroupGenerator(gqGroup).genMember());

		// Simulate call to CreateLVCCShare algorithm
		verificationCardStateService.incrementConfirmationAttempts(verificationCardId);
		final CreateLVCCShareOutput createLVCCShareOutput = new CreateLVCCShareOutput(
				hash.hashAndSquare(confirmationKey.element().getValue(), gqGroup),
				longVoteCastReturnCodeShare,
				"hash",
				gqGroupGenerator.genMember(),
				exponentiationProof,
				1
		);
		longVoteCastReturnCodesShareService.saveLVCCShare(confirmationKey, createLVCCShareOutput);

		controlComponenthlVCCPayloads = List.of(
				getSignedControlComponenthlVCCPayload(confirmationKey, 1, hashedLongVoteCastReturnCode),
				getSignedControlComponenthlVCCPayload(confirmationKey, 2, otherCCRsHashedLongVoteCastReturnCodes.get(0)),
				getSignedControlComponenthlVCCPayload(confirmationKey, 3, otherCCRsHashedLongVoteCastReturnCodes.get(1)),
				getSignedControlComponenthlVCCPayload(confirmationKey, 4, otherCCRsHashedLongVoteCastReturnCodes.get(2))
		);
	}

	@AfterAll
	static void cleanUp(
			@Autowired
			final TestDatabaseCleanUpService testDatabaseCleanUpService) {
		testDatabaseCleanUpService.cleanUp();
	}

	@Test
	void happyPath() throws IOException {
		final MessageProperties messageProperties = new MessageProperties();
		final String correlationId = UUID.randomUUID().toString();
		messageProperties.setCorrelationId(correlationId);

		final Message message = new Message(objectMapper.writeValueAsBytes(controlComponenthlVCCPayloads), messageProperties);
		rabbitTemplate.send(RABBITMQ_EXCHANGE, VERIFY_LVCC_SHARE_HASH_REQUEST_QUEUE_1, message);

		final Message response = rabbitTemplate.receive(VERIFY_LVCC_SHARE_HASH_RESPONSE_QUEUE_1, 5000);

		assertNotNull(response);

		final ControlComponentlVCCSharePayload responsePayload =
				objectMapper.readValue(response.getBody(), ControlComponentlVCCSharePayload.class);

		assertTrue(responsePayload.isVerified());
		assertEquals(gqGroup, responsePayload.getEncryptionGroup());
		assertNotNull(responsePayload.getSignature());

		final LongVoteCastReturnCodesShare longVoteCastReturnCodesShare = responsePayload.getLongVoteCastReturnCodesShare()
				.orElseThrow(() -> new IllegalStateException("We checked is verified, shouldn't reach here"));
		assertNotNull(longVoteCastReturnCodesShare);

		assertEquals(1, longVoteCastReturnCodesShare.nodeId());
		assertEquals(contextIds.electionEventId(), longVoteCastReturnCodesShare.electionEventId());
		assertEquals(contextIds.verificationCardSetId(), longVoteCastReturnCodesShare.verificationCardSetId());
		assertEquals(contextIds.verificationCardId(), longVoteCastReturnCodesShare.verificationCardId());
	}

	private static ControlComponenthlVCCPayload getSignedControlComponenthlVCCPayload(final ConfirmationKey confirmationKey,
			final int nodeId, final String hashLongVoteCastCodeShare) throws IOException, SignatureException {

		final ControlComponenthlVCCPayload controlComponenthlVCCPayload =
				new ControlComponenthlVCCPayload(gqGroup, nodeId, hashLongVoteCastCodeShare, confirmationKey);

		final TestSigner controlComponentByNodeIdSigner = new TestSigner(KEYSTORE_FILENAME_PATH, KEYSTORE_PASSWORD_FILENAME_PATH,
				Alias.getControlComponentByNodeId(nodeId));
		controlComponentByNodeIdSigner.sign(controlComponenthlVCCPayload,
				ChannelSecurityContextData.controlComponenthlVCC(nodeId, contextIds.electionEventId(), contextIds.verificationCardSetId(),
						contextIds.verificationCardId()));

		return controlComponenthlVCCPayload;
	}
}

