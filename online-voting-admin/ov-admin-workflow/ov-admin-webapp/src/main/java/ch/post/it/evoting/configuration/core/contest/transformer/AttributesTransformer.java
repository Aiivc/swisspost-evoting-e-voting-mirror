/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.transformer;

import static org.apache.commons.lang3.StringUtils.isNotEmpty;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.contest.SystemExtraDataTypes;
import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.AttributeData;
import ch.post.it.evoting.backoffice.election.information.model.entity.ExtraDataTypeValue;
import ch.post.it.evoting.backoffice.election.information.model.entity.PrimaryKeyGenerator;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;
import ch.post.it.evoting.backoffice.election.information.model.repository.AttributeDataRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.AttributeRepository;
import ch.post.it.evoting.configuration.core.contest.rest.resource.AttributeExtraDataValueRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.AttributeRESTData;

/**
 * Generates attributes instances from given attribute requests objects.
 */
@Component
public class AttributesTransformer {

	private static final String BLANK_PREFIX = "BLANK_";

	private static final String WRITE_IN_PREFIX = "WRITE_IN_";

	private static final Comparator<Attribute> ATTRIBUTE_COMPARATOR = (attr1, attr2) -> attr1.getOrder() - attr2.getOrder();

	private static final Comparator<ExtraDataTypeValue> EXTRA_DATA_TYPE_VALUE_COMPARATOR = (typeValue1, typeValue2) -> typeValue1.getOrder()
			- typeValue2.getOrder();

	@Autowired
	private AttributeRepository attributeRepository;

	@Autowired
	private AttributeDataRepository attributeDataRepository;

	/**
	 * Transforms all the <code>AttributeRequestData</code> objects of the given list to
	 * <code>Attribute</code> list.
	 * <p>
	 * Because each request object contains children, it is necessary to iterate through all the structure for obtaining all the attribute request
	 * objects.
	 * <p>
	 * The <code>ExtraDataTypeValue</code> list is used for relating the attribute extra data values to its extra data types.
	 *
	 * @param attributesData the list of attributeRequestData.
	 */
	public Set<Attribute> fromAttributesDataToAttributes(final List<AttributeRESTData> attributesData,
			final Set<ExtraDataTypeValue> extraDataTypeValues) {

		final Set<Attribute> attributes = new HashSet<>();
		final Queue<AttributeRESTData> attributeRequestDataQueue = new LinkedList<>();

		int parentOrder = 0;

		for (final AttributeRESTData attributeData : attributesData) {

			final Attribute parentAttribute = buildAttributeFromRequest(attributeData, parentOrder, extraDataTypeValues);
			final Set<Attribute> childrenAttributes = new HashSet<>();

			attributes.add(parentAttribute);
			attributeRequestDataQueue.add(attributeData);

			while (!attributeRequestDataQueue.isEmpty()) {
				final AttributeRESTData currentAttributeRequestDataNode = attributeRequestDataQueue.poll();
				final List<AttributeRESTData> childrenCurrentNode = currentAttributeRequestDataNode.getChildren();

				if (!CollectionUtils.isEmpty(childrenCurrentNode)) {
					attributeRequestDataQueue.addAll(childrenCurrentNode);

					int childOrder = 0;
					for (final AttributeRESTData childrenAttributeRequestData : childrenCurrentNode) {
						final Attribute childrenAttribute = buildAttributeFromRequest(childrenAttributeRequestData, childOrder, extraDataTypeValues);
						childrenAttributes.add(childrenAttribute);
						childOrder++;
					}
					parentAttribute.addStructureRelations(childrenAttributes);
				}
			}
			parentOrder++;
		}

		return attributes;
	}

