/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.process;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.securedatamanager.shared.Constants.CONFIG_FILE_NAME_ELECTION_EVENT_CONTEXT_PAYLOAD;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SignatureException;
import java.util.Objects;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.evotinglibraries.direct.trust.SignatureKeystoreFactory;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.common.ChannelSecurityContextData;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.shared.KeystoreRepository;

@DisplayName("ElectionEventContextPayloadSignatureService")
class ElectionEventContextPayloadSignatureServiceTest {

	private static final String NULL_SIGNATURE_MESSAGE = "The signature of the election event context payload is null. [electionEventId: %s]";
	private static final String VERIFICATION_FAILED_MESSAGE = "Could not verify the signature of the election event context. [electionEventId: %s]";
	private static final String INVALID_SIGNATURE_MESSAGE = "Signature of payload ElectionEventContextPayload is invalid. [electionEventId: %s]";
	private static final String ELECTION_EVENT_ID_MISMATCH_MESSAGE =
			"The election event id of the election event context payload does not match the given election event id. [electionEventId: %s, electionEventContextPayloadElectionEventId: %s]";

	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();
	@SuppressWarnings("unchecked")
	private static final SignatureKeystore<Alias> signatureKeystoreMock = mock(SignatureKeystore.class);

	private static Path testFolderPath;
	private static ElectionEventContextPayloadSignatureService electionEventContextPayloadSignatureService;
	private static ElectionEventContextPayloadSignatureService realKeystoreSignatureService;

	@BeforeAll
	static void setUpAll() throws URISyntaxException, IOException {
		testFolderPath = Paths.get(Objects.requireNonNull(ElectionEventContextPayloadSignatureServiceTest.class.getResource("/")).toURI());

		final KeystoreRepository keystoreRepository = new KeystoreRepository(testFolderPath.resolve("local_direct_trust_keystore_sdm_tally.p12"),
				testFolderPath.resolve("local_direct_trust_pw_sdm_tally.txt"), Alias.SDM_TALLY, "direct_trust_keystore_sdm_",
				"direct_trust_pw_sdm_");
		final SignatureKeystore<Alias> signatureKeystore = SignatureKeystoreFactory.createSignatureKeystore(keystoreRepository.getKeyStore(),
				keystoreRepository.getKeystorePassword(), keystoreRepository.getKeystoreAlias());

		electionEventContextPayloadSignatureService = new ElectionEventContextPayloadSignatureService(signatureKeystoreMock);
		realKeystoreSignatureService = new ElectionEventContextPayloadSignatureService(signatureKeystore);
	}

	private static ElectionEventContextPayload payloadWithFirstBallotBoxTestFlagFlipped(final ElectionEventContextPayload electionEventContextPayload) {
		final ElectionEventContext source = electionEventContextPayload.getElectionEventContext();
		final VerificationCardSetContext first = source.verificationCardSetContexts().getFirst();
		final VerificationCardSetContext flipped = new VerificationCardSetContext.Builder()
				.setVerificationCardSetId(first.getVerificationCardSetId())
				.setVerificationCardSetAlias(first.getVerificationCardSetAlias())
				.setVerificationCardSetDescription(first.getVerificationCardSetDescription())
				.setBallotBoxId(first.getBallotBoxId())
				.setBallotBoxStartTime(first.getBallotBoxStartTime())
				.setBallotBoxFinishTime(first.getBallotBoxFinishTime())
				.setTestBallotBox(!first.isTestBallotBox())
				.setNumberOfEligibleVoters(first.getNumberOfEligibleVoters())
				.setGracePeriod(first.getGracePeriod())
				.setPrimesMappingTable(first.getPrimesMappingTable())
				.setElectoralModelContext(first.getElectoralModelContext())
				.build();

		final ElectionEventContext altered = new ElectionEventContext(source.electionEventId(), source.electionEventAlias(),
				source.electionEventDescription(),
				source.verificationCardSetContexts().stream()
						.map(context -> context.equals(first) ? flipped : context)
						.collect(toImmutableList()),
				source.startTime(), source.finishTime(), source.maximumNumberOfVotingOptions(), source.maximumNumberOfSelections(),
				source.maximumNumberOfWriteInsPlusOne(), source.presentationGroups());

		return new ElectionEventContextPayload(electionEventContextPayload.getEncryptionGroup(), electionEventContextPayload.getSeed(),
				electionEventContextPayload.getSmallPrimes(), altered, electionEventContextPayload.getTenantId(),
				electionEventContextPayload.getSignature());
	}

	@Nested
	@DisplayName("verify called with")
	class VerifyTest {

		private ElectionEventContextPayload electionEventContextPayload;
		private String electionEventId;
		private Hashable additionalContextData;
		private ImmutableByteArray signatureContents;

