/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.Test;

import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.Option;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;
import ch.post.it.evoting.configuration.core.export.rest.resource.AttributeExportResource;

/**
 * The class for testing exporting Attribute list.
 */
public class AttributeExportResourceListBuilderTest {

	/**
	 * The class under test.
	 */
	private final AttributeExportResourceListBuilder attributeBuilder = new AttributeExportResourceListBuilder();

	/**
	 * Test build happy path for votation dd-nb.
	 */
	@Test
	public void testBuildHappyPathDDNB() {

		final Set<Attribute> attributes = new HashSet<>();

		final Attribute attributeQuestion = generateAttribute("26d0d77f147c4620b9264977feb868f7", true, 0, "dd-nb", "NONE");
		final Attribute attributeAnswer1 = generateAttribute("9b9434cd5d5e43bab2b9e064aa0d12e0", false, 0, "dd-nb1", "NONE");
		final Attribute attributeAnswer2 = generateAttribute("cf2a9da6b424478fa5e535b0174c5e26", false, 1, "dd-nb2", "NONE");
		final Attribute attributeBlankQuestion = generateAttribute("c85e0ce3a2154c0095ae0bdc9f3c85c9", false, -1, "Blank Question", "NONE");
		final Attribute attributeWriteInQuestion = generateAttribute("4a917723176448ec96b2fecdd86fe884", false, -1, "WriteIn Question", "NONE");

		attributes.add(attributeAnswer2);
		attributes.add(attributeQuestion);
		attributes.add(attributeAnswer1);
		attributes.add(attributeBlankQuestion);
		attributes.add(attributeWriteInQuestion);

		attributeQuestion.getStructureRelations().add(attributeAnswer1);
		attributeQuestion.getStructureRelations().add(attributeAnswer2);

		final Set<Question> questions = new HashSet<>();

		final Question question = generateQuestion("50e2e005c2c0413a96cd6b36e659fae0", 1, 0, 1, 0, attributeQuestion, attributeBlankQuestion,
				attributeWriteInQuestion);

		final Set<Option> options = new HashSet<>();
		options.add(generateOption("a178cc668d9043efa1ce1c3f6c8d8877", attributeAnswer1, question));
		options.add(generateOption("7cc1ca8cd2b64e74a28576912d776fc6", attributeAnswer2, question));
		question.addOptions(options);
		questions.add(question);

		/* Execution */
		final List<AttributeExportResource> attributeExportResources = attributeBuilder.build(attributes, questions);

		/* Verifications */
		final AttributeExportResource attributeExportResource0 = attributeExportResources.get(0);

		assertEquals("c85e0ce3a2154c0095ae0bdc9f3c85c9", attributeExportResource0.getId());
		assertEquals("Blank Question", attributeExportResource0.getAlias());
		assertEquals("false", attributeExportResource0.getCorrectness());

		assertEquals(1, attributeExportResource0.getRelated().size());
		assertTrue(attributeExportResource0.getRelated().contains(attributeQuestion.getId()));

		final AttributeExportResource attributeExportResource1 = attributeExportResources.get(1);

		assertEquals("4a917723176448ec96b2fecdd86fe884", attributeExportResource1.getId());
		assertEquals("WriteIn Question", attributeExportResource1.getAlias());
		assertEquals("false", attributeExportResource1.getCorrectness());

		assertEquals(1, attributeExportResource1.getRelated().size());

		final AttributeExportResource attributeExportResource2 = attributeExportResources.get(2);

		assertEquals("26d0d77f147c4620b9264977feb868f7", attributeExportResource2.getId());
		assertEquals("dd-nb", attributeExportResource2.getAlias());
		assertEquals("true", attributeExportResource2.getCorrectness());

		assertEquals(0, attributeExportResource2.getRelated().size());

		final AttributeExportResource attributeExportResource3 = attributeExportResources.get(3);

		assertEquals("9b9434cd5d5e43bab2b9e064aa0d12e0", attributeExportResource3.getId());
		assertEquals("dd-nb1", attributeExportResource3.getAlias());
		assertEquals("false", attributeExportResource3.getCorrectness());

		assertEquals(1, attributeExportResource3.getRelated().size());
		assertTrue(attributeExportResource3.getRelated().contains(attributeQuestion.getId()));

		final AttributeExportResource attributeExportResource4 = attributeExportResources.get(4);

		assertEquals("cf2a9da6b424478fa5e535b0174c5e26", attributeExportResource4.getId());
		assertEquals("dd-nb2", attributeExportResource4.getAlias());
		assertEquals("false", attributeExportResource4.getCorrectness());

		assertEquals(1, attributeExportResource4.getRelated().size());
		assertTrue(attributeExportResource4.getRelated().contains(attributeQuestion.getId()));
	}