	public List<AttributeRESTData> fromAttributesToAttributesData(final Set<Attribute> attributes) {

		final List<AttributeRESTData> attributesRequestData = new ArrayList<>();
		final Queue<Attribute> attributeQueue = new LinkedList<>();

		final List<Attribute> attributesList = new ArrayList<>(attributes);
		attributesList.sort(ATTRIBUTE_COMPARATOR);

		for (final Attribute attribute : attributesList) {

			final AttributeRESTData parentAttribute = buildRequestFromAttribute(attribute);

			final List<AttributeRESTData> childrenAttributes = new ArrayList<>();

			attributesRequestData.add(parentAttribute);
			attributeQueue.add(attribute);

			while (!attributeQueue.isEmpty()) {
				final Attribute currentAttributeNode = attributeQueue.poll();
				final Set<Attribute> childrenCurrentNode = currentAttributeNode.getStructureRelations();
				final List<Attribute> childrenCurrentNodeList = new ArrayList<>(childrenCurrentNode);
				childrenCurrentNodeList.sort(ATTRIBUTE_COMPARATOR);

				if (!CollectionUtils.isEmpty(childrenCurrentNode)) {
					attributeQueue.addAll(childrenCurrentNode);

					for (final Attribute childrenAttribute : childrenCurrentNodeList) {
						final AttributeRESTData childrenAttributeRequestData = buildRequestFromAttribute(childrenAttribute);
						childrenAttributes.add(childrenAttributeRequestData);
					}
					parentAttribute.setChildren(childrenAttributes);
				}
			}
		}

		return attributesRequestData;
	}

	/**
	 * Creates and populates a question attribute instance from <code>QuestionRequestData</code> parameters.
	 *
	 * @param questionAttributeAlias the questionRequestData.
	 * @return the question attribute.
	 */
	public Attribute createQuestionAttribute(final String questionAttributeAlias) {

		final Calendar now = Calendar.getInstance();
		final Attribute attribute = new Attribute();
		attribute.setId(PrimaryKeyGenerator.generate());
		attribute.setAlias(questionAttributeAlias);
		attribute.setExtraDataType(SystemExtraDataTypes.NONE.name());
		attribute.setCreated(now.getTime());
		attribute.setModified(now.getTime());
		attribute.setCorrectness(true);
		attribute.setOrder(-1);

		return attribute;
	}

	/**
	 * Creates and populates <code>Attribute</code> instance from the parameters received in
	 * <code>AttributeRequestData</code>.
	 *
	 * @param attributeRESTData the attributeRequestData
	 * @param order             the order.
	 * @return the populated Attribute instance.
	 */
	private Attribute buildAttributeFromRequest(final AttributeRESTData attributeRESTData, final int order,
			final Set<ExtraDataTypeValue> extraDataTypeValues) {

		final Calendar now = Calendar.getInstance();
		final Attribute attribute = createOrGetExistingAttribute(attributeRESTData.getId(), now.getTime());

		attribute.setModified(now.getTime());
		attribute.setCorrectness(false);
		attribute.setAlias(attributeRESTData.getAlias());
		attribute.setOrder(order);
		attribute.setExtraDataType(attributeRESTData.getExtraDataType());

		final String currentAttributeExtraDataType = attributeRESTData.getExtraDataType();

		final List<ExtraDataTypeValue> extraDataTypeValuesOfCurrentType = extraDataTypeValues.stream()
				.filter(x -> currentAttributeExtraDataType.equals(x.getType())).collect(Collectors.toList());
		extraDataTypeValuesOfCurrentType.sort(EXTRA_DATA_TYPE_VALUE_COMPARATOR);

		if (!extraDataTypeValuesOfCurrentType.isEmpty()) {

			int extraDataTypeValuesCounter = 0;
			for (final AttributeExtraDataValueRESTData attributeExtraDataValueRequest : attributeRESTData.getAttributeExtraDataValues()) {

				final AttributeData attributeData = createOrGetExistingAttributeData(attributeExtraDataValueRequest);

				attributeData.setAttribute(attribute);
				/*
				 * Get the current extraDataTypeValue associated with this attribute extraDataValue. This
				 * extraDataTypeValue must be stored in the list with the same order as the attribute data
				 * values. Here is assumed that the number of extraDataValues is the same as the
				 * extraDataType since this has been validated in AttributeDataValidator.
				 */

				final ExtraDataTypeValue extraDataTypeValue = extraDataTypeValuesOfCurrentType.get(extraDataTypeValuesCounter);

				attributeData.setExtraDataTypeValue(extraDataTypeValue);
				attributeData.setValue(attributeExtraDataValueRequest.getText());
				attribute.getAttributeData().add(attributeData);
				extraDataTypeValuesCounter++;
			}
		} else {
			attribute.getAttributeData().clear();
		}

		return attribute;
	}

