/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.tally.mixonline;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.controlcomponents.tally.mixonline.VerifyMixDecOnlineService.VerifyMixDecOnlineContext;
import ch.post.it.evoting.cryptoprimitives.CryptoPrimitives;
import ch.post.it.evoting.cryptoprimitives.CryptoPrimitivesService;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalService;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.mixnet.MixnetService;
import ch.post.it.evoting.cryptoprimitives.mixnet.VerifiableShuffle;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.cryptoprimitives.utils.VerificationResult;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.DecryptionProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.VerifiableDecryptions;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProofService;
import ch.post.it.evoting.domain.configuration.ControlComponentPublicKeys;
import ch.post.it.evoting.domain.configuration.ElectionEventContext;
import ch.post.it.evoting.domain.tally.VerifyMixDecHelper;
import ch.post.it.evoting.domain.tally.VerifyMixDecInput;

@DisplayName("VerifyMixDecOnlineService calling verifyMixDecOnline with")
class VerifyMixDecOnlineServiceTest extends TestGroupSetup {

	private static final int NODE_ID = 2;
	private static final int NUMBER_OF_ALLOWED_WRITE_INS_PLUS_ONE = 1;
	private static final int l = 1;
	private static final int N = 2; //	N = m*n
	private static final int l_ID = 32;
	private static VerifyMixDecOnlineService verifyMixDecOnlineService;
	private final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(gqGroup);
	private final CryptoPrimitives cryptoPrimitivesService = CryptoPrimitivesService.get();
	private final VerifyMixDecHelper verifyMixDecOnlineHelper = new VerifyMixDecHelper(gqGroup);
	private VerifyMixDecOnlineContext context;
	private VerifyMixDecInput input;

	@BeforeAll
	static void setUpAll() {
		final MixnetService mixnetService = mock(MixnetService.class);
		when(mixnetService.verifyShuffle(any(), any(), any(), any())).thenReturn(new VerificationSuccessTest());

		final ElGamalService elGamalService = new ElGamalService();

		final ZeroKnowledgeProofService zeroKnowledgeProofService = mock(ZeroKnowledgeProofService.class);
		when(zeroKnowledgeProofService.verifyDecryptions(any(), any(), any(), any())).thenReturn(new VerificationSuccessTest());

		verifyMixDecOnlineService = new VerifyMixDecOnlineService(mixnetService, elGamalService, zeroKnowledgeProofService);
	}

	@BeforeEach
	void setUp() {
		final String electionEventId = cryptoPrimitivesService.genRandomBase16String(l_ID).toLowerCase();
		final String ballotBoxId = cryptoPrimitivesService.genRandomBase16String(l_ID).toLowerCase();
		context = new VerifyMixDecOnlineContext(NODE_ID, electionEventId, ballotBoxId, NUMBER_OF_ALLOWED_WRITE_INS_PLUS_ONE);

		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> initialCiphertexts = elGamalGenerator.genRandomCiphertextVector(N, l);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> ciphertexts = elGamalGenerator.genRandomCiphertextVector(N, l);
		final VerifiableShuffle verifiableShuffle = new VerifiableShuffle(ciphertexts, verifyMixDecOnlineHelper.createShuffleArgument(N, l));
		final DecryptionProof decryptionProof = new DecryptionProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementVector(l));
		final VerifiableDecryptions verifiableDecryptions = new VerifiableDecryptions(ciphertexts, GroupVector.of(decryptionProof, decryptionProof));
		final ElectionEventContext electionEventContext = verifyMixDecOnlineHelper.createElectionEventContext(electionEventId, ballotBoxId, l);

