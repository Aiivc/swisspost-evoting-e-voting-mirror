/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.summary;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;

public record AnswerSummary(int answerPosition, ImmutableMap<String, String> answerInfo) {
}
