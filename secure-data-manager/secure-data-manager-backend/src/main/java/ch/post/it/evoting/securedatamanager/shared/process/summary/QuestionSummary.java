/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.summary;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateNonBlankUCS;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

public record QuestionSummary(String questionNumber, ImmutableList<Description> questionInfo, ImmutableList<AnswerSummary> answers) {

	public QuestionSummary {
		validateNonBlankUCS(questionNumber);
		checkNotNull(questionInfo);
		checkNotNull(answers);
	}
}
