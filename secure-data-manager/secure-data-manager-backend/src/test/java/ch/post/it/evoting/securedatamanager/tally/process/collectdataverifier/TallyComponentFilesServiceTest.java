/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.process.collectdataverifier;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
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
import java.security.SignatureException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;

import com.google.common.base.Throwables;
import com.google.common.collect.MoreCollectors;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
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
import ch.post.it.evoting.evotinglibraries.domain.common.ChannelSecurityContextData;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.channelsecurity.XMLSignatureService;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.securedatamanager.shared.Constants;
import ch.post.it.evoting.securedatamanager.shared.KeystoreRepository;
import ch.post.it.evoting.securedatamanager.shared.process.BallotBox;
import ch.post.it.evoting.securedatamanager.shared.process.BallotBoxService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventContextPayloadService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;
import ch.post.it.evoting.securedatamanager.shared.process.EvotingConfigService;
import ch.post.it.evoting.securedatamanager.shared.process.FileSystemService;
import ch.post.it.evoting.securedatamanager.tally.process.TallyComponentVotesFileRepository;
import ch.post.it.evoting.securedatamanager.tally.process.TallyComponentVotesService;
import ch.post.it.evoting.securedatamanager.tally.process.TallyPathResolver;

@DisplayName("TallyComponentFilesService")
@ExtendWith(MockitoExtension.class)
class TallyComponentFilesServiceTest {

	private static final String TAMPER_SUFFIX = "_tampered";
	private static final String UNKNOWN_DESCRIPTION = "unknownAuthorizationName";
	private static final String UNKNOWN_BALLOT_BOX_ID = "0123456789ABCDEF0123456789ABCDEF";
	private static final String DECOY_AUTHORIZATION_IDENTIFICATION = "11111111-2222-3333-4444-555555555555";
	private static final String AUTHORIZATION_NAME_MISMATCH_MESSAGE =
			"The authorization name does not match the verification card set description of the signed election event context. [electionEventId: %s, ballotBoxId: %s, authorizationName: %s, verificationCardSetDescription: %s]";
	private static final String BALLOT_BOX_DESCRIPTION_MISMATCH_MESSAGE =
			"The ballot box description does not match the signed verification card set description. [electionEventId: %s, ballotBoxId: %s, ballotBoxDescription: %s, verificationCardSetDescription: %s]";
	private static final String INVALID_SIGNATURE_MESSAGE =
			"Signature of payload ElectionEventContextPayload is invalid. [electionEventId: %s]";
	private static final String BALLOT_BOX_NOT_DECRYPTED_MESSAGE =
			"Some ballot boxes of the signed election event context are not decrypted. [electionEventId: %s, missingBallotBoxIds: %s]";

