/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.process.collectdataverifier;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.validations.EncryptionParametersSeedValidation.validateSeed;
import static ch.post.it.evoting.evotinglibraries.xml.XsdConstants.TALLY_COMPONENT_ECH_0222_VERSION;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CONFIG_FILE_NAME_ELECTION_EVENT_CONTEXT_PAYLOAD;
import static ch.post.it.evoting.securedatamanager.shared.Constants.TALLY_COMPONENT_ECH_0222_XML;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import com.google.common.base.Throwables;
import com.google.common.collect.MoreCollectors;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.junit.jupiter.MockitoExtension;
import org.w3c.dom.Element;
import tools.jackson.databind.json.JsonMapper;

import ch.ech.xmlns.ech_0155._5.ExtensionType;
import ch.ech.xmlns.ech_0222._3.Delivery;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.tally.BallotBoxStatus;
import ch.post.it.evoting.evotinglibraries.direct.trust.SignatureKeystoreFactory;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.channelsecurity.XMLSignatureService;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.securedatamanager.shared.Constants;
import ch.post.it.evoting.securedatamanager.shared.KeystoreRepository;
import ch.post.it.evoting.securedatamanager.shared.process.BallotBoxService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventContextPayloadService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;
import ch.post.it.evoting.securedatamanager.shared.process.EvotingConfigService;
import ch.post.it.evoting.securedatamanager.shared.process.FileSystemService;
import ch.post.it.evoting.securedatamanager.tally.process.ElectionEventContextPayloadSignatureService;
import ch.post.it.evoting.securedatamanager.tally.process.TallyComponentVotesFileRepository;
import ch.post.it.evoting.securedatamanager.tally.process.TallyComponentVotesService;
import ch.post.it.evoting.securedatamanager.tally.process.TallyPathResolver;

@DisplayName("TallyComponentFilesService")
@ExtendWith(MockitoExtension.class)
class TallyComponentFilesServiceTest {

	private static final String TAMPER_SUFFIX = "_tampered";
	private static final String UNKNOWN_BALLOT_BOX_ID = "0123456789ABCDEF0123456789ABCDEF";
	private static final String DECOY_AUTHORIZATION_IDENTIFICATION = "11111111-2222-3333-4444-555555555555";
	private static final String AUTHORIZATION_NAME_MISMATCH_MESSAGE =
			"The authorization name does not match the verification card set description of the signed election event context. [electionEventId: %s, ballotBoxId: %s, authorizationName: %s, verificationCardSetDescription: %s]";
	private static final String INVALID_SIGNATURE_MESSAGE =
			"Signature of payload ElectionEventContextPayload is invalid. [electionEventId: %s]";
	private static final String BALLOT_BOX_NOT_DECRYPTED_MESSAGE =
			"Some ballot boxes of the signed election event context are not decrypted. [electionEventId: %s, missingBallotBoxIds: %s]";
	private static final String VOTES_PAYLOAD_NOT_PRESENT_MESSAGE =
			"Requested tally component votes payload is not present. [electionEventId: %s, ballotBoxId: %s]";

	private static final ImmutableList<BallotBoxStatus> DECRYPTED_STATUSES = ImmutableList.of(BallotBoxStatus.DECRYPTED);

	private static final JsonMapper jsonMapper = DomainJsonMapper.getNewInstance();

	private static final TallyPathResolver pathResolverTempMock = mock(TallyPathResolver.class);
	private static final TallyPathResolver pathResolverMock = mock(TallyPathResolver.class);
	private static final BallotBoxService ballotBoxServiceMock = mock(BallotBoxService.class);
	private static final ElectionEventService electionEventServiceMock = mock(ElectionEventService.class);
	private static final ElectionEventContextPayloadService electionEventContextPayloadServiceMock = mock(ElectionEventContextPayloadService.class);

	private static Path testFolderPath;
	private static FileSystemService fileSystemService;
	private static KeystoreRepository keystoreRepository;
	private static XMLSignatureService xmlSignatureService;
	private static ElectionEventContextPayloadSignatureService electionEventContextPayloadSignatureService;
	private static EvotingConfigService evotingConfigService;
	private static TallyComponentVotesService tallyComponentVotesService;
	private static TallyComponentEch0222Service tallyComponentEch0222Service;
	private static TallyComponentFilesService tallyComponentFilesService;
	private static ElectionEventContextPayload electionEventContextPayload;
	private static List<VerificationCardSetContext> verificationCardSetContexts;
	private static String electionEventId;
	private static String seed;
	private static String ech0222FileName;

