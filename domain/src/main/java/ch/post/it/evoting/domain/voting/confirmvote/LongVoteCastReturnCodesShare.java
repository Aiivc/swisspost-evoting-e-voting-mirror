/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.voting.confirmvote;

import static ch.post.it.evoting.cryptoprimitives.utils.ConversionService.integerToString;
import static com.google.common.base.Preconditions.checkNotNull;

import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;

public record LongVoteCastReturnCodesShare(String electionEventId,
										   String verificationCardSetId,
										   String verificationCardId,
										   int nodeId,
										   GqElement longVoteCastReturnCodeShare,
										   GqElement voterVoteCastReturnCodeGenerationPublicKey,
										   ExponentiationProof exponentiationProof) implements HashableList {

	public LongVoteCastReturnCodesShare {
		checkNotNull(electionEventId);
		checkNotNull(verificationCardSetId);
		checkNotNull(verificationCardId);
		checkNotNull(longVoteCastReturnCodeShare);
		checkNotNull(voterVoteCastReturnCodeGenerationPublicKey);
		checkNotNull(exponentiationProof);
	}

	@Override
	public ImmutableList<? extends Hashable> toHashableForm() {
		return ImmutableList.of(HashableString.from(electionEventId), HashableString.from(verificationCardSetId),
				HashableString.from(verificationCardId), HashableString.from(integerToString(nodeId)), longVoteCastReturnCodeShare,
				voterVoteCastReturnCodeGenerationPublicKey, exponentiationProof);
	}

}
