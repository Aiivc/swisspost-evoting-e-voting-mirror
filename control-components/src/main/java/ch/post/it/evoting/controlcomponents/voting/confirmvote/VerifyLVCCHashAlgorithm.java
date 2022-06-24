/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.voting.confirmvote;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.controlcomponents.VerificationCardStateService;
import ch.post.it.evoting.controlcomponents.voting.ReturnCodesNodeContext;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;

@Service
public class VerifyLVCCHashAlgorithm {

	private final Hash hash;
	private final VerificationCardStateService verificationCardStateService;
	private final int nodeId;

	public VerifyLVCCHashAlgorithm(
			final Hash hash,
			final VerificationCardStateService verificationCardStateService,
			@Value("${nodeID}")
			final int nodeId) {
		this.hash = hash;
		this.verificationCardStateService = verificationCardStateService;
		this.nodeId = nodeId;
	}

	@SuppressWarnings("java:S117")
	public boolean verifyLVCCHash(final ReturnCodesNodeContext context, final VerifyLVCCHashInput input) {
		checkNotNull(context);
		checkNotNull(input);

		// Context
		final String ee = context.electionEventId();
		final String vcs = context.verificationCardSetId();

		// Input
		final List<String> L_lVCC = input.getLongVoteCastReturnCodesAllowList();
		final List<String> hlVCC_id = getOrderedhlVCC(input);
		final String vc_id = input.getVerificationCardId();

		//Require
		// vc_id ∈ L_sentVotes,j.
		checkArgument(verificationCardStateService.isSentVote(vc_id),
				"The CCR_j did not compute the long Choice Return Code shares for the verification card. [verificationCardId: %s]",
				vc_id);
		// vc_id ∉ L_confirmedVotes,j
		checkArgument(verificationCardStateService.isNotConfirmedVote(vc_id),
				"The CCR_j did already confirm the long Choice Return Code shares for the verification card. [verificationCardId: %s]",
				vc_id);

		// Operation
		final HashableList i_aux = Stream.of("VerifyLVCCHash", ee, vcs, vc_id)
				.map(HashableString::from)
				.collect(Collectors.collectingAndThen(Collectors.toList(), HashableList::from));

		final HashableString hlVCC_id_1 = HashableString.from(hlVCC_id.get(0));
		final HashableString hlVCC_id_2 = HashableString.from(hlVCC_id.get(1));
		final HashableString hlVCC_id_3 = HashableString.from(hlVCC_id.get(2));
		final HashableString hlVCC_id_4 = HashableString.from(hlVCC_id.get(3));
		final String hhlVCC_id = Base64.getEncoder().encodeToString(hash.recursiveHash(i_aux, hlVCC_id_1, hlVCC_id_2, hlVCC_id_3, hlVCC_id_4));
		if (L_lVCC.contains(hhlVCC_id)) {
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
	private List<String> getOrderedhlVCC(final VerifyLVCCHashInput input) {

		final String ccrjHashedLongVoteCastReturnCode = input.getCcrjHashedLongVoteCastReturnCode();
		final List<String> otherCCRsHashedLongVoteCastReturnCodes = input.getOtherCCRsHashedLongVoteCastReturnCodes();

		final List<String> hlVCC = new ArrayList<>(otherCCRsHashedLongVoteCastReturnCodes);
		if (nodeId > hlVCC.size()) {
			hlVCC.add(ccrjHashedLongVoteCastReturnCode);
		} else {
			hlVCC.add(nodeId - 1, ccrjHashedLongVoteCastReturnCode);
		}
		return List.copyOf(hlVCC);
	}

}
