/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.summary;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

public record QuestionSummary(String questionNumber, ImmutableList<Description> questionInfo, ImmutableList<AnswerSummary> answers) {
}
