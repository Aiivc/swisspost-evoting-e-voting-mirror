/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.voting.sendvote;

import static ch.post.it.evoting.cryptoprimitives.utils.ConversionService.integerToString;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.GqGroupVectorDeserializer;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;

public record LongChoiceReturnCodesShare(String electionEventId,
										 String verificationCardSetId,
										 String verificationCardId,
										 int nodeId,
										 @JsonDeserialize(using = GqGroupVectorDeserializer.class)
										 GroupVector<GqElement, GqGroup> longChoiceReturnCodeShare,
										 GqElement voterChoiceReturnCodeGenerationPublicKey,
										 ExponentiationProof exponentiationProof) implements HashableList {

	public LongChoiceReturnCodesShare {
		checkNotNull(electionEventId);
		checkNotNull(verificationCardSetId);
		checkNotNull(verificationCardId);
		checkNotNull(longChoiceReturnCodeShare);
		checkNotNull(voterChoiceReturnCodeGenerationPublicKey);
		checkNotNull(exponentiationProof);
	}

	@Override
	public ImmutableList<Hashable> toHashableForm() {
		return ImmutableList.of(HashableString.from(electionEventId), HashableString.from(verificationCardSetId),
				HashableString.from(verificationCardId), HashableString.from(integerToString(nodeId)), longChoiceReturnCodeShare,
				voterChoiceReturnCodeGenerationPublicKey, exponentiationProof);
	}

}
