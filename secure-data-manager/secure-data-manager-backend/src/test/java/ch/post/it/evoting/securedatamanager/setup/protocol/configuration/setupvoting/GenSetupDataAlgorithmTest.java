/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalFactory;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.PrimesMappingTableAlgorithms;
import ch.post.it.evoting.evotinglibraries.xml.XmlFileRepository;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionGroupBallotType;
import ch.post.it.evoting.securedatamanager.setup.process.preconfigure.PrimesMappingTableEntrySubsetBuilder;

/**
 * Tests of GenSetupDataAlgorithm.
 */
@DisplayName("GenSetupDataAlgorithm")
class GenSetupDataAlgorithmTest {

	private static ImmutableList<PrimesMappingTableEntrySubset> primesMappingTableEntrySubsets;
	private final Random random = RandomFactory.createRandom();
	private final GenSetupDataAlgorithm genSetupDataAlgorithm = new GenSetupDataAlgorithm(random,
			new PrimesMappingTableAlgorithms(), new GetElectionEventEncryptionParametersAlgorithm(ElGamalFactory.createElGamal()));
	private GenSetupDataContext context;

	@BeforeAll
	static void setUpAll() throws URISyntaxException {
		final URI uri = GenSetupDataAlgorithm.class.getClassLoader().getResource("testdata/election-events/Post_E2E_DEV/D1/data-integration-service/configuration-anonymized.xml").toURI();
		final Path configurationPath = Path.of(uri);

		final XmlFileRepository<Configuration> repository = new XmlFileRepository<>();
		final Configuration configuration = repository.read(configurationPath, "/xsd/evoting-config-7-0.xsd", Configuration.class);

		final ImmutableList<String> domainsOfInfluence = Stream.concat(
						configuration.getContest().getElectionGroupBallot().stream().map(ElectionGroupBallotType::getDomainOfInfluence),
						configuration.getContest().getVoteInformation().stream().map(voteInformation -> voteInformation.getVote().getDomainOfInfluence()))
				.collect(toImmutableList());
		primesMappingTableEntrySubsets = PrimesMappingTableEntrySubsetBuilder.create(configuration, domainsOfInfluence);
	}

	@BeforeEach
	void setUp() {
		final ImmutableMap<String, ImmutableList<PrimesMappingTableEntrySubset>> optionsInformationMap = ImmutableMap.of(
				random.genRandomString(ID_LENGTH, Base16Alphabet.getInstance()), primesMappingTableEntrySubsets
		);

		context = new GenSetupDataContext(optionsInformationMap);
	}

	@Test
	@DisplayName("calling genSetupData with null argument throws a NullPointerException.")
	void genSetupDataWithNullGroupThrows() {
		assertThrows(NullPointerException.class, () -> genSetupDataAlgorithm.genSetupData(null, "NE_20231124_TT05"));
		assertThrows(NullPointerException.class, () -> genSetupDataAlgorithm.genSetupData(context, null));
	}

	@Test
	@DisplayName("invalid seed throws FailedValidationException")
	void invalidSeedThrows() {
		final String wrongSizeSeed = "NE_20231124_TT055";
		FailedValidationException exception = assertThrows(FailedValidationException.class,
				() -> genSetupDataAlgorithm.genSetupData(context, wrongSizeSeed));
		String expected = String.format("The seed doesn't comply with the required format. [seed: %s]", wrongSizeSeed);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());

		final String invalidDateSeed = "NE_20231324_TT05";
		exception = assertThrows(FailedValidationException.class,
				() -> genSetupDataAlgorithm.genSetupData(context, invalidDateSeed));
		expected = String.format("The seed doesn't comply with the required format. [seed: %s]", invalidDateSeed);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());

	}

	@Test
	@DisplayName("calling genSetupData with a correct argument generates a keypair with the right size.")
	void genSetupData() {
		final GenSetupDataOutput output = genSetupDataAlgorithm.genSetupData(context, "NE_20231124_TT05");

		assertEquals(output.getMaximumNumberOfVotingOptions(), output.getSetupKeyPair().size());
	}
}
