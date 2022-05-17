/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionRepresentation;
import ch.post.it.evoting.backoffice.election.information.model.entity.Option;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;
import ch.post.it.evoting.backoffice.election.information.model.entity.Representation;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionRepresentationRepository;
import ch.post.it.evoting.configuration.core.export.rest.resource.OptionExportResource;

/**
 * The class for testing exporting Option list.
 */
@RunWith(MockitoJUnitRunner.class)
public class OptionExportResourceListBuilderTest {

	@InjectMocks
	private final OptionExportResourceListBuilder classUnderTest = new OptionExportResourceListBuilder();
	/**
	 * The mock election event representation repository.
	 */
	@Mock
	private ElectionRepresentationRepository mockElectionRepresentationRepository;

	@Test
	public void testBuildHappyPathDDNB() {

		Set<Question> questions = new HashSet<>();

		Attribute attributeQuestion = generateAttribute("26d0d77f147c4620b9264977feb868f7", true, 0, "dd-nb", "NONE");
		Attribute attributeAnswer1 = generateAttribute("9b9434cd5d5e43bab2b9e064aa0d12e0", false, 0, "dd-nb1", "NONE");
		Attribute attributeAnswer2 = generateAttribute("cf2a9da6b424478fa5e535b0174c5e26", false, 1, "dd-nb2", "NONE");
		Attribute attributeBlankAnswer = generateAttribute("cf2a9da6b42447bab2b9e064aa0d12e0", false, -1, "Blank Question", "NONE");

		Set<Option> options = new HashSet<>();
		Option optionAnswer1 = new Option();
		optionAnswer1.setId("d6c1e4e93ad8446f9a1e2e597b00ffdd");
		optionAnswer1.setAttribute(attributeAnswer1);
		options.add(optionAnswer1);

		Option optionAnswer2 = new Option();
		optionAnswer2.setId("8bb64eaef5d34da7b142e94eaf93b31f");
		optionAnswer2.setAttribute(attributeAnswer2);
		options.add(optionAnswer2);

		Option optionBlank = new Option();
		optionBlank.setId("79a5db862772463290870cd67f343776");
		optionBlank.setAttribute(attributeBlankAnswer);
		options.add(optionBlank);

		Question question = new Question();
		question.setAttribute(attributeQuestion);
		question.setBlankAttribute(attributeBlankAnswer);
		question.addOptions(options);

		questions.add(question);

		Representation representationAnswer1 = new Representation();
		representationAnswer1.getPrimaryKey().setId(BigInteger.valueOf(100003));
		ElectionRepresentation electionRepresentationAnswer1 = new ElectionRepresentation();
		electionRepresentationAnswer1.getPrimaryKey().setRepresentation(representationAnswer1);
		electionRepresentationAnswer1.setOption(optionAnswer1);

		Representation representationAnswer2 = new Representation();
		representationAnswer2.getPrimaryKey().setId(BigInteger.valueOf(100019));
		ElectionRepresentation electionRepresentationAnswer2 = new ElectionRepresentation();
		electionRepresentationAnswer2.getPrimaryKey().setRepresentation(representationAnswer2);
		electionRepresentationAnswer2.setOption(optionAnswer2);

		Representation representationBlank = new Representation();
		representationBlank.getPrimaryKey().setId(BigInteger.valueOf(100021));
		ElectionRepresentation electionRepresentationBlank = new ElectionRepresentation();
		electionRepresentationBlank.getPrimaryKey().setRepresentation(representationBlank);
		electionRepresentationBlank.setOption(optionBlank);

		List<ElectionRepresentation> representationList = new ArrayList<>();
		representationList.add(electionRepresentationAnswer1);
		representationList.add(electionRepresentationAnswer2);
		representationList.add(electionRepresentationBlank);

		mockOptionRepresentation(representationList);

		/* Execution */

		List<OptionExportResource> optionsExportResource = classUnderTest.build(questions);

		optionsExportResource.sort((OptionExportResource o1, OptionExportResource o2) -> Integer.valueOf(o1.getRepresentation()) - Integer
				.valueOf(o2.getRepresentation()));

		/* Verifications */

		assertEquals(3, optionsExportResource.size());

		OptionExportResource optionExportResource0 = optionsExportResource.get(0);

		assertEquals(optionAnswer1.getId(), optionExportResource0.getId());
		assertEquals(attributeAnswer1.getId(), optionExportResource0.getAttribute());
		assertEquals("100003", optionExportResource0.getRepresentation());

		OptionExportResource optionExportResource1 = optionsExportResource.get(1);

		assertEquals(optionAnswer2.getId(), optionExportResource1.getId());
		assertEquals(attributeAnswer2.getId(), optionExportResource1.getAttribute());
		assertEquals("100019", optionExportResource1.getRepresentation());

		OptionExportResource optionExportResourceBlank = optionsExportResource.get(2);

		assertEquals(optionBlank.getId(), optionExportResourceBlank.getId());
		assertEquals(attributeBlankAnswer.getId(), optionExportResourceBlank.getAttribute());
		assertEquals("100021", optionExportResourceBlank.getRepresentation());

	}

