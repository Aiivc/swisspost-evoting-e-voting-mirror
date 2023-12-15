/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.OMEGA;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPrivateKey;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("GenCMTableContest built with")
class GenCMTableContextTest extends TestGroupSetup {

	private static final Random random = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static final SecureRandom secureRandom = new SecureRandom();

	private static String electionEventId;
	private static String verificationCardSetId;
	private static List<String> correctnessInformation;
	private static ElGamalMultiRecipientPrivateKey setupSecretKey;

	@BeforeEach
	void setUp() {
		initializeParameters();
	}

	@ParameterizedTest
	@MethodSource("provideNullInputsForGenCMTableContext")
	@DisplayName("any null parameter throws NullPointerException")
	void anyNullParamThrows(final GqGroup encryptionGroup, final String electionEventId, final String verificationCardSetId,
			final ElGamalMultiRecipientPrivateKey setupSecretKey, final List<String> correctnessInformation) {

		final GenCMTableContext.Builder builder = new GenCMTableContext.Builder()
				.setEncryptionGroup(encryptionGroup)
				.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setSetupSecretKey(setupSecretKey)
				.setCorrectnessInformation(correctnessInformation);

		assertThrows(NullPointerException.class, builder::build);
	}

	@ParameterizedTest
	@MethodSource("provideInvalidUUIDInputsForGenCMTableContext")
	@DisplayName("with invalid UUID throws FailedValidationException")
	void invalidUUIDThrows(final GqGroup encryptionGroup, final String electionEventId, final String verificationCardSetId,
			final ElGamalMultiRecipientPrivateKey setupSecretKey, final List<String> correctnessInformation) {

		final GenCMTableContext.Builder builder = new GenCMTableContext.Builder()
				.setEncryptionGroup(encryptionGroup)
				.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setSetupSecretKey(setupSecretKey)
				.setCorrectnessInformation(correctnessInformation);

		assertThrows(FailedValidationException.class, builder::build);
	}

	@Test
	@DisplayName("correctness information containing null throws NullPointerException")
	void correctnessInformationWithNullThrows() {
		final List<String> mutableCorrectnessInformation = new ArrayList<>(correctnessInformation);
		mutableCorrectnessInformation.set(0, null);

		final GenCMTableContext.Builder builder = new GenCMTableContext.Builder()
				.setEncryptionGroup(gqGroup)
				.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setSetupSecretKey(setupSecretKey)
				.setCorrectnessInformation(mutableCorrectnessInformation);

		assertThrows(NullPointerException.class, builder::build);
	}

	@Test
	@DisplayName("incorrect group throws IllegalArgumentException")
	void incorrectGroupThrows() {
		final GenCMTableContext.Builder builder = new GenCMTableContext.Builder()
				.setEncryptionGroup(otherGqGroup)
				.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setSetupSecretKey(setupSecretKey)
				.setCorrectnessInformation(correctnessInformation);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);
		assertEquals("The setup secret key must have the same group order than the encryption group.", exception.getMessage());
	}

	@Test
	@DisplayName("invalid setup secret key size throws IllegalArgumentException")
	void invalidSetupSecretKeySizeThrows() {
		final ElGamalMultiRecipientPrivateKey invalidSetupSecretKey = new ElGamalMultiRecipientPrivateKey(IntStream.range(0, OMEGA + 1)
				.mapToObj(i -> zqGroupGenerator.genRandomZqElementMember())
				.collect(GroupVector.toGroupVector()));
		final GenCMTableContext.Builder builder = new GenCMTableContext.Builder()
				.setEncryptionGroup(gqGroup)
				.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setSetupSecretKey(invalidSetupSecretKey)
				.setCorrectnessInformation(correctnessInformation);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);
		assertEquals("The setup secret key must have at most omega elements.", exception.getMessage());
	}

	@Test
	@DisplayName("correctness information not in range throws IllegalArgumentException")
	void notInRangeCorrectnessInformationThrows() {
		// Too few.
		final GenCMTableContext.Builder tooFewBuilder = new GenCMTableContext.Builder()
				.setEncryptionGroup(gqGroup)
				.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setSetupSecretKey(setupSecretKey)
				.setCorrectnessInformation(List.of());

		final IllegalArgumentException tooFewException = assertThrows(IllegalArgumentException.class, tooFewBuilder::build);
		assertEquals(String.format("The correctness information must be in range [1, %s]", OMEGA),
				Throwables.getRootCause(tooFewException).getMessage());

		// Too many.
		final List<String> tooManyCorrectnessInformation = IntStream.range(0, OMEGA + 1)
				.mapToObj(i -> random.genRandomString(ID_LENGTH, base16Alphabet))
				.toList();
		final GenCMTableContext.Builder tooManyBuilder = new GenCMTableContext.Builder()
				.setEncryptionGroup(gqGroup)
				.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setSetupSecretKey(setupSecretKey)
				.setCorrectnessInformation(tooManyCorrectnessInformation);

		final IllegalArgumentException tooManyException = assertThrows(IllegalArgumentException.class, tooManyBuilder::build);
		assertEquals(String.format("The correctness information must be in range [1, %s]", OMEGA),
				Throwables.getRootCause(tooManyException).getMessage());
	}

	@Test
	@DisplayName("valid parameters does not throw")
	void validParamsDoesNotThrow() {
		final GenCMTableContext genCMTableContext = assertDoesNotThrow(() -> new GenCMTableContext.Builder()
				.setEncryptionGroup(gqGroup)
				.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setSetupSecretKey(setupSecretKey)
				.setCorrectnessInformation(correctnessInformation)
				.build());

		assertEquals(gqGroup, genCMTableContext.getEncryptionGroup());
		assertEquals(electionEventId, genCMTableContext.getElectionEventId());
		assertEquals(verificationCardSetId, genCMTableContext.getVerificationCardSetId());
		assertEquals(setupSecretKey, genCMTableContext.getSetupSecretKey());
	}

	private static void initializeParameters() {
		electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
		verificationCardSetId = random.genRandomString(ID_LENGTH, base16Alphabet);
		setupSecretKey = new ElGamalMultiRecipientPrivateKey(IntStream.range(0, OMEGA)
				.mapToObj(i -> zqGroupGenerator.genRandomZqElementMember())
				.collect(GroupVector.toGroupVector()));

		final int n = secureRandom.nextInt(1, 5);
		correctnessInformation = IntStream.range(0, n)
				.mapToObj(i -> random.genRandomString(ID_LENGTH, base16Alphabet))
				.toList();
	}

	private static Stream<Arguments> provideNullInputsForGenCMTableContext() {
		initializeParameters();

		return Stream.of(
				Arguments.of(null, electionEventId, verificationCardSetId, setupSecretKey, correctnessInformation),
				Arguments.of(gqGroup, null, verificationCardSetId, setupSecretKey, correctnessInformation),
				Arguments.of(gqGroup, electionEventId, null, setupSecretKey, correctnessInformation),
				Arguments.of(gqGroup, electionEventId, verificationCardSetId, null, correctnessInformation),
				Arguments.of(gqGroup, electionEventId, verificationCardSetId, setupSecretKey, null)
		);
	}

	private static Stream<Arguments> provideInvalidUUIDInputsForGenCMTableContext() {
		initializeParameters();

		return Stream.of(
				Arguments.of(gqGroup, "invalidUUID", verificationCardSetId, setupSecretKey, correctnessInformation),
				Arguments.of(gqGroup, electionEventId, "invalidUUID", setupSecretKey, correctnessInformation)
		);
	}

}
