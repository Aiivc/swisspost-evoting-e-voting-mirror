/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.question.service;

import java.util.Set;

import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;

/**
 * The Interface QuestionService.
 */
public interface QuestionService {

	void deleteNotListedQuestions(Contest contest, Set<Question> newQuestions);

}
