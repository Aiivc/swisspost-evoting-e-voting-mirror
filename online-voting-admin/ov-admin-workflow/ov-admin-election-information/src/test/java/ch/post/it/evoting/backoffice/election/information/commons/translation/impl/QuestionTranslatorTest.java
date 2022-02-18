/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.translation.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Spy;
import org.mockito.runners.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.AttributeData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ContestTranslation;
import ch.post.it.evoting.backoffice.election.information.model.entity.ExtraDataTypeValue;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;

@RunWith(MockitoJUnitRunner.class)
public class QuestionTranslatorTest {

	@InjectMocks
	private QuestionTranslator classUnderTest;

	@Spy
	private AttributeTranslator mockAttributeTranslator;

	private Question question;

	private Attribute attributeAnswer2;

	private Attribute attributeBlank;

	@Test
	public void testTranslate() {

		/* Preparation */
		Contest contest = prepareContest();
		contest.addContestTranslations(prepareContestTranslations(contest));

		/* Execution */
		Question translatedQuestion = classUnderTest.translate(question, new Locale("en", "US"));

		assertNotNull(translatedQuestion);
		assertNotNull(translatedQuestion.getAttribute());
		assertEquals("dd-ab", translatedQuestion.getAttribute().getAlias());

		assertNotNull(translatedQuestion.getBlankAttribute());
		ArrayList<AttributeData> questionDataList = new ArrayList<>(translatedQuestion.getBlankAttribute().getAttributeData());
		assertEquals("vote blanc en", questionDataList.get(0).getValue());
		assertNull(questionDataList.get(0).getExtraDataTypeValue());

		translatedQuestion = classUnderTest.translate(question, new Locale("fr", "FR"));

		assertNotNull(translatedQuestion);
		assertNotNull(translatedQuestion.getAttribute());
		assertEquals("dd-ab", translatedQuestion.getAttribute().getAlias());

		assertNotNull(translatedQuestion.getBlankAttribute());
		questionDataList = new ArrayList<>(translatedQuestion.getBlankAttribute().getAttributeData());
		assertEquals("vote blanc fr", questionDataList.get(0).getValue());
		assertNull(questionDataList.get(0).getExtraDataTypeValue());
	}

	private Contest prepareContest() {
		Contest contest = new Contest();
		contest.setId("0d5ce");
		contest.setExplanationText("Explanation Text");
		contest.setLanguageTag("fr-FR");
		contest.setTitle("Title");
		contest.setAlias("alias");
		contest.setDescription("Description");

		Set<Attribute> attributes = new LinkedHashSet<>();

		Attribute attributeQuestion = generateAttribute("f9f3b581f27a43789f42f4841002d319", true, 0, "dd-ab", "NONE");
		attributeQuestion.setExtraDataType("question");
		ExtraDataTypeValue dataValue = createExtraDataTypeValue("9f62c", "text", contest, "fr-FR", 0, "question");
		AttributeData data = createAttributeData(dataValue, "2ed32", "Wollen Sie die Geset", attributeQuestion);
		attributeQuestion.setAttributeData(Collections.singleton(data));
		attributeQuestion.setContest(contest);

		contest.getExtraDataTypeValues().add(dataValue);

		Attribute attributeAnswer1 = generateAttribute("95331a0df37e44299a28d64d9ca6ba2e", false, 0, "dd-ab1", "NONE");
		attributeAnswer1.setExtraDataType("answer");
		dataValue = createExtraDataTypeValue("435759", "text", contest, "fr-FR", 0, "answer");
		data = createAttributeData(dataValue, "a03831", "Oui", attributeAnswer1);
		attributeAnswer1.setAttributeData(Collections.singleton(data));
		attributeAnswer1.setContest(contest);

		contest.getExtraDataTypeValues().add(dataValue);

		attributeAnswer2 = generateAttribute("59331a0df37e44299a28d64d9ca6ba2e", false, 1, "dd-ab2", "NONE");
		attributeQuestion.setExtraDataType("answer");
		data = createAttributeData(dataValue, "da6549", "Non", attributeAnswer2);

		attributeQuestion.setExtraDataType("fakeToTestSort");
		dataValue = createExtraDataTypeValue("43Fake", "fakeKey", contest, "fr-FR", 1, "answer");
		AttributeData fakeData = createAttributeData(dataValue, "daFake", "Fake", attributeAnswer2);

		contest.getExtraDataTypeValues().add(dataValue);

		attributeAnswer2.setAttributeData(new HashSet<>(Arrays.asList(data, fakeData)));
		attributeAnswer2.setContest(contest);

		attributeBlank = generateAttribute("b4f8afb4d56b449cbcd1ae28b94300ee", false, -1, "Blank", "NONE");
		attributeQuestion.setExtraDataType("BLANK");
		data = createAttributeData(null, "7741ce52", "vote blanc", attributeBlank);
		attributeBlank.setAttributeData(Collections.singleton(data));
		attributeBlank.setContest(contest);

		Attribute attributeWriteIn = generateAttribute("b4f8afb4d56b449cbcd1ae28b94300ee", false, -1, "Blank", "NONE");
		attributeWriteIn.setContest(contest);

		attributes.add(attributeAnswer1);
		attributes.add(attributeQuestion);
		attributes.add(attributeAnswer2);
		attributes.add(attributeBlank);
		attributes.add(attributeWriteIn);

		attributeQuestion.getStructureRelations().add(attributeAnswer1);
		attributeQuestion.getStructureRelations().add(attributeAnswer2);

		question = generateQuestion("50e2e005c2c0413a96cd6b36e659fae0", 1, 0, 1, 0, attributeQuestion, attributeBlank, attributeWriteIn);

		Set<Question> questions = new HashSet<>();
		questions.add(question);
		contest.setQuestions(questions);

		contest.setAttributes(attributes);
		// we do not generate options here
		return contest;

	}

