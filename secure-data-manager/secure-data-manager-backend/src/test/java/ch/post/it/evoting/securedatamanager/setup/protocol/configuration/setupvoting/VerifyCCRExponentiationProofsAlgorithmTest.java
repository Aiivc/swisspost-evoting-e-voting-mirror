/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import static ch.post.it.evoting.cryptoprimitives.math.GroupVector.toGroupVector;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.BigIntegersOptimizations;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.domain.generators.ControlComponentCodeSharesPayloadGenerator;
import ch.post.it.evoting.domain.generators.SetupComponentVerificationDataPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.ControlComponentCodeShare;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.ControlComponentCodeSharesPayload;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.SetupComponentVerificationData;
import ch.post.it.evoting.evotinglibraries.domain.returncodes.SetupComponentVerificationDataPayload;
import ch.post.it.evoting.evotinglibraries.toolbox.BigIntegerExponentiationOptimizer;

@DisplayName("VerifyCCRExponentiationProofsAlgorithm")
class VerifyCCRExponentiationProofsAlgorithmTest {

	@Nested
	@DisplayName("verifyCCRExponentiationProofs with")
	class VerifyCCRExponentiationProofs {

		private VerifyCCRExponentiationProofsContext context;
		private VerifyCCRExponentiationProofsInput input;
		private VerifyCCRExponentiationProofsAlgorithm algorithm;
		private VerifyEncryptedPCCExponentiationProofsAlgorithm verifyPCCAlgorithm;
		private VerifyEncryptedCKExponentiationProofsAlgorithm verifyCKAlgorithm;

		@BeforeEach
		void setUp() {
			final SetupComponentVerificationDataPayloadGenerator generator = new SetupComponentVerificationDataPayloadGenerator();
			final SetupComponentVerificationDataPayload setupPayload = generator.generate();

			context = getContext(setupPayload);
			input = getInput(setupPayload, context);

			verifyPCCAlgorithm = mock(VerifyEncryptedPCCExponentiationProofsAlgorithm.class);
			verifyCKAlgorithm = mock(VerifyEncryptedCKExponentiationProofsAlgorithm.class);

			final BigIntegerExponentiationOptimizer bigIntegerExponentiationOptimizer = new BigIntegerExponentiationOptimizer(
					BigIntegersOptimizations.BlockWidth.MICRO);
			algorithm = new VerifyCCRExponentiationProofsAlgorithm(BigIntegersOptimizations.BlockWidth.MICRO, bigIntegerExponentiationOptimizer,
					verifyPCCAlgorithm, verifyCKAlgorithm);

			when(verifyPCCAlgorithm.verifyEncryptedPCCExponentiationProofs(any(), any(), any())).thenReturn(true);
			when(verifyCKAlgorithm.verifyEncryptedCKExponentiationProofs(any(), any(), any())).thenReturn(true);
		}

		@Test
		@DisplayName("null parameters throw NullPointerException")
		void nullParams() {
			assertThrows(NullPointerException.class, () -> algorithm.verifyCCRExponentiationProofs(null, input, () -> {}));
			assertThrows(NullPointerException.class, () -> algorithm.verifyCCRExponentiationProofs(context, null, () -> {}));
			assertThrows(NullPointerException.class, () -> algorithm.verifyCCRExponentiationProofs(context, input, null));
		}

		@Test
		@DisplayName("different size verification card ids throws IllegalArgumentException")
		void differentSizeVerificationCardIdsThrows() {
			final ImmutableList<String> otherSizeVerificationCardIds = context.getVerificationCardIds().subList(0, 2);
			final VerifyCCRExponentiationProofsContext otherContext = new VerifyCCRExponentiationProofsContext.Builder()
					.setEncryptionGroup(context.getEncryptionGroup())
					.setElectionEventId(context.getElectionEventId())
					.setVerificationCardSetId(context.getVerificationCardSetId())
					.setVerificationCardIds(otherSizeVerificationCardIds)
					.setNumberOfVotingOptions(context.getNumberOfVotingOptions())
					.setMaximumNumberOfVotingOptions(context.getMaximumNumberOfVotingOptions()).build();

			assertThrows(IllegalArgumentException.class, () -> algorithm.verifyCCRExponentiationProofs(otherContext, input, () -> {}));
		}

		@Test
		@DisplayName("all proofs valid returns true")
		void allProofsValidReturnsTrue() {
			assertTrue(algorithm.verifyCCRExponentiationProofs(context, input, () -> {}));
		}

		@Test
		@DisplayName("invalid PCC proofs returns false")
		void invalidPCCProofsReturnsFalse() {
			when(verifyPCCAlgorithm.verifyEncryptedPCCExponentiationProofs(any(), any(), any())).thenReturn(false);

			assertFalse(algorithm.verifyCCRExponentiationProofs(context, input, () -> {}));
		}

		@Test
		@DisplayName("invalid CK proofs returns false")
		void invalidCKProofsReturnsFalse() {
			when(verifyCKAlgorithm.verifyEncryptedCKExponentiationProofs(any(), any(), any())).thenReturn(false);

			assertFalse(algorithm.verifyCCRExponentiationProofs(context, input, () -> {}));
		}

