/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process.tally.disputeresolver;

import static ch.post.it.evoting.cryptoprimitives.hashing.HashFactory.createHash;
import static ch.post.it.evoting.domain.multitenancy.TenantConstants.TEST_TENANT_ID;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.TENANT_ID;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;

import java.security.SecureRandom;
import java.security.SignatureException;
import java.time.Instant;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import ch.post.it.evoting.controlcomponent.TestDatabaseCleanUpService;
import ch.post.it.evoting.controlcomponent.TestKeyStoreInitializer;
import ch.post.it.evoting.controlcomponent.commandmessaging.CommandId;
import ch.post.it.evoting.controlcomponent.commandmessaging.CommandService;
import ch.post.it.evoting.controlcomponent.commandmessaging.Context;
import ch.post.it.evoting.controlcomponent.process.BallotBoxService;
import ch.post.it.evoting.controlcomponent.process.ElectionEventEntity;
import ch.post.it.evoting.controlcomponent.process.ElectionEventService;
import ch.post.it.evoting.controlcomponent.process.VerificationCardSetEntity;
import ch.post.it.evoting.controlcomponent.process.VerificationCardSetService;
import ch.post.it.evoting.controlcomponent.process.tally.mixdecrypt.MixnetInitialCiphertextsRepository;
import ch.post.it.evoting.controlcomponent.process.tally.mixdecrypt.MixnetInitialCiphertextsService;
import ch.post.it.evoting.controlcomponent.protocol.tally.disputeresolver.UpdateConfirmedVotingCardsService;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.domain.tally.disputeresolver.DisputeResolverResolvedConfirmedVotesPayload;
import ch.post.it.evoting.domain.tally.disputeresolver.ResolvedConfirmedVote;
import ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextHolder;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.generators.PrimesMappingTableGenerator;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.ElectionEventContextPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixonline.GetMixnetInitialCiphertextsOutput;

/**
 * Verifies that the dispute resolution update deletes the tally state of affected ballot boxes, i.e. deletes the immutable
 * {@code MIXNET_INITIAL_CIPHERTEXTS} row and its exactly-once {@code GetMixnetInitialCiphertexts} command, so that the mix can be re-run from scratch
 * on the resolved list of confirmed votes as mandated by the specification (Section 6.2.4).
 */
@SpringBootTest
@ActiveProfiles({ "test", "dispute-resolution" })
@ContextConfiguration(initializers = TestKeyStoreInitializer.class)
@DisplayName("DisputeResolverUpdateService")
class DisputeResolverUpdateServiceIT {

	private static final String CORRELATION_ID = "correlation-id";
	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();

	@Autowired
	private DisputeResolverUpdateService disputeResolverUpdateService;

	@Autowired
	private ElectionEventService electionEventService;

	@Autowired
	private VerificationCardSetService verificationCardSetService;

	@Autowired
	private BallotBoxService ballotBoxService;

	@Autowired
	private MixnetInitialCiphertextsService mixnetInitialCiphertextsService;

	@Autowired
	private MixnetInitialCiphertextsRepository mixnetInitialCiphertextsRepository;

	@Autowired
	private CommandService commandService;

	@Autowired
	private ContextHolder contextHolder;

	@Autowired
	private TestDatabaseCleanUpService testDatabaseCleanUpService;

	@Value("${nodeID}")
	private int nodeId;

	@MockitoBean
	private SignatureKeystore<Alias> signatureKeystoreService;

	@MockitoBean
	private DisputeResolverValidationService disputeResolverValidationService;

	@MockitoBean
	private UpdateConfirmedVotingCardsService updateConfirmedVotingCardsService;

	private String electionEventId;
	private String verificationCardSetId;
	private String verificationCardId;
	private String ballotBoxId;
	private ElectionEventEntity electionEventEntity;
	private GqGroup encryptionGroup;
	private PrimesMappingTable primesMappingTable;

	@BeforeEach
	void setUp() throws SignatureException {
		contextHolder.setValue(TENANT_ID, TEST_TENANT_ID);

		electionEventId = uuidGenerator.generate();
		verificationCardSetId = uuidGenerator.generate();
		verificationCardId = uuidGenerator.generate();
		ballotBoxId = uuidGenerator.generate();

		primesMappingTable = new PrimesMappingTableGenerator().generate(5);
		encryptionGroup = primesMappingTable.getEncryptionGroup();

		// Save the election event, then a verification card set and ballot box whose first mix already produced their tally state.
		electionEventEntity = electionEventService.save(electionEventId, encryptionGroup);
		saveVerificationCardSetAndBallotBox(verificationCardSetId, ballotBoxId);
		simulateFirstMix(ballotBoxId);

		doReturn(true).when(signatureKeystoreService).verifySignature(any(), any(), any(), any());
		when(updateConfirmedVotingCardsService.updateConfirmedVotingCards(any(), any(), any())).thenReturn(true);
	}