	private static final String DECRYPTED_STATUS = BallotBoxStatus.DECRYPTED.name();
	private static final String NOT_DECRYPTED_STATUS = BallotBoxStatus.MIXED.name();
	private static final String DECRYPTING_STATUS = BallotBoxStatus.DECRYPTING.name();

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
	private static SignatureKeystore<Alias> signatureKeystoreService;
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
		signatureKeystoreService = SignatureKeystoreFactory.createSignatureKeystore(keystoreRepository.getKeyStore(),
				keystoreRepository.getKeystorePassword(), keystoreRepository.getKeystoreAlias());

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
				tallyComponentEch0222Service, electionEventContextPayloadServiceMock, signatureKeystoreService);
	}

	private static EvotingConfigService newEvotingConfigService() {
		return new EvotingConfigService(electionEventServiceMock,
				new TallyEvotingConfigFileRepository(pathResolverTempMock, electionEventServiceMock, keystoreRepository, xmlSignatureService));
	}

	private static BallotBox ballotBox(final VerificationCardSetContext verificationCardSetContext, final String description) {
		return ballotBox(verificationCardSetContext, description, DECRYPTED_STATUS);
	}

	private static BallotBox ballotBox(final VerificationCardSetContext verificationCardSetContext, final String description,
			final String status) {
		return new BallotBox(verificationCardSetContext.getBallotBoxId(), description, verificationCardSetContext.getBallotBoxStartTime(),
				verificationCardSetContext.getBallotBoxFinishTime(), verificationCardSetContext.isTestBallotBox(),
				verificationCardSetContext.getGracePeriod(), status);
	}

	private static ImmutableList<BallotBox> ballotBoxesWithStatus(final VerificationCardSetContext downgradedContext, final String status) {
		return verificationCardSetContexts.stream()
				.map(verificationCardSetContext -> ballotBox(verificationCardSetContext,
						verificationCardSetContext.getVerificationCardSetDescription(),
						verificationCardSetContext.equals(downgradedContext) ? status : DECRYPTED_STATUS))
				.collect(toImmutableList());
	}

	private static ImmutableList<BallotBox> ballotBoxesWithout(final VerificationCardSetContext removedContext) {
		return ballotBoxes(verificationCardSetContexts.stream().filter(context -> !context.equals(removedContext)).toList(),
				VerificationCardSetContext::getVerificationCardSetDescription);
	}

	private static ImmutableList<BallotBox> ballotBoxes(final Function<VerificationCardSetContext, String> descriptionMapper) {
		return ballotBoxes(verificationCardSetContexts, descriptionMapper);
	}

	private static ImmutableList<BallotBox> ballotBoxes(final List<VerificationCardSetContext> contexts,
			final Function<VerificationCardSetContext, String> descriptionMapper) {
		return contexts.stream()
				.map(verificationCardSetContext -> ballotBox(verificationCardSetContext, descriptionMapper.apply(verificationCardSetContext)))
				.collect(toImmutableList());
	}

	private static void stubUncachedBallotBoxes(final ImmutableList<BallotBox> ballotBoxes) {
		when(ballotBoxServiceMock.getBallotBoxIds(electionEventId)).thenReturn(ballotBoxes.stream()
				.map(BallotBox::id)
				.collect(toImmutableList()));
		ballotBoxes.forEach(ballotBox -> when(ballotBoxServiceMock.getBallotBox(ballotBox.id())).thenReturn(ballotBox));
	}

	private static VerificationCardSetContext withTestBallotBox(final VerificationCardSetContext source, final boolean testBallotBox) {
		return new VerificationCardSetContext.Builder()
				.setVerificationCardSetId(source.getVerificationCardSetId())
				.setVerificationCardSetAlias(source.getVerificationCardSetAlias())
				.setVerificationCardSetDescription(source.getVerificationCardSetDescription())
				.setBallotBoxId(source.getBallotBoxId())
				.setBallotBoxStartTime(source.getBallotBoxStartTime())
				.setBallotBoxFinishTime(source.getBallotBoxFinishTime())
				.setTestBallotBox(testBallotBox)
				.setNumberOfEligibleVoters(source.getNumberOfEligibleVoters())
				.setGracePeriod(source.getGracePeriod())
				.setPrimesMappingTable(source.getPrimesMappingTable())
				.setElectoralModelContext(source.getElectoralModelContext())
				.build();
	}

	private static ElectionEventContextPayload payloadWith(final List<VerificationCardSetContext> contexts) {
		final ElectionEventContext source = electionEventContextPayload.getElectionEventContext();
		final ElectionEventContext electionEventContext = new ElectionEventContext(source.electionEventId(), source.electionEventAlias(),
				source.electionEventDescription(), contexts.stream().collect(toImmutableList()), source.startTime(), source.finishTime(),
				source.maximumNumberOfVotingOptions(), source.maximumNumberOfSelections(), source.maximumNumberOfWriteInsPlusOne(),
				source.presentationGroups());

		return new ElectionEventContextPayload(electionEventContextPayload.getEncryptionGroup(), electionEventContextPayload.getSeed(),
				electionEventContextPayload.getSmallPrimes(), electionEventContext, electionEventContextPayload.getTenantId(),
				electionEventContextPayload.getSignature());
	}

	private static Throwable rootCauseOf(final Throwable throwable) {
		return Throwables.getRootCause(throwable);
	}

	private static TallyComponentFilesService isolatedService(final TallyPathResolver isolatedPathResolver,
			final ElectionEventContextPayloadService payloadService, final SignatureKeystore<Alias> keystore) {
		return new TallyComponentFilesService(ballotBoxServiceMock, evotingConfigService,
				new TallyComponentVotesService(new TallyComponentVotesFileRepository(isolatedPathResolver, DomainJsonMapper.getNewInstance())),
				new TallyComponentEch0222Service(evotingConfigService,
						new TallyComponentEch0222FileRepository(fileSystemService, isolatedPathResolver, keystoreRepository, xmlSignatureService,
								seed)),
				payloadService, keystore);
	}

	private static void assertNoEch0222Written(final Path outputPath) throws IOException {
		try (final Stream<Path> producedFiles = Files.walk(outputPath)) {
			assertTrue(producedFiles.noneMatch(path -> path.getFileName().toString().equals(ech0222FileName)));
		}
	}

	private static Delivery loadReferenceEch0222() {
		return new TallyComponentEch0222Service(
				new EvotingConfigService(electionEventServiceMock,
						new TallyEvotingConfigFileRepository(pathResolverMock, electionEventServiceMock, keystoreRepository,
								xmlSignatureService)),
				new TallyComponentEch0222FileRepository(fileSystemService, pathResolverMock, keystoreRepository, xmlSignatureService, seed))
				.load(electionEventId);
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

		private IsolatedTallyPathResolver(final Path outputPath) throws IOException {
			super(testFolderPath, outputPath, outputPath);
			this.outputPath = outputPath;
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
			return testFolderPath.resolve(Constants.BALLOT_BOXES).resolve(ballotBoxId);
		}
	}

	@Nested
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	@DisplayName("generate called with")
	class GenerateTest {

		@BeforeEach
		void setUp() {
			reset(ballotBoxServiceMock);
			stubUncachedBallotBoxes(ballotBoxes(VerificationCardSetContext::getVerificationCardSetDescription));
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
					signatureKeystoreService);

			assertEquals(2, decoyConfiguration.getAuthorizations().getAuthorization().stream()
					.filter(authorizationType -> authorizationType.getAuthorizationName()
							.equals(selectedContext.getVerificationCardSetDescription()))
					.count());
			assertDoesNotThrow(() -> decoyConfigurationService.generate(electionEventId));
		}

		@ParameterizedTest(name = "a ballot box description tampered to \"{0}\" throws IllegalStateException")
		@MethodSource("tamperedDescriptions")
		void tamperedBallotBoxDescription(final String tamperedDescription) {
			final VerificationCardSetContext tamperedContext = verificationCardSetContexts.getFirst();
			stubUncachedBallotBoxes(ballotBoxes(verificationCardSetContext -> verificationCardSetContext.equals(tamperedContext)
					? tamperedDescription
					: verificationCardSetContext.getVerificationCardSetDescription()));

			final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class,
					() -> tallyComponentFilesService.generate(electionEventId));

			final Throwable rootCause = rootCauseOf(exception);
			assertEquals(IllegalStateException.class, rootCause.getClass());
			assertEquals(BALLOT_BOX_DESCRIPTION_MISMATCH_MESSAGE.formatted(electionEventId, tamperedContext.getBallotBoxId(), tamperedDescription,
					tamperedContext.getVerificationCardSetDescription()), rootCause.getMessage());
		}

		Stream<String> tamperedDescriptions() {
			return Stream.of(verificationCardSetContexts.get(1).getVerificationCardSetDescription(), UNKNOWN_DESCRIPTION);
		}

		@Test
		@DisplayName("two swapped ballot box descriptions throws IllegalStateException")
		void swappedBallotBoxDescriptions() {
			final VerificationCardSetContext first = verificationCardSetContexts.getFirst();
			final VerificationCardSetContext second = verificationCardSetContexts.get(1);
			stubUncachedBallotBoxes(ballotBoxes(swapDescriptions(first, second)));

			final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class,
					() -> tallyComponentFilesService.generate(electionEventId));

			final Throwable rootCause = rootCauseOf(exception);
			assertEquals(IllegalStateException.class, rootCause.getClass());
			assertTrue(swapMessages(first, second).contains(rootCause.getMessage()), rootCause.getMessage());
		}

		@Test
		@DisplayName("a test ballot box description swapped with a real one throws IllegalStateException and writes no eCH-0222")
		void swappedTestAndRealBallotBoxDescriptions(
				@TempDir
				final Path isolatedOutputPath) throws IOException, SignatureException {

			final VerificationCardSetContext testContext = withTestBallotBox(verificationCardSetContexts.getFirst(), true);
			final VerificationCardSetContext realContext = withTestBallotBox(verificationCardSetContexts.get(1), false);
			final List<VerificationCardSetContext> mixedContexts = List.of(testContext, realContext);
			final ElectionEventContextPayload mixedPayload = payloadWith(mixedContexts);

			final ElectionEventContextPayloadService mixedPayloadServiceMock = mock(ElectionEventContextPayloadService.class);
			when(mixedPayloadServiceMock.load(electionEventId)).thenReturn(mixedPayload);

			@SuppressWarnings("unchecked")
			final SignatureKeystore<Alias> mixedKeystoreMock = mock(SignatureKeystore.class);
			when(mixedKeystoreMock.verifySignature(Alias.SDM_CONFIG, mixedPayload, ChannelSecurityContextData.electionEventContext(electionEventId),
					mixedPayload.getSignature().signatureContents())).thenReturn(true);

			stubUncachedBallotBoxes(ballotBoxes(mixedContexts, swapDescriptions(testContext, realContext)));

			final TallyComponentFilesService mixedService = isolatedService(new IsolatedTallyPathResolver(isolatedOutputPath),
					mixedPayloadServiceMock,
					mixedKeystoreMock);

			final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class,
					() -> mixedService.generate(electionEventId));

			final Throwable rootCause = rootCauseOf(exception);
			assertEquals(IllegalStateException.class, rootCause.getClass());
			assertTrue(swapMessages(testContext, realContext).contains(rootCause.getMessage()), rootCause.getMessage());
			assertNoEch0222Written(isolatedOutputPath);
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
					signatureKeystoreService);

			final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class,
					() -> tamperedConfigurationService.generate(electionEventId));

			final Throwable rootCause = rootCauseOf(exception);
			assertEquals(IllegalStateException.class, rootCause.getClass());
			assertEquals(AUTHORIZATION_NAME_MISMATCH_MESSAGE.formatted(electionEventId, tamperedContext.getBallotBoxId(),
					tamperedAuthorization.getAuthorizationName(), tamperedContext.getVerificationCardSetDescription()), rootCause.getMessage());
		}

		@Test
		@DisplayName("a ballot box absent from the signed election event context throws NoSuchElementException")
		void ballotBoxIdAbsentFromSignedContext() {
			final VerificationCardSetContext knownContext = verificationCardSetContexts.getFirst();
			final BallotBox injectedBallotBox = new BallotBox(UNKNOWN_BALLOT_BOX_ID, knownContext.getVerificationCardSetDescription(),
					knownContext.getBallotBoxStartTime(), knownContext.getBallotBoxFinishTime(), knownContext.isTestBallotBox(),
					knownContext.getGracePeriod(), DECRYPTED_STATUS);
			stubUncachedBallotBoxes(Stream.concat(
							ballotBoxes(VerificationCardSetContext::getVerificationCardSetDescription).stream(), Stream.of(injectedBallotBox))
					.collect(toImmutableList()));

			assertThrowsExactly(NoSuchElementException.class, () -> tallyComponentFilesService.generate(electionEventId));
		}

		@Test
		@DisplayName("an invalid election event context payload signature throws InvalidPayloadSignatureException")
		void invalidElectionEventContextSignature() throws SignatureException {
			@SuppressWarnings("unchecked")
			final SignatureKeystore<Alias> rejectingKeystoreMock = mock(SignatureKeystore.class);
			when(rejectingKeystoreMock.verifySignature(any(), any(), any(), any())).thenReturn(false);

			final TallyComponentFilesService rejectingService = new TallyComponentFilesService(ballotBoxServiceMock, evotingConfigService,
					tallyComponentVotesService, tallyComponentEch0222Service, electionEventContextPayloadServiceMock, rejectingKeystoreMock);

			final InvalidPayloadSignatureException exception = assertThrowsExactly(InvalidPayloadSignatureException.class,
					() -> rejectingService.generate(electionEventId));

			assertEquals(INVALID_SIGNATURE_MESSAGE.formatted(electionEventId), exception.getMessage());
			verify(rejectingKeystoreMock).verifySignature(Alias.SDM_CONFIG, electionEventContextPayload,
					ChannelSecurityContextData.electionEventContext(electionEventId),
					electionEventContextPayload.getSignature().signatureContents());
		}

		@Test
		@DisplayName("a payload whose signed content was altered throws InvalidPayloadSignatureException")
		void alteredSignedPayloadFailsRealSignatureVerification() {
			final ElectionEventContextPayload alteredPayload = payloadWith(
					List.of(withTestBallotBox(verificationCardSetContexts.get(1), false)));

			final ElectionEventContextPayloadService alteredPayloadServiceMock = mock(ElectionEventContextPayloadService.class);
			when(alteredPayloadServiceMock.load(electionEventId)).thenReturn(alteredPayload);

			final TallyComponentFilesService alteredPayloadService = new TallyComponentFilesService(ballotBoxServiceMock, evotingConfigService,
					tallyComponentVotesService, tallyComponentEch0222Service, alteredPayloadServiceMock, signatureKeystoreService);

			final InvalidPayloadSignatureException exception = assertThrowsExactly(InvalidPayloadSignatureException.class,
					() -> alteredPayloadService.generate(electionEventId));

			assertEquals(INVALID_SIGNATURE_MESSAGE.formatted(electionEventId), exception.getMessage());
		}

		@Test
		@DisplayName("a tampered ballot box description throws IllegalStateException and writes no eCH-0222")
		void noEch0222FileProducedOnTamper(
				@TempDir
				final Path isolatedOutputPath) throws IOException {

			final VerificationCardSetContext tamperedContext = verificationCardSetContexts.getFirst();
			stubUncachedBallotBoxes(ballotBoxes(verificationCardSetContext -> verificationCardSetContext.equals(tamperedContext)
					? UNKNOWN_DESCRIPTION
					: verificationCardSetContext.getVerificationCardSetDescription()));

			final TallyComponentFilesService isolatedTallyComponentFilesService = isolatedService(
					new IsolatedTallyPathResolver(isolatedOutputPath),
					electionEventContextPayloadServiceMock, signatureKeystoreService);

			final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class,
					() -> isolatedTallyComponentFilesService.generate(electionEventId));

			final Throwable rootCause = rootCauseOf(exception);
			assertEquals(IllegalStateException.class, rootCause.getClass());
			assertEquals(BALLOT_BOX_DESCRIPTION_MISMATCH_MESSAGE.formatted(electionEventId, tamperedContext.getBallotBoxId(), UNKNOWN_DESCRIPTION,
					tamperedContext.getVerificationCardSetDescription()), rootCause.getMessage());
			assertNoEch0222Written(isolatedOutputPath);
		}

		@Test
		@DisplayName("a ballot box status downgraded from decrypted throws IllegalStateException and writes no eCH-0222")
		void ballotBoxDowngradedFromDecrypted(
				@TempDir
				final Path isolatedOutputPath) throws IOException {

			final VerificationCardSetContext suppressedContext = verificationCardSetContexts.getFirst();
			stubUncachedBallotBoxes(ballotBoxesWithStatus(suppressedContext, NOT_DECRYPTED_STATUS));

			final TallyComponentFilesService isolatedTallyComponentFilesService = isolatedService(
					new IsolatedTallyPathResolver(isolatedOutputPath),
					electionEventContextPayloadServiceMock, signatureKeystoreService);

			final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class,
					() -> isolatedTallyComponentFilesService.generate(electionEventId));

			assertEquals(BALLOT_BOX_NOT_DECRYPTED_MESSAGE.formatted(electionEventId, List.of(suppressedContext.getBallotBoxId())),
					exception.getMessage());
			assertNoEch0222Written(isolatedOutputPath);
		}

		@Test
		@DisplayName("a ballot box removed from the database dump throws IllegalStateException")
		void ballotBoxRemovedFromDatabaseDump() {
			final VerificationCardSetContext removedContext = verificationCardSetContexts.getFirst();
			stubUncachedBallotBoxes(ballotBoxesWithout(removedContext));

			final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class,
					() -> tallyComponentFilesService.generate(electionEventId));

			assertEquals(BALLOT_BOX_NOT_DECRYPTED_MESSAGE.formatted(electionEventId, List.of(removedContext.getBallotBoxId())),
					exception.getMessage());
		}

		@Test
		@DisplayName("a stale cached ballot box list regenerates the expected eCH-0222")
		void staleCachedBallotBoxList() {
			final Delivery original = loadReferenceEch0222();
			when(ballotBoxServiceMock.getBallotBoxes(electionEventId))
					.thenReturn(ballotBoxesWithStatus(verificationCardSetContexts.getFirst(), DECRYPTING_STATUS));
			stubUncachedBallotBoxes(ballotBoxes(VerificationCardSetContext::getVerificationCardSetDescription));

			assertDoesNotThrow(() -> tallyComponentFilesService.generate(electionEventId));
			final Delivery regenerated = tallyComponentEch0222Service.load(electionEventId);

			assertSameEch0222(original, regenerated);
		}

		@Test
		@DisplayName("a ballot box decrypted only in the cached list throws IllegalStateException and writes no eCH-0222")
		void ballotBoxDecryptedOnlyInCachedList(
				@TempDir
				final Path isolatedOutputPath) throws IOException {

			final VerificationCardSetContext decryptingContext = verificationCardSetContexts.getFirst();
			when(ballotBoxServiceMock.getBallotBoxes(electionEventId))
					.thenReturn(ballotBoxes(VerificationCardSetContext::getVerificationCardSetDescription));
			stubUncachedBallotBoxes(ballotBoxesWithStatus(decryptingContext, DECRYPTING_STATUS));

			final TallyComponentFilesService isolatedTallyComponentFilesService = isolatedService(
					new IsolatedTallyPathResolver(isolatedOutputPath),
					electionEventContextPayloadServiceMock, signatureKeystoreService);

			final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class,
					() -> isolatedTallyComponentFilesService.generate(electionEventId));

			assertEquals(BALLOT_BOX_NOT_DECRYPTED_MESSAGE.formatted(electionEventId, List.of(decryptingContext.getBallotBoxId())),
					exception.getMessage());
			assertNoEch0222Written(isolatedOutputPath);
		}

		@Test
		@DisplayName("null parameter throws NullPointerException")
		void nullParams() {
			assertThrowsExactly(NullPointerException.class, () -> tallyComponentFilesService.generate(null));
		}

		private Function<VerificationCardSetContext, String> swapDescriptions(final VerificationCardSetContext first,
				final VerificationCardSetContext second) {
			return verificationCardSetContext -> {
				if (verificationCardSetContext.equals(first)) {
					return second.getVerificationCardSetDescription();
				} else if (verificationCardSetContext.equals(second)) {
					return first.getVerificationCardSetDescription();
				} else {
					return verificationCardSetContext.getVerificationCardSetDescription();
				}
			};
		}

		private List<String> swapMessages(final VerificationCardSetContext first, final VerificationCardSetContext second) {
			return List.of(
					BALLOT_BOX_DESCRIPTION_MISMATCH_MESSAGE.formatted(electionEventId, first.getBallotBoxId(),
							second.getVerificationCardSetDescription(), first.getVerificationCardSetDescription()),
					BALLOT_BOX_DESCRIPTION_MISMATCH_MESSAGE.formatted(electionEventId, second.getBallotBoxId(),
							first.getVerificationCardSetDescription(), second.getVerificationCardSetDescription()));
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