	@BeforeAll
	static void setUpAll(
			@TempDir
			final Path tempDir) throws URISyntaxException, IOException {

		testFolderPath = Paths.get(Objects.requireNonNull(TallyComponentFilesServiceTest.class.getResource("/")).toURI());

		electionEventContextPayload = jsonMapper.readValue(
				testFolderPath.resolve(CONFIG_FILE_NAME_ELECTION_EVENT_CONTEXT_PAYLOAD).toFile(), ElectionEventContextPayload.class);
		electionEventId = electionEventContextPayload.getElectionEventContext().electionEventId();
		seed = electionEventContextPayload.getSeed();
		verificationCardSetContexts = electionEventContextPayload.getElectionEventContext().verificationCardSetContexts().stream().toList();
		ech0222FileName = TALLY_COMPONENT_ECH_0222_XML.formatted(TALLY_COMPONENT_ECH_0222_VERSION, validateSeed(seed));

		when(pathResolverTempMock.resolveConfigurationPath()).thenReturn(testFolderPath);
		when(pathResolverTempMock.resolveElectionEventPath(electionEventId)).thenReturn(tempDir);
		when(pathResolverTempMock.resolveTallyOutputPath()).thenReturn(tempDir);

		when(pathResolverMock.resolveConfigurationPath()).thenReturn(testFolderPath);
		when(pathResolverMock.resolveElectionEventPath(electionEventId)).thenReturn(testFolderPath);
		when(pathResolverMock.resolveTallyOutputPath()).thenReturn(testFolderPath);

		verificationCardSetContexts.forEach(verificationCardSetContext ->
				when(pathResolverTempMock.resolveBallotBoxPath(electionEventId, verificationCardSetContext.getBallotBoxId()))
						.thenReturn(testFolderPath.resolve(Constants.BALLOT_BOXES).resolve(verificationCardSetContext.getBallotBoxId())));

		xmlSignatureService = new XMLSignatureService();
		final Path keyStorePasswordPath = testFolderPath.resolve("local_direct_trust_pw_sdm_tally.txt");
		final Path keyStorePath = testFolderPath.resolve("local_direct_trust_keystore_sdm_tally.p12");
		keystoreRepository = new KeystoreRepository(keyStorePath, keyStorePasswordPath, Alias.SDM_TALLY,
				"direct_trust_keystore_sdm_", "direct_trust_pw_sdm_");
		final SignatureKeystore<Alias> signatureKeystoreService = SignatureKeystoreFactory.createSignatureKeystore(keystoreRepository.getKeyStore(),
				keystoreRepository.getKeystorePassword(), keystoreRepository.getKeystoreAlias());
		electionEventContextPayloadSignatureService = new ElectionEventContextPayloadSignatureService(signatureKeystoreService);

		when(electionEventServiceMock.findElectionEventId()).thenReturn(electionEventId);
		evotingConfigService = newEvotingConfigService();

		fileSystemService = new FileSystemService();
		tallyComponentEch0222Service = new TallyComponentEch0222Service(
				evotingConfigService,
				new TallyComponentEch0222FileRepository(fileSystemService, pathResolverTempMock, keystoreRepository, xmlSignatureService, seed));

		tallyComponentVotesService = new TallyComponentVotesService(
				new TallyComponentVotesFileRepository(pathResolverTempMock, DomainJsonMapper.getNewInstance()));

		when(electionEventContextPayloadServiceMock.load(electionEventId)).thenReturn(electionEventContextPayload);

		tallyComponentFilesService = new TallyComponentFilesService(ballotBoxServiceMock, evotingConfigService, tallyComponentVotesService,
				tallyComponentEch0222Service, electionEventContextPayloadServiceMock, electionEventContextPayloadSignatureService);
	}

	private static EvotingConfigService newEvotingConfigService() {
		return new EvotingConfigService(electionEventServiceMock,
				new TallyEvotingConfigFileRepository(pathResolverTempMock, electionEventServiceMock, keystoreRepository, xmlSignatureService));
	}

	private static ImmutableList<String> signedBallotBoxIds() {
		return verificationCardSetContexts.stream()
				.map(VerificationCardSetContext::getBallotBoxId)
				.collect(toImmutableList());
	}

	private static void stubDecryptedBallotBoxIds(final ImmutableList<String> decryptedBallotBoxIds) {
		when(ballotBoxServiceMock.getBallotBoxesIdByStatus(electionEventId, DECRYPTED_STATUSES)).thenReturn(decryptedBallotBoxIds);
	}