	/**
	 * Test build happy path for votation dd-ab.
	 */
	@Test
	public void testBuildHappyPathDDAB() {

		final Set<Attribute> attributes = new HashSet<>();

		final Attribute attributeQuestion = generateAttribute("f9f3b581f27a43789f42f4841002d319", true, 0, "dd-ab", "NONE");
		final Attribute attributeAnswer1 = generateAttribute("95331a0df37e44299a28d64d9ca6ba2e", false, 0, "dd-ab1", "NONE");
		final Attribute attributeBlank = generateAttribute("b4f8afb4d56b449cbcd1ae28b94300ee", false, -1, "Blank", "NONE");
		final Attribute attributeWriteIn = generateAttribute("88bd98bbacfc4522a2e02ed40c4a72a8", false, -1, "WriteIn", "NONE");

		attributes.add(attributeAnswer1);
		attributes.add(attributeQuestion);
		attributes.add(attributeBlank);
		attributes.add(attributeWriteIn);

		attributeQuestion.getStructureRelations().add(attributeAnswer1);

		final Set<Question> questions = new HashSet<>();

		final Question question = generateQuestion("50e2e005c2c0413a96cd6b36e659fae0", 1, 0, 1, 0, attributeQuestion, attributeBlank, attributeWriteIn);

		final Set<Option> options = new HashSet<>();
		options.add(generateOption("a178cc668d9043efa1ce1c3f6c8d8877", attributeAnswer1, question));
		question.addOptions(options);
		questions.add(question);

		/* Execution */
		final List<AttributeExportResource> attributeExportResources = attributeBuilder.build(attributes, questions);

		/* Verifications */
		final AttributeExportResource attributeExportResource0 = attributeExportResources.get(0);

		assertEquals(attributeBlank.getId(), attributeExportResource0.getId());
		assertEquals(attributeBlank.getAlias(), attributeExportResource0.getAlias());
		assertEquals("false", attributeExportResource0.getCorrectness());

		assertEquals(1, attributeExportResource0.getRelated().size());
		assertTrue(attributeExportResource0.getRelated().contains(attributeQuestion.getId()));

		final AttributeExportResource attributeExportResource1 = attributeExportResources.get(1);

		assertEquals(attributeWriteIn.getId(), attributeExportResource1.getId());
		assertEquals(attributeWriteIn.getAlias(), attributeExportResource1.getAlias());
		assertEquals("false", attributeExportResource1.getCorrectness());

		assertEquals(1, attributeExportResource1.getRelated().size());

		final AttributeExportResource attributeExportResource2 = attributeExportResources.get(2);

		assertEquals(attributeQuestion.getId(), attributeExportResource2.getId());
		assertEquals(attributeQuestion.getAlias(), attributeExportResource2.getAlias());
		assertEquals("true", attributeExportResource2.getCorrectness());

		assertEquals(0, attributeExportResource2.getRelated().size());

		final AttributeExportResource attributeExportResource3 = attributeExportResources.get(3);

		assertEquals(attributeAnswer1.getId(), attributeExportResource3.getId());
		assertEquals(attributeAnswer1.getAlias(), attributeExportResource3.getAlias());
		assertEquals("false", attributeExportResource3.getCorrectness());

		assertEquals(1, attributeExportResource3.getRelated().size());
		assertTrue(attributeExportResource3.getRelated().contains(attributeQuestion.getId()));
	}

