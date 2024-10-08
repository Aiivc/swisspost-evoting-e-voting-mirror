/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.disputeresolver.protocol;

import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.election.ControlComponentPublicKeys;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.SetupComponentPublicKeys;
import ch.post.it.evoting.evotinglibraries.domain.election.generators.PrimesMappingTableGenerator;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.SetupComponentPublicKeysPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("SendVoteAgreementContext with")
class SendVoteAgreementContextTest {

	private static GqGroup encryptionGroup;
	private static String electionEventId;
	private static String verificationCardSetId;
	private static String verificationCardId;
	private static PrimesMappingTable primesMappingTable;
	private static ElGamalMultiRecipientPublicKey electionPublicKey;
	private static ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey;
	private static GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccrChoiceReturnCodesEncryptionKeys;

	private SetupComponentPublicKeysPayloadGenerator setupComponentPublicKeysPayloadGenerator;
	private SendVoteAgreementContext.Builder contextBuilder;

	@BeforeEach
	void setup() {
		final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		final Random random = RandomFactory.createRandom();

		electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
		verificationCardSetId = random.genRandomString(ID_LENGTH, base16Alphabet);
		verificationCardId = random.genRandomString(ID_LENGTH, base16Alphabet);

		final PrimesMappingTableGenerator primesMappingTableGenerator = new PrimesMappingTableGenerator();
		primesMappingTable = primesMappingTableGenerator.generate(2);
		encryptionGroup = primesMappingTable.getEncryptionGroup();

		final int maximumNumberOfSelections = random.genRandomInteger(MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS) + 1;
		final int maximumNumberOfWriteInsPlusOne = random.genRandomInteger(MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS) + 1;

		setupComponentPublicKeysPayloadGenerator = new SetupComponentPublicKeysPayloadGenerator(encryptionGroup);
		final SetupComponentPublicKeys setupComponentPublicKeys = setupComponentPublicKeysPayloadGenerator.generate(maximumNumberOfSelections,
				maximumNumberOfWriteInsPlusOne).getSetupComponentPublicKeys();
		electionPublicKey = setupComponentPublicKeys.electionPublicKey();
		choiceReturnCodesEncryptionPublicKey = setupComponentPublicKeys.choiceReturnCodesEncryptionPublicKey();
		ccrChoiceReturnCodesEncryptionKeys = setupComponentPublicKeys.combinedControlComponentPublicKeys().stream()
				.map(ControlComponentPublicKeys::ccrjChoiceReturnCodesEncryptionPublicKey)
				.collect(GroupVector.toGroupVector());

		contextBuilder = new SendVoteAgreementContext.Builder()
				.setEncryptionGroup(encryptionGroup)
				.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setVerificationCardId(verificationCardId)
				.setPrimesMappingTable(primesMappingTable)
				.setElectionPublicKey(electionPublicKey)
				.setChoiceReturnCodesEncryptionPublicKey(choiceReturnCodesEncryptionPublicKey)
				.setCcrChoiceReturnCodesEncryptionKeys(ccrChoiceReturnCodesEncryptionKeys);
	}

	@Test
	@DisplayName("valid arguments does not throw.")
	void validArgumentsDoesNotThrow() {
		assertDoesNotThrow(() -> contextBuilder.build());
	}

	private static Stream<Arguments> nullArgumentsProvider() {
		return Stream.of(
				Arguments.of(null, electionEventId, verificationCardSetId, verificationCardId, primesMappingTable, electionPublicKey,
						choiceReturnCodesEncryptionPublicKey, ccrChoiceReturnCodesEncryptionKeys),
				Arguments.of(encryptionGroup, null, verificationCardSetId, verificationCardId, primesMappingTable, electionPublicKey,
						choiceReturnCodesEncryptionPublicKey, ccrChoiceReturnCodesEncryptionKeys),
				Arguments.of(encryptionGroup, electionEventId, null, verificationCardId, primesMappingTable, electionPublicKey,
						choiceReturnCodesEncryptionPublicKey, ccrChoiceReturnCodesEncryptionKeys),
				Arguments.of(encryptionGroup, electionEventId, verificationCardSetId, null, primesMappingTable, electionPublicKey,
						choiceReturnCodesEncryptionPublicKey, ccrChoiceReturnCodesEncryptionKeys),
				Arguments.of(encryptionGroup, electionEventId, verificationCardSetId, verificationCardId, null, electionPublicKey,
						choiceReturnCodesEncryptionPublicKey, ccrChoiceReturnCodesEncryptionKeys),
				Arguments.of(encryptionGroup, electionEventId, verificationCardSetId, verificationCardId, primesMappingTable, null,
						choiceReturnCodesEncryptionPublicKey, ccrChoiceReturnCodesEncryptionKeys),
				Arguments.of(encryptionGroup, electionEventId, verificationCardSetId, verificationCardId, primesMappingTable, electionPublicKey,
						null, ccrChoiceReturnCodesEncryptionKeys),
				Arguments.of(encryptionGroup, electionEventId, verificationCardSetId, verificationCardId, primesMappingTable, electionPublicKey,
						choiceReturnCodesEncryptionPublicKey, null)
		);
	}

