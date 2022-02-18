/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.validator;

import static java.util.Collections.singletonList;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashMap;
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
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.configuration.core.commons.error.CustomAbstractBindingResult;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;
import ch.post.it.evoting.configuration.core.contest.rest.resource.AttributeRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.CreateUpdateContestRESTRequest;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ExtraDataTypeValueRESTData;

/**
 * The class ContestDataValidatorTest
 */
public class ContestDataValidatorTest extends ContestValidatorsBaseTestCase {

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
	 * The mocked field strictness validator
	 */
	@Mock
	private ContestAttributesValidator contestAttributesValidator;

	/**
	 * The mocked contest translations validator
	 */
	@Mock
	private ContestTranslationsValidator contestTranslationsValidator;

	/**
	 * The mocked contest questions validator
	 */
	@Mock
	private ContestQuestionsValidator contestQuestionsValidator;

	/**
	 * The class under test.
	 */
	@InjectMocks
	private ContestDataValidator classUnderTest;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		classUnderTest = new ContestDataValidator();
		MockitoAnnotations.initMocks(this);
	}

	/**
	 * Test validate happy path.
	 */
	@Test
	public void testValidateHappyPath() {

		// Preparation
		final BallotData ballotData = getBallotData();
		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		createUpdateContestRESTRequest.setExtraDataTypes(getListAndCandidatesExtraDataTypes());
		customAbstractBindingResult = new CustomAbstractBindingResult(CUSTOM_BINDING_NAME);

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(mockedBallotService.getBallotById(TEST_BALLOT_ID)).thenReturn(ballotData);
		doNothing().when(contestAttributesValidator).validate(anyObject(), anyObject(), anyObject());
		doNothing().when(contestQuestionsValidator).validate(anyObject(), anyObject(), anyObject());
		doNothing().when(contestTranslationsValidator).validate(anyObject(), anyObject());
		doNothing().when(contestTranslationsValidator).validate(anyObject(), anyObject());

		// Executing
		classUnderTest.validate(createUpdateContestRESTRequest, customAbstractBindingResult);

		// Verifying
		verify(mockedBallotService).getBallotById(TEST_BALLOT_ID);
		assertEquals(0, customAbstractBindingResult.getFieldErrors().size());
	}

	/**
	 * Test for checking that the validation of a contest REST request with null mandatory fields throw an error.
	 */
	@Test
	public void testValidateNullMandatoryFieldsAndGetError() {

		// Preparation
		final BallotData ballotData = getBallotData();
		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		createUpdateContestRESTRequest.setTitle(null);
		createUpdateContestRESTRequest.setAlias(null);
		createUpdateContestRESTRequest.setExtraDataTypes(null);

		customAbstractBindingResult = new CustomAbstractBindingResult(CUSTOM_BINDING_NAME);

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(mockedBallotService.getBallotById(TEST_BALLOT_ID)).thenReturn(ballotData);
		doNothing().when(contestAttributesValidator).validate(anyObject(), anyObject(), anyObject());
		doNothing().when(contestTranslationsValidator).validate(anyObject(), anyObject());

		// Executing
		classUnderTest.validate(createUpdateContestRESTRequest, customAbstractBindingResult);

		// Verifying
		verify(mockedBallotService).getBallotById(TEST_BALLOT_ID);
		assertEquals(3, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("contest.title.null", customAbstractBindingResult.getFieldError("title").getCode());
		assertEquals("contest.alias.null", customAbstractBindingResult.getFieldError("alias").getCode());
		assertEquals("contest.extraDataTypes.null", customAbstractBindingResult.getFieldError("extraDataTypes").getCode());
	}

	/**
	 * Test for checking that the validation of a contest REST request with null optional fields do not throw an error.
	 */
	@Test
	public void testValidateNullOptionalFieldsAndGetNoErrors() {

		// Preparation
		final BallotData ballotData = getBallotData();
		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		createUpdateContestRESTRequest.setAttributes(null);
		createUpdateContestRESTRequest.setFullBlank("true");
		createUpdateContestRESTRequest.setExtraDataTypes(getListAndCandidatesExtraDataTypes());
		createUpdateContestRESTRequest.setMode(Mode.update.name());

		customAbstractBindingResult = new CustomAbstractBindingResult(CUSTOM_BINDING_NAME);

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(mockedBallotService.getBallotById(TEST_BALLOT_ID)).thenReturn(ballotData);
		doNothing().when(contestAttributesValidator).validate(anyObject(), anyObject(), anyObject());
		doNothing().when(contestTranslationsValidator).validate(anyObject(), anyObject());

		// Executing
		classUnderTest.validate(createUpdateContestRESTRequest, customAbstractBindingResult);

		// Verifying
		verify(mockedBallotService).getBallotById(TEST_BALLOT_ID);
		assertEquals(0, customAbstractBindingResult.getFieldErrors().size());

	}

	/**
	 * Test for validating that too long parameters in contest REST request throw an error when validating it.
	 */
	@Test
	public void testValidateTooLongParametersAndGetErrors() {

		// Preparation
		final BallotData ballotData = getBallotData();
		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		createUpdateContestRESTRequest
				.setTitle("ThisIsATitleThatExceedsTheMaxLengthAllowedOnThisParameterBecauseTheTheLengthOfThisTextIsLargerThanTheMaximum");
		createUpdateContestRESTRequest.setAlias("ThisIsAnAliasThatExceedsTheMaxLengthAllowedOnThisParameter");
		createUpdateContestRESTRequest.setDescription(
				"MoreThan500Charactersaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa");
		createUpdateContestRESTRequest.setExplanationText(
				"MoreThan500Charactersaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa");

		createUpdateContestRESTRequest.setExtraDataTypes(getListAndCandidatesExtraDataTypes());

		customAbstractBindingResult = new CustomAbstractBindingResult(CUSTOM_BINDING_NAME);

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(mockedBallotService.getBallotById(TEST_BALLOT_ID)).thenReturn(ballotData);
		doNothing().when(contestAttributesValidator).validate(anyObject(), anyObject(), anyObject());
		doNothing().when(contestQuestionsValidator).validate(anyObject(), anyObject(), anyObject());
		doNothing().when(contestTranslationsValidator).validate(anyObject(), anyObject());

		// Executing
		classUnderTest.validate(createUpdateContestRESTRequest, customAbstractBindingResult);

		// Verifying
		verify(mockedBallotService).getBallotById(TEST_BALLOT_ID);
		assertEquals(4, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("contest.title.tooLong", customAbstractBindingResult.getFieldError("title").getCode());
		assertEquals("contest.alias.tooLong", customAbstractBindingResult.getFieldError("alias").getCode());
		assertEquals("contest.description.tooLong", customAbstractBindingResult.getFieldError("description").getCode());
		assertEquals("contest.explanationText.tooLong", customAbstractBindingResult.getFieldError("explanationText").getCode());

	}

	/**
	 * Test validate get errors when contest contain parameters with HTML tags.
	 */
	@Test
	public void testValidateBasicParametersWithHtmlTagsAndGetErrors() {

		// Preparation
		final BallotData ballotData = getBallotData();
		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();
		createUpdateContestRESTRequest.setExtraDataTypes(extraDataTypes);
		createUpdateContestRESTRequest.setTitle("<IsThisTitleCorrect>");
		createUpdateContestRESTRequest.setAlias("<ThisIsAnAlias!>");
		createUpdateContestRESTRequest.setDescription("<wrongFormatDescription>");
		createUpdateContestRESTRequest.setExplanationText("<wrongExplanationText>");
		customAbstractBindingResult = new CustomAbstractBindingResult(CUSTOM_BINDING_NAME);

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(mockedBallotService.getBallotById(TEST_BALLOT_ID)).thenReturn(ballotData);
		doNothing().when(contestAttributesValidator).validate(anyObject(), anyObject(), anyObject());
		doNothing().when(contestQuestionsValidator).validate(anyObject(), anyObject(), anyObject());
		doNothing().when(contestTranslationsValidator).validate(anyObject(), anyObject());

		// Executing
		classUnderTest.validate(createUpdateContestRESTRequest, customAbstractBindingResult);

		// Verifying
		verify(mockedBallotService).getBallotById(TEST_BALLOT_ID);
		assertEquals(4, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("contest.title.htmlTags", customAbstractBindingResult.getFieldError("title").getCode());
		assertEquals("contest.alias.htmlTags", customAbstractBindingResult.getFieldError("alias").getCode());
		assertEquals("contest.description.htmlTags", customAbstractBindingResult.getFieldError("description").getCode());
		assertEquals("contest.explanationText.htmlTags", customAbstractBindingResult.getFieldError("explanationText").getCode());

	}

	/**
	 * Test for validating that there is an error when contest REST request does not contain extra data types.
	 */
	@Test
	public void testValidateNullContestExtraDataTypesAndGetError() {

		// Preparation
		final BallotData ballotData = getBallotData();
		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();
		final List<AttributeRESTData> listAttributes = getAttributes(2, ExtraDataType.TYPE_LIST, extraDataTypes);

		createUpdateContestRESTRequest.setAttributes(listAttributes);
		createUpdateContestRESTRequest.setExtraDataTypes(null);

		customAbstractBindingResult = new CustomAbstractBindingResult(CUSTOM_BINDING_NAME);

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(mockedBallotService.getBallotById(TEST_BALLOT_ID)).thenReturn(ballotData);
		doNothing().when(contestAttributesValidator).validate(anyObject(), anyObject(), anyObject());
		doNothing().when(contestTranslationsValidator).validate(anyObject(), anyObject());

		// Executing
		classUnderTest.validate(createUpdateContestRESTRequest, customAbstractBindingResult);

		// Verifying
		verify(mockedBallotService).getBallotById(TEST_BALLOT_ID);
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertNotNull(customAbstractBindingResult.getFieldError("extraDataTypes"));
		assertEquals("contest.extraDataTypes.null", customAbstractBindingResult.getFieldError("extraDataTypes").getCode());
	}

	/**
	 * Test for validating that there is an error when one of the extraDataTypes has a null name.
	 */
	@Test
	public void testValidateNullContestExtraDataTypeNameAndGetError() {

		// Preparation
		final BallotData ballotData = getBallotData();
		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();
		final List<AttributeRESTData> listAttributes = getAttributes(2, ExtraDataType.TYPE_LIST, extraDataTypes);

		createUpdateContestRESTRequest.setAttributes(listAttributes);

		extraDataTypes.remove(ExtraDataType.TYPE_LIST.name());
		extraDataTypes.remove(ExtraDataType.TYPE_CANDIDATE.name());
		extraDataTypes.put("", singletonList(new ExtraDataTypeValueRESTData()));
		createUpdateContestRESTRequest.setExtraDataTypes(extraDataTypes);

		customAbstractBindingResult = new CustomAbstractBindingResult(CUSTOM_BINDING_NAME);

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(mockedBallotService.getBallotById(TEST_BALLOT_ID)).thenReturn(ballotData);
		doNothing().when(contestAttributesValidator).validate(anyObject(), anyObject(), anyObject());
		doNothing().when(contestTranslationsValidator).validate(anyObject(), anyObject());

		// Executing
		classUnderTest.validate(createUpdateContestRESTRequest, customAbstractBindingResult);

		// Verifying
		verify(mockedBallotService).getBallotById(TEST_BALLOT_ID);
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertNotNull(customAbstractBindingResult.getFieldError("extraDataTypeName"));
		assertEquals("contest.extraDataTypeName.null", customAbstractBindingResult.getFieldError("extraDataTypeName").getCode());
	}

	/**
	 * Test for validating that there is an error when one of the extraDataType names is too long.
	 */
	@Test
	public void testValidateTooLongContestExtraDataTypeNameAndGetError() {

		// Preparation
		final BallotData ballotData = getBallotData();
		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();

		final ExtraDataTypeValueRESTData listExtraDataTypeValue = new ExtraDataTypeValueRESTData();
		listExtraDataTypeValue.setName("Test ExtraDataTypeValue name");
		listExtraDataTypeValue.setKey("name");
		listExtraDataTypeValue.setOrder(0);

		final Map<String, List<ExtraDataTypeValueRESTData>> contestExtraDataTypes = new HashMap<>();
		contestExtraDataTypes.put("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
				singletonList(listExtraDataTypeValue));

		createUpdateContestRESTRequest.setExtraDataTypes(contestExtraDataTypes);

		customAbstractBindingResult = new CustomAbstractBindingResult(CUSTOM_BINDING_NAME);

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(mockedBallotService.getBallotById(TEST_BALLOT_ID)).thenReturn(ballotData);
		doNothing().when(contestAttributesValidator).validate(anyObject(), anyObject(), anyObject());
		doNothing().when(contestTranslationsValidator).validate(anyObject(), anyObject());

		// Executing
		classUnderTest.validate(createUpdateContestRESTRequest, customAbstractBindingResult);

		// Verifying
		verify(mockedBallotService).getBallotById(TEST_BALLOT_ID);
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertNotNull(customAbstractBindingResult.getFieldError("extraDataTypeName"));
		assertEquals("contest.extraDataTypeName.tooLong", customAbstractBindingResult.getFieldError("extraDataTypeName").getCode());
	}

	/**
	 * Test for validating that there is an error when one of the extraDataTypes name contains HTML tags.
	 */
	@Test
	public void testValidateContestExtraDataTypeNameContainsHTMLTagsAndGetError() {

		// Preparation
		final BallotData ballotData = getBallotData();
		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();

		final ExtraDataTypeValueRESTData listExtraDataTypeValue = new ExtraDataTypeValueRESTData();
		listExtraDataTypeValue.setName("Test ExtraDataTypeValue name");
		listExtraDataTypeValue.setKey("name");
		listExtraDataTypeValue.setOrder(0);

		final Map<String, List<ExtraDataTypeValueRESTData>> contestExtraDataTypes = new HashMap<>();
		contestExtraDataTypes.put("<extraDataTypeName>", singletonList(listExtraDataTypeValue));

		createUpdateContestRESTRequest.setExtraDataTypes(contestExtraDataTypes);

		customAbstractBindingResult = new CustomAbstractBindingResult(CUSTOM_BINDING_NAME);

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(mockedBallotService.getBallotById(TEST_BALLOT_ID)).thenReturn(ballotData);
		doNothing().when(contestAttributesValidator).validate(anyObject(), anyObject(), anyObject());
		doNothing().when(contestTranslationsValidator).validate(anyObject(), anyObject());

		// Executing
		classUnderTest.validate(createUpdateContestRESTRequest, customAbstractBindingResult);

		// Verifying
		verify(mockedBallotService).getBallotById(TEST_BALLOT_ID);
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertNotNull(customAbstractBindingResult.getFieldError("extraDataTypeName"));
		assertEquals("contest.extraDataTypeName.contains.htmlTags", customAbstractBindingResult.getFieldError("extraDataTypeName").getCode());
	}

	/**
	 * Test for validating that there is an error when one of the extraDataTypes values is too long.
	 */
	@Test
	public void testValidateTooLongContestExtraDataTypeValueAndGetError() {

		// Preparation
		final BallotData ballotData = getBallotData();
		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		final ExtraDataTypeValueRESTData wrongExtraDataTypeValue = new ExtraDataTypeValueRESTData();
		wrongExtraDataTypeValue
				.setName("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa");
		wrongExtraDataTypeValue.setKey("wrongKey");
		wrongExtraDataTypeValue.setOrder(2);

		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();
		final List<AttributeRESTData> listAttributes = getAttributes(2, ExtraDataType.TYPE_LIST, extraDataTypes);

		createUpdateContestRESTRequest.setAttributes(listAttributes);

		extraDataTypes.put(ExtraDataType.TYPE_LIST.name(), singletonList(wrongExtraDataTypeValue));
		createUpdateContestRESTRequest.setExtraDataTypes(extraDataTypes);

		customAbstractBindingResult = new CustomAbstractBindingResult(CUSTOM_BINDING_NAME);

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(mockedBallotService.getBallotById(TEST_BALLOT_ID)).thenReturn(ballotData);
		doNothing().when(contestAttributesValidator).validate(anyObject(), anyObject(), anyObject());
		doNothing().when(contestTranslationsValidator).validate(anyObject(), anyObject());

		// Executing
		classUnderTest.validate(createUpdateContestRESTRequest, customAbstractBindingResult);

		// Verifying
		verify(mockedBallotService).getBallotById(TEST_BALLOT_ID);
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertNotNull(customAbstractBindingResult.getFieldError("extraDataTypeValue"));
		assertEquals("contest.extraDataTypeValue.name.tooLong", customAbstractBindingResult.getFieldError("extraDataTypeValue").getCode());
	}

	/**
	 * Test for validating that there is an error when one of the extraDataTypes value contains HTML tags.
	 */
	@Test
	public void testValidateContestExtraDataTypeValueContainsHTMLTagsAndGetError() {

		// Preparation
		final BallotData ballotData = getBallotData();
		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		final ExtraDataTypeValueRESTData wrongExtraDataTypeValue = new ExtraDataTypeValueRESTData();
		wrongExtraDataTypeValue.setName("<extraDataTypeValue>");
		wrongExtraDataTypeValue.setKey("wrongKey");
		wrongExtraDataTypeValue.setOrder(2);

		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();
		final List<AttributeRESTData> listAttributes = getAttributes(2, ExtraDataType.TYPE_LIST, extraDataTypes);

		createUpdateContestRESTRequest.setAttributes(listAttributes);

		extraDataTypes.put(ExtraDataType.TYPE_LIST.name(), singletonList(wrongExtraDataTypeValue));
		createUpdateContestRESTRequest.setExtraDataTypes(extraDataTypes);

		customAbstractBindingResult = new CustomAbstractBindingResult(CUSTOM_BINDING_NAME);

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(mockedBallotService.getBallotById(TEST_BALLOT_ID)).thenReturn(ballotData);
		doNothing().when(contestAttributesValidator).validate(anyObject(), anyObject(), anyObject());
		doNothing().when(contestTranslationsValidator).validate(anyObject(), anyObject());

		// Executing
		classUnderTest.validate(createUpdateContestRESTRequest, customAbstractBindingResult);

		// Verifying
		verify(mockedBallotService).getBallotById(TEST_BALLOT_ID);
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertNotNull(customAbstractBindingResult.getFieldError("extraDataTypeValue"));
		assertEquals("contest.extraDataTypeValue.name.contains.htmlTags", customAbstractBindingResult.getFieldError("extraDataTypeValue").getCode());
	}

	/**
	 * Test validate that there is an error when validating a contest REST request that contains a ballot not bounded to the same election event.
	 */
	@Test
	public void testValidateBallotNotBoundToEEAndGetError() {

		// Preparation
		final BallotData ballotData = getBallotData();
		final ElectionEvent ee = new ElectionEvent();
		ee.setId("unexistingAndDifferentId");
		ballotData.getBallots().get(0).setElectionEvent(ee);
		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = getCreateUpdateContestRESTRequest();
		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = getListAndCandidatesExtraDataTypes();
		createUpdateContestRESTRequest.setExtraDataTypes(extraDataTypes);

		customAbstractBindingResult = new CustomAbstractBindingResult(CUSTOM_BINDING_NAME);

		// Expectation
		when(fieldStrictnessValidator.fieldContainsIllegalCharacter(anyString())).thenReturn(false);
		when(mockedBallotService.getBallotById(TEST_BALLOT_ID)).thenReturn(ballotData);
		doNothing().when(contestAttributesValidator).validate(anyObject(), anyObject(), anyObject());
		doNothing().when(contestQuestionsValidator).validate(anyObject(), anyObject(), anyObject());
		doNothing().when(contestTranslationsValidator).validate(anyObject(), anyObject());

		// Executing
		classUnderTest.validate(createUpdateContestRESTRequest, customAbstractBindingResult);

		// Verifying
		verify(mockedBallotService).getBallotById(TEST_BALLOT_ID);
		assertEquals(1, customAbstractBindingResult.getFieldErrors().size());
		assertEquals("contest.bind.ballot.error.in.election.id", customAbstractBindingResult.getFieldError("id").getCode());
	}

}