	/**
	 * Test build happy path for PREFECT ALLOW BLANK.
	 */
	@Test
	public void testBuildHappyPathPRAB() {

		final Set<Attribute> attributes = new HashSet<>();

		final Attribute attributeCandidatesQuestion = generateAttribute("3e4cd5337e204f5591808887fa2cea02", true, -2, "candidates_question", "NONE");
		final Attribute attributeBlankCandidate = generateAttribute("7defa20679bc4582a1efcc7b33aed45a", false, -1, "Blank Candidate", "NONE");
		final Attribute attributeWriteInCandidate = generateAttribute("56892a78b462437d88c6259a95f14b5b", false, -1, "Write in Candidate", "NONE");
		final Attribute attributeQuestion1 = generateAttribute("9053f1203ecf4281b220b9c385c3c18e", false, 0, "PR_AB1", "NONE");
		final Attribute attributeAnswer11 = generateAttribute("e009fda34d674273bfd187b43c409a44", false, 0, "PR_AB11id", "NONE");
		final Attribute attributeAnswer12 = generateAttribute("b09d8da03cbb49b785207080e66e338b", false, 1, "PR_AB12id", "NONE");

		final Attribute attributeQuestion2 = generateAttribute("980cd86438a048e78737405f34687c05", false, 1, "PR_AB2", "NONE");
		final Attribute attributeAnswer21 = generateAttribute("85bb39c30ba14d29999bd272da0412dd", false, 0, "PR_AB21id", "NONE");
		final Attribute attributeAnswer22 = generateAttribute("6d735c50a81e4b24b9fc721c6b18f82c", false, 1, "PR_AB22id", "NONE");

		attributes.add(attributeAnswer21);
		attributes.add(attributeAnswer12);
		attributes.add(attributeAnswer22);
		attributes.add(attributeAnswer11);
		attributes.add(attributeCandidatesQuestion);
		attributes.add(attributeBlankCandidate);
		attributes.add(attributeWriteInCandidate);
		attributes.add(attributeQuestion2);
		attributes.add(attributeQuestion1);

		attributeQuestion1.getStructureRelations().add(attributeAnswer11);
		attributeQuestion1.getStructureRelations().add(attributeAnswer12);
		attributeQuestion2.getStructureRelations().add(attributeAnswer21);
		attributeQuestion2.getStructureRelations().add(attributeAnswer22);

		final Set<Question> questions = new HashSet<>();

		final Question question = generateQuestion("efef32e4936848e083be8fbc1ede0af6", 1, 0, 1, 0, attributeCandidatesQuestion, attributeBlankCandidate,
				attributeWriteInCandidate);

		final Set<Option> options = new HashSet<>();
		options.add(generateOption("723db570bfff4985a26dbf050816c764", attributeAnswer11, question));
		options.add(generateOption("723db570bfff4985a26dbf050816c765", attributeAnswer12, question));
		options.add(generateOption("723db570bfff4985a26dbf050816c766", attributeAnswer21, question));
		options.add(generateOption("723db570bfff4985a26dbf050816c767", attributeAnswer22, question));
		question.addOptions(options);
		questions.add(question);

		/* Execution */
		final List<AttributeExportResource> attributeExportResources = attributeBuilder.build(attributes, questions);

		/* Verifications */
		final AttributeExportResource attributeExportResource0 = attributeExportResources.get(0);

		assertEquals(attributeCandidatesQuestion.getId(), attributeExportResource0.getId());
		assertEquals(attributeCandidatesQuestion.getAlias(), attributeExportResource0.getAlias());
		assertEquals("true", attributeExportResource0.getCorrectness());

		assertEquals(0, attributeExportResource0.getRelated().size());

		final AttributeExportResource attributeExportResource1 = attributeExportResources.get(1);

		assertEquals(attributeWriteInCandidate.getId(), attributeExportResource1.getId());
		assertEquals(attributeWriteInCandidate.getAlias(), attributeExportResource1.getAlias());
		assertEquals("false", attributeExportResource1.getCorrectness());

		assertEquals(1, attributeExportResource1.getRelated().size());

		final AttributeExportResource attributeExportResource2 = attributeExportResources.get(2);

		assertEquals(attributeBlankCandidate.getId(), attributeExportResource2.getId());
		assertEquals(attributeBlankCandidate.getAlias(), attributeExportResource2.getAlias());
		assertEquals("false", attributeExportResource2.getCorrectness());

		assertEquals(1, attributeExportResource2.getRelated().size());

		final AttributeExportResource attributeExportResource3 = attributeExportResources.get(3);

		assertEquals(attributeQuestion1.getId(), attributeExportResource3.getId());
		assertEquals(attributeQuestion1.getAlias(), attributeExportResource3.getAlias());
		assertEquals("false", attributeExportResource3.getCorrectness());

		assertEquals(0, attributeExportResource3.getRelated().size());

		final AttributeExportResource attributeExportResource4 = attributeExportResources.get(4);

		assertEquals(attributeQuestion2.getId(), attributeExportResource4.getId());
		assertEquals(attributeQuestion2.getAlias(), attributeExportResource4.getAlias());
		assertEquals("false", attributeExportResource4.getCorrectness());

		assertEquals(0, attributeExportResource4.getRelated().size());

		final AttributeExportResource attributeExportResource5 = attributeExportResources.get(5);

		assertEquals(attributeAnswer11.getId(), attributeExportResource5.getId());
		assertEquals(attributeAnswer11.getAlias(), attributeExportResource5.getAlias());
		assertEquals("false", attributeExportResource5.getCorrectness());

		assertEquals(2, attributeExportResource5.getRelated().size());
		assertTrue(attributeExportResource5.getRelated().contains(attributeQuestion1.getId()));
		assertTrue(attributeExportResource5.getRelated().contains(attributeCandidatesQuestion.getId()));

		final AttributeExportResource attributeExportResource6 = attributeExportResources.get(6);

		assertEquals(attributeAnswer12.getId(), attributeExportResource6.getId());
		assertEquals(attributeAnswer12.getAlias(), attributeExportResource6.getAlias());
		assertEquals("false", attributeExportResource6.getCorrectness());

		assertEquals(2, attributeExportResource6.getRelated().size());
		assertTrue(attributeExportResource6.getRelated().contains(attributeQuestion1.getId()));
		assertTrue(attributeExportResource6.getRelated().contains(attributeCandidatesQuestion.getId()));

		final AttributeExportResource attributeExportResource7 = attributeExportResources.get(7);

		assertEquals(attributeAnswer21.getId(), attributeExportResource7.getId());
		assertEquals(attributeAnswer21.getAlias(), attributeExportResource7.getAlias());
		assertEquals("false", attributeExportResource7.getCorrectness());

		assertEquals(2, attributeExportResource7.getRelated().size());
		assertTrue(attributeExportResource7.getRelated().contains(attributeQuestion2.getId()));
		assertTrue(attributeExportResource7.getRelated().contains(attributeCandidatesQuestion.getId()));

		final AttributeExportResource attributeExportResource8 = attributeExportResources.get(8);

		assertEquals(attributeAnswer22.getId(), attributeExportResource8.getId());
		assertEquals(attributeAnswer22.getAlias(), attributeExportResource8.getAlias());
		assertEquals("false", attributeExportResource8.getCorrectness());

		assertEquals(2, attributeExportResource8.getRelated().size());
		assertTrue(attributeExportResource8.getRelated().contains(attributeQuestion2.getId()));
		assertTrue(attributeExportResource8.getRelated().contains(attributeCandidatesQuestion.getId()));
	}