	@ParameterizedTest
	@MethodSource("nullArgumentsProvider")
	@DisplayName("null arguments throws a NullPointerException.")
	void nullArgumentsThrowsNullPointerException(final GqGroup encryptionGroup, final String electionEventId, final String verificationCardSetId,
			final String verificationCardId, final PrimesMappingTable primesMappingTable, final ElGamalMultiRecipientPublicKey electionPublicKey,
			final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey,
			final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccrChoiceReturnCodesEncryptionKeys) {

		final SendVoteAgreementContext.Builder contextBuilderWithNull = new SendVoteAgreementContext.Builder()
				.setEncryptionGroup(encryptionGroup)
				.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setVerificationCardId(verificationCardId)
				.setPrimesMappingTable(primesMappingTable)
				.setElectionPublicKey(electionPublicKey)
				.setChoiceReturnCodesEncryptionPublicKey(choiceReturnCodesEncryptionPublicKey)
				.setCcrChoiceReturnCodesEncryptionKeys(ccrChoiceReturnCodesEncryptionKeys);

		assertThrows(NullPointerException.class, contextBuilderWithNull::build);
	}

	private static Stream<Arguments> invalidIdProvider() {
		return Stream.of(
				Arguments.of("invalidElectionEventId", verificationCardSetId, verificationCardId, "invalidElectionEventId"),
				Arguments.of(electionEventId, "invalidVerificationCardSetId", verificationCardId, "invalidVerificationCardSetId"),
				Arguments.of(electionEventId, verificationCardSetId, "invalidVerificationCardId", "invalidVerificationCardId")
		);
	}

	@ParameterizedTest
	@MethodSource("invalidIdProvider")
	@DisplayName("an invalid id throws a FailedValidationException.")
	void invalidIdThrowsFailedValidationException(final String electionEventId, final String verificationCardSetId, final String verificationCardId,
			final String invalidId) {
		final SendVoteAgreementContext.Builder contextBuilderWithInvalidId = contextBuilder.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setVerificationCardId(verificationCardId);

		final FailedValidationException exception = assertThrows(FailedValidationException.class, contextBuilderWithInvalidId::build);

		final String expectedMessage =
				String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
						invalidId);
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("different groups throws an IllegalArgumentException.")
	void differentGroupsThrowsIllegalArgumentException() {
		final GqGroup otherEncryptionGroup = GroupTestData.getDifferentGqGroup(encryptionGroup);
		final SendVoteAgreementContext.Builder builder = contextBuilder.setEncryptionGroup(otherEncryptionGroup);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expectedMessage = "All inputs must have the same group.";
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("too big electionPublicKey throws an IllegalArgumentException.")
	void tooBigElectionPublicKeyThrowsIllegalArgumentException() {
		final ElGamalMultiRecipientPublicKey tooBigElectionPublicKey = setupComponentPublicKeysPayloadGenerator.generate(1,
						MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 2).getSetupComponentPublicKeys()
				.electionPublicKey();
		final SendVoteAgreementContext.Builder builder = contextBuilder.setElectionPublicKey(tooBigElectionPublicKey);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expectedMessage = String.format(
				"The size of the election public key must be smaller or equal to the maximum supported number of write-ins + 1. [delta_max: %s, delta_sup: %s]",
				tooBigElectionPublicKey.size(), MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1);
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("too big choiceReturnCodesEncryptionPublicKey throws an IllegalArgumentException.")
	void tooBigChoiceReturnCodesEncryptionPublicKeyThrowsIllegalArgumentException() {
		final ElGamalMultiRecipientPublicKey tooBigChoiceReturnCodesEncryptionPublicKey = setupComponentPublicKeysPayloadGenerator.generate(
						MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS + 1, 1).getSetupComponentPublicKeys()
				.choiceReturnCodesEncryptionPublicKey();
		final SendVoteAgreementContext.Builder builder = contextBuilder.setChoiceReturnCodesEncryptionPublicKey(
				tooBigChoiceReturnCodesEncryptionPublicKey);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expectedMessage = String.format(
				"The size of the CCR encryption public key must be smaller or equal to the maximum supported number of selections. [psi_max: %s, psi_sup: %s]",
				tooBigChoiceReturnCodesEncryptionPublicKey.size(), MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS);
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("too few ccrChoiceReturnCodesEncryptionKeys throws an IllegalArgumentException.")
	void tooFewCcrChoiceReturnCodesEncryptionKeysThrowsIllegalArgumentException() {
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> tooFewCcrChoiceReturnCodesEncryptionKeys = GroupVector.of(
				ccrChoiceReturnCodesEncryptionKeys.get(0),
				ccrChoiceReturnCodesEncryptionKeys.get(1)
		);
		final SendVoteAgreementContext.Builder builder = contextBuilder.setCcrChoiceReturnCodesEncryptionKeys(
				tooFewCcrChoiceReturnCodesEncryptionKeys);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expectedMessage = "There must be as many CCR's Choice Return Codes encryption keys as node ids.";
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("too many ccrChoiceReturnCodesEncryptionKeys throws an IllegalArgumentException.")
	void tooManyCcrChoiceReturnCodesEncryptionKeysThrowsIllegalArgumentException() {
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> tooManyCcrChoiceReturnCodesEncryptionKeys = GroupVector.of(
				ccrChoiceReturnCodesEncryptionKeys.get(0),
				ccrChoiceReturnCodesEncryptionKeys.get(1),
				ccrChoiceReturnCodesEncryptionKeys.get(2),
				ccrChoiceReturnCodesEncryptionKeys.get(3),
				ccrChoiceReturnCodesEncryptionKeys.get(3)
		);
		final SendVoteAgreementContext.Builder builder = contextBuilder.setCcrChoiceReturnCodesEncryptionKeys(
				tooManyCcrChoiceReturnCodesEncryptionKeys);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);

		final String expectedMessage = "There must be as many CCR's Choice Return Codes encryption keys as node ids.";
		assertEquals(expectedMessage, exception.getMessage());
	}
}
