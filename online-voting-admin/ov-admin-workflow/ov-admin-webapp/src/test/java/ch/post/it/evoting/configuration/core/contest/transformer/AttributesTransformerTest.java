/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.transformer;

import static java.util.Arrays.asList;
import static java.util.Collections.singletonList;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.Test;

import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.ExtraDataTypeValue;
import ch.post.it.evoting.configuration.core.contest.rest.resource.AttributeExtraDataValueRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.AttributeRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ExtraDataTypeValueRESTData;

public class AttributesTransformerTest {

	private final AttributesTransformer classUnderTest = new AttributesTransformer();

	/**
	 * Test that both transform methods reverse eachother
	 */
	@Test
	public void testBackAndForth() {

		Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypeValuesData = new HashMap<>();
		List<ExtraDataTypeValueRESTData> listValues = new ArrayList<>();
		ExtraDataTypeValueRESTData listName = new ExtraDataTypeValueRESTData();
		ExtraDataTypeValueRESTData listDescription = new ExtraDataTypeValueRESTData();
		listValues.add(listName);
		listValues.add(listDescription);
		extraDataTypeValuesData.put("list", listValues);
		List<ExtraDataTypeValueRESTData> candidateValues = new ArrayList<>();
		ExtraDataTypeValueRESTData candidateName = new ExtraDataTypeValueRESTData();
		ExtraDataTypeValueRESTData candidateAge = new ExtraDataTypeValueRESTData();
		candidateValues.add(candidateName);
		candidateValues.add(candidateAge);
		extraDataTypeValuesData.put("candidate", candidateValues);

		Set<ExtraDataTypeValue> extraDataTypeValues = new ExtraDataTypesTransformer()
				.fromExtraDataTypesToExtraDataTypeValues(extraDataTypeValuesData);

		List<AttributeRESTData> attributesData = new ArrayList<>();

		Set<Attribute> calculatedAttributes = classUnderTest.fromAttributesDataToAttributes(attributesData, extraDataTypeValues);

		List<AttributeRESTData> calculatedAttributesData = classUnderTest.fromAttributesToAttributesData(calculatedAttributes);

		assertThat(attributesData.size(), is(calculatedAttributesData.size()));

		Iterator<AttributeRESTData> attributesDataIterator = attributesData.iterator();
		Iterator<AttributeRESTData> calculatedAttributesDataIterator = calculatedAttributesData.iterator();

		while (attributesDataIterator.hasNext()) {
			AttributeRESTData attributeRESTData = attributesDataIterator.next();
			AttributeRESTData calculatedAttributeRESTData = calculatedAttributesDataIterator.next();
			verifyCalculatedAttributeRESTData(attributeRESTData, calculatedAttributeRESTData);

		}
	}

	private void verifyCalculatedAttributeRESTData(AttributeRESTData attributeRESTData, AttributeRESTData calculatedAttributeRESTData) {
		assertNotNull(calculatedAttributeRESTData.getId());
		assertThat(attributeRESTData.getAlias(), is(calculatedAttributeRESTData.getAlias()));
		assertThat(attributeRESTData.getExtraDataType(), is(calculatedAttributeRESTData.getExtraDataType()));

		Iterator<AttributeExtraDataValueRESTData> attributeExtraDataValuesIterator = attributeRESTData.getAttributeExtraDataValues().iterator();
		Iterator<AttributeExtraDataValueRESTData> calculatedAttributeExtraDataValuesIterator = calculatedAttributeRESTData
				.getAttributeExtraDataValues().iterator();

		while (attributeExtraDataValuesIterator.hasNext()) {
			AttributeExtraDataValueRESTData attributeExtraDataValueRESTData = attributeExtraDataValuesIterator.next();
			AttributeExtraDataValueRESTData calculatedAttributeExtraDataValueRESTData = calculatedAttributeExtraDataValuesIterator.next();

			assertNotNull(calculatedAttributeExtraDataValueRESTData.getId());
			assertThat(attributeExtraDataValueRESTData.getText(), is(calculatedAttributeExtraDataValueRESTData.getText()));
		}

		Iterator<AttributeRESTData> childrenIterator = attributeRESTData.getChildren().iterator();
		Iterator<AttributeRESTData> calculatedChildrenIterator = calculatedAttributeRESTData.getChildren().iterator();

		while (childrenIterator.hasNext()) {
			AttributeRESTData childrenAttributeRESTData = childrenIterator.next();
			AttributeRESTData calculatedChildrenAttributeRESTData = calculatedChildrenIterator.next();

			verifyCalculatedAttributeRESTData(childrenAttributeRESTData, calculatedChildrenAttributeRESTData);

		}
	}