	@AfterEach
	void cleanUp() {
		testDatabaseCleanUpService.cleanUp();
	}

	@Test
	@DisplayName("deletes the mixnet initial ciphertexts and command for the affected ballot box so the mix can be re-run")
	void updateDeletesMixnetInitialCiphertextsAndCommandForAffectedBallotBox() {

		// Given a first mix already produced the immutable mixnet row and its exactly-once command.
		assertTrue(mixnetInitialCiphertextsRepository.findByElectionEventIdAndBallotBoxId(electionEventId, ballotBoxId).isPresent());
		assertEquals(1, commandService.findSemanticallyIdenticalCommand(getMixnetInitialCiphertextsCommandId(ballotBoxId)).size());

		// The resolved confirmed vote references the affected verification card set, triggering a reset of its ballot box.
		final DisputeResolverResolvedConfirmedVotesPayload payload = signedPayload(
				ImmutableList.of(resolvedConfirmedVote(verificationCardId, verificationCardSetId)));

		// When the dispute resolution update runs.
		disputeResolverUpdateService.update(electionEventId, payload);

		// Then the stale mixnet row and its exactly-once command must be removed so GetMixnetInitialCiphertexts can be re-run from scratch.
		assertTrue(mixnetInitialCiphertextsRepository.findByElectionEventIdAndBallotBoxId(electionEventId, ballotBoxId).isEmpty());
		assertEquals(0, commandService.findSemanticallyIdenticalCommand(getMixnetInitialCiphertextsCommandId(ballotBoxId)).size());
	}

	@Test
	@DisplayName("deletes tally state of multiple ballot boxes when multiple verification card sets are in the payload")
	void updateDeletesTallyStateOfMultipleBallotBoxes() {
		// Given a second verification card set / ballot box that also underwent a first mix.
		final String vcsId2 = uuidGenerator.generate();
		final String bbId2 = uuidGenerator.generate();
		final String vcId2 = uuidGenerator.generate();
		saveVerificationCardSetAndBallotBox(vcsId2, bbId2);
		simulateFirstMix(bbId2);

		final DisputeResolverResolvedConfirmedVotesPayload payload = signedPayload(ImmutableList.of(
				resolvedConfirmedVote(verificationCardId, verificationCardSetId),
				resolvedConfirmedVote(vcId2, vcsId2)));

		// When
		disputeResolverUpdateService.update(electionEventId, payload);

		// Then both ballot boxes have their tally state deleted.
		assertTrue(mixnetInitialCiphertextsRepository.findByElectionEventIdAndBallotBoxId(electionEventId, ballotBoxId).isEmpty());
		assertEquals(0, commandService.findSemanticallyIdenticalCommand(getMixnetInitialCiphertextsCommandId(ballotBoxId)).size());
		assertTrue(mixnetInitialCiphertextsRepository.findByElectionEventIdAndBallotBoxId(electionEventId, bbId2).isEmpty());
		assertEquals(0, commandService.findSemanticallyIdenticalCommand(getMixnetInitialCiphertextsCommandId(bbId2)).size());
	}

	@Test
	@DisplayName("does not fail when a resolved ballot box was never mixed (no GetMixnetInitialCiphertexts command exists)")
	void updateDoesNotFailWhenAResolvedBallotBoxWasNeverMixed() {
		// Given: a second verification card set / ballot box that was never mixed (no row, no command).
		final String vcsId2 = uuidGenerator.generate();
		final String bbId2 = uuidGenerator.generate();
		final String vcId2 = uuidGenerator.generate();
		saveVerificationCardSetAndBallotBox(vcsId2, bbId2);
		// No simulateFirstMix(bbId2) → intentionally no tally state.

		final DisputeResolverResolvedConfirmedVotesPayload payload = signedPayload(ImmutableList.of(
				resolvedConfirmedVote(verificationCardId, verificationCardSetId),
				resolvedConfirmedVote(vcId2, vcsId2)));

		// When / Then — must succeed without throwing (the never-mixed BB is simply skipped).
		assertDoesNotThrow(() -> disputeResolverUpdateService.update(electionEventId, payload));

		// The disputed ballot box, whose first mix produced a tally state, is still reset.
		assertTrue(mixnetInitialCiphertextsRepository.findByElectionEventIdAndBallotBoxId(electionEventId, ballotBoxId).isEmpty());
		assertEquals(0, commandService.findSemanticallyIdenticalCommand(getMixnetInitialCiphertextsCommandId(ballotBoxId)).size());
	}