	private static Throwable rootCauseOf(final Throwable throwable) {
		return Throwables.getRootCause(throwable);
	}

	private static TallyComponentFilesService isolatedService(final TallyPathResolver isolatedPathResolver,
			final ElectionEventContextPayloadSignatureService signatureService) {
		return new TallyComponentFilesService(ballotBoxServiceMock, evotingConfigService,
				new TallyComponentVotesService(new TallyComponentVotesFileRepository(isolatedPathResolver, DomainJsonMapper.getNewInstance())),
				new TallyComponentEch0222Service(evotingConfigService,
						new TallyComponentEch0222FileRepository(fileSystemService, isolatedPathResolver, keystoreRepository, xmlSignatureService,
								seed)),
				electionEventContextPayloadServiceMock, signatureService);
	}

	private static Delivery loadReferenceEch0222() {
		return new TallyComponentEch0222Service(
				new EvotingConfigService(electionEventServiceMock,
						new TallyEvotingConfigFileRepository(pathResolverMock, electionEventServiceMock, keystoreRepository,
								xmlSignatureService)),
				new TallyComponentEch0222FileRepository(fileSystemService, pathResolverMock, keystoreRepository, xmlSignatureService, seed))
				.load(electionEventId);
	}

	private static void assertNoEch0222Written(final Path outputPath) throws IOException {
		try (final Stream<Path> producedFiles = Files.walk(outputPath)) {
			assertTrue(producedFiles.noneMatch(path -> path.getFileName().toString().equals(ech0222FileName)));
		}
	}

	private static void assertSameEch0222(final Delivery original, final Delivery regenerated) {

		final ExtensionType originalExtension = original.getRawDataDelivery().getExtension();
		final ExtensionType regeneratedExtension = regenerated.getRawDataDelivery().getExtension();

		final Element originalSignature = (Element) originalExtension.getAny().getFirst();
		final Element regeneratedSignature = (Element) regeneratedExtension.getAny().getFirst();

		final String originalDigestValue = originalSignature.getFirstChild().getLastChild().getLastChild().getTextContent();
		final String regeneratedDigestValue = regeneratedSignature.getFirstChild().getLastChild().getLastChild().getTextContent();

		assertEquals(originalDigestValue, regeneratedDigestValue);
	}

	// Reads come from the test resources, writes go to the test's own temporary directory, so that
	// assertNoEch0222Written inspects the directory the service would actually have written to.
	private static final class IsolatedTallyPathResolver extends TallyPathResolver {

		private final Path outputPath;
		private final ImmutableList<String> ballotBoxIdsWithoutVotes;

		private IsolatedTallyPathResolver(final Path outputPath) throws IOException {
			this(outputPath, ImmutableList.emptyList());
		}

		private IsolatedTallyPathResolver(final Path outputPath, final ImmutableList<String> ballotBoxIdsWithoutVotes) throws IOException {
			super(testFolderPath, outputPath, outputPath);
			this.outputPath = outputPath;
			this.ballotBoxIdsWithoutVotes = ballotBoxIdsWithoutVotes;
		}

		@Override
		public Path resolveConfigurationPath() {
			return testFolderPath;
		}

		@Override
		public Path resolveElectionEventPath(final String electionEventId) {
			return outputPath;
		}

		@Override
		public Path resolveBallotBoxPath(final String electionEventId, final String ballotBoxId) {
			if (ballotBoxIdsWithoutVotes.contains(ballotBoxId)) {
				return outputPath.resolve(ballotBoxId);
			}
			return testFolderPath.resolve(Constants.BALLOT_BOXES).resolve(ballotBoxId);
		}
	}

	@Nested
	@DisplayName("generate called with")
	class GenerateTest {

		@BeforeEach
		void setUp() {
			reset(ballotBoxServiceMock);
			stubDecryptedBallotBoxIds(signedBallotBoxIds());
		}

		@Test
		@DisplayName("untampered data regenerates the expected eCH-0222")
		void happyPath() {
			final Delivery original = loadReferenceEch0222();

			assertDoesNotThrow(() -> tallyComponentFilesService.generate(electionEventId));
			final Delivery regenerated = tallyComponentEch0222Service.load(electionEventId);

			assertSameEch0222(original, regenerated);
		}

