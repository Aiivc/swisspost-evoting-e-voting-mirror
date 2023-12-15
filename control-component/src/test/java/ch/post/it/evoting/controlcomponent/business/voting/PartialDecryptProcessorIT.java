/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.business.voting;

import static ch.post.it.evoting.controlcomponent.TestKeyStoreInitializer.KEYSTORE_FILENAME_PATH;
import static ch.post.it.evoting.controlcomponent.TestKeyStoreInitializer.KEYSTORE_PASSWORD_FILENAME_PATH;
import static ch.post.it.evoting.domain.SharedQueue.MESSAGE_HEADER_MESSAGE_TYPE;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.security.SignatureException;
import java.util.UUID;

import jakarta.jms.JMSException;
import jakarta.jms.Message;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.jms.core.JmsTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.controlcomponent.ArtemisSupport;
import ch.post.it.evoting.controlcomponent.ElectionSetupUtils;
import ch.post.it.evoting.controlcomponent.TestDatabaseCleanUpService;
import ch.post.it.evoting.controlcomponent.TestSigner;
import ch.post.it.evoting.controlcomponent.domain.ElectionEventState;
import ch.post.it.evoting.controlcomponent.domain.VerificationCard;
import ch.post.it.evoting.controlcomponent.service.ElectionContextService;
import ch.post.it.evoting.controlcomponent.service.ElectionEventService;
import ch.post.it.evoting.controlcomponent.service.ElectionEventStateService;
import ch.post.it.evoting.controlcomponent.service.VerificationCardService;
import ch.post.it.evoting.controlcomponent.service.VerificationCardSetService;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.GqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ZqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.domain.voting.sendvote.PartiallyDecryptedEncryptedPCC;
import ch.post.it.evoting.domain.voting.sendvote.VotingServerEncryptedVotePayload;
import ch.post.it.evoting.evotinglibraries.domain.common.ChannelSecurityContextData;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.common.EncryptedVerifiableVote;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;

@DisplayName("PartialDecryptProcessor consuming")
class PartialDecryptProcessorIT extends ArtemisSupport {

	private static final Random random = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();

	private final GqGroup gqGroup = GroupTestData.getLargeGqGroup();
	private final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(gqGroup);
	private final GqGroupGenerator gqGroupGenerator = new GqGroupGenerator(gqGroup);
	private final ZqGroupGenerator zqGroupGenerator = new ZqGroupGenerator(ZqGroup.sameOrderAs(gqGroup));

	private byte[] encryptedVotePayloadBytes;

	@Autowired
	private JmsTemplate jmsTemplate;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private ElectionEventService electionEventService;

	@Autowired
	private VerificationCardSetService verificationCardSetService;

	@Autowired
	private VerificationCardService verificationCardService;

	@Autowired
	private ElectionContextService electionContextService;

	@Autowired
	private ElectionEventStateService electionEventStateService;

	@Autowired
	private TestDatabaseCleanUpService testDatabaseCleanUpService;

	@SpyBean
	private SignatureKeystore<Alias> signatureKeystoreService;

	@MockBean
	private PartialDecryptService partialDecryptService;

	@BeforeEach
	void setUp() throws IOException, SignatureException {
		reset(signatureKeystoreService, partialDecryptService);

		final String electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);

		final ElectionEventContext electionEventContext = ElectionSetupUtils.genElectionEventContext(electionEventId, gqGroup, 1, 1);

		// Save election event. The election must be in the CONFIGURED state for this processor.
		electionEventService.save(electionEventId, gqGroup);
		electionEventStateService.updateElectionEventState(electionEventId, ElectionEventState.CONFIGURED);

		// Save election event context.
		electionContextService.save(electionEventContext);

		// Create verification card.
		final String verificationCardId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final String verificationCardSetId = electionEventContext.verificationCardSetContexts().get(0).getVerificationCardSetId();
		final ElGamalMultiRecipientPublicKey publicKey = elGamalGenerator.genRandomPublicKey(1);
		verificationCardService.save(new VerificationCard(verificationCardId, verificationCardSetId, publicKey));

		// Request payload.
		final ContextIds contextIds = new ContextIds(electionEventId, verificationCardSetId, verificationCardId);
		final EncryptedVerifiableVote encryptedVerifiableVote = ElectionSetupUtils.genEncryptedVerifiableVote(contextIds, gqGroup);

