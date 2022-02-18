/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.validator;

import static java.util.Collections.emptyList;
import static java.util.Collections.singletonList;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.validation.AbstractBindingResult;

import ch.post.it.evoting.backoffice.election.information.ballot.service.BallotService;
import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotData;
import ch.post.it.evoting.configuration.core.commons.error.CustomAbstractBindingResult;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;
import ch.post.it.evoting.configuration.core.contest.rest.resource.AttributeExtraDataValueRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.AttributeRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ExtraDataTypeValueRESTData;

public class ContestAttributesValidatorTest extends ContestValidatorsBaseTestCase {

	/**
	 * The custom abstract binding result.
	 */
	private AbstractBindingResult customAbstractBindingResult;

	/**
	 * The mocked ballot service.
	 */
	@Mock
	private BallotService mockedBallotService;

	/**
	 * The mocked contest fieldStrictness validator
	 */
	@Mock
	private FieldStrictnessValidator fieldStrictnessValidator;

	/**
	 * The class under test.
	 */
	@InjectMocks
	private ContestAttributesValidator classUnderTest;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		classUnderTest = new ContestAttributesValidator();
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test validate happy path of list&candidates model.
	 */
	@Test
	public void testValidateHappyPath() {

		// Preparation
		final BallotData ballotData = getBallotData();
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		final AttributeRESTData listAttributeToValidate = getAttribute(ExtraDataType.TYPE_LIST, extraDataTypes);
		final List<AttributeRESTData> candidateAttributes = getAttributes(2, ExtraDataType.TYPE_CANDIDATE, extraDataTypes);
		listAttributeToValidate.setChildren(candidateAttributes);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(mockedBallotService.getBallotById("1")).thenReturn(ballotData);
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);

		// Executing
		classUnderTest.validate(extraDataTypes, singletonList(listAttributeToValidate), customAbstractBindingResult);