		final ElGamalMultiRecipientPublicKey electionPublicKey = electionEventContext.getElectionPublicKey();
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccmElectionPublicKeys = electionEventContext.getCombinedControlComponentPublicKeys()
				.stream()
				.map(ControlComponentPublicKeys::getCcmElectionPublicKey)
				.collect(GroupVector.toGroupVector());
		final ElGamalMultiRecipientPublicKey electoralBoardPublicKey = electionEventContext.getElectoralBoardPublicKey();
		input = new VerifyMixDecInput(initialCiphertexts, Collections.singletonList(verifiableShuffle),
				Collections.singletonList(verifiableDecryptions), electionPublicKey, ccmElectionPublicKeys, electoralBoardPublicKey);
	}

	@Test
	@DisplayName("valid parameters does not throw")
	void validParams() {
		assertDoesNotThrow(() -> verifyMixDecOnlineService.verifyMixDecOnline(context, input));
	}

	@Test
	@DisplayName("valid parameters for node 3 does not throw")
	void validParamsNode3() {
		final String electionEventId = cryptoPrimitivesService.genRandomBase16String(l_ID).toLowerCase();
		final String ballotBoxId = cryptoPrimitivesService.genRandomBase16String(l_ID).toLowerCase();
		final VerifyMixDecOnlineContext verifyMixDecOnlineContext = new VerifyMixDecOnlineContext(3, electionEventId, ballotBoxId,
				NUMBER_OF_ALLOWED_WRITE_INS_PLUS_ONE);

		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> initialCiphertexts = elGamalGenerator.genRandomCiphertextVector(N, l);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> ciphertexts = elGamalGenerator.genRandomCiphertextVector(N, l);
		final VerifiableShuffle verifiableShuffle = new VerifiableShuffle(ciphertexts, verifyMixDecOnlineHelper.createShuffleArgument(N, l));
		final DecryptionProof decryptionProof = new DecryptionProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementVector(l));
		final VerifiableDecryptions verifiableDecryptions = new VerifiableDecryptions(ciphertexts, GroupVector.of(decryptionProof, decryptionProof));
		final ElectionEventContext electionEventContext = verifyMixDecOnlineHelper.createElectionEventContext(electionEventId, ballotBoxId, l);
		final ElGamalMultiRecipientPublicKey electionPublicKey = electionEventContext.getElectionPublicKey();
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccmElectionPublicKeys = electionEventContext.getCombinedControlComponentPublicKeys()
				.stream()
				.map(ControlComponentPublicKeys::getCcmElectionPublicKey)
				.collect(GroupVector.toGroupVector());
		final ElGamalMultiRecipientPublicKey electoralBoardPublicKey = electionEventContext.getElectoralBoardPublicKey();
		final VerifyMixDecInput verifyMixDecOnlineInput = new VerifyMixDecInput(initialCiphertexts,
				Arrays.asList(verifiableShuffle, verifiableShuffle), Arrays.asList(verifiableDecryptions, verifiableDecryptions),
				electionPublicKey, ccmElectionPublicKeys, electoralBoardPublicKey);

		assertDoesNotThrow(() -> verifyMixDecOnlineService.verifyMixDecOnline(verifyMixDecOnlineContext, verifyMixDecOnlineInput));
	}

	@Test
	@DisplayName("any null parameter throws NullPointerException")
	void nullParamsThrows() {
		assertThrows(NullPointerException.class, () -> verifyMixDecOnlineService.verifyMixDecOnline(null, input));
		assertThrows(NullPointerException.class, () -> verifyMixDecOnlineService.verifyMixDecOnline(context, null));
	}

	@Test
	@DisplayName("not enough votes throws IllegalArgumentException")
	void notEnoughVotesThrows() {
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> initialCiphertexts = elGamalGenerator.genRandomCiphertextVector(1, l);

		final VerifyMixDecInput notEnoughVotesInput = mock(VerifyMixDecInput.class);
		when(notEnoughVotesInput.getInitialCiphertexts()).thenReturn(initialCiphertexts);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> verifyMixDecOnlineService.verifyMixDecOnline(context, notEnoughVotesInput));
		assertEquals("There must be at least two votes.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("ciphertext size not matching number of write ins throws IllegalArgumentException")
	void ciphertextSizeNotMatchingWriteInsThrows() {
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> notMatchingCiphertextSize = elGamalGenerator.genRandomCiphertextVector(N, 2);

		final VerifyMixDecInput notMatchingCiphertextSizeInput = mock(VerifyMixDecInput.class);
		when(notMatchingCiphertextSizeInput.getInitialCiphertexts()).thenReturn(notMatchingCiphertextSize);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> verifyMixDecOnlineService.verifyMixDecOnline(context, notMatchingCiphertextSizeInput));
		final String errorMessage = String.format("The ciphertexts size must be the number of allowed write-ins + 1. [l: %s, delta_hat: %s]", 2,
				NUMBER_OF_ALLOWED_WRITE_INS_PLUS_ONE);
		assertEquals(errorMessage, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("wrong number of verifiable shuffles throws IllegalArgumentException")
	void wrongNumberOfVerifiableShufflesThrows() {
		final VerifiableDecryptions verifiableDecryptions = input.getPrecedingVerifiableDecryptedVotes().get(0);
		final VerifiableShuffle verifiableShuffle = input.getPrecedingVerifiableShuffledVotes().get(0);
		final VerifyMixDecInput wrongShufflesInput = new VerifyMixDecInput(
				input.getInitialCiphertexts(),
				Arrays.asList(verifiableShuffle, verifiableShuffle),
				Arrays.asList(verifiableDecryptions, verifiableDecryptions),
				input.getElectionPublicKey(),
				input.getCcmElectionPublicKeys(),
				input.getElectoralBoardPublicKey()
		);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> verifyMixDecOnlineService.verifyMixDecOnline(context, wrongShufflesInput));
		final String errorMessage = String.format("Wrong number of verifiable shuffles. [expected: %s, actual: %s]", NODE_ID - 1, 2);
		assertEquals(errorMessage, Throwables.getRootCause(exception).getMessage());
	}

	static class VerificationSuccessTest implements VerificationResult {

		@Override
		public boolean isVerified() {
			return true;
		}

		@Override
		public Deque<String> getErrorMessages() {
			return null;
		}
	}

}