/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.preconfigure;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.evotinglibraries.xml.XmlFileRepository;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionGroupBallotType;
import ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting.GenSetupDataAlgorithm;
import ch.post.it.evoting.securedatamanager.setup.protocol.configuration.setupvoting.PrimesMappingTableEntrySubset;

class PrimesMappingTableEntrySubsetBuilderTest {

	private static final ObjectMapper objectMapper = DomainObjectMapper.getNewInstance();

	@Test
	void testDoesNotThrow() throws URISyntaxException {
		final URI uri = GenSetupDataAlgorithm.class.getClassLoader().getResource("testdata/election-events/Post_E2E_DEV/D1/data-integration-service/configuration-anonymized.xml").toURI();
		final Path configurationPath = Path.of(uri);

		final XmlFileRepository<Configuration> repository = new XmlFileRepository<>();
		final Configuration configuration = repository.read(configurationPath, "/xsd/evoting-config-7-0.xsd", Configuration.class);
		final ImmutableList<String> domainsOfInfluence = Stream.concat(
						configuration.getContest().getElectionGroupBallot().stream().map(ElectionGroupBallotType::getDomainOfInfluence),
						configuration.getContest().getVoteInformation().stream().map(voteInformation -> voteInformation.getVote().getDomainOfInfluence()))
				.collect(toImmutableList());
		final ImmutableList<PrimesMappingTableEntrySubset> primesMappingTableEntrySubset = PrimesMappingTableEntrySubsetBuilder.create(configuration,
				domainsOfInfluence);

		assertDoesNotThrow(() -> objectMapper.writeValueAsString(primesMappingTableEntrySubset));
	}

}