	@Test
	@DisplayName("does not reset an already-mixed ballot box that is not disputed")
	void updateDoesNotResetAnAlreadyMixedNonDisputedBallotBox() {
		// Given: a second verification card set / ballot box that completed mixing (mixed=true).
		final String vcsId2 = uuidGenerator.generate();
		final String bbId2 = uuidGenerator.generate();
		final String vcId2 = uuidGenerator.generate();
		saveVerificationCardSetAndBallotBox(vcsId2, bbId2);
		simulateFirstMix(bbId2);
		ballotBoxService.setMixed(bbId2);

		// The payload contains votes from BOTH verification card sets (the disputed one + the already-mixed one).
		final DisputeResolverResolvedConfirmedVotesPayload payload = signedPayload(ImmutableList.of(
				resolvedConfirmedVote(verificationCardId, verificationCardSetId),
				resolvedConfirmedVote(vcId2, vcsId2)));

		// When
		disputeResolverUpdateService.update(electionEventId, payload);

		// Then the disputed (not yet mixed) ballot box is reset.
		assertTrue(mixnetInitialCiphertextsRepository.findByElectionEventIdAndBallotBoxId(electionEventId, ballotBoxId).isEmpty());
		assertEquals(0, commandService.findSemanticallyIdenticalCommand(getMixnetInitialCiphertextsCommandId(ballotBoxId)).size());

		// But the already-mixed ballot box retains its tally state — it must NOT be touched.
		assertTrue(mixnetInitialCiphertextsRepository.findByElectionEventIdAndBallotBoxId(electionEventId, bbId2).isPresent(),
				"Already-mixed BB must retain its MIXNET_INITIAL_CIPHERTEXTS row");
		assertEquals(1, commandService.findSemanticallyIdenticalCommand(getMixnetInitialCiphertextsCommandId(bbId2)).size(),
				"Already-mixed BB must retain its GetMixnetInitialCiphertexts command");
	}

	private CommandId getMixnetInitialCiphertextsCommandId(final String bbId) {
		return CommandId.builder()
				.contextId(String.join("-", electionEventId, bbId))
				.context(Context.MIXING_TALLY_GET_MIXNET_INITIAL_CIPHERTEXTS.toString())
				.correlationId(CORRELATION_ID)
				.nodeId(nodeId)
				.build();
	}

	private void saveVerificationCardSetAndBallotBox(final String vcsId, final String bbId) {
		final VerificationCardSetEntity verificationCardSetEntity = new VerificationCardSetEntity.Builder()
				.setVerificationCardSetId(vcsId)
				.setVerificationCardSetAlias("alias-" + vcsId)
				.setVerificationCardSetDescription("Description " + vcsId)
				.setElectoralModelContext(ElectionEventContextPayloadGenerator.generateElectoralModelContext())
				.setElectionEventEntity(electionEventEntity)
				.build();
		verificationCardSetService.save(verificationCardSetEntity);
		ballotBoxService.save(bbId, vcsId, LocalDateTimeUtils.now().minusDays(1), LocalDateTimeUtils.now().plusDays(5), false, 10, 900,
				primesMappingTable);
	}

	private void simulateFirstMix(final String bbId) {
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> ciphertexts = new ElGamalGenerator(encryptionGroup)
				.genRandomCiphertextVector(1, 1);
		final String encryptedConfirmedVotesHash = BaseEncodingFactory.createBase64()
				.base64Encode(createHash().recursiveHash(HashableString.from("stale-encrypted-confirmed-votes-hash-" + bbId)));
		mixnetInitialCiphertextsService.save(electionEventId, bbId, new GetMixnetInitialCiphertextsOutput(encryptedConfirmedVotesHash, ciphertexts));

		final byte[] randomHashBytes = new byte[32];
		new SecureRandom().nextBytes(randomHashBytes);
		final ImmutableByteArray randomHash = new ImmutableByteArray(randomHashBytes);
		commandService.save(getMixnetInitialCiphertextsCommandId(bbId), randomHash, Instant.now(), randomHash, randomHash, Instant.now());
	}

	private DisputeResolverResolvedConfirmedVotesPayload signedPayload(final ImmutableList<ResolvedConfirmedVote> resolvedConfirmedVotes) {
		final DisputeResolverResolvedConfirmedVotesPayload payload = new DisputeResolverResolvedConfirmedVotesPayload(electionEventId,
				resolvedConfirmedVotes);
		payload.setSignature(new CryptoPrimitivesSignature(ImmutableByteArray.EMPTY));
		return payload;
	}

	private static ResolvedConfirmedVote resolvedConfirmedVote(final String vcId, final String vcsId) {
		return new ResolvedConfirmedVote(vcId, vcsId, generateHashedLongVoteCastReturnCodeShares());
	}

	private static ImmutableList<String> generateHashedLongVoteCastReturnCodeShares() {
		return ImmutableList.of(
				generateBase64Hash("share-1"),
				generateBase64Hash("share-2"),
				generateBase64Hash("share-3"),
				generateBase64Hash("share-4"));
	}

	private static String generateBase64Hash(final String input) {
		return BaseEncodingFactory.createBase64().base64Encode(createHash().recursiveHash(HashableString.from(input)));
	}
}
