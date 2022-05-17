/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.mixoffline;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

import java.security.SecureRandom;
import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalService;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.RandomService;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.mixnet.MixnetService;
import ch.post.it.evoting.cryptoprimitives.mixnet.VerifiableShuffle;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ZqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.DecryptionProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.VerifiableDecryptions;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProofService;
import ch.post.it.evoting.domain.configuration.ControlComponentPublicKeys;
import ch.post.it.evoting.domain.configuration.ElectionEventContext;
import ch.post.it.evoting.domain.tally.VerifyMixDecHelper;
import ch.post.it.evoting.domain.tally.VerifyMixDecInput;

@DisplayName("VerifyMixDecOnline with")
class VerifyMixDecOfflineServiceTest extends TestGroupSetup {

	private static final RandomService RANDOM_SERVICE = new RandomService();
	private static final SecureRandom RANDOM = new SecureRandom();
	private static final int ID_LENGTH = 32;
	private static final int N = 2;

	private final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(gqGroup);
	private final VerifyMixDecHelper verifyMixDecOnlineHelper = new VerifyMixDecHelper(gqGroup);
	private VerifyMixDecOfflineService verifyMixDecOfflineService;
	private VerifyMixDecOfflineContext context;
	private VerifyMixDecInput input;

	@BeforeEach
	void setup() {
		final ElGamalService elGamalService = new ElGamalService();
		final MixnetService mixnetService = new MixnetService();
		final ZeroKnowledgeProofService zeroKnowledgeProofService = new ZeroKnowledgeProofService();
		verifyMixDecOfflineService = new VerifyMixDecOfflineService(elGamalService, mixnetService, zeroKnowledgeProofService);

		final String electionEventId = RANDOM_SERVICE.genRandomBase16String(ID_LENGTH).toLowerCase();
		final String ballotBoxId = RANDOM_SERVICE.genRandomBase16String(ID_LENGTH).toLowerCase();
		final int l = RANDOM.nextInt(5) + 1;
		context = new VerifyMixDecOfflineContext(electionEventId, ballotBoxId, l);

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
		input = new VerifyMixDecInput(initialCiphertexts, Arrays.asList(verifiableShuffle, verifiableShuffle, verifiableShuffle, verifiableShuffle),
				Arrays.asList(verifiableDecryptions, verifiableDecryptions, verifiableDecryptions, verifiableDecryptions), electionPublicKey,
				ccmElectionPublicKeys, electoralBoardPublicKey);
	}

	@Test
	@DisplayName("null parameters throws a NullPointerException")
	void verifyMixDecOnlineWithNullParametersThrows() {
		assertThrows(NullPointerException.class, () -> verifyMixDecOfflineService.verifyMixDecOffline(null, input));
		assertThrows(NullPointerException.class, () -> verifyMixDecOfflineService.verifyMixDecOffline(context, null));
	}

	@Test
	@DisplayName("initial ciphertexts not having same number of allowed write-ins + 1 elements throws an IllegalArgumentException")
	void verifyMixDecOfflineWithBadNumberOfInitialCiphertextsThrows() {
		final VerifyMixDecInput tooLongInitialCiphertextsInput = spy(input);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> tooLongInitialCiphertexts = elGamalGenerator.genRandomCiphertextVector(N,
				context.getNumberOfAllowedWriteInsPlusOne() + 1);
		doReturn(tooLongInitialCiphertexts).when(tooLongInitialCiphertextsInput).getInitialCiphertexts();
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> verifyMixDecOfflineService.verifyMixDecOffline(context, tooLongInitialCiphertextsInput));
		assertEquals("The votes must have exactly the number of allowed write-ins + 1 elements.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with valid parameters does not throw")
	void verifyMixDecOfflineValidParametersDoesNotThrow() {
		final GqGroup largeGqGroup = GroupTestData.getLargeGqGroup();
		final ElGamalGenerator largeElGamalGenerator = new ElGamalGenerator(largeGqGroup);
		final ZqGroupGenerator largeZqGroupGenerator = new ZqGroupGenerator(ZqGroup.sameOrderAs(largeGqGroup));
		final VerifyMixDecHelper largeVerifyMixDecHelper = new VerifyMixDecHelper(largeGqGroup);
		final int l = context.getNumberOfAllowedWriteInsPlusOne();
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> initialCiphertexts = largeElGamalGenerator.genRandomCiphertextVector(N, l);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> ciphertexts = largeElGamalGenerator.genRandomCiphertextVector(N, l);
		final VerifiableShuffle verifiableShuffle = new VerifiableShuffle(ciphertexts, largeVerifyMixDecHelper.createShuffleArgument(N, l));
		final DecryptionProof decryptionProof = new DecryptionProof(largeZqGroupGenerator.genRandomZqElementMember(),
				largeZqGroupGenerator.genRandomZqElementVector(l));
		final VerifiableDecryptions verifiableDecryptions = new VerifiableDecryptions(ciphertexts, GroupVector.of(decryptionProof, decryptionProof));
		final ElectionEventContext electionEventContext = largeVerifyMixDecHelper.createElectionEventContext(context.getElectionEventId(),
				context.getBallotBoxId(), l);
		final ElGamalMultiRecipientPublicKey electionPublicKey = electionEventContext.getElectionPublicKey();
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccmElectionPublicKeys = electionEventContext.getCombinedControlComponentPublicKeys()
				.stream()
				.map(ControlComponentPublicKeys::getCcmElectionPublicKey)
				.collect(GroupVector.toGroupVector());
		final ElGamalMultiRecipientPublicKey electoralBoardPublicKey = electionEventContext.getElectoralBoardPublicKey();
		input = new VerifyMixDecInput(initialCiphertexts, Arrays.asList(verifiableShuffle, verifiableShuffle, verifiableShuffle, verifiableShuffle),
				Arrays.asList(verifiableDecryptions, verifiableDecryptions, verifiableDecryptions, verifiableDecryptions), electionPublicKey,
				ccmElectionPublicKeys, electoralBoardPublicKey);

		assertDoesNotThrow(() -> verifyMixDecOfflineService.verifyMixDecOffline(context, input));
	}
}