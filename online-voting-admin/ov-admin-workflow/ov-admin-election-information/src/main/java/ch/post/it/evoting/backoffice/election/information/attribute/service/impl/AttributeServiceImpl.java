/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.attribute.service.impl;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.backoffice.election.information.attribute.service.AttributeService;
import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.repository.AttributeRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ContestRepository;

/**
 * The Class ElectionRepresentationServiceImpl.
 */
@Service
public class AttributeServiceImpl implements AttributeService {
	@Autowired
	private AttributeRepository attributeRepository;

	@Autowired
	private ContestRepository contestRepository;

	@Override
	@Transactional
	public void deleteNotListedAttributes(final Contest contest, final Set<Attribute> newAttributes) {

		final Set<Attribute> currentAttributes = contest.getAttributes();

		findCommonAndDelete(contest, currentAttributes, newAttributes);
	}

	private void findCommonAndDelete(final Contest contest, final Set<Attribute> currentAttributes, final Set<Attribute> newAttributes) {

		final Set<Attribute> attributesToDelete = recursiveToPlain(currentAttributes);
		attributesToDelete.removeAll(recursiveToPlain(newAttributes));

		performDelete(contest, attributesToDelete);
	}

	private Set<Attribute> recursiveToPlain(final Set<Attribute> recursiveAttributes) {

		if (recursiveAttributes.isEmpty()) {
			return Collections.emptySet();
		}

		final Set<Attribute> plainAttributes = new HashSet<>();
		for (final Attribute attribute : recursiveAttributes) {
			plainAttributes.add(attribute);
			plainAttributes.addAll(recursiveToPlain(attribute.getStructureRelations()));
		}
		return plainAttributes;
	}

	private void performDelete(final Contest contest, final Set<Attribute> attributesToDelete) {

		attributeRepository.deleteInBatch(attributesToDelete);

		removeFromContest(contest, attributesToDelete);

		contestRepository.saveAndFlush(contest);
	}

	private void removeFromContest(final Contest contest, final Set<Attribute> attributesToDelete) {
		removeFromAttributes(contest.getAttributes(), attributesToDelete);

	}

	private void removeFromAttributes(final Set<Attribute> contestAttributes, final Set<Attribute> attributesToDelete) {
		contestAttributes.removeAll(attributesToDelete);
		for (final Attribute attribute : contestAttributes) {
			removeFromAttributes(attribute.getStructureRelations(), attributesToDelete);
		}
	}

}
