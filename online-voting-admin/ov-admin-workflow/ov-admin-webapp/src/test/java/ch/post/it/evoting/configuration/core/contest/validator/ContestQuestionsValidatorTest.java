/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.validator;

import static java.util.Arrays.asList;
import static java.util.Collections.singletonList;
import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.apache.commons.validator.routines.IntegerValidator;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.stereotype.Component;
import org.springframework.validation.AbstractBindingResult;

import ch.post.it.evoting.configuration.core.commons.error.CustomAbstractBindingResult;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;
import ch.post.it.evoting.configuration.core.contest.rest.resource.AttributeRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.CreateUpdateContestRESTRequest;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ExtraDataTypeValueRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.QuestionRESTData;
import ch.post.it.evoting.configuration.core.contest.util.AttributesUtil;

@Component
public class ContestQuestionsValidatorTest extends ContestValidatorsBaseTestCase {

	/**
	 * The custom abstract binding result.
	 */
	private AbstractBindingResult customAbstractBindingResult;

	/**
	 * The mocked contest fieldStrictness validator
	 */
	@Mock
	private FieldStrictnessValidator fieldStrictnessValidator;

	/**
	 * The mocked integerValidator
	 */
	@Mock
	private IntegerValidator integerValidator;

	/**
	 * The class under test.
	 */
	@InjectMocks
	private ContestQuestionsValidator classUnderTest;

	/**
	 * Setup
	 */
	@Before
	public void setup() {
		classUnderTest = new ContestQuestionsValidator();
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test happy path for question validation
	 */
	@Test
	public void testValidateHappyPath() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		createUpdateContestRESTRequest.setExtraDataTypes(extraDataTypes);

		final AttributeRESTData listAttribute = getAttribute(ContestValidatorsBaseTestCase.ExtraDataType.TYPE_LIST, extraDataTypes);

		final List<AttributeRESTData> candidateAttributes = getAttributes(2, ContestValidatorsBaseTestCase.ExtraDataType.TYPE_CANDIDATE, extraDataTypes);

		final List<String> listAlias = AttributesUtil.getRESTAttributesAlias(singletonList(listAttribute));

		listAttribute.setChildren(candidateAttributes);

		final List<String> candidatesAlias = AttributesUtil.getRESTAttributesAlias(candidateAttributes);

		listAlias.addAll(candidatesAlias);

		// Question choices is an array with existing attributes alias
		final QuestionRESTData listQuestion = getQuestionWithGivenChoices("alias", DEFAULT_ACCUMULATION, DEFAULT_MIN, DEFAULT_MAX, DEFAULT_WRITEIN,
				listAlias);

		final QuestionRESTData candidatesQuestion = getQuestionWithGivenChoices(DEFAULT_ALIAS, DEFAULT_ACCUMULATION, DEFAULT_MIN, DEFAULT_MAX,
				DEFAULT_WRITEIN, candidatesAlias);

		final List<QuestionRESTData> questions = asList(listQuestion, candidatesQuestion);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(integerValidator.validate(anyString())).thenReturn(1);

		// Executing
		classUnderTest.validate(questions, listAlias, customAbstractBindingResult);
		// Verifying
		assertEquals(0, customAbstractBindingResult.getFieldErrors().size());
	}

	/**
	 * Test when question alias is null there is a validation error.
	 */
	@Test
	public void validateNullAliasAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		createUpdateContestRESTRequest.setExtraDataTypes(extraDataTypes);

		final AttributeRESTData listAttribute = getAttribute(ContestValidatorsBaseTestCase.ExtraDataType.TYPE_LIST, extraDataTypes);

		final List<String> allowedChoices = singletonList(listAttribute.getAlias());

		final QuestionRESTData listQuestion = getQuestionWithGivenChoices(null, DEFAULT_ACCUMULATION, DEFAULT_MIN, DEFAULT_MAX, DEFAULT_WRITEIN,
				singletonList(listAttribute.getAlias()));

		final List<QuestionRESTData> questions = singletonList(listQuestion);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(integerValidator.validate(anyString())).thenReturn(1);

