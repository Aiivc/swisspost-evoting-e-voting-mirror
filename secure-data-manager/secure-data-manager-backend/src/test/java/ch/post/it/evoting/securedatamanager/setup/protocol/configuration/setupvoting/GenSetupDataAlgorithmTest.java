/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.domain.ElectionSetupUtils.genBallot;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalFactory;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.election.Ballot;
import ch.post.it.evoting.evotinglibraries.domain.election.CombinedCorrectnessInformation;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.PrimesMappingTableAlgorithms;
import ch.post.it.evoting.securedatamanager.setup.domain.PrimesMappingTableEntrySubset;

/**
 * Tests of GenSetupDataAlgorithm.
 */
@DisplayName("GenSetupDataAlgorithm")
class GenSetupDataAlgorithmTest {

	private final Random random = RandomFactory.createRandom();
	private final GenSetupDataAlgorithm genSetupDataAlgorithm = new GenSetupDataAlgorithm(random,
			new PrimesMappingTableAlgorithms(), new GetElectionEventEncryptionParametersAlgorithm(ElGamalFactory.createElGamal()));
	private GenSetupDataInput input;

	@BeforeEach
	void setUp() {
		final String electionEventId = random.genRandomString(ID_LENGTH, Base16Alphabet.getInstance());

		final Ballot ballot = genBallot(electionEventId, random.genRandomString(ID_LENGTH, Base16Alphabet.getInstance()));
		final List<String> actualVotingOptions = ballot.getActualVotingOptions();
		final List<String> semanticInformation = ballot.getSemanticInformation();
		final CombinedCorrectnessInformation correctnessInformation = new CombinedCorrectnessInformation(ballot);

		final List<PrimesMappingTableEntrySubset> primesMappingTableEntrySubset = IntStream.range(0, actualVotingOptions.size())
				.mapToObj(j -> new PrimesMappingTableEntrySubset(actualVotingOptions.get(j), semanticInformation.get(j),
						correctnessInformation.getCorrectnessIdForVotingOptionIndex(j)))
				.toList();
		final Map<String, List<PrimesMappingTableEntrySubset>> optionsInformationMap = Map.of(
				random.genRandomString(ID_LENGTH, Base16Alphabet.getInstance()),
				primesMappingTableEntrySubset);

		input = new GenSetupDataInput("NE_20231124_TT05", optionsInformationMap);
	}

	@Test
	@DisplayName("calling genSetupData with null argument throws a NullPointerException.")
	void genSetupDataWithNullGroupThrows() {
		assertThrows(NullPointerException.class, () -> genSetupDataAlgorithm.genSetupData(null));
	}

	@Test
	@DisplayName("calling genSetupData with a correct argument generates a keypair with the right size.")
	void genSetupData() {
		final GenSetupDataOutput output = genSetupDataAlgorithm.genSetupData(input);

		assertEquals(output.getMaximumNumberOfVotingOptions(), output.getSetupKeyPair().size());
	}
}
