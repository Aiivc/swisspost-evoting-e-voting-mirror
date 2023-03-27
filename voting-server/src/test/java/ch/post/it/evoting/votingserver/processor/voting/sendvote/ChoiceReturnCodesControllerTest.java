/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.voting.sendvote;

import static ch.post.it.evoting.evotinglibraries.domain.SerializationUtils.createCiphertextNode;
import static ch.post.it.evoting.evotinglibraries.domain.SerializationUtils.createExponentiationProofNode;
import static ch.post.it.evoting.evotinglibraries.domain.SerializationUtils.createPlaintextEqualityProofNode;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.math.BigInteger;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.validations.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ZqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.PlaintextEqualityProof;
import ch.post.it.evoting.domain.ContextIds;
import ch.post.it.evoting.domain.EncryptedVerifiableVote;
import ch.post.it.evoting.domain.SecurityLevelTestingOnly;
import ch.post.it.evoting.votingserver.processor.ElectionEventEntity;
import ch.post.it.evoting.votingserver.processor.ElectionEventService;

@SecurityLevelTestingOnly
@ExtendWith(MockitoExtension.class)
@DisplayName("ChoiceReturnCodesController")
class ChoiceReturnCodesControllerTest extends TestGroupSetup {

	private static final Random random = RandomFactory.createRandom();
	private static final ObjectMapper objectMapper = DomainObjectMapper.getNewInstance();

	private static String voteWithBallotIdJson;
	private static ChoiceReturnCodesController choiceReturnCodesController;

	private static String electionEventId;
	private static String verificationCardSetId;
	private static String credentialId;
	private static String verificationCardId;

	@Mock
	private ElectionEventService mockElectionEventService;

	@Mock
	private ChoiceReturnCodesService mockChoiceReturnCodesService;

	@BeforeAll
	static void setUpAll() {
		electionEventId = random.genRandomBase16String(32).toLowerCase(Locale.ENGLISH);
		verificationCardSetId = random.genRandomBase16String(32).toLowerCase(Locale.ENGLISH);
		credentialId = random.genRandomBase16String(32).toLowerCase(Locale.ENGLISH);
		verificationCardId = random.genRandomBase16String(32).toLowerCase(Locale.ENGLISH);

		// Create encrypted verifiable vote with ballot id json.
		final ObjectNode encryptedVerifiableVoteNode = createEncryptedVerifiableVoteNode(verificationCardSetId, verificationCardId);
		voteWithBallotIdJson = encryptedVerifiableVoteNode.toString();
	}

	@BeforeEach
	void setUp() {
		choiceReturnCodesController = new ChoiceReturnCodesController(objectMapper, mockElectionEventService, mockChoiceReturnCodesService);
	}

	@Test
	@DisplayName("retrieveShortChoiceReturnCodes with valid parameters and happy path")
	void retrieveShortChoiceReturnCodesHappyPath() throws IOException {
		final ChoiceReturnCodesResponsePayload shotChoiceReturnCodes = new ChoiceReturnCodesResponsePayload(List.of("1234"));

		/* Expectations */
		final byte[] encryptionGroup = objectMapper.writeValueAsBytes(gqGroup);
		final ElectionEventEntity electionEventEntity = new ElectionEventEntity(electionEventId, encryptionGroup);
		when(mockElectionEventService.retrieveElectionEventEntity(electionEventId)).thenReturn(electionEventEntity);

		when(mockChoiceReturnCodesService.retrieveShortChoiceReturnCodes(any(EncryptedVerifiableVote.class), anyString())).thenReturn(
				shotChoiceReturnCodes.choiceReturnCodes());

		/* Execution */
		final ChoiceReturnCodesResponsePayload response = choiceReturnCodesController.retrieveShortChoiceReturnCodes(electionEventId,
				verificationCardSetId, credentialId, verificationCardId, voteWithBallotIdJson);

		/* Verification */
		verify(mockChoiceReturnCodesService).retrieveShortChoiceReturnCodes(any(EncryptedVerifiableVote.class), anyString());

		assertNotNull(response);
		assertEquals(shotChoiceReturnCodes, response);
	}

