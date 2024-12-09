/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.preconfigure;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;

import java.util.Comparator;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotQuestionType.BallotQuestionInfo;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardAnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardBallotType;

/**
 * Adapter for {@link StandardBallotTypeAdapter}.
 */
public final class StandardBallotTypeAdapter implements QuestionType {

	final StandardBallotType standardBallotType;

	public StandardBallotTypeAdapter(final StandardBallotType standardBallotType) {
		this.standardBallotType = standardBallotType;
	}

	@Override
	public String getQuestionIdentification() {
		return standardBallotType.getQuestionIdentification();
	}

	@Override
	public ImmutableList<BallotQuestionInfo> getBallotQuestionInfo() {
		return standardBallotType.getBallotQuestion().getBallotQuestionInfo().stream()
				.sorted(Comparator.comparing(BallotQuestionInfo::getLanguage))
				.collect(toImmutableList());
	}

	@Override
	public String getQuestionNumber() {
		return standardBallotType.getQuestionNumber();
	}

	@Override
	public int getQuestionPosition() {
		return 0;
	}

	public ImmutableList<AnswerType> getAnswer() {
		return standardBallotType.getAnswer().stream()
				.sorted(Comparator.comparing(StandardAnswerType::getAnswerPosition))
				.<AnswerType>map(StandardAnswerTypeAdapter::new)
				.collect(toImmutableList());
	}
}
