/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.validator;

import static java.util.Arrays.asList;
import static java.util.Collections.singletonList;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;
import static org.mockito.MockitoAnnotations.initMocks;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.validation.AbstractBindingResult;

import ch.post.it.evoting.configuration.core.commons.error.CustomAbstractBindingResult;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;
import ch.post.it.evoting.configuration.core.contest.rest.resource.AttributeRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ExtraDataTypeValueRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.QuestionRESTData;
import ch.post.it.evoting.configuration.core.contest.util.AttributesUtil;

public class ContestTranslationsQuestionsValidatorTest extends ContestValidatorsBaseTestCase {

	/**
	 * The custom abstract binding result.
	 */
	private AbstractBindingResult customAbstractBindingResult;

	/**
	 * The class under test.
	 */
	@InjectMocks
	private ContestTranslationsQuestionsValidator classUnderTest;

	/**
	 * The mocked contest fieldStrictness validator
	 */
	@Mock
	private FieldStrictnessValidator fieldStrictnessValidator;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {

		classUnderTest = new ContestTranslationsQuestionsValidator();
		initMocks(this);
	}

	@Test
	public void testValidateQuestionsTranslationsHappyPath() {

		// Preparation
		Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		AttributeRESTData listAttribute = getAttribute(ContestValidatorsBaseTestCase.ExtraDataType.TYPE_LIST, extraDataTypes);

		List<AttributeRESTData> candidateAttributes = getAttributes(2, ContestValidatorsBaseTestCase.ExtraDataType.TYPE_CANDIDATE, extraDataTypes);
		listAttribute.setChildren(candidateAttributes);

		List<String> listAlias = AttributesUtil.getRESTAttributesAlias(singletonList(listAttribute));
		listAttribute.setChildren(candidateAttributes);

		List<String> candidatesAlias = AttributesUtil.getRESTAttributesAlias(candidateAttributes);
		listAlias.addAll(candidatesAlias);

		// Question choices is an array with existing attributes alias
		QuestionRESTData listQuestion = getQuestionWithGivenChoices("alias", DEFAULT_ACCUMULATION, DEFAULT_MIN, DEFAULT_MAX, DEFAULT_WRITEIN,
				listAlias);

		QuestionRESTData candidatesQuestion = getQuestionWithGivenChoices(DEFAULT_ALIAS, DEFAULT_ACCUMULATION, DEFAULT_MIN, DEFAULT_MAX,
				DEFAULT_WRITEIN, candidatesAlias);

		List<QuestionRESTData> requestQuestions = asList(listQuestion, candidatesQuestion);
		List<QuestionRESTData> translationsQuestions = new ArrayList<>(requestQuestions);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);

		classUnderTest.validate(requestQuestions, translationsQuestions, customAbstractBindingResult);

		assertThat(0, is(customAbstractBindingResult.getFieldErrors().size()));

	}

	@Test
	public void testValidateTranslationsQuestionsNumberNotMatchWithQuestionsNumber() {

		// Preparation
		Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		AttributeRESTData listAttribute = getAttribute(ContestValidatorsBaseTestCase.ExtraDataType.TYPE_LIST, extraDataTypes);

		List<AttributeRESTData> candidateAttributes = getAttributes(2, ContestValidatorsBaseTestCase.ExtraDataType.TYPE_CANDIDATE, extraDataTypes);
		listAttribute.setChildren(candidateAttributes);

		List<String> listAlias = AttributesUtil.getRESTAttributesAlias(singletonList(listAttribute));
		listAttribute.setChildren(candidateAttributes);

		List<String> candidatesAlias = AttributesUtil.getRESTAttributesAlias(candidateAttributes);
		listAlias.addAll(candidatesAlias);

		// Question choices is an array with existing attributes alias
		QuestionRESTData listQuestion = getQuestionWithGivenChoices("alias1", DEFAULT_ACCUMULATION, DEFAULT_MIN, DEFAULT_MAX, DEFAULT_WRITEIN,
				listAlias);

		QuestionRESTData listQuestion2 = getQuestionWithGivenChoices("alias2", DEFAULT_ACCUMULATION, DEFAULT_MIN, DEFAULT_MAX, DEFAULT_WRITEIN,
				listAlias);

		List<QuestionRESTData> requestQuestions = asList(listQuestion, listQuestion2);
		List<QuestionRESTData> translationsQuestions = singletonList(listQuestion);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);

		classUnderTest.validate(requestQuestions, translationsQuestions, customAbstractBindingResult);

		assertThat(1, is(customAbstractBindingResult.getFieldErrors().size()));

		assertThat("contest.translation.questions.invalid.count", is(customAbstractBindingResult.getFieldError("translationsQuestions").getCode()));

	}

	@Test
	public void testValidateQuestionsTranslationsNotMatchWithRequestQuestions() {

		// Preparation
		Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		AttributeRESTData listAttribute = getAttribute(ContestValidatorsBaseTestCase.ExtraDataType.TYPE_LIST, extraDataTypes);

		List<AttributeRESTData> candidateAttributes = getAttributes(2, ContestValidatorsBaseTestCase.ExtraDataType.TYPE_CANDIDATE, extraDataTypes);
		listAttribute.setChildren(candidateAttributes);

		List<String> listAlias = AttributesUtil.getRESTAttributesAlias(singletonList(listAttribute));
		listAttribute.setChildren(candidateAttributes);

		List<String> candidatesAlias = AttributesUtil.getRESTAttributesAlias(candidateAttributes);
		listAlias.addAll(candidatesAlias);

		// Question choices is an array with existing attributes alias
		QuestionRESTData listQuestion = getQuestionWithGivenChoices("alias1", DEFAULT_ACCUMULATION, DEFAULT_MIN, DEFAULT_MAX, DEFAULT_WRITEIN,
				listAlias);

		QuestionRESTData listQuestion2 = getQuestionWithGivenChoices("alias2", DEFAULT_ACCUMULATION, DEFAULT_MIN, DEFAULT_MAX, DEFAULT_WRITEIN,
				listAlias);

		QuestionRESTData wrongQuestion = getQuestionWithGivenChoices("wrongAlias", DEFAULT_ACCUMULATION, DEFAULT_MIN, DEFAULT_MAX, DEFAULT_WRITEIN,
				listAlias);

		QuestionRESTData wrongQuestion2 = getQuestionWithGivenChoices("wrongAlias2", DEFAULT_ACCUMULATION, DEFAULT_MIN, DEFAULT_MAX, DEFAULT_WRITEIN,
				listAlias);

		List<QuestionRESTData> requestQuestions = asList(listQuestion, listQuestion2);
		List<QuestionRESTData> translationsQuestions = asList(wrongQuestion, wrongQuestion2);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);

		classUnderTest.validate(requestQuestions, translationsQuestions, customAbstractBindingResult);

		assertThat(1, is(customAbstractBindingResult.getFieldErrors().size()));

		assertThat("contest.translation.questions.invalid", is(customAbstractBindingResult.getFieldError("translationsQuestions").getCode()));

	}

}
