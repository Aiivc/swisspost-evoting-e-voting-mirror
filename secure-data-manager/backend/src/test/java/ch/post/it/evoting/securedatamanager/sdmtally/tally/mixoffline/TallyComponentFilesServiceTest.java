/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.sdmtally.tally.mixoffline;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SignatureException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import javax.xml.datatype.XMLGregorianCalendar;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.junit.jupiter.MockitoExtension;

import ch.ech.xmlns.ech_0110._4.Delivery;
import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashFactory;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.evotinglibraries.xml.XmlNormalizer;
import ch.post.it.evoting.evotinglibraries.xml.hashable.HashableEch0110Factory;
import ch.post.it.evoting.evotinglibraries.xml.hashable.HashableEch0222Factory;
import ch.post.it.evoting.evotinglibraries.xml.hashable.HashableResultsFactory;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.Results;
import ch.post.it.evoting.securedatamanager.services.infrastructure.PathResolver;
import ch.post.it.evoting.securedatamanager.services.infrastructure.ballotbox.BallotBoxRepository;

@ExtendWith(MockitoExtension.class)
class TallyComponentFilesServiceTest {

	private static final String ELECTION_EVENT_ID = "48866EA22534078F988AA1AAA1ECB8B6";
	private static final String CONTEST_IDENTIFICATION = "Post_E2E_DEV";
	private static final XmlNormalizer XML_NORMALIZER = new XmlNormalizer();
	private static final Hash hash = HashFactory.createHash();

	private static final PathResolver pathResolverMock = mock(PathResolver.class);
	private static final BallotBoxRepository ballotBoxRepositoryMock = mock(BallotBoxRepository.class);
	private static final SignatureKeystore<Alias> signatureKeystoreMock = mock(SignatureKeystore.class);

	private static Path testFolderPath;
	private static CantonConfigTallyService cantonConfigTallyService;
	private static TallyComponentDecryptService tallyComponentDecryptService;
	private static TallyComponentEch0110Service tallyComponentEch0110Service;
	private static TallyComponentEch0222Service tallyComponentEch0222Service;
	private static TallyComponentFilesService tallyComponentFilesService;

	@BeforeAll
	static void setUpAll(
			@TempDir
			final Path tempDir) throws SignatureException, URISyntaxException, IOException {

		when(signatureKeystoreMock.generateSignature(any(), any())).thenReturn("signature".getBytes(StandardCharsets.UTF_8));
		when(signatureKeystoreMock.verifySignature(any(), any(), any(), any())).thenReturn(true);

		testFolderPath = Paths.get(
				Objects.requireNonNull(TallyComponentFilesServiceTest.class.getResource("/TallyComponentFilesServiceTest/")).toURI());

		when(pathResolverMock.resolveInputPath(ELECTION_EVENT_ID)).thenReturn(testFolderPath);
		when(pathResolverMock.resolveOutputPath(ELECTION_EVENT_ID)).thenReturn(tempDir);

		record BallotBox(String ballotId, String ballotBoxId) {
		}

		final List<BallotBox> ballotBoxes = List.of(
				new BallotBox("BB98F539CDBF3D8D7B594F6459A64824", "54E6AFC8B8FEFDD262ABD3A73905A307"),
				new BallotBox("4735B22F212F14FEAC05DA232CADD5D9", "30B90FAB625F989432F339B679F30825"),
				new BallotBox("5304FBD2287E014B4AA4791D72828952", "09960E7D2C435AAD0834A53BE2B51728"),
				new BallotBox("D511C2A9C102895ED22AC2B6AB6DC341", "7D8E3FB1F83E8D5D50247FE65D17BF13"));

		ballotBoxes.forEach(
				ballotBox -> when(pathResolverMock.resolveBallotBoxPath(ELECTION_EVENT_ID, ballotBox.ballotId, ballotBox.ballotBoxId)).thenReturn(
						testFolderPath.resolve("ballot_boxes").resolve(ballotBox.ballotBoxId)));

		cantonConfigTallyService = new CantonConfigTallyService(new CantonConfigTallyFileRepository(pathResolverMock, signatureKeystoreMock));

		tallyComponentDecryptService = new TallyComponentDecryptService(cantonConfigTallyService,
				new TallyComponentDecryptFileRepository(pathResolverMock, signatureKeystoreMock));

		tallyComponentEch0110Service = new TallyComponentEch0110Service(
				tallyComponentDecryptService,
				cantonConfigTallyService,
				new TallyComponentEch0110FileRepository(pathResolverMock, signatureKeystoreMock),
				XML_NORMALIZER);

		tallyComponentEch0222Service = new TallyComponentEch0222Service(
				tallyComponentDecryptService,
				cantonConfigTallyService,
				new TallyComponentEch0222FileRepository(pathResolverMock, signatureKeystoreMock),
				XML_NORMALIZER);

		final TallyComponentVotesService tallyComponentVotesService = new TallyComponentVotesService(
				new TallyComponentVotesFileRepository(pathResolverMock, DomainObjectMapper.getNewInstance()));

		when(ballotBoxRepositoryMock.listByElectionEvent(ELECTION_EVENT_ID)).thenReturn(Files.readString(testFolderPath.resolve("ballotBoxes.json")));

		tallyComponentFilesService = new TallyComponentFilesService(tallyComponentDecryptService, tallyComponentEch0110Service,
				tallyComponentEch0222Service, cantonConfigTallyService, ballotBoxRepositoryMock, tallyComponentVotesService);
	}

