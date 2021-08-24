/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.transformer;

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.Collections.singleton;
import static java.util.Collections.singletonList;
import static org.hamcrest.CoreMatchers.hasItem;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.Option;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;
import ch.post.it.evoting.backoffice.election.information.model.repository.QuestionRepository;
import ch.post.it.evoting.configuration.core.contest.rest.resource.QuestionRESTData;

public class QuestionsTransformerTest {

	@Mock
	private AttributesTransformer attributesTransformer;

	@Mock
	private OptionsGenerator optionsGenerator;

	@Mock
	private QuestionRepository questionRepository;

	@InjectMocks
	private QuestionsTransformer classUnderTest = new QuestionsTransformer();

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		classUnderTest = new QuestionsTransformer();
		MockitoAnnotations.initMocks(this);
	}

	/*
	 * Test that question attributes are generated for a votation model on create:
	 */
	@Test
	public void testHappyPathForVotationCreate() {

		Set<Attribute> attributes = new HashSet<>();

		// Create votation choices attributes

		Attribute votationChoiceAttribute1 = new Attribute();
		votationChoiceAttribute1.setAlias("CHOICE1");
		votationChoiceAttribute1.setExtraDataType("NONE");

		Attribute votationChoiceAttribute2 = new Attribute();
		votationChoiceAttribute2.setAlias("CHOICE2");
		votationChoiceAttribute2.setExtraDataType("NONE");

		Attribute votationChoiceAttribute3 = new Attribute();
		votationChoiceAttribute3.setAlias("CHOICE3");
		votationChoiceAttribute3.setExtraDataType("NONE");

		Attribute votationChoiceAttribute4 = new Attribute();
		votationChoiceAttribute4.setAlias("CHOICE4");
		votationChoiceAttribute4.setExtraDataType("NONE");

		// Create votation question attributes

		Attribute votationQuestionAttribute1 = new Attribute();
		votationQuestionAttribute1.setAlias("QUESTION1");
		votationQuestionAttribute1.setExtraDataType("NONE");

		Attribute votationQuestionAttribute2 = new Attribute();
		votationQuestionAttribute2.setAlias("QUESTION2");
		votationQuestionAttribute2.setExtraDataType("NONE");

		// Build attributes structure (LINKING CHOICES TO QUESTIONS)

		Set<Attribute> choicesAttributesForQuestion1 = new HashSet<>();
		choicesAttributesForQuestion1.add(votationChoiceAttribute1);
		choicesAttributesForQuestion1.add(votationChoiceAttribute2);
		Set<Attribute> choicesAttributesForQuestion2 = singleton(votationChoiceAttribute4);

		votationQuestionAttribute1.addStructureRelations(choicesAttributesForQuestion1);
		votationQuestionAttribute2.addStructureRelations(choicesAttributesForQuestion2);

		attributes.add(votationChoiceAttribute1);
		attributes.add(votationChoiceAttribute2);
		attributes.add(votationChoiceAttribute3);
		attributes.add(votationChoiceAttribute4);
		attributes.add(votationQuestionAttribute1);
		attributes.add(votationQuestionAttribute2);

		// Voting for CHOICE 3
		QuestionRESTData questionRequestData = new QuestionRESTData();
		questionRequestData.setAlias("QUESTION1");
		questionRequestData.setMax("1");
		questionRequestData.setMin("1");
		questionRequestData.setWriteIn("false");
		questionRequestData.setBlankText("The blank text 1");
		questionRequestData.setAccumulation("1");
		questionRequestData.setFusions(Arrays.asList(Arrays.asList("CHOICE11", "CHOICE22")));
		questionRequestData.setChoices(asList("CHOICE1", "CHOICE2"));

		// Voting for CHOICE 3
		QuestionRESTData questionRequestData2 = new QuestionRESTData();
		questionRequestData2.setAlias("QUESTION2");
		questionRequestData2.setMax("1");
		questionRequestData2.setMin("1");
		questionRequestData2.setWriteIn("false");
		questionRequestData2.setBlankText("The blank text 2");
		questionRequestData2.setAccumulation("1");
		questionRequestData2.setChoices(asList("CHOICE3", "CHOICE4"));

		questionRequestData2.setFusions(Arrays.asList(Arrays.asList(votationChoiceAttribute1.getAlias(), votationChoiceAttribute2.getAlias())));

		// Creating mock blank attribute
		Attribute blankAttributeForQuestion = new Attribute();
		blankAttributeForQuestion.setAlias("BLANKALIAS");
		blankAttributeForQuestion.setExtraDataType("BLANK");
		// Creating mock write in attribute
		Attribute writeInAttributeForQuestion = new Attribute();
		writeInAttributeForQuestion.setAlias("WRITEINALIAS");
		writeInAttributeForQuestion.setExtraDataType("NONE");
		// Creating mock options
		List<Option> q1Options = asList(new Option(), new Option());
		List<Option> q2Options = singletonList(new Option());
		List<Option> blankOptions = emptyList();
		List<Option> writeInOptions = asList();
		// Expectation
		when(attributesTransformer.fromQuestionRequestDataToBlankAttribute(anyObject(), anyObject())).thenReturn(blankAttributeForQuestion);
		when(attributesTransformer.fromQuestionRequestDataToWriteInAttribute(anyObject())).thenReturn(writeInAttributeForQuestion);
		when(attributesTransformer.createQuestionAttribute(anyObject())).thenReturn(votationQuestionAttribute1);
		when(optionsGenerator.generate(anyObject(), anyObject(), anyString())).thenReturn(q1Options).thenReturn(q2Options);
		when(optionsGenerator.generateBlanks(anyObject(), anyObject(), anyString(), anyString(), anyString())).thenReturn(blankOptions);
		when(optionsGenerator.generateWriteIns(anyObject(), anyObject(), anyString(), anyString())).thenReturn(writeInOptions);

		String fullBlank = "false";
		/*
		 * Check that the question attribute is the same that in the structure created because is taken
		 * from the structure.In votation, the attribute contained in the structure is already a
		 * question.
		 */
		Set<Question> questions = classUnderTest.fromQuestionDataToQuestion(asList(questionRequestData, questionRequestData2), attributes, fullBlank);

		assertThat(questions.size(), is(2));

		Optional<Question> createdQuestion1Optional = questions.stream()
				.filter(createdQuestion -> createdQuestion.getAttribute().getAlias().equals(questionRequestData.getAlias())).findAny();
		assertTrue(createdQuestion1Optional.isPresent());
		Question createdQuestion1 = createdQuestion1Optional.get();
		Optional<Question> createdQuestion2Optional = questions.stream()
				.filter(createdQuestion -> createdQuestion.getAttribute().getAlias().equals(questionRequestData2.getAlias())).findAny();
		assertTrue(createdQuestion2Optional.isPresent());
		Question createdQuestion2 = createdQuestion2Optional.get();
		assertThat(createdQuestion1.getAttribute().getAlias(), is(questionRequestData.getAlias()));
		assertThat(createdQuestion2.getAttribute().getAlias(), is(questionRequestData2.getAlias()));

		// check that the attribute is not created but taken from the structure.
		// In votation, the question attribute is the same that the one is sent
		// in the structure.
		assertThat(createdQuestion1.getAttribute(), is(votationQuestionAttribute1));
		assertThat(createdQuestion2.getAttribute(), is(votationQuestionAttribute2));

		assertNotNull(createdQuestion1.getBlankAttribute());
		assertNotNull(createdQuestion2.getBlankAttribute());
		assertNotNull(createdQuestion1.getWriteInAttribute());
		assertNotNull(createdQuestion2.getWriteInAttribute());

		assertThat(createdQuestion1.getOptions().size(), is(2));
		assertThat(createdQuestion2.getOptions().size(), is(1));

		assertThat(createdQuestion1.getFusions(), is("[[\"CHOICE11\",\"CHOICE22\"]]"));
		assertThat(createdQuestion2.getFusions(), is("[[\"CHOICE1\",\"CHOICE2\"]]"));
	}

	/*
	 * Test that question attributes are generated for a votation model on update:
	 */
	@Test
	public void testHappyPathForVotationUpdate() {

		Set<Attribute> attributes = new HashSet<>();

		// Create votation choices attributes

		Attribute votationChoiceAttribute1 = new Attribute();
		votationChoiceAttribute1.setAlias("CHOICE1");
		votationChoiceAttribute1.setExtraDataType("NONE");

		Attribute votationChoiceAttribute2 = new Attribute();
		votationChoiceAttribute2.setAlias("CHOICE2");
		votationChoiceAttribute2.setExtraDataType("NONE");

		// Create votation question attributes

		Attribute votationQuestionAttribute1 = new Attribute();
		votationQuestionAttribute1.setAlias("QUESTION1");
		votationQuestionAttribute1.setExtraDataType("NONE");

		// Build attributes structure (LINKING CHOICES TO QUESTIONS)

		Set<Attribute> choicesAttributesForQuestion1 = new HashSet<>();
		choicesAttributesForQuestion1.add(votationChoiceAttribute1);
		choicesAttributesForQuestion1.add(votationChoiceAttribute2);

		votationQuestionAttribute1.addStructureRelations(choicesAttributesForQuestion1);

		attributes.add(votationChoiceAttribute1);
		attributes.add(votationChoiceAttribute2);
		attributes.add(votationQuestionAttribute1);

		// Voting for CHOICE 3
		QuestionRESTData existingQuestionRequestData = new QuestionRESTData();
		existingQuestionRequestData.setId("existingQuestionId");
		existingQuestionRequestData.setAlias("QUESTION1");
		existingQuestionRequestData.setMax("1");
		existingQuestionRequestData.setMin("1");
		existingQuestionRequestData.setWriteIn("false");
		existingQuestionRequestData.setBlankText("The blank text 1");
		existingQuestionRequestData.setAccumulation("1");
		existingQuestionRequestData.setChoices(asList("CHOICE1", "CHOICE2"));

		// Creating mock blank attribute
		Attribute blankAttributeForQuestion = new Attribute();
		blankAttributeForQuestion.setAlias("BLANKALIAS");
		blankAttributeForQuestion.setExtraDataType("BLANK");

		// Creating mock write in attribute
		Attribute writeInAttributeForQuestion = new Attribute();
		writeInAttributeForQuestion.setAlias("WRITEINALIAS");
		writeInAttributeForQuestion.setExtraDataType("NONE");

		// Creating mock options
		List<Option> q1Options = asList(new Option(), new Option());
		List<Option> q2Options = singletonList(new Option());
		List<Option> blankOptions = emptyList();
		List<Option> writeInOptions = emptyList();

		Question existingQuestion = new Question();
		existingQuestion.setId("existingQuestionId");
		existingQuestion.setAttribute(votationQuestionAttribute1);
		existingQuestion.setBlankAttribute(blankAttributeForQuestion);
		existingQuestion.setWriteInAttribute(writeInAttributeForQuestion);
		existingQuestion.setMax(1);
		existingQuestion.setMin(1);
		existingQuestion.setWriteIn(0);
		existingQuestion.setAccumulation(1);
		existingQuestion.addOptions(new HashSet<>(q1Options));

		// Expectation
		when(attributesTransformer.fromQuestionRequestDataToBlankAttribute(anyObject(), anyObject())).thenReturn(blankAttributeForQuestion);
		when(questionRepository.findOne(anyString())).thenReturn(existingQuestion);
		when(attributesTransformer.fromQuestionRequestDataToWriteInAttribute(anyObject())).thenReturn(writeInAttributeForQuestion);
		when(attributesTransformer.createQuestionAttribute(anyObject())).thenReturn(votationQuestionAttribute1);
		when(optionsGenerator.generate(anyObject(), anyObject(), anyString())).thenReturn(q1Options).thenReturn(q2Options);
		when(optionsGenerator.generateBlanks(anyObject(), anyObject(), anyString(), anyString(), anyString())).thenReturn(blankOptions);
		when(optionsGenerator.generateWriteIns(anyObject(), anyObject(), anyString(), anyString())).thenReturn(writeInOptions);

		String fullBlank = "false";
		/*
		 * Check that the question attribute is the same that in the structure created because is taken
		 * from the structure.In votation, the attribute contained in the structure is already a
		 * question.
		 */
		Set<Question> questions = classUnderTest.fromQuestionDataToQuestion(singletonList(existingQuestionRequestData), attributes, fullBlank);

		Optional<Question> createdQuestion1Optional = questions.stream()
				.filter(createdQuestion -> createdQuestion.getAttribute().getAlias().equals(existingQuestionRequestData.getAlias())).findAny();

		Question createdQuestion1 = createdQuestion1Optional.get();

		assertThat(questions.size(), is(1));
		assertTrue(createdQuestion1Optional.isPresent());
		assertThat(createdQuestion1.getAttribute().getAlias(), is(existingQuestionRequestData.getAlias()));

		// check that the attribute is not created but taken from the structure.
		// In votation, the question attribute is the same that the one is sent
		// in the structure.
		assertThat(createdQuestion1.getAttribute(), is(votationQuestionAttribute1));
		assertThat(existingQuestion, is(createdQuestion1));
		assertNotNull(createdQuestion1.getBlankAttribute());
		assertNotNull(createdQuestion1.getWriteInAttribute());
		assertThat(createdQuestion1.getOptions().size(), is(2));

	}

	/*
	 * Test that question attributes are generated for an l&c model on create:
	 */
	@Test
	public void testHappyPathForListAndCandidatesCreate() {

		Set<Attribute> attributes = new HashSet<>();

		// Create L&C choices attributes

		Attribute candidate1Attribute = new Attribute();
		candidate1Attribute.setAlias("CANDIDATE1");
		candidate1Attribute.setExtraDataType("candidates");

		Attribute candidate2Attribute = new Attribute();
		candidate2Attribute.setAlias("CANDIDATE2");
		candidate2Attribute.setExtraDataType("candidates");

		Attribute list1Attribute = new Attribute();
		list1Attribute.setAlias("LIST1");
		list1Attribute.setExtraDataType("lists");

		// create L&C questions

		Attribute candidatesQuestionAttribute = new Attribute();
		candidatesQuestionAttribute.setAlias("CANDIDATES_QUESTION_REQUEST");
		candidatesQuestionAttribute.setExtraDataType("NONE");

		Attribute listQuestionAttribute = new Attribute();
		listQuestionAttribute.setAlias("LIST_QUESTION_REQUEST");
		listQuestionAttribute.setExtraDataType("NONE");

		// Build attributes structure (LINKING CHOICES TO QUESTIONS)

		Set<Attribute> optionsAttributesForCandidatesChoices = new HashSet<>();
		optionsAttributesForCandidatesChoices.add(candidate1Attribute);
		optionsAttributesForCandidatesChoices.add(candidate2Attribute);

		listQuestionAttribute.addStructureRelations(optionsAttributesForCandidatesChoices);

		attributes.add(candidate1Attribute);
		attributes.add(candidate2Attribute);
		attributes.add(list1Attribute);
		attributes.add(listQuestionAttribute);

		// Candidates question request
		QuestionRESTData candidatesQuestionRequestData = new QuestionRESTData();
		candidatesQuestionRequestData.setAlias("CANDIDATES_QUESTION_REQUEST");
		candidatesQuestionRequestData.setMax("1");
		candidatesQuestionRequestData.setMin("1");
		candidatesQuestionRequestData.setWriteIn("false");
		candidatesQuestionRequestData.setBlankText("The blank text 1");
		candidatesQuestionRequestData.setAccumulation("1");
		candidatesQuestionRequestData.setChoices(asList("CANDIDATE1", "CANDIDATE2"));

		// List question request
		QuestionRESTData listQuestionRequestData = new QuestionRESTData();
		listQuestionRequestData.setAlias("LIST_QUESTION_REQUEST");
		listQuestionRequestData.setMax("1");
		listQuestionRequestData.setMin("1");
		listQuestionRequestData.setWriteIn("false");
		listQuestionRequestData.setBlankText("The blank text 2");
		listQuestionRequestData.setAccumulation("1");
		listQuestionRequestData.setChoices(singletonList("LIST"));

		// Creating mock blank attribute
		Attribute blankAttributeForQuestion = new Attribute();
		blankAttributeForQuestion.setAlias("BLANK");
		blankAttributeForQuestion.setExtraDataType("BLANK");

		// Creating mock write in attribute
		Attribute writeInAttributeForQuestion = new Attribute();
		writeInAttributeForQuestion.setAlias("WRITEIN");
		writeInAttributeForQuestion.setExtraDataType("NONE");

		// Creating mock options
		List<Option> q1Options = asList(new Option(), new Option());
		List<Option> q2Options = singletonList(new Option());
		List<Option> blankOptions = emptyList();
		List<Option> writeInOptions = emptyList();

		// Expectation
		when(attributesTransformer.fromQuestionRequestDataToBlankAttribute(anyObject(), anyObject())).thenReturn(blankAttributeForQuestion);
		when(attributesTransformer.fromQuestionRequestDataToWriteInAttribute(anyObject())).thenReturn(writeInAttributeForQuestion);
		when(attributesTransformer.createQuestionAttribute(candidatesQuestionRequestData.getAlias())).thenReturn(candidatesQuestionAttribute);
		when(attributesTransformer.createQuestionAttribute(listQuestionRequestData.getAlias())).thenReturn(listQuestionAttribute);
		when(attributesTransformer.createQuestionAttribute(candidatesQuestionRequestData.getAlias())).thenReturn(candidatesQuestionAttribute);
		when(optionsGenerator.generate(anyObject(), anyObject(), anyString())).thenReturn(q1Options).thenReturn(q2Options);
		when(optionsGenerator.generateBlanks(anyObject(), anyObject(), anyString(), anyString(), anyString())).thenReturn(blankOptions);
		when(optionsGenerator.generateWriteIns(anyObject(), anyObject(), anyString(), anyString())).thenReturn(writeInOptions);

		String fullBlank = "false";
		/*
		 * Check that the question attribute is the same that in the structure created because is taken
		 * from the structure.In votation, the attribute contained in the structure is already a
		 * question.
		 */
		Set<Question> questions = classUnderTest
				.fromQuestionDataToQuestion(asList(candidatesQuestionRequestData, listQuestionRequestData), attributes, fullBlank);

		assertThat(questions.size(), is(2));

		Optional<Question> createdCandidatesQuestionOptional = questions.stream()
				.filter(createdQuestion -> createdQuestion.getAttribute().getAlias().equals(candidatesQuestionRequestData.getAlias())).findAny();
		Question createdCandidatesQuestion = createdCandidatesQuestionOptional.get();
		Optional<Question> createdListQuestionOptional = questions.stream()
				.filter(createdQuestion -> createdQuestion.getAttribute().getAlias().equals(listQuestionRequestData.getAlias())).findAny();
		Question createdListQuestion = createdListQuestionOptional.get();

		assertTrue(createdCandidatesQuestionOptional.isPresent());
		assertTrue(createdListQuestionOptional.isPresent());
		assertThat(createdCandidatesQuestion.getAttribute().getAlias(), is(candidatesQuestionRequestData.getAlias()));
		assertThat(createdListQuestion.getAttribute().getAlias(), is(listQuestionRequestData.getAlias()));

		// check that the attribute is not created but taken from the structure.
		// In votation, the question attribute is the same that the one is sent
		// in the structure.
		assertThat(createdCandidatesQuestion.getAttribute(), is(candidatesQuestionAttribute));
		assertThat(createdListQuestion.getAttribute(), is(listQuestionAttribute));

		assertNotNull(createdCandidatesQuestion.getBlankAttribute());
		assertNotNull(createdListQuestion.getBlankAttribute());
		assertNotNull(createdCandidatesQuestion.getWriteInAttribute());
		assertNotNull(createdListQuestion.getWriteInAttribute());

		assertThat(createdCandidatesQuestion.getOptions().size(), is(2));
		assertThat(createdListQuestion.getOptions().size(), is(1));

	}

	@Test
	public void testHappyPathForListAndCandidatesUpdate() {

		Set<Attribute> attributes = new HashSet<>();

		// Create L&C choices attributes

		Attribute candidate1Attribute = new Attribute();
		candidate1Attribute.setAlias("CANDIDATE1");
		candidate1Attribute.setExtraDataType("candidates");

		Attribute candidate2Attribute = new Attribute();
		candidate2Attribute.setAlias("CANDIDATE2");
		candidate2Attribute.setExtraDataType("candidates");

		Attribute list1Attribute = new Attribute();
		list1Attribute.setAlias("LIST1");
		list1Attribute.setExtraDataType("lists");

		// create L&C questions

		Attribute candidatesQuestionAttribute = new Attribute();
		candidatesQuestionAttribute.setAlias("CANDIDATES_QUESTION_REQUEST");
		candidatesQuestionAttribute.setExtraDataType("NONE");

		Attribute listQuestionAttribute = new Attribute();
		listQuestionAttribute.setAlias("LIST_QUESTION_REQUEST");
		listQuestionAttribute.setExtraDataType("NONE");

		// Build attributes structure (LINKING CHOICES TO QUESTIONS)

		Set<Attribute> optionsAttributesForCandidatesChoices = new HashSet<>();
		optionsAttributesForCandidatesChoices.add(candidate1Attribute);
		optionsAttributesForCandidatesChoices.add(candidate2Attribute);

		listQuestionAttribute.addStructureRelations(optionsAttributesForCandidatesChoices);

		attributes.add(candidate1Attribute);
		attributes.add(candidate2Attribute);
		attributes.add(list1Attribute);
		attributes.add(listQuestionAttribute);

		// Candidates question request

		QuestionRESTData candidatesQuestionRequestData = new QuestionRESTData();
		candidatesQuestionRequestData.setId("candidatesExistingQuestion");
		candidatesQuestionRequestData.setAlias("CANDIDATES_QUESTION_REQUEST");
		candidatesQuestionRequestData.setMax("1");
		candidatesQuestionRequestData.setMin("1");
		candidatesQuestionRequestData.setWriteIn("false");
		candidatesQuestionRequestData.setBlankText("The blank text 1");
		candidatesQuestionRequestData.setAccumulation("1");
		candidatesQuestionRequestData.setChoices(asList("CANDIDATE1", "CANDIDATE2"));

		// List question request

		QuestionRESTData listQuestionRequestData = new QuestionRESTData();
		listQuestionRequestData.setId("listExistingQuestion");
		listQuestionRequestData.setAlias("LIST_QUESTION_REQUEST");
		listQuestionRequestData.setMax("1");
		listQuestionRequestData.setMin("1");
		listQuestionRequestData.setWriteIn("false");
		listQuestionRequestData.setBlankText("The blank text 2");
		listQuestionRequestData.setAccumulation("1");
		listQuestionRequestData.setChoices(singletonList("LIST"));

		// Creating mock blank attribute

		Attribute blankAttributeForQuestion = new Attribute();
		blankAttributeForQuestion.setAlias("BLANK");
		blankAttributeForQuestion.setExtraDataType("BLANK");

		// Creating mock write in attribute

		Attribute writeInAttributeForQuestion = new Attribute();
		writeInAttributeForQuestion.setAlias("WRITEIN");
		writeInAttributeForQuestion.setExtraDataType("NONE");

		Question candidatesExistingQuestion = new Question();
		candidatesExistingQuestion.setId(candidatesQuestionRequestData.getId());
		candidatesExistingQuestion.setMax(Integer.parseInt(candidatesQuestionRequestData.getMax()));
		candidatesExistingQuestion.setMin(Integer.parseInt(candidatesQuestionRequestData.getMin()));
		candidatesExistingQuestion.setWriteIn(Objects.equals(candidatesQuestionRequestData.getWriteIn(), "0") ? 0 : 1);
		candidatesExistingQuestion.setBlankAttribute(blankAttributeForQuestion);
		candidatesExistingQuestion.setWriteInAttribute(writeInAttributeForQuestion);
		candidatesExistingQuestion.setAttribute(candidatesQuestionAttribute);

		Question listExistingQuestion = new Question();
		listExistingQuestion.setId(listQuestionRequestData.getId());
		listExistingQuestion.setMax(Integer.parseInt(candidatesQuestionRequestData.getMax()));
		listExistingQuestion.setMin(Integer.parseInt(candidatesQuestionRequestData.getMin()));
		listExistingQuestion.setWriteIn(Objects.equals(candidatesQuestionRequestData.getWriteIn(), "0") ? 0 : 1);
		listExistingQuestion.setBlankAttribute(blankAttributeForQuestion);
		listExistingQuestion.setWriteInAttribute(writeInAttributeForQuestion);
		listExistingQuestion.setAttribute(listQuestionAttribute);

		// Creating mock options
		List<Option> q1Options = asList(new Option(), new Option());
		List<Option> q2Options = singletonList(new Option());
		List<Option> blankOptions = emptyList();
		List<Option> writeInOptions = emptyList();

		// Expectation
		when(questionRepository.findOne("candidatesExistingQuestion")).thenReturn(candidatesExistingQuestion);
		when(questionRepository.findOne("listExistingQuestion")).thenReturn(listExistingQuestion);

		when(attributesTransformer.fromQuestionRequestDataToBlankAttribute(anyObject(), anyObject())).thenReturn(blankAttributeForQuestion);
		when(attributesTransformer.fromQuestionRequestDataToWriteInAttribute(anyObject())).thenReturn(writeInAttributeForQuestion);
		when(attributesTransformer.createQuestionAttribute(candidatesQuestionRequestData.getAlias())).thenReturn(candidatesQuestionAttribute);
		when(attributesTransformer.createQuestionAttribute(listQuestionRequestData.getAlias())).thenReturn(listQuestionAttribute);
		when(optionsGenerator.generate(anyObject(), anyObject(), anyString())).thenReturn(q1Options).thenReturn(q2Options);
		when(optionsGenerator.generateBlanks(anyObject(), anyObject(), anyString(), anyString(), anyString())).thenReturn(blankOptions);
		when(optionsGenerator.generateWriteIns(anyObject(), anyObject(), anyString(), anyString())).thenReturn(writeInOptions);

		String fullBlank = "false";

		/*
		 * Check that the question attribute is the same that in the structure created because is taken
		 * from the structure.In votation, the attribute contained in the structure is already a
		 * question.
		 */
		Set<Question> questions = classUnderTest
				.fromQuestionDataToQuestion(asList(candidatesQuestionRequestData, listQuestionRequestData), attributes, fullBlank);

		Optional<Question> createdCandidatesQuestionOptional = questions.stream()
				.filter(createdQuestion -> createdQuestion.getAttribute().getAlias().equals(candidatesQuestionRequestData.getAlias())).findAny();

		Question createdCandidatesQuestion = createdCandidatesQuestionOptional.get();

		Optional<Question> createdListQuestionOptional = questions.stream()
				.filter(createdQuestion -> createdQuestion.getAttribute().getAlias().equals(listQuestionRequestData.getAlias())).findAny();

		Question createdListQuestion = createdListQuestionOptional.get();

		assertThat(questions.size(), is(2));
		assertThat(createdCandidatesQuestion.getAttribute().getAlias(), is(candidatesQuestionRequestData.getAlias()));
		assertThat(createdListQuestion.getAttribute().getAlias(), is(listQuestionRequestData.getAlias()));

		// check that the attribute is not created but taken from the structure.
		// In votation, the question attribute is the same that the one is sent
		// in the structure.
		assertThat(createdCandidatesQuestion.getAttribute(), is(candidatesQuestionAttribute));
		assertThat(createdListQuestion.getAttribute(), is(listQuestionAttribute));

		assertNotNull(createdCandidatesQuestion.getBlankAttribute());
		assertNotNull(createdListQuestion.getBlankAttribute());
		assertNotNull(createdCandidatesQuestion.getWriteInAttribute());
		assertNotNull(createdListQuestion.getWriteInAttribute());

		assertThat(createdCandidatesQuestion.getOptions().size(), is(2));
		assertThat(createdListQuestion.getOptions().size(), is(1));

	}

	/*
	 * Test that writeIns attributes are generated for a votation model:
	 */
	@Test
	public void testHappyPathForVotationWithWriteIns() {

		Set<Attribute> attributes = new HashSet<>();

		// Create votation choices attributes

		Attribute votationChoiceAttribute1 = new Attribute();
		votationChoiceAttribute1.setAlias("CHOICE1");
		votationChoiceAttribute1.setExtraDataType("NONE");

		Attribute votationChoiceAttribute2 = new Attribute();
		votationChoiceAttribute2.setAlias("CHOICE2");
		votationChoiceAttribute2.setExtraDataType("NONE");

		Attribute votationChoiceAttribute3 = new Attribute();
		votationChoiceAttribute3.setAlias("CHOICE3");
		votationChoiceAttribute3.setExtraDataType("NONE");

		Attribute votationChoiceAttribute4 = new Attribute();
		votationChoiceAttribute4.setAlias("CHOICE4");
		votationChoiceAttribute4.setExtraDataType("NONE");

		// Create votation question attributes

		Attribute votationQuestionAttribute1 = new Attribute();
		votationQuestionAttribute1.setAlias("QUESTION1");
		votationQuestionAttribute1.setExtraDataType("NONE");

		Attribute votationQuestionAttribute2 = new Attribute();
		votationQuestionAttribute2.setAlias("QUESTION2");
		votationQuestionAttribute2.setExtraDataType("NONE");

		// Build attributes structure (LINKING CHOICES TO QUESTIONS)

		Set<Attribute> choicesAttributesForQuestion1 = new HashSet<>();
		choicesAttributesForQuestion1.add(votationChoiceAttribute1);
		choicesAttributesForQuestion1.add(votationChoiceAttribute2);
		Set<Attribute> choicesAttributesForQuestion2 = singleton(votationChoiceAttribute3);

		votationQuestionAttribute1.addStructureRelations(choicesAttributesForQuestion1);
		votationQuestionAttribute2.addStructureRelations(choicesAttributesForQuestion2);

		attributes.add(votationChoiceAttribute1);
		attributes.add(votationChoiceAttribute2);
		attributes.add(votationChoiceAttribute3);
		attributes.add(votationChoiceAttribute4);
		attributes.add(votationQuestionAttribute1);
		attributes.add(votationQuestionAttribute2);

		// Voting for CHOICE 3
		QuestionRESTData questionRequestData = new QuestionRESTData();
		questionRequestData.setAlias("QUESTION1");
		questionRequestData.setMax("1");
		questionRequestData.setMin("1");
		questionRequestData.setWriteIn("true");
		questionRequestData.setBlankText("The blank text 1");
		questionRequestData.setAccumulation("1");
		questionRequestData.setChoices(asList("CHOICE1", "CHOICE2"));

		// Voting for CHOICE 3
		QuestionRESTData questionRequestData2 = new QuestionRESTData();
		questionRequestData2.setAlias("QUESTION2");
		questionRequestData2.setMax("1");
		questionRequestData2.setMin("1");
		questionRequestData2.setWriteIn("true");
		questionRequestData2.setBlankText("The blank text 2");
		questionRequestData2.setAccumulation("1");
		questionRequestData2.setChoices(singletonList("CHOICE4"));
		questionRequestData2.setFusions(Arrays.asList(Arrays.asList("Alias")));

		// Creating mock blank attribute
		Attribute blankAttributeForQuestion = new Attribute();
		blankAttributeForQuestion.setAlias("BLANKALIAS");
		blankAttributeForQuestion.setExtraDataType("BLANK");
		// Creating mock write in attribute
		Attribute writeInAttributeForQuestion = new Attribute();
		writeInAttributeForQuestion.setAlias("WRITEINALIAS");
		writeInAttributeForQuestion.setExtraDataType("NONE");
		// Creating mock options
		List<Option> q1Options = asList(new Option(), new Option());
		List<Option> q2Options = singletonList(new Option());
		List<Option> blankOptions = emptyList();
		List<Option> q1WriteInOptions = singletonList(new Option());
		List<Option> q2WriteInOptions = singletonList(new Option());

		// Expectation
		when(attributesTransformer.fromQuestionRequestDataToBlankAttribute(anyObject(), anyObject())).thenReturn(blankAttributeForQuestion);
		when(attributesTransformer.fromQuestionRequestDataToWriteInAttribute(anyObject())).thenReturn(writeInAttributeForQuestion);
		when(attributesTransformer.createQuestionAttribute(anyObject())).thenReturn(votationQuestionAttribute1);
		when(optionsGenerator.generate(anyObject(), anyObject(), anyString())).thenReturn(q1Options).thenReturn(q2Options);
		when(optionsGenerator.generateBlanks(anyObject(), anyObject(), anyString(), anyString(), anyString())).thenReturn(blankOptions);
		when(optionsGenerator.generateWriteIns(anyObject(), anyObject(), anyString(), anyString())).thenReturn(q1WriteInOptions)
				.thenReturn(q2WriteInOptions);

		String fullBlank = "false";
		/*
		 * Check that the question attribute is the same that in the structure created because is taken
		 * from the structure.In votation, the attribute contained in the structure is already a
		 * question.
		 */
		Set<Question> questions = classUnderTest.fromQuestionDataToQuestion(asList(questionRequestData, questionRequestData2), attributes, fullBlank);

		assertThat(questions.size(), is(2));

		Optional<Question> createdQuestion1Optional = questions.stream()
				.filter(createdQuestion -> createdQuestion.getAttribute().getAlias().equals(questionRequestData.getAlias())).findAny();
		assertTrue(createdQuestion1Optional.isPresent());
		Question createdQuestion1 = createdQuestion1Optional.get();
		Optional<Question> createdQuestion2Optional = questions.stream()
				.filter(createdQuestion -> createdQuestion.getAttribute().getAlias().equals(questionRequestData2.getAlias())).findAny();
		assertTrue(createdQuestion2Optional.isPresent());
		Question createdQuestion2 = createdQuestion2Optional.get();

		assertThat(createdQuestion1.getAttribute().getAlias(), is(questionRequestData.getAlias()));
		assertThat(createdQuestion2.getAttribute().getAlias(), is(questionRequestData2.getAlias()));
		assertThat(createdQuestion1.getFusions(), is("[[]]"));
		assertThat(createdQuestion2.getFusions(), is("[[\"Alias\"]]"));

		// check that the attribute is not created but taken from the structure.
		// In votation, the question attribute is the same that the one is sent
		// in the structure.
		assertThat(createdQuestion1.getAttribute(), is(votationQuestionAttribute1));
		assertThat(createdQuestion2.getAttribute(), is(votationQuestionAttribute2));

		assertNotNull(createdQuestion1.getBlankAttribute());
		assertNotNull(createdQuestion2.getBlankAttribute());
		assertNotNull(createdQuestion1.getWriteInAttribute());
		assertNotNull(createdQuestion2.getWriteInAttribute());

		assertThat(createdQuestion1.getOptions().size(), is(3));
		assertThat(createdQuestion2.getOptions().size(), is(2));

	}

	@Test
	public void testBackAndForth() {

		Set<Attribute> attributes = new HashSet<>();

		// Create votation choices attributes

		Attribute votationChoiceAttribute1 = new Attribute();
		votationChoiceAttribute1.setAlias("CHOICE1");
		votationChoiceAttribute1.setExtraDataType("NONE");

		Attribute votationChoiceAttribute2 = new Attribute();
		votationChoiceAttribute2.setAlias("CHOICE2");
		votationChoiceAttribute2.setExtraDataType("NONE");

		Attribute votationChoiceAttribute3 = new Attribute();
		votationChoiceAttribute3.setAlias("CHOICE3");
		votationChoiceAttribute3.setExtraDataType("NONE");

		// Create votation question attributes

		Attribute votationQuestionAttribute1 = new Attribute();
		votationQuestionAttribute1.setAlias("QUESTION1");
		votationQuestionAttribute1.setExtraDataType("NONE");

		Attribute votationQuestionAttribute2 = new Attribute();
		votationQuestionAttribute2.setAlias("QUESTION2");
		votationQuestionAttribute2.setExtraDataType("NONE");

		// Build attributes structure (LINKING CHOICES TO QUESTIONS)

		Set<Attribute> choicesAttributesForQuestion1 = new HashSet<>();
		choicesAttributesForQuestion1.add(votationChoiceAttribute1);
		choicesAttributesForQuestion1.add(votationChoiceAttribute2);
		Set<Attribute> choicesAttributesForQuestion2 = singleton(votationChoiceAttribute3);

		votationQuestionAttribute1.addStructureRelations(choicesAttributesForQuestion1);
		votationQuestionAttribute2.addStructureRelations(choicesAttributesForQuestion2);

		attributes.add(votationChoiceAttribute1);
		attributes.add(votationChoiceAttribute2);
		attributes.add(votationChoiceAttribute3);
		attributes.add(votationQuestionAttribute1);
		attributes.add(votationQuestionAttribute2);

		QuestionRESTData questionRequestData = new QuestionRESTData();
		questionRequestData.setAlias("QUESTION1");
		questionRequestData.setMax("1");
		questionRequestData.setMin("1");
		questionRequestData.setWriteIn("false");
		questionRequestData.setBlankText("The blank text 1");
		questionRequestData.setAccumulation("1");
		questionRequestData.setChoices(asList(votationChoiceAttribute1.getAlias(), votationChoiceAttribute2.getAlias()));

		QuestionRESTData questionRequestData2 = new QuestionRESTData();
		questionRequestData2.setAlias("QUESTION2");
		questionRequestData2.setMax("1");
		questionRequestData2.setMin("1");
		questionRequestData2.setWriteIn("true");
		questionRequestData2.setBlankText("The blank text 2");
		questionRequestData2.setAccumulation("1");
		questionRequestData2.setChoices(singletonList(votationChoiceAttribute3.getAlias()));

		List<QuestionRESTData> questionsRequestData = asList(questionRequestData, questionRequestData2);

		// Expectation
		when(attributesTransformer.fromQuestionRequestDataToBlankAttribute(anyObject(), anyObject())).thenCallRealMethod();
		when(attributesTransformer.fromQuestionRequestDataToWriteInAttribute(anyObject())).thenCallRealMethod();
		when(attributesTransformer.createQuestionAttribute(anyObject())).thenCallRealMethod();
		when(optionsGenerator.generate(anyObject(), anyObject(), anyString())).thenCallRealMethod();
		when(optionsGenerator.generateBlanks(anyObject(), anyObject(), anyString(), anyString(), anyString())).thenCallRealMethod();
		when(optionsGenerator.generateWriteIns(anyObject(), anyObject(), anyString(), anyString())).thenCallRealMethod();

		String fullBlank = "false";
		/*
		 * Check that the question attribute is the same that in the structure created because is taken
		 * from the structure.In votation, the attribute contained in the structure is already a
		 * question.
		 */
		Set<Question> calculatedQuestions = classUnderTest.fromQuestionDataToQuestion(questionsRequestData, attributes, fullBlank);

		List<QuestionRESTData> calculatedQuestionsRequestData = classUnderTest.fromQuestionToQuestionData(calculatedQuestions);

		assertThat(questionsRequestData.size(), is(calculatedQuestionsRequestData.size()));

		Iterator<QuestionRESTData> questionsRequestDataIterator = questionsRequestData.iterator();

		while (questionsRequestDataIterator.hasNext()) {

			QuestionRESTData questionRESTData = questionsRequestDataIterator.next();
			Optional<QuestionRESTData> calculatedQuestionRESTDataOptional = calculatedQuestionsRequestData.stream()
					.filter(calculatedQuestionRequestData -> calculatedQuestionRequestData.getAlias().equals(questionRESTData.getAlias())).findAny();
			assertTrue(calculatedQuestionRESTDataOptional.isPresent());
			QuestionRESTData calculatedQuestionRESTData = calculatedQuestionRESTDataOptional.get();

			assertNotNull(calculatedQuestionRESTData.getId());
			assertThat(questionRESTData.getAlias(), is(calculatedQuestionRESTData.getAlias()));
			assertThat(questionRESTData.getMax(), is(calculatedQuestionRESTData.getMax()));
			assertThat(questionRESTData.getMin(), is(calculatedQuestionRESTData.getMin()));
			assertThat(questionRESTData.getWriteIn(), is(calculatedQuestionRESTData.getWriteIn()));
			assertThat(questionRESTData.getAccumulation(), is(calculatedQuestionRESTData.getAccumulation()));
			assertThat(questionRESTData.getBlankText(), is(calculatedQuestionRESTData.getBlankText()));
			assertThat(questionRESTData.getFusions().size(), is(1));
			assertThat(questionRESTData.getFusions().get(0).size(), is(0));

			Iterator<String> choicesIterator = questionRESTData.getChoices().iterator();

			while (choicesIterator.hasNext()) {
				String choice = choicesIterator.next();
				assertThat(calculatedQuestionRESTData.getChoices(), hasItem(choice));
			}

		}
	}

}