	/**
	 * Test build happy path for Lists and Candidates Allow BLANK.
	 */
	@Test
	public void testBuildHappyPathOL_AB() {

		final Set<Attribute> attributes = new HashSet<>();

		final Attribute attributeListQuestion = generateAttribute("d126a780fa0b4f329f3f2e39d5791047", true, -4, "List_question", "NONE");
		final Attribute attributeCandidatesQuestion = generateAttribute("3bb9854dc86d42f58a8515d1541d8e26", true, -3, "candidates_question", "NONE");
		final Attribute attributeBlankList = generateAttribute("bdd00f41598f4b37ba042de36fb5b7a9", false, -2, "BlankList", "NONE");
		final Attribute attributeWriteInList = generateAttribute("4ae1fe334ff8461d85908110e1a2f3a2", false, -2, "WriteInList", "NONE");
		final Attribute attributeBlankCandidate = generateAttribute("21dded353fe54375977aecf7d38bff7c", false, -1, "BlankCandidate", "NONE");
		final Attribute attributeWriteInCandidate = generateAttribute("3f577e45c6db4beea0302ed084e0a7b3", false, -1, "WriteInCandidate", "NONE");

		final Attribute attributeQuestion1 = generateAttribute("9c1b7a2ba17549299472f7977c84a7c0", false, 0, "OL_NAB1id", "NONE");
		final Attribute attributeAnswer11 = generateAttribute("a5d9af59b809412c950055fa32fe7a77", false, 0, "OL_NAB11id", "NONE");
		final Attribute attributeAnswer12 = generateAttribute("dc241491ace24bbaa201e653d40e8c6b", false, 1, "OL_NAB12id", "NONE");

		final Attribute attributeQuestion2 = generateAttribute("d3560037a56b4628b5d78f456395f4e2", false, 1, "OL_NAB2id", "NONE");
		final Attribute attributeAnswer21 = generateAttribute("6eda9b7354174db89eeb46b082642b0b", false, 0, "OL_NAB21id", "NONE");
		final Attribute attributeAnswer22 = generateAttribute("c9c246c225154d0ca0a1141280145dd5", false, 1, "OL_NAB22id", "NONE");

		attributes.add(attributeBlankList);
		attributes.add(attributeWriteInList);
		attributes.add(attributeAnswer21);
		attributes.add(attributeAnswer12);
		attributes.add(attributeAnswer22);
		attributes.add(attributeAnswer11);
		attributes.add(attributeCandidatesQuestion);
		attributes.add(attributeBlankCandidate);
		attributes.add(attributeWriteInCandidate);
		attributes.add(attributeListQuestion);
		attributes.add(attributeQuestion2);
		attributes.add(attributeQuestion1);

		attributeQuestion1.getStructureRelations().add(attributeAnswer11);
		attributeQuestion1.getStructureRelations().add(attributeAnswer12);
		attributeQuestion2.getStructureRelations().add(attributeAnswer21);
		attributeQuestion2.getStructureRelations().add(attributeAnswer22);

		final Set<Question> questions = new HashSet<>();

		final Question questionCand = generateQuestion("a025cd2b191b4057a1b14fdd3226a646", 1, 0, 1, 0, attributeCandidatesQuestion, attributeBlankCandidate,
				attributeWriteInCandidate);

		final Set<Option> candidateOptions = new HashSet<>();
		candidateOptions.add(generateOption("459e6a5fb17e4f29ba5a22fc59784994", attributeAnswer11, questionCand));
		candidateOptions.add(generateOption("2a5c2fd244c84b998ba5750a04aedc6c", attributeAnswer12, questionCand));
		candidateOptions.add(generateOption("e9c1605f21b449bd9d0ab8c2d19133d9", attributeAnswer21, questionCand));
		candidateOptions.add(generateOption("30302a8eb7284fff88d3495d6e7e38a0", attributeAnswer22, questionCand));
		questionCand.addOptions(candidateOptions);
		questions.add(questionCand);

		final Question questionList = generateQuestion("8737abc20e1f4482b3043cfba35f188e", 1, 0, 1, 0, attributeListQuestion, attributeBlankList,
				attributeWriteInList);

		final Set<Option> listOptions = new HashSet<>();
		listOptions.add(generateOption("a1eb8c270d3445379702b401b4a36da9", attributeQuestion1, questionList));
		listOptions.add(generateOption("3abaf35428224f04892a47573bfdf1a7", attributeQuestion2, questionList));
		questionList.addOptions(listOptions);
		questions.add(questionList);

		/* Execution */
		final List<AttributeExportResource> attributeExportResources = attributeBuilder.build(attributes, questions);

		/* Verifications */
		final AttributeExportResource attributeExportResource0 = attributeExportResources.get(0);

		assertEquals(attributeListQuestion.getId(), attributeExportResource0.getId());
		assertEquals(attributeListQuestion.getAlias(), attributeExportResource0.getAlias());
		assertEquals("true", attributeExportResource0.getCorrectness());

		assertEquals(0, attributeExportResource0.getRelated().size());

		final AttributeExportResource attributeExportResource1 = attributeExportResources.get(1);

		assertEquals(attributeCandidatesQuestion.getId(), attributeExportResource1.getId());
		assertEquals(attributeCandidatesQuestion.getAlias(), attributeExportResource1.getAlias());
		assertEquals("true", attributeExportResource1.getCorrectness());

		assertEquals(0, attributeExportResource1.getRelated().size());

		final AttributeExportResource attributeExportResource2 = attributeExportResources.get(2);

		assertEquals(attributeWriteInList.getId(), attributeExportResource2.getId());
		assertEquals(attributeWriteInList.getAlias(), attributeExportResource2.getAlias());
		assertEquals("false", attributeExportResource2.getCorrectness());

		assertEquals(1, attributeExportResource2.getRelated().size());
		assertTrue(attributeExportResource2.getRelated().contains(attributeListQuestion.getId()));

		final AttributeExportResource attributeExportResource3 = attributeExportResources.get(3);

		assertEquals(attributeBlankList.getId(), attributeExportResource3.getId());
		assertEquals(attributeBlankList.getAlias(), attributeExportResource3.getAlias());
		assertEquals("false", attributeExportResource3.getCorrectness());

		assertEquals(1, attributeExportResource3.getRelated().size());
		assertTrue(attributeExportResource3.getRelated().contains(attributeListQuestion.getId()));

		final AttributeExportResource attributeExportResource4 = attributeExportResources.get(4);

		assertEquals(attributeWriteInCandidate.getId(), attributeExportResource4.getId());
		assertEquals(attributeWriteInCandidate.getAlias(), attributeExportResource4.getAlias());
		assertEquals("false", attributeExportResource4.getCorrectness());

		assertEquals(1, attributeExportResource4.getRelated().size());
		assertTrue(attributeExportResource4.getRelated().contains(attributeCandidatesQuestion.getId()));

		final AttributeExportResource attributeExportResource5 = attributeExportResources.get(5);

		assertEquals(attributeBlankCandidate.getId(), attributeExportResource5.getId());
		assertEquals(attributeBlankCandidate.getAlias(), attributeExportResource5.getAlias());
		assertEquals("false", attributeExportResource5.getCorrectness());

		assertEquals(1, attributeExportResource5.getRelated().size());
		assertTrue(attributeExportResource5.getRelated().contains(attributeCandidatesQuestion.getId()));

		final AttributeExportResource attributeExportResource6 = attributeExportResources.get(6);

		assertEquals(attributeQuestion1.getId(), attributeExportResource6.getId());
		assertEquals(attributeQuestion1.getAlias(), attributeExportResource6.getAlias());
		assertEquals("false", attributeExportResource6.getCorrectness());

		assertEquals(1, attributeExportResource6.getRelated().size());
		assertTrue(attributeExportResource6.getRelated().contains(attributeListQuestion.getId()));

		final AttributeExportResource attributeExportResource7 = attributeExportResources.get(7);

		assertEquals(attributeQuestion2.getId(), attributeExportResource7.getId());
		assertEquals(attributeQuestion2.getAlias(), attributeExportResource7.getAlias());
		assertEquals("false", attributeExportResource7.getCorrectness());

		assertEquals(1, attributeExportResource7.getRelated().size());
		assertTrue(attributeExportResource7.getRelated().contains(attributeListQuestion.getId()));

		final AttributeExportResource attributeExportResource8 = attributeExportResources.get(8);

		assertEquals(attributeAnswer11.getId(), attributeExportResource8.getId());
		assertEquals(attributeAnswer11.getAlias(), attributeExportResource8.getAlias());
		assertEquals("false", attributeExportResource8.getCorrectness());

		assertEquals(2, attributeExportResource8.getRelated().size());
		assertTrue(attributeExportResource8.getRelated().contains(attributeQuestion1.getId()));
		assertTrue(attributeExportResource8.getRelated().contains(attributeCandidatesQuestion.getId()));

		final AttributeExportResource attributeExportResource9 = attributeExportResources.get(9);

		assertEquals(attributeAnswer12.getId(), attributeExportResource9.getId());
		assertEquals(attributeAnswer12.getAlias(), attributeExportResource9.getAlias());
		assertEquals("false", attributeExportResource9.getCorrectness());

		assertEquals(2, attributeExportResource9.getRelated().size());
		assertTrue(attributeExportResource9.getRelated().contains(attributeQuestion1.getId()));
		assertTrue(attributeExportResource9.getRelated().contains(attributeCandidatesQuestion.getId()));

		final AttributeExportResource attributeExportResource10 = attributeExportResources.get(10);

		assertEquals(attributeAnswer21.getId(), attributeExportResource10.getId());
		assertEquals(attributeAnswer21.getAlias(), attributeExportResource10.getAlias());
		assertEquals("false", attributeExportResource10.getCorrectness());

		assertEquals(2, attributeExportResource10.getRelated().size());
		assertTrue(attributeExportResource10.getRelated().contains(attributeQuestion2.getId()));
		assertTrue(attributeExportResource10.getRelated().contains(attributeCandidatesQuestion.getId()));

		final AttributeExportResource attributeExportResource11 = attributeExportResources.get(11);

		assertEquals(attributeAnswer22.getId(), attributeExportResource11.getId());
		assertEquals(attributeAnswer22.getAlias(), attributeExportResource11.getAlias());
		assertEquals("false", attributeExportResource11.getCorrectness());

		assertEquals(2, attributeExportResource11.getRelated().size());
		assertTrue(attributeExportResource11.getRelated().contains(attributeQuestion2.getId()));
		assertTrue(attributeExportResource11.getRelated().contains(attributeCandidatesQuestion.getId()));

	}

	private Question generateQuestion(final String id, final Integer max, final Integer min, final Integer accumulation, final Integer writeIn,
			final Attribute attribute, final Attribute blankAttribute, final Attribute writeInAttribute) {

		final Question result = new Question();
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
		final Attribute result = new Attribute();
		result.setId(id);
		result.setCorrectness(correctness);
		result.setOrder(order);
		result.setAlias(alias);
		result.setExtraDataType(dataType);

		return result;
	}

	private Option generateOption(final String id, final Attribute attribute, final Question question) {
		final Option result = new Option();
		result.setId(id);
		result.setAttribute(attribute);
		return result;
	}

}
