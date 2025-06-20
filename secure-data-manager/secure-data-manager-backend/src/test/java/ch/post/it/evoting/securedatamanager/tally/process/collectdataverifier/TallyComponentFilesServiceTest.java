/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.process.collectdataverifier;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Objects;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.junit.jupiter.MockitoExtension;
import org.w3c.dom.Element;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.ech.xmlns.ech_0155._5.ExtensionType;
import ch.ech.xmlns.ech_0222._3.Delivery;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.channelsecurity.XMLSignatureService;
import ch.post.it.evoting.evotinglibraries.xml.XmlNormalizer;
import ch.post.it.evoting.securedatamanager.shared.Constants;
import ch.post.it.evoting.securedatamanager.shared.KeystoreRepository;
import ch.post.it.evoting.securedatamanager.shared.process.BallotBox;
import ch.post.it.evoting.securedatamanager.shared.process.BallotBoxService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;
import ch.post.it.evoting.securedatamanager.shared.process.EvotingConfigService;
import ch.post.it.evoting.securedatamanager.tally.process.TallyComponentVotesFileRepository;
import ch.post.it.evoting.securedatamanager.tally.process.TallyComponentVotesService;
import ch.post.it.evoting.securedatamanager.tally.process.TallyPathResolver;

@ExtendWith(MockitoExtension.class)
class TallyComponentFilesServiceTest {

	private static final String ELECTION_EVENT_ID = "E0AB2F31CDB7FF071A52EFF0BB20CDF2";
	private static final String SEED = "NE_20231124_TT05";
	private static final XmlNormalizer XML_NORMALIZER = new XmlNormalizer();
	private static final ObjectMapper objectMapper = DomainObjectMapper.getNewInstance();

	private static final TallyPathResolver pathResolverTempMock = mock(TallyPathResolver.class);
	private static final TallyPathResolver pathResolverMock = mock(TallyPathResolver.class);
	private static final BallotBoxService ballotBoxServiceMock = mock(BallotBoxService.class);
	private static final ElectionEventService electionEventServiceMock = mock(ElectionEventService.class);

	private static Path testFolderPath;
	private static KeystoreRepository keystoreRepository;
	private static XMLSignatureService xmlSignatureService;
	private static TallyComponentEch0222Service tallyComponentEch0222Service;
	private static TallyComponentFilesService tallyComponentFilesService;

	@BeforeAll
	static void setUpAll(
			@TempDir
			final Path tempDir) throws URISyntaxException, IOException {

		testFolderPath = Paths.get(
				Objects.requireNonNull(TallyComponentFilesServiceTest.class.getResource("/TallyComponentFilesServiceTest/")).toURI());

		when(pathResolverTempMock.resolveConfigurationPath()).thenReturn(testFolderPath);
		when(pathResolverTempMock.resolveElectionEventPath(ELECTION_EVENT_ID)).thenReturn(tempDir);

		when(pathResolverMock.resolveConfigurationPath()).thenReturn(testFolderPath);
		when(pathResolverMock.resolveElectionEventPath(ELECTION_EVENT_ID)).thenReturn(testFolderPath);

		final ImmutableList<String> ballotBoxIds = ImmutableList.of(
				"8AB71FB2AEC995635BD736ECFF0BC8F9",
				"78EC7472AA13EB0A8638E95ECE381AD6",
				"AC61FCFA93B041E4C6F82063F8058D24",
				"EDC5CFC5ABCADC8317FFC2F87F15F822");

		ballotBoxIds.forEach(
				ballotBox -> when(pathResolverTempMock.resolveBallotBoxPath(ELECTION_EVENT_ID, ballotBox)).thenReturn(
						testFolderPath.resolve(Constants.BALLOT_BOXES).resolve(ballotBox)));

		xmlSignatureService = new XMLSignatureService();
		final Path keyStorePasswordPath = testFolderPath.resolve("local_direct_trust_pw_sdm_tally.txt");
		final Path keyStorePath = testFolderPath.resolve("local_direct_trust_keystore_sdm_tally.p12");
		keystoreRepository = new KeystoreRepository(keyStorePath, keyStorePasswordPath, Alias.SDM_TALLY,
				"direct_trust_keystore_sdm_", "direct_trust_pw_sdm_");

		when(electionEventServiceMock.findElectionEventId()).thenReturn(ELECTION_EVENT_ID);
		final EvotingConfigService evotingConfigService = new EvotingConfigService(electionEventServiceMock,
				new TallyEvotingConfigFileRepository(pathResolverTempMock, electionEventServiceMock, keystoreRepository, xmlSignatureService));

		tallyComponentEch0222Service = new TallyComponentEch0222Service(
				evotingConfigService,
				new TallyComponentEch0222FileRepository(pathResolverTempMock, keystoreRepository, xmlSignatureService, SEED),
				XML_NORMALIZER);

		final TallyComponentVotesService tallyComponentVotesService = new TallyComponentVotesService(
				new TallyComponentVotesFileRepository(pathResolverTempMock, DomainObjectMapper.getNewInstance()));

		when(ballotBoxServiceMock.getBallotBoxes(ELECTION_EVENT_ID)).thenReturn(getBallotBoxes());

		tallyComponentFilesService = new TallyComponentFilesService(ballotBoxServiceMock, evotingConfigService, tallyComponentVotesService,
				tallyComponentEch0222Service);
	}

	@Test
	void happyPath() {
		final Delivery original = new TallyComponentEch0222Service(
				new EvotingConfigService(electionEventServiceMock,
						new TallyEvotingConfigFileRepository(pathResolverMock, electionEventServiceMock, keystoreRepository, xmlSignatureService)),
				new TallyComponentEch0222FileRepository(pathResolverMock, keystoreRepository, xmlSignatureService, SEED),
				XML_NORMALIZER)
				.load(ELECTION_EVENT_ID);

		assertDoesNotThrow(() -> tallyComponentFilesService.generate(ELECTION_EVENT_ID));
		final Delivery regenerated = tallyComponentEch0222Service.load(ELECTION_EVENT_ID);

		assertSameEch0222(original, regenerated);
	}

	private void assertSameEch0222(final Delivery original, final Delivery regenerated) {

		final ExtensionType originalExtension = original.getRawDataDelivery().getExtension();
		final ExtensionType regeneratedExtension = regenerated.getRawDataDelivery().getExtension();

		final Element originalSignature = (Element) originalExtension.getAny().getFirst();
		final Element regeneratedSignature = (Element) regeneratedExtension.getAny().getFirst();

		final String originalDigestValue = originalSignature.getFirstChild().getLastChild().getLastChild().getTextContent();
		final String regeneratedDigestValue = regeneratedSignature.getFirstChild().getLastChild().getLastChild().getTextContent();

		assertEquals(originalDigestValue, regeneratedDigestValue);
	}

	private static ImmutableList<BallotBox> getBallotBoxes() throws IOException {
		final String bb = Files.readString(testFolderPath.resolve("ballotBoxes.json"));
		final BallotBox[] ballotBoxes = objectMapper.readValue(bb, BallotBox[].class);
		return ImmutableList.from(Arrays.asList(ballotBoxes));

	}
}
