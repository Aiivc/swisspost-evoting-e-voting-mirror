/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BIRTH_YEAR;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import ch.post.it.evoting.cryptoprimitives.hashing.Argon2;
import ch.post.it.evoting.cryptoprimitives.hashing.Argon2Factory;
import ch.post.it.evoting.cryptoprimitives.hashing.Argon2Profile;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashFactory;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.domain.ElectionSetupUtils;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ContestType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ExtendedAuthenticationKeysDefinitionType;
import ch.post.it.evoting.securedatamanager.setup.service.CantonConfigConfigService;

@DisplayName("GetVoterAuthenticationDataAlgorithm")
class GetVoterAuthenticationDataAlgorithmTest {

	private static final Random random = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static final int numberOfEligibleVoters = random.genRandomInteger(2) + 1;
	private static final List<String> startVotingKeys = IntStream.range(0, numberOfEligibleVoters)
			.mapToObj(ignored -> ElectionSetupUtils.genStartVotingKey())
			.toList();
	private static final List<String> extendedAuthenticationFactors = IntStream.range(0, numberOfEligibleVoters)
			.mapToObj(i -> "1944")
			.toList();
	private static final int extendedAuthenticationFactorLength = 4;
	private static final GetVoterAuthenticationDataInput input = new GetVoterAuthenticationDataInput(startVotingKeys, extendedAuthenticationFactors,
			extendedAuthenticationFactorLength);
	private static final String electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
	private static final Hash hash = HashFactory.createHash();
	private static final Argon2 argon2 = Argon2Factory.createArgon2(Argon2Profile.TEST);
	private static final DeriveCredentialIdAlgorithm deriveCredentialIdAlgorithm = new DeriveCredentialIdAlgorithm(hash,
			BaseEncodingFactory.createBase16(),
			argon2);
	private static CantonConfigConfigService cantonConfigConfigService;
	private static GetVoterAuthenticationDataAlgorithm getVoterAuthenticationDataAlgorithm;

	@BeforeAll
	static void setUp() {
		cantonConfigConfigService = mock(CantonConfigConfigService.class);

		when(cantonConfigConfigService.load(electionEventId)).thenReturn(getConfiguration(BIRTH_YEAR));

		final DeriveBaseAuthenticationChallengeAlgorithm deriveBaseAuthenticationChallengeAlgorithm = new DeriveBaseAuthenticationChallengeAlgorithm(
				hash, argon2, BaseEncodingFactory.createBase64());
		getVoterAuthenticationDataAlgorithm = new GetVoterAuthenticationDataAlgorithm(deriveCredentialIdAlgorithm,
				deriveBaseAuthenticationChallengeAlgorithm);
	}

	@Test
	@DisplayName("calling getVoterAuthenticationData with null parameters throws a NullPointerException.")
	void getVoterAuthenticationDataWithNullParametersThrows() {
		assertThrows(NullPointerException.class, () -> getVoterAuthenticationDataAlgorithm.getVoterAuthenticationData(null, input));
		assertThrows(NullPointerException.class, () -> getVoterAuthenticationDataAlgorithm.getVoterAuthenticationData(electionEventId, null));
	}

	@Test
	@DisplayName("calling getVoterAuthenticationData with invalid election event id throws a FailedValidationException.")
	void getVoterAuthenticationDataWithInvalidParametersThrows() {
		assertThrows(FailedValidationException.class,
				() -> getVoterAuthenticationDataAlgorithm.getVoterAuthenticationData("not UUID", input));
	}

	@Test
	@DisplayName("calling getVoterAuthenticationData with correct parameters does not throw.")
	void getVoterAuthenticationData() {
		when(cantonConfigConfigService.load(electionEventId)).thenReturn(getConfiguration(BIRTH_YEAR));

		assertDoesNotThrow(() -> getVoterAuthenticationDataAlgorithm.getVoterAuthenticationData(electionEventId, input));
	}

	private static Configuration getConfiguration(final String keyName) {
		return new Configuration().withContest(
				new ContestType().withExtendedAuthenticationKeys(new ExtendedAuthenticationKeysDefinitionType().withKeyName(keyName)));
	}

