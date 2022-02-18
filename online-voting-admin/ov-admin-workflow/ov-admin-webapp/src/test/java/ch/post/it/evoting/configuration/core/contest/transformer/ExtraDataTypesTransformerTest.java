/*
 * (c) Copyright 2022 Swiss Post Ltd.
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

		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = new HashMap<>();
		final List<ExtraDataTypeValueRESTData> listValues = new ArrayList<>();
		final ExtraDataTypeValueRESTData listName = new ExtraDataTypeValueRESTData();
		final ExtraDataTypeValueRESTData listDescription = new ExtraDataTypeValueRESTData();
		listValues.add(listName);
		listValues.add(listDescription);
		extraDataTypes.put("list", listValues);
		final List<ExtraDataTypeValueRESTData> candidateValues = new ArrayList<>();
		final ExtraDataTypeValueRESTData candidateName = new ExtraDataTypeValueRESTData();
		final ExtraDataTypeValueRESTData candidateAge = new ExtraDataTypeValueRESTData();
		candidateValues.add(candidateName);
		candidateValues.add(candidateAge);
		extraDataTypes.put("candidate", candidateValues);

		final Set<ExtraDataTypeValue> calculatedExtraDataTypeValues = classUnderTest.fromExtraDataTypesToExtraDataTypeValues(extraDataTypes);

		final Map<String, List<ExtraDataTypeValueRESTData>> calculatedExtraDataTypes = classUnderTest
				.fromExtraDataTypeValuesToExtraDataTypes(calculatedExtraDataTypeValues);

		assertThat(extraDataTypes.size(), is(calculatedExtraDataTypes.size()));
		assertTrue(extraDataTypes.keySet().containsAll(calculatedExtraDataTypes.keySet()));

		for (final String extraDataType : extraDataTypes.keySet()) {
			assertThat(extraDataTypes.get(extraDataType).size(), is(calculatedExtraDataTypes.get(extraDataType).size()));

			final Iterator<ExtraDataTypeValueRESTData> extraDataTypeValuesRESTDataIterator = extraDataTypes.get(extraDataType).iterator();
			final Iterator<ExtraDataTypeValueRESTData> calculatedExtraDataTypeValuesRESTDataIterator = calculatedExtraDataTypes.get(extraDataType)
					.iterator();

			while (extraDataTypeValuesRESTDataIterator.hasNext()) {
				final ExtraDataTypeValueRESTData extraDataTypeValueRESTData = extraDataTypeValuesRESTDataIterator.next();
				final ExtraDataTypeValueRESTData calculatedExtraDataTypeValueRESTData = calculatedExtraDataTypeValuesRESTDataIterator.next();
				assertNotNull(calculatedExtraDataTypeValueRESTData.getId());
				assertThat(extraDataTypeValueRESTData.getName(), is(calculatedExtraDataTypeValueRESTData.getName()));
				assertNotNull(calculatedExtraDataTypeValueRESTData.getOrder());
			}
		}
	}

}
