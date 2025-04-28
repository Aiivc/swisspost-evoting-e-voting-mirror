/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.protocol.tally.mixonline.disputeresolver;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap.toImmutableMap;
import static ch.post.it.evoting.cryptoprimitives.math.GroupVector.toGroupVector;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import java.util.function.Function;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.controlcomponent.process.CombinedPartiallyDecryptedPCCService;
import ch.post.it.evoting.controlcomponent.process.EncryptedVerifiableVoteService;
import ch.post.it.evoting.controlcomponent.process.HashedLVCCSharesService;
import ch.post.it.evoting.controlcomponent.process.VerificationCardSetEntity;
import ch.post.it.evoting.controlcomponent.process.VerificationCardSetService;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.domain.tally.disputeresolver.ExtractedConfirmedVerificationCard;
import ch.post.it.evoting.domain.tally.disputeresolver.ExtractedEncryptedVote;
import ch.post.it.evoting.domain.tally.disputeresolver.ExtractedPartiallyDecryptedPCC;
import ch.post.it.evoting.domain.voting.sendvote.PartiallyDecryptedEncryptedPCC;

/**
 * Implements the ExtractConfirmedVerificationCards algorithm used in case of dispute before the mixing phase.
 */
@Service
public class ExtractConfirmedVerificationCardsAlgorithm {

	private final VerificationCardSetService verificationCardSetService;
	private final HashedLVCCSharesService hashedLVCCSharesService;
	private final EncryptedVerifiableVoteService encryptedVerifiableVoteService;
	private final CombinedPartiallyDecryptedPCCService combinedPartiallyDecryptedPCCService;

	public ExtractConfirmedVerificationCardsAlgorithm(
			final VerificationCardSetService verificationCardSetService,
			final HashedLVCCSharesService hashedLVCCSharesService,
			final EncryptedVerifiableVoteService encryptedVerifiableVoteService,
			final CombinedPartiallyDecryptedPCCService combinedPartiallyDecryptedPCCService) {
		this.verificationCardSetService = verificationCardSetService;
		this.hashedLVCCSharesService = hashedLVCCSharesService;
		this.encryptedVerifiableVoteService = encryptedVerifiableVoteService;
		this.combinedPartiallyDecryptedPCCService = combinedPartiallyDecryptedPCCService;
	}

	/**
	 * Extract the confirmed verification cards for the given election event id.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @return the extracted confirmed verification cards as a map. The key is the verification card set id and the value is the list of
	 * {@link ExtractedConfirmedVerificationCard}.
	 * @throws IllegalArgumentException if {@code electionEventId} is not a valid UUID.
	 * @throws NullPointerException     if {@code electionEventId} is null.
	 */
	@SuppressWarnings("java:S117")
	public ImmutableMap<String, ImmutableList<ExtractedConfirmedVerificationCard>> extractConfirmedVerificationCards(final String electionEventId) {

		// Context.
		final String ee = validateUUID(electionEventId);

		// Operation.
		return verificationCardSetService.findAllByElectionEventId(ee)
				.stream()
				// Corresponds to ExtractVerificationCardSetIds(ee)
				.map(VerificationCardSetEntity::getVerificationCardSetId)
				// for i in [0, N_bb)
				.collect(toImmutableMap(Function.identity(), vcs_i ->
						encryptedVerifiableVoteService.getConfirmedVotes(vcs_i).stream()
								// for j in [0, N_C_bb)
								.map(confirmedVote -> {
									final String vc_id_j = confirmedVote.contextIds().verificationCardId();

									final ImmutableList<PartiallyDecryptedEncryptedPCC> combinedPartiallyDecryptedPCC = combinedPartiallyDecryptedPCCService.getCombinedPartiallyDecryptedPCC(
											vc_id_j);
									final GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> d_j = combinedPartiallyDecryptedPCC.stream()
											.map(PartiallyDecryptedEncryptedPCC::exponentiatedGammas)
											.collect(toGroupVector());

									final GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> pi_decPCC_j = combinedPartiallyDecryptedPCC.stream()
											.map(PartiallyDecryptedEncryptedPCC::exponentiationProofs)
											.collect(toGroupVector());

									final ExtractedPartiallyDecryptedPCC partiallyDecryptedPCC = new ExtractedPartiallyDecryptedPCC(d_j, pi_decPCC_j);

									final ElGamalMultiRecipientCiphertext E1 = confirmedVote.encryptedVote();
									final ElGamalMultiRecipientCiphertext E1_tilde = confirmedVote.exponentiatedEncryptedVote();
									final ElGamalMultiRecipientCiphertext E2 = confirmedVote.encryptedPartialChoiceReturnCodes();
									final ExtractedEncryptedVote encryptedVote = new ExtractedEncryptedVote(E1, E1_tilde, E2);

									final ImmutableList<String> hlVCC_id_vector = hashedLVCCSharesService.getHashedLVCCShares(vc_id_j);

									return new ExtractedConfirmedVerificationCard(vc_id_j, partiallyDecryptedPCC, encryptedVote, hlVCC_id_vector);
								})
								.collect(toImmutableList())
				));
	}
}
