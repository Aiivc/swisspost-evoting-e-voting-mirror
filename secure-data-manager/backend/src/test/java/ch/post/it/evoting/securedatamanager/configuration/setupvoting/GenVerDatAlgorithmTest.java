/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.math.GqElement.GqElementFactory;
import static java.util.Arrays.asList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigInteger;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.securedatamanager.VotingCardSetServiceTestBase;
import ch.post.it.evoting.securedatamanager.commons.VerificationCardSet;

import uk.org.webcompere.systemstubs.environment.EnvironmentVariables;
import uk.org.webcompere.systemstubs.jupiter.SystemStub;
import uk.org.webcompere.systemstubs.jupiter.SystemStubsExtension;

@DisplayName("GenVerDatAlgorithm")
@ExtendWith({ MockitoExtension.class, SystemStubsExtension.class })
class GenVerDatAlgorithmTest extends VotingCardSetServiceTestBase {

	private static final List<String> actualVotingOptions = List.of("actualVotingOption1", "actualVotingOption2", "actualVotingOption3");

	@SystemStub
	private static EnvironmentVariables environmentVariables;

	private final Random random = RandomFactory.createRandom();

	@InjectMocks
	private GenVerDatAlgorithm genVerDatAlgorithm;

	@BeforeAll
	static void setUpAll() {
		environmentVariables.set("SECURITY_LEVEL", "TESTING_ONLY");
	}

	@Test
	@DisplayName("correctly orders allow list")
	void orderAllowList() {
		final List<String> allowList = asList("fm9i32f", "9sdfjl==", "as2sdf", "77sdfk");

		genVerDatAlgorithm.order(allowList);

		final List<String> expectedOrder = asList("77sdfk", "9sdfjl==", "as2sdf", "fm9i32f");
		assertEquals(expectedOrder, allowList);
	}

	@Test
	@DisplayName("calling genVerDat with non prime encoded voting option throws IllegalArgumentException")
	void nonPrimeEncodedVotingOptionThrows() {
		final BigInteger p = BigInteger.valueOf(59L);
		final BigInteger q = BigInteger.valueOf(29L);
		final BigInteger g = BigInteger.valueOf(3L);
		final GqGroup gqGroup = new GqGroup(p, q, g);

		final GqElement five = GqElementFactory.fromValue(BigInteger.valueOf(5), gqGroup);
		final GqElement seven = GqElementFactory.fromValue(BigInteger.valueOf(7), gqGroup);
		final GqElement twelve = GqElementFactory.fromValue(BigInteger.valueOf(12), gqGroup);
		final GroupVector<GqElement, GqGroup> encodedVotingOptions = GroupVector.of(five, seven, twelve);

		final String adminBoardId = random.genRandomBase16String(32).toLowerCase();
		final String ballotBoxId = random.genRandomBase16String(32).toLowerCase();
		final String electionEventId = random.genRandomBase16String(32).toLowerCase();
		final String verificationCardSetId = random.genRandomBase16String(32).toLowerCase();
		final String votingCardSetId = random.genRandomBase16String(32).toLowerCase();
		final VerificationCardSet verificationCardSet = new VerificationCardSet(adminBoardId, ballotBoxId, electionEventId, verificationCardSetId,
				votingCardSetId);

		final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(gqGroup);
		final ElGamalMultiRecipientPublicKey setupPublicKey = elGamalGenerator.genRandomPublicKey(10);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> genVerDatAlgorithm.genVerDat(10, encodedVotingOptions, actualVotingOptions, verificationCardSet, setupPublicKey));
		assertEquals("The encoded voting options must contain only prime elements.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("calling genVerDat with group generator as prime encoded voting option throws IllegalArgumentException")
	void generatorPrimeEncodedVotingOptionThrows() {
		final BigInteger p = BigInteger.valueOf(59L);
		final BigInteger q = BigInteger.valueOf(29L);
		final BigInteger g = BigInteger.valueOf(3L);
		final GqGroup gqGroup = new GqGroup(p, q, g);

		final GqElement five = GqElementFactory.fromValue(BigInteger.valueOf(5), gqGroup);
		final GqElement seven = GqElementFactory.fromValue(BigInteger.valueOf(7), gqGroup);
		final GroupVector<GqElement, GqGroup> encodedVotingOptions = GroupVector.of(five, seven, gqGroup.getGenerator());

		final String adminBoardId = random.genRandomBase16String(32).toLowerCase();
		final String ballotBoxId = random.genRandomBase16String(32).toLowerCase();
		final String electionEventId = random.genRandomBase16String(32).toLowerCase();
		final String verificationCardSetId = random.genRandomBase16String(32).toLowerCase();
		final String votingCardSetId = random.genRandomBase16String(32).toLowerCase();
		final VerificationCardSet verificationCardSet = new VerificationCardSet(adminBoardId, ballotBoxId, electionEventId, verificationCardSetId,
				votingCardSetId);

		final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(gqGroup);
		final ElGamalMultiRecipientPublicKey setupPublicKey = elGamalGenerator.genRandomPublicKey(10);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> genVerDatAlgorithm.genVerDat(10, encodedVotingOptions, actualVotingOptions, verificationCardSet, setupPublicKey));
		assertEquals("The encoded voting options must not contain the group generator.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("calling genVerDat with encoded voting option greater than secret key size throws IllegalArgumentException")
	void generatorEncodedVotingOptionGreaterSecretKesThrows() {
		final BigInteger p = BigInteger.valueOf(59L);
		final BigInteger q = BigInteger.valueOf(29L);
		final BigInteger g = BigInteger.valueOf(3L);
		final GqGroup gqGroup = new GqGroup(p, q, g);

		final GqElement five = GqElementFactory.fromValue(BigInteger.valueOf(5), gqGroup);
		final GqElement seven = GqElementFactory.fromValue(BigInteger.valueOf(7), gqGroup);
		final GqElement seventeen = GqElementFactory.fromValue(BigInteger.valueOf(17), gqGroup);
		final GroupVector<GqElement, GqGroup> encodedVotingOptions = GroupVector.of(five, seven, seventeen);

		final String adminBoardId = random.genRandomBase16String(32).toLowerCase();
		final String ballotBoxId = random.genRandomBase16String(32).toLowerCase();
		final String electionEventId = random.genRandomBase16String(32).toLowerCase();
		final String verificationCardSetId = random.genRandomBase16String(32).toLowerCase();
		final String votingCardSetId = random.genRandomBase16String(32).toLowerCase();
		final VerificationCardSet verificationCardSet = new VerificationCardSet(adminBoardId, ballotBoxId, electionEventId, verificationCardSetId,
				votingCardSetId);

		final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(gqGroup);
		final ElGamalMultiRecipientPublicKey setupPublicKey = elGamalGenerator.genRandomPublicKey(2);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> genVerDatAlgorithm.genVerDat(2, encodedVotingOptions, actualVotingOptions, verificationCardSet, setupPublicKey));
		assertEquals("The number of voting options must be smaller than or equal to the setup secret key length.",
				Throwables.getRootCause(exception).getMessage());
	}

}
