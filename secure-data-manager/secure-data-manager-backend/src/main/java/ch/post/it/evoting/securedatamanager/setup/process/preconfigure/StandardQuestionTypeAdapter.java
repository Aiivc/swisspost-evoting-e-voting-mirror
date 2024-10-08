/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.preconfigure;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;

import java.util.Comparator;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotQuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardAnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardQuestionType;

/**
 * Adapter for {@link StandardQuestionType}.
 */
public final class StandardQuestionTypeAdapter implements QuestionType {

	final StandardQuestionType standardQuestionType;

	public StandardQuestionTypeAdapter(final StandardQuestionType standardQuestionType) {
		this.standardQuestionType = standardQuestionType;
	}

	@Override
	public String getQuestionIdentification() {
		return standardQuestionType.getQuestionIdentification();
	}

	@Override
	public ImmutableList<BallotQuestionType.BallotQuestionInfo> getBallotQuestionInfo() {
		return standardQuestionType.getBallotQuestion().getBallotQuestionInfo().stream()
				.sorted(Comparator.comparing(BallotQuestionType.BallotQuestionInfo::getLanguage))
				.collect(toImmutableList());
	}

	@Override
	public String getQuestionNumber() {
		return standardQuestionType.getQuestionNumber();
	}

	@Override
	public int getQuestionPosition() {
		return standardQuestionType.getQuestionPosition();
	}

	@Override
	public ImmutableList<AnswerType> getAnswer() {
		return standardQuestionType.getAnswer().stream()
				.sorted(Comparator.comparingInt(StandardAnswerType::getAnswerPosition))
				.<AnswerType>map(StandardAnswerTypeAdapter::new)
				.collect(toImmutableList());
	}
}
