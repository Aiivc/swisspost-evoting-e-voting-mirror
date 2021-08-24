/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.transformer;

import static org.apache.commons.lang3.StringUtils.isNotEmpty;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.commons.util.StringMatrixTransformUtil;
import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.Option;
import ch.post.it.evoting.backoffice.election.information.model.entity.PrimaryKeyGenerator;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;
import ch.post.it.evoting.backoffice.election.information.model.repository.QuestionRepository;
import ch.post.it.evoting.configuration.core.contest.rest.resource.QuestionRESTData;
import ch.post.it.evoting.configuration.core.contest.util.AttributesUtil;

/**
 * Transforms <code>QuestionRequestData</code> rest instances to <code>Question</code> db entities and vice versa.
 */
@Component
public class QuestionsTransformer {

	@Autowired
	private AttributesTransformer attributesTransformer;

	@Autowired
	private OptionsGenerator optionsGenerator;

	@Autowired
	private QuestionRepository questionRepository;

	/**
	 * Generates a list of <code>Question</code> instances based on the given
	 * <code>QuestionRequestData</code> list.
	 *
	 * @param questionsRESTData the questionRESTData.
	 * @param attributes        the attributes.
	 * @param fullBlank         whether the contest is configured with full blank or not.
	 * @return the questions list.
	 */
	public Set<Question> fromQuestionDataToQuestion(List<QuestionRESTData> questionsRESTData, Set<Attribute> attributes, String fullBlank) {

		Set<Question> questions = new HashSet<>();
		questionsRESTData.forEach(questionRESTData -> questions.add(createUpdateQuestion(questionRESTData, attributes, fullBlank)));

		return questions;
	}

	public List<QuestionRESTData> fromQuestionToQuestionData(Set<Question> questions) {

		List<QuestionRESTData> questionsRESTData = new ArrayList<>();
		questions.forEach(question -> questionsRESTData.add(createQuestionData(question)));

		return questionsRESTData;
	}

	/*
	 * Creates and populates an instance of Question db entity from the parameters received in request
	 * entity.
	 */
	private Question createUpdateQuestion(QuestionRESTData questionRESTData, Set<Attribute> attributes, String fullBlank) {

		String questionRequestId = questionRESTData.getId();
		Question question = null;

		if (isNotEmpty(questionRequestId)) {
			question = questionRepository.findOne(questionRequestId);
		}

		if (question == null) {
			return createQuestion(questionRESTData, attributes, fullBlank);
		}

		return updateQuestion(question, questionRESTData, attributes, fullBlank);

	}

	private Question createQuestion(QuestionRESTData questionRESTData, Set<Attribute> attributes, String fullBlank) {

		Question question = new Question();
		question.setId(PrimaryKeyGenerator.generate());

		populateQuestionWithRequestParams(questionRESTData, question);

		Attribute questionAttribute = getOrCreateQuestionAttribute(questionRESTData.getAlias(), attributes);
		questionAttribute.setContest(question.getContest());
		question.setAttribute(questionAttribute);

		Attribute blankAttribute = attributesTransformer.fromQuestionRequestDataToBlankAttribute(question, questionRESTData.getBlankText());
		blankAttribute.setContest(question.getContest());
		question.setBlankAttribute(blankAttribute);

		Attribute writeInAttribute = attributesTransformer.fromQuestionRequestDataToWriteInAttribute(question);
		writeInAttribute.setContest(question.getContest());
		question.setWriteInAttribute(writeInAttribute);

		List<Attribute> optionsAttributes = fromChoicesToOptionsAttributes(new HashSet<>(questionRESTData.getChoices()), attributes);

		Set<Option> questionOptions = generateOptions(question, optionsAttributes, questionRESTData, blankAttribute, writeInAttribute, fullBlank);

		Set<Attribute> optionsAttributesWithChildren = AttributesUtil.getAttributesAndTheirChildren(optionsAttributes);

		for (Attribute optionsAttribute : optionsAttributesWithChildren) {
			if (optionsAttribute.getContest() == null) {
				optionsAttribute.setContest(question.getContest());
			}
		}

		question.getOptions().addAll(questionOptions);

		return question;
	}

