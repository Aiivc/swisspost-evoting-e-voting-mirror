/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.question.service.impl;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.AttributeData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.Option;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;
import ch.post.it.evoting.backoffice.election.information.model.repository.AttributeDataRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.AttributeRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ContestRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.OptionRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.QuestionRepository;
import ch.post.it.evoting.backoffice.election.information.question.service.QuestionService;

/**
 * The Class ElectionRepresentationServiceImpl.
 */
@Service
public class QuestionServiceImpl implements QuestionService {
	@Autowired
	private QuestionRepository questionRepository;

	@Autowired
	private AttributeRepository attributeRepository;

	@Autowired
	private ContestRepository contestRepository;

	@Autowired
	private OptionRepository optionRepository;

	@Autowired
	private AttributeDataRepository attributeDataRepository;

	@Override
	@Transactional
	public void deleteNotListedQuestions(Contest contest, Set<Question> newQuestions) {

		Set<Question> currentQuestions = contest.getQuestions();

		findCommonAndDelete(contest, currentQuestions, newQuestions);
	}

	private void findCommonAndDelete(Contest contest, Set<Question> currentQuestions, Set<Question> newQuestions) {

		Set<Question> questionsToDelete = new HashSet<>(currentQuestions);
		questionsToDelete.removeAll(newQuestions);

		Set<Option> optionsToDelete = questionsToOptions(currentQuestions);
		optionsToDelete.removeAll(questionsToOptions(newQuestions));

		Set<Attribute> attributesToDelete = optionsToDelete.stream().map(Option::getAttribute).collect(Collectors.toSet());
		attributesToDelete.addAll(questionsToDelete.stream().map(Question::getAttribute).collect(Collectors.toSet()));

		Set<AttributeData> attributesDataToDelete = attributesToDelete.stream().map(Attribute::getAttributeData).flatMap(Collection::stream)
				.collect(Collectors.toSet());

		performDelete(contest, questionsToDelete, optionsToDelete, attributesToDelete, attributesDataToDelete);
	}

	private Set<Option> questionsToOptions(Set<Question> questions) {

		if (questions.isEmpty()) {
			return Collections.emptySet();
		}

		Set<Option> options = new HashSet<>();
		for (Question question : questions) {
			options.addAll(question.getOptions());
		}
		return options;
	}

	private void performDelete(Contest contest, Set<Question> questionsToDelete, Set<Option> optionsToDelete, Set<Attribute> attributesToDelete,
			Set<AttributeData> attributesDataToDelete) {

		optionRepository.deleteInBatch(optionsToDelete);

		questionRepository.deleteInBatch(questionsToDelete);

		attributeDataRepository.deleteInBatch(attributesDataToDelete);

		attributeRepository.deleteInBatch(attributesToDelete);

		removeFromContest(contest, questionsToDelete, optionsToDelete);

		contestRepository.saveAndFlush(contest);
	}

	private void removeFromContest(Contest contest, Set<Question> questionsToDelete, Set<Option> optionsToDelete) {
		for (Question question : contest.getQuestions()) {
			question.getOptions().removeAll(optionsToDelete);
		}
		contest.getQuestions().removeAll(questionsToDelete);

	}

}