		// Executing
		classUnderTest.validate(questions, allowedChoices, customAbstractBindingResult);
		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("contest.questions.alias.null", customAbstractBindingResult.getFieldError("questionAlias").getCode());
	}

	/**
	 * Test when question alias is too long there is a validation error.
	 */
	@Test
	public void validateAliasTooLongAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		createUpdateContestRESTRequest.setExtraDataTypes(extraDataTypes);

		final AttributeRESTData listAttribute = getAttribute(ContestValidatorsBaseTestCase.ExtraDataType.TYPE_LIST, extraDataTypes);

		final List<String> allowedChoices = singletonList(listAttribute.getAlias());

		final QuestionRESTData listQuestion = getQuestionWithGivenChoices("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
				DEFAULT_ACCUMULATION, DEFAULT_MIN, DEFAULT_MAX, DEFAULT_WRITEIN, singletonList(listAttribute.getAlias()));

		final List<QuestionRESTData> questions = singletonList(listQuestion);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(integerValidator.validate(anyString())).thenReturn(1);

		// Executing
		classUnderTest.validate(questions, allowedChoices, customAbstractBindingResult);
		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("contest.questions.alias.tooLong", customAbstractBindingResult.getFieldError("questionAlias").getCode());
	}

	/**
	 * Test when same question alias is used for more than one question there is a validation error.
	 */
	@Test
	public void validateAliasDuplicatedAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		createUpdateContestRESTRequest.setExtraDataTypes(extraDataTypes);

		final AttributeRESTData listAttribute = getAttribute(ContestValidatorsBaseTestCase.ExtraDataType.TYPE_LIST, extraDataTypes);

		final List<String> allowedChoices = singletonList(listAttribute.getAlias());

		final QuestionRESTData firstQuestion = getQuestionWithGivenChoices("alias", DEFAULT_ACCUMULATION, DEFAULT_MIN, DEFAULT_MAX, DEFAULT_WRITEIN,
				singletonList(listAttribute.getAlias()));
		final QuestionRESTData secondQuestion = getQuestionWithGivenChoices("alias", DEFAULT_ACCUMULATION, DEFAULT_MIN, DEFAULT_MAX, DEFAULT_WRITEIN,
				singletonList(listAttribute.getAlias()));

		final List<QuestionRESTData> questions = Arrays.asList(firstQuestion, secondQuestion);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(integerValidator.validate(anyString())).thenReturn(1);

		// Executing
		classUnderTest.validate(questions, allowedChoices, customAbstractBindingResult);
		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("contest.questions.alias.notUnique", customAbstractBindingResult.getFieldError("questionAlias").getCode());
	}

	/**
	 * Test when question alias contain HTML tags there is a validation error.
	 */
	@Test
	public void validateAliasContainHtmlTagsAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		createUpdateContestRESTRequest.setExtraDataTypes(extraDataTypes);

		final AttributeRESTData listAttribute = getAttribute(ContestValidatorsBaseTestCase.ExtraDataType.TYPE_LIST, extraDataTypes);

		final List<String> allowedChoices = singletonList(listAttribute.getAlias());

		final QuestionRESTData listQuestion = getQuestionWithGivenChoices("<questionAlias>", DEFAULT_ACCUMULATION, DEFAULT_MIN, DEFAULT_MAX,
				DEFAULT_WRITEIN, singletonList(listAttribute.getAlias()));

		final List<QuestionRESTData> questions = singletonList(listQuestion);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(integerValidator.validate(anyString())).thenReturn(1);

		// Executing
		classUnderTest.validate(questions, allowedChoices, customAbstractBindingResult);
		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("contest.questions.alias.htmlTags", customAbstractBindingResult.getFieldError("questionAlias").getCode());
	}

	/**
	 * Test when question max is null there is a validation error.
	 */
	@Test
	public void validateNullMaxAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		createUpdateContestRESTRequest.setExtraDataTypes(extraDataTypes);

		final AttributeRESTData listAttribute = getAttribute(ContestValidatorsBaseTestCase.ExtraDataType.TYPE_LIST, extraDataTypes);

		final List<String> allowedChoices = singletonList(listAttribute.getAlias());

		final QuestionRESTData listQuestion = getQuestionWithGivenChoices(DEFAULT_ALIAS, DEFAULT_ACCUMULATION, DEFAULT_MIN, null, DEFAULT_WRITEIN,
				singletonList(listAttribute.getAlias()));

		final List<QuestionRESTData> questions = singletonList(listQuestion);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(integerValidator.validate(anyString())).thenReturn(1);

		// Executing
		classUnderTest.validate(questions, allowedChoices, customAbstractBindingResult);
		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("contest.questions.max.null", customAbstractBindingResult.getFieldError("max").getCode());

	}

	/**
	 * Test when question max is bigger than the limit there is a validation error.
	 */
	@Test
	public void validateMaxGreaterThanLimitAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		createUpdateContestRESTRequest.setExtraDataTypes(extraDataTypes);

		final AttributeRESTData listAttribute = getAttribute(ContestValidatorsBaseTestCase.ExtraDataType.TYPE_LIST, extraDataTypes);

		final List<String> allowedChoices = singletonList(listAttribute.getAlias());

		final QuestionRESTData listQuestion = getQuestionWithGivenChoices(DEFAULT_ALIAS, DEFAULT_ACCUMULATION, DEFAULT_MIN, "101", DEFAULT_WRITEIN,
				singletonList(listAttribute.getAlias()));

		final List<QuestionRESTData> questions = singletonList(listQuestion);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(integerValidator.validate(anyString())).thenReturn(1);

		// Executing
		classUnderTest.validate(questions, allowedChoices, customAbstractBindingResult);
		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("contest.questions.max.tooBig", customAbstractBindingResult.getFieldError("max").getCode());
	}

	/**
	 * Test when question max is negative there is a validation error.
	 */
	@Test
	public void validateNegativeMaxAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		createUpdateContestRESTRequest.setExtraDataTypes(extraDataTypes);

		final AttributeRESTData listAttribute = getAttribute(ContestValidatorsBaseTestCase.ExtraDataType.TYPE_LIST, extraDataTypes);

		final List<String> allowedChoices = singletonList(listAttribute.getAlias());

		final QuestionRESTData listQuestion = getQuestionWithGivenChoices(DEFAULT_ALIAS, DEFAULT_ACCUMULATION, DEFAULT_MIN, "-3", DEFAULT_WRITEIN,
				singletonList(listAttribute.getAlias()));

		final List<QuestionRESTData> questions = singletonList(listQuestion);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(integerValidator.validate(anyString())).thenReturn(1);

		// Executing
		classUnderTest.validate(questions, allowedChoices, customAbstractBindingResult);
		// Verifying
		assertEquals(3, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("contest.questions.max.notPositive", customAbstractBindingResult.getFieldError("max").getCode());
		assertEquals("contest.questions.accumulation.tooBig", customAbstractBindingResult.getFieldError("accumulation").getCode());
		assertEquals("contest.questions.min.tooBig", customAbstractBindingResult.getFieldError("min").getCode());

	}

	/**
	 * Test when question min is null there is a validation error.
	 */
	@Test
	public void validateNullMinAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		createUpdateContestRESTRequest.setExtraDataTypes(extraDataTypes);

		final AttributeRESTData listAttribute = getAttribute(ContestValidatorsBaseTestCase.ExtraDataType.TYPE_LIST, extraDataTypes);

		final List<String> allowedChoices = singletonList(listAttribute.getAlias());

		final QuestionRESTData listQuestion = getQuestionWithGivenChoices(DEFAULT_ALIAS, DEFAULT_ACCUMULATION, null, DEFAULT_MAX, DEFAULT_WRITEIN,
				singletonList(listAttribute.getAlias()));

		final List<QuestionRESTData> questions = singletonList(listQuestion);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(integerValidator.validate(anyString())).thenReturn(1);

		// Executing
		classUnderTest.validate(questions, allowedChoices, customAbstractBindingResult);
		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("contest.questions.min.null", customAbstractBindingResult.getFieldError("min").getCode());

	}

	/**
	 * Test when question min is bigger than max there is a validation error.
	 */
	@Test
	public void validateMinGreaterThanMaxAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		createUpdateContestRESTRequest.setExtraDataTypes(extraDataTypes);

		final AttributeRESTData listAttribute = getAttribute(ContestValidatorsBaseTestCase.ExtraDataType.TYPE_LIST, extraDataTypes);

		final List<String> allowedChoices = singletonList(listAttribute.getAlias());

		final QuestionRESTData listQuestion = getQuestionWithGivenChoices(DEFAULT_ALIAS, DEFAULT_ACCUMULATION, "5", "4", DEFAULT_WRITEIN,
				singletonList(listAttribute.getAlias()));

		final List<QuestionRESTData> questions = singletonList(listQuestion);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(integerValidator.validate(anyString())).thenReturn(1);

		// Executing
		classUnderTest.validate(questions, allowedChoices, customAbstractBindingResult);
		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("contest.questions.min.tooBig", customAbstractBindingResult.getFieldError("min").getCode());
	}

	/**
	 * Test when question min is negative there is a validation error.
	 */
	@Test
	public void validateNegativeMinAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		createUpdateContestRESTRequest.setExtraDataTypes(extraDataTypes);

		final AttributeRESTData listAttribute = getAttribute(ContestValidatorsBaseTestCase.ExtraDataType.TYPE_LIST, extraDataTypes);

		final List<String> allowedChoices = singletonList(listAttribute.getAlias());

		final QuestionRESTData listQuestion = getQuestionWithGivenChoices(DEFAULT_ALIAS, DEFAULT_ACCUMULATION, "-4", DEFAULT_MAX, DEFAULT_WRITEIN,
				singletonList(listAttribute.getAlias()));

		final List<QuestionRESTData> questions = singletonList(listQuestion);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(integerValidator.validate(anyString())).thenReturn(1);

		// Executing
		classUnderTest.validate(questions, allowedChoices, customAbstractBindingResult);
		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("contest.questions.min.negativeValue", customAbstractBindingResult.getFieldError("min").getCode());
	}

	/**
	 * Test when question accumulation is null there is a validation error.
	 */
	@Test
	public void validateNullAccumulationAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		createUpdateContestRESTRequest.setExtraDataTypes(extraDataTypes);

		final AttributeRESTData listAttribute = getAttribute(ContestValidatorsBaseTestCase.ExtraDataType.TYPE_LIST, extraDataTypes);

		final List<String> allowedChoices = singletonList(listAttribute.getAlias());

		final QuestionRESTData listQuestion = getQuestionWithGivenChoices(DEFAULT_ALIAS, null, DEFAULT_MIN, DEFAULT_MAX, DEFAULT_WRITEIN,
				singletonList(listAttribute.getAlias()));

		final List<QuestionRESTData> questions = singletonList(listQuestion);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(integerValidator.validate(anyString())).thenReturn(1);

		// Executing
		classUnderTest.validate(questions, allowedChoices, customAbstractBindingResult);
		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("contest.questions.accumulation.null", customAbstractBindingResult.getFieldError("accumulation").getCode());
	}

	/**
	 * Test when question accumulation is empty there is a validation error.
	 */
	@Test
	public void validateEmptyAccumulationAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		createUpdateContestRESTRequest.setExtraDataTypes(extraDataTypes);

		final AttributeRESTData listAttribute = getAttribute(ContestValidatorsBaseTestCase.ExtraDataType.TYPE_LIST, extraDataTypes);

		final List<String> allowedChoices = singletonList(listAttribute.getAlias());

		final QuestionRESTData listQuestion = getQuestionWithGivenChoices(DEFAULT_ALIAS, "", DEFAULT_MIN, DEFAULT_MAX, DEFAULT_WRITEIN,
				singletonList(listAttribute.getAlias()));

		final List<QuestionRESTData> questions = singletonList(listQuestion);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(integerValidator.validate(anyString())).thenReturn(1);

		// Executing
		classUnderTest.validate(questions, allowedChoices, customAbstractBindingResult);
		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("contest.questions.accumulation.empty", customAbstractBindingResult.getFieldError("accumulation").getCode());
	}

	/**
	 * Test when question accumulation is bigger than maximum there is a validation error.
	 */
	@Test
	public void validateAccumulationBiggerThanMaxAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		createUpdateContestRESTRequest.setExtraDataTypes(extraDataTypes);

		final AttributeRESTData listAttribute = getAttribute(ContestValidatorsBaseTestCase.ExtraDataType.TYPE_LIST, extraDataTypes);

		final List<String> allowedChoices = singletonList(listAttribute.getAlias());

		final QuestionRESTData listQuestion = getQuestionWithGivenChoices(DEFAULT_ALIAS, "111", DEFAULT_MIN, DEFAULT_MAX, DEFAULT_WRITEIN,
				singletonList(listAttribute.getAlias()));

		final List<QuestionRESTData> questions = singletonList(listQuestion);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(integerValidator.validate(anyString())).thenReturn(1);

		// Executing
		classUnderTest.validate(questions, allowedChoices, customAbstractBindingResult);
		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("contest.questions.accumulation.tooBig", customAbstractBindingResult.getFieldError("accumulation").getCode());
	}

	/**
	 * Test when question accumulation is not positive there is a validation error.
	 */
	@Test
	public void validateAccumulationNotPositiveGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		createUpdateContestRESTRequest.setExtraDataTypes(extraDataTypes);

		final AttributeRESTData listAttribute = getAttribute(ContestValidatorsBaseTestCase.ExtraDataType.TYPE_LIST, extraDataTypes);

		final List<String> allowedChoices = singletonList(listAttribute.getAlias());

		final QuestionRESTData listQuestion = getQuestionWithGivenChoices(DEFAULT_ALIAS, "-1", DEFAULT_MIN, DEFAULT_MAX, DEFAULT_WRITEIN,
				singletonList(listAttribute.getAlias()));

		final List<QuestionRESTData> questions = singletonList(listQuestion);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(integerValidator.validate(anyString())).thenReturn(1);

		// Executing
		classUnderTest.validate(questions, allowedChoices, customAbstractBindingResult);
		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("contest.questions.accumulation.notPositive", customAbstractBindingResult.getFieldError("accumulation").getCode());
	}

	/**
	 * Test when writeIn is null there is a validation error.
	 */
	@Test
	public void validateNullWriteInAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		createUpdateContestRESTRequest.setExtraDataTypes(extraDataTypes);

		final AttributeRESTData listAttribute = getAttribute(ContestValidatorsBaseTestCase.ExtraDataType.TYPE_LIST, extraDataTypes);

		final List<String> allowedChoices = singletonList(listAttribute.getAlias());

		final QuestionRESTData listQuestion = getQuestionWithGivenChoices(DEFAULT_ALIAS, DEFAULT_ACCUMULATION, DEFAULT_MIN, DEFAULT_MAX, null,
				singletonList(listAttribute.getAlias()));

		final List<QuestionRESTData> questions = singletonList(listQuestion);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(integerValidator.validate(anyString())).thenReturn(1);

		// Executing
		classUnderTest.validate(questions, allowedChoices, customAbstractBindingResult);
		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("contest.questions.writeIn.null", customAbstractBindingResult.getFieldError("writeIn").getCode());
	}

	/**
	 * Test when writeIn is invalid there is a validation error.
	 */
	@Test
	public void validateInvalidWriteInAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		createUpdateContestRESTRequest.setExtraDataTypes(extraDataTypes);

		final AttributeRESTData listAttribute = getAttribute(ContestValidatorsBaseTestCase.ExtraDataType.TYPE_LIST, extraDataTypes);

		final List<String> allowedChoices = singletonList(listAttribute.getAlias());

		final QuestionRESTData listQuestion = getQuestionWithGivenChoices(DEFAULT_ALIAS, DEFAULT_ACCUMULATION, DEFAULT_MIN, DEFAULT_MAX, "writeIn",
				singletonList(listAttribute.getAlias()));

		final List<QuestionRESTData> questions = singletonList(listQuestion);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(integerValidator.validate(anyString())).thenReturn(1);

		// Executing
		classUnderTest.validate(questions, allowedChoices, customAbstractBindingResult);
		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("contest.questions.writeIn.invalid", customAbstractBindingResult.getFieldError("writeIn").getCode());
	}

	/**
	 * Test when choice is not allowed there is a validation error.
	 */
	@Test
	public void validateChoiceNotAllowedAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		createUpdateContestRESTRequest.setExtraDataTypes(extraDataTypes);

		final AttributeRESTData listAttribute = getAttribute(ContestValidatorsBaseTestCase.ExtraDataType.TYPE_LIST, extraDataTypes);

		final List<String> allowedChoices = singletonList(listAttribute.getAlias());
		final List<String> notAllowedChoices = singletonList("invalidChoice");

		final QuestionRESTData listQuestion = getQuestionWithGivenChoices(DEFAULT_ALIAS, DEFAULT_ACCUMULATION, DEFAULT_MIN, DEFAULT_MAX, DEFAULT_WRITEIN,
				notAllowedChoices);
		listQuestion.setFusions(Arrays.asList(Arrays.asList(allowedChoices.get(0))));

		final List<QuestionRESTData> questions = singletonList(listQuestion);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(integerValidator.validate(anyString())).thenReturn(1);
		when(integerValidator.validate(anyString())).thenReturn(1);

		// Executing
		classUnderTest.validate(questions, allowedChoices, customAbstractBindingResult);
		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("contest.questions.choice.notAllowed", customAbstractBindingResult.getFieldError("choice").getCode());
	}

	/**
	 * Test when fusions contains an alias that is not stored in allowed choices.
	 */
	@Test
	public void validateFusionsNotAllowedAliasAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		createUpdateContestRESTRequest.setExtraDataTypes(extraDataTypes);

		final AttributeRESTData listAttribute = getAttribute(ContestValidatorsBaseTestCase.ExtraDataType.TYPE_LIST, extraDataTypes);

		final List<AttributeRESTData> candidateAttributes = getAttributes(2, ContestValidatorsBaseTestCase.ExtraDataType.TYPE_CANDIDATE, extraDataTypes);

		final List<String> listAlias = AttributesUtil.getRESTAttributesAlias(singletonList(listAttribute));

		listAttribute.setChildren(candidateAttributes);

		final List<String> candidatesAlias = AttributesUtil.getRESTAttributesAlias(candidateAttributes);

		listAlias.addAll(candidatesAlias);

		// Question choices is an array with existing attributes alias
		final QuestionRESTData listQuestion = getQuestionWithGivenChoices("alias", DEFAULT_ACCUMULATION, DEFAULT_MIN, DEFAULT_MAX, DEFAULT_WRITEIN,
				listAlias);

		final QuestionRESTData candidatesQuestion = getQuestionWithGivenChoices(DEFAULT_ALIAS, DEFAULT_ACCUMULATION, DEFAULT_MIN, DEFAULT_MAX,
				DEFAULT_WRITEIN, candidatesAlias);
		candidatesQuestion.setFusions(Arrays.asList(Arrays.asList("InvalidAlias")));

		final List<QuestionRESTData> questions = asList(listQuestion, candidatesQuestion);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(integerValidator.validate(anyString())).thenReturn(1);

		// Executing
		classUnderTest.validate(questions, listAlias, customAbstractBindingResult);
		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("contest.questions.fusions.notAllowedAlias", customAbstractBindingResult.getFieldError("fusions").getCode());
	}

	/**
	 * Test when fusions contains the same allowed alias two times.
	 */
	@Test
	public void validateFusionsDuplicatedAliasAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		createUpdateContestRESTRequest.setExtraDataTypes(extraDataTypes);

		final AttributeRESTData listAttribute = getAttribute(ContestValidatorsBaseTestCase.ExtraDataType.TYPE_LIST, extraDataTypes);

		final List<AttributeRESTData> candidateAttributes = getAttributes(2, ContestValidatorsBaseTestCase.ExtraDataType.TYPE_CANDIDATE, extraDataTypes);

		final List<String> listAlias = AttributesUtil.getRESTAttributesAlias(singletonList(listAttribute));

		listAttribute.setChildren(candidateAttributes);

		final List<String> candidatesAlias = AttributesUtil.getRESTAttributesAlias(candidateAttributes);

		listAlias.addAll(candidatesAlias);

		// Question choices is an array with existing attributes alias
		final QuestionRESTData listQuestion = getQuestionWithGivenChoices("alias", DEFAULT_ACCUMULATION, DEFAULT_MIN, DEFAULT_MAX, DEFAULT_WRITEIN,
				listAlias);

		final QuestionRESTData candidatesQuestion = getQuestionWithGivenChoices(DEFAULT_ALIAS, DEFAULT_ACCUMULATION, DEFAULT_MIN, DEFAULT_MAX,
				DEFAULT_WRITEIN, candidatesAlias);
		candidatesQuestion.setFusions(
				Arrays.asList(Arrays.asList(candidateAttributes.get(0).getAlias()), Arrays.asList(candidateAttributes.get(0).getAlias())));

		final List<QuestionRESTData> questions = asList(listQuestion, candidatesQuestion);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(integerValidator.validate(anyString())).thenReturn(1);

		// Executing
		classUnderTest.validate(questions, listAlias, customAbstractBindingResult);
		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("contest.questions.fusions.duplicatedAlias", customAbstractBindingResult.getFieldError("fusions").getCode());
	}
}