	private Question updateQuestion(Question question, QuestionRESTData questionRESTData, Set<Attribute> attributes, String fullBlank) {

		populateQuestionWithRequestParams(questionRESTData, question);

		// Assuming blankAttribute and WriteAttribute are never null if the
		// question exists

		Attribute blankAttribute = question.getBlankAttribute();
		Attribute writeInAttribute = question.getWriteInAttribute();

		question.getOptions().clear();

		List<Attribute> optionsAttributes = fromChoicesToOptionsAttributes(new HashSet<>(questionRESTData.getChoices()), attributes);

		Set<Option> questionOptions = generateOptions(question, optionsAttributes, questionRESTData, blankAttribute, writeInAttribute, fullBlank);

		question.getOptions().addAll(questionOptions);

		return question;
	}

	private void populateQuestionWithRequestParams(QuestionRESTData questionRESTData, Question question) {

		question.setMin(Integer.valueOf(questionRESTData.getMin()));
		question.setMax(Integer.valueOf(questionRESTData.getMax()));
		question.setAccumulation(Integer.valueOf(questionRESTData.getAccumulation()));
		String fusions = StringMatrixTransformUtil.fromMatrixToString(questionRESTData.getFusions(), question.getId());
		question.setFusions(fusions);
		question.setWriteIn(Boolean.TRUE.toString().equals(questionRESTData.getWriteIn()) ? 1 : 0);
	}

	private Set<Option> generateOptions(Question question, List<Attribute> optionsAttributes, QuestionRESTData questionRequestData,
			Attribute blankAttribute, Attribute writeInAttribute, String fullBlank) {

		List<Option> choiceOptions = optionsGenerator.generate(question, optionsAttributes, questionRequestData.getAccumulation());
		List<Option> blankOptions = optionsGenerator
				.generateBlanks(question, blankAttribute, questionRequestData.getMax(), questionRequestData.getMin(), fullBlank);
		List<Option> writeInOptions = optionsGenerator
				.generateWriteIns(question, writeInAttribute, questionRequestData.getMax(), questionRequestData.getWriteIn());

		Set<Option> questionOptions = new HashSet<>();

		questionOptions.addAll(choiceOptions);
		questionOptions.addAll(blankOptions);
		questionOptions.addAll(writeInOptions);

		return questionOptions;
	}

	private QuestionRESTData createQuestionData(Question question) {

		QuestionRESTData questionRESTData = new QuestionRESTData();
		questionRESTData.setId(question.getId());
		questionRESTData.setAlias(question.getAttribute().getAlias());
		questionRESTData.setMin(Integer.toString(question.getMin()));
		questionRESTData.setMax(Integer.toString(question.getMax()));
		questionRESTData.setAccumulation(Integer.toString(question.getAccumulation()));
		questionRESTData.setFusions(StringMatrixTransformUtil.fromStringToMatrix(question.getFusions()));
		questionRESTData.setWriteIn(question.getWriteIn() == 1 ? Boolean.TRUE.toString() : Boolean.FALSE.toString());
		questionRESTData.setBlankText(question.getBlankAttribute().getAttributeData().iterator().next().getValue());

		List<String> choices = fromOptionsToChoicesFilteringQuestionAttributes(question.getOptions(), question.getBlankAttribute(),
				question.getWriteInAttribute());

		questionRESTData.setChoices(choices);

		return questionRESTData;
	}

	/*
	 * Gets the attribute from the given Attribute list if exists or obtain a new instance. In some
	 * contests (options), the attributes set already contains the previously created/obtained
	 * question attribute. Hence, it is not needed to create nor obtain it from DB again.
	 */
	private Attribute getOrCreateQuestionAttribute(String questionAttributeAlias, Set<Attribute> attributes) {

		return attributes.stream().filter(x -> x.getAlias().equals(questionAttributeAlias)).findFirst()
				.orElse(attributesTransformer.createQuestionAttribute(questionAttributeAlias));
	}

	/*
	 * Obtain the attributes belonging to the given aliases.
	 */
	private List<Attribute> fromChoicesToOptionsAttributes(Set<String> choices, Set<Attribute> attributes) {

		List<Attribute> choicesAttributes = new ArrayList<>();

		for (Attribute attribute : attributes) {
			if (choices.contains(attribute.getAlias())) {
				choicesAttributes.add(attribute);
			}
			choicesAttributes.addAll(fromChoicesToOptionsAttributes(choices, attribute.getStructureRelations()));
		}

		return choicesAttributes;
	}

	private List<String> fromOptionsToChoicesFilteringQuestionAttributes(Set<Option> options, Attribute... questionAttributes) {

		List<String> questionChoices = options.stream().map(Option::getAttribute).map(Attribute::getAlias).distinct().collect(Collectors.toList());

		questionChoices.removeAll(Arrays.stream(questionAttributes).map(Attribute::getAlias).collect(Collectors.toList()));
		return questionChoices;
	}
}