	private void mockOptionRepresentation(List<ElectionRepresentation> representationList) {

		Mockito.when(mockElectionRepresentationRepository.findByOptionIn(any())).thenReturn(representationList);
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

	@Test
	public void testBatchSplit() {
		int maxOptionsPerBatch = 10;
		int numOptions = 198;
		int expectedBatchSize = 20;
		testIndividualSplit(maxOptionsPerBatch, numOptions, expectedBatchSize);

		maxOptionsPerBatch = 10;
		numOptions = 1908;
		expectedBatchSize = 191;
		testIndividualSplit(maxOptionsPerBatch, numOptions, expectedBatchSize);

		maxOptionsPerBatch = 10;
		numOptions = 10;
		expectedBatchSize = 1;
		testIndividualSplit(maxOptionsPerBatch, numOptions, expectedBatchSize);

		maxOptionsPerBatch = 2;
		numOptions = 199;
		expectedBatchSize = 100;
		testIndividualSplit(maxOptionsPerBatch, numOptions, expectedBatchSize);

		maxOptionsPerBatch = 1;
		numOptions = 199;
		expectedBatchSize = 199;
		testIndividualSplit(maxOptionsPerBatch, numOptions, expectedBatchSize);

		maxOptionsPerBatch = 10;
		numOptions = 1;
		expectedBatchSize = 1;
		testIndividualSplit(maxOptionsPerBatch, numOptions, expectedBatchSize);

		maxOptionsPerBatch = 1000;
		numOptions = 1;
		expectedBatchSize = 1;
		testIndividualSplit(maxOptionsPerBatch, numOptions, expectedBatchSize);

		maxOptionsPerBatch = 10;
		numOptions = 9;
		expectedBatchSize = 1;
		testIndividualSplit(maxOptionsPerBatch, numOptions, expectedBatchSize);

		maxOptionsPerBatch = 10;
		numOptions = 11;
		expectedBatchSize = 2;
		testIndividualSplit(maxOptionsPerBatch, numOptions, expectedBatchSize);
	}

	private void testIndividualSplit(int maxOptionsPerBatch, int numOptions, int expectedBatchSize) {
		Set<Option> options = new HashSet<>();
		for (int i = 0; i < numOptions; i++) {
			options.add(Mockito.mock(Option.class));
		}
		List<Set<Option>> splitSetIntoBatches = OptionExportResourceListBuilder.splitSetIntoBatches(options, maxOptionsPerBatch);
		assertEquals(expectedBatchSize, splitSetIntoBatches.size());
		int totalSize = 0;
		for (Set<Option> set : splitSetIntoBatches) {
			totalSize += set.size();
			assertTrue(maxOptionsPerBatch >= set.size());
		}
		assertEquals(numOptions, totalSize);
	}
}