		// Verifying
		assertEquals(0, customAbstractBindingResult.getFieldErrors().size());
	}

	/**
	 * Test validate there is an error when the attribute has null alias.
	 */
	@Test
	public void testValidateNullAttributeAliasAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();
		final AttributeRESTData attributeToValidate = getAttribute(ExtraDataType.TYPE_LIST, extraDataTypes);
		attributeToValidate.setAlias(null);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);

		// Executing
		classUnderTest.validate(extraDataTypes, singletonList(attributeToValidate), customAbstractBindingResult);

		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertNotNull(customAbstractBindingResult.getFieldError("attributeAlias"));
		assertEquals("contest.attributeAlias.null", customAbstractBindingResult.getFieldError("attributeAlias").getCode());
	}

	/**
	 * Test validate there is an error when the attribute alias is too long.
	 */
	@Test
	public void testValidateTooLongAttributeAliasAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();
		final AttributeRESTData attributeToValidate = getAttribute(ExtraDataType.TYPE_LIST, extraDataTypes);
		attributeToValidate.setAlias("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);

		// Executing
		classUnderTest.validate(extraDataTypes, singletonList(attributeToValidate), customAbstractBindingResult);

		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertNotNull(customAbstractBindingResult.getFieldError("attributeAlias"));
		assertEquals("contest.attributeAlias.tooLong", customAbstractBindingResult.getFieldError("attributeAlias").getCode());
	}

	/**
	 * Test validate there is an error when the same attribute alias is used in more than one attribute.
	 */
	@Test
	public void testValidateDuplicatedAliasAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();
		final AttributeRESTData firstAttributeToValidate = getAttribute(ExtraDataType.TYPE_LIST, extraDataTypes);
		firstAttributeToValidate.setAlias("alias");
		final AttributeRESTData secondAttributeToValidate = getAttribute(ExtraDataType.TYPE_LIST, extraDataTypes);
		secondAttributeToValidate.setAlias("alias");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);

		// Executing
		classUnderTest.validate(extraDataTypes, Arrays.asList(firstAttributeToValidate, secondAttributeToValidate), customAbstractBindingResult);

		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertNotNull(customAbstractBindingResult.getFieldError("attributeAlias"));
		assertEquals("contest.attributeAlias.notUnique", customAbstractBindingResult.getFieldError("attributeAlias").getCode());
	}

	/**
	 * Test validate there is an error when the attribute alias contains HTML tags.
	 */
	@Test
	public void testValidateHtmlTagsInAttributeAliasAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();
		final AttributeRESTData attributeToValidate = getAttribute(ExtraDataType.TYPE_LIST, extraDataTypes);
		attributeToValidate.setAlias("<alias>");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);

		// Executing
		classUnderTest.validate(extraDataTypes, singletonList(attributeToValidate), customAbstractBindingResult);

		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertNotNull(customAbstractBindingResult.getFieldError("attributeAlias"));
		assertEquals("contest.attributeAlias.htmlTags", customAbstractBindingResult.getFieldError("attributeAlias").getCode());
	}

	/**
	 * Validates that there is an error when one of the extraDataTypes has a null name.
	 */
	@Test
	public void testValidateNullAttributeExtraDataTypeAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();
		final AttributeRESTData attribute = getAttribute(ExtraDataType.TYPE_LIST, extraDataTypes);
		attribute.setExtraDataType(null);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);

		// Executing
		classUnderTest.validate(extraDataTypes, singletonList(attribute), customAbstractBindingResult);

		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertNotNull(customAbstractBindingResult.getFieldError("attributeExtraDataType"));
		assertEquals("contest.attributeExtraDataType.null", customAbstractBindingResult.getFieldError("attributeExtraDataType").getCode());
	}

	/**
	 * Test that there is an error when one of the extraDataTypes contains HTML tags.
	 */
	@Test
	public void testValidateAttributeExtraDataTypeContainsHtmlTagsAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();
		final AttributeRESTData attribute = getAttribute(ExtraDataType.TYPE_LIST, extraDataTypes);
		attribute.setExtraDataType("<type_candidate>");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);

		// Executing
		classUnderTest.validate(extraDataTypes, singletonList(attribute), customAbstractBindingResult);

		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertNotNull(customAbstractBindingResult.getFieldError("attributeExtraDataType"));
		assertEquals("contest.attributeExtraDataType.contains.htmlTags",
				customAbstractBindingResult.getFieldError("attributeExtraDataType").getCode());
	}

	/**
	 * Test that there is an error when one of the extraDataTypes does not belong to the contest extra data types.
	 */
	@Test
	public void testValidateNotValidAttributeExtraDataTypeAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();
		final AttributeRESTData attribute = getAttribute(ExtraDataType.TYPE_LIST, extraDataTypes);
		attribute.setExtraDataType("RandomExtraDataType");

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);

		// Executing
		classUnderTest.validate(extraDataTypes, singletonList(attribute), customAbstractBindingResult);

		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertNotNull(customAbstractBindingResult.getFieldError("attributeExtraDataType"));
		assertEquals("contest.attributeExtraDataType.notValid", customAbstractBindingResult.getFieldError("attributeExtraDataType").getCode());
	}

	/**
	 * Test that there is an error when the extraDataValues are null.
	 */
	@Test
	public void testValidateExtraDataValuesDontMatchExtraDataTypesAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();
		final AttributeRESTData attribute = getAttribute(ExtraDataType.TYPE_LIST, extraDataTypes);
		attribute.setAttributeExtraDataValues(emptyList());

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);

		// Executing
		classUnderTest.validate(extraDataTypes, singletonList(attribute), customAbstractBindingResult);

		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("contest.attributeExtraDataValues.not.match.contestExtraDataTypes",
				customAbstractBindingResult.getFieldError("attributeExtraDataValues").getCode());
	}

	/**
	 * Test that there is an error when the extraDataValues does not match with extradatatypes
	 */
	@Test
	public void testValidateNullAttributeExtraDataValuesAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();
		final AttributeRESTData attribute = getAttribute(ExtraDataType.TYPE_LIST, extraDataTypes);
		attribute.setAttributeExtraDataValues(null);

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);

		// Executing
		classUnderTest.validate(extraDataTypes, singletonList(attribute), customAbstractBindingResult);

		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("contest.attributeExtraDataValues.null", customAbstractBindingResult.getFieldError("attributeExtraDataValues").getCode());
	}

	/**
	 * Test that there is an error when one of the extraDataValues has a too long text.
	 */
	@Test
	public void testValidateTooLongAttributeExtraDataValueTextAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		final AttributeExtraDataValueRESTData attributeExtraDataValueRequest = new AttributeExtraDataValueRESTData();

		final char[] longText = new char[2500];
		Arrays.fill(longText, 'a');
		attributeExtraDataValueRequest.setText(new String(longText));
		final AttributeRESTData attribute = getAttribute(ExtraDataType.TYPE_LIST, extraDataTypes);
		attribute.setAttributeExtraDataValues(singletonList(attributeExtraDataValueRequest));

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);

		// Executing
		classUnderTest.validate(extraDataTypes, singletonList(attribute), customAbstractBindingResult);

		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("contest.attributeExtraDataValue.tooLong", customAbstractBindingResult.getFieldError("attributeExtraDataValue").getCode());
	}

	/**
	 * Test that there is an error when one of the extraDataValues has a too long text.
	 */
	@Test
	public void testValidateAttributeExtraDataValueContainsHtmlTagsAndGetError() {

		// Preparation
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();

		final AttributeExtraDataValueRESTData attributeExtraDataValueRequest = new AttributeExtraDataValueRESTData();
		attributeExtraDataValueRequest.setText("<attributeExtraDataValueName>");

		final AttributeRESTData attribute = getAttribute(ExtraDataType.TYPE_LIST, extraDataTypes);
		attribute.setAttributeExtraDataValues(singletonList(attributeExtraDataValueRequest));

		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);

		// Executing
		classUnderTest.validate(extraDataTypes, singletonList(attribute), customAbstractBindingResult);

		// Verifying
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("contest.attributeExtraDataValue.contains.htmlTags",
				customAbstractBindingResult.getFieldError("attributeExtraDataValue").getCode());
	}

}
