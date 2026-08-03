/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateAbstentionChoiceReturnCode;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateXsToken;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;

/**
 * Represents an entry, say the i-th entry, of the abstentionChoiceReturnCodeToPresentationGroups table.
 *
 * @param abstentionChoiceReturnCode  ACC<sub>i</sub>, the abstention choice return code. Must be non-null.
 * @param presentationGroupIdentifier the presentation group identifier. Must be non-null and a valid xs:token.
 */
@JsonPropertyOrder({ "abstentionChoiceReturnCode", "presentationGroup" })
public record AbstentionChoiceReturnCodeToPresentationGroup(String abstentionChoiceReturnCode,
                                                            String presentationGroupIdentifier) implements HashableList {

	public AbstentionChoiceReturnCodeToPresentationGroup {
		validateAbstentionChoiceReturnCode(abstentionChoiceReturnCode);
		validateXsToken(presentationGroupIdentifier);
	}

	@Override
	public ImmutableList<Hashable> toHashableForm() {
		return ImmutableList.of(
				HashableString.from(abstentionChoiceReturnCode),
				HashableString.from(presentationGroupIdentifier));
	}
}
