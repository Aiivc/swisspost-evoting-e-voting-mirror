/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.transformer;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

import ch.post.it.evoting.backoffice.election.information.model.entity.ExtraDataTypeValue;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ExtraDataTypeValueRESTData;

public class ExtraDataTypesTransformerTest {

	private final ExtraDataTypesTransformer classUnderTest = new ExtraDataTypesTransformer();

	/**
	 * Test that both transform methods reverse eachother
	 */
	@Test
	public void testBackAndForth() {

		Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = new HashMap<>();
		List<ExtraDataTypeValueRESTData> listValues = new ArrayList<>();
		ExtraDataTypeValueRESTData listName = new ExtraDataTypeValueRESTData();
		ExtraDataTypeValueRESTData listDescription = new ExtraDataTypeValueRESTData();
		listValues.add(listName);
		listValues.add(listDescription);
		extraDataTypes.put("list", listValues);
		List<ExtraDataTypeValueRESTData> candidateValues = new ArrayList<>();
		ExtraDataTypeValueRESTData candidateName = new ExtraDataTypeValueRESTData();
		ExtraDataTypeValueRESTData candidateAge = new ExtraDataTypeValueRESTData();
		candidateValues.add(candidateName);
		candidateValues.add(candidateAge);
		extraDataTypes.put("candidate", candidateValues);

		Set<ExtraDataTypeValue> calculatedExtraDataTypeValues = classUnderTest.fromExtraDataTypesToExtraDataTypeValues(extraDataTypes);

		Map<String, List<ExtraDataTypeValueRESTData>> calculatedExtraDataTypes = classUnderTest
				.fromExtraDataTypeValuesToExtraDataTypes(calculatedExtraDataTypeValues);

		assertThat(extraDataTypes.size(), is(calculatedExtraDataTypes.size()));
		assertTrue(extraDataTypes.keySet().containsAll(calculatedExtraDataTypes.keySet()));

		for (String extraDataType : extraDataTypes.keySet()) {
			assertThat(extraDataTypes.get(extraDataType).size(), is(calculatedExtraDataTypes.get(extraDataType).size()));

			Iterator<ExtraDataTypeValueRESTData> extraDataTypeValuesRESTDataIterator = extraDataTypes.get(extraDataType).iterator();
			Iterator<ExtraDataTypeValueRESTData> calculatedExtraDataTypeValuesRESTDataIterator = calculatedExtraDataTypes.get(extraDataType)
					.iterator();

			while (extraDataTypeValuesRESTDataIterator.hasNext()) {
				ExtraDataTypeValueRESTData extraDataTypeValueRESTData = extraDataTypeValuesRESTDataIterator.next();
				ExtraDataTypeValueRESTData calculatedExtraDataTypeValueRESTData = calculatedExtraDataTypeValuesRESTDataIterator.next();
				assertNotNull(calculatedExtraDataTypeValueRESTData.getId());
				assertThat(extraDataTypeValueRESTData.getName(), is(calculatedExtraDataTypeValueRESTData.getName()));
				assertNotNull(calculatedExtraDataTypeValueRESTData.getOrder());
			}
		}
	}

}