		@Test
		@DisplayName("untampered data reads only the decrypted ballot box ids from the database")
		void onlyDecryptedBallotBoxIdsReadFromDatabase() {
			assertDoesNotThrow(() -> tallyComponentFilesService.generate(electionEventId));

			verify(ballotBoxServiceMock).getBallotBoxesIdByStatus(electionEventId, DECRYPTED_STATUSES);
			verifyNoMoreInteractions(ballotBoxServiceMock);
		}

		@Test
		@DisplayName("two authorizations sharing a name still resolves through the signed alias")
		void authorizationIdentificationDrivesSelection() {
			final VerificationCardSetContext selectedContext = verificationCardSetContexts.getFirst();

			final Configuration decoyConfiguration = newEvotingConfigService().load();
			final AuthorizationType decoyAuthorization = new AuthorizationType();
			decoyAuthorization.setAuthorizationIdentification(DECOY_AUTHORIZATION_IDENTIFICATION);
			decoyAuthorization.setAuthorizationName(selectedContext.getVerificationCardSetDescription());
			decoyConfiguration.getAuthorizations().getAuthorization().add(decoyAuthorization);

			final EvotingConfigService decoyConfigServiceMock = mock(EvotingConfigService.class);
			when(decoyConfigServiceMock.load()).thenReturn(decoyConfiguration);
			final TallyComponentFilesService decoyConfigurationService = new TallyComponentFilesService(ballotBoxServiceMock,
					decoyConfigServiceMock, tallyComponentVotesService, tallyComponentEch0222Service, electionEventContextPayloadServiceMock,
					electionEventContextPayloadSignatureService);

			assertEquals(2, decoyConfiguration.getAuthorizations().getAuthorization().stream()
					.filter(authorizationType -> authorizationType.getAuthorizationName()
							.equals(selectedContext.getVerificationCardSetDescription()))
					.count());
			assertDoesNotThrow(() -> decoyConfigurationService.generate(electionEventId));
		}

		@Test
		@DisplayName("an authorization renamed while keeping its identification throws IllegalStateException")
		void authorizationNameNotMatchingSignedDescription() {
			final VerificationCardSetContext tamperedContext = verificationCardSetContexts.getFirst();
			final String authorizationIdentification = tamperedContext.getAuthorizationIdentification();

			final Configuration tamperedConfiguration = newEvotingConfigService().load();
			final AuthorizationType tamperedAuthorization = tamperedConfiguration.getAuthorizations().getAuthorization().stream()
					.filter(authorizationType -> authorizationType.getAuthorizationIdentification().equals(authorizationIdentification))
					.collect(MoreCollectors.onlyElement());
			tamperedAuthorization.setAuthorizationName(tamperedAuthorization.getAuthorizationName() + TAMPER_SUFFIX);

			final EvotingConfigService evotingConfigServiceMock = mock(EvotingConfigService.class);
			when(evotingConfigServiceMock.load()).thenReturn(tamperedConfiguration);
			final TallyComponentFilesService tamperedConfigurationService = new TallyComponentFilesService(ballotBoxServiceMock,
					evotingConfigServiceMock, tallyComponentVotesService, tallyComponentEch0222Service, electionEventContextPayloadServiceMock,
					electionEventContextPayloadSignatureService);

			final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class,
					() -> tamperedConfigurationService.generate(electionEventId));

			final Throwable rootCause = rootCauseOf(exception);
			assertEquals(IllegalStateException.class, rootCause.getClass());
			assertEquals(AUTHORIZATION_NAME_MISMATCH_MESSAGE.formatted(electionEventId, tamperedContext.getBallotBoxId(),
					tamperedAuthorization.getAuthorizationName(), tamperedContext.getVerificationCardSetDescription()), rootCause.getMessage());
		}

		@Test
		@DisplayName("a decrypted ballot box absent from the signed election event context is ignored")
		void decryptedBallotBoxAbsentFromSignedContextIgnored() {
			stubDecryptedBallotBoxIds(Stream.concat(signedBallotBoxIds().stream(), Stream.of(UNKNOWN_BALLOT_BOX_ID)).collect(toImmutableList()));
			final Delivery original = loadReferenceEch0222();

			assertDoesNotThrow(() -> tallyComponentFilesService.generate(electionEventId));
			final Delivery regenerated = tallyComponentEch0222Service.load(electionEventId);

			assertSameEch0222(original, regenerated);
		}

