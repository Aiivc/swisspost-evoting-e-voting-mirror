/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.protocol.tally.mixonline.disputeresolver;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.controlcomponent.process.CombinedPartiallyDecryptedPCCService;
import ch.post.it.evoting.controlcomponent.process.ElectionEventEntity;
import ch.post.it.evoting.controlcomponent.process.EncryptedVerifiableVoteService;
import ch.post.it.evoting.controlcomponent.process.HashedLVCCSharesService;
import ch.post.it.evoting.controlcomponent.process.VerificationCardSetEntity;
import ch.post.it.evoting.controlcomponent.process.VerificationCardSetService;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.domain.generators.ControlComponentBallotBoxPayloadGenerator;
import ch.post.it.evoting.domain.generators.ControlComponentPartialDecryptPayloadGenerator;
import ch.post.it.evoting.domain.voting.sendvote.ControlComponentPartialDecryptPayload;
import ch.post.it.evoting.domain.voting.sendvote.PartiallyDecryptedEncryptedPCC;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.common.EncryptedVerifiableVote;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.ElectionEventContextPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.tally.ControlComponentBallotBoxPayload;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("An ExtractConfirmedVerificationCardsAlgorithm with")
class ExtractConfirmedVerificationCardsAlgorithmTest {

	private static final VerificationCardSetService verificationCardSetService = mock(VerificationCardSetService.class);
	private static final HashedLVCCSharesService hashedLVCCSharesService = mock(HashedLVCCSharesService.class);
	private static final EncryptedVerifiableVoteService encryptedVerifiableVoteService = mock(EncryptedVerifiableVoteService.class);
	private static final CombinedPartiallyDecryptedPCCService combinedPartiallyDecryptedPCCService = mock(CombinedPartiallyDecryptedPCCService.class);

	private static String electionEventId;
	private static ExtractConfirmedVerificationCardsAlgorithm extractConfirmedVerificationCardsAlgorithm;

	@BeforeAll
	static void setUpAll() {
		extractConfirmedVerificationCardsAlgorithm = new ExtractConfirmedVerificationCardsAlgorithm(verificationCardSetService,
				hashedLVCCSharesService, encryptedVerifiableVoteService, combinedPartiallyDecryptedPCCService);

		electionEventId = UUIDGenerator.getInstance().generate();

		mockDB();
	}

	@Test
	@DisplayName("valid parameter does not throw")
	void validParamDoesNotThrow() {
		assertDoesNotThrow(() -> extractConfirmedVerificationCardsAlgorithm.extractConfirmedVerificationCards(electionEventId));
	}

	@Test
	@DisplayName("null election event id throws NullPointerException")
	void nullElectionEventIdThrows() {
		assertThrows(NullPointerException.class, () -> extractConfirmedVerificationCardsAlgorithm.extractConfirmedVerificationCards(null));
	}

	@Test
	@DisplayName("non UUID election event id throws FailedValidationException")
	void nonUUIDElectionEventIdThrows() {
		assertThrows(FailedValidationException.class, () -> extractConfirmedVerificationCardsAlgorithm.extractConfirmedVerificationCards("non-UUID"));
	}

	private static void mockDB() {
		// Create Verification Card Set Entities.
		final ElectionEventContextPayloadGenerator electionEventContextPayloadGenerator = new ElectionEventContextPayloadGenerator();
		final ElectionEventContext electionEventContext = electionEventContextPayloadGenerator.generate().getElectionEventContext();
		final GqGroup encryptionGroup = electionEventContext.encryptionGroup();
		final ElectionEventEntity electionEventEntity = new ElectionEventEntity(electionEventId, encryptionGroup);
		final ImmutableList<VerificationCardSetEntity> verificationCardSetEntities = electionEventContext.verificationCardSetContexts().stream()
				.map(verificationCardSetContext -> new VerificationCardSetEntity.Builder()
						.setVerificationCardSetId(verificationCardSetContext.getVerificationCardSetId())
						.setVerificationCardSetAlias(verificationCardSetContext.getVerificationCardSetAlias())
						.setVerificationCardSetDescription(verificationCardSetContext.getVerificationCardSetDescription())
						.setDomainsOfInfluence(verificationCardSetContext.getDomainsOfInfluence())
						.setElectionEventEntity(electionEventEntity)
						.build())
				.collect(toImmutableList());
		when(verificationCardSetService.findAllByElectionEventId(electionEventId)).thenReturn(verificationCardSetEntities);

		final ControlComponentBallotBoxPayloadGenerator controlComponentBallotBoxPayloadGenerator = new ControlComponentBallotBoxPayloadGenerator(
				encryptionGroup);
		final ControlComponentPartialDecryptPayloadGenerator controlComponentPartialDecryptPayloadGenerator = new ControlComponentPartialDecryptPayloadGenerator(
				encryptionGroup);
		final Random random = RandomFactory.createRandom();
		final Base64Alphabet base64Alphabet = Base64Alphabet.getInstance();
		electionEventContext.verificationCardSetContexts().forEach(
				verificationCardSetContext -> {
					// Create Confirmed Votes.
					final String verificationCardSetId = verificationCardSetContext.getVerificationCardSetId();
					final ControlComponentBallotBoxPayload controlComponentBallotBoxPayload = controlComponentBallotBoxPayloadGenerator.generate(
									electionEventId, verificationCardSetContext.getBallotBoxId(), electionEventContext.maximumNumberOfSelections(),
									electionEventContext.maximumNumberOfWriteInsPlusOne())
							.getFirst();
					when(encryptedVerifiableVoteService.getConfirmedVotes(verificationCardSetId)).thenReturn(
							controlComponentBallotBoxPayload.getConfirmedEncryptedVotes());

					controlComponentBallotBoxPayload.getConfirmedEncryptedVotes().stream()
							.map(EncryptedVerifiableVote::contextIds)
							.forEach(contextIds -> {
										// Create Combined Partially Decrypted PCC.
										final String verificationCardId = contextIds.verificationCardId();
										final ImmutableList<PartiallyDecryptedEncryptedPCC> combinedPartiallyDecryptedPCC = controlComponentPartialDecryptPayloadGenerator.generate(
														contextIds, electionEventContext.maximumNumberOfSelections()).stream()
												.map(ControlComponentPartialDecryptPayload::getPartiallyDecryptedEncryptedPCC)
												.collect(toImmutableList());
										when(combinedPartiallyDecryptedPCCService.getCombinedPartiallyDecryptedPCC(verificationCardId))
												.thenReturn(combinedPartiallyDecryptedPCC);

										// Create Hashed LVCC Shares.
										final ImmutableList<String> hashedLongVoteCastReturnCodeShares = ControlComponentNode.ids().stream()
												.map(j -> random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, base64Alphabet))
												.collect(ImmutableList.toImmutableList());
										when(hashedLVCCSharesService.getHashedLVCCShares(verificationCardId)).thenReturn(hashedLongVoteCastReturnCodeShares);
									}
							);
				}
		);
	}
}