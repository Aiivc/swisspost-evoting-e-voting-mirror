/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import ch.post.it.evoting.configuration.core.contest.rest.resource.CreateUpdateContestRESTRequest;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.AttributeImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ContestImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ExtraDataTypeValueImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ExtraDataValueImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.QuestionImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.TranslationImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.TranslationTextImport;

public class ContestDataImportTransformerTest {

	@InjectMocks
	private final ContestDataImportTransformer classUnderTest = new ContestDataImportTransformer();

	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
	}

	@Test
	public void testFromImportToVotationCreateRequestHappyPath() {

		/* Preparation */
		final ContestImport contestImport = new ContestImport();
		contestImport.setEntityId("cid1");
		contestImport.setAlias("c alias");
		contestImport.setDescription("c descr");
		contestImport.setExplanationText("explanationText");
		contestImport.setTitle("c title");
		contestImport.setFullBlank("false");
		contestImport.setTemplate("dirDem");

		final Map<String, List<ExtraDataTypeValueImport>> extraDataTypes = new HashMap<>();
		final String firstTypeKey = "first";
		final ExtraDataTypeValueImport firstTypeValues = new ExtraDataTypeValueImport();
		firstTypeValues.setName("text");
		final String secondTypeKey = "second";
		final ExtraDataTypeValueImport secondTypeValues = new ExtraDataTypeValueImport();
		secondTypeValues.setName("text");
		extraDataTypes.put(firstTypeKey, Collections.singletonList(firstTypeValues));
		extraDataTypes.put(secondTypeKey, Collections.singletonList(secondTypeValues));
		contestImport.setExtraDataTypes(extraDataTypes);

		final String questionAlias = "q alias";
		final String firstAnswerAlias = "a1 alias";
		final String secondAnswerAlias = "a2 alias";

		final AttributeImport questionAttribute = new AttributeImport();
		questionAttribute.setAlias(questionAlias);
		questionAttribute.setExtraDataType(firstTypeKey);
		final List<ExtraDataValueImport> questionExtraDataValues = new ArrayList<>();
		final ExtraDataValueImport questionText = new ExtraDataValueImport();
		questionText.setText("q text");
		questionExtraDataValues.add(questionText);
		questionAttribute.setExtraDataValues(questionExtraDataValues);

		final AttributeImport firstAnswerAttribute = new AttributeImport();
		firstAnswerAttribute.setAlias(firstAnswerAlias);
		firstAnswerAttribute.setExtraDataType(secondTypeKey);
		final List<ExtraDataValueImport> firstAnswerExtraDataValues = new ArrayList<>();
		final ExtraDataValueImport firstAnswerText = new ExtraDataValueImport();
		firstAnswerText.setText("a1 text");
		firstAnswerExtraDataValues.add(firstAnswerText);
		firstAnswerAttribute.setExtraDataValues(firstAnswerExtraDataValues);

		final AttributeImport secondAnswerAttribute = new AttributeImport();
		secondAnswerAttribute.setAlias(secondAnswerAlias);
		secondAnswerAttribute.setExtraDataType(secondTypeKey);
		final List<ExtraDataValueImport> secondAnswerExtraDataValues = new ArrayList<>();
		final ExtraDataValueImport secondAnswerText = new ExtraDataValueImport();
		secondAnswerText.setText("a2 text");
		secondAnswerExtraDataValues.add(secondAnswerText);
		secondAnswerAttribute.setExtraDataValues(secondAnswerExtraDataValues);

		questionAttribute.setChildren(Arrays.asList(firstAnswerAttribute, secondAnswerAttribute));

		contestImport.setAttributes(Arrays.asList(questionAttribute));

		final QuestionImport questionImport = new QuestionImport();
		questionImport.setAlias(questionAlias);
		questionImport.setBlankText("q blank text");
		questionImport.setFusions(Arrays.asList(Arrays.asList("Alias1", "Alias2"), Arrays.asList("Alias3", "Alias4")));
		questionImport.setChoices(Arrays.asList(firstAnswerAlias, secondAnswerAlias));

		contestImport.setQuestions(Arrays.asList(questionImport));

		final String electionEventId = "1";

		/* Expectations */

		/* Execution */
		final CreateUpdateContestRESTRequest result = classUnderTest.fromImportToContestCreateRequest(contestImport, electionEventId);

		/* Verification */
		assertNotNull(result);
		assertEquals("c alias", result.getAlias());
		assertEquals("c descr", result.getDescription());
		assertEquals(contestImport.getExplanationText(), result.getExplanationText());
		assertEquals(electionEventId, result.getElectionEventId());
		assertEquals("create", result.getMode());
		assertEquals("c title", result.getTitle());
		assertEquals("dirDem", result.getTemplate());
		assertEquals(2, result.getExtraDataTypes().size());
		assertEquals(1, result.getExtraDataTypes().get(firstTypeKey).size());
		assertEquals("text", result.getExtraDataTypes().get(firstTypeKey).get(0).getName());
		assertEquals(1, result.getExtraDataTypes().get(secondTypeKey).size());
		assertEquals("text", result.getExtraDataTypes().get(secondTypeKey).get(0).getName());
		assertEquals(1, result.getQuestions().size());
		assertEquals(questionAlias, result.getQuestions().get(0).getAlias());
		assertEquals("q blank text", result.getQuestions().get(0).getBlankText());
		assertEquals(2, result.getQuestions().get(0).getChoices().size());
		assertEquals(1, result.getAttributes().size());
		assertEquals(questionAlias, result.getAttributes().get(0).getAlias());
		assertEquals(firstTypeKey, result.getAttributes().get(0).getExtraDataType());
		assertEquals(result.getExtraDataTypes().get(firstTypeKey).size(), result.getAttributes().get(0).getAttributeExtraDataValues().size());
		assertEquals("q text", result.getAttributes().get(0).getAttributeExtraDataValues().get(0).getText());
		assertEquals(2, result.getAttributes().get(0).getChildren().size());
		assertEquals(firstAnswerAlias, result.getAttributes().get(0).getChildren().get(0).getAlias());
		assertEquals(secondTypeKey, result.getAttributes().get(0).getChildren().get(0).getExtraDataType());
		assertEquals(result.getExtraDataTypes().get(secondTypeKey).size(),
				result.getAttributes().get(0).getChildren().get(0).getAttributeExtraDataValues().size());
		assertEquals("a1 text", result.getAttributes().get(0).getChildren().get(0).getAttributeExtraDataValues().get(0).getText());
		assertEquals(0, result.getAttributes().get(0).getChildren().get(0).getChildren().size());
		assertEquals(secondAnswerAlias, result.getAttributes().get(0).getChildren().get(1).getAlias());
		assertEquals(secondTypeKey, result.getAttributes().get(0).getChildren().get(1).getExtraDataType());
		assertEquals(result.getExtraDataTypes().get(secondTypeKey).size(),
				result.getAttributes().get(0).getChildren().get(1).getAttributeExtraDataValues().size());
		assertEquals("a2 text", result.getAttributes().get(0).getChildren().get(1).getAttributeExtraDataValues().get(0).getText());
		assertEquals(0, result.getAttributes().get(0).getChildren().get(1).getChildren().size());

		assertEquals(2, result.getQuestions().get(0).getFusions().size());
		assertEquals(2, result.getQuestions().get(0).getFusions().get(0).size());
		assertEquals(2, result.getQuestions().get(0).getFusions().get(1).size());
		assertEquals("Alias1", result.getQuestions().get(0).getFusions().get(0).get(0));
		assertEquals("Alias2", result.getQuestions().get(0).getFusions().get(0).get(1));
		assertEquals("Alias3", result.getQuestions().get(0).getFusions().get(1).get(0));
		assertEquals("Alias4", result.getQuestions().get(0).getFusions().get(1).get(1));
	}

	@Test
	public void testTranslateQuestionsHappyPath() {

		/* Preparation */
		final ContestImport contestImport = new ContestImport();
		contestImport.setEntityId("cid1");
		contestImport.setAlias("c alias");
		contestImport.setDescription("c descr");
		contestImport.setExplanationText("explanationText");
		contestImport.setTitle("c title");
		contestImport.setFullBlank("false");
		contestImport.setTemplate("dirDem");

		final Map<String, List<ExtraDataTypeValueImport>> extraDataTypes = new HashMap<>();
		final String firstTypeKey = "first";
		final ExtraDataTypeValueImport firstTypeValues = new ExtraDataTypeValueImport();
		firstTypeValues.setName("text");
		final String secondTypeKey = "second";
		final ExtraDataTypeValueImport secondTypeValues = new ExtraDataTypeValueImport();
		secondTypeValues.setName("text");
		extraDataTypes.put(firstTypeKey, Collections.singletonList(firstTypeValues));
		extraDataTypes.put(secondTypeKey, Collections.singletonList(secondTypeValues));
		contestImport.setExtraDataTypes(extraDataTypes);

		final String questionAlias = "q alias";
		final String firstAnswerAlias = "a1 alias";
		final String secondAnswerAlias = "a2 alias";

		final AttributeImport questionAttribute = new AttributeImport();
		questionAttribute.setAlias(questionAlias);
		questionAttribute.setExtraDataType(firstTypeKey);
		final List<ExtraDataValueImport> questionExtraDataValues = new ArrayList<>();
		final ExtraDataValueImport questionText = new ExtraDataValueImport();
		questionText.setText("q text");
		questionExtraDataValues.add(questionText);
		questionAttribute.setExtraDataValues(questionExtraDataValues);

		final AttributeImport firstAnswerAttribute = new AttributeImport();
		firstAnswerAttribute.setAlias(firstAnswerAlias);
		firstAnswerAttribute.setExtraDataType(secondTypeKey);
		final List<ExtraDataValueImport> firstAnswerExtraDataValues = new ArrayList<>();
		final ExtraDataValueImport firstAnswerText = new ExtraDataValueImport();
		firstAnswerText.setText("a1 text");
		firstAnswerExtraDataValues.add(firstAnswerText);
		firstAnswerAttribute.setExtraDataValues(firstAnswerExtraDataValues);

		final AttributeImport secondAnswerAttribute = new AttributeImport();
		secondAnswerAttribute.setAlias(secondAnswerAlias);
		secondAnswerAttribute.setExtraDataType(secondTypeKey);
		final List<ExtraDataValueImport> secondAnswerExtraDataValues = new ArrayList<>();
		final ExtraDataValueImport secondAnswerText = new ExtraDataValueImport();
		secondAnswerText.setText("a2 text");
		secondAnswerExtraDataValues.add(secondAnswerText);
		secondAnswerAttribute.setExtraDataValues(secondAnswerExtraDataValues);

		questionAttribute.setChildren(Arrays.asList(firstAnswerAttribute, secondAnswerAttribute));

		contestImport.setAttributes(Arrays.asList(questionAttribute));

		final QuestionImport questionImport = new QuestionImport();
		questionImport.setAlias(questionAlias);
		questionImport.setBlankText("q blank text");
		questionImport.setChoices(Arrays.asList(firstAnswerAlias, secondAnswerAlias));

		contestImport.setQuestions(Arrays.asList(questionImport));

		final String electionEventId = "1";

		final TranslationTextImport translationTextImport = new TranslationTextImport();
		translationTextImport.setDescription("c descr in German");
		translationTextImport.setExplanationText("explanationText in German");
		translationTextImport.setTitle("c title in German");

		final Map<String, List<ExtraDataTypeValueImport>> extraDataTypesTranslation = new HashMap<>();
		final ExtraDataTypeValueImport firstTypeValuesTranslation = new ExtraDataTypeValueImport();
		firstTypeValuesTranslation.setName("text in German");
		final ExtraDataTypeValueImport secondTypeValuesTranslation = new ExtraDataTypeValueImport();
		secondTypeValuesTranslation.setName("text in German");
		extraDataTypesTranslation.put(firstTypeKey, Collections.singletonList(firstTypeValuesTranslation));
		extraDataTypesTranslation.put(secondTypeKey, Collections.singletonList(secondTypeValuesTranslation));
		translationTextImport.setExtraDataTypes(extraDataTypesTranslation);

		final AttributeImport questionAttributeTranslation = new AttributeImport();
		questionAttributeTranslation.setAlias(questionAlias);
		questionAttributeTranslation.setExtraDataType(firstTypeKey);
		final List<ExtraDataValueImport> questionExtraDataValuesTranslation = new ArrayList<>();
		final ExtraDataValueImport questionTextTranslation = new ExtraDataValueImport();
		questionTextTranslation.setText("q text in German");
		questionExtraDataValuesTranslation.add(questionTextTranslation);
		questionAttributeTranslation.setExtraDataValues(questionExtraDataValuesTranslation);

		final AttributeImport firstAnswerAttributeTranslation = new AttributeImport();
		firstAnswerAttributeTranslation.setAlias(firstAnswerAlias);
		firstAnswerAttributeTranslation.setExtraDataType(secondTypeKey);
		final List<ExtraDataValueImport> firstAnswerExtraDataValuesTranslation = new ArrayList<>();
		final ExtraDataValueImport firstAnswerTextTranslation = new ExtraDataValueImport();
		firstAnswerTextTranslation.setText("a1 text in German");
		firstAnswerExtraDataValuesTranslation.add(firstAnswerTextTranslation);
		firstAnswerAttributeTranslation.setExtraDataValues(firstAnswerExtraDataValuesTranslation);

		final AttributeImport secondAnswerAttributeTranslation = new AttributeImport();
		secondAnswerAttributeTranslation.setAlias(secondAnswerAlias);
		secondAnswerAttributeTranslation.setExtraDataType(secondTypeKey);
		final List<ExtraDataValueImport> secondAnswerExtraDataValuesTranslation = new ArrayList<>();
		final ExtraDataValueImport secondAnswerTextTranslation = new ExtraDataValueImport();
		secondAnswerTextTranslation.setText("a2 text in German");
		secondAnswerExtraDataValuesTranslation.add(secondAnswerTextTranslation);
		secondAnswerAttributeTranslation.setExtraDataValues(secondAnswerExtraDataValuesTranslation);

		questionAttributeTranslation.setChildren(Arrays.asList(firstAnswerAttributeTranslation, secondAnswerAttributeTranslation));

		translationTextImport.setAttributes(Arrays.asList(questionAttributeTranslation));

		final QuestionImport questionImportTranslation = new QuestionImport();
		questionImportTranslation.setAlias(questionAlias);
		questionImportTranslation.setBlankText("q blank text in German");
		questionImportTranslation.setChoices(Arrays.asList(firstAnswerAlias, secondAnswerAlias));

		translationTextImport.setQuestions(Arrays.asList(questionImportTranslation));

		final TranslationImport translationImport = new TranslationImport();
		translationImport.setEntityId("cid1");
		translationImport.setLocale("de-CH");

		translationImport.setTexts(translationTextImport);

		final List<TranslationImport> translationImports = new ArrayList<TranslationImport>();
		translationImports.add(translationImport);

		/* Expectations */

		/* Execution */
		final CreateUpdateContestRESTRequest result = classUnderTest.fromImportToContestUpdateRequest(contestImport, electionEventId, translationImports);

		assertNotNull(result);
		assertEquals("c alias", result.getAlias());
		assertEquals("c descr", result.getDescription());
		assertEquals(contestImport.getExplanationText(), result.getExplanationText());
		assertEquals(electionEventId, result.getElectionEventId());
		assertEquals("update", result.getMode());
		assertEquals("c title", result.getTitle());
		assertEquals("dirDem", result.getTemplate());
		assertEquals(2, result.getExtraDataTypes().size());
		assertEquals(1, result.getExtraDataTypes().get(firstTypeKey).size());
		assertEquals("text", result.getExtraDataTypes().get(firstTypeKey).get(0).getName());
		assertEquals(1, result.getExtraDataTypes().get(secondTypeKey).size());
		assertEquals("text", result.getExtraDataTypes().get(secondTypeKey).get(0).getName());
		assertEquals(1, result.getQuestions().size());
		assertEquals(questionAlias, result.getQuestions().get(0).getAlias());
		assertEquals("q blank text", result.getQuestions().get(0).getBlankText());
		assertEquals(2, result.getQuestions().get(0).getChoices().size());
		assertEquals(1, result.getAttributes().size());
		assertEquals(questionAlias, result.getAttributes().get(0).getAlias());
		assertEquals(firstTypeKey, result.getAttributes().get(0).getExtraDataType());
		assertEquals(result.getExtraDataTypes().get(firstTypeKey).size(), result.getAttributes().get(0).getAttributeExtraDataValues().size());
		assertEquals("q text", result.getAttributes().get(0).getAttributeExtraDataValues().get(0).getText());
		assertEquals(2, result.getAttributes().get(0).getChildren().size());
		assertEquals(firstAnswerAlias, result.getAttributes().get(0).getChildren().get(0).getAlias());
		assertEquals(secondTypeKey, result.getAttributes().get(0).getChildren().get(0).getExtraDataType());
		assertEquals(result.getExtraDataTypes().get(secondTypeKey).size(),
				result.getAttributes().get(0).getChildren().get(0).getAttributeExtraDataValues().size());
		assertEquals("a1 text", result.getAttributes().get(0).getChildren().get(0).getAttributeExtraDataValues().get(0).getText());
		assertEquals(0, result.getAttributes().get(0).getChildren().get(0).getChildren().size());
		assertEquals(secondAnswerAlias, result.getAttributes().get(0).getChildren().get(1).getAlias());
		assertEquals(secondTypeKey, result.getAttributes().get(0).getChildren().get(1).getExtraDataType());
		assertEquals(result.getExtraDataTypes().get(secondTypeKey).size(),
				result.getAttributes().get(0).getChildren().get(1).getAttributeExtraDataValues().size());
		assertEquals("a2 text", result.getAttributes().get(0).getChildren().get(1).getAttributeExtraDataValues().get(0).getText());
		assertEquals(0, result.getAttributes().get(0).getChildren().get(1).getChildren().size());

		assertNotNull(result.getTranslations());
		assertEquals(1, result.getTranslations().size());
		assertEquals("c title in German", result.getTranslations().get(0).getTitle());
		assertEquals("c descr in German", result.getTranslations().get(0).getDescription());
		assertEquals("explanationText in German", result.getTranslations().get(0).getExplanationText());
		assertEquals("de-CH", result.getTranslations().get(0).getLocale());
		assertEquals(1, result.getTranslations().get(0).getQuestions().size());

		assertEquals(2, result.getTranslations().get(0).getExtraDataTypes().size());
		assertEquals(1, result.getTranslations().get(0).getExtraDataTypes().get(firstTypeKey).size());
		assertEquals("text in German", result.getTranslations().get(0).getExtraDataTypes().get(firstTypeKey).get(0).getName());
		assertEquals(1, result.getTranslations().get(0).getExtraDataTypes().get(secondTypeKey).size());
		assertEquals("text in German", result.getTranslations().get(0).getExtraDataTypes().get(secondTypeKey).get(0).getName());
		assertEquals(1, result.getTranslations().get(0).getQuestions().size());
		assertEquals(questionAlias, result.getTranslations().get(0).getQuestions().get(0).getAlias());
		assertEquals("q blank text in German", result.getTranslations().get(0).getQuestions().get(0).getBlankText());
		assertEquals(1, result.getTranslations().get(0).getAttributes().size());
		assertEquals(questionAlias, result.getTranslations().get(0).getAttributes().get(0).getAlias());
		assertEquals(result.getTranslations().get(0).getExtraDataTypes().get(firstTypeKey).size(),
				result.getTranslations().get(0).getAttributes().get(0).getAttributeExtraDataValues().size());
		assertEquals("q text in German", result.getTranslations().get(0).getAttributes().get(0).getAttributeExtraDataValues().get(0).getText());
		assertEquals(2, result.getTranslations().get(0).getAttributes().get(0).getChildren().size());
		assertEquals(firstAnswerAlias, result.getTranslations().get(0).getAttributes().get(0).getChildren().get(0).getAlias());
		assertEquals(result.getTranslations().get(0).getExtraDataTypes().get(secondTypeKey).size(),
				result.getTranslations().get(0).getAttributes().get(0).getChildren().get(0).getAttributeExtraDataValues().size());
		assertEquals("a1 text in German",
				result.getTranslations().get(0).getAttributes().get(0).getChildren().get(0).getAttributeExtraDataValues().get(0).getText());
		assertEquals(0, result.getTranslations().get(0).getAttributes().get(0).getChildren().get(0).getChildren().size());
		assertEquals(secondAnswerAlias, result.getTranslations().get(0).getAttributes().get(0).getChildren().get(1).getAlias());
		assertEquals(result.getTranslations().get(0).getExtraDataTypes().get(secondTypeKey).size(),
				result.getTranslations().get(0).getAttributes().get(0).getChildren().get(1).getAttributeExtraDataValues().size());
		assertEquals("a2 text in German",
				result.getTranslations().get(0).getAttributes().get(0).getChildren().get(1).getAttributeExtraDataValues().get(0).getText());
		assertEquals(0, result.getTranslations().get(0).getAttributes().get(0).getChildren().get(1).getChildren().size());
	}

	@Test
	public void testTranslateQuestionsNullTranslations() {

		/* Preparation */
		final ContestImport contestImport = new ContestImport();
		contestImport.setEntityId("cid1");
		contestImport.setAlias("c alias");
		contestImport.setDescription("c descr");
		contestImport.setExplanationText("explanationText");
		contestImport.setTitle("c title");
		contestImport.setFullBlank("false");
		contestImport.setTemplate("dirDem");

		final Map<String, List<ExtraDataTypeValueImport>> extraDataTypes = new HashMap<>();
		final String firstTypeKey = "first";
		final ExtraDataTypeValueImport firstTypeValues = new ExtraDataTypeValueImport();
		firstTypeValues.setName("text");
		final String secondTypeKey = "second";
		final ExtraDataTypeValueImport secondTypeValues = new ExtraDataTypeValueImport();
		secondTypeValues.setName("text");
		extraDataTypes.put(firstTypeKey, Collections.singletonList(firstTypeValues));
		extraDataTypes.put(secondTypeKey, Collections.singletonList(secondTypeValues));
		contestImport.setExtraDataTypes(extraDataTypes);

		final String questionAlias = "q alias";
		final String firstAnswerAlias = "a1 alias";
		final String secondAnswerAlias = "a2 alias";

		final AttributeImport questionAttribute = new AttributeImport();
		questionAttribute.setAlias(questionAlias);
		questionAttribute.setExtraDataType(firstTypeKey);
		final List<ExtraDataValueImport> questionExtraDataValues = new ArrayList<>();
		final ExtraDataValueImport questionText = new ExtraDataValueImport();
		questionText.setText("q text");
		questionExtraDataValues.add(questionText);
		questionAttribute.setExtraDataValues(questionExtraDataValues);

		final AttributeImport firstAnswerAttribute = new AttributeImport();
		firstAnswerAttribute.setAlias(firstAnswerAlias);
		firstAnswerAttribute.setExtraDataType(secondTypeKey);
		final List<ExtraDataValueImport> firstAnswerExtraDataValues = new ArrayList<>();
		final ExtraDataValueImport firstAnswerText = new ExtraDataValueImport();
		firstAnswerText.setText("a1 text");
		firstAnswerExtraDataValues.add(firstAnswerText);
		firstAnswerAttribute.setExtraDataValues(firstAnswerExtraDataValues);

		final AttributeImport secondAnswerAttribute = new AttributeImport();
		secondAnswerAttribute.setAlias(secondAnswerAlias);
		secondAnswerAttribute.setExtraDataType(secondTypeKey);
		final List<ExtraDataValueImport> secondAnswerExtraDataValues = new ArrayList<>();
		final ExtraDataValueImport secondAnswerText = new ExtraDataValueImport();
		secondAnswerText.setText("a2 text");
		secondAnswerExtraDataValues.add(secondAnswerText);
		secondAnswerAttribute.setExtraDataValues(secondAnswerExtraDataValues);

		questionAttribute.setChildren(Arrays.asList(firstAnswerAttribute, secondAnswerAttribute));

		contestImport.setAttributes(Arrays.asList(questionAttribute));

		final QuestionImport questionImport = new QuestionImport();
		questionImport.setAlias(questionAlias);
		questionImport.setBlankText("q blank text");
		questionImport.setChoices(Arrays.asList(firstAnswerAlias, secondAnswerAlias));

		contestImport.setQuestions(Arrays.asList(questionImport));

		final String electionEventId = "1";

		/* Execution */
		final CreateUpdateContestRESTRequest result = classUnderTest.fromImportToContestUpdateRequest(contestImport, electionEventId, null);

		assertEquals("c alias", result.getAlias());
		assertEquals("c descr", result.getDescription());
		assertEquals(contestImport.getExplanationText(), result.getExplanationText());
		assertEquals(electionEventId, result.getElectionEventId());
		assertEquals("update", result.getMode());
		assertEquals("c title", result.getTitle());
		assertEquals("dirDem", result.getTemplate());
		assertEquals(2, result.getExtraDataTypes().size());
		assertEquals(1, result.getExtraDataTypes().get(firstTypeKey).size());
		assertEquals("text", result.getExtraDataTypes().get(firstTypeKey).get(0).getName());
		assertEquals(1, result.getExtraDataTypes().get(secondTypeKey).size());
		assertEquals("text", result.getExtraDataTypes().get(secondTypeKey).get(0).getName());
		assertEquals(1, result.getQuestions().size());
		assertEquals(questionAlias, result.getQuestions().get(0).getAlias());
		assertEquals("q blank text", result.getQuestions().get(0).getBlankText());
		assertEquals(2, result.getQuestions().get(0).getChoices().size());
		assertEquals(1, result.getAttributes().size());
		assertEquals(questionAlias, result.getAttributes().get(0).getAlias());
		assertEquals(firstTypeKey, result.getAttributes().get(0).getExtraDataType());
		assertEquals(result.getExtraDataTypes().get(firstTypeKey).size(), result.getAttributes().get(0).getAttributeExtraDataValues().size());
		assertEquals("q text", result.getAttributes().get(0).getAttributeExtraDataValues().get(0).getText());
		assertEquals(2, result.getAttributes().get(0).getChildren().size());
		assertEquals(firstAnswerAlias, result.getAttributes().get(0).getChildren().get(0).getAlias());
		assertEquals(secondTypeKey, result.getAttributes().get(0).getChildren().get(0).getExtraDataType());
		assertEquals(result.getExtraDataTypes().get(secondTypeKey).size(),
				result.getAttributes().get(0).getChildren().get(0).getAttributeExtraDataValues().size());
		assertEquals("a1 text", result.getAttributes().get(0).getChildren().get(0).getAttributeExtraDataValues().get(0).getText());
		assertEquals(0, result.getAttributes().get(0).getChildren().get(0).getChildren().size());
		assertEquals(secondAnswerAlias, result.getAttributes().get(0).getChildren().get(1).getAlias());
		assertEquals(secondTypeKey, result.getAttributes().get(0).getChildren().get(1).getExtraDataType());
		assertEquals(result.getExtraDataTypes().get(secondTypeKey).size(),
				result.getAttributes().get(0).getChildren().get(1).getAttributeExtraDataValues().size());
		assertEquals("a2 text", result.getAttributes().get(0).getChildren().get(1).getAttributeExtraDataValues().get(0).getText());
		assertEquals(0, result.getAttributes().get(0).getChildren().get(1).getChildren().size());
	}
}
