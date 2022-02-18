/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.validator;

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.Collections.singletonList;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.validation.AbstractBindingResult;

import ch.post.it.evoting.configuration.core.commons.error.CustomAbstractBindingResult;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;
import ch.post.it.evoting.configuration.core.contest.rest.resource.AttributeRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ExtraDataTypeValueRESTData;

public class ContestTranslationsAttributesValidatorTest extends ContestValidatorsBaseTestCase {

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
	 * The class under test.
	 */
	@InjectMocks
	private ContestTranslationsAttributesValidator classUnderTest;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		classUnderTest = new ContestTranslationsAttributesValidator();
		MockitoAnnotations.initMocks(this);
	}

	@Test
	public void testValidateTranslationsHappyPath() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		final AttributeRESTData listAttributeToValidate = getAttribute(ExtraDataType.TYPE_LIST, extraDataTypes);
		final List<AttributeRESTData> candidateAttributes = getAttributes(2, ExtraDataType.TYPE_CANDIDATE, extraDataTypes);
		listAttributeToValidate.setChildren(candidateAttributes);

		final List<AttributeRESTData> requestAttributes = asList(listAttributeToValidate);
		final List<AttributeRESTData> translationsAttributes = new ArrayList<>(singletonList(listAttributeToValidate));

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);

		// Verifying
		classUnderTest.validateAttributes(extraDataTypes, requestAttributes, translationsAttributes, customAbstractBindingResult);

		assertThat(customAbstractBindingResult.getErrorCount(), is(0));

	}

	@Test
	public void testValidateTranslationsAttributesNumberNotMatchWithAttributesNumber() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		final AttributeRESTData listAttributeToValidate = getAttribute(ExtraDataType.TYPE_LIST, extraDataTypes);
		final AttributeRESTData listAttributeToValidate2 = getAttribute(ExtraDataType.TYPE_LIST, extraDataTypes);
		final List<AttributeRESTData> candidateAttributes = getAttributes(2, ExtraDataType.TYPE_CANDIDATE, extraDataTypes);
		listAttributeToValidate.setChildren(candidateAttributes);

		final List<AttributeRESTData> requestAttributes = asList(listAttributeToValidate, listAttributeToValidate2);
		final List<AttributeRESTData> translationsAttributes = new ArrayList<>(singletonList(listAttributeToValidate));

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);

		// Verifying
		classUnderTest.validateAttributes(extraDataTypes, requestAttributes, translationsAttributes, customAbstractBindingResult);

		assertThat(customAbstractBindingResult.getErrorCount(), is(1));
		assertThat("contest.translation.attributes.invalid.count", is(customAbstractBindingResult.getFieldError("translationAttributes").getCode()));

	}

	@Test
	public void testValidateTranslationsAttributeExtraDataValues() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		final AttributeRESTData listAttributeToValidate = getAttribute(ExtraDataType.TYPE_LIST, extraDataTypes);
		final List<AttributeRESTData> candidateAttributes = getAttributes(2, ExtraDataType.TYPE_CANDIDATE, extraDataTypes);
		listAttributeToValidate.setChildren(candidateAttributes);

		final List<AttributeRESTData> translationsModifiedListAttributes = singletonList(listAttributeToValidate);
		translationsModifiedListAttributes.get(0).setAttributeExtraDataValues(emptyList());

		final List<AttributeRESTData> requestAttributes = singletonList(listAttributeToValidate);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);

		// Verifying
		classUnderTest.validateAttributes(extraDataTypes, requestAttributes, translationsModifiedListAttributes, customAbstractBindingResult);

		assertThat(customAbstractBindingResult.getErrorCount(), is(1));
		assertThat("contest.translations.attributeExtraDataValues.not.match.contestExtraDataTypes",
				is(customAbstractBindingResult.getFieldError("translationsAttributeExtraDataValues").getCode()));
	}

	@Test
	public void testValidateTranslationsAttributesExtraDataTypeNotFound() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		final AttributeRESTData listAttributeToValidate = getAttribute(ExtraDataType.TYPE_LIST, extraDataTypes);
		final List<AttributeRESTData> candidateAttributes = getAttributes(2, ExtraDataType.TYPE_CANDIDATE, extraDataTypes);
		listAttributeToValidate.setChildren(candidateAttributes);

		final List<AttributeRESTData> requestAttributes = asList(listAttributeToValidate);

		final List<AttributeRESTData> translationsAttributes = new ArrayList<>(singletonList(listAttributeToValidate));
		translationsAttributes.get(0).setExtraDataType("notfound");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);

		// Verifying
		classUnderTest.validateAttributes(extraDataTypes, requestAttributes, translationsAttributes, customAbstractBindingResult);

		assertThat(customAbstractBindingResult.getErrorCount(), is(1));

		assertThat("contest.translations.attributeExtraDataType.notFound",
				is(customAbstractBindingResult.getFieldError("translationsAttributeExtraDataType").getCode()));

	}

}
