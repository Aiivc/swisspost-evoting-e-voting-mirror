/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.translation.impl;

import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;

@Component
public class QuestionTranslator {

	@Autowired
	private AttributeTranslator attributeTranslator;

	/**
	 * Translates question data.
	 */
	public Question translate(final Question question, final Locale locale) {
		Question translatedQuestion = new Question();
		translatedQuestion.setId(question.getId());
		translatedQuestion.setContest(question.getContest());
		translatedQuestion.setLanguageTag(locale.toLanguageTag());

		translateQuestionAttributess(translatedQuestion, question, locale);
		return translatedQuestion;
	}

	private void translateQuestionAttributess(final Question translatedQuestion, Question question, Locale locale) {

		Attribute questionAttribute = new Attribute();
		questionAttribute.setAlias(question.getAttribute().getAlias());
		Attribute blankAttribute = attributeTranslator.translate(question.getBlankAttribute(), locale);

		translatedQuestion.setAttribute(questionAttribute);
		translatedQuestion.setBlankAttribute(blankAttribute);

	}

}
