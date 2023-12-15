/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.protocol.voting.confirmvote;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.controlcomponent.domain.LongVoteCastReturnCodesAllowList;
import ch.post.it.evoting.controlcomponent.service.VerificationCardStateService;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.Base64;

/**
 * Implements the VerifyLVCCHash algorithm.
 */
@Service
@SuppressWarnings("java:S117")
public class VerifyLVCCHashAlgorithm {

	private final Hash hash;
	private final Base64 base64;
	private final VerificationCardStateService verificationCardStateService;

	public VerifyLVCCHashAlgorithm(
			final Hash hash,
			final Base64 base64,
			final VerificationCardStateService verificationCardStateService) {
		this.hash = hash;
		this.base64 = base64;
		this.verificationCardStateService = verificationCardStateService;
	}

	/**
	 * Verifies the long Vote Cast Return Code hash.
	 * <p>
	 * By contract the context ids are verified prior to calling this method.
	 * </p>
	 *
	 * @param context the {@link LVCCContext}. Not null.
	 * @param input   the {@link VerifyLVCCHashInput}. Not null.
	 * @return true if the hash is valid, false otherwise.
	 * @throws NullPointerException     if any input parameter is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>The length of the CCRj hashed long Vote Cast Return Code shares elements is not l_HB64.</li>
	 *                                      <li>The Long Vote Cast Return Codes allow list elements is not l_HB64.</li>
	 *                                  </ul>
	 */
	public boolean verifyLVCCHash(final LVCCContext context, final VerifyLVCCHashInput input) {
		checkNotNull(context);
		checkNotNull(input);

		// Context.
		final int j = context.nodeId();
		final String ee = context.electionEventId();
		final String vcs = context.verificationCardSetId();
		final int l_HB64 = context.getlHB64();

		// Input.
		final LongVoteCastReturnCodesAllowList L_lVCC = input.getLongVoteCastReturnCodesAllowList();
		final String h_lVCC_id_j = input.getCcrjHashedLongVoteCastReturnCode();
		final List<String> h_lVCC_id_j_hat = input.getOtherCCRsHashedLongVoteCastReturnCodes();
		final List<String> hlVCC_id = getOrderedhlVCC(j, h_lVCC_id_j, h_lVCC_id_j_hat);
		final String vc_id = input.getVerificationCardId();

		// Cross-checks.
		checkArgument(h_lVCC_id_j.length() == l_HB64,
				"The length of the CCRj hashed long Vote Cast Return Code shares elements and "
						+ "the Long Vote Cast Return Codes allow list elements must be equal to l_HB64. [l_HB64: %s]", l_HB64);

		//Require.
		// vc_id ∈ L_sentVotes,j.
		checkArgument(verificationCardStateService.isSentVote(vc_id),
				"The CCR_j did not compute the long Choice Return Code shares for the verification card. [vc_id: %s]", vc_id);
		// vc_id ∉ L_confirmedVotes,j
		checkArgument(verificationCardStateService.isNotConfirmedVote(vc_id),
				"The CCR_j did already confirm the long Choice Return Code shares for the verification card. [vc_id: %s]", vc_id);

		// Operation
		final HashableList i_aux = Stream.of("VerifyLVCCHash", ee, vcs, vc_id)
				.map(HashableString::from)
				.collect(Collectors.collectingAndThen(Collectors.toList(), HashableList::from));

		final HashableString hlVCC_id_1 = HashableString.from(hlVCC_id.get(0));
		final HashableString hlVCC_id_2 = HashableString.from(hlVCC_id.get(1));
		final HashableString hlVCC_id_3 = HashableString.from(hlVCC_id.get(2));
		final HashableString hlVCC_id_4 = HashableString.from(hlVCC_id.get(3));
		final String hhlVCC_id = base64.base64Encode(hash.recursiveHash(i_aux, hlVCC_id_1, hlVCC_id_2, hlVCC_id_3, hlVCC_id_4));

		if (L_lVCC.exists(hhlVCC_id)) {
			// L_confirmedVotes,j = L_confirmedVotes,j ∪ (vc_id)
			verificationCardStateService.setConfirmedVote(vc_id);
			return true;
		} else {
			return false;
		}
	}

	/**
	 * Creates an unmodifiable list containing all the hashed Long Vote Cast Return Codes ordered by node id.
	 */
	private List<String> getOrderedhlVCC(final int j, final String h_lVCC_id_j, final List<String> h_lVCC_id_j_hat) {
		final List<String> hlVCC = new ArrayList<>(h_lVCC_id_j_hat);
		if (j > hlVCC.size()) {
			hlVCC.add(h_lVCC_id_j);
		} else {
			hlVCC.add(j - 1, h_lVCC_id_j);
		}
		return List.copyOf(hlVCC);
	}

}
