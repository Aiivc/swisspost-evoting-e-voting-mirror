/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.util;

import static java.util.stream.Collectors.toList;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import org.apache.commons.collections.CollectionUtils;

import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.configuration.core.contest.rest.resource.AttributeRESTData;

/**
 * Utility class for dealing with attributes lists.
 */
public class AttributesUtil {

	private AttributesUtil() {
	}

	/**
	 * Get all the parent and children attributes from the given list using breath-first search.
	 *
	 * @param attributesRESTData the set of attributeRequestData to process
	 */
	public static List<AttributeRESTData> getRESTAttributesAndTheirChildren(final List<AttributeRESTData> attributesRESTData) {

		final List<AttributeRESTData> attributes = new ArrayList<>();
		final Queue<AttributeRESTData> attributeRequestDataQueue = new LinkedList<>();

		for (final AttributeRESTData attributeRESTData : attributesRESTData) {

			attributeRequestDataQueue.add(attributeRESTData);
			attributes.add(attributeRESTData);

			while (!attributeRequestDataQueue.isEmpty()) {
				final AttributeRESTData currentAttributeRequestDataNode = attributeRequestDataQueue.poll();

				if (!CollectionUtils.isEmpty(currentAttributeRequestDataNode.getChildren())) {
					attributeRequestDataQueue.addAll(currentAttributeRequestDataNode.getChildren());
					attributes.addAll(currentAttributeRequestDataNode.getChildren());
				}
			}
		}

		return attributes;
	}

	/**
	 * Get all the parent and children attributes from the given list using breath-first search.
	 *
	 * @param attributes the set of attributes to process
	 */
	public static Set<Attribute> getAttributesAndTheirChildren(final Collection<Attribute> attributes) {

		final Set<Attribute> totalAttributes = new HashSet<>();
		final Queue<Attribute> attributeQueue = new LinkedList<>();

		for (final Attribute attribute : attributes) {

			attributeQueue.add(attribute);
			totalAttributes.add(attribute);

			while (!attributeQueue.isEmpty()) {
				final Attribute currentAttributeRequestDataNode = attributeQueue.poll();

				if (!CollectionUtils.isEmpty(currentAttributeRequestDataNode.getStructureRelations())) {
					attributeQueue.addAll(currentAttributeRequestDataNode.getStructureRelations());
					totalAttributes.addAll(currentAttributeRequestDataNode.getStructureRelations());
				}
			}
		}

		return totalAttributes;
	}

	/**
	 * Get the alias of all the attributes in the given attributes set.
	 *
	 * @param attributesRESTData the set of attributeRequestData
	 * @return the alias set
	 */
	public static List<String> getRESTAttributesAlias(final List<AttributeRESTData> attributesRESTData) {

		final List<AttributeRESTData> allAttributes = getRESTAttributesAndTheirChildren(attributesRESTData);

		return allAttributes.stream().map(AttributeRESTData::getAlias).collect(toList());
	}
}
