/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.preconfigure;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotQuestionType.BallotQuestionInfo;

public sealed interface QuestionType permits StandardBallotTypeAdapter, StandardQuestionTypeAdapter, TieBreakQuestionTypeAdapter {

	String getQuestionIdentification();

	ImmutableList<BallotQuestionInfo> getBallotQuestionInfo();

	String getQuestionNumber();

	int getQuestionPosition();

	ImmutableList<AnswerType> getAnswer();
}
