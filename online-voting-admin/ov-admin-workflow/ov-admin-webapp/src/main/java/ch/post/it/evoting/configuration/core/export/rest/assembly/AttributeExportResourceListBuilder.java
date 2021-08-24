/*
 * (c) Copyright 2021 Swiss Post Ltd.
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

		List<AttributeExportResource> attributeExportResource = new ArrayList<>();

		List<Attribute> sortedAttributes = sortAttributes(attributes);

		Map<String, Set<String>> attributeIdRelated = buildRelated(questions, sortedAttributes);

		for (Attribute attribute : sortedAttributes) {

			AttributeExportResource resource = new AttributeExportResource();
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
		Map<String, Set<String>> result = extractStructuralRelatedIdsForEachAttributeId(sortedAttributes);
		extractVotingRelatedIdsForEachAttributeId(result, questions);
		return result;
	}

	private Map<String, Set<String>> extractStructuralRelatedIdsForEachAttributeId(final List<Attribute> attributes) {
		Map<String, Set<String>> result = new HashMap<>();
		for (Attribute parent : attributes) {
			for (Attribute child : parent.getStructureRelations()) {
				result.putIfAbsent(child.getId(), new HashSet<>());
				result.get(child.getId()).add(parent.getId());
			}
		}
		return result;
	}

	private void extractVotingRelatedIdsForEachAttributeId(final Map<String, Set<String>> attributeIdRelated, final Set<Question> questions) {
		for (Question question : questions) {
			String parentId = question.getAttribute().getId();

			String blankChildId = question.getBlankAttribute().getId();
			attributeIdRelated.putIfAbsent(blankChildId, new HashSet<>());
			attributeIdRelated.get(blankChildId).add(parentId);

			String writeInChildId = question.getWriteInAttribute().getId();
			attributeIdRelated.putIfAbsent(writeInChildId, new HashSet<>());
			attributeIdRelated.get(writeInChildId).add(parentId);

			for (Option option : question.getOptions()) {
				String optionChildId = option.getAttribute().getId();
				attributeIdRelated.putIfAbsent(optionChildId, new HashSet<>());
				attributeIdRelated.get(optionChildId).add(parentId);
			}
		}
	}

	private List<Attribute> sortAttributes(final Set<Attribute> originalAttributes) {

		Set<Attribute> attributes = new HashSet<>(originalAttributes);

		LinkedList<Attribute> rootAttributes = extractRootAttributesFrom(attributes);

		attributes.removeAll(rootAttributes);

		sortByOrder(rootAttributes);

		Queue<Attribute> attrQueue = rootAttributes;

		List<Attribute> result = new ArrayList<>();

		while (!attrQueue.isEmpty()) {
			sort(attrQueue, attributes, result);
		}

		return result;
	}

	private void sort(final Queue<Attribute> attrQueue, final Set<Attribute> attributes, final List<Attribute> result) {

		Attribute parent = attrQueue.poll();

		List<Attribute> children = new ArrayList<>(parent.getStructureRelations());
		attributes.removeAll(children);
		sortByOrder(children);
		attrQueue.addAll(children);

		result.add(parent);
	}

	private void sortByOrder(final List<Attribute> children) {
		children.sort((Attribute attr1, Attribute attr2) -> attr1.getOrder() - attr2.getOrder());
	}

	private LinkedList<Attribute> extractRootAttributesFrom(final Set<Attribute> attributes) {
		Set<Attribute> potentialRoots = new HashSet<>(attributes);
		for (Attribute parent : attributes) {
			// remove children
			potentialRoots.removeAll(parent.getStructureRelations());
		}

		return new LinkedList<>(potentialRoots);
	}

}
