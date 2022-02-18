/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.Test;

import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.Option;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;
import ch.post.it.evoting.configuration.core.export.rest.resource.QuestionExportResource;

/**
 * The class for testing exporting Question list.
 */
public class QuestionExportResourceListBuilderTest {

	private final QuestionExportResourceListBuilder classUnderTest = new QuestionExportResourceListBuilder();

	@Test
	public void testBuildHappyPath() {

		final Attribute attributeQuestion = generateAttribute("26d0d77f147c4620b9264977feb868f7", true, 0, "dd-nb", "NONE");
		final Attribute questionBlankAttribute = generateAttribute("00000000000000000000000000000001", false, -1, "Blank Attribute", "NONE");
		final Attribute questionWriteInAttribute = generateAttribute("00000000000000000000000000000002", false, -1, "Write In Attribute", "NONE");

		final Attribute attributeAnswer1 = generateAttribute("9b9434cd5d5e43bab2b9e064aa0d12e0", false, 0, "dd-nb1", "NONE");
		final Attribute attributeAnswer2 = generateAttribute("cf2a9da6b424478fa5e535b0174c5e26", false, 1, "dd-nb2", "NONE");

		attributeQuestion.getStructureRelations().add(attributeAnswer1);
		attributeQuestion.getStructureRelations().add(attributeAnswer2);

		final Set<Question> questions = new HashSet<>();

		final Question question = new Question();
		question.setId("05c48fc43fe04da79486ba76b5c1663f");
		question.setMax(1);
		question.setMin(1);
		question.setAccumulation(1);
		question.setWriteIn(0);
		question.setAttribute(attributeQuestion);
		question.setBlankAttribute(questionBlankAttribute);
		question.setWriteInAttribute(questionWriteInAttribute);
		question.setFusions("[[\"Alias1\",\"Alias2\"],[\"Alias3\",\"Alias4\"]]");

		final List<Option> options = new ArrayList<>();
		options.add(generateOption("d6c1e4e93ad8446f9a1e2e597b00ffdd", attributeAnswer1, question));
		options.add(generateOption("8bb64eaef5d34da7b142e94eaf93b31f", attributeAnswer2, question));

		questions.add(question);

		/* Preparation */

		/* Execution */
		final List<QuestionExportResource> questionExportResources = classUnderTest.build(questions);

		/* Verifications */
		assertEquals(1, questionExportResources.size());

		final QuestionExportResource questionExportResource = questionExportResources.get(0);

		assertEquals(question.getId(), questionExportResource.getId());
		assertEquals("1", questionExportResource.getMax());
		assertEquals("1", questionExportResource.getMin());
		assertEquals("1", questionExportResource.getAccumulation());
		assertEquals("false", questionExportResource.getWriteIn());
		assertEquals(question.getAttribute().getId(), questionExportResource.getAttribute());
		assertEquals(question.getBlankAttribute().getId(), questionExportResource.getBlankAttribute());

		assertEquals(2, questionExportResource.getFusions().size());
		assertEquals(2, questionExportResource.getFusions().get(0).size());
		assertEquals(2, questionExportResource.getFusions().get(1).size());
		assertEquals("Alias1", questionExportResource.getFusions().get(0).get(0));
		assertEquals("Alias2", questionExportResource.getFusions().get(0).get(1));
		assertEquals("Alias3", questionExportResource.getFusions().get(1).get(0));
		assertEquals("Alias4", questionExportResource.getFusions().get(1).get(1));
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