	private AttributeData createAttributeData(final ExtraDataTypeValue dataValue, final String id, final String value, final Attribute attribute) {
		AttributeData data = new AttributeData();
		data.setId(id);
		data.setValue(value);
		data.setAttribute(attribute);
		data.setExtraDataTypeValue(dataValue);
		return data;
	}

	private ExtraDataTypeValue createExtraDataTypeValue(final String id, final String value, final Contest contest, final String langTag,
			final Integer order, final String type) {
		ExtraDataTypeValue dataValue = new ExtraDataTypeValue();
		dataValue.setId(id);
		dataValue.setValue(value);
		dataValue.setContest(contest);
		dataValue.setLanguageTag(langTag);
		dataValue.setOrder(order);
		dataValue.setType(type);
		return dataValue;
	}

	private Set<ContestTranslation> prepareContestTranslations(final Contest contest) {
		Set<ContestTranslation> result = new HashSet<>();

		result.add(generateContestTranslation("1", "en-US", "b4f8afb4d56b449cbcd1ae28b94300ee", "BLANK", "vote blanc en"));
		result.add(generateContestTranslation("2", "fr-FR", "b4f8afb4d56b449cbcd1ae28b94300ee", "BLANK", "vote blanc fr"));

		result.add(generateContestTranslation("3", "en-US", contest.getId(), "contest.description", "Kanton en"));
		result.add(generateContestTranslation("4", "fr-FR", contest.getId(), "contest.description", "Kanton fr"));

		result.add(generateContestTranslation("5", "en-US", contest.getId(), "contest.explanation.text", "Kanton en"));
		result.add(generateContestTranslation("6", "fr-FR", contest.getId(), "contest.explanation.text", "Kanton fr"));

		result.add(generateContestTranslation("7", "en-US", "9f62c", "contest.extra.data.type.value", "text"));
		result.add(generateContestTranslation("8", "fr-FR", "9f62c", "contest.extra.data.type.value", "text FR"));

		result.add(generateContestTranslation("9", "en-US", "435759", "contest.extra.data.type.value", "text"));
		result.add(generateContestTranslation("10", "fr-FR", "435759", "contest.extra.data.type.value", "text FR"));

		result.add(generateContestTranslation("9", "en-US", contest.getId(), "contest.title", "text"));
		result.add(generateContestTranslation("10", "fr-FR", contest.getId(), "contest.title", "text FR"));

		result.add(generateContestTranslation("11", "en-US", "f9f3b581f27a43789f42f4841002d319", "text", "Wollen Sie die Geset en"));
		result.add(generateContestTranslation("12", "fr-FR", "f9f3b581f27a43789f42f4841002d319", "text FR", "Wollen Sie die Geset fr"));

		result.add(generateContestTranslation("13", "en-US", "95331a0df37e44299a28d64d9ca6ba2e", "text", "Oui en"));
		result.add(generateContestTranslation("14", "fr-FR", "95331a0df37e44299a28d64d9ca6ba2e", "text FR", "Oui fr"));

		result.add(generateContestTranslation("15", "en-US", "59331a0df37e44299a28d64d9ca6ba2e", "text", "Non en"));
		result.add(generateContestTranslation("16", "fr-FR", "59331a0df37e44299a28d64d9ca6ba2e", "text FR", "Non fr"));

		result.add(generateContestTranslation("17", "en-US", "43Fake", "contest.extra.data.type.value", "fakeKey"));
		result.add(generateContestTranslation("18", "fr-FR", "43Fake", "contest.extra.data.type.value", "fakeKey FR"));

		result.add(generateContestTranslation("19", "en-US", "59331a0df37e44299a28d64d9ca6ba2e", "fakeKey", "I am a fake UI message in English"));
		result.add(
				generateContestTranslation("20", "fr-FR", "59331a0df37e44299a28d64d9ca6ba2e", "fakeKey FR", "Je suis a fake UI message in French"));

		return result;
	}

	private ContestTranslation generateContestTranslation(final String id, final String localeTag, final String objectId, final String translationKey,
			final String translationValue) {
		ContestTranslation translation1 = new ContestTranslation();
		translation1.setId(id);
		translation1.setLocaleTag(localeTag);
		translation1.setObjectId(objectId);
		translation1.setTranslationKey(translationKey);
		translation1.setTranslationValue(translationValue);
		return translation1;
	}

	private Question generateQuestion(final String id, final Integer max, final Integer min, final Integer accumulation, final Integer writeIn,
			final Attribute attribute, final Attribute blankAttribute, final Attribute writeInAttribute) {

		Question result = new Question();
		result.setId(id);
		result.setMax(max);
		result.setMin(min);
		result.setAccumulation(accumulation);
		result.setWriteIn(writeIn);
		result.setAttribute(attribute);
		result.setBlankAttribute(blankAttribute);
		result.setWriteInAttribute(writeInAttribute);

		return result;
	}

	private Attribute generateAttribute(final String id, final Boolean correctness, final Integer order, final String alias, final String dataType) {
		Attribute result = new Attribute();
		result.setId(id);
		result.setCorrectness(correctness);
		result.setOrder(order);
		result.setAlias(alias);
		result.setExtraDataType(dataType);

		return result;
	}
}