	@Test
	@DisplayName("Invalid inputs throws Exception")
	void InvalidInput() {
		/* Execution */
		assertAll(
				() -> assertThrows(NullPointerException.class,
						() -> choiceReturnCodesController.retrieveShortChoiceReturnCodes(null,
								verificationCardSetId, credentialId, verificationCardId, voteWithBallotIdJson)),
				() -> assertThrows(NullPointerException.class,
						() -> choiceReturnCodesController.retrieveShortChoiceReturnCodes(electionEventId,
								null, credentialId, verificationCardId, voteWithBallotIdJson)),
				() -> assertThrows(NullPointerException.class,
						() -> choiceReturnCodesController.retrieveShortChoiceReturnCodes(electionEventId,
								verificationCardSetId, null, verificationCardId, voteWithBallotIdJson)),
				() -> assertThrows(NullPointerException.class,
						() -> choiceReturnCodesController.retrieveShortChoiceReturnCodes(electionEventId,
								verificationCardSetId, credentialId, null, voteWithBallotIdJson)),
				() -> assertThrows(FailedValidationException.class,
						() -> choiceReturnCodesController.retrieveShortChoiceReturnCodes("electionEventId",
								verificationCardSetId, credentialId, verificationCardId, voteWithBallotIdJson)),
				() -> assertThrows(FailedValidationException.class,
						() -> choiceReturnCodesController.retrieveShortChoiceReturnCodes(electionEventId,
								"verificationCardSetId", credentialId, verificationCardId, voteWithBallotIdJson)),
				() -> assertThrows(FailedValidationException.class,
						() -> choiceReturnCodesController.retrieveShortChoiceReturnCodes(electionEventId,
								verificationCardSetId, credentialId, "votingCardId", voteWithBallotIdJson))
		);
	}

	private static ObjectNode createEncryptedVerifiableVoteNode(final String verificationCardSetId, final String verificationCardId) {
		final String ballotId = random.genRandomBase16String(32).toLowerCase(Locale.ENGLISH);

		final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(gqGroup);
		final ContextIds contextIds = new ContextIds(electionEventId, verificationCardSetId, verificationCardId);
		final EncryptedVerifiableVote encryptedVerifiableVote = genEncryptedVerifiableVote(elGamalGenerator, contextIds);

		final ObjectNode contextIdsNode = objectMapper.createObjectNode();
		contextIdsNode.put("electionEventId", contextIds.electionEventId());
		contextIdsNode.put("verificationCardSetId", contextIds.verificationCardSetId());
		contextIdsNode.put("verificationCardId", contextIds.verificationCardId());

		final ObjectNode encryptedVerifiableVoteNode = objectMapper.createObjectNode();
		final ObjectNode encryptedVoteNode = createCiphertextNode(encryptedVerifiableVote.encryptedVote());
		final ObjectNode exponentiatedEncryptedVoteNode = createCiphertextNode(encryptedVerifiableVote.exponentiatedEncryptedVote());
		final ObjectNode encryptedPartialChoiceReturnCodesNode = createCiphertextNode(encryptedVerifiableVote.encryptedPartialChoiceReturnCodes());
		final ObjectNode exponentiationProofNode = createExponentiationProofNode(encryptedVerifiableVote.exponentiationProof());
		final ObjectNode plaintextEqualityProofNode = createPlaintextEqualityProofNode(encryptedVerifiableVote.plaintextEqualityProof());
		encryptedVerifiableVoteNode.set("contextIds", contextIdsNode);
		encryptedVerifiableVoteNode.set("encryptedVote", encryptedVoteNode);
		encryptedVerifiableVoteNode.set("exponentiatedEncryptedVote", exponentiatedEncryptedVoteNode);
		encryptedVerifiableVoteNode.set("encryptedPartialChoiceReturnCodes", encryptedPartialChoiceReturnCodesNode);
		encryptedVerifiableVoteNode.set("exponentiationProof", exponentiationProofNode);
		encryptedVerifiableVoteNode.set("plaintextEqualityProof", plaintextEqualityProofNode);

		final ObjectNode rootNode = objectMapper.createObjectNode();
		rootNode.put("ballotId", ballotId);
		rootNode.set("encryptedVerifiableVote", encryptedVerifiableVoteNode);

		return rootNode;
	}

	private static EncryptedVerifiableVote genEncryptedVerifiableVote(final ElGamalGenerator elGamalGenerator, final ContextIds contextIds) {
		final int numberOfWriteInsPlusOne = 1;
		final ElGamalMultiRecipientCiphertext encryptedVote = elGamalGenerator.genRandomCiphertext(numberOfWriteInsPlusOne);
		final GqGroup encryptionGroup = encryptedVote.getGroup();
		final ZqGroup zqGroup = ZqGroup.sameOrderAs(encryptionGroup);
		final BigInteger exponentValue = RandomFactory.createRandom().genRandomInteger(encryptionGroup.getQ());
		final ZqElement exponent = ZqElement.create(exponentValue, zqGroup);
		final ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote = encryptedVote.getCiphertextExponentiation(exponent);
		final ZqGroupGenerator zqGroupGenerator = new ZqGroupGenerator(zqGroup);
		final ExponentiationProof exponentiationProof = new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementMember());
		final PlaintextEqualityProof plaintextEqualityProof = new PlaintextEqualityProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementVector(2));
		final ElGamalMultiRecipientCiphertext encryptedPartialChoiceReturnCodes = elGamalGenerator.genRandomCiphertext(numberOfWriteInsPlusOne);

		return new EncryptedVerifiableVote(contextIds, encryptedVote, encryptedPartialChoiceReturnCodes, exponentiatedEncryptedVote,
				exponentiationProof, plaintextEqualityProof);
	}

}
