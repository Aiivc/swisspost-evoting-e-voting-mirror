/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.Option;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.export.rest.resource.AttributeExportResource;

/**
 * Class builds context attributes the way they can be transferred to ballot.json
 */
@Component
class AttributeExportResourceListBuilder {

	public List<AttributeExportResource> build(final Set<Attribute> attributes, final Set<Question> questions) {

		LogUtil.info("Building list of AttributeExportResource...");

		final List<AttributeExportResource> attributeExportResource = new ArrayList<>();

		final List<Attribute> sortedAttributes = sortAttributes(attributes);

		final Map<String, Set<String>> attributeIdRelated = buildRelated(questions, sortedAttributes);

		for (final Attribute attribute : sortedAttributes) {

			final AttributeExportResource resource = new AttributeExportResource();
			resource.setId(attribute.getId());
			resource.setAlias(attribute.getAlias());
			resource.setCorrectness(attribute.getCorrectness().equals(1) ? "true" : "false");
			Set<String> related = attributeIdRelated.get(attribute.getId());
			if (related == null) {
				related = new HashSet<>();
			}
			resource.setRelated(related);
			attributeExportResource.add(resource);
		}

		return attributeExportResource;
	}

	private Map<String, Set<String>> buildRelated(final Set<Question> questions, final List<Attribute> sortedAttributes) {
		final Map<String, Set<String>> result = extractStructuralRelatedIdsForEachAttributeId(sortedAttributes);
		extractVotingRelatedIdsForEachAttributeId(result, questions);
		return result;
	}

	private Map<String, Set<String>> extractStructuralRelatedIdsForEachAttributeId(final List<Attribute> attributes) {
		final Map<String, Set<String>> result = new HashMap<>();
		for (final Attribute parent : attributes) {
			for (final Attribute child : parent.getStructureRelations()) {
				result.putIfAbsent(child.getId(), new HashSet<>());
				result.get(child.getId()).add(parent.getId());
			}
		}
		return result;
	}

	private void extractVotingRelatedIdsForEachAttributeId(final Map<String, Set<String>> attributeIdRelated, final Set<Question> questions) {
		for (final Question question : questions) {
			final String parentId = question.getAttribute().getId();

			final String blankChildId = question.getBlankAttribute().getId();
			attributeIdRelated.putIfAbsent(blankChildId, new HashSet<>());
			attributeIdRelated.get(blankChildId).add(parentId);

			final String writeInChildId = question.getWriteInAttribute().getId();
			attributeIdRelated.putIfAbsent(writeInChildId, new HashSet<>());
			attributeIdRelated.get(writeInChildId).add(parentId);

			for (final Option option : question.getOptions()) {
				final String optionChildId = option.getAttribute().getId();
				attributeIdRelated.putIfAbsent(optionChildId, new HashSet<>());
				attributeIdRelated.get(optionChildId).add(parentId);
			}
		}
	}

	private List<Attribute> sortAttributes(final Set<Attribute> originalAttributes) {

		final Set<Attribute> attributes = new HashSet<>(originalAttributes);

		final LinkedList<Attribute> rootAttributes = extractRootAttributesFrom(attributes);

		attributes.removeAll(rootAttributes);

		sortByOrder(rootAttributes);

		final Queue<Attribute> attrQueue = rootAttributes;

		final List<Attribute> result = new ArrayList<>();

		while (!attrQueue.isEmpty()) {
			sort(attrQueue, attributes, result);
		}

		return result;
	}

	private void sort(final Queue<Attribute> attrQueue, final Set<Attribute> attributes, final List<Attribute> result) {

		final Attribute parent = attrQueue.poll();

		final List<Attribute> children = new ArrayList<>(parent.getStructureRelations());
		attributes.removeAll(children);
		sortByOrder(children);
		attrQueue.addAll(children);

		result.add(parent);
	}

	private void sortByOrder(final List<Attribute> children) {
		children.sort((Attribute attr1, Attribute attr2) -> attr1.getOrder() - attr2.getOrder());
	}

	private LinkedList<Attribute> extractRootAttributesFrom(final Set<Attribute> attributes) {
		final Set<Attribute> potentialRoots = new HashSet<>(attributes);
		for (final Attribute parent : attributes) {
			// remove children
			potentialRoots.removeAll(parent.getStructureRelations());
		}

		return new LinkedList<>(potentialRoots);
	}

}