		private VerifyCCRExponentiationProofsContext getContext(final SetupComponentVerificationDataPayload payload) {
			final Random random = RandomFactory.createRandom();

			final GqGroup encryptionGroup = payload.getEncryptionGroup();
			final String electionEventId = payload.getElectionEventId();
			final String verificationCardSetId = payload.getVerificationCardSetId();

			final ImmutableList<SetupComponentVerificationData> setupData = payload.getSetupComponentVerificationData();
			final ImmutableList<String> verificationCardIds = setupData.stream()
					.map(SetupComponentVerificationData::verificationCardId).collect(ImmutableList.toImmutableList());

			final int numberOfVotingOptions = setupData.getFirst().encryptedHashedSquaredPartialChoiceReturnCodes().size();
			final int maximumNumberOfVotingOptions = random.genRandomInteger(MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS - numberOfVotingOptions)
					+ numberOfVotingOptions;

			return new VerifyCCRExponentiationProofsContext.Builder().setEncryptionGroup(encryptionGroup).setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId).setVerificationCardIds(verificationCardIds)
					.setNumberOfVotingOptions(numberOfVotingOptions).setMaximumNumberOfVotingOptions(maximumNumberOfVotingOptions).build();
		}

		@SuppressWarnings("java:S117")
		private VerifyCCRExponentiationProofsInput getInput(final SetupComponentVerificationDataPayload payload,
				final VerifyCCRExponentiationProofsContext context) {
			final int numberOfEligibleVoters = context.getVerificationCardIds().size();

			final GqGroup encryptionGroup = context.getEncryptionGroup();
			final ControlComponentCodeSharesPayloadGenerator ccGenerator = new ControlComponentCodeSharesPayloadGenerator(encryptionGroup);
			final ImmutableList<ControlComponentCodeSharesPayload> ccPayloads = ccGenerator.generate(payload.getElectionEventId(),
					payload.getVerificationCardSetId(), payload.getChunkId(), numberOfEligibleVoters, context.getNumberOfVotingOptions());

			final ImmutableList<SetupComponentVerificationData> setupData = payload.getSetupComponentVerificationData();

			return new VerifyCCRExponentiationProofsInput.Builder()
					.setEncryptedHashedPartialChoiceReturnCodes(
							setupData.stream().map(SetupComponentVerificationData::encryptedHashedSquaredPartialChoiceReturnCodes)
									.collect(toGroupVector()))
					.setEncryptedHashedConfirmationKeys(
							setupData.stream().map(SetupComponentVerificationData::encryptedHashedSquaredConfirmationKey)
									.collect(toGroupVector()))
					.setVoterChoiceReturnCodeGenerationPublicKeysVectors(
							ccPayloads.stream().map(ControlComponentCodeSharesPayload::getControlComponentCodeShares)
									.map(share -> share.stream().map(ControlComponentCodeShare::voterChoiceReturnCodeGenerationPublicKey)
											.collect(toGroupVector())).collect(toGroupVector()))
					.setVoterVoteCastReturnCodeGenerationPublicKeysVectors(
							ccPayloads.stream().map(ControlComponentCodeSharesPayload::getControlComponentCodeShares)
									.map(share -> share.stream().map(ControlComponentCodeShare::voterVoteCastReturnCodeGenerationPublicKey)
											.collect(toGroupVector())).collect(toGroupVector()))
					.setExponentiatedEncryptedHashedPartialChoiceReturnCodesVectors(
							ccPayloads.stream().map(ControlComponentCodeSharesPayload::getControlComponentCodeShares)
									.map(share -> share.stream().map(ControlComponentCodeShare::exponentiatedEncryptedPartialChoiceReturnCodes)
											.collect(toGroupVector())).collect(toGroupVector()))
					.setProofsOfCorrectPartialChoiceReturnCodesExponentiation(
							ccPayloads.stream().map(ControlComponentCodeSharesPayload::getControlComponentCodeShares)
									.map(share -> share.stream().map(ControlComponentCodeShare::encryptedPartialChoiceReturnCodeExponentiationProof)
											.collect(toGroupVector())).collect(toGroupVector()))
					.setExponentiatedEncryptedHashedConfirmationKeysVectors(
							ccPayloads.stream().map(ControlComponentCodeSharesPayload::getControlComponentCodeShares)
									.map(share -> share.stream().map(ControlComponentCodeShare::exponentiatedEncryptedConfirmationKey)
											.collect(toGroupVector())).collect(toGroupVector()))
					.setProofsOfCorrectConfirmationKeysExponentiation(
							ccPayloads.stream().map(ControlComponentCodeSharesPayload::getControlComponentCodeShares)
									.map(share -> share.stream().map(ControlComponentCodeShare::encryptedConfirmationKeyExponentiationProof)
											.collect(toGroupVector())).collect(toGroupVector()))
					.build();
		}
	}
}