		final VotingServerEncryptedVotePayload votingServerEncryptedVotePayload = new VotingServerEncryptedVotePayload(gqGroup,
				encryptedVerifiableVote);

		final TestSigner votingServerSigner = new TestSigner(KEYSTORE_FILENAME_PATH, KEYSTORE_PASSWORD_FILENAME_PATH, Alias.VOTING_SERVER);
		votingServerSigner.sign(votingServerEncryptedVotePayload,
				ChannelSecurityContextData.votingServerEncryptedVote(electionEventId, verificationCardSetId, verificationCardId));

		encryptedVotePayloadBytes = objectMapper.writeValueAsBytes(votingServerEncryptedVotePayload);

		// For now still mock the PartialDecrypt response.
		final ExponentiationProof exponentiationProof = new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementMember());
		final GroupVector<GqElement, GqGroup> exponentiatedGammas = gqGroupGenerator.genRandomGqElementVector(1);
		final PartiallyDecryptedEncryptedPCC partiallyDecryptedEncryptedPCC = new PartiallyDecryptedEncryptedPCC(contextIds, 1, exponentiatedGammas,
				GroupVector.of(exponentiationProof));
		when(partialDecryptService.performPartialDecrypt(any())).thenReturn(partiallyDecryptedEncryptedPCC);
	}

	@AfterEach
	void cleanUp() {
		testDatabaseCleanUpService.cleanUp();
	}

	@Test
	@DisplayName("a request for the first time perform calculation")
	void firstTimeCommand() throws JMSException {
		// Send to request queue the VotingServerEncryptedVotePayload.
		final String correlationId = UUID.randomUUID().toString();
		jmsTemplate.convertAndSend(CONTROL_COMPONENT_QUEUE_1, encryptedVotePayloadBytes, jsmMessage -> {
			jsmMessage.setJMSCorrelationID(correlationId);
			jsmMessage.setStringProperty(MESSAGE_HEADER_MESSAGE_TYPE, VotingServerEncryptedVotePayload.class.getName());
			return jsmMessage;
		});

		// Verifications.
		final Message responseMessage = jmsTemplate.receive(VOTING_SERVER_QUEUE);
		assertNotNull(responseMessage);
		assertEquals(correlationId, responseMessage.getJMSCorrelationID());
	}

	@Test
	@DisplayName("problem verifying VotingServerEncryptedVotePayload signature sends null message")
	void problemVerifyingPayloadSignatureSendsNullMessage() throws SignatureException {
		doThrow(SignatureException.class).when(signatureKeystoreService).verifySignature(any(), any(), any(), any());

		// Send to request queue the VotingServerEncryptedVotePayload.
		final String correlationId = UUID.randomUUID().toString();
		jmsTemplate.convertAndSend(CONTROL_COMPONENT_QUEUE_1, encryptedVotePayloadBytes, jsmMessage -> {
			jsmMessage.setJMSCorrelationID(correlationId);
			jsmMessage.setStringProperty(MESSAGE_HEADER_MESSAGE_TYPE, VotingServerEncryptedVotePayload.class.getName());
			return jsmMessage;
		});

		// There should not be any response.
		assertNull(jmsTemplate.receive(VOTING_SERVER_QUEUE));
	}

	@Test
	@DisplayName("invalid VotingServerEncryptedVotePayload signature sends null message")
	void invalidPayloadSignatureSendsNullMessage() throws SignatureException {
		doReturn(false).when(signatureKeystoreService).verifySignature(any(), any(), any(), any());

		// Send to request queue the VotingServerEncryptedVotePayload.
		final String correlationId = UUID.randomUUID().toString();
		jmsTemplate.convertAndSend(CONTROL_COMPONENT_QUEUE_1, encryptedVotePayloadBytes, jsmMessage -> {
			jsmMessage.setJMSCorrelationID(correlationId);
			jsmMessage.setStringProperty(MESSAGE_HEADER_MESSAGE_TYPE, VotingServerEncryptedVotePayload.class.getName());
			return jsmMessage;
		});

		// There should not be any response.
		assertNull(jmsTemplate.receive(VOTING_SERVER_QUEUE));
	}

}
