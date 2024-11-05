/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.protocol.tally.mixonline;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.math.GroupVector.toGroupVector;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.controlcomponent.service.CombinedPartiallyDecryptedPCCService;
import ch.post.it.evoting.controlcomponent.service.ElectionEventContextService;
import ch.post.it.evoting.controlcomponent.service.EncryptedVerifiableVoteService;
import ch.post.it.evoting.controlcomponent.service.HashedLVCCSharesService;
import ch.post.it.evoting.controlcomponent.service.LVCCAllowListEntryService;
import ch.post.it.evoting.controlcomponent.service.SetupComponentPublicKeysService;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.domain.tally.disputeresolver.ExtractedVerificationCard;
import ch.post.it.evoting.domain.tally.disputeresolver.ExtractedVerificationCardSet;
import ch.post.it.evoting.domain.voting.sendvote.PartiallyDecryptedEncryptedPCC;
import ch.post.it.evoting.evotinglibraries.domain.common.EncryptedVerifiableVote;
import ch.post.it.evoting.evotinglibraries.domain.election.ControlComponentPublicKeys;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;

/**
 * Implements the ExtractBallotBoxes algorithm used in case of dispute before the mixing phase.
 */
@Service
public class ExtractBallotBoxesAlgorithm {

	private final ElectionEventContextService electionEventContextService;
	private final HashedLVCCSharesService hashedLVCCSharesService;
	private final LVCCAllowListEntryService lvccAllowListEntryService;
	private final EncryptedVerifiableVoteService encryptedVerifiableVoteService;
	private final SetupComponentPublicKeysService setupComponentPublicKeysService;
	private final CombinedPartiallyDecryptedPCCService combinedPartiallyDecryptedPCCService;

	public ExtractBallotBoxesAlgorithm(
			final ElectionEventContextService electionEventContextService,
			final HashedLVCCSharesService hashedLVCCSharesService,
			final LVCCAllowListEntryService lvccAllowListEntryService,
			final EncryptedVerifiableVoteService encryptedVerifiableVoteService,
			final SetupComponentPublicKeysService setupComponentPublicKeysService,
			final CombinedPartiallyDecryptedPCCService combinedPartiallyDecryptedPCCService) {
		this.electionEventContextService = electionEventContextService;
		this.hashedLVCCSharesService = hashedLVCCSharesService;
		this.lvccAllowListEntryService = lvccAllowListEntryService;
		this.encryptedVerifiableVoteService = encryptedVerifiableVoteService;
		this.setupComponentPublicKeysService = setupComponentPublicKeysService;
		this.combinedPartiallyDecryptedPCCService = combinedPartiallyDecryptedPCCService;
	}

	/**
	 * Extract the ballot boxes for the given election event id. The extracted ballot boxes only contain the confirmed encrypted votes.
	 *
	 * @param electionEventId the election event id.
	 * @return the extracted ballot boxes as a {@link ExtractBallotBoxesOutput}.
	 * @throws IllegalArgumentException if t{@code electionEventId} is not a valid UUID.
	 * @throws NullPointerException     if {@code electionEventId} is null.
	 */
	@SuppressWarnings("java:S117")
	public ExtractBallotBoxesOutput extractBallotBoxes(final String electionEventId) {
		final String ee = validateUUID(electionEventId);
		final ElectionEventContext electionEventContext = electionEventContextService.getElectionEventContext(ee);
		final GqGroup p_q_g = electionEventContext.encryptionGroup();
		final ElGamalMultiRecipientPublicKey EL_pk = setupComponentPublicKeysService.getElectionPublicKey(ee);
		final ElGamalMultiRecipientPublicKey pk_CCR = setupComponentPublicKeysService.getChoiceReturnCodesEncryptionPublicKey(ee);
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> pk_CCRj =
				setupComponentPublicKeysService.getCombinedControlComponentPublicKeys(ee).stream()
						.map(ControlComponentPublicKeys::ccrjChoiceReturnCodesEncryptionPublicKey)
						.collect(toGroupVector());

		final ImmutableList<ExtractedVerificationCardSet> verificationCardSets = electionEventContext.verificationCardSetContexts().stream()
				.map(verificationCardSetContext -> {
					final String vcs_id = verificationCardSetContext.getVerificationCardSetId();
					final PrimesMappingTable pTable = verificationCardSetContext.getPrimesMappingTable();
					final ImmutableList<String> L_lVCC = lvccAllowListEntryService.getLongVoteCastReturnCodes(vcs_id);

					// Retrieve confirmed votes for the verification card set.
					final ImmutableList<EncryptedVerifiableVote> L_confirmed = encryptedVerifiableVoteService.getConfirmedVotes(vcs_id);
					final ImmutableList<ExtractedVerificationCard> L_confirmed_extracted = L_confirmed.stream()
							.map(confirmedVote -> {
								final String vc_id = confirmedVote.contextIds().verificationCardId();

								final ImmutableList<PartiallyDecryptedEncryptedPCC> combinedPartiallyDecryptedPCC =
										combinedPartiallyDecryptedPCCService.getCombinedPartiallyDecryptedPCC(vc_id);
								final GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> d_j = combinedPartiallyDecryptedPCC.stream()
										.map(PartiallyDecryptedEncryptedPCC::exponentiatedGammas)
										.collect(toGroupVector());
								final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> pi_decPCC_j = combinedPartiallyDecryptedPCC.stream()
										.map(PartiallyDecryptedEncryptedPCC::exponentiationProofs)
										.collect(toGroupVector());

								final ElGamalMultiRecipientCiphertext E1 = confirmedVote.encryptedVote();
								final ElGamalMultiRecipientCiphertext E1_tilde = confirmedVote.exponentiatedEncryptedVote();
								final ElGamalMultiRecipientCiphertext E2 = confirmedVote.encryptedPartialChoiceReturnCodes();
								final ImmutableList<String> hlVCC_id_j = hashedLVCCSharesService.getHashedLVCCShares(vc_id);

								return new ExtractedVerificationCard(vc_id, d_j, pi_decPCC_j, E1, E1_tilde, E2, hlVCC_id_j);
							})
							.collect(toImmutableList());

					return new ExtractedVerificationCardSet(vcs_id, pTable, L_lVCC, L_confirmed_extracted);
				})
				.collect(toImmutableList());

		return new ExtractBallotBoxesOutput(p_q_g, ee, EL_pk, pk_CCR, pk_CCRj, verificationCardSets);
	}

}
