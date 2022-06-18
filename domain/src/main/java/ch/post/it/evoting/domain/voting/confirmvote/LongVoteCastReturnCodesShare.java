/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.voting.confirmvote;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import ch.post.it.evoting.cryptoprimitives.domain.ControlComponentConstants;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.utils.Conversions;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;

public record LongVoteCastReturnCodesShare(String electionEventId,
										   String verificationCardSetId,
										   String verificationCardId,
										   int nodeId,
										   GqElement longVoteCastReturnCodeShare,
										   GqElement voterVoteCastReturnCodeGenerationPublicKey,
										   ExponentiationProof exponentiationProof) implements HashableList {

	public LongVoteCastReturnCodesShare {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);
		validateUUID(verificationCardId);
		checkNotNull(longVoteCastReturnCodeShare);
		checkNotNull(voterVoteCastReturnCodeGenerationPublicKey);
		checkNotNull(exponentiationProof);

		checkArgument(ControlComponentConstants.NODE_IDS.contains(nodeId), "Node ID must be in the range 1 to 4.");

		final GqGroup gqGroup = longVoteCastReturnCodeShare.getGroup();
		checkArgument(gqGroup.hasSameOrderAs(voterVoteCastReturnCodeGenerationPublicKey.getGroup()) &&
						gqGroup.hasSameOrderAs(exponentiationProof.getGroup()),
				"All groups must be of the same order.");
	}

	@Override
	public List<? extends Hashable> toHashableForm() {
		return List.of(
				HashableString.from(electionEventId),
				HashableString.from(verificationCardSetId),
				HashableString.from(verificationCardId),
				HashableString.from(Conversions.integerToString(nodeId)),
				longVoteCastReturnCodeShare,
				voterVoteCastReturnCodeGenerationPublicKey,
				exponentiationProof);
	}

}
