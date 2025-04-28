/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.tally.disputeresolver;

import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;

/**
 * @param exponentiatedGammas  (d<sub>1</sub>, d<sub>2</sub>, d<sub>3</sub>, d<sub>4</sub>), the CCR's exponentiated gammas. Must be non-null and of
 *                             size of number of control components.
 * @param exponentiationProofs (&pi;<sub>decPCC,1</sub>, &pi;<sub>decPCC,2</sub>, &pi;<sub>decPCC,3</sub>, &pi;<sub>decPCC,4</sub>), the CCR's
 *                             exponentiation proofs. Must be non-null and of size of number of control components.
 */
@JsonDeserialize(using = ExtractedPartiallyDecryptedPCCDeserializer.class)
public record ExtractedPartiallyDecryptedPCC(
		GroupVector<GroupVector<GqElement, GqGroup>, GqGroup> exponentiatedGammas,
		GroupVector<GroupVector<ExponentiationProof, ZqGroup>, ZqGroup> exponentiationProofs) implements HashableList {

	public ExtractedPartiallyDecryptedPCC {
		checkNotNull(exponentiatedGammas);
		checkNotNull(exponentiationProofs);

		checkArgument(ControlComponentNode.ids().size() == exponentiatedGammas.size(), "There must be as many exponentiated gammas as node ids.");
		checkArgument(ControlComponentNode.ids().size() == exponentiationProofs.size(), "There must be as many exponentiation proofs as node ids.");

		checkArgument(exponentiatedGammas.getElementSize() == exponentiationProofs.getElementSize(),
				"The number of exponentiated gammas elements must be equal to the number of exponentiation proofs elements.");
		final int psi = exponentiatedGammas.getElementSize();
		checkArgument(psi <= MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS,
				"The number of exponentiated gammas elements must be smaller or equal to the maximum supported number of selections. [psi: %s, psi_sup: %s]",
				psi, MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS);

		checkArgument(exponentiatedGammas.getGroup().hasSameOrderAs(exponentiationProofs.getGroup()),
				"The groups of the CCR's exponentiation gammas and the group of the CCR's exponentation proofs must be of same order.");
	}

	@Override
	public ImmutableList<Hashable> toHashableForm() {
		return ImmutableList.of(
				exponentiatedGammas,
				exponentiationProofs
		);
	}
}
