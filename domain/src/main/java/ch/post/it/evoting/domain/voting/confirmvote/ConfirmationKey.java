/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.voting.confirmvote;

import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.domain.ContextIds;

@JsonPropertyOrder({ "contextIds", "element" })
public record ConfirmationKey(@JsonProperty ContextIds contextIds, @JsonProperty GqElement element) implements HashableList {

	@JsonCreator
	public ConfirmationKey(
			@JsonProperty("contextIds")
			final ContextIds contextIds,
			@JsonProperty("element")
			final GqElement element) {
		this.contextIds = checkNotNull(contextIds);
		this.element = checkNotNull(element);
	}

	@Override
	public ImmutableList<? extends Hashable> toHashableForm() {
		return ImmutableList.of(contextIds, element);
	}
}
