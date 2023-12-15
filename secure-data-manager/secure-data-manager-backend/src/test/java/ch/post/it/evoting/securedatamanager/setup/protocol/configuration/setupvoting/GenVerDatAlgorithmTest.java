/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableUtils.genPrimesMappingTable;
import static java.util.Arrays.asList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalFactory;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.HashFactory;
import ch.post.it.evoting.cryptoprimitives.internal.math.Base64Service;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.PrimesMappingTableAlgorithms;
import ch.post.it.evoting.securedatamanager.shared.service.VotingCardSetServiceTestBase;

/**
 * Tests of GenVerDatAlgorithm.
 */
@DisplayName("GenVerDatAlgorithm")
@ExtendWith(MockitoExtension.class)
class GenVerDatAlgorithmTest extends VotingCardSetServiceTestBase {

	private static final Random random = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static ElGamalGenerator elGamalGenerator;
	private static GenVerDatAlgorithm genVerDatAlgorithm;
	private static String electionEventId;
	private static ElGamalMultiRecipientPublicKey setupPublicKey;
	private static PrimesMappingTable primesMappingTable;

	@BeforeAll
	static void setup() {
		final GqGroup gqGroup = GroupTestData.getGroupP59();
		electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
		elGamalGenerator = new ElGamalGenerator(gqGroup);
		setupPublicKey = elGamalGenerator.genRandomPublicKey(3);
		primesMappingTable = genPrimesMappingTable(gqGroup, 2);

		genVerDatAlgorithm = new GenVerDatAlgorithm(ElGamalFactory.createElGamal(), HashFactory.createHash(), random, new Base64Service(),
				new PrimesMappingTableAlgorithms());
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
	@DisplayName("null number of eligible voters throws IllegalArgumentException")
	void nullNumberOfEligibleVotersThrows() {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> genVerDatAlgorithm.genVerDat(electionEventId, setupPublicKey, 0, primesMappingTable));

		final String expected = "The number of eligible voters must be strictly greater than 0.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("negative number of eligible voters throws IllegalArgumentException")
	void negativeNumberOfEligibleVotersThrows() {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> genVerDatAlgorithm.genVerDat(electionEventId, setupPublicKey, -2, primesMappingTable));

		final String expected = "The number of eligible voters must be strictly greater than 0.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("primes mapping table and secret key size with different groups throws IllegalArgumentException")
	void inputWithDifferentGroupThrows() {
		final GqGroup otherGroup = GroupTestData.getDifferentGqGroup(setupPublicKey.getGroup());
		final ElGamalGenerator otherGroupGenerator = new ElGamalGenerator(otherGroup);
		final ElGamalMultiRecipientPublicKey differentGroupSetupPublicKey = otherGroupGenerator.genRandomPublicKey(setupPublicKey.size());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> genVerDatAlgorithm.genVerDat(electionEventId, differentGroupSetupPublicKey, 2, primesMappingTable));

		final String expected = "The context and input must have the same encryption group.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("number of voting options greater than secret key size throws IllegalArgumentException")
	void numberOfVotingOptionsGreaterThanSetupPublicKeyThrows() {
		final ElGamalMultiRecipientPublicKey tooSmallSetupPublicKey = elGamalGenerator.genRandomPublicKey(primesMappingTable.size() - 1);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> genVerDatAlgorithm.genVerDat(electionEventId, tooSmallSetupPublicKey, 2, primesMappingTable));

		final String expected = String.format(
				"The number of voting options must be smaller than or equal to the setup public key length. [n: %s, n_max: %s]",
				primesMappingTable.size(), tooSmallSetupPublicKey.size());
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}
}