		@BeforeEach
		void setUp() {
			reset(signatureKeystoreMock);

			electionEventContextPayload = DomainJsonMapper.getNewInstance().readValue(
					testFolderPath.resolve(CONFIG_FILE_NAME_ELECTION_EVENT_CONTEXT_PAYLOAD).toFile(), ElectionEventContextPayload.class);
			electionEventId = electionEventContextPayload.getElectionEventContext().electionEventId();
			additionalContextData = ChannelSecurityContextData.electionEventContext(electionEventId);
			signatureContents = electionEventContextPayload.getSignature().signatureContents();
		}

		@Test
		@DisplayName("null parameters throws NullPointerException")
		void nullParams() {
			assertAll(
					() -> assertThrowsExactly(NullPointerException.class,
							() -> electionEventContextPayloadSignatureService.verify(null, electionEventContextPayload)),
					() -> assertThrowsExactly(NullPointerException.class, () -> electionEventContextPayloadSignatureService.verify(electionEventId, null))
			);
		}

		@Test
		@DisplayName("a valid signature does not throw and verifies against the setup component configuration alias")
		void validSignature() throws SignatureException {
			when(signatureKeystoreMock.verifySignature(Alias.SDM_CONFIG, electionEventContextPayload, additionalContextData, signatureContents))
					.thenReturn(true);

			assertDoesNotThrow(() -> electionEventContextPayloadSignatureService.verify(electionEventId, electionEventContextPayload));

			verify(signatureKeystoreMock).verifySignature(Alias.SDM_CONFIG, electionEventContextPayload, additionalContextData, signatureContents);
		}

		@Test
		@DisplayName("a valid signature verified with the real keystore does not throw")
		void validSignatureRealKeystore() {
			assertDoesNotThrow(() -> realKeystoreSignatureService.verify(electionEventId, electionEventContextPayload));
		}

		@Test
		@DisplayName("a payload whose signed content was altered throws InvalidPayloadSignatureException")
		void alteredSignedContent() {
			final ElectionEventContextPayload alteredPayload = payloadWithFirstBallotBoxTestFlagFlipped(electionEventContextPayload);

			final InvalidPayloadSignatureException exception = assertThrowsExactly(InvalidPayloadSignatureException.class,
					() -> realKeystoreSignatureService.verify(electionEventId, alteredPayload));

			assertEquals(INVALID_SIGNATURE_MESSAGE.formatted(electionEventId), exception.getMessage());
		}

		@Test
		@DisplayName("an invalid signature throws InvalidPayloadSignatureException")
		void invalidSignature() throws SignatureException {
			when(signatureKeystoreMock.verifySignature(Alias.SDM_CONFIG, electionEventContextPayload, additionalContextData, signatureContents))
					.thenReturn(false);

			final InvalidPayloadSignatureException exception = assertThrowsExactly(InvalidPayloadSignatureException.class,
					() -> electionEventContextPayloadSignatureService.verify(electionEventId, electionEventContextPayload));

			assertEquals(INVALID_SIGNATURE_MESSAGE.formatted(electionEventId), exception.getMessage());
		}

		@Test
		@DisplayName("a signature that cannot be verified throws IllegalStateException")
		void signatureVerificationFails() throws SignatureException {
			when(signatureKeystoreMock.verifySignature(Alias.SDM_CONFIG, electionEventContextPayload, additionalContextData, signatureContents))
					.thenThrow(new SignatureException());

			final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class,
					() -> electionEventContextPayloadSignatureService.verify(electionEventId, electionEventContextPayload));

			assertEquals(VERIFICATION_FAILED_MESSAGE.formatted(electionEventId), exception.getMessage());
		}

		@Test
		@DisplayName("an unsigned payload throws IllegalStateException")
		void unsignedPayload() {
			final ElectionEventContextPayload unsignedPayload = new ElectionEventContextPayload(electionEventContextPayload.getEncryptionGroup(),
					electionEventContextPayload.getSeed(), electionEventContextPayload.getSmallPrimes(),
					electionEventContextPayload.getElectionEventContext(), electionEventContextPayload.getTenantId());

			final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class,
					() -> electionEventContextPayloadSignatureService.verify(electionEventId, unsignedPayload));

			assertEquals(NULL_SIGNATURE_MESSAGE.formatted(electionEventId), exception.getMessage());
			verifyNoInteractions(signatureKeystoreMock);
		}

		@Test
		@DisplayName("an election event id not matching the payload throws IllegalArgumentException without verifying the signature")
		void electionEventIdMismatch() {
			final String otherElectionEventId = uuidGenerator.generate();

			final IllegalArgumentException exception = assertThrowsExactly(IllegalArgumentException.class,
					() -> electionEventContextPayloadSignatureService.verify(otherElectionEventId, electionEventContextPayload));

			assertEquals(ELECTION_EVENT_ID_MISMATCH_MESSAGE.formatted(otherElectionEventId, electionEventId), exception.getMessage());
			verifyNoInteractions(signatureKeystoreMock);
		}

		@Test
		@DisplayName("an invalid election event id throws FailedValidationException")
		void invalidElectionEventId() {
			assertThrowsExactly(FailedValidationException.class,
					() -> electionEventContextPayloadSignatureService.verify("invalidId", electionEventContextPayload));
		}
	}
}
