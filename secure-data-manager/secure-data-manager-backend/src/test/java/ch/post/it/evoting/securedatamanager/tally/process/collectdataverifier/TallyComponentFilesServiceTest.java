/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.process.collectdataverifier;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Objects;

import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.w3c.dom.Element;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.ech.xmlns.ech_0155._4.ExtensionType;
import ch.ech.xmlns.ech_0222._1.Delivery;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.channelsecurity.XMLSignatureService;
import ch.post.it.evoting.evotinglibraries.xml.XmlNormalizer;
import ch.post.it.evoting.securedatamanager.shared.Constants;
import ch.post.it.evoting.securedatamanager.shared.process.BallotBox;
import ch.post.it.evoting.securedatamanager.shared.KeystoreRepository;
import ch.post.it.evoting.securedatamanager.shared.process.BallotBoxService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;
import ch.post.it.evoting.securedatamanager.shared.process.EvotingConfigService;
import ch.post.it.evoting.securedatamanager.tally.process.TallyComponentVotesFileRepository;
import ch.post.it.evoting.securedatamanager.tally.process.TallyComponentVotesService;
import ch.post.it.evoting.securedatamanager.tally.process.TallyPathResolver;

@ExtendWith(MockitoExtension.class)
class TallyComponentFilesServiceTest {

	private static final String ELECTION_EVENT_ID = "CEE58D3615BC42DE654DBC711EDFA642";
	private static final String SEED = "NE_20231124_TT05";
	private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss");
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
				"9EFC76736DAFB2F2B99EC75AD95FD5F0",
				"F01EC141E63AA0F5DDCC629862BE9154",
				"382DE597D26DC5076F6A0532A87FB21E",
				"31278F8445B476B168AB0A907446D632");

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
	void happyPath() throws DatatypeConfigurationException {
		final ch.ech.xmlns.ech_0222._1.Delivery original = new TallyComponentEch0222Service(
				new EvotingConfigService(electionEventServiceMock,
						new TallyEvotingConfigFileRepository(pathResolverMock, electionEventServiceMock, keystoreRepository, xmlSignatureService)),
				new TallyComponentEch0222FileRepository(pathResolverMock, keystoreRepository, xmlSignatureService, SEED),
				XML_NORMALIZER)
				.load(ELECTION_EVENT_ID);

		final MockedStatic<LocalDateTimeUtils> localDateTimeUtilsMock = mockStatic(LocalDateTimeUtils.class);
		final LocalDateTime fileDate = LocalDateTime.parse(original.getDeliveryHeader().getMessageDate().toXMLFormat(), DATE_TIME_FORMATTER);
		localDateTimeUtilsMock.when(LocalDateTimeUtils::currentXMLGregorianCalendar).thenReturn(DatatypeFactory.newInstance().newXMLGregorianCalendar(fileDate.format(DATE_TIME_FORMATTER)));

		assertDoesNotThrow(() -> tallyComponentFilesService.generate(ELECTION_EVENT_ID));
		final ch.ech.xmlns.ech_0222._1.Delivery regenerated = tallyComponentEch0222Service.load(ELECTION_EVENT_ID);

		assertSameEch0222(original, regenerated);
		localDateTimeUtilsMock.close();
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