	@Test
	void happyPath() {
		assertDoesNotThrow(() -> tallyComponentFilesService.generate(ELECTION_EVENT_ID));

		final PathResolver originalPathResolverMock = mock(PathResolver.class);
		when(originalPathResolverMock.resolveOutputPath(ELECTION_EVENT_ID)).thenReturn(testFolderPath);

		assertTrue(sameEvotingDecrypt(originalPathResolverMock));
		assertTrue(sameEch0110(originalPathResolverMock));
		assertTrue(sameEch0222(originalPathResolverMock));
	}

	private boolean sameEvotingDecrypt(final PathResolver pathResolverMock) {

		final Results evotingDecryptXML = new TallyComponentDecryptService(
				cantonConfigTallyService,
				new TallyComponentDecryptFileRepository(pathResolverMock, signatureKeystoreMock))
				.load(ELECTION_EVENT_ID, CONTEST_IDENTIFICATION);

		final Results evotingDecryptXMLRegenerated = tallyComponentDecryptService.load(ELECTION_EVENT_ID, CONTEST_IDENTIFICATION);

		final Hashable hashableEvotingDecryptXML = HashableResultsFactory.fromResults(evotingDecryptXML);
		final Hashable hashableEvotingDecryptXMLRegenerated = HashableResultsFactory.fromResults(evotingDecryptXMLRegenerated);

		return Arrays.equals(hash.recursiveHash(hashableEvotingDecryptXML), hash.recursiveHash(hashableEvotingDecryptXMLRegenerated));
	}

	private boolean sameEch0110(final PathResolver pathResolverMock) {

		final Delivery eCH0110XML = new TallyComponentEch0110Service(
				tallyComponentDecryptService,
				cantonConfigTallyService,
				new TallyComponentEch0110FileRepository(pathResolverMock, signatureKeystoreMock),
				XML_NORMALIZER)
				.load(ELECTION_EVENT_ID, CONTEST_IDENTIFICATION);

		final Delivery regenerated = tallyComponentEch0110Service.load(ELECTION_EVENT_ID, CONTEST_IDENTIFICATION);

		// Ignore timestamp fields (use original timestamps in re-generated file).
		final XMLGregorianCalendar eCH0110OriginalMessageDate = eCH0110XML.getDeliveryHeader().getMessageDate();
		regenerated.getDeliveryHeader().withMessageDate(eCH0110OriginalMessageDate);
		final XMLGregorianCalendar eCH0110OriginalCreationDateTime = eCH0110XML.getResultDelivery().getReportingBody().getCreationDateTime();
		regenerated.getResultDelivery().getReportingBody().withCreationDateTime(eCH0110OriginalCreationDateTime);

		final Hashable hashableECH0110XML = HashableEch0110Factory.fromDelivery(eCH0110XML);
		final Hashable hashableECH0110XMLRegenerated = HashableEch0110Factory.fromDelivery(regenerated);

		return Arrays.equals(hash.recursiveHash(hashableECH0110XML), hash.recursiveHash(hashableECH0110XMLRegenerated));
	}

	private boolean sameEch0222(final PathResolver pathResolverMock) {
		final ch.ech.xmlns.ech_0222._1.Delivery eCH0222XML = new TallyComponentEch0222Service(
				tallyComponentDecryptService,
				cantonConfigTallyService,
				new TallyComponentEch0222FileRepository(pathResolverMock, signatureKeystoreMock),
				XML_NORMALIZER)
				.load(ELECTION_EVENT_ID, CONTEST_IDENTIFICATION);

		final ch.ech.xmlns.ech_0222._1.Delivery regenerated = tallyComponentEch0222Service.load(ELECTION_EVENT_ID, CONTEST_IDENTIFICATION);

		// Ignore timestamp fields (use original timestamps in re-generated file).
		final XMLGregorianCalendar eCH0222OriginalMessageDate = eCH0222XML.getDeliveryHeader().getMessageDate();
		regenerated.getDeliveryHeader().withMessageDate(eCH0222OriginalMessageDate);
		final XMLGregorianCalendar eCH0222OriginalCreationDateTime = eCH0222XML.getRawDataDelivery().getReportingBody().getCreationDateTime();
		regenerated.getRawDataDelivery().getReportingBody().withCreationDateTime(eCH0222OriginalCreationDateTime);

		final Hashable hashableECH0222XML = HashableEch0222Factory.fromDelivery(eCH0222XML);
		final Hashable hashableECH0222XMLRegenerated = HashableEch0222Factory.fromDelivery(regenerated);

		return Arrays.equals(hash.recursiveHash(hashableECH0222XML), hash.recursiveHash(hashableECH0222XMLRegenerated));
	}

}