	@Nested
	@DisplayName("a GetVoterAuthenticationDataInput built with")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class GetVoterAuthenticationDataInputTest {

		@Test
		@DisplayName("null parameters throws a NullPointerException.")
		void nullParametersThrowsANullPointer() {
			final int extendedAuthenticationFactorLength = 4;
			assertThrows(NullPointerException.class,
					() -> new GetVoterAuthenticationDataInput(null, extendedAuthenticationFactors, extendedAuthenticationFactorLength));
			assertThrows(NullPointerException.class,
					() -> new GetVoterAuthenticationDataInput(startVotingKeys, null, extendedAuthenticationFactorLength));
		}

		@Test
		@DisplayName("empty start voting keys throws an IllegalArgumentException.")
		void emptyStartVotingKeysThrowsIllegalArgument() {
			final List<String> emptyStartVotingKeys = List.of();

			assertThrows(IllegalArgumentException.class,
					() -> new GetVoterAuthenticationDataInput(emptyStartVotingKeys, extendedAuthenticationFactors,
							extendedAuthenticationFactorLength));
		}

		@Test
		@DisplayName("empty extended authentication factors throws an IllegalArgumentException.")
		void emptyExtendedAuthenticationFactorsThrowsIllegalArgument() {
			final List<String> emptyExtendedAuthenticationFactors = List.of();

			assertThrows(IllegalArgumentException.class,
					() -> new GetVoterAuthenticationDataInput(startVotingKeys, emptyExtendedAuthenticationFactors,
							extendedAuthenticationFactorLength));
		}

		@Test
		@DisplayName("invalid start voting keys throws a FailedValidationException.")
		void invalidStartVotingKeysThrowsFailedValidation() {
			final List<String> invalidStartVotingKeys = startVotingKeys.stream().map(ignored -> "not base 32").toList();

			assertThrows(FailedValidationException.class,
					() -> new GetVoterAuthenticationDataInput(invalidStartVotingKeys, extendedAuthenticationFactors,
							extendedAuthenticationFactorLength));
		}

		@Test
		@DisplayName("invalid extended authentication factors throws a FailedValidationException.")
		void invalidExtendedAuthenticationFactorsThrowsFailedValidation() {
			final List<String> notDigitExtendedAuthenticationFactors = extendedAuthenticationFactors.stream().map(ignored -> "notdigit").toList();
			final List<String> wrongSizeExtendedAuthenticationFactors = extendedAuthenticationFactors.stream().map(ignored -> "123").toList();

			assertThrows(FailedValidationException.class,
					() -> new GetVoterAuthenticationDataInput(startVotingKeys, notDigitExtendedAuthenticationFactors,
							extendedAuthenticationFactorLength));
			assertThrows(FailedValidationException.class,
					() -> new GetVoterAuthenticationDataInput(startVotingKeys, wrongSizeExtendedAuthenticationFactors,
							extendedAuthenticationFactorLength));
		}

		@Test
		@DisplayName("start voting keys and extended authentication factors of different size throws an IllegalArgumentException.")
		void differentSizeStartVotingKeysThrowsIllegalArgument() {
			final List<String> differentSizeStartVotingKeys = startVotingKeys.subList(1, startVotingKeys.size());

			assertThrows(IllegalArgumentException.class,
					() -> new GetVoterAuthenticationDataInput(differentSizeStartVotingKeys, extendedAuthenticationFactors,
							extendedAuthenticationFactorLength));
		}
	}

	@Nested
	@DisplayName("a GetVoterAuthenticationDataOutput built with")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class GetVoterAuthenticationDataOutputTest {

		private final GetVoterAuthenticationDataOutput output = getVoterAuthenticationDataAlgorithm.getVoterAuthenticationData(electionEventId,
				input);
		private final List<String> derivedVoterIdentifiers = output.derivedVoterIdentifiers();
		private final List<String> baseAuthenticationChallenges = output.baseAuthenticationChallenges();

		@Test
		@DisplayName("null parameters throws a NullPointerException.")
		void nullParameterThrowsANullPointer() {
			assertAll(
					() -> assertThrows(NullPointerException.class, () -> new GetVoterAuthenticationDataOutput(null, baseAuthenticationChallenges)),
					() -> assertThrows(NullPointerException.class, () -> new GetVoterAuthenticationDataOutput(derivedVoterIdentifiers, null))
			);
		}

		@Test
		@DisplayName("empty derived voter identifiers throws an IllegalArgumentException.")
		void emptyDerivedVoterIdentifiersThrowsIllegalArgument() {
			final List<String> emptyDerivedVoterIdentifiers = List.of();

			assertThrows(IllegalArgumentException.class,
					() -> new GetVoterAuthenticationDataOutput(emptyDerivedVoterIdentifiers, baseAuthenticationChallenges));
		}

		@Test
		@DisplayName("empty base authentication challenges throws an IllegalArgumentException.")
		void emptyBaseAuthenticationChallengesThrowsIllegalArgument() {
			final List<String> emptyBaseAuthenticationChallenges = List.of();

			assertThrows(IllegalArgumentException.class,
					() -> new GetVoterAuthenticationDataOutput(derivedVoterIdentifiers, emptyBaseAuthenticationChallenges));
		}

		@Test
		@DisplayName("invalid derived voter identifiers throws a FailedValidationException.")
		void invalidDerivedVoterIdentifiersThrowsIllegalArgument() {
			final List<String> invalidDerivedVoterIdentifiers = derivedVoterIdentifiers.stream().map(ignored -> "not valid UUID").toList();

			assertThrows(FailedValidationException.class,
					() -> new GetVoterAuthenticationDataOutput(invalidDerivedVoterIdentifiers, baseAuthenticationChallenges));
		}

		@Test
		@DisplayName("invalid base authentication challenges throws an FailedValidationException.")
		void invalidBaseAuthenticationChallengesThrowsIllegalArgument() {
			final List<String> invalidBaseAuthenticationChallenges = baseAuthenticationChallenges.stream().map(ignored -> "not valid Base64")
					.toList();

			assertThrows(FailedValidationException.class,
					() -> new GetVoterAuthenticationDataOutput(derivedVoterIdentifiers, invalidBaseAuthenticationChallenges));
		}

		@Test
		@DisplayName("derived voter identifiers and base authentication challenges of different size throws an IllegalArgumentException.")
		void differentSizeBaseAuthenticationChallengesThrowsIllegalArgument() {
			final List<String> differentSizeBaseAuthenticationChallenges = baseAuthenticationChallenges.subList(1,
					baseAuthenticationChallenges.size());

			assertThrows(IllegalArgumentException.class,
					() -> new GetVoterAuthenticationDataOutput(derivedVoterIdentifiers, differentSizeBaseAuthenticationChallenges));
		}
	}
}