		@Test
		@DisplayName("an invalid election event context payload signature throws InvalidPayloadSignatureException and writes no eCH-0222")
		void invalidElectionEventContextSignature(
				@TempDir
				final Path isolatedOutputPath) throws IOException {

			final ElectionEventContextPayloadSignatureService rejectingSignatureServiceMock = mock(ElectionEventContextPayloadSignatureService.class);
			doThrow(new InvalidPayloadSignatureException(ElectionEventContextPayload.class, "[electionEventId: %s]".formatted(electionEventId)))
					.when(rejectingSignatureServiceMock).verify(electionEventId, electionEventContextPayload);

			final TallyComponentFilesService rejectingService = isolatedService(new IsolatedTallyPathResolver(isolatedOutputPath),
					rejectingSignatureServiceMock);

			final InvalidPayloadSignatureException exception = assertThrowsExactly(InvalidPayloadSignatureException.class,
					() -> rejectingService.generate(electionEventId));

			assertEquals(INVALID_SIGNATURE_MESSAGE.formatted(electionEventId), exception.getMessage());
			verifyNoInteractions(ballotBoxServiceMock);
			assertNoEch0222Written(isolatedOutputPath);
		}

		@Test
		@DisplayName("a ballot box of the signed election event context not decrypted throws IllegalStateException and writes no eCH-0222")
		void ballotBoxNotDecrypted(
				@TempDir
				final Path isolatedOutputPath) throws IOException {

			final String notDecryptedBallotBoxId = verificationCardSetContexts.getFirst().getBallotBoxId();
			stubDecryptedBallotBoxIds(signedBallotBoxIds().stream()
					.filter(ballotBoxId -> !ballotBoxId.equals(notDecryptedBallotBoxId))
					.collect(toImmutableList()));

			final TallyComponentFilesService isolatedTallyComponentFilesService = isolatedService(
					new IsolatedTallyPathResolver(isolatedOutputPath), electionEventContextPayloadSignatureService);

			final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class,
					() -> isolatedTallyComponentFilesService.generate(electionEventId));

			assertEquals(BALLOT_BOX_NOT_DECRYPTED_MESSAGE.formatted(electionEventId, List.of(notDecryptedBallotBoxId)), exception.getMessage());
			assertNoEch0222Written(isolatedOutputPath);
		}

		@Test
		@DisplayName("several ballot boxes not decrypted throws IllegalStateException listing all of them sorted")
		void severalBallotBoxesNotDecrypted() {
			final String decryptedBallotBoxId = verificationCardSetContexts.getLast().getBallotBoxId();
			stubDecryptedBallotBoxIds(ImmutableList.of(decryptedBallotBoxId));

			final List<String> expectedMissingBallotBoxIds = signedBallotBoxIds().stream()
					.filter(ballotBoxId -> !ballotBoxId.equals(decryptedBallotBoxId))
					.sorted()
					.toList();

			final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class,
					() -> tallyComponentFilesService.generate(electionEventId));

			assertEquals(BALLOT_BOX_NOT_DECRYPTED_MESSAGE.formatted(electionEventId, expectedMissingBallotBoxIds), exception.getMessage());
		}

		@Test
		@DisplayName("a decrypted ballot box without tally component votes payload throws IllegalStateException and writes no eCH-0222")
		void missingTallyComponentVotesPayload(
				@TempDir
				final Path isolatedOutputPath) throws IOException {

			final String ballotBoxIdWithoutVotes = verificationCardSetContexts.getFirst().getBallotBoxId();

			final TallyComponentFilesService isolatedTallyComponentFilesService = isolatedService(
					new IsolatedTallyPathResolver(isolatedOutputPath, ImmutableList.of(ballotBoxIdWithoutVotes)),
					electionEventContextPayloadSignatureService);

			final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class,
					() -> isolatedTallyComponentFilesService.generate(electionEventId));

			final Throwable rootCause = rootCauseOf(exception);
			assertEquals(IllegalStateException.class, rootCause.getClass());
			assertEquals(VOTES_PAYLOAD_NOT_PRESENT_MESSAGE.formatted(electionEventId, ballotBoxIdWithoutVotes), rootCause.getMessage());
			assertNoEch0222Written(isolatedOutputPath);
		}

		@Test
		@DisplayName("null parameter throws NullPointerException")
		void nullParams() {
			assertThrowsExactly(NullPointerException.class, () -> tallyComponentFilesService.generate(null));
		}
	}

	@Nested
	@DisplayName("copyToOutput called with")
	class CopyToOutputTest {

		@Test
		@DisplayName("null parameter throws NullPointerException")
		void nullParams() {
			assertThrowsExactly(NullPointerException.class, () -> tallyComponentFilesService.copyToOutput(null));
		}
	}
}
