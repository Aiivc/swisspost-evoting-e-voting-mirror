/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.processor.voting;

import static ch.post.it.evoting.cryptoprimitives.internal.utils.ByteArrays.cutToBitLength;
import static ch.post.it.evoting.cryptoprimitives.utils.Conversions.integerToByteArray;
import static ch.post.it.evoting.cryptoprimitives.utils.Conversions.stringToByteArray;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static ch.post.it.evoting.votingserver.common.Constants.TWO_POW_256;
import static com.google.common.primitives.Bytes.concat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.hashing.Argon2;
import ch.post.it.evoting.cryptoprimitives.hashing.Argon2Factory;
import ch.post.it.evoting.cryptoprimitives.hashing.Argon2Profile;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashFactory;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.Base64;
import ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.domain.configuration.SetupComponentVoterAuthenticationData;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.votingserver.processor.ElectionEventEntity;
import ch.post.it.evoting.votingserver.processor.ElectionEventRepository;
import ch.post.it.evoting.votingserver.processor.ElectionEventService;
import ch.post.it.evoting.votingserver.processor.VerificationCardEntity;
import ch.post.it.evoting.votingserver.processor.VerificationCardRepository;
import ch.post.it.evoting.votingserver.processor.VerificationCardService;
import ch.post.it.evoting.votingserver.processor.VerificationCardSetEntity;
import ch.post.it.evoting.votingserver.processor.VerificationCardSetRepository;
import ch.post.it.evoting.votingserver.processor.VerificationCardSetService;
import ch.post.it.evoting.votingserver.processor.VerificationCardStateEntity;
import ch.post.it.evoting.votingserver.processor.VerificationCardStateRepository;
import ch.post.it.evoting.votingserver.processor.VerificationCardStateService;
import ch.post.it.evoting.votingserver.processor.configuration.setupvoting.VoterAuthenticationDataService;

@DisplayName("VerifyAuthenticationChallengeService calling")
class VerifyAuthenticationChallengeServiceTest {

	private static final Random RANDOM = RandomFactory.createRandom();
	private static Hash hash;
	private static Argon2 argon2;
	private static Base64 base64;
	private static VerifyAuthenticationChallengeService verifyAuthenticationChallengeService;
	private static VerificationCardRepository verificationCardRepository;
	private static VerificationCardStateRepository verificationCardStateRepository;
	private String electionEventId;
	private AuthenticationStep authenticationStep;
	private AuthenticationChallenge authenticationChallenge;

	@BeforeAll
	static void setupAll() {
		verificationCardRepository = mock(VerificationCardRepository.class);
		verificationCardStateRepository = mock(VerificationCardStateRepository.class);
		final VerificationCardStateService verificationCardStateService = new VerificationCardStateService(verificationCardStateRepository);
		final VerificationCardService verificationCardService = new VerificationCardService(verificationCardRepository, verificationCardStateService,
				5);

		final ObjectMapper objectMapper = DomainObjectMapper.getNewInstance();
		final ElectionEventRepository electionEventRepository = mock(ElectionEventRepository.class);
		final ElectionEventService electionEventService = new ElectionEventService(electionEventRepository);
		final VerificationCardSetRepository verificationCardSetRepository = mock(VerificationCardSetRepository.class);
		final VerificationCardSetService verificationCardSetService = new VerificationCardSetService(objectMapper, electionEventService,
				verificationCardSetRepository);
		final VoterAuthenticationDataService voterAuthenticationDataService = new VoterAuthenticationDataService(verificationCardService,
				verificationCardSetService);
		hash = HashFactory.createHash();
		argon2 = Argon2Factory.createArgon2(Argon2Profile.TEST);
		base64 = BaseEncodingFactory.createBase64();
		final VerifyAuthenticationChallengeAlgorithm verifyAuthenticationChallengeAlgorithm = new VerifyAuthenticationChallengeAlgorithm(hash, argon2,
				base64, verificationCardService);
		verifyAuthenticationChallengeService = new VerifyAuthenticationChallengeService(verificationCardService, voterAuthenticationDataService,
				verifyAuthenticationChallengeAlgorithm);
	}