	@Test
	public void testHappyPathForListAndCandidatesStructure() {

		// LIST EXTRA DATA TYPES
		ExtraDataTypeValue extraDataTypeValueForLists = new ExtraDataTypeValue();
		extraDataTypeValueForLists.setOrder(0);
		extraDataTypeValueForLists.setValue("List Name");
		extraDataTypeValueForLists.setType("typeList");

		ExtraDataTypeValue extraDataTypeValue2ForLists = new ExtraDataTypeValue();
		extraDataTypeValue2ForLists.setOrder(1);
		extraDataTypeValue2ForLists.setValue("List More Information");
		extraDataTypeValue2ForLists.setType("typeList");

		// CANDIDATES EXTRA DATA TYPES
		ExtraDataTypeValue extraDataTypeValueForCandidates = new ExtraDataTypeValue();
		extraDataTypeValueForCandidates.setOrder(0);
		extraDataTypeValueForCandidates.setValue("Telephone");
		extraDataTypeValueForCandidates.setType("typeCandidate");

		ExtraDataTypeValue extraDataTypeValue2ForCandidates = new ExtraDataTypeValue();
		extraDataTypeValue2ForCandidates.setOrder(1);
		extraDataTypeValue2ForCandidates.setValue("City");
		extraDataTypeValue2ForCandidates.setType("typeCandidate");

		Set<ExtraDataTypeValue> extraDataTypeValues = new HashSet<>();
		extraDataTypeValues.add(extraDataTypeValueForLists);
		extraDataTypeValues.add(extraDataTypeValue2ForLists);
		extraDataTypeValues.add(extraDataTypeValueForCandidates);
		extraDataTypeValues.add(extraDataTypeValue2ForCandidates);

		// LIST EXTRA DATA VALUES
		AttributeExtraDataValueRESTData list1Name = new AttributeExtraDataValueRESTData();
		list1Name.setText("PSOE");
		AttributeExtraDataValueRESTData list1MoreInfo = new AttributeExtraDataValueRESTData();
		list1MoreInfo.setText("Social party");

		// CANDIDATE 1 EXTRA DATA VALUES
		AttributeExtraDataValueRESTData candidate1Phone = new AttributeExtraDataValueRESTData();
		candidate1Phone.setText("666999888");
		AttributeExtraDataValueRESTData candidate1City = new AttributeExtraDataValueRESTData();
		candidate1City.setText("BCN");

		// CANDIDATE 2 EXTRA DATA VALUES
		AttributeExtraDataValueRESTData candidate2Phone = new AttributeExtraDataValueRESTData();
		candidate2Phone.setText("973225544");
		AttributeExtraDataValueRESTData candidate2City = new AttributeExtraDataValueRESTData();
		candidate2City.setText("MADRID");

		List<AttributeExtraDataValueRESTData> listDataValues = asList(list1MoreInfo, list1Name);
		List<AttributeExtraDataValueRESTData> candidate1DataValues = asList(candidate1Phone, candidate1City);
		List<AttributeExtraDataValueRESTData> candidate2DataValues = asList(candidate2Phone, candidate2City);

		// CANDIDATES REQUESTS
		AttributeRESTData candidate1Request = new AttributeRESTData();
		candidate1Request.setAlias("PEDRO SANCHEZ");
		candidate1Request.setExtraDataType("typeCandidate");
		candidate1Request.setAttributeExtraDataValues(candidate1DataValues);

		AttributeRESTData candidate2Request = new AttributeRESTData();
		candidate2Request.setAlias("JOSE LUIS");
		candidate2Request.setExtraDataType("typeCandidate");
		candidate2Request.setAttributeExtraDataValues(candidate2DataValues);

		// LIST REQUEST
		AttributeRESTData list1Request = new AttributeRESTData();
		list1Request.setAttributeExtraDataValues(listDataValues);
		list1Request.setAlias("LIST_ATTRIBUTE");
		list1Request.setExtraDataType("typeList");
		list1Request.setChildren(asList(candidate1Request, candidate2Request));

		List<Attribute> attributes = new ArrayList<>(classUnderTest.fromAttributesDataToAttributes(singletonList(list1Request), extraDataTypeValues));

		assertThat(attributes.size(), is(1));
		assertThat(attributes.get(0).getAlias(), is(list1Request.getAlias()));

		Set<Attribute> calculatedChildren = attributes.get(0).getStructureRelations();

		assertThat(calculatedChildren.size(), is(2));

		Optional<Attribute> createdChild1Optional = calculatedChildren.stream()
				.filter(createdChild -> createdChild.getAlias().equals(candidate1Request.getAlias())).findAny();
		assertTrue(createdChild1Optional.isPresent());
		Attribute createdChild1 = createdChild1Optional.get();
		Optional<Attribute> createdChild2Optional = calculatedChildren.stream()
				.filter(createdChild -> createdChild.getAlias().equals(candidate2Request.getAlias())).findAny();
		assertTrue(createdChild2Optional.isPresent());
		Attribute createdChild2 = createdChild2Optional.get();

		assertThat(createdChild1.getAlias(), is(candidate1Request.getAlias()));
		assertThat(createdChild2.getAlias(), is(candidate2Request.getAlias()));

		assertThat(attributes.get(0).getExtraDataType(), is(list1Request.getExtraDataType()));
		assertThat(createdChild1.getExtraDataType(), is(candidate1Request.getExtraDataType()));
		assertThat(createdChild2.getExtraDataType(), is(candidate2Request.getExtraDataType()));

		assertThat(attributes.get(0).getAttributeData().size(), is(2));
		assertThat(createdChild1.getAttributeData().size(), is(2));
		assertThat(createdChild2.getAttributeData().size(), is(2));

	}

}