	private AttributeRESTData buildRequestFromAttribute(final Attribute attribute) {

		final AttributeRESTData attributeRequestData = new AttributeRESTData();
		attributeRequestData.setId(attribute.getId());
		attributeRequestData.setAlias(attribute.getAlias());
		attributeRequestData.setExtraDataType(attribute.getExtraDataType());

		final Set<AttributeData> attributesData = attribute.getAttributeData();

		final AttributeExtraDataValueRESTData[] AttributeExtraDataValuesRESTData = new AttributeExtraDataValueRESTData[attributesData.size()];

		for (final AttributeData attributeData : attributesData) {

			final AttributeExtraDataValueRESTData attributeExtraDataValueRESTData = new AttributeExtraDataValueRESTData();
			attributeExtraDataValueRESTData.setId(attributeData.getId());
			attributeExtraDataValueRESTData.setText(attributeData.getValue() == null ? "" : attributeData.getValue());

			AttributeExtraDataValuesRESTData[attributeData.getExtraDataTypeValue().getOrder()] = attributeExtraDataValueRESTData;
		}

		attributeRequestData.setAttributeExtraDataValues(Arrays.asList(AttributeExtraDataValuesRESTData));

		return attributeRequestData;
	}

	/**
	 * Creates an attribute that stands for a blank. A blank attribute is characterised for having its extraDataType to
	 * <code>ExtraDataTypes.BLANK</code> and its attribute data value contains the question blank text.
	 *
	 * @param question
	 * @param blankText
	 * @return the blank attribute
	 */
	public Attribute fromQuestionRequestDataToBlankAttribute(final Question question, final String blankText) {

		final Calendar now = Calendar.getInstance();
		final Attribute attribute = new Attribute();
		attribute.setId(PrimaryKeyGenerator.generate());
		attribute.setCreated(now.getTime());
		attribute.setModified(now.getTime());
		attribute.setAlias(BLANK_PREFIX.concat(question.getId()));
		attribute.setExtraDataType(SystemExtraDataTypes.BLANK.name());
		attribute.setOrder(-1);
		attribute.setCorrectness(false);

		final AttributeData attributeData = new AttributeData();
		attributeData.setId(PrimaryKeyGenerator.generate());
		attributeData.setAttribute(attribute);
		attributeData.setValue(blankText);

		attribute.getAttributeData().add(attributeData);

		return attribute;
	}

	public Attribute fromQuestionRequestDataToWriteInAttribute(final Question question) {

		final Calendar now = Calendar.getInstance();
		final Attribute attribute = new Attribute();
		attribute.setId(PrimaryKeyGenerator.generate());
		attribute.setCreated(now.getTime());
		attribute.setModified(now.getTime());
		attribute.setAlias(WRITE_IN_PREFIX.concat(question.getId()));
		attribute.setExtraDataType(SystemExtraDataTypes.NONE.name());
		attribute.setOrder(-1);
		attribute.setCorrectness(false);

		return attribute;
	}

	private Attribute createOrGetExistingAttribute(final String attributeId, final Date creationTime) {

		Optional<Attribute> attributeOpt = Optional.empty();

		if (isNotEmpty(attributeId)) {
			attributeOpt = attributeRepository.findById(attributeId);
			attributeOpt.ifPresent(value -> value.getStructureRelations().clear());
		}

		return attributeOpt.orElseGet(() -> {
			Attribute attribute = new Attribute();
			attribute.setId(PrimaryKeyGenerator.generate());
			attribute.setCreated(creationTime);
			return attribute;
		});
	}

	private AttributeData createOrGetExistingAttributeData(final AttributeExtraDataValueRESTData attributeExtraDataValueRESTData) {
		Optional<AttributeData> attributeDataOpt = Optional.empty();

		if (isNotEmpty(attributeExtraDataValueRESTData.getId())) {
			attributeDataOpt = attributeDataRepository.findById(attributeExtraDataValueRESTData.getId());
		}

		return attributeDataOpt.orElseGet(() -> {
			AttributeData attributeData = new AttributeData();
			attributeData.setId(PrimaryKeyGenerator.generate());
			return attributeData;
		});

	}
}
