/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.preconfigure;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;

import java.util.Comparator;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotQuestionType.BallotQuestionInfo;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.TieBreakQuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.TiebreakAnswerType;

/**
 * Adapter for {@link TieBreakQuestionType}.
 */
public final class TieBreakQuestionTypeAdapter implements QuestionType {

	final TieBreakQuestionType tieBreakQuestionType;

	public TieBreakQuestionTypeAdapter(final TieBreakQuestionType tieBreakQuestionType) {
		this.tieBreakQuestionType = tieBreakQuestionType;
	}

	@Override
	public String getQuestionIdentification() {
		return tieBreakQuestionType.getQuestionIdentification();
	}

	@Override
	public ImmutableList<BallotQuestionInfo> getBallotQuestionInfo() {
		return tieBreakQuestionType.getBallotQuestion().getBallotQuestionInfo().stream()
				.sorted(Comparator.comparing(BallotQuestionInfo::getLanguage))
				.collect(toImmutableList());
	}

	@Override
	public String getQuestionNumber() {
		return tieBreakQuestionType.getQuestionNumber();
	}

	@Override
	public int getQuestionPosition() {
		return tieBreakQuestionType.getQuestionPosition();
	}

	@Override
	public ImmutableList<AnswerType> getAnswer() {
		return tieBreakQuestionType.getAnswer().stream()
				.sorted(Comparator.comparing(TiebreakAnswerType::getAnswerPosition))
				.<AnswerType>map(TiebreakAnswerTypeAdapter::new)
				.collect(toImmutableList());
	}
}