	@BeforeEach
	void setup() {
		Mockito.reset(verificationCardRepository, verificationCardStateRepository);
		electionEventId = RANDOM.genRandomBase16String(ID_LENGTH);
		authenticationStep = Arrays.stream(AuthenticationStep.values()).findAny().orElseThrow();
		final String baseAuthenticationChallenge = RANDOM.genRandomBase64String(44);
		authenticationChallenge = getAuthenticationChallenge(electionEventId, authenticationStep, baseAuthenticationChallenge);

		final VerificationCardEntity verificationCardEntity = genVerificationCardEntity(baseAuthenticationChallenge);
		when(verificationCardRepository.findByCredentialId(authenticationChallenge.derivedVoterIdentifier())).thenReturn(
				Optional.of(verificationCardEntity));
		when(verificationCardStateRepository.findById(verificationCardEntity.getVerificationCardId())).thenReturn(
				Optional.of(verificationCardEntity.getVerificationCardStateEntity()));
	}

	@Test
	@DisplayName("verifyAuthenticationChallenge with null arguments throws a NullPointerException")
	void verifyAuthenticationChallengeWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class,
				() -> verifyAuthenticationChallengeService.verifyAuthenticationChallenge(null, authenticationStep, authenticationChallenge));
		assertThrows(NullPointerException.class,
				() -> verifyAuthenticationChallengeService.verifyAuthenticationChallenge(electionEventId, null, authenticationChallenge));
		assertThrows(NullPointerException.class,
				() -> verifyAuthenticationChallengeService.verifyAuthenticationChallenge(electionEventId, authenticationStep, null));
	}

	@Test
	@DisplayName("verifyAuthenticationChallenge with non UUID electionEventId throws a FailedValidationException")
	void verifyAuthenticationChallengeWithInvalidElectionEventIdThrows() {
		assertThrows(FailedValidationException.class,
				() -> verifyAuthenticationChallengeService.verifyAuthenticationChallenge("invalidId", authenticationStep, authenticationChallenge));
	}

	@Test
	@DisplayName("verifyAuthenticationChallenge with valid authentication challenge does not throw")
	void verifyAuthenticationChallengeWithValidAuthenticationChallengeDoesNotThrow() {
		assertDoesNotThrow(() -> verifyAuthenticationChallengeService.verifyAuthenticationChallenge(electionEventId, authenticationStep,
				authenticationChallenge));
	}

	@Test
	@DisplayName("verifyAuthenticationChallenge with invalid authentication challenge throws a VerifyAuthenticationChallengeException")
	void verifyAuthenticationChallengeWithInvalidAuthenticationChallengeThrows() {
		final BigInteger differentAuthenticationNonce = RANDOM.genRandomInteger(TWO_POW_256);
		final AuthenticationChallenge badAuthenticationChallenge = new AuthenticationChallenge(authenticationChallenge.derivedVoterIdentifier(),
				authenticationChallenge.derivedAuthenticationChallenge(), differentAuthenticationNonce);
		final VerifyAuthenticationChallengeException exception = assertThrows(VerifyAuthenticationChallengeException.class,
				() -> verifyAuthenticationChallengeService.verifyAuthenticationChallenge(electionEventId, authenticationStep,
						badAuthenticationChallenge));
		assertEquals(VerifyAuthenticationChallengeOutput.VerifyAuthenticationChallengeStatus.EXTENDED_FACTOR_INVALID, exception.getErrorStatus());
		assertEquals(4, exception.getRemainingAttempts().orElseThrow());
	}

	private VerificationCardEntity genVerificationCardEntity(final String baseAuthenticationChallenge) {
		final String verificationCardId = RANDOM.genRandomBase16String(ID_LENGTH);
		final String verificationCardSetId = RANDOM.genRandomBase16String(ID_LENGTH);
		final String votingCardSetId = RANDOM.genRandomBase16String(ID_LENGTH);
		final String ballotBoxId = RANDOM.genRandomBase16String(ID_LENGTH);
		final String ballotId = RANDOM.genRandomBase16String(ID_LENGTH);
		final String credentialId = authenticationChallenge.derivedVoterIdentifier();
		final String votingCardId = RANDOM.genRandomBase16String(ID_LENGTH);
		final GqGroup encryptionGroup = GroupTestData.getLargeGqGroup();
		final ElectionEventEntity electionEventEntity = new ElectionEventEntity(electionEventId, encryptionGroup);
		final LocalDateTime ballotBoxStartTime = LocalDateTime.now().minusDays(1);
		final LocalDateTime ballotBoxFinishTime = LocalDateTime.now().plusDays(1);
		final GroupVector<PrimeGqElement, GqGroup> listOfWriteInOptions = PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers(
				encryptionGroup, 1);
		final ObjectMapper objectMapper = DomainObjectMapper.getNewInstance();
		final byte[] listOfWriteInOptionsBytes;
		try {
			listOfWriteInOptionsBytes = objectMapper.writeValueAsBytes(listOfWriteInOptions);
		} catch (final JsonProcessingException e) {
			throw new RuntimeException(e);
		}

		final GroupVector<PrimeGqElement, GqGroup> smallPrimeGroupMembers = PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers(
				encryptionGroup, 2);
		final PrimesMappingTable primesMappingTable = PrimesMappingTable.from(
				List.of(new PrimesMappingTableEntry("actualVotingOption", smallPrimeGroupMembers.get(0), "semantic",
								"correctnessInformation"),
						new PrimesMappingTableEntry("actualVotingOption2", smallPrimeGroupMembers.get(1), "semantic2",
								"correctnessInformation2")
				));

		final List<String> ciSelections = List.of(primesMappingTable.getCiVotingOptions().get(0));

		final VerificationCardSetEntity verificationCardSetEntity = new VerificationCardSetEntity(verificationCardSetId, electionEventEntity,
				ballotBoxId, 900, primesMappingTable, ciSelections, listOfWriteInOptionsBytes, ballotBoxStartTime,
				ballotBoxFinishTime, true);
		final SetupComponentVoterAuthenticationData voterAuthenticationData = new SetupComponentVoterAuthenticationData(electionEventId,
				verificationCardSetId, votingCardSetId, ballotBoxId, ballotId, verificationCardId, votingCardId, credentialId,
				baseAuthenticationChallenge);
		final VerificationCardStateEntity verificationCardStateEntity = new VerificationCardStateEntity(verificationCardId);
		return new VerificationCardEntity(verificationCardId, verificationCardSetEntity, credentialId,
				votingCardId, voterAuthenticationData, verificationCardStateEntity);
	}

	private AuthenticationChallenge getAuthenticationChallenge(final String electionEventId, final AuthenticationStep authenticationStep,
			final String baseAuthenticationChallenge) {
		final String derivedVoterIdentifier = RANDOM.genRandomBase16String(ID_LENGTH);
		final BigInteger authenticationNonce = RANDOM.genRandomInteger(TWO_POW_256);
		final byte[] salt = cutToBitLength(
				hash.recursiveHash(HashableString.from(electionEventId), HashableString.from(derivedVoterIdentifier), HashableString.from("dAuth"),
						HashableString.from(authenticationStep.getName()), HashableBigInteger.from(authenticationNonce)), 128);
		final BigInteger timeStep = BigInteger.valueOf(getTimeStep());
		final byte[] authenticationBytes = argon2.getArgon2id(concat(stringToByteArray(baseAuthenticationChallenge), integerToByteArray(timeStep)),
				salt);
		final String derivedAuthenticationChallenge = base64.base64Encode(authenticationBytes);

		return new AuthenticationChallenge(derivedVoterIdentifier, derivedAuthenticationChallenge, authenticationNonce);
	}

	private long getTimeStep() {
		return Instant.now().getEpochSecond() / 30;
	}
}
