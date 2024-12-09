/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.disputeresolver.protocol;

import static ch.post.it.evoting.cryptoprimitives.hashing.HashableList.toHashableList;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.Base64;

@Service
public class ConfirmVoteAgreementAlgorithm {

	private final Hash hash;
	private final Base64 base64;

	public ConfirmVoteAgreementAlgorithm(final Hash hash, final Base64 base64) {
		this.hash = hash;
		this.base64 = base64;
	}

	/**
	 * Resolves an inconsistent view of a verification card ID with a contested confirmation status.
	 *
	 * @param context the {@link ConfirmVoteAgreementContext}. Must be non-null.
	 * @param input   the {@link ConfirmVoteAgreementInput}. Must be non-null.
	 * @return true if the vote should be part of the tally, false otherwise.
	 * @throws NullPointerException if any parameter is null.
	 */
	@SuppressWarnings("java:S117")
	public boolean confirmVoteAgreement(final ConfirmVoteAgreementContext context, final ConfirmVoteAgreementInput input) {
		checkNotNull(context);
		checkNotNull(input);

		// Context.
		final String ee = context.getElectionEventId();
		final String vcs = context.getVerificationCardSetId();
		final String vc_id = context.getVerificationCardId();
		final ImmutableList<String> L_lVCC = context.getLongVoteCastReturnCodesAllowList();

		// Input.
		final ImmutableList<String> hlVCC_id = input.ccrHashedLongVoteCastReturnCodeShares();

		// Operation.
		final HashableList i_aux = Stream.of("VerifyLVCCHash", ee, vcs, vc_id)
				.map(HashableString::from)
				.collect(toHashableList());

		final HashableString hlVCC_id_1 = HashableString.from(hlVCC_id.get(0));
		final HashableString hlVCC_id_2 = HashableString.from(hlVCC_id.get(1));
		final HashableString hlVCC_id_3 = HashableString.from(hlVCC_id.get(2));
		final HashableString hlVCC_id_4 = HashableString.from(hlVCC_id.get(3));
		final String hhlVCC_id = base64.base64Encode(hash.recursiveHash(i_aux, hlVCC_id_1, hlVCC_id_2, hlVCC_id_3, hlVCC_id_4));

		return L_lVCC.contains(hhlVCC_id);
	}
}
